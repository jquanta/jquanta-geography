package jquanta.geography.exercises.level2;

import jquanta.common.Fraction;
import jquanta.common.charts.SimpleChart;
import jquanta.geography.Resources;
import jquanta.maths.voting.DivisorMethod;
import jquanta.maths.voting.QuotaMethod;
import jquanta.maths.voting.Seats;
import jquanta.maths.voting.Tally;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Solution of the exercise in exercises/docs/level-2/6_another_parliament/another_parliament.md. */
public class AnotherParliament {

    /** A part of the country, with its number of districts and the votes for every party there. */
    record Region(String name, int districts, Tally<String> votes) {
    }

    private static final String FOLDER = "/data/united-kingdom/parliament/";
    static final int SEATS = 650;
    /** Small parties and people without a party, all together. They are not one party, so they get no seats from a list. */
    static final String OTHERS = "Others";

    /** All votes in the United Kingdom on 4 July 2024. */
    static final Tally<String> VOTES = votes();
    /** The parliament that came out. */
    static final Seats<String> REAL = realSeats();
    static final List<Region> REGIONS = regions();

    public static void main(String[] args) {
        // Step 1
        print("United Kingdom", REAL);

        // Step 2
        print("Netherlands", netherlands());

        // Step 3
        print("Germany", germany());
        print("Denmark", denmark(SEATS));

        // Step 4
        print("Spain", spain());

        // Step 5
        print("Scotland, 100 extra seats", scotland(100));
        System.out.println("No majority anymore with " + extraSeatsWithoutMajority() + " extra seats");
        distanceChart().show();

        // Step 6
        for (int seats = SEATS; seats < 700; seats++) {
            List<String> losers = losers(denmark(seats), denmark(seats + 1));
            if (!losers.isEmpty()) {
                System.out.println("From " + seats + " to " + (seats + 1) + " seats: a seat less for " + losers);
            }
        }

        // Extra challenges
        System.out.println("Three parties in the Netherlands: " + together(netherlands(), "Labour", "Liberal Democrats", "Greens"));
        System.out.println("Germany without the rule of three districts: "
                + DivisorMethod.SAINTE_LAGUE.divide(VOTES.only(party -> !party.equals(OTHERS) && reaches(party, 5)), SEATS).seats());
        thresholdChart().show();
        for (int percent = 0; percent <= 10; percent++) {
            print("With a threshold of " + percent + "%", withThreshold(percent));
        }
    }

    /** Step 1: the party with more than half of all seats, or "nobody". */
    static String majority(Seats<String> seats) {
        for (String party : seats.seats().keySet()) {
            if (2 * seats.of(party) > seats.total()) {
                return party;
            }
        }
        return "nobody";
    }

    /** Step 1: how far are the seats from the votes? The index of Michael Gallagher: 0 is perfect. */
    static double distance(Seats<String> seats) {
        return seats.gallagherIndex(VOTES);
    }

    /** Step 2: the whole country is one district. A party needs enough votes for one full seat. */
    static Seats<String> netherlands() {
        Tally<String> enough = VOTES.withAtLeast(new Fraction(1, SEATS)).only(party -> !party.equals(OTHERS));
        return DivisorMethod.D_HONDT.divide(enough, SEATS);
    }

    /** Step 3: did this party get at least so many percent of all votes? */
    static boolean reaches(String party, int percent) {
        return 100 * VOTES.of(party) >= percent * VOTES.total();
    }

    /** Step 3: at least 5% of the votes, or the most votes in at least 3 districts. */
    static Seats<String> germany() {
        Tally<String> enough = VOTES.only(party -> !party.equals(OTHERS) && (reaches(party, 5) || REAL.of(party) >= 3));
        return DivisorMethod.SAINTE_LAGUE.divide(enough, SEATS);
    }

    /** Step 3: at least 2% of the votes, or a seat from a district. This is about the parties, and not yet about the places. */
    static Seats<String> denmark(int seats) {
        Tally<String> enough = VOTES.only(party -> !party.equals(OTHERS) && (reaches(party, 2) || REAL.of(party) >= 1));
        return QuotaMethod.HARE.divide(enough, seats);
    }

    /** Step 4: every region has its own seats and its own lists. In each of them, a party needs 3%. */
    static Seats<String> spain() {
        Seats<String> all = new Seats<>(Map.of());
        for (Region region : REGIONS) {
            Tally<String> enough = region.votes().withAtLeast(new Fraction(3, 100));
            all = all.plus(DivisorMethod.D_HONDT.divide(enough, region.districts()));
        }
        return all;
    }

    /** Step 5: everybody keeps the seats of the districts, and there are extra seats for who has too few. */
    static Seats<String> scotland(int extra) {
        return DivisorMethod.D_HONDT.addTo(REAL, VOTES.only(party -> !party.equals(OTHERS)), extra);
    }

    /** Step 5: with how many extra seats does nobody have more than half anymore? */
    static int extraSeatsWithoutMajority() {
        int extra = 0;
        while (!majority(scotland(extra)).equals("nobody")) {
            extra++;
        }
        return extra;
    }

    /** Step 5: more extra seats, and a smaller distance between the seats and the votes. */
    static SimpleChart distanceChart() {
        SimpleChart chart = new SimpleChart("Extra seats repair the districts");
        chart.setXAxis("Extra seats");
        chart.setYAxis("Distance between seats and votes");
        for (int extra = 0; extra <= 650; extra += 10) {
            chart.addPoint("As in Scotland", extra, distance(scotland(extra)));
        }
        return chart;
    }

    /** Step 6: the parties that had more seats before than after. */
    static List<String> losers(Seats<String> before, Seats<String> after) {
        return before.seats().keySet().stream().filter(party -> after.of(party) < before.of(party)).toList();
    }

    /** Extra: the seats in the Dutch way, but only for parties with at least so many percent of all votes. */
    static Seats<String> withThreshold(int percent) {
        Tally<String> enough = VOTES.only(party -> !party.equals(OTHERS) && reaches(party, percent));
        return DivisorMethod.D_HONDT.divide(enough, SEATS);
    }

    /** Extra: how many parties get at least one seat? */
    static int parties(Seats<String> seats) {
        return (int) seats.seats().values().stream().filter(own -> own > 0).count();
    }

    /** Extra: a higher threshold, and fewer parties. */
    static SimpleChart thresholdChart() {
        SimpleChart chart = new SimpleChart("A threshold keeps parties out");
        chart.setXAxis("Threshold (% of all votes)");
        chart.setYAxis("Parties in the parliament");
        for (int percent = 0; percent <= 10; percent++) {
            chart.addPoint("Parties", percent, parties(withThreshold(percent)));
        }
        return chart;
    }

    /** Extra: the seats of these parties together. */
    static int together(Seats<String> seats, String... parties) {
        return Arrays.stream(parties).mapToInt(seats::of).sum();
    }

    /** Prints a parliament, with the largest party first. */
    static void print(String title, Seats<String> seats) {
        System.out.printf("%n%s: %d seats. More than half: %s. Distance: %.1f%n", title, seats.total(), majority(seats), distance(seats));
        List<String> parties = new ArrayList<>(seats.seats().keySet());
        parties.sort((one, other) -> seats.of(other) - seats.of(one));
        for (String party : parties) {
            System.out.printf("  %-25s %4d seats, %5.1f%% of the seats, %5.1f%% of the votes%n", party, seats.of(party),
                    100.0 * seats.of(party) / seats.total(), 100.0 * VOTES.of(party) / VOTES.total());
        }
    }

    private static Tally<String> votes() {
        Map<String, Long> votes = new LinkedHashMap<>();
        Resources.parts(FOLDER + "parties.csv", 3).forEach(parts -> votes.put(parts[0], Long.parseLong(parts[1])));
        return Tally.of(votes);
    }

    private static Seats<String> realSeats() {
        Map<String, Integer> seats = new LinkedHashMap<>();
        Resources.parts(FOLDER + "parties.csv", 3).forEach(parts -> seats.put(parts[0], Integer.parseInt(parts[2])));
        return new Seats<>(seats);
    }

    private static List<Region> regions() {
        List<String> lines = Resources.lines(FOLDER + "regions.csv");
        String[] names = lines.getFirst().split(",\\s*");
        List<Region> regions = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            String[] parts = line.split(",\\s*");
            Map<String, Long> votes = new LinkedHashMap<>();
            for (int i = 2; i < parts.length; i++) {
                votes.put(names[i], Long.parseLong(parts[i]));
            }
            regions.add(new Region(parts[0], Integer.parseInt(parts[1]), Tally.of(votes)));
        }
        return regions;
    }
}
