package jquanta.geography.exercises.level2;

import jquanta.geography.elections.ElectoralSystem;
import jquanta.geography.elections.Parliament;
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

    /** The percentages in the picture at the top. */
    @Test
    public void testThePicture() {
        assertEquals(19, 100 * 33 / 171.0, 0.5);
        assertEquals(44, 100 * 76 / 171.0, 0.5);
        assertEquals(20, 100 * 35 / 171.0, 0.5);
        assertEquals(16, 100 * (18 + 5 + 4) / 171.0, 0.5);
        double others = partOfPeople(PARLIAMENTS, TWO_ROUNDS) + partOfPeople(PARLIAMENTS, ONE_VOTE) + partOfPeople(PARLIAMENTS, RANKED);
        assertEquals(8, 100 * others, 0.5);
        assertEquals(20, 100 * partOfPeople(PARLIAMENTS, MIXED), 0.5);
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
