package jquanta.geography.exercises.level2;

import jquanta.geography.elections.ElectoralSystem;
import jquanta.geography.elections.Parliament;
import jquanta.maths.voting.DivisorMethod;
import jquanta.maths.voting.Tally;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static jquanta.geography.elections.ElectoralSystem.*;
import static jquanta.geography.exercises.level2.HowTheWorldVotes.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class HowTheWorldVotesAnswersTest {

    @Test
    public void testTheParliaments() {
        assertEquals(171, PARLIAMENTS.size());
        Map<ElectoralSystem, Integer> counts = Map.of(LIST, 76, MIXED, 35, PLURALITY, 33, TWO_ROUNDS, 18, ONE_VOTE, 5, RANKED, 4);
        counts.forEach((system, count) -> assertEquals(count, with(PARLIAMENTS, system).size(), system.name()));
        assertTrue(PARLIAMENTS.stream().allMatch(parliament -> parliament.year() <= 2025));
        assertTrue(PARLIAMENTS.stream().noneMatch(parliament -> List.of("China", "Saudi Arabia").contains(parliament.country())));
    }

    /** The examples in the table of the assignment. */
    @Test
    public void testTheExamples() {
        Map.of(PLURALITY, List.of("United Kingdom", "India", "Canada"), TWO_ROUNDS, List.of("France"),
                RANKED, List.of("Australia", "Ireland"), LIST, List.of("Netherlands", "Brazil", "South Africa"),
                MIXED, List.of("Germany", "Mexico", "Japan", "New Zealand"), ONE_VOTE, List.of("Vanuatu", "Kuwait")).forEach((system, countries) ->
                countries.forEach(country -> assertEquals(system, parliament(country).system(), country)));
    }

    @Test
    public void testTheCircles() {
        assertEquals(1_043, radius(parliament("India").people()).getInUnit(Length.Unit.km), 0.5);
        assertEquals(20, radius(parliament("Malta").people()).getInUnit(Length.Unit.km), 0.5);
        double times = (double) parliament("India").people() / parliament("Malta").people();
        assertTrue(times > 2_700 && times < 2_750);
    }

    @Test
    public void testThePeople() {
        List<Parliament> withoutIndia = PARLIAMENTS.stream().filter(parliament -> !parliament.country().equals("India")).toList();
        Map<ElectoralSystem, List<String>> parts = Map.of(PLURALITY, List.of("47.3%", "32.1%"), LIST, List.of("24.0%", "30.9%"),
                MIXED, List.of("20.5%", "26.3%"), TWO_ROUNDS, List.of("6.7%", "8.6%"), ONE_VOTE, List.of("1.0%", "1.2%"),
                RANKED, List.of("0.6%", "0.8%"));
        parts.forEach((system, answers) -> assertEquals(answers,
                List.of(percent(partOfPeople(PARLIAMENTS, system)), percent(partOfPeople(withoutIndia, system)))));
    }

    /** The picture at the top: 10 districts with 10 seats, and in each of them the votes are 50, 30 and 20 percent. */
    @Test
    public void testThePicture() {
        Tally<String> votes = Tally.of(Map.of("Purple", 50L, "Second", 30L, "Third", 20L));
        for (DivisorMethod method : List.of(DivisorMethod.D_HONDT, DivisorMethod.SAINTE_LAGUE)) {
            assertEquals(Map.of("Purple", 5, "Second", 3, "Third", 2), Map.copyOf(method.divide(votes, 10).seats()));
        }
    }

    /** Extra: the last elections of Germany and Japan. */
    @Test
    public void testTheTwoFamilies() {
        assertEquals(33, 100 * 208 / 630.0, 0.5);
        assertEquals(68, 100 * 316 / 465.0, 0.5);
    }

    @Test
    public void testTheNeighbors() {
        assertEquals(66, sameAsNearest());
        assertEquals(49, sameByChance(), 0.5);
        assertEquals(33.5, 76 * 75 / 170.0, 0.05);
    }

    @Test
    public void testTheExtraChallenges() {
        Map.of(PLURALITY, "India", TWO_ROUNDS, "Vietnam", RANKED, "Australia", LIST, "Indonesia", MIXED, "Russia",
                ONE_VOTE, "Afghanistan").forEach((system, country) -> assertEquals(country, largest(system).getFirst().country()));
        assertEquals(2018, parliament("Afghanistan").year());
        Parliament alone = mostAlone(LIST);
        assertEquals("Fiji", alone.country());
        assertEquals("Timor-Leste", nearest(alone, with(PARLIAMENTS, LIST)).country());
    }

    @Test
    public void testTheMaps() {
        assertNotNull(parliamentMap());
        assertNotNull(peopleMap());
    }
}
