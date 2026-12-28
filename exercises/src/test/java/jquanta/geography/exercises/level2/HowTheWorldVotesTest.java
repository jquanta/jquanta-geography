package jquanta.geography.exercises.level2;

import jquanta.common.maps.GeoPlace;
import jquanta.geography.elections.ElectoralSystem;
import jquanta.geography.elections.Parliament;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.geography.elections.ElectoralSystem.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in HowTheWorldVotes. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class HowTheWorldVotesTest {

    private static final Parliament WEST = new Parliament("West", new GeoPlace(0, 0), 600, LIST, 2024);
    private static final Parliament MIDDLE = new Parliament("Middle", new GeoPlace(0, 10), 300, PLURALITY, 2024);
    private static final Parliament EAST = new Parliament("East", new GeoPlace(0, 13), 100, LIST, 2024);
    private static final List<Parliament> ALL = List.of(WEST, MIDDLE, EAST);

    @Disabled("Step 1: remove this line")
    @Test
    public void testWith() {
        assertEquals(List.of(WEST, EAST), HowTheWorldVotes.with(ALL, LIST));
        assertEquals(List.of(), HowTheWorldVotes.with(ALL, RANKED));
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testRadius() {
        Length radius = HowTheWorldVotes.radius(4_000_000);

        assertNotNull(radius, "radius still returns null");
        // 4 million people get 10,000 square kilometers
        assertEquals(10_000, Math.PI * Math.pow(radius.getInUnit(Length.Unit.km), 2), 0.01);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testPartOfPeople() {
        assertEquals(0.7, HowTheWorldVotes.partOfPeople(ALL, LIST), 0.001);
        assertEquals(0.3, HowTheWorldVotes.partOfPeople(ALL, PLURALITY), 0.001);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testNearest() {
        assertEquals(MIDDLE, HowTheWorldVotes.nearest(WEST, ALL));
        assertEquals(EAST, HowTheWorldVotes.nearest(MIDDLE, ALL));
        assertEquals(MIDDLE, HowTheWorldVotes.nearest(EAST, ALL));
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testSameAsNearest() {
        assertEquals(66, HowTheWorldVotes.sameAsNearest());
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testSameByChance() {
        double expected = 0;
        for (ElectoralSystem system : ElectoralSystem.values()) {
            long own = HowTheWorldVotes.PARLIAMENTS.stream().filter(parliament -> parliament.system() == system).count();
            expected += own * (own - 1) / 170.0;
        }
        assertEquals(expected, HowTheWorldVotes.sameByChance(), 0.001);
    }
}
