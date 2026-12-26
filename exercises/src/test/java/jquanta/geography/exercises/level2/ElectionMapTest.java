package jquanta.geography.exercises.level2;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.geography.elections.VotingArea;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static jquanta.geography.exercises.level2.ElectionMap.HARRIS;
import static jquanta.geography.exercises.level2.ElectionMap.TRUMP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in ElectionMap. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class ElectionMapTest {

    /** A lot of land with a few people, and a little land with a lot of people. */
    private static final VotingArea VALLEY = county("Valley", 900, 60, 30);
    private static final VotingArea TOWN = county("Town", 100, 200, 700);

    @Disabled("Step 1: remove this line")
    @Test
    public void testWinner() {
        assertEquals(TRUMP, ElectionMap.winner(VALLEY));
        assertEquals(HARRIS, ElectionMap.winner(TOWN));
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testPartOfLand() {
        assertEquals(0.9, ElectionMap.partOfLand(List.of(VALLEY, TOWN), TRUMP), 0.001);
        assertEquals(0.1, ElectionMap.partOfLand(List.of(VALLEY, TOWN), HARRIS), 0.001);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testPartOfVotes() {
        // There are 1,000 votes, and 10 of them are for others
        assertEquals(0.26, ElectionMap.partOfVotes(List.of(VALLEY, TOWN), TRUMP), 0.001);
        assertEquals(0.73, ElectionMap.partOfVotes(List.of(VALLEY, TOWN), HARRIS), 0.001);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testRadius() {
        Length radius = ElectionMap.radius(1_000);

        assertNotNull(radius, "radius still returns null");
        // 1,000 votes get 10 square kilometers
        assertEquals(10, Math.PI * Math.pow(radius.getInUnit(Length.Unit.km), 2), 0.01);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testPartOfTrump() {
        // Without the votes for others
        assertEquals(60.0 / 90, ElectionMap.partOfTrump(VALLEY), 0.001);
        assertEquals(200.0 / 900, ElectionMap.partOfTrump(TOWN), 0.001);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testGroup() {
        assertEquals(0, ElectionMap.group(0));
        assertEquals(1, ElectionMap.group(0.3));
        assertEquals(2, ElectionMap.group(0.5));
        assertEquals(3, ElectionMap.group(0.7));
        assertEquals(4, ElectionMap.group(0.9));
        // There are only five groups, also if everybody votes for the same one
        assertEquals(4, ElectionMap.group(1));
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testVotesInCountiesOf() {
        int own = ElectionMap.votesInCountiesOf(TRUMP, TRUMP);
        int hidden = ElectionMap.votesInCountiesOf(TRUMP, HARRIS);

        // Together, these are all votes for Trump
        int all = 0;
        for (VotingArea county : ElectionMap.COUNTIES) {
            all += county.votes(TRUMP);
        }
        assertEquals(all, own + hidden);
        assertEquals(27_800_285, hidden);
    }

    private static VotingArea county(String name, double squareKilometers, int trump, int harris) {
        GeoPolygon outline = GeoPolygon.circle(new GeoPlace(40, -100), new Length(10, Length.Unit.km));
        return new VotingArea(name, "Somewhere", new Area(squareKilometers, Area.Unit.km2), outline,
                Map.of(TRUMP, trump, HARRIS, harris, "Others", name.equals("Town") ? 0 : 10));
    }
}
