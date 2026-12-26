package jquanta.geography.exercises.level3;

import jquanta.common.maps.GeoPlace;
import jquanta.geography.transport.Isochrone;
import jquanta.geography.transport.RoadSegment;
import jquanta.geography.transport.StreetGraph;
import jquanta.geography.transport.TravelMode;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static jquanta.geography.exercises.level3.FifteenMinutes.*;
import static jquanta.geography.transport.TravelMode.*;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in FifteenMinutes. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class FifteenMinutesTest {

    private static final double NEVER = Double.POSITIVE_INFINITY;

    @Disabled("Step 1: remove this line")
    @Test
    public void testSpeed() {
        RoadSegment street = street(0, 1, 100, 50, ON_FOOT, BIKE, CAR);

        assertNotNull(speed(street, ON_FOOT), "speed still returns null");
        assertEquals(WALKING.si, speed(street, ON_FOOT).si, 1e-9);
        assertEquals(CYCLING.si, speed(street, BIKE).si, 1e-9);
        assertEquals(50 * PART_OF_LIMIT, speed(street, CAR).getInUnit(Speed.Unit.km_h), 1e-9);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testSeconds() {
        // 5 kilometers per hour is 5,000 meters in 3,600 seconds
        assertEquals(72, seconds(street(0, 1, 100, 50, ON_FOOT), ON_FOOT), 0.01);
        assertEquals(24, seconds(street(0, 1, 100, 50, BIKE), BIKE), 0.01);
        assertEquals(12, seconds(street(0, 1, 100, 50, CAR), CAR), 0.01);
    }

    /** The village of the picture: A is 0, B is 1, C is 2 and D is 3. */
    @Disabled("Step 2: remove this line")
    @Test
    public void testSecondsFrom() {
        double minute = WALKING.si * 60;
        StreetGraph village = city(4, both(0, 1, 2 * minute), both(0, 2, 5 * minute), both(1, 2, 2 * minute),
                both(2, 3, minute), both(1, 3, 6 * minute));

        double[] seconds = secondsFrom(village, 0, ON_FOOT);

        assertNotNull(seconds, "secondsFrom still returns null");
        assertArrayEquals(new double[]{0, 120, 240, 300}, seconds, 0.01);
        assertArrayEquals(new double[]{300, 180, 60, 0}, secondsFrom(village, 3, ON_FOOT), 0.01);
    }

    /** From 0 to 1 is a path for walkers, and from 1 to 2 a one-way street for cars. */
    @Disabled("Step 2: remove this line")
    @Test
    public void testNotEveryStreetIsForYou() {
        StreetGraph city = city(3, both(0, 1, 100), List.of(street(1, 2, 100, 50, CAR)));

        double[] walk = secondsFrom(city, 0, ON_FOOT);

        assertNotNull(walk, "secondsFrom still returns null");
        assertArrayEquals(new double[]{0, 72, NEVER}, walk, 0.01);
        assertArrayEquals(new double[]{NEVER, 0, 12}, secondsFrom(city, 1, CAR), 0.01);
        assertArrayEquals(new double[]{NEVER, NEVER, 0}, secondsFrom(city, 2, CAR), 0.01);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testToThePier() {
        assertEquals(35.2, isochrone(ROTTERDAM, STATION, ON_FOOT).timeTo(PIER.place()).getInUnit(Duration.Unit.min), 0.1);
    }

    /** Somebody who is everywhere at once, and somebody who can't go anywhere. */
    @Disabled("Step 4: remove this line")
    @Test
    public void testCount() {
        double[] seconds = new double[ROTTERDAM.size()];
        assertEquals(SCHOOLS.size(), count(SCHOOLS, new Isochrone(ROTTERDAM, ON_FOOT, seconds), QUARTER));
        Arrays.fill(seconds, NEVER);
        assertEquals(0, count(SCHOOLS, new Isochrone(ROTTERDAM, ON_FOOT, seconds), QUARTER));
    }

    private static RoadSegment street(int from, int to, double meters, double limit, TravelMode... modes) {
        return new RoadSegment(from, to, new Length(meters, Length.Unit.m), Set.of(modes), new Speed(limit, Speed.Unit.km_h), "");
    }

    /** A path for walkers, there and back. */
    private static List<RoadSegment> both(int one, int other, double meters) {
        return List.of(street(one, other, meters, 0, ON_FOOT), street(other, one, meters, 0, ON_FOOT));
    }

    @SafeVarargs
    private static StreetGraph city(int crossings, List<RoadSegment>... streets) {
        List<GeoPlace> places = new ArrayList<>();
        for (int i = 0; i < crossings; i++) {
            places.add(new GeoPlace(51.9, 4.4 + i * 0.01));
        }
        return new StreetGraph(places, Arrays.stream(streets).flatMap(List::stream).toList());
    }
}
