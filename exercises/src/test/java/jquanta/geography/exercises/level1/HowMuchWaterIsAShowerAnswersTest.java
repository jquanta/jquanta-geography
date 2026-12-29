package jquanta.geography.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.geography.exercises.level1.HowMuchWaterIsAShower.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class HowMuchWaterIsAShowerAnswersTest {

    @Test
    public void testStep1And2() {
        assertEquals(1, water(new Area(1, Area.Unit.m2), millimeters(1)).getInUnit(Volume.Unit.L), 1e-9);
        Volume shower = water(SCHOOLYARD, millimeters(20));
        assertEquals(40, shower.si, 1e-9);
        assertEquals(267, howMany(shower, BATHTUB), 0.5);
    }

    @Test
    public void testStep3() {
        Volume storm = water(VALLEY, millimeters(194));
        assertEquals(135, storm.si / 1e6, 0.5);
        assertEquals(54_000, howMany(storm, SWIMMING_POOL), 50);
        assertEquals(11.3, timeInTheMeuse(storm).getInUnit(Duration.Unit.h), 0.05);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(320, howMany(water(new Area(60, Area.Unit.m2), millimeters(800)), BATHTUB), 1e-6);
    }
}
