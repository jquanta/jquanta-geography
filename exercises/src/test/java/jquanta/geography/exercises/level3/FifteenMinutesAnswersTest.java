package jquanta.geography.exercises.level3;

import jquanta.common.maps.GeoPlace;
import jquanta.geography.services.ServicePoint;
import jquanta.geography.transport.Isochrone;
import jquanta.geography.transport.RoadSegment;
import jquanta.geography.transport.StreetGraph;
import jquanta.geography.transport.TravelMode;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static jquanta.geography.exercises.level3.FifteenMinutes.*;
import static jquanta.geography.transport.TravelMode.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class FifteenMinutesAnswersTest {

    private static final StreetGraph CLOSED = ROTTERDAM.without("Erasmusbrug");

    @Test
    public void testTheStreets() {
        assertEquals(38_875, ROTTERDAM.size());
        int start = ROTTERDAM.nearest(STATION.place(), ON_FOOT);
        assertEquals(13_536, start);
        assertEquals(List.of(38.0, 2.0, 20.0), ROTTERDAM.from(start).stream().map(street -> street.length().si).toList());
        assertEquals(List.of(280, 439, 48, 61), List.of(SCHOOLS.size(), SHOPS.size(), DOCTORS.size(), PARKS.size()));
    }

    @Test
    public void testToThePier() {
        assertMinutes(35.2, ROTTERDAM, STATION, PIER, ON_FOOT);
        assertMinutes(12.4, ROTTERDAM, STATION, PIER, BIKE);
        assertMinutes(8.6, ROTTERDAM, STATION, PIER, CAR);
        // One-way streets
        assertMinutes(10.9, ROTTERDAM, PIER, STATION, CAR);
    }

    @Test
    public void testFromTheStation() {
        assertReach(3.0, 20, 51, 2, 2, ROTTERDAM, STATION, ON_FOOT, 15);
        assertReach(24.6, 111, 215, 27, 23, ROTTERDAM, STATION, BIKE, 15);
        assertReach(51.9, 205, 357, 38, 44, ROTTERDAM, STATION, CAR, 15);
        // 5 and 10 minutes to park
        assertReach(20.6, 97, 217, 26, 18, ROTTERDAM, STATION, CAR, 10);
        assertReach(2.5, 19, 44, 5, 2, ROTTERDAM, STATION, CAR, 5);
        // As the crow flies, somebody who walks gets 1.25 kilometers far
        assertEquals(4.9, Math.PI * 1.25 * 1.25, 0.05);
    }

    @Test
    public void testBothSidesOfTheRiver() {
        assertReach(3.0, 21, 43, 1, 2, ROTTERDAM, MIDDELLAND, ON_FOOT, 15);
        assertReach(21.2, 97, 210, 23, 22, ROTTERDAM, MIDDELLAND, BIKE, 15);
        assertReach(2.9, 22, 46, 5, 1, ROTTERDAM, BLOEMHOF, ON_FOOT, 15);
        assertReach(20.9, 97, 152, 14, 20, ROTTERDAM, BLOEMHOF, BIKE, 15);
        assertReach(1.6, 6, 8, 4, 1, ROTTERDAM, PIER, ON_FOOT, 15);
        assertReach(18.8, 91, 221, 20, 17, ROTTERDAM, PIER, BIKE, 15);
    }

    @Test
    public void testWithoutTheBridge() {
        assertMinutes(35.2, ROTTERDAM, PIER, STATION, ON_FOOT);
        assertMinutes(51.6, CLOSED, PIER, STATION, ON_FOOT);
        assertMinutes(12.5, ROTTERDAM, PIER, STATION, BIKE);
        assertMinutes(18.7, CLOSED, PIER, STATION, BIKE);
        assertMinutes(13.6, CLOSED, PIER, STATION, CAR);
        assertReach(12.7, 60, 148, 13, 11, CLOSED, PIER, BIKE, 15);
        assertReach(1.4, 6, 8, 3, 1, CLOSED, PIER, ON_FOOT, 15);
        for (TravelMode mode : TravelMode.values()) {
            assertTrue(streets(ROTTERDAM, PIER, STATION, mode).contains("Erasmusbrug"));
            assertTrue(streets(CLOSED, PIER, STATION, mode).contains("Willemsbrug"));
        }
    }

    @Test
    public void testASlowerWalker() {
        assertReach(1.0, 6, 20, 0, 1, ROTTERDAM, STATION, ON_FOOT, 9);
    }

    @Test
    public void testTheRoute() {
        assertRoute(2.93, ON_FOOT);
        assertRoute(3.10, BIKE);
        assertRoute(3.66, CAR);
    }

    /** With the minutes of routing.openstreetmap.de on 26 December 2026. */
    @Test
    public void testAnotherRoutePlanner() {
        ServicePoint hillesluis = new ServicePoint("Hillesluis", new GeoPlace(51.8932614, 4.5123583));
        ServicePoint kralingen = new ServicePoint("Kralingen-West", new GeoPlace(51.9250864, 4.5053735));
        ServicePoint tarwewijk = new ServicePoint("Tarwewijk", new GeoPlace(51.8924153, 4.4858816));
        List<List<ServicePoint>> trips = List.of(List.of(STATION, PIER), List.of(MIDDELLAND, BLOEMHOF),
                List.of(hillesluis, kralingen), List.of(tarwewijk, MIDDELLAND), List.of(BLOEMHOF, STATION),
                List.of(kralingen, MIDDELLAND));
        assertEquals(1.10, theirsAndOurs(trips, ON_FOOT, 40.3, 65.4, 56.4, 55.9, 64.1, 52.9), 0.02);
        assertEquals(1.19, theirsAndOurs(trips, BIKE, 16.6, 24.7, 23.7, 19.5, 24.2, 19.7), 0.02);
        assertEquals(0.84, theirsAndOurs(trips, CAR, 8.6, 10.7, 11.8, 8.6, 11.8, 8.4), 0.02);
    }

    private static double theirsAndOurs(List<List<ServicePoint>> trips, TravelMode mode, double... theirs) {
        double sum = 0;
        for (int i = 0; i < theirs.length; i++) {
            Isochrone ours = isochrone(ROTTERDAM, trips.get(i).getFirst(), mode);
            sum += theirs[i] / ours.timeTo(trips.get(i).getLast().place()).getInUnit(Duration.Unit.min);
        }
        return sum / theirs.length;
    }

    @Test
    public void testTheMaps() {
        assertNotNull(reachMap(ROTTERDAM, STATION, ON_FOOT));
        assertNotNull(routeMap(STATION, PIER));
    }

    private static List<String> streets(StreetGraph city, ServicePoint from, ServicePoint to, TravelMode mode) {
        return route(city, from, to, mode).stream().map(RoadSegment::name).toList();
    }

    private static void assertRoute(double kilometers, TravelMode mode) {
        List<RoadSegment> route = route(ROTTERDAM, STATION, PIER, mode);
        assertEquals(kilometers, route.stream().mapToDouble(street -> street.length().si).sum() / 1000, 0.005);
        // As long as the time to the last crossing
        double seconds = route.stream().mapToDouble(street -> seconds(street, mode)).sum();
        assertEquals(isochrone(ROTTERDAM, STATION, mode).timeTo(PIER.place()).si, seconds, 0.01);
        assertTrue(Set.copyOf(route.stream().map(RoadSegment::name).toList()).contains("Erasmusbrug"));
    }

    private static void assertMinutes(double expected, StreetGraph city, ServicePoint from, ServicePoint to, TravelMode mode) {
        assertEquals(expected, isochrone(city, from, mode).timeTo(to.place()).getInUnit(Duration.Unit.min), 0.05);
    }

    private static void assertReach(double squareKilometers, int schools, int shops, int doctors, int parks, StreetGraph city,
            ServicePoint start, TravelMode mode, double minutes) {
        Isochrone isochrone = isochrone(city, start, mode);
        Duration longest = minutes(minutes);
        assertEquals(squareKilometers, isochrone.area(longest).getInUnit(Area.Unit.km2), 0.05);
        assertEquals(List.of(schools, shops, doctors, parks), List.of(count(SCHOOLS, isochrone, longest),
                count(SHOPS, isochrone, longest), count(DOCTORS, isochrone, longest), count(PARKS, isochrone, longest)));
    }

    @Test
    public void testYourOwnPlace() {
        assertReach(3.5, 15, 81, 6, 2, ROTTERDAM, POMPENBURG, ON_FOOT, 15);
        assertReach(1.3, 0, 0, 0, 0, ROTTERDAM, WAALHAVEN, ON_FOOT, 15);
    }
}
