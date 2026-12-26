package jquanta.geography.exercises.level1;

import jquanta.common.maps.GeoPlace;
import jquanta.geography.transport.ShippingRoute;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in AroundAfrica. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class AroundAfricaTest {

    /** A quarter of the way around the Earth, along the equator, and back. */
    private static final ShippingRoute THERE_AND_BACK = new ShippingRoute("There and back",
            List.of(new GeoPlace(0, 0), new GeoPlace(0, 30), new GeoPlace(0, 90), new GeoPlace(0, 0)));

    private static final Speed FAST = new Speed(21, Speed.Unit.kt);
    private static final Speed HALF_AS_FAST = new Speed(10.5, Speed.Unit.kt);
    /** At 21 knots, a ship sails 2 x 24 x 21 = 1008 nautical miles in two days. */
    private static final Length TWO_DAYS_FAR = new Length(1008, Length.Unit.NM);

    @Disabled("Step 2: remove this line")
    @Test
    public void testSailedDistance() {
        Length distance = AroundAfrica.sailedDistance(THERE_AND_BACK);

        assertNotNull(distance, "sailedDistance still returns null");
        assertEquals(2 * 10_007.5, distance.getInUnit(Length.Unit.km), 1);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testSailingTime() {
        Duration time = AroundAfrica.sailingTime(TWO_DAYS_FAR, FAST);

        assertNotNull(time, "sailingTime still returns null");
        assertEquals(2, time.getInUnit(Duration.Unit.day), 0.001);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testFuelPerDay() {
        Mass fast = AroundAfrica.fuelPerDay(FAST);
        Mass halfAsFast = AroundAfrica.fuelPerDay(HALF_AS_FAST);

        assertNotNull(fast, "fuelPerDay still returns null");
        assertEquals(150, fast.getInUnit(Mass.Unit.t), 0.001);
        // Half as fast takes 8 times as little a day
        assertEquals(18.75, halfAsFast.getInUnit(Mass.Unit.t), 0.001);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testFuel() {
        Mass fast = AroundAfrica.fuel(TWO_DAYS_FAR, FAST);
        Mass halfAsFast = AroundAfrica.fuel(TWO_DAYS_FAR, HALF_AS_FAST);

        assertNotNull(fast, "fuel still returns null");
        assertEquals(300, fast.getInUnit(Mass.Unit.t), 0.001);
        // 8 times as little a day, but twice as many days
        assertEquals(75, halfAsFast.getInUnit(Mass.Unit.t), 0.001);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testSpeedFor() {
        Speed speed = AroundAfrica.speedFor(TWO_DAYS_FAR, new Duration(4, Duration.Unit.day));

        assertNotNull(speed, "speedFor still returns null");
        assertEquals(10.5, speed.getInUnit(Speed.Unit.kt), 0.001);
    }
}
