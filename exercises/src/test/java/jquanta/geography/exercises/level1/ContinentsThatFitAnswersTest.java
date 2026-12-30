package jquanta.geography.exercises.level1;

import jquanta.geography.plates.DeepTime;
import jquanta.geography.plates.TectonicPlate;
import jquanta.common.maps.GeoPlace;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.geography.exercises.level1.ContinentsThatFit.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class ContinentsThatFitAnswersTest {

    private static final Length OCEAN = CAMEROON.distanceTo(BRAZIL);
    private static final Speed APART = SOUTH_AMERICA.speedSeenFrom(AFRICA, BRAZIL);

    @Test
    public void testStep1To3() {
        assertEquals(5079, km(OCEAN), 0.5);
        assertEquals(3.1, centimeters(inOneYear(APART)), 0.05);
        assertEquals(2.4, inOneYear(APART).scaleBy(80).si, 0.05);
        assertEquals(166, DeepTime.inMillionYears(time(OCEAN, APART)), 0.5);
    }

    @Test
    public void testStep4() {
        assertEquals(3547, km(distance(50)), 0.5);
        assertEquals(1964, km(distance(100)), 0.5);
        assertEquals(354, km(distance(150)), 0.5);
        assertEquals(1291, km(distance(200)), 0.5);
        assertEquals(161, closest());
        assertEquals(78, km(distance(161)), 0.5);
        assertNotNull(map(closest()));
    }

    @Test
    public void testStep5() {
        double real = centimeters(inOneYear(speed(OCEAN, DeepTime.millionYears(130))));
        assertEquals(3.9, real, 0.05);
        // "Only about a quarter wrong"
        assertEquals(1.25, real / centimeters(inOneYear(APART)), 0.05);
    }

    @Test
    public void testStep6() {
        double greenland = centimeters(inOneYear(TectonicPlate.NORTH_AMERICA.speedSeenFrom(TectonicPlate.EURASIA,
                new GeoPlace(70, -22))));
        assertEquals(1.7, greenland, 0.05);
        assertEquals(600, 1100 / greenland, 50);
        // One second of a clock is 160 meters at 70 degrees north
        assertEquals(160, GeoPlace.EARTH_RADIUS.si * Math.cos(Math.toRadians(70)) * 2 * Math.PI / 86_164, 2);
    }

    /** Four other pairs on the same coasts. */
    @Test
    public void testOtherPlacesGiveAnotherAnswer() {
        assertEquals(168, closestFor(new GeoPlace(-13, -38.5), new GeoPlace(-2, 9.6)));
        assertEquals(183, closestFor(new GeoPlace(-23, -42), new GeoPlace(-12.5, 13.5)));
        assertEquals(195, closestFor(new GeoPlace(-29, -49.5), new GeoPlace(-18.5, 12)));
        assertEquals(216, closestFor(new GeoPlace(-34.9, -54.9), new GeoPlace(-22.5, 14.5)));
    }

    @Test
    public void testExtraChallenges() {
        GeoPlace losAngeles = new GeoPlace(34.05, -118.24);
        Speed california = TectonicPlate.PACIFIC.speedSeenFrom(TectonicPlate.NORTH_AMERICA, losAngeles);
        assertEquals(5.0, centimeters(inOneYear(california)), 0.05);
        assertEquals(11, DeepTime.inMillionYears(time(losAngeles.distanceTo(new GeoPlace(37.77, -122.42)), california)), 0.5);
        town(2.2, 47, TectonicPlate.EURASIA, new GeoPlace(52.37, 4.90));
        town(1.7, 279, TectonicPlate.NORTH_AMERICA, new GeoPlace(40.71, -74.01));
        town(6.9, 298, TectonicPlate.PACIFIC, new GeoPlace(21.31, -157.86));
    }

    private static void town(double centimeters, double course, TectonicPlate plate, GeoPlace place) {
        assertEquals(centimeters, centimeters(inOneYear(plate.speed(place))), 0.05);
        assertEquals(course, plate.course(place).getInUnit(Angle.Unit.deg), 0.5);
    }

    private static int closestFor(GeoPlace america, GeoPlace africa) {
        int best = 0;
        double shortest = Double.MAX_VALUE;
        for (int million = 0; million <= 250; million++) {
            Duration back = DeepTime.millionYears(-million);
            double distance = SOUTH_AMERICA.move(america, back).distanceTo(AFRICA.move(africa, back)).si;
            if (distance < shortest) {
                shortest = distance;
                best = million;
            }
        }
        return best;
    }

    private static double km(Length length) {
        return length.getInUnit(Length.Unit.km);
    }

    @Test
    public void testTheFastestPlate() {
        double[] centimeters = {3.2, 1.2, 2.3, 2.5, 6.0, 7.0, 2.8, 7.2, 7.7, 6.2};
        for (int i = 0; i < TectonicPlate.ALL.size(); i++) {
            assertEquals(centimeters[i], centimeters(inOneYear(fastest(TectonicPlate.ALL.get(i)))), 0.051, TectonicPlate.ALL.get(i).name());
        }
        assertEquals(7.4, centimeters(inOneYear(TectonicPlate.NAZCA.speed(new GeoPlace(-27.12, -109.35)))), 0.05);
    }

    @Test
    public void testTheFuture() {
        assertEquals(6534, km(distance(-50)), 0.5);
        assertEquals(7881, km(distance(-100)), 0.5);
        assertNotNull(map(-100));
    }
}
