package jquanta.geography.exercises.level2;

import jquanta.maths.voting.Seats;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static jquanta.geography.exercises.level2.AnotherParliament.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in AnotherParliament. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class AnotherParliamentTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testMajority() {
        assertEquals("Labour", majority(REAL));
        assertEquals("b", majority(new Seats<>(Map.of("a", 1, "b", 5, "c", 3))));
        // Exactly half is not more than half
        assertEquals("nobody", majority(new Seats<>(Map.of("a", 5, "b", 3, "c", 2))));
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testNetherlands() {
        Seats<String> seats = netherlands();
        assertEquals(SEATS, seats.total());
        assertEquals(0, seats.of(OTHERS), "the others are not one party");
        assertEquals(227, seats.of("Labour"));
        assertEquals(96, seats.of("Reform UK"));
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testReaches() {
        assertTrue(reaches("Greens", 5));
        assertTrue(reaches("Scottish National Party", 2));
        assertFalse(reaches("Scottish National Party", 3));
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testGermany() {
        Seats<String> seats = germany();
        assertEquals(SEATS, seats.total());
        assertEquals(0, seats.of(OTHERS), "the others are not one party");
        assertEquals(231, seats.of("Labour"));
        assertEquals(5, seats.of("Plaid Cymru"), "it won at least 3 districts");
        assertEquals(0, seats.of("Workers Party"));
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testDenmark() {
        Seats<String> seats = denmark(SEATS);
        assertEquals(SEATS, seats.total());
        assertEquals(0, seats.of(OTHERS), "the others are not one party");
        assertEquals(228, seats.of("Labour"));
        assertEquals(1, seats.of("Traditional Unionists"), "it won a district");
        assertEquals(700, denmark(700).total());
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testSpain() {
        Seats<String> seats = spain();
        assertEquals(SEATS, seats.total());
        assertEquals(235, seats.of("Labour"));
        assertEquals(18, seats.of("Scottish National Party"));
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testScotland() {
        Seats<String> seats = scotland(100);
        assertEquals(750, seats.total());
        assertEquals(411, seats.of("Labour"));
        assertEquals(7, seats.of(OTHERS), "they keep the seats of their districts");
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testExtraSeatsWithoutMajority() {
        assertEquals(172, extraSeatsWithoutMajority());
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testLosers() {
        Seats<String> before = new Seats<>(Map.of("a", 5, "b", 3, "c", 2));
        assertEquals(List.of("c"), losers(before, new Seats<>(Map.of("a", 6, "b", 4, "c", 1))));
        assertEquals(List.of(), losers(before, before));
    }
}
