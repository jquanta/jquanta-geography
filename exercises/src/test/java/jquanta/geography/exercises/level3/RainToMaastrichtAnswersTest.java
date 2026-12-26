package jquanta.geography.exercises.level3;

import jquanta.geography.water.Watershed;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.geography.exercises.level3.RainToMaastricht.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class RainToMaastrichtAnswersTest {

    private static final double[] RIVER = river(BASINS, HOLE);

    @Test
    public void testRainAndRiver() {
        double[] rain = rain(BASINS);
        assertEquals("14 July 0:00", clock(top(rain)));
        for (int hour = 25; hour < HOURS; hour++) {
            assertTrue(rain[hour] <= rain[46], "The second shower is on " + clock(46));
        }
        assertEquals("14 July 22:00", clock(46));
        assertEquals("15 July 23:00", clock(top(MEASURED)));
        assertEquals(47, top(MEASURED) - 24);
        assertEquals(25, top(MEASURED) - 46);
        assertEquals(3306, highest(MEASURED), 0.5);
        assertEquals(List.of(194L, 138L, 133L, 129L, 99L, 119L),
                BASINS.stream().map(basin -> Math.round(basin.totalRain().getInUnit(Length.Unit.mm))).toList());
    }

    @Test
    public void testTheRainIsOverInTheEvening() {
        double[] rain = rain(BASINS);
        for (int hour = 67; hour < HOURS; hour++) {
            assertTrue(rain[hour] < 1, clock(hour));
        }
    }

    @Test
    public void testWhereTheRainWent() {
        assertEquals(1.30, cubicKilometersOfRain(), 0.005);
        assertEquals(1.04, cubicKilometers(MEASURED), 0.005);
        assertEquals(0.34, cubicKilometers(FRANCE), 0.005);
        assertEquals(0.53, partInRiver(), 0.005);
    }

    @Test
    public void testTheBucket() {
        assertBucket(0.01, 1.0, 0.8);
        assertBucket(0.03, 3.0, 1.4);
        assertBucket(0.1, 10.0, 0.8);
        // Half of it is out after 23 hours
        double[] out = bucket(shower(), 0.03);
        double sum = 0;
        for (int hour = 0; hour < 23; hour++) {
            assertTrue(sum < 50);
            sum += out[hour];
        }
        assertTrue(sum >= 50);
    }

    @Test
    public void testTheHole() {
        assertTop(2067, "16 July 4:00", river(BASINS, 0.01));
        assertTop(2821, "16 July 2:00", river(BASINS, 0.02));
        assertTop(3280, "15 July 23:00", river(BASINS, 0.03));
        assertTop(3706, "15 July 20:00", river(BASINS, 0.05));
        assertTop(4082, "15 July 5:00", river(BASINS, 0.1));
        assertEquals(0.03, HOLE);
        assertEquals(0.99, highest(RIVER) / highest(MEASURED), 0.005);
    }

    @Test
    public void testTheEastLater() {
        assertTop(3280, "15 July 23:00", river(eastLater(0), HOLE));
        assertTop(3418, "15 July 22:00", river(eastLater(6), HOLE));
        assertTop(3528, "15 July 23:00", river(eastLater(12), HOLE));
        assertTop(3582, "16 July 2:00", river(eastLater(18), HOLE));
        assertTop(3548, "16 July 5:00", river(eastLater(24), HOLE));
        assertEquals(1.09, highest(river(eastLater(18), HOLE)) / highest(RIVER), 0.005);

        List<Watershed> east = BASINS.stream().filter(basin -> EAST.contains(basin.name())).toList();
        List<Watershed> others = BASINS.stream().filter(basin -> !EAST.contains(basin.name())).toList();
        double[] fromEast = river(east, HOLE);
        for (int hour = 0; hour < HOURS; hour++) {
            fromEast[hour] -= FRANCE[hour];
        }
        assertEquals("15 July 7:00", clock(top(fromEast)));
        assertEquals("16 July 3:00", clock(top(river(others, HOLE))));
    }

    @Test
    public void testHowEarlyYouKnow() {
        assertWarning(2000, "14 July 11:00", "15 July 1:00", 14);
        assertWarning(2500, "14 July 19:00", "15 July 10:00", 15);
        assertWarning(3000, "15 July 7:00", "15 July 16:00", 9);

        assertEquals(2543, highest(river(until(24 + 20), HOLE)), 0.5);
        assertEquals(3041, highest(river(until(48 + 8), HOLE)), 0.5);
        assertEquals(3238, highest(river(until(48 + 14), HOLE)), 0.5);
        assertEquals(3280, highest(river(until(48 + 20), HOLE)), 0.5);
    }

    @Test
    public void testRoomForTheRiver() {
        assertEquals(17, millionsAbove(MEASURED, 3000), 0.5);
        assertEquals(76, millionsAbove(MEASURED, 2500), 0.5);
        assertEquals(155, millionsAbove(MEASURED, 2000), 0.5);
        assertEquals(1.6, millionsAbove(MEASURED, 3000) / 10.4, 0.05);
        assertEquals(0.09, 1 - 3000 / highest(MEASURED), 0.005);
    }

    @Test
    public void testWhoMakesTheFlood() {
        int top = top(RIVER);
        assertEquals(List.of(261L, 304L, 467L, 370L, 604L, 661L),
                BASINS.stream().map(basin -> Math.round(atMaastricht(basin, HOLE)[top])).toList());
        assertEquals(614, FRANCE[top], 0.5);
        assertEquals(332, highest(atMaastricht(BASINS.getFirst(), HOLE)), 0.5);
    }

    @Test
    public void testAWarmerEarth() {
        double[] more = moreFromBelgium(RIVER, 1.1);
        assertTop(3547, "15 July 23:00", more);
        assertEquals(1.08, highest(more) / highest(RIVER), 0.005);
    }

    @Test
    public void testABetterBucket() {
        double[] sponge = withSponge(20, 0.025);
        assertTop(3251, "16 July 0:00", sponge);
        assertEquals("14 July 12:00", clock(36));
        assertEquals(1664, RIVER[36], 0.5);
        assertEquals(966, sponge[36], 0.5);
        assertEquals(970, MEASURED[36], 0.5);
        // No water got lost
        assertArrayEquals(RIVER, withSponge(0, HOLE), 1e-6);
    }

    @Test
    public void testTheMapAndTheCharts() {
        assertNotNull(rainMap());
        assertNotNull(rainAndRiver());
        assertNotNull(bucketChart(HOLE));
        assertNotNull(compare("Our river", RIVER));
    }

    private static double[] shower() {
        double[] shower = new double[HOURS];
        shower[0] = 100;
        return shower;
    }

    private static void assertBucket(double hole, double first, double afterADay) {
        double[] out = bucket(shower(), hole);
        assertEquals(first, out[0], 0.05);
        assertEquals(afterADay, out[24], 0.05);
    }

    private static void assertTop(double expected, String when, double[] flow) {
        assertEquals(expected, highest(flow), 0.5);
        assertEquals(when, clock(top(flow)));
    }

    private static void assertWarning(double limit, String known, String there, int hours) {
        assertEquals(known, clock(knownAt(limit)));
        assertEquals(there, clock(firstAbove(MEASURED, limit)));
        assertEquals(hours, firstAbove(MEASURED, limit) - knownAt(limit));
    }
}
