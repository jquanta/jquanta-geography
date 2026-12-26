package jquanta.geography.exercises.level2;

import jquanta.common.maps.GeoPlace;
import jquanta.geography.water.ElevationGrid.Square;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static jquanta.geography.exercises.level2.BelowTheStorm.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class BelowTheStormAnswersTest {

    @Test
    public void testTheCountry() {
        assertEquals(139_000, COUNTRY.land().size());
        assertEquals(17_735_045, COUNTRY.people(COUNTRY.land()));
        Comparator<Square> byHeight = Comparator.comparingDouble(square -> COUNTRY.height(square).si);
        assertEquals(-6.5, COUNTRY.height(COUNTRY.land().stream().min(byHeight).orElseThrow()).si, 1e-9);
        assertEquals(295.8, COUNTRY.height(COUNTRY.land().stream().max(byHeight).orElseThrow()).si, 1e-9);
    }

    @Test
    public void testBelowTheSea() {
        assertSquares("25.6%", 8_903, 4_579_575, below(TODAY));
        assertSquares("37.9%", 13_185, 7_478_555, below(meters(1)));
    }

    @Test
    public void testReachedByTheSea() {
        assertSquares("23.4%", 8_119, 3_982_595, flooded(TODAY));
        assertSquares("36.7%", 12_752, 7_379_945, flooded(meters(1)));
        Set<Square> dry = below(TODAY);
        dry.removeAll(flooded(TODAY));
        assertSquares("2.3%", 784, 596_980, dry);
        // Everything that gets wet, is water or low
        assertTrue(flooded(TODAY).stream().allMatch(square -> canBeWet(square, TODAY)));
    }

    @Test
    public void testLowButDryPlaces() {
        for (GeoPlace place : List.of(new GeoPlace(51.857, 4.539), new GeoPlace(53.209, 6.370),
                new GeoPlace(51.516, 3.601))) {
            Square square = COUNTRY.squareAt(place);
            assertTrue(below(TODAY).contains(square), place + " is not low");
            assertFalse(flooded(TODAY).contains(square), place + " is not dry");
        }
    }

    @Test
    public void testOtherHeightsOfTheSea() {
        assertEquals("27.3%", percent(flooded(meters(0.26))));
        assertEquals("40.2%", percent(flooded(meters(1.24))));
        assertEquals("47.3%", percent(flooded(meters(2.5))));
        // Above 2 meters, the two lines of the chart are nearly the same
        for (double height = 2; height <= 20; height++) {
            assertEquals(percentOfLand(below(meters(height))), percentOfLand(flooded(meters(height))), 0.4);
        }
    }

    @Test
    public void testTheStorm() {
        Set<Square> wet = flooded(STORM);
        assertSquares("54.0%", 18_754, 10_898_010, wet);
        long deep = wet.stream().filter(COUNTRY::isLand).filter(square -> COUNTRY.height(square).si < STORM.si - 2).count();
        assertEquals(89, 100.0 * deep / wet.stream().filter(COUNTRY::isLand).count(), 0.5);
        // The sea at Hoek van Holland was lower
        assertEquals("52.1%", percent(flooded(meters(3.85))));
    }

    @Test
    public void testExtraChallenges() {
        assertSquares("7.0%", 2_437, 738_520, flooded(meters(-1)));
        assertSquares("98.2%", 34_137, 17_374_980, flooded(meters(70)));
        assertEquals(List.of(0.3, 1.2, 4.6, 5.3, 56.3),
                List.of("Rotterdam", "Amsterdam", "Utrecht", "Groningen", "Maastricht").stream()
                        .map(town -> floodHeight(place(town)).si).toList());
    }

    @Test
    public void testTheWindows() {
        assertNotNull(heightMap());
        assertNotNull(floodMap());
        assertNotNull(areaChart());
        assertNotNull(depthMap("Low", new HashSet<>(below(TODAY)), TODAY));
    }

    private static void assertSquares(String part, double km2, int people, Set<Square> squares) {
        assertEquals(part, percent(squares));
        assertEquals(km2, COUNTRY.area(squares).getInUnit(Area.Unit.km2), 0.5);
        assertEquals(people, COUNTRY.people(squares));
    }
}
