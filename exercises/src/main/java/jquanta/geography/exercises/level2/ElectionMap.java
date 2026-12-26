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

/** Solution of the exercise in exercises/docs/level-2/1_election_map/election_map.md. */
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
        System.out.println("Counties: " + COUNTIES.size() + ", Trump " + countiesOf(TRUMP) + ", Harris " + countiesOf(HARRIS));

        // Step 2
        for (String candidate : List.of(TRUMP, HARRIS)) {
            System.out.println(candidate + ": " + percent(partOfLand(COUNTIES, candidate)) + " of the land, "
                    + percent(partOfVotes(COUNTIES, candidate)) + " of the votes");
        }

        // Step 3
        circleMap().show();
        for (String name : List.of("Los Angeles County", "Harris County", "Loving County", "Alaska")) {
            VotingArea county = county(name);
            System.out.println(name + ": " + county.totalVotes() + " votes, " + county.land().getInUnit(Area.Unit.km2)
                    + " km2, radius " + radius(county.totalVotes()).getInUnit(Length.Unit.km) + " km");
        }

        // Step 4
        closeMap().show();
        for (int i = 0; i < 5; i++) {
            int number = i;
            List<VotingArea> group = COUNTIES.stream().filter(county -> group(partOfTrump(county)) == number).toList();
            long votes = group.stream().mapToLong(VotingArea::totalVotes).sum();
            System.out.println(GROUPS.get(i) + ": " + group.size() + " counties, " + votes + " votes");
        }

        // Step 5
        System.out.println("Harris in red counties: " + votesInCountiesOf(HARRIS, TRUMP));
        System.out.println("Trump in blue counties: " + votesInCountiesOf(TRUMP, HARRIS));

        // Extra challenges
        System.out.println("Half of the votes: " + countiesForHalfOfTheVotes() + " counties");
        List<VotingArea> withoutAlaska = COUNTIES.stream().filter(county -> !county.name().equals("Alaska")).toList();
        System.out.println("States: Trump " + statesOf(TRUMP) + ", Harris " + statesOf(HARRIS));
        System.out.println("Without Alaska: " + percent(partOfLand(withoutAlaska, TRUMP)) + " and "
                + percent(partOfLand(withoutAlaska, HARRIS)));
    }

    /** Step 1: the candidate with the most votes in this county. */
    static String winner(VotingArea county) {
        return county.votes(TRUMP) > county.votes(HARRIS) ? TRUMP : HARRIS;
    }

    /** Step 1: every county gets the color of its winner. */
    static WorldMap winnerMap() {
        WorldMap map = emptyMap("Who won every county?");
        for (VotingArea county : COUNTIES) {
            String winner = winner(county);
            map.addArea(winner, county.outline(), color(winner));
        }
        return map;
    }

    static long countiesOf(String candidate) {
        return COUNTIES.stream().filter(county -> winner(county).equals(candidate)).count();
    }

    /** Step 2: which part of the land is in counties where this candidate won? From 0 to 1. */
    static double partOfLand(List<VotingArea> counties, String candidate) {
        double own = 0;
        double all = 0;
        for (VotingArea county : counties) {
            double land = county.land().getInUnit(Area.Unit.km2);
            all += land;
            if (winner(county).equals(candidate)) {
                own += land;
            }
        }
        return own / all;
    }

    /** Step 2: which part of all votes is for this candidate? From 0 to 1. */
    static double partOfVotes(List<VotingArea> counties, String candidate) {
        double own = 0;
        double all = 0;
        for (VotingArea county : counties) {
            own += county.votes(candidate);
            all += county.totalVotes();
        }
        return own / all;
    }

    /** Step 3: the radius of a circle, in which every vote gets the same amount of land. */
    static Length radius(int votes) {
        double area = votes * LAND_FOR_A_VOTE.si;
        return new Length(Math.sqrt(area / Math.PI), Length.Unit.m);
    }

    /** Step 3: a circle for every county. The large ones first, so that you also see the small ones. */
    static WorldMap circleMap() {
        WorldMap map = emptyMap("Every vote gets the same amount of land");
        for (VotingArea county : COUNTIES.stream().sorted(Comparator.comparingInt(VotingArea::totalVotes).reversed()).toList()) {
            String winner = winner(county);
            map.addArea(winner, GeoPolygon.circle(county.middle(), radius(county.totalVotes())), color(winner));
        }
        return map;
    }

    /** Step 4: of the votes for these two candidates, which part is for Trump? */
    static double partOfTrump(VotingArea county) {
        double trump = county.votes(TRUMP);
        return trump / (trump + county.votes(HARRIS));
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
        return Math.min((int) (part * 5), 4);
    }

    /** Step 4: the same map as in step 1, with the color of the group. */
    static WorldMap closeMap() {
        WorldMap map = emptyMap("How close was it?");
        for (VotingArea county : COUNTIES.stream().sorted(Comparator.comparingDouble(ElectionMap::partOfTrump)).toList()) {
            int group = group(partOfTrump(county));
            // The middle of the group: 0.1, 0.3, 0.5, 0.7 or 0.9
            map.addArea(GROUPS.get(group), county.outline(), shade((group + 0.5) / 5));
        }
        return map;
    }

    /** Step 5: the votes for one candidate in the counties where the other one won. */
    static int votesInCountiesOf(String candidate, String winner) {
        int votes = 0;
        for (VotingArea county : COUNTIES) {
            if (winner(county).equals(winner)) {
                votes += county.votes(candidate);
            }
        }
        return votes;
    }

    /** Extra: with the largest counties first, how many do you need for half of all votes? */
    static int countiesForHalfOfTheVotes() {
        long all = COUNTIES.stream().mapToLong(VotingArea::totalVotes).sum();
        long sum = 0;
        int count = 0;
        for (VotingArea county : COUNTIES.stream().sorted(Comparator.comparingInt(VotingArea::totalVotes).reversed()).toList()) {
            if (sum * 2 >= all) {
                break;
            }
            sum += county.totalVotes();
            count++;
        }
        return count;
    }

    /** Extra: in how many states did this candidate get the most votes? Washington, D.C. counts as a state here. */
    static long statesOf(String candidate) {
        String other = candidate.equals(TRUMP) ? HARRIS : TRUMP;
        return COUNTIES.stream().map(VotingArea::state).distinct().filter(state -> {
            List<VotingArea> own = COUNTIES.stream().filter(county -> county.state().equals(state)).toList();
            return partOfVotes(own, candidate) > partOfVotes(own, other);
        }).count();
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
