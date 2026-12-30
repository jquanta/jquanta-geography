package jquanta.geography.exercises.level2;

import jquanta.geography.elections.VotingArea;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static jquanta.geography.exercises.level2.WhoDrawsTheBorders.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhoDrawsTheBordersAnswersTest {

    private static final Map<String, Integer> FOR_HARRIS = search(HARRIS, 2, 40_000, new Random(5));

    @Test
    public void testTheCounties() {
        assertEquals(99, COUNTIES.size());
        assertEquals(COUNTIES.keySet(), REAL.keySet());
        NEIGHBORS.forEach((county, neighbors) -> neighbors.forEach(neighbor ->
                assertTrue(NEIGHBORS.get(neighbor).contains(county), county + " and " + neighbor)));
        assertTrue(isConnected(COUNTIES.keySet()));
        double all = totalVotes(COUNTIES.keySet());
        assertEquals("55.7%", percent(COUNTIES.values().stream().mapToInt(county -> county.votes(TRUMP)).sum() / all));
        assertEquals("42.5%", percent(COUNTIES.values().stream().mapToInt(county -> county.votes(HARRIS)).sum() / all));
    }

    @Test
    public void testTheRealMap() {
        testTheTable(REAL, new int[] {20, 22, 21, 36}, List.of("53.3%", "54.1%", "51.3%", "64.8%"),
                List.of("44.9%", "44.2%", "46.9%", "33.5%"));
        assertEquals(4, districtsOf(REAL, TRUMP));
        assertTrue(isAllowed(REAL));
        assertEquals("5.4%", percent(sizeDifference(REAL, 4)));
        assertTrue(totalVotes(countiesOf(REAL, 4)) < QUARTER);
    }

    @Test
    public void testTheMapForHarris() {
        testTheTable(FOR_HARRIS, new int[] {30, 15, 11, 43}, List.of("60.5%", "48.2%", "47.8%", "65.9%"),
                List.of("37.7%", "50.0%", "50.4%", "32.4%"));
        assertEquals(2, districtsOf(FOR_HARRIS, HARRIS));
        assertTrue(isAllowed(FOR_HARRIS));
    }

    private static void testTheTable(Map<String, Integer> plan, int[] counties, List<String> trump, List<String> harris) {
        for (int district = 1; district <= DISTRICTS; district++) {
            double all = totalVotes(countiesOf(plan, district));
            assertEquals(counties[district - 1], countiesOf(plan, district).size());
            assertEquals(trump.get(district - 1), percent(votes(plan, district, TRUMP) / all));
            assertEquals(harris.get(district - 1), percent(votes(plan, district, HARRIS) / all));
        }
    }

    @Test
    public void testTheWastedVotes() {
        assertEquals(110_000, wastedVotes(REAL, TRUMP), 500);
        assertEquals(707_000, wastedVotes(REAL, HARRIS), 500);
        assertEquals("36.6%", percent(efficiencyGap(REAL)));
        assertEquals(512_000, wastedVotes(FOR_HARRIS, TRUMP), 500);
        assertEquals(305_000, wastedVotes(FOR_HARRIS, HARRIS), 500);
        assertEquals("-12.6%", percent(efficiencyGap(FOR_HARRIS)));
    }

    @Test
    public void testTheRandomMaps() {
        List<Map<String, Integer>> maps = randomMaps(3_000, 100, new Random(1));
        assertEquals(2_837, maps.stream().filter(plan -> districtsOf(plan, HARRIS) == 0).count());
        assertEquals(163, maps.stream().filter(plan -> districtsOf(plan, HARRIS) == 1).count());
        // The real map is in the hill of the chart, and the other map is far outside of it
        double[] second = maps.stream().mapToDouble(plan -> leads(plan, HARRIS).get(1)).sorted().toArray();
        assertEquals(-12, second[0], 0.5);
        assertEquals(-5, second[second.length - 1], 0.5);
        double real = leads(REAL, HARRIS).get(1);
        assertEquals(-8.6, real, 0.05);
        double higher = Arrays.stream(second).filter(lead -> lead > real).count() / 3_000.0;
        assertTrue(higher > 0.2 && higher < 0.8);
        assertEquals(1.8, leads(FOR_HARRIS, HARRIS).get(1), 0.05);
        assertNotNull(secondBestChart(maps, FOR_HARRIS));
    }

    @Test
    public void testOtherRandomMaps() {
        List<Map<String, Integer>> maps = randomMaps(3_000, 100, new Random(2));
        assertEquals(288, maps.stream().filter(plan -> districtsOf(plan, HARRIS) == 1).count());
        assertTrue(maps.stream().noneMatch(plan -> districtsOf(plan, HARRIS) > 1));
    }

    @Test
    public void testTheExtraChallenges() {
        assertNull(search(HARRIS, 3, 40_000, new Random(1)));
        List<VotingArea> wisconsin = VotingArea.fromResources("/data/usa/census-bureau/counties.csv",
                "/data/usa/mit-election-lab/votes_2024.csv").stream().filter(county -> county.state().equals("Wisconsin")).toList();
        double all = wisconsin.stream().mapToInt(VotingArea::totalVotes).sum();
        assertEquals(0, wisconsin.stream().mapToInt(county -> county.votes(TRUMP) - county.votes(HARRIS)).sum() / all, 0.01);
    }

    @Test
    public void testTheMaps() {
        assertNotNull(districtMap("The real districts of Iowa", REAL));
        assertNotNull(districtMap("A map for Harris", FOR_HARRIS));
    }

    @Test
    public void testYourOwnMeasure() {
        assertEquals(222, NEIGHBORS.values().stream().mapToInt(List::size).sum() / 2);
        assertEquals(51, borderPairs(REAL));
        assertEquals(73, borderPairs(FOR_HARRIS));
        assertEquals(62, randomMaps(3_000, 100, new Random(1)).stream().mapToInt(WhoDrawsTheBorders::borderPairs).average()
                .orElseThrow(), 0.5);
        Map<String, Integer> neat = neatSearch(HARRIS, 2, 40, 40_000, new Random(1));
        assertEquals(40, borderPairs(neat));
        assertTrue(isAllowed(neat));
        assertEquals(2, districtsOf(neat, HARRIS));
    }

    @Test
    public void testWisconsin() {
        List<VotingArea> wisconsin = VotingArea.fromResources("/data/usa/census-bureau/counties.csv",
                "/data/usa/mit-election-lab/votes_2024.csv").stream().filter(county -> county.state().equals("Wisconsin")).toList();
        double all = wisconsin.stream().mapToInt(VotingArea::totalVotes).sum();
        assertEquals(72, wisconsin.size());
        assertEquals(49.6, 100 * wisconsin.stream().mapToInt(county -> county.votes(TRUMP)).sum() / all, 0.05);
        assertEquals(48.7, 100 * wisconsin.stream().mapToInt(county -> county.votes(HARRIS)).sum() / all, 0.05);
        // An eighth of the votes is 12.5%, so with whole counties, eight equal districts don't work
        VotingArea largest = wisconsin.stream().max(Comparator.comparingInt(VotingArea::totalVotes)).orElseThrow();
        assertEquals("Milwaukee County", largest.name());
        assertEquals(13.6, 100 * largest.totalVotes() / all, 0.05);
    }
}
