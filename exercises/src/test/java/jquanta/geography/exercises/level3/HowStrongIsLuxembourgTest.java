package jquanta.geography.exercises.level3;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static jquanta.geography.exercises.level3.HowStrongIsLuxembourg.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in HowStrongIsLuxembourg. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class HowStrongIsLuxembourgTest {

    /** The three friends of the assignment, who need more than half. */
    private static final Map<String, Integer> FRIENDS = Map.of("a", 49, "b", 49, "c", 2);

    @Disabled("Step 1: remove this line")
    @Test
    public void testPasses() {
        assertTrue(passes(Set.of("Germany", "France", "Italy"), COUNCIL_1958, NEEDED_1958), "12 is enough");
        assertFalse(passes(Set.of("Germany", "France", "Belgium", LUXEMBOURG), COUNCIL_1958, NEEDED_1958));
        assertFalse(passes(Set.of(), COUNCIL_1958, NEEDED_1958));
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testTimesItDecides() {
        assertEquals(10, timesItDecides("Germany", COUNCIL_1958, NEEDED_1958));
        assertEquals(6, timesItDecides("Belgium", COUNCIL_1958, NEEDED_1958));
        assertEquals(2, timesItDecides("c", FRIENDS, 51));
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testPower() {
        Map<String, Double> power = power(FRIENDS, 51);
        for (String friend : FRIENDS.keySet()) {
            assertEquals(1 / 3.0, power.get(friend), 1e-9, friend);
        }
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testCouncil() {
        List<String> names = List.copyOf(PEOPLE.votes().keySet());
        // The 15 largest countries, and only 14 of them
        assertTrue(council().passes(Set.copyOf(names.subList(0, 15))));
        assertFalse(council().passes(Set.copyOf(names.subList(0, 14))));
        // 24 countries are always enough, also without the three largest ones
        assertTrue(council().passes(Set.copyOf(names.subList(3, 27))));
        assertFalse(council().passes(Set.copyOf(names.subList(4, 27))));
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testCanBlock() {
        assertFalse(canBlock(Set.of("Germany", "France")));
        assertTrue(canBlock(Set.of("Germany", "France", "Italy", "Malta")));
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testBlockingGroupsOfFour() {
        List<Set<String>> groups = blockingGroupsOfFour();
        assertEquals(507, groups.size());
        assertEquals(507, Set.copyOf(groups).size(), "never the same group twice");
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testPeopleForASeat() {
        assertEquals(868_913, peopleForASeat("Germany"), 1);
        assertEquals(114_865, peopleForASeat(LUXEMBOURG), 1);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testExceptions() {
        assertEquals(Set.of("Finland", "Bulgaria", "Hungary", "Belgium", "Romania", "Italy"), Set.copyOf(exceptions()));
    }
}
