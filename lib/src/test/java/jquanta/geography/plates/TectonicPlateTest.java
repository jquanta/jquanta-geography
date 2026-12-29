package jquanta.geography.plates;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TectonicPlateTest {

    /** It turns one degree in a million years, around the north pole. */
    private static final TectonicPlate TOP = new TectonicPlate("Top", new GeoPlace(90, 0), 1);
    private static final Duration MILLION = DeepTime.millionYears(1);

    @Test
    public void testATurnAroundTheNorthPoleOnlyChangesTheLongitude() {
        check(50, 5, TOP.move(new GeoPlace(50, 4), MILLION));
        check(50, -6, TOP.move(new GeoPlace(50, 4), DeepTime.millionYears(-10)));
        check(90, 0, new GeoPlace(TOP.move(new GeoPlace(90, 0), MILLION).latitude(), 0));
    }

    @Test
    public void testThereAndBack() {
        GeoPlace honolulu = new GeoPlace(21.3, -157.9);
        for (TectonicPlate plate : TectonicPlate.ALL) {
            GeoPlace later = plate.move(honolulu, DeepTime.millionYears(80));
            check(21.3, -157.9, plate.move(later, DeepTime.millionYears(-80)));
        }
    }

    @Test
    public void testSpeedAndCourse() {
        // At the equator, one degree is 111.2 km. In a million years, that is 11.12 cm a year
        GeoPlace equator = new GeoPlace(0, 20);
        assertEquals(11.12, centimetersAYear(TOP.speed(equator)), 0.01);
        assertEquals(90, TOP.course(equator).getInUnit(Angle.Unit.deg), 1e-9);
        assertEquals(11.12 / 2, centimetersAYear(TOP.speed(new GeoPlace(60, 20))), 0.01);
        assertEquals(0, TOP.speed(TOP.pole()).si(), 1e-15);
        assertEquals(111.2, TOP.distance(equator, MILLION).getInUnit(Length.Unit.km), 0.1);
    }

    @Test
    public void testTheSpeedFitsTheMovement() {
        GeoPlace delhi = new GeoPlace(28.6, 77.2);
        Length moved = delhi.distanceTo(TectonicPlate.INDIA.move(delhi, MILLION));
        assertEquals(1, moved.si() / TectonicPlate.INDIA.distance(delhi, MILLION).si(), 1e-3);
    }

    @Test
    public void testSpeedSeenFromAnotherPlate() {
        TectonicPlate other = new TectonicPlate("Other", new GeoPlace(-90, 0), 1);
        GeoPlace equator = new GeoPlace(0, 20);
        assertEquals(0, TOP.speedSeenFrom(TOP, equator).si(), 1e-15);
        assertEquals(22.24, centimetersAYear(TOP.speedSeenFrom(other, equator)), 0.01);
    }

    /** The paper gives these speeds for the plates, and satellites measure nearly the same. */
    @Test
    public void testRealPlaces() {
        assertEquals(6.9, centimetersAYear(TectonicPlate.PACIFIC.speed(new GeoPlace(21.31, -157.86))), 0.05);
        assertEquals(5.4, centimetersAYear(TectonicPlate.INDIA.speed(new GeoPlace(28.61, 77.21))), 0.05);
    }

    @Test
    public void testAnAreaKeepsItsShape() {
        GeoPolygon square = GeoPolygon.of(new GeoPlace(0, 0), new GeoPlace(0, 10), new GeoPlace(10, 10), new GeoPlace(10, 0));
        GeoPolygon moved = TOP.move(square, DeepTime.millionYears(30));
        assertTrue(moved.contains(new GeoPlace(5, 35)));
        assertFalse(moved.contains(new GeoPlace(5, 5)));
    }

    @Test
    public void testDeepTime() {
        assertEquals(130, DeepTime.inMillionYears(DeepTime.millionYears(130)), 1e-9);
        assertEquals(1e6 * 365.25 * 24 * 3600, DeepTime.MILLION_YEARS.si(), 1);
    }

    private static double centimetersAYear(Speed speed) {
        return speed.si() * 365.25 * 24 * 3600 * 100;
    }

    private static void check(double latitude, double longitude, GeoPlace place) {
        assertEquals(latitude, place.latitude(), 1e-9);
        assertEquals(longitude, place.longitude(), 1e-9);
    }
}
