package jquanta.geography.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in HowMuchWaterIsAShower. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class HowMuchWaterIsAShowerTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testWater() {
        Volume water = HowMuchWaterIsAShower.water(new Area(3, Area.Unit.m2), new Length(2, Length.Unit.mm));

        assertNotNull(water, "water still returns null");
        assertEquals(6, water.getInUnit(Volume.Unit.L), 1e-9);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testHowMany() {
        assertEquals(4, HowMuchWaterIsAShower.howMany(new Volume(12, Volume.Unit.m3), new Volume(3, Volume.Unit.m3)), 1e-9);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testTimeInTheMeuse() {
        Duration time = HowMuchWaterIsAShower.timeInTheMeuse(new Volume(6620, Volume.Unit.m3));

        assertNotNull(time, "timeInTheMeuse still returns null");
        assertEquals(2, time.si, 1e-9);
    }
}
