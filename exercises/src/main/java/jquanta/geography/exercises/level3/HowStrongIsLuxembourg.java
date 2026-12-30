package jquanta.geography.exercises.level3;

import jquanta.common.Fraction;
import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.MapProjection;
import jquanta.common.maps.WorldMap;
import jquanta.geography.Resources;
import jquanta.maths.voting.DivisorMethod;
import jquanta.maths.voting.Seats;
import jquanta.maths.voting.Tally;
import jquanta.maths.voting.WeightedVote;
import org.djunits.quantity.*;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Solution of the exercise in exercises/docs/level-3/2_how_strong_is_luxembourg/how_strong_is_luxembourg.md. */
public class HowStrongIsLuxembourg {

    static final String LUXEMBOURG = "Luxembourg";

    /** The votes in the council of 1958. A proposal needed 12 of the 17. */
    static final Map<String, Integer> COUNCIL_1958 = council("Germany", 4, "France", 4, "Italy", 4, "Belgium", 2, "Netherlands", 2,
            LUXEMBOURG, 1);
    static final int NEEDED_1958 = 12;

    /** The votes in the council of 1973. A proposal needed 41 of the 58. */
    static final Map<String, Integer> COUNCIL_1973 = council("Germany", 10, "France", 10, "Italy", 10, "United Kingdom", 10,
            "Belgium", 5, "Netherlands", 5, "Denmark", 3, "Ireland", 3, LUXEMBOURG, 2);
    static final int NEEDED_1973 = 41;

    /** The people in every country of the European Union, as the council uses them in 2027. */
    static final Tally<String> PEOPLE = people();
    /** The seats of every country in the European Parliament, from 2024 to 2029. */
    static final Seats<String> PARLIAMENT = parliament();
    static final Map<String, GeoPlace> MIDDLES = middles();
    /** The people of two possible new members, from Eurostat: on 1 January 2026, and on 1 January 2022. */
    static final long MONTENEGRO = 622_902;
    static final long UKRAINE = 40_997_698;

    static final Color BLUE = new Color(0x1F5FA8);
    static final Color RED = new Color(0xC8452F);

    public static void main(String[] args) {
        // Step 1 and 2
        System.out.println("1958: " + power(COUNCIL_1958, NEEDED_1958));
        // Step 3
        System.out.println("1973: " + power(COUNCIL_1973, NEEDED_1973));

        // Step 4
        Map<String, Double> power = powerNow();
        for (String country : PEOPLE.votes().keySet()) {
            System.out.printf("%-12s %5.2f%% of the people, %5.2f%% of the power, %4.1f times%n", country,
                    100 * partOfPeople(country), 100 * power.get(country), power.get(country) / partOfPeople(country));
        }
        circleMap("The people", BLUE, peopleParts()).show();
        circleMap("The power in the council", RED, power).show();

        // Step 5
        System.out.println("Germany, France and Italy can block: " + canBlock(Set.of("Germany", "France", "Italy")));
        for (String country : List.of("Germany", "France", "Netherlands", LUXEMBOURG)) {
            System.out.println("Groups of 4 that can block, with " + country + ": "
                    + blockingGroupsOfFour().stream().filter(group -> group.contains(country)).count());
        }
        System.out.println("All groups of 4 that can block: " + blockingGroupsOfFour().size());

        // Step 6
        Seats<String> fair = DivisorMethod.SAINTE_LAGUE.divide(PEOPLE, 720);
        for (String country : PEOPLE.votes().keySet()) {
            System.out.printf("%-12s %2d seats, %7.0f people for a seat, by people %3d%n", country, PARLIAMENT.of(country),
                    peopleForASeat(country), fair.of(country));
        }
        System.out.println("Not degressive: " + exceptions());

        // Extra challenges
        System.out.println("1958, with at least 4 countries: " + WeightedVote.of(tally(COUNCIL_1958), NEEDED_1958)
                .withMembersAtLeast(4).banzhaf());
        System.out.println("Shapley and Shubik: " + council().shapleyShubik());
        for (var member : Map.of("Montenegro", MONTENEGRO, "Ukraine", UKRAINE).entrySet()) {
            Map<String, Double> after = powerWith(member.getKey(), member.getValue());
            System.out.printf("With %s as a new member, that has %.2f%% of the power:%n", member.getKey(),
                    100 * after.get(member.getKey()));
            power.forEach((country, before) -> System.out.printf("  %-12s from %5.2f%% to %5.2f%%, %+.0f%%%n", country,
                    100 * before, 100 * after.get(country), 100 * (after.get(country) / before - 1)));
        }
    }

    /** Step 1: does a proposal pass, if only these countries are in favor? */
    static boolean passes(Set<String> inFavor, Map<String, Integer> votes, int needed) {
        int sum = 0;
        for (String country : inFavor) {
            sum += votes.get(country);
        }
        return sum >= needed;
    }

    /** Every group that you can make with these countries: nobody, everybody, and all in between. */
    static List<Set<String>> groups(Collection<String> countries) {
        List<Set<String>> groups = new ArrayList<>();
        groups.add(Set.of());
        for (String country : countries) {
            // Every group from before, once without this country and once with it
            for (Set<String> group : List.copyOf(groups)) {
                Set<String> larger = new HashSet<>(group);
                larger.add(country);
                groups.add(larger);
            }
        }
        return groups;
    }

    /** Step 2: in how many groups with this country does it pass, but not anymore without this country? */
    static int timesItDecides(String country, Map<String, Integer> votes, int needed) {
        int count = 0;
        for (Set<String> group : groups(votes.keySet())) {
            if (group.contains(country) && passes(group, votes, needed)) {
                Set<String> without = new HashSet<>(group);
                without.remove(country);
                if (!passes(without, votes, needed)) {
                    count++;
                }
            }
        }
        return count;
    }

    /** Step 2: which part of all the times that somebody decides is for each country? Together, that is 1. */
    static Map<String, Double> power(Map<String, Integer> votes, int needed) {
        Map<String, Integer> times = new LinkedHashMap<>();
        votes.keySet().forEach(country -> times.put(country, timesItDecides(country, votes, needed)));
        double all = times.values().stream().mapToInt(Integer::intValue).sum();
        Map<String, Double> power = new LinkedHashMap<>();
        times.forEach((country, own) -> power.put(country, own / all));
        return power;
    }

    /** Step 4: 65% of the people, at least 15 of the 27 countries, and 24 countries are always enough. */
    static WeightedVote<String> council() {
        return WeightedVote.of(PEOPLE, new Fraction(65, 100)).withMembersAtLeast(15).alwaysWith(24);
    }

    /** Step 4: the power of every country now. */
    static Map<String, Double> powerNow() {
        Map<String, Double> power = new LinkedHashMap<>();
        council().banzhaf().forEach((country, own) -> power.put(country, own.value()));
        return power;
    }

    /** Extra: the power of every country with one more member. Then 55% of the countries is 16 of the 28. */
    static Map<String, Double> powerWith(String newMember, long people) {
        Map<String, Long> all = new LinkedHashMap<>(PEOPLE.votes());
        all.put(newMember, people);
        Map<String, Double> power = new LinkedHashMap<>();
        WeightedVote.of(Tally.of(all), new Fraction(65, 100)).withMembersAtLeast(16).alwaysWith(25).banzhaf()
                .forEach((country, own) -> power.put(country, own.value()));
        return power;
    }

    static double partOfPeople(String country) {
        return (double) PEOPLE.of(country) / PEOPLE.total();
    }

    static Map<String, Double> peopleParts() {
        Map<String, Double> parts = new LinkedHashMap<>();
        PEOPLE.votes().keySet().forEach(country -> parts.put(country, partOfPeople(country)));
        return parts;
    }

    /** Step 4: a circle for every country, and its area follows the part. All circles together are always equally large. */
    static WorldMap circleMap(String title, Color color, Map<String, Double> parts) {
        WorldMap map = emptyMap(title);
        parts.forEach((country, part) -> {
            double radius = Math.sqrt(part * ALL_CIRCLES.si / Math.PI);
            map.addArea(title, GeoPolygon.circle(MIDDLES.get(country), new Length(radius, Length.Unit.m)), color);
        });
        return map;
    }

    /** All circles on the map together. */
    static final Area ALL_CIRCLES = new Area(1_500_000, Area.Unit.km2);

    /** Step 5: can these countries stop a proposal, if all the others are in favor? */
    static boolean canBlock(Set<String> against) {
        Set<String> others = new HashSet<>(PEOPLE.votes().keySet());
        others.removeAll(against);
        return !council().passes(others);
    }

    /** Step 5: all groups of four countries that can stop a proposal. */
    static List<Set<String>> blockingGroupsOfFour() {
        List<String> names = List.copyOf(PEOPLE.votes().keySet());
        List<Set<String>> result = new ArrayList<>();
        for (int a = 0; a < names.size(); a++) {
            for (int b = a + 1; b < names.size(); b++) {
                for (int c = b + 1; c < names.size(); c++) {
                    for (int d = c + 1; d < names.size(); d++) {
                        Set<String> group = Set.of(names.get(a), names.get(b), names.get(c), names.get(d));
                        if (canBlock(group)) {
                            result.add(group);
                        }
                    }
                }
            }
        }
        return result;
    }

    /** Step 6: how many people share one member of the parliament? */
    static double peopleForASeat(String country) {
        return (double) PEOPLE.of(country) / PARLIAMENT.of(country);
    }

    /** Step 6: countries that have fewer people for a seat than the next smaller country. By the rule, there are none. */
    static List<String> exceptions() {
        List<String> smallestFirst = PEOPLE.votes().keySet().stream().sorted(Comparator.comparingLong(PEOPLE::of)).toList();
        List<String> exceptions = new ArrayList<>();
        for (int i = 1; i < smallestFirst.size(); i++) {
            if (peopleForASeat(smallestFirst.get(i)) < peopleForASeat(smallestFirst.get(i - 1))) {
                exceptions.add(smallestFirst.get(i));
            }
        }
        return exceptions;
    }

    /** For the library: the votes of a council as a tally. */
    static Tally<String> tally(Map<String, Integer> votes) {
        Map<String, Long> result = new LinkedHashMap<>();
        votes.forEach((country, own) -> result.put(country, (long) own));
        return Tally.of(result);
    }

    private static Map<String, Integer> council(Object... countriesAndVotes) {
        Map<String, Integer> votes = new LinkedHashMap<>();
        for (int i = 0; i < countriesAndVotes.length; i += 2) {
            votes.put((String) countriesAndVotes[i], (Integer) countriesAndVotes[i + 1]);
        }
        return votes;
    }

    private static Tally<String> people() {
        Map<String, Long> people = new LinkedHashMap<>();
        rows().forEach(parts -> people.put(parts[0], Long.parseLong(parts[1])));
        return Tally.of(people);
    }

    private static Seats<String> parliament() {
        Map<String, Integer> seats = new LinkedHashMap<>();
        rows().forEach(parts -> seats.put(parts[0], Integer.parseInt(parts[2])));
        return new Seats<>(seats);
    }

    private static List<String[]> rows() {
        return Resources.parts("/data/europe/european-union/countries.csv", 3);
    }

    private static Map<String, GeoPlace> middles() {
        Map<String, GeoPlace> middles = new HashMap<>();
        Resources.parts("/data/world/natural-earth/middles.csv", 5).forEach(parts ->
                middles.put(parts[1], new GeoPlace(Double.parseDouble(parts[2]), Double.parseDouble(parts[3]))));
        return middles;
    }

    /** A map of Europe without circles yet. On this map, every circle has the right size. */
    static WorldMap emptyMap(String title) {
        WorldMap map = new WorldMap(title);
        map.setLand(GeoPolygon.fromResource("/data/world/natural-earth/land.csv"));
        map.addProjection("Europe", new MapProjection.AzimuthalEqualArea(new GeoPlace(50, 12)));
        map.startWith("Europe");
        map.setView(new GeoBounds(33, -14, 68, 38));
        map.addSource("People: EUR-Lex, © European Union", "https://eur-lex.europa.eu/eli/dec/2026/2607/oj");
        map.addSource("Made with Natural Earth", "https://www.naturalearthdata.com");
        return map;
    }
}
