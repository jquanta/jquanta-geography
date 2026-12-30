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

    @Test
    public void testYourOwnSchoolyard() {
        Area schoolyard = rectangle(60, 45, new Length(0.7, Length.Unit.m));
        assertEquals(1323, schoolyard.si, 1e-6);
        assertEquals(26, water(schoolyard, millimeters(20)).si, 0.5);
        assertEquals(176, howMany(water(schoolyard, millimeters(20)), BATHTUB), 0.5);
        // Steps that are 5 cm longer make a difference of 15%
        assertEquals(1.15, rectangle(60, 45, new Length(0.75, Length.Unit.m)).si / schoolyard.si, 0.005);
    }
}
