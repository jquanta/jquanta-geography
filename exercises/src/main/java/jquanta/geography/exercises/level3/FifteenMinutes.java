package jquanta.geography.exercises.level3;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.SimpleMap;
import jquanta.geography.services.ServicePoint;
import jquanta.geography.transport.Isochrone;
import jquanta.geography.transport.RoadSegment;
import jquanta.geography.transport.StreetGraph;
import jquanta.geography.transport.TravelMode;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Exercise: What can you reach in Rotterdam in 15 minutes?
 *
 * The assignment is in exercises/docs/level-3/1_fifteen_minutes/fifteen_minutes.md. Every method below that says TODO is
 * yours to finish.
 */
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

    static final Speed WALKING = new Speed(5, Speed.Unit.km_h);
    static final Speed CYCLING = new Speed(15, Speed.Unit.km_h);
    /** A car stops for traffic lights and for other cars. On average, it drives this part of the speed limit. */
    static final double PART_OF_LIMIT = 0.6;

    static final Duration QUARTER = minutes(15);

    public static void main(String[] args) {
        emptyMap("Four places in Rotterdam", STATION, MIDDELLAND, BLOEMHOF, PIER).show();

        // Your program starts here
    }

    /** Step 1: how fast do you go in this street? */
    static Speed speed(RoadSegment street, TravelMode mode) {
        // TODO
        return null;
    }

    /** Step 1: how many seconds do you need for this street? */
    static double seconds(RoadSegment street, TravelMode mode) {
        // TODO
        return 0;
    }

    /** Step 2: a crossing, and how many seconds after the start you can be there. This one is ready for you. */
    record Arrival(int crossing, double seconds) {
    }

    /** Step 2: the shortest time from the start to every crossing, with the algorithm of Dijkstra. */
    static double[] secondsFrom(StreetGraph city, int start, TravelMode mode) {
        // TODO
        return null;
    }

    /** Your times, ready for a map. This one is ready, as soon as your secondsFrom works. */
    static Isochrone isochrone(StreetGraph city, ServicePoint start, TravelMode mode) {
        return new Isochrone(city, mode, secondsFrom(city, city.nearest(start.place(), mode), mode));
    }

    /** Step 3: everything that you can reach, with a slider for the time. */
    static SimpleMap reachMap(StreetGraph city, ServicePoint start, TravelMode mode) {
        SimpleMap map = emptyMap("From " + start.name() + ", " + mode.name().toLowerCase().replace('_', ' '), start);
        // TODO: add a slider, the minutes and the area
        return map;
    }

    /** Step 4: how many of these places can you reach in this time? */
    static int count(List<ServicePoint> places, Isochrone isochrone, Duration longest) {
        // TODO
        return 0;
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
