package jquanta.geography.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.MapProjection;
import jquanta.common.maps.WorldMap;
import jquanta.geography.Resources;
import jquanta.geography.elections.VotingArea;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

/** Solution of the exercise in exercises/docs/level-2/5_who_draws_the_borders/who_draws_the_borders.md. */
public class WhoDrawsTheBorders {

    static final String TRUMP = "Donald Trump";
    static final String HARRIS = "Kamala Harris";
    static final int DISTRICTS = 4;
    /** Every district has a quarter of the votes, or at most this part more or less. */
    static final double ROOM = 0.06;
    /** The search is happy with this lead, in percent. */
    static final double LEAD = 1;
    /** How easily the search takes a step back at the start. */
    static final double HEAT = 4;

    /** The 99 counties of Iowa, by their name. */
    static final Map<String, VotingArea> COUNTIES = VotingArea.fromResources(
                    "/data/usa/census-bureau/counties.csv", "/data/usa/mit-election-lab/votes_2024.csv").stream()
            .filter(county -> county.state().equals("Iowa")).collect(Collectors.toMap(VotingArea::name, county -> county,
                    (one, two) -> one, TreeMap::new));
    /** A quarter of all votes in Iowa. */
    static final double QUARTER = totalVotes(COUNTIES.keySet()) / (double) DISTRICTS;
    /** For every county, the counties next to it. */
    static final Map<String, List<String>> NEIGHBORS = neighbors();
    /** The real map: for every county, the number of its district, from 1 to 4. */
    static final Map<String, Integer> REAL = realMap();

    public static void main(String[] args) {
        // Step 1
        districtMap("The real districts of Iowa", REAL).show();
        print(REAL);

        // Step 2
        System.out.println("The real map is allowed: " + isAllowed(REAL));

        // Step 3
        Map<String, Integer> forHarris = search(HARRIS, 2, 40_000, new Random(5));
        districtMap("A map for Harris", forHarris).show();
        print(forHarris);

        // Step 4
        for (Map<String, Integer> plan : List.of(REAL, forHarris)) {
            System.out.println("Wasted: Trump " + (int) wastedVotes(plan, TRUMP) + ", Harris " + (int) wastedVotes(plan, HARRIS)
                    + ", efficiency gap " + percent(efficiencyGap(plan)));
        }

        // Step 5
        List<Map<String, Integer>> maps = randomMaps(3_000, 100, new Random(1));
        for (int i = 0; i <= DISTRICTS; i++) {
            int number = i;
            System.out.println(i + " districts for Harris: " + maps.stream().filter(plan -> districtsOf(plan, HARRIS) == number)
                    .count() + " maps");
        }
        secondBestChart(maps, forHarris).show();

        // Extra challenges
        System.out.println("Three for Harris: " + search(HARRIS, 3, 40_000, new Random(1)));
        Map<String, Integer> neat = neatSearch(HARRIS, 2, 40, 40_000, new Random(1));
        System.out.println("Pairs of neighbors in two districts: real map " + borderPairs(REAL) + ", map of step 3 "
                + borderPairs(forHarris) + ", random maps on average "
                + Math.round(maps.stream().mapToInt(WhoDrawsTheBorders::borderPairs).average().orElseThrow())
                + ", neat map for Harris " + borderPairs(neat));
        districtMap("A neat map for Harris", neat).show();
        print(neat);
    }

    /** Step 1: the votes for this candidate in one district. */
    static int votes(Map<String, Integer> plan, int district, String candidate) {
        int sum = 0;
        for (String county : countiesOf(plan, district)) {
            sum += COUNTIES.get(county).votes(candidate);
        }
        return sum;
    }

    /** Step 1: how many districts does this candidate win? */
    static int districtsOf(Map<String, Integer> plan, String candidate) {
        int count = 0;
        for (int district = 1; district <= DISTRICTS; district++) {
            if (votes(plan, district, candidate) > votes(plan, district, other(candidate))) {
                count++;
            }
        }
        return count;
    }

    /** Step 2: can you walk from every county to every other one, without leaving this group? */
    static boolean isConnected(Set<String> counties) {
        if (counties.isEmpty()) {
            return false;
        }
        Set<String> seen = new HashSet<>();
        ArrayDeque<String> toVisit = new ArrayDeque<>();
        String start = counties.iterator().next();
        seen.add(start);
        toVisit.add(start);
        while (!toVisit.isEmpty()) {
            for (String neighbor : NEIGHBORS.get(toVisit.remove())) {
                if (counties.contains(neighbor) && seen.add(neighbor)) {
                    toVisit.add(neighbor);
                }
            }
        }
        return seen.size() == counties.size();
    }

    /** Step 2: how far is this district from a quarter of all votes? 0.05 is 5% more or less. */
    static double sizeDifference(Map<String, Integer> plan, int district) {
        return Math.abs(totalVotes(countiesOf(plan, district)) / QUARTER - 1);
    }

    /** Step 2: does every district have the right size, and is it in one piece? */
    static boolean isAllowed(Map<String, Integer> plan) {
        for (int district = 1; district <= DISTRICTS; district++) {
            if (sizeDifference(plan, district) > ROOM) {
                return false;
            }
        }
        for (int district = 1; district <= DISTRICTS; district++) {
            if (!isConnected(countiesOf(plan, district))) {
                return false;
            }
        }
        return true;
    }

    /** One county goes to the district of one of its neighbors. If that cuts a district in pieces, you get the old map back. */
    static Map<String, Integer> change(Map<String, Integer> plan, Random random) {
        List<String> names = List.copyOf(plan.keySet());
        String county = names.get(random.nextInt(names.size()));
        List<String> neighbors = NEIGHBORS.get(county);
        int from = plan.get(county);
        int to = plan.get(neighbors.get(random.nextInt(neighbors.size())));
        if (from == to) {
            return plan;
        }
        Map<String, Integer> changed = new TreeMap<>(plan);
        changed.put(county, to);
        // The other district gets a neighbor, so it stays in one piece
        return isConnected(countiesOf(changed, from)) ? changed : plan;
    }

    /** Step 3: the lead of this candidate in every district, in percent of the votes for the two. The best one first. */
    static List<Double> leads(Map<String, Integer> plan, String candidate) {
        List<Double> leads = new ArrayList<>();
        for (int district = 1; district <= DISTRICTS; district++) {
            double own = votes(plan, district, candidate);
            double others = votes(plan, district, other(candidate));
            leads.add(100 * (own - others) / (own + others));
        }
        leads.sort(Comparator.reverseOrder());
        return leads;
    }

    /** Step 3: how far is this map from what you want? It is 0 if the candidate wins so many districts, and all sizes are right. */
    static double distanceToGoal(Map<String, Integer> plan, String candidate, int districts) {
        double distance = 0;
        for (int district = 1; district <= DISTRICTS; district++) {
            distance += Math.max(0, 100 * (sizeDifference(plan, district) - ROOM));
        }
        for (double lead : leads(plan, candidate).subList(0, districts)) {
            distance += Math.max(0, LEAD - lead);
        }
        return distance;
    }

    /** Step 3: tries random changes, until the map is what you want. If there is none after so many tries, you get null. */
    static Map<String, Integer> search(String candidate, int districts, int tries, Random random) {
        return search(plan -> distanceToGoal(plan, candidate, districts), tries, random);
    }

    /** The same search, for every goal that you can think of. */
    static Map<String, Integer> search(ToDoubleFunction<Map<String, Integer>> goal, int tries, Random random) {
        Map<String, Integer> plan = REAL;
        double distance = goal.applyAsDouble(plan);
        for (int i = 0; i < tries && distance > 0; i++) {
            Map<String, Integer> changed = change(plan, random);
            double newDistance = goal.applyAsDouble(changed);
            // At first, a step back is often fine. Later on, it is hardly ever
            double heat = HEAT * (1 - (double) i / tries);
            if (newDistance <= distance || random.nextDouble() < Math.exp((distance - newDistance) / heat)) {
                plan = changed;
                distance = newDistance;
            }
        }
        return distance > 0 ? null : plan;
    }

    /** Step 4: the votes of this candidate that didn't help to win a district. */
    static double wastedVotes(Map<String, Integer> plan, String candidate) {
        double wasted = 0;
        for (int district = 1; district <= DISTRICTS; district++) {
            int own = votes(plan, district, candidate);
            int others = votes(plan, district, other(candidate));
            wasted += own > others ? own - (own + others) / 2.0 : own;
        }
        return wasted;
    }

    /** Step 4: more than 0 if Harris wasted more votes, less than 0 if Trump did. */
    static double efficiencyGap(Map<String, Integer> plan) {
        double both = 0;
        for (VotingArea county : COUNTIES.values()) {
            both += county.votes(TRUMP) + county.votes(HARRIS);
        }
        return (wastedVotes(plan, HARRIS) - wastedVotes(plan, TRUMP)) / both;
    }

    /** Step 5: maps that nobody drew for a candidate. Between two of them, there are so many random changes. */
    static List<Map<String, Integer>> randomMaps(int count, int changes, Random random) {
        List<Map<String, Integer>> maps = new ArrayList<>();
        Map<String, Integer> plan = REAL;
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < changes; j++) {
                Map<String, Integer> changed = change(plan, random);
                if (changed != plan && isAllowed(changed)) {
                    plan = changed;
                }
            }
            maps.add(plan);
        }
        return maps;
    }

    /** Step 5: the lead of Harris in her second best district, on the random maps. Two lines go straight up: the other two maps. */
    static SimpleChart secondBestChart(List<Map<String, Integer>> maps, Map<String, Integer> drawn) {
        SimpleChart chart = new SimpleChart("The second best district of Harris");
        chart.setXAxis("Her lead there (%), less than 0 if she loses it");
        chart.setYAxis("Number of maps");
        Map<Long, Integer> counts = new TreeMap<>();
        for (Map<String, Integer> plan : maps) {
            counts.merge(Math.round(leads(plan, HARRIS).get(1)), 1, Integer::sum);
        }
        counts.forEach((lead, count) -> chart.addPoint("Random maps", lead, count));
        int highest = Collections.max(counts.values());
        chart.addPoint("The real map", leads(REAL, HARRIS).get(1), 0);
        chart.addPoint("The real map", leads(REAL, HARRIS).get(1), highest);
        chart.addPoint("The map of step 3", leads(drawn, HARRIS).get(1), 0);
        chart.addPoint("The map of step 3", leads(drawn, HARRIS).get(1), highest);
        return chart;
    }

    /** Extra: how many pairs of neighbors are in two different districts? A neat map with short borders has few of them. */
    static int borderPairs(Map<String, Integer> plan) {
        int pairs = 0;
        for (String county : NEIGHBORS.keySet()) {
            for (String neighbor : NEIGHBORS.get(county)) {
                // Every pair is in the list twice, so count only one of the two
                if (county.compareTo(neighbor) < 0 && !plan.get(county).equals(plan.get(neighbor))) {
                    pairs++;
                }
            }
        }
        return pairs;
    }

    /** Extra: a map that also has short borders. Four pairs too many are as bad as 1% too little lead. */
    static Map<String, Integer> neatSearch(String candidate, int districts, int mostPairs, int tries, Random random) {
        return search(plan -> distanceToGoal(plan, candidate, districts) + Math.max(0, borderPairs(plan) - mostPairs) / 4.0,
                tries, random);
    }

    static String other(String candidate) {
        return candidate.equals(TRUMP) ? HARRIS : TRUMP;
    }

    /** The counties in this district. */
    static Set<String> countiesOf(Map<String, Integer> plan, int district) {
        Set<String> counties = new HashSet<>();
        plan.forEach((county, number) -> {
            if (number == district) {
                counties.add(county);
            }
        });
        return counties;
    }

    /** All votes in these counties, also the ones for other candidates. */
    static int totalVotes(Collection<String> counties) {
        return counties.stream().mapToInt(county -> COUNTIES.get(county).totalVotes()).sum();
    }

    private static Map<String, List<String>> neighbors() {
        Map<String, List<String>> result = new TreeMap<>();
        for (VotingArea county : COUNTIES.values()) {
            result.put(county.name(), COUNTIES.values().stream().filter(other -> other != county && other.touches(county))
                    .map(VotingArea::name).toList());
        }
        return result;
    }

    private static Map<String, Integer> realMap() {
        Map<String, Integer> result = new TreeMap<>();
        for (String[] parts : Resources.parts("/data/usa/iowa-legislature/districts.csv", 2)) {
            result.put(parts[0], Integer.parseInt(parts[1]));
        }
        return result;
    }

    static void print(Map<String, Integer> plan) {
        for (int district = 1; district <= DISTRICTS; district++) {
            double all = totalVotes(countiesOf(plan, district));
            System.out.println("District " + district + ": " + countiesOf(plan, district).size() + " counties, " + (int) all
                    + " votes, Trump " + percent(votes(plan, district, TRUMP) / all) + ", Harris "
                    + percent(votes(plan, district, HARRIS) / all));
        }
    }

    /** Every district has its own color: red shades if Trump wins there, and blue shades if Harris does. */
    static WorldMap districtMap(String title, Map<String, Integer> plan) {
        List<Color> reds = List.of(new Color(0xB3331E), new Color(0xE58A78), new Color(0xD0604B), new Color(0xF2B8AB));
        List<Color> blues = List.of(new Color(0x1F5FA8), new Color(0x7FA8D6), new Color(0x4A82C0), new Color(0xB0CBE8));
        WorldMap map = new WorldMap(title);
        map.addProjection("Iowa", new MapProjection.AzimuthalEqualArea(new GeoPlace(42, -93.5)));
        map.startWith("Iowa");
        map.setView(new GeoBounds(40.3, -96.7, 43.6, -90.1));
        for (int district = 1; district <= DISTRICTS; district++) {
            boolean harris = votes(plan, district, HARRIS) > votes(plan, district, TRUMP);
            for (String county : countiesOf(plan, district)) {
                map.addArea("District " + district + ": " + (harris ? HARRIS : TRUMP), COUNTIES.get(county).outline(),
                        (harris ? blues : reds).get(district - 1));
            }
        }
        map.addSource("Votes: MIT Election Data and Science Lab", "https://doi.org/10.7910/DVN/VOQCHQ");
        map.addSource("Counties: U.S. Census Bureau", "https://www.census.gov");
        map.addSource("Districts: Iowa Legislature", "https://www.legis.iowa.gov");
        return map;
    }

    /** Such as "49.8%". */
    static String percent(double part) {
        return String.format("%.1f%%", 100 * part);
    }
}
