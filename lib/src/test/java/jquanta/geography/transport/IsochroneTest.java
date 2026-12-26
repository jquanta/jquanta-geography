package jquanta.geography.transport;

import jquanta.common.maps.GeoGrid;
import jquanta.common.maps.GeoPlace;
import org.djunits.quantity.Area;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Speed;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static jquanta.geography.transport.TravelMode.*;
import static org.junit.jupiter.api.Assertions.*;

public class IsochroneTest {

    /** Three crossings of one long street from west to east, 1,000 meters apart, and two far away to make the map larger. */
    private static final StreetGraph CITY = new StreetGraph(List.of(place(0, 0), place(1_000, 0), place(2_000, 0),
            place(-500, -500), place(2_500, 500)),
            List.of(street(0, 1, ON_FOOT), street(1, 2, ON_FOOT), street(3, 4, CAR)));
    private static final double NEVER = Double.POSITIVE_INFINITY;
    private static final Isochrone WALK = new Isochrone(CITY, ON_FOOT, new double[]{0, 720, 1_440, NEVER, NEVER});

    @Test
    public void testTheTimeToAPlace() {
        assertEquals(12, WALK.timeTo(place(900, 40)).getInUnit(Duration.Unit.min), 1e-9);
        assertTrue(WALK.reaches(place(900, 40), minutes(12)));
        assertFalse(WALK.reaches(place(900, 40), minutes(11.9)));
        // Nobody walks to the far places, so the closest crossing for walkers counts
        assertEquals(0, WALK.timeTo(place(-500, -500)).si, 1e-9);
        assertTrue(Double.isInfinite(new Isochrone(CITY, CAR, new double[]{0, 0, 0, 0, NEVER}).timeTo(place(2_500, 500)).si));
    }

    /** A circle of 100 meters around every crossing has a color. */
    @Test
    public void testTheMap() {
        GeoGrid grid = WALK.minutes(minutes(15));
        assertEquals(0, grid.valueAt(place(0, 0)), 1e-9);
        assertEquals(12, grid.valueAt(place(1_000, 50)), 1e-9);
        assertTrue(Double.isNaN(grid.valueAt(place(1_000, 150))));
        assertTrue(Double.isNaN(grid.valueAt(place(500, 0))));
        // Too far for 15 minutes
        assertTrue(Double.isNaN(grid.valueAt(place(2_000, 0))));
        assertEquals(24, WALK.minutes(minutes(24)).valueAt(place(2_000, 0)), 1e-9);
    }

    @Test
    public void testTheArea() {
        // In squares of 50 meters, a circle isn't exactly round
        double circle = Math.PI * 100 * 100;
        assertEquals(circle, WALK.area(minutes(1)).si, 0.25 * circle);
        assertEquals(3 * circle, WALK.area(minutes(24)).getInUnit(Area.Unit.m2), 0.25 * 3 * circle);
    }

    @Test
    public void testOneTimeForEveryCrossing() {
        assertThrows(IllegalArgumentException.class, () -> new Isochrone(CITY, ON_FOOT, new double[]{0, 1}));
        double[] seconds = {0, 720, 1_440, NEVER, NEVER};
        Isochrone isochrone = new Isochrone(CITY, ON_FOOT, seconds);
        seconds[0] = 500;
        assertEquals(0, isochrone.timeTo(place(0, 0)).si, 1e-9);
    }

    /** So many meters east and north of a place in Rotterdam. */
    private static GeoPlace place(double east, double north) {
        double height = Math.toDegrees(1 / GeoPlace.EARTH_RADIUS.si);
        return new GeoPlace(51.92 + north * height, 4.47 + east * height / Math.cos(Math.toRadians(51.92)));
    }

    private static RoadSegment street(int from, int to, TravelMode mode) {
        return new RoadSegment(from, to, new Length(1_000, Length.Unit.m), Set.of(mode), new Speed(50, Speed.Unit.km_h), "");
    }

    private static Duration minutes(double minutes) {
        return new Duration(minutes, Duration.Unit.min);
    }
}
