package jquanta.geography.exercises.level1;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.geography.exercises.level1.GreenlandAndAfrica.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class GreenlandAndAfricaAnswersTest {

    private static final int GREENLAND_SQUARES = countSquares(GREENLAND, MERCATOR);
    private static final int AFRICA_SQUARES = countSquares(AFRICA, MERCATOR);

    @Test
    public void testTheRealSizes() {
        assertMillions(2.19, GREENLAND.area());
        assertMillions(29.98, AFRICA.area());
        assertEquals(13.7, timesAsLarge(AFRICA.area(), GREENLAND.area()), 0.05);
    }

    @Test
    public void testBooksGiveAboutTheSameSizes() {
        assertEquals(1, timesAsLarge(GREENLAND.area(), new Area(2_166_086, Area.Unit.km2)), 0.015);
        assertEquals(1, timesAsLarge(AFRICA.area(), new Area(30_300_000, Area.Unit.km2)), 0.015);
    }

    @Test
    public void testTheSquaresOnTheMaps() {
        assertEquals(8_919, GREENLAND_SQUARES);
        assertEquals(8_230, AFRICA_SQUARES);
        int greenland = countSquares(GREENLAND, EQUAL_AREA);
        int africa = countSquares(AFRICA, EQUAL_AREA);
        assertEquals(519, greenland);
        assertEquals(7_378, africa);
        assertEquals(14.2, (double) africa / greenland, 0.05);
        assertEquals(394_000, Math.pow(Math.round(MERCATOR.width() / SIDE), 2), 500);
    }

    @Test
    public void testTheSizesOnTheMap() {
        assertEquals(4_059, areaOnMap(1).getInUnit(Area.Unit.km2), 0.5);
        assertEquals(64 * 64, areaOnMap(1).getInUnit(Area.Unit.km2), 50);
        Area greenland = areaOnMap(GREENLAND_SQUARES);
        Area africa = areaOnMap(AFRICA_SQUARES);
        assertMillions(36.20, greenland);
        assertMillions(33.41, africa);
        assertEquals(16.5, timesAsLarge(greenland, GREENLAND.area()), 0.05);
        assertEquals(1.1, timesAsLarge(africa, AFRICA.area()), 0.05);
    }

    @Test
    public void testTheHigherTheLarger() {
        assertEquals(2, timesTooLarge(45), 0.001);
        assertEquals(10.5, timesTooLarge(72), 0.05);
        assertEquals(33, timesTooLarge(80), 0.5);
        // The library has the same formula
        assertEquals(MERCATOR.stretch(new GeoPlace(52, 5)).area(), timesTooLarge(52), 1e-9);
        assertNotNull(chart());
    }

    @Test
    public void testTheExtraChallenges() {
        GeoPolygon moved = moved(GREENLAND, new GeoPlace(72, -40), new GeoPlace(5, 20));
        assertMillions(2.19, moved.area());
        assertEquals(559, countSquares(moved, MERCATOR));
        assertEquals(2.6, timesTooLarge(52), 0.05);
        assertEquals(87, countSquares(GREENLAND, MERCATOR, 0.1));
        assertEquals(79, countSquares(AFRICA, MERCATOR, 0.1));
        int greenland = countSquares(GREENLAND, EQUIRECTANGULAR);
        int africa = countSquares(AFRICA, EQUIRECTANGULAR);
        assertEquals(2_069, greenland);
        assertEquals(7_776, africa);
        assertEquals(3.8, (double) africa / greenland, 0.05);
        for (GeoPlace place : moved.rings().getFirst().places()) {
            assertTrue(AFRICA.contains(place), place + " is not in Africa");
        }
    }

    @Test
    public void testTheCountries() {
        GeoPolygon norway = country("norway");
        GeoPolygon nigeria = country("nigeria");
        GeoPolygon algeria = country("algeria");
        assertMillions(0.38, norway.area());
        assertMillions(0.91, nigeria.area());
        assertMillions(2.32, algeria.area());
        assertEquals(843, countSquares(norway, MERCATOR));
        assertEquals(231, countSquares(nigeria, MERCATOR));
        assertEquals(2.4, timesAsLarge(nigeria.area(), norway.area()), 0.05);
        assertEquals(12, (double) GREENLAND_SQUARES / countSquares(algeria, MERCATOR), 0.5);
    }

    private static void assertMillions(double expected, Area actual) {
        assertEquals(expected, actual.getInUnit(Area.Unit.km2) / 1_000_000, 0.005);
    }
}
