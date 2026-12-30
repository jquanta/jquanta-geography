package jquanta.geography.exercises.level3;

import jquanta.maths.voting.DivisorMethod;
import jquanta.maths.voting.Seats;
import jquanta.maths.voting.Tally;
import jquanta.maths.voting.WeightedVote;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static jquanta.geography.exercises.level3.HowStrongIsLuxembourg.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class HowStrongIsLuxembourgAnswersTest {

    @Test
    public void testTheData() {
        assertEquals(27, PEOPLE.votes().size());
        assertEquals(453_849_003, PEOPLE.total());
        assertEquals(720, PARLIAMENT.total());
        assertEquals(17, COUNCIL_1958.values().stream().mapToInt(Integer::intValue).sum());
        assertEquals(58, COUNCIL_1973.values().stream().mapToInt(Integer::intValue).sum());
        assertTrue(MIDDLES.keySet().containsAll(PEOPLE.votes().keySet()));
        assertEquals(121, (double) PEOPLE.of("Germany") / PEOPLE.of(LUXEMBOURG), 0.5);
    }

    @Test
    public void testTheGroups() {
        List<Set<String>> groups = groups(COUNCIL_1958.keySet());
        assertEquals(64, Set.copyOf(groups).size());
        assertEquals(14, groups.stream().filter(group -> passes(group, COUNCIL_1958, NEEDED_1958)).count());
        assertTrue(1 << 27 > 134_000_000);
    }

    @Test
    public void testTheOldCouncils() {
        assertDecides(COUNCIL_1958, NEEDED_1958, Map.of("Germany", 10, "France", 10, "Italy", 10, "Belgium", 6, "Netherlands", 6,
                LUXEMBOURG, 0));
        assertDecides(COUNCIL_1973, NEEDED_1973, Map.of("Germany", 53, "France", 53, "Italy", 53, "United Kingdom", 53, "Belgium", 29,
                "Netherlands", 29, "Denmark", 21, "Ireland", 21, LUXEMBOURG, 5));
        assertPercent(23.8, power(COUNCIL_1958, NEEDED_1958).get("Italy"));
        assertPercent(14.3, power(COUNCIL_1958, NEEDED_1958).get("Belgium"));
        Map<String, Double> in1973 = power(COUNCIL_1973, NEEDED_1973);
        assertPercent(16.7, in1973.get("Germany"));
        assertPercent(9.1, in1973.get("Belgium"));
        assertPercent(6.6, in1973.get("Ireland"));
        assertPercent(1.6, in1973.get(LUXEMBOURG));
    }

    /** The own method and the library give the same answers. */
    @Test
    public void testTheLibrary() {
        for (Map<String, Integer> votes : List.of(COUNCIL_1958, COUNCIL_1973)) {
            int needed = votes == COUNCIL_1958 ? NEEDED_1958 : NEEDED_1973;
            Map<String, Double> own = power(votes, needed);
            WeightedVote.of(tally(votes), needed).banzhaf().forEach((country, power) ->
                    assertEquals(own.get(country), power.value(), 1e-9, country));
        }
    }

    @Test
    public void testTheCouncilNow() {
        // The people, the power, and how many times that is
        Map<String, double[]> table = Map.of("Germany", new double[]{18.4, 12.0, 0.7}, "France", new double[]{15.2, 10.2, 0.7},
                "Italy", new double[]{13.2, 8.9, 0.7}, "Spain", new double[]{10.9, 7.9, 0.7}, "Poland", new double[]{8.2, 6.3, 0.8},
                "Netherlands", new double[]{4.0, 3.8, 0.9}, "Belgium", new double[]{2.6, 3.1, 1.2},
                "Ireland", new double[]{1.2, 2.3, 1.9}, LUXEMBOURG, new double[]{0.15, 1.7, 11.5}, "Malta", new double[]{0.13, 1.7, 13.4});
        Map<String, Double> power = powerNow();
        table.forEach((country, numbers) -> {
            assertPercent(numbers[0], partOfPeople(country));
            assertPercent(numbers[1], power.get(country));
            assertEquals(numbers[2], power.get(country) / partOfPeople(country), 0.05, country);
        });
        assertEquals(1, power.values().stream().mapToDouble(Double::doubleValue).sum(), 1e-9);
        assertEquals(7, power.get("Germany") / power.get(LUXEMBOURG), 0.2);
        assertTrue(partOfPeople("Germany") + partOfPeople("France") + partOfPeople("Italy") + partOfPeople("Spain") > 0.5);
    }

    @Test
    public void testBlocking() {
        assertFalse(canBlock(Set.of("Germany", "France", "Italy")));
        assertPercent(46.8, partOfPeople("Germany") + partOfPeople("France") + partOfPeople("Italy"));
        // Any fourth country is good enough
        for (String country : PEOPLE.votes().keySet()) {
            if (!Set.of("Germany", "France", "Italy").contains(country)) {
                assertTrue(canBlock(Set.of("Germany", "France", "Italy", country)), country);
            }
        }
        assertEquals(17_550, 27 * 26 * 25 * 24 / 24);
        List<Set<String>> groups = blockingGroupsOfFour();
        Map.of("Germany", 439, "France", 334, "Netherlands", 62, LUXEMBOURG, 22).forEach((country, count) ->
                assertEquals(count, (int) groups.stream().filter(group -> group.contains(country)).count(), country));
        List<String> names = List.copyOf(PEOPLE.votes().keySet());
        List<String> smallest = names.subList(14, 27);
        assertTrue(canBlock(Set.copyOf(smallest)));
        assertTrue(smallest.stream().mapToDouble(HowStrongIsLuxembourg::partOfPeople).sum() < 0.1);
    }

    @Test
    public void testTheParliament() {
        Seats<String> fair = DivisorMethod.SAINTE_LAGUE.divide(PEOPLE, 720);
        // The seats, the people for a seat, and the seats if only people count
        Map.of("Germany", List.of(96, 868_913, 132), "France", List.of(81, 853_238, 109), "Netherlands", List.of(31, 589_612, 29),
                "Ireland", List.of(14, 393_647, 9), LUXEMBOURG, List.of(6, 114_865, 1), "Malta", List.of(6, 98_042, 1))
                .forEach((country, numbers) -> {
                    assertEquals(numbers.get(0), PARLIAMENT.of(country), country);
                    assertEquals(numbers.get(1), peopleForASeat(country), 0.6, country);
                    assertEquals(numbers.get(2), fair.of(country), country);
                });
        double times = peopleForASeat("Germany") / peopleForASeat(LUXEMBOURG);
        assertTrue(times > 7 && times < 8);
        assertEquals(6, exceptions().size());
    }

    @Test
    public void testTheExtraChallenges() {
        double withFour = WeightedVote.of(tally(COUNCIL_1958), NEEDED_1958).withMembersAtLeast(4).banzhaf().get(LUXEMBOURG).value();
        assertPercent(2.4, withFour);
        assertPercent(17.4, council().shapleyShubik().get("Germany").value());
        assertPercent(0.9, council().shapleyShubik().get(LUXEMBOURG).value());
        double roots = PEOPLE.votes().values().stream().mapToDouble(Math::sqrt).sum();
        assertPercent(9.9, Math.sqrt(PEOPLE.of("Germany")) / roots);
        assertPercent(4.6, Math.sqrt(PEOPLE.of("Netherlands")) / roots);
        assertPercent(0.9, Math.sqrt(PEOPLE.of(LUXEMBOURG)) / roots);
        assertEquals(16, (int) Math.ceil(0.55 * 28));
    }

    @Test
    public void testTheFriends() {
        Tally<String> friends = Tally.of(Map.of("a", 49L, "b", 49L, "c", 2L));
        WeightedVote.of(friends, 51).banzhaf().values().forEach(power -> assertEquals(1 / 3.0, power.value(), 1e-9));
    }

    private static void assertDecides(Map<String, Integer> votes, int needed, Map<String, Integer> expected) {
        expected.forEach((country, times) -> assertEquals(times, timesItDecides(country, votes, needed), country));
    }

    private static void assertPercent(double expected, double part) {
        assertEquals(expected, 100 * part, 0.051);
    }

    @Test
    public void testANewMember() {
        Map<String, Double> now = powerNow();
        Map<String, Double> montenegro = powerWith("Montenegro", MONTENEGRO);
        assertPercent(1.9, montenegro.get("Montenegro"));
        assertPercent(1.7, now.get(LUXEMBOURG));
        assertPercent(1.9, montenegro.get(LUXEMBOURG));
        assertPercent(12.0, now.get("Germany"));
        assertPercent(10.8, montenegro.get("Germany"));
        // The seven largest countries lose power, and the other twenty win some
        List<String> largestFirst = PEOPLE.votes().keySet().stream()
                .sorted((one, other) -> Long.compare(PEOPLE.of(other), PEOPLE.of(one))).toList();
        for (int i = 0; i < largestFirst.size(); i++) {
            String country = largestFirst.get(i);
            assertEquals(i < 7, montenegro.get(country) < now.get(country), country);
        }
        assertEquals("Netherlands", largestFirst.get(6));
        // With a large new member, Luxembourg wins as well, but less
        Map<String, Double> ukraine = powerWith("Ukraine", UKRAINE);
        assertPercent(5.9, ukraine.get("Ukraine"));
        assertPercent(1.8, ukraine.get(LUXEMBOURG));
        assertEquals(16, (int) Math.ceil(0.55 * 28));
    }

    @Test
    public void testTheSmallCountries() {
        long thirteen = PEOPLE.votes().values().stream().sorted().limit(13).mapToLong(Long::longValue).sum();
        assertEquals(9.6, 100.0 * thirteen / PEOPLE.total(), 0.05);
    }
}
