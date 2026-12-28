package jquanta.geography.exercises.level2;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static jquanta.geography.exercises.level2.WhoDrawsTheBorders.HARRIS;
import static jquanta.geography.exercises.level2.WhoDrawsTheBorders.REAL;
import static jquanta.geography.exercises.level2.WhoDrawsTheBorders.TRUMP;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in WhoDrawsTheBorders. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class WhoDrawsTheBordersTest {

    /** The real map, but Polk County, with the capital, is in district 4. */
    private static final Map<String, Integer> CHANGED = new HashMap<>(REAL);

    static {
        CHANGED.put("Polk County", 4);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testVotes() {
        assertEquals(226_309, WhoDrawsTheBorders.votes(REAL, 1, TRUMP));
        assertEquals(131_716, WhoDrawsTheBorders.votes(REAL, 4, HARRIS));
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testDistrictsOf() {
        assertEquals(4, WhoDrawsTheBorders.districtsOf(REAL, TRUMP));
        assertEquals(0, WhoDrawsTheBorders.districtsOf(REAL, HARRIS));
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testSizeDifference() {
        assertEquals(0.021, WhoDrawsTheBorders.sizeDifference(REAL, 1), 0.001);
        // Also more than 0 if the district is too small
        assertEquals(0.054, WhoDrawsTheBorders.sizeDifference(REAL, 4), 0.001);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testIsConnected() {
        assertTrue(WhoDrawsTheBorders.isConnected(Set.of("Polk County")));
        assertTrue(WhoDrawsTheBorders.isConnected(Set.of("Polk County", "Story County", "Boone County")));
        // On the west side and on the east side of Iowa
        assertFalse(WhoDrawsTheBorders.isConnected(Set.of("Sioux County", "Scott County")));
        // Two pieces of two counties
        assertFalse(WhoDrawsTheBorders.isConnected(Set.of("Sioux County", "Lyon County", "Scott County", "Clinton County")));
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testIsAllowed() {
        assertTrue(WhoDrawsTheBorders.isAllowed(REAL));
        assertFalse(WhoDrawsTheBorders.isAllowed(CHANGED), "district 4 is too large now");
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testLeads() {
        List<Double> leads = WhoDrawsTheBorders.leads(REAL, HARRIS);
        assertNotNull(leads, "leads still returns null");
        assertEquals(4, leads.size());
        assertEquals(-4.46, leads.getFirst(), 0.01);
        assertEquals(-31.90, leads.getLast(), 0.01);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testDistanceToGoal() {
        assertEquals(0, WhoDrawsTheBorders.distanceToGoal(REAL, TRUMP, 4), 1e-9);
        // The best two districts of Harris have leads of -4.46 and -8.59, and she wants 1 in both of them
        assertEquals(5.46 + 9.59, WhoDrawsTheBorders.distanceToGoal(REAL, HARRIS, 2), 0.02);
        // Here, the sizes are wrong too
        assertTrue(WhoDrawsTheBorders.distanceToGoal(CHANGED, TRUMP, 1) > 10);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testWastedVotes() {
        // Harris wins nothing, so all her votes are wasted
        assertEquals(707_278, WhoDrawsTheBorders.wastedVotes(REAL, HARRIS), 1);
        assertEquals(109_870, WhoDrawsTheBorders.wastedVotes(REAL, TRUMP), 3);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testEfficiencyGap() {
        assertEquals(0.366, WhoDrawsTheBorders.efficiencyGap(REAL), 0.001);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testRandomMaps() {
        List<Map<String, Integer>> maps = WhoDrawsTheBorders.randomMaps(20, 50, new Random(3));
        assertEquals(20, maps.size());
        assertTrue(maps.stream().allMatch(WhoDrawsTheBorders::isAllowed));
        assertNotEquals(maps.getFirst(), maps.getLast());
    }
}
