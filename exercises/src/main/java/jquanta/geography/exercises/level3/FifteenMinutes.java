package jquanta.geography.exercises.level3;

import jquanta.common.charts.Slider;
import jquanta.common.maps.ColorScale;
import jquanta.common.maps.GeoCorridor;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.SimpleMap;
import jquanta.geography.services.ServicePoint;
import jquanta.geography.transport.Isochrone;
import jquanta.geography.transport.RoadSegment;
import jquanta.geography.transport.StreetGraph;
import jquanta.geography.transport.TravelMode;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import static jquanta.geography.transport.TravelMode.*;

/** Solution of the exercise in exercises/docs/level-3/1_fifteen_minutes/fifteen_minutes.md. */
public class FifteenMinutes {

    private static final String FOLDER = "/data/netherlands/openstreetmap/rotterdam_";
    static final StreetGraph ROTTERDAM = StreetGraph.fromResources(FOLDER + "crossings.csv", FOLDER + "streets.csv");
    static final List<ServicePoint> SCHOOLS = ServicePoint.fromResource(FOLDER + "schools.csv");
    static final List<ServicePoint> SHOPS = ServicePoint.fromResource(FOLDER + "shops.csv");
    static final List<ServicePoint> DOCTORS = ServicePoint.fromResource(FOLDER + "doctors.csv");
    static final List<ServicePoint> PARKS = ServicePoint.fromResource(FOLDER + "parks.csv");

    static final ServicePoint STATION = new ServicePoint("Central Station", new GeoPlace(51.9244, 4.4698));
    /** North of the river, and south of it. */
    static final ServicePoint MIDDELLAND = new ServicePoint("Middelland", new GeoPlace(51.91665, 4.45791));
    static final ServicePoint BLOEMHOF = new ServicePoint("Bloemhof", new GeoPlace(51.89451, 4.49991));
    /** Also south of it, at the foot of the Erasmusbrug. */
    static final ServicePoint PIER = new ServicePoint("Wilhelminapier", new GeoPlace(51.90574, 4.48777));

    /** Extra: a place with everything around it, and a place in the harbor. */
    static final ServicePoint POMPENBURG = new ServicePoint("Pompenburg", new GeoPlace(51.92463, 4.48008));
    static final ServicePoint WAALHAVEN = new ServicePoint("Waalhavenweg", new GeoPlace(51.88611, 4.42652));

    static final Speed WALKING = new Speed(5, Speed.Unit.km_h);
    static final Speed CYCLING = new Speed(15, Speed.Unit.km_h);
    /** A car stops for traffic lights and for other cars. On average, it drives this part of the speed limit. */
    static final double PART_OF_LIMIT = 0.6;

    static final Duration QUARTER = minutes(15);

    public static void main(String[] args) {
        // Step 1
        int start = ROTTERDAM.nearest(STATION.place(), ON_FOOT);
        System.out.println(ROTTERDAM.size() + " crossings, the station is at number " + start);
        for (RoadSegment street : ROTTERDAM.from(start)) {
            System.out.println(street.length() + " to " + street.to() + " for " + street.modes());
        }

        // Step 2
        for (TravelMode mode : TravelMode.values()) {
            Isochrone isochrone = isochrone(ROTTERDAM, STATION, mode);
            System.out.println(mode + " to the pier: " + text(isochrone.timeTo(PIER.place())));
        }

        // Step 3
        reachMap(ROTTERDAM, STATION, ON_FOOT).show();
        reachMap(ROTTERDAM, STATION, BIKE).show();
        reachMap(ROTTERDAM, STATION, CAR).show();

        // Step 4
        for (TravelMode mode : TravelMode.values()) {
            print(ROTTERDAM, STATION, mode, QUARTER);
        }
        // With 5 and with 10 minutes to park the car and to walk from there
        print(ROTTERDAM, STATION, CAR, minutes(10));
        print(ROTTERDAM, STATION, CAR, minutes(5));

        // Step 5
        for (ServicePoint home : List.of(MIDDELLAND, BLOEMHOF, PIER)) {
            print(ROTTERDAM, home, ON_FOOT, QUARTER);
            print(ROTTERDAM, home, BIKE, QUARTER);
        }

        // Step 6
        StreetGraph closed = ROTTERDAM.without("Erasmusbrug");
        for (TravelMode mode : TravelMode.values()) {
            System.out.println("Pier to station, " + mode + ": " + text(isochrone(ROTTERDAM, PIER, mode).timeTo(STATION.place()))
                    + ", without the bridge " + text(isochrone(closed, PIER, mode).timeTo(STATION.place())));
            print(closed, PIER, mode, QUARTER);
        }
        reachMap(ROTTERDAM, PIER, BIKE).show();
        reachMap(closed, PIER, BIKE).show();

        // Extra challenges: with 3 kilometers per hour, you get as far in 15 minutes as with 5 in 9 minutes
        print(ROTTERDAM, STATION, ON_FOOT, minutes(9));
        print(ROTTERDAM, POMPENBURG, ON_FOOT, QUARTER);
        print(ROTTERDAM, WAALHAVEN, ON_FOOT, QUARTER);
        print(ROTTERDAM, WAALHAVEN, BIKE, QUARTER);
        for (TravelMode mode : TravelMode.values()) {
            List<RoadSegment> route = route(ROTTERDAM, STATION, PIER, mode);
            System.out.printf("%s: %.2f km, %s%n", mode, route.stream().mapToDouble(street -> street.length().si).sum() / 1000,
                    route.stream().map(RoadSegment::name).distinct().toList());
        }
        routeMap(STATION, PIER).show();
    }

    /** Step 1: how fast do you go in this street? */
    static Speed speed(RoadSegment street, TravelMode mode) {
        return switch (mode) {
            case ON_FOOT -> WALKING;
            case BIKE -> CYCLING;
            case CAR -> new Speed(street.limit().si * PART_OF_LIMIT, Speed.Unit.m_s);
        };
    }

    /** Step 1: how many seconds do you need for this street? */
    static double seconds(RoadSegment street, TravelMode mode) {
        return street.length().divide(speed(street, mode)).si;
    }

    /** Step 2: a crossing, and how many seconds after the start you can be there. */
    record Arrival(int crossing, double seconds) {
    }

    /** Step 2: the shortest time from the start to every crossing, with the algorithm of Dijkstra. */
    static double[] secondsFrom(StreetGraph city, int start, TravelMode mode) {
        double[] best = new double[city.size()];
        Arrays.fill(best, Double.POSITIVE_INFINITY);
        best[start] = 0;
        PriorityQueue<Arrival> queue = new PriorityQueue<>(Comparator.comparingDouble(Arrival::seconds));
        queue.add(new Arrival(start, 0));
        while (!queue.isEmpty()) {
            Arrival here = queue.remove();
            if (here.seconds() > best[here.crossing()]) {
                continue; // We were here before, and quicker
            }
            for (RoadSegment street : city.from(here.crossing())) {
                if (street.isFor(mode)) {
                    double seconds = here.seconds() + seconds(street, mode);
                    if (seconds < best[street.to()]) {
                        best[street.to()] = seconds;
                        queue.add(new Arrival(street.to(), seconds));
                    }
                }
            }
        }
        return best;
    }

    /** Your times, ready for a map. */
    static Isochrone isochrone(StreetGraph city, ServicePoint start, TravelMode mode) {
        return new Isochrone(city, mode, secondsFrom(city, city.nearest(start.place(), mode), mode));
    }

    /** Step 3: everything that you can reach, with a slider for the time. */
    static SimpleMap reachMap(StreetGraph city, ServicePoint start, TravelMode mode) {
        SimpleMap map = emptyMap("From " + start.name() + ", " + mode.name().toLowerCase().replace('_', ' '), start);
        Isochrone isochrone = isochrone(city, start, mode);
        Slider time = map.addSlider("Your time", 1, 30, 15, "min");
        map.addGrid("Minutes from the start", () -> isochrone.minutes(minutes(time.value())), ColorScale.of(0, 30, "min"));
        map.addInfo("You can reach", () -> squareKilometers(isochrone.area(minutes(time.value()))));
        return map;
    }

    /** Step 4: how many of these places can you reach in this time? */
    static int count(List<ServicePoint> places, Isochrone isochrone, Duration longest) {
        int count = 0;
        for (ServicePoint place : places) {
            if (isochrone.reaches(place.place(), longest)) {
                count++;
            }
        }
        return count;
    }

    /** Extra challenge: the streets of the quickest way. */
    static List<RoadSegment> route(StreetGraph city, ServicePoint from, ServicePoint to, TravelMode mode) {
        double[] best = secondsFrom(city, city.nearest(from.place(), mode), mode);
        // For every crossing the last street on the quickest way to it
        RoadSegment[] last = new RoadSegment[city.size()];
        for (int i = 0; i < city.size(); i++) {
            for (RoadSegment street : city.from(i)) {
                if (street.isFor(mode) && best[i] + seconds(street, mode) == best[street.to()]) {
                    last[street.to()] = street;
                }
            }
        }
        List<RoadSegment> route = new ArrayList<>();
        for (RoadSegment street = last[city.nearest(to.place(), mode)]; street != null; street = last[street.from()]) {
            route.addFirst(street);
        }
        return route;
    }

    /** Extra challenge: the quickest way on foot, by bike and by car. */
    static SimpleMap routeMap(ServicePoint from, ServicePoint to) {
        SimpleMap map = emptyMap("From " + from.name() + " to " + to.name(), from, to);
        for (TravelMode mode : TravelMode.values()) {
            List<GeoPlace> places = new ArrayList<>();
            places.add(from.place());
            route(ROTTERDAM, from, to, mode).forEach(street -> places.add(ROTTERDAM.place(street.to())));
            map.addCorridor(mode.name().toLowerCase().replace('_', ' '), new GeoCorridor(places));
        }
        return map;
    }

    /** A map with only these places. */
    static SimpleMap emptyMap(String title, ServicePoint... places) {
        SimpleMap map = new SimpleMap(title);
        for (ServicePoint place : places) {
            map.addPlace(place.name(), place.place());
        }
        map.addSource("Streets and places: © OpenStreetMap contributors", "https://www.openstreetmap.org/copyright");
        return map;
    }

    private static void print(StreetGraph city, ServicePoint start, TravelMode mode, Duration longest) {
        Isochrone isochrone = isochrone(city, start, mode);
        System.out.println(start.name() + ", " + mode + ", " + text(longest) + ": " + squareKilometers(isochrone.area(longest)) + ", "
                + count(SCHOOLS, isochrone, longest) + " schools, " + count(SHOPS, isochrone, longest) + " shops, "
                + count(DOCTORS, isochrone, longest) + " doctors, " + count(PARKS, isochrone, longest) + " parks");
    }

    static Duration minutes(double minutes) {
        return new Duration(minutes, Duration.Unit.min);
    }

    static String text(Duration time) {
        return String.format("%.1f min", time.getInUnit(Duration.Unit.min));
    }

    static String squareKilometers(Area area) {
        return String.format("%.1f km²", area.getInUnit(Area.Unit.km2));
    }
}
