package jquanta.geography.exercises.level2;

import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.MapProjection;
import jquanta.common.maps.WorldMap;
import jquanta.geography.elections.VotingArea;
import org.djunits.quantity.*;

import java.awt.Color;
import java.util.Comparator;
import java.util.List;

/**
 * Exercise: why does the map of an election have nearly one color, while the votes were almost equal?
 *
 * The assignment is in exercises/docs/level-2/1_election_map. Every method below that says TODO is yours to finish.
 */
public class ElectionMap {

    static final String TRUMP = "Donald Trump";
    static final String HARRIS = "Kamala Harris";
    static final Color RED = new Color(0xC8452F);
    static final Color BLUE = new Color(0x1F5FA8);
    static final Color LIGHT = new Color(0xF3EDF5);

    static final List<VotingArea> COUNTIES = VotingArea.fromResources(
            "/data/usa/census-bureau/counties.csv", "/data/usa/mit-election-lab/votes_2024.csv");

    /** On the map with the circles, every vote gets this much land. */
    static final Area LAND_FOR_A_VOTE = new Area(10_000, Area.Unit.m2);

    public static void main(String[] args) {
        // Step 1
        winnerMap().show();

        // Your program starts here
    }

    /** Step 1: the candidate with the most votes in this county. */
    static String winner(VotingArea county) {
        return null; // TODO
    }

    /** Step 1: every county gets the color of its winner. */
    static WorldMap winnerMap() {
        WorldMap map = emptyMap("Who won every county?");
        // TODO: add the outline of every county, in the color of its winner
        return map;
    }

    /** Step 2: which part of the land is in counties where this candidate won? From 0 to 1. */
    static double partOfLand(List<VotingArea> counties, String candidate) {
        return 0; // TODO
    }

    /** Step 2: which part of all votes is for this candidate? From 0 to 1. */
    static double partOfVotes(List<VotingArea> counties, String candidate) {
        return 0; // TODO
    }

    /** Step 3: the radius of a circle, in which every vote gets the same amount of land. */
    static Length radius(int votes) {
        return null; // TODO
    }

    /** Step 3: a circle for every county. */
    static WorldMap circleMap() {
        WorldMap map = emptyMap("Every vote gets the same amount of land");
        // TODO: add a circle for every county
        return map;
    }

    /** Step 4: of the votes for these two candidates, which part is for Trump? */
    static double partOfTrump(VotingArea county) {
        return 0; // TODO
    }

    /** Step 4: light if it was close, and red or blue if one of the two got nearly everything. */
    static Color shade(double part) {
        Color strong = part > 0.5 ? RED : BLUE;
        double strength = Math.abs(part - 0.5) * 2;
        return new Color(mix(LIGHT.getRed(), strong.getRed(), strength),
                mix(LIGHT.getGreen(), strong.getGreen(), strength), mix(LIGHT.getBlue(), strong.getBlue(), strength));
    }

    /** A number between the two: the first one for a part of 0, the second one for 1. */
    private static int mix(int first, int second, double part) {
        return (int) Math.round(first + part * (second - first));
    }

    static final List<String> GROUPS = List.of("Harris more than 80%", "Harris 60 to 80%", "Both less than 60%",
            "Trump 60 to 80%", "Trump more than 80%");

    /** Step 4: five groups, from 0 to 4. */
    static int group(double part) {
        return 0; // TODO
    }

    /** Step 4: the same map as in step 1, with the color of the group. */
    static WorldMap closeMap() {
        WorldMap map = emptyMap("How close was it?");
        // TODO: add the outline of every county, in the shade of its group
        return map;
    }

    /** Step 5: the votes for one candidate in the counties where the other one won. */
    static int votesInCountiesOf(String candidate, String winner) {
        return 0; // TODO
    }

    /** The county with this name. If there are more of them, the one with the most votes. */
    static VotingArea county(String name) {
        return COUNTIES.stream().filter(county -> county.name().equals(name))
                .max(Comparator.comparingInt(VotingArea::totalVotes)).orElseThrow();
    }

    /** In the United States, newspapers and TV use these two colors. */
    static Color color(String candidate) {
        return candidate.equals(TRUMP) ? RED : BLUE;
    }

    /** A map of the United States without colors yet. On this map, every area has the right size. */
    static WorldMap emptyMap(String title) {
        WorldMap map = new WorldMap(title);
        map.setLand(GeoPolygon.fromResource("/data/world/natural-earth/land.csv"));
        map.addProjection("Around the United States", new MapProjection.AzimuthalEqualArea(new GeoPlace(45, -105)));
        map.startWith("Around the United States");
        map.setView(new GeoBounds(26, -165, 64, -72));
        map.addSource("Votes: MIT Election Data and Science Lab", "https://doi.org/10.7910/DVN/VOQCHQ");
        map.addSource("Counties: U.S. Census Bureau", "https://www.census.gov");
        map.addSource("Made with Natural Earth", "https://www.naturalearthdata.com");
        return map;
    }

    /** Such as "49.8%". */
    static String percent(double part) {
        return String.format("%.1f%%", 100 * part);
    }
}
