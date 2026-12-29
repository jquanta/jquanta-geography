package jquanta.geography.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in HowMuchWaterIsAShower.
 */
public class HowMuchWaterIsAShowerTest {

    @Test
    public void testWater() {
        Volume water = HowMuchWaterIsAShower.water(new Area(3, Area.Unit.m2), new Length(2, Length.Unit.mm));

        assertNotNull(water, "water still returns null");
        assertEquals(6, water.getInUnit(Volume.Unit.L), 1e-9);
    }

    @Test
    public void testHowMany() {
        assertEquals(4, HowMuchWaterIsAShower.howMany(new Volume(12, Volume.Unit.m3), new Volume(3, Volume.Unit.m3)), 1e-9);
    }

    @Test
    public void testTimeInTheMeuse() {
        Duration time = HowMuchWaterIsAShower.timeInTheMeuse(new Volume(6620, Volume.Unit.m3));

        assertNotNull(time, "timeInTheMeuse still returns null");
        assertEquals(2, time.si, 1e-9);
    }
}
