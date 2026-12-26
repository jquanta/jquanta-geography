package jquanta.geography.exercises.level2;

import jquanta.geography.elections.VotingArea;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.geography.exercises.level2.ElectionMap.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class ElectionMapAnswersTest {

    private static final long ALL = COUNTIES.stream().mapToLong(VotingArea::totalVotes).sum();

    @Test
    public void testTheCounties() {
        assertEquals(3_113, COUNTIES.size());
        assertEquals(2_661, countiesOf(TRUMP));
        assertEquals(452, countiesOf(HARRIS));
        // So nowhere, both had exactly the same number of votes
        assertTrue(COUNTIES.stream().noneMatch(county -> county.votes(TRUMP) == county.votes(HARRIS)));
    }

    @Test
    public void testTheLandAndTheVotes() {
        assertEquals("87.8%", percent(partOfLand(COUNTIES, TRUMP)));
        assertEquals("12.2%", percent(partOfLand(COUNTIES, HARRIS)));
        assertEquals("49.8%", percent(partOfVotes(COUNTIES, TRUMP)));
        assertEquals("48.3%", percent(partOfVotes(COUNTIES, HARRIS)));
        assertEquals("1.8%", percent(partOfVotes(COUNTIES, "Others")));
    }

    @Test
    public void testTheOfficialResults() {
        // The Federal Election Commission: 155,238,302 votes, 77,302,580 for Trump and 75,017,613 for Harris
        assertEquals(155_238_302, ALL, 60_000);
        long both = COUNTIES.stream().mapToLong(county -> county.votes(TRUMP) + county.votes(HARRIS)).sum();
        assertEquals(77_302_580 + 75_017_613, both, 5_300);
    }

    @Test
    public void testTheCircles() {
        VotingArea losAngeles = county("Los Angeles County");
        VotingArea loving = county("Loving County");
        assertEquals(3_728_427, losAngeles.totalVotes());
        assertEquals(97, loving.totalVotes());
        assertEquals(6, losAngeles.land().si / loving.land().si, 0.1);
        assertEquals(109, radius(losAngeles.totalVotes()).getInUnit(Length.Unit.km), 0.5);
        assertEquals(0.56, radius(loving.totalVotes()).getInUnit(Length.Unit.km), 0.005);
    }

    @Test
    public void testTheGroups() {
        int[] counties = {21, 194, 621, 1_483, 794};
        double[] millions = {3.7, 38.6, 66.6, 40.0, 6.2};
        for (int i = 0; i < 5; i++) {
            int number = i;
            List<VotingArea> group = COUNTIES.stream().filter(county -> group(partOfTrump(county)) == number).toList();
            long votes = group.stream().mapToLong(VotingArea::totalVotes).sum();
            assertEquals(counties[i], group.size());
            assertEquals(millions[i], votes / 1e6, 0.05);
        }
        assertTrue(66.6e6 / ALL > 0.4);
        assertEquals(0.04, 6.2e6 / ALL, 0.001);
    }

    @Test
    public void testTheVotersThatYouDoNotSee() {
        int harris = votesInCountiesOf(HARRIS, TRUMP);
        int trump = votesInCountiesOf(TRUMP, HARRIS);
        assertEquals(28.1, harris / 1e6, 0.05);
        assertEquals(27.8, trump / 1e6, 0.05);
        assertTrue(harris + trump > ALL / 3);
    }

    @Test
    public void testTheExtraChallenges() {
        assertEquals(160, countiesForHalfOfTheVotes());
        assertEquals(0.05, 160.0 / COUNTIES.size(), 0.002);
        List<VotingArea> withoutAlaska = COUNTIES.stream().filter(county -> !county.name().equals("Alaska")).toList();
        assertEquals("85.5%", percent(partOfLand(withoutAlaska, TRUMP)));
        assertEquals("14.5%", percent(partOfLand(withoutAlaska, HARRIS)));
        double land = COUNTIES.stream().mapToDouble(county -> county.land().si).sum();
        assertEquals(0.16, county("Alaska").land().si / land, 0.005);
        assertEquals(31, statesOf(TRUMP));
        assertEquals(20, statesOf(HARRIS));
    }

    @Test
    public void testTheMaps() {
        assertNotNull(winnerMap());
        assertNotNull(circleMap());
        assertNotNull(closeMap());
    }
}
