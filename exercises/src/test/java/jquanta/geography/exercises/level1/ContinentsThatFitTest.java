package jquanta.geography.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in ContinentsThatFit. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class ContinentsThatFitTest {

    private static final Speed SLOW = new Speed(2, Speed.Unit.m_s);

    @Disabled("Step 2: remove this line")
    @Test
    public void testInOneYear() {
        Length length = ContinentsThatFit.inOneYear(SLOW);

        assertNotNull(length, "inOneYear still returns null");
        assertEquals(2 * 365.25 * 24 * 3600, length.si, 1);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testTime() {
        Duration time = ContinentsThatFit.time(new Length(10, Length.Unit.m), SLOW);

        assertNotNull(time, "time still returns null");
        assertEquals(5, time.si, 1e-9);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testDistance() {
        Length now = ContinentsThatFit.distance(0);
        Length before = ContinentsThatFit.distance(100);

        assertNotNull(now, "distance still returns null");
        assertEquals(5079, now.getInUnit(Length.Unit.km), 1);
        assertEquals(1964, before.getInUnit(Length.Unit.km), 1, "Did both places move, and did they go back in time?");
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testClosest() {
        assertEquals(161, ContinentsThatFit.closest());
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testSpeed() {
        Speed speed = ContinentsThatFit.speed(new Length(10, Length.Unit.m), new Duration(5, Duration.Unit.s));

        assertNotNull(speed, "speed still returns null");
        assertEquals(2, speed.si, 1e-9);
    }
}
