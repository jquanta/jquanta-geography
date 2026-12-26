package jquanta.geography.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.ColorScale;
import jquanta.common.maps.DutchGrid;
import jquanta.common.maps.GeoGrid;
import jquanta.common.maps.SimpleMap;
import jquanta.geography.water.ElevationGrid;
import jquanta.geography.water.ElevationGrid.Square;
import org.djunits.quantity.*;

import java.util.Set;

/**
 * Exercise: Which part of the Netherlands is below the storm?
 *
 * The assignment is in exercises/docs/level-2/3_below_the_storm/below_the_storm.md. Every method below that says TODO is yours
 * to finish.
 */
public class BelowTheStorm {

    /** The whole country in squares of 500 by 500 meters, without its dikes. */
    static final ElevationGrid COUNTRY = ElevationGrid.fromResources(new DutchGrid(10_000, 618_500),
            "/data/netherlands/ahn/heights.txt", "/data/netherlands/cbs/people.txt");

    /** The sea on a normal day. */
    static final Length TODAY = meters(0);
    /** The sea at Vlissingen in the night of 1 February 1953. */
    static final Length STORM = meters(4.55);

    static final ColorScale DEPTH = ColorScale.water(0, 8, "m");

    public static void main(String[] args) {
        heightMap().show();

        // Your program starts here
    }

    static Length meters(double height) {
        return new Length(height, Length.Unit.m);
    }

    /** Step 1: how high is the land? This one is ready for you. */
    static SimpleMap heightMap() {
        SimpleMap map = new SimpleMap("How high is the Netherlands?");
        map.addGrid("Meters above the sea", COUNTRY.grid(square -> COUNTRY.height(square).si), ColorScale.of(-5, 20, "m"));
        map.addSource("Heights: AHN", "https://www.ahn.nl");
        return map;
    }

    /** Step 1: all squares of land that are lower than the sea. */
    static Set<Square> below(Length sea) {
        // TODO
        return null;
    }

    /** Step 1: which part of all land is this, in percent? */
    static double percentOfLand(Set<Square> squares) {
        // TODO
        return 0;
    }

    /** Step 3: can the water stand in this square? */
    static boolean canBeWet(Square square, Length sea) {
        // TODO
        return false;
    }

    /** Step 3: all squares that the water reaches from the open sea. */
    static Set<Square> flooded(Length sea) {
        // TODO
        return null;
    }

    /** A map of these squares, with how deep they are below the sea. This one is ready for you. */
    static SimpleMap depthMap(String title, Set<Square> squares, Length sea) {
        SimpleMap map = new SimpleMap(title);
        map.addGrid("Meters below the sea", depths(squares, sea), DEPTH);
        map.addSource("Heights: AHN", "https://www.ahn.nl");
        return map;
    }

    /** For every square in the set, how deep it is below the sea. The other squares have no color. */
    static GeoGrid depths(Set<Square> squares, Length sea) {
        return COUNTRY.grid(square -> squares.contains(square) ? sea.si - COUNTRY.height(square).si : Double.NaN);
    }

    /** Step 4: a map with a slider for the height of the sea. */
    static SimpleMap floodMap() {
        SimpleMap map = new SimpleMap("A country without dikes");
        // TODO: add a slider, and the water for that height
        map.addSource("Heights: AHN", "https://www.ahn.nl");
        return map;
    }

    /** Step 4: how much land is under water, for every height of the sea? */
    static SimpleChart areaChart() {
        SimpleChart chart = new SimpleChart("How much land does the sea take?");
        chart.setXAxis("Height of the sea (m)");
        chart.setYAxis("Part of the land (%)");
        // TODO: add the points of two lines
        return chart;
    }

    /** Prints how much land this is, and how many people live there. This one is ready for you. */
    static void print(String name, Set<Square> squares) {
        System.out.printf("%s: %s, %.0f km², %,d people%n", name, percent(squares),
                COUNTRY.area(squares).getInUnit(Area.Unit.km2), COUNTRY.people(squares));
    }

    /** Such as "54.0%" of all land. */
    static String percent(Set<Square> squares) {
        return String.format("%.1f%%", percentOfLand(squares));
    }
}
