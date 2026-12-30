package jquanta.geography.exercises.level2;

import jquanta.maths.voting.DivisorMethod;
import jquanta.maths.voting.Seats;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import static jquanta.geography.exercises.level2.AnotherParliament.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class AnotherParliamentAnswersTest {

    private static final List<String> LARGE = List.of("Labour", "Conservatives", "Reform UK", "Liberal Democrats", "Greens",
            "Scottish National Party");

    @Test
    public void testTheData() {
        assertEquals(28_809_340, VOTES.total());
        assertEquals(SEATS, REAL.total());
        assertEquals(12, REGIONS.size());
        assertEquals(SEATS, REGIONS.stream().mapToInt(Region::districts).sum());
        assertTrue(REGIONS.stream().filter(region -> region.districts() >= 57).count() > 6);
        // The regions add up to the whole country, but they don't have the others
        for (String party : VOTES.votes().keySet()) {
            long sum = REGIONS.stream().mapToLong(region -> region.votes().votes().getOrDefault(party, 0L)).sum();
            assertEquals(party.equals(OTHERS) ? 0 : VOTES.of(party), sum, party);
        }
        assertEquals(2.9, 100.0 * VOTES.of(OTHERS) / VOTES.total(), 0.05);
    }

    @Test
    public void testTheRealParliament() {
        assertSeats(REAL, 411, 121, 5, 72, 4, 9);
        List<Double> parts = List.of(33.7, 23.7, 14.3, 12.2, 6.4);
        List<Integer> prices = List.of(23_622, 56_437, 823_522, 48_877, 460_781);
        for (int i = 0; i < parts.size(); i++) {
            String party = LARGE.get(i);
            assertEquals(parts.get(i), 100.0 * VOTES.of(party) / VOTES.total(), 0.05, party);
            assertEquals(prices.get(i), (double) VOTES.of(party) / REAL.of(party), 0.5, party);
        }
        assertEquals(35, 823_522.0 / 23_622, 0.5);
        assertEquals(23.7, distance(REAL), 0.05);
    }

    @Test
    public void testTheLists() {
        assertSeats(netherlands(), 227, 160, 96, 82, 43, 17);
        assertSeats(germany(), 231, 162, 98, 84, 44, 17);
        assertSeats(denmark(SEATS), 228, 160, 97, 83, 43, 17);
        assertSeats(spain(), 235, 158, 96, 78, 40, 18);
        for (Seats<String> seats : List.of(netherlands(), germany(), denmark(SEATS), spain())) {
            assertEquals("nobody", majority(seats));
        }
        assertEquals(2.4, distance(netherlands()), 0.05);
        assertEquals(2.8, distance(germany()), 0.05);
        assertEquals(2.5, distance(denmark(SEATS)), 0.05);
        assertEquals(2.8, distance(spain()), 0.05);
        assertEquals(309, together(netherlands(), "Labour", "Liberal Democrats"));
    }

    @Test
    public void testTheSmallPartiesInGermany() {
        TreeSet<String> small = new TreeSet<>();
        germany().seats().forEach((party, seats) -> {
            if (seats > 0 && !LARGE.contains(party)) {
                small.add(party);
                assertFalse(reaches(party, 1), party);
            }
        });
        assertEquals(new TreeSet<>(List.of("Plaid Cymru", "Sinn Féin", "Democratic Unionists")), small);
        assertTrue(VOTES.of("Workers Party") < VOTES.of("Sinn Féin") && VOTES.of("Workers Party") > 0.99 * VOTES.of("Sinn Féin"));
        assertEquals(14, SEATS - together(germany(), LARGE.toArray(String[]::new)));
        assertEquals(22, SEATS - together(denmark(SEATS), LARGE.toArray(String[]::new)));
    }

    /** The others are missing in the regions. With all of them in one region, still nobody would fall below or above 3% anywhere. */
    @Test
    public void testTheOthersInTheRegions() {
        for (Region region : REGIONS) {
            long with = region.votes().total() + Math.round(1.5 * VOTES.of(OTHERS) * region.votes().total() / VOTES.total());
            region.votes().votes().forEach((party, votes) ->
                    assertEquals(100 * votes >= 3 * region.votes().total(), 100 * votes >= 3 * with, party + " in " + region.name()));
        }
    }

    @Test
    public void testScotlandAnswers() {
        assertEquals("Labour", majority(scotland(100)));
        assertEquals(16.5, distance(scotland(100)), 0.05);
        assertEquals(411, scotland(172).of("Labour"));
        assertEquals(822, scotland(172).total());
        assertEquals(7, distance(scotland(300)), 0.5);
        for (int extra = 520; extra <= 650; extra += 10) {
            assertEquals(2, distance(scotland(extra)), 0.15);
        }
        assertEquals(500, 650 * 56 / 73.0, 5);
    }

    @Test
    public void testTheAlabamaParadox() {
        Map<Integer, List<String>> found = new HashMap<>();
        for (int seats = SEATS; seats < 700; seats++) {
            Seats<String> before = denmark(seats);
            Seats<String> after = denmark(seats + 1);
            List<String> answers = new ArrayList<>();
            losers(before, after).forEach(party -> answers.add(party + " " + before.of(party) + " " + after.of(party)));
            if (!answers.isEmpty()) {
                found.put(seats, answers.stream().sorted().toList());
            }
            for (DivisorMethod method : DivisorMethod.values()) {
                assertEquals(List.of(), losers(method.divide(VOTES, seats), method.divide(VOTES, seats + 1)));
            }
        }
        assertEquals(Map.of(668, List.of("Scottish National Party 18 17"), 682, List.of("Greens 46 45"),
                686, List.of("Ulster Unionists 3 2"), 690, List.of("Ulster Unionists 3 2"),
                694, List.of("Democratic Unionists 5 4", "Ulster Unionists 3 2"), 696, List.of("Ulster Unionists 3 2")), found);
    }

    @Test
    public void testTheExtraChallenges() {
        assertEquals(352, together(netherlands(), "Labour", "Liberal Democrats", "Greens"));
        assertEquals(256, together(netherlands(), "Conservatives", "Reform UK"));
        Seats<String> closed = DivisorMethod.SAINTE_LAGUE.divide(VOTES.only(party -> !party.equals(OTHERS) && reaches(party, 5)), SEATS);
        assertSeats(closed, 242, 171, 103, 88, 46, 0);
    }

    /** The seats of the six parties in LARGE. */
    private static void assertSeats(Seats<String> seats, int... expected) {
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], seats.of(LARGE.get(i)), LARGE.get(i));
        }
    }

    @Test
    public void testEveryThreshold() {
        int[] parties = {15, 6, 6, 5, 5, 5, 5, 4, 4, 4, 4};
        for (int percent = 0; percent < parties.length; percent++) {
            assertEquals(parties[percent], parties(withThreshold(percent)), "At " + percent + "%");
        }
        assertSeats(withThreshold(0), 227, 160, 96, 82, 43, 17);
        for (int percent = 1; percent <= 2; percent++) {
            assertSeats(withThreshold(percent), 237, 166, 100, 85, 45, 17);
        }
        for (int percent = 3; percent <= 6; percent++) {
            assertEquals(withThreshold(5), withThreshold(percent));
        }
        for (int percent = 7; percent <= 10; percent++) {
            assertEquals(withThreshold(10), withThreshold(percent));
        }
        assertTrue(VOTES.of("Greens") > 1_800_000 && VOTES.of("Greens") < 1_900_000);
        assertSeats(withThreshold(5), 243, 170, 103, 88, 46, 0);
        assertSeats(withThreshold(10), 261, 184, 111, 94, 0, 0);
        assertEquals(2.4, distance(withThreshold(0)), 0.05);
        assertEquals(8.2, distance(withThreshold(10)), 0.05);
        // The votes that count for nothing: 2.9% without a threshold, and 16.1% with 10%
        assertEquals(2.9, percentLost(0), 0.05);
        assertEquals(16.1, percentLost(10), 0.05);
        assertNotNull(thresholdChart());
    }

    private static double percentLost(int threshold) {
        Seats<String> seats = withThreshold(threshold);
        long lost = VOTES.votes().keySet().stream().filter(party -> seats.of(party) == 0).mapToLong(VOTES::of).sum();
        return 100.0 * lost / VOTES.total();
    }
}
