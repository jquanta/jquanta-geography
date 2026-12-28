package jquanta.geography.exercises.level2;

import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.WorldMap;
import jquanta.geography.elections.ElectoralSystem;
import jquanta.geography.elections.Parliament;
import org.djunits.quantity.*;

import java.awt.Color;
import java.util.Comparator;
import java.util.List;

/**
 * Exercise: how does the world choose its parliaments, and which way is the most common?
 *
 * The assignment is in exercises/docs/level-2/4_how_the_world_votes. Every method below that says TODO is yours to finish.
 */
public class HowTheWorldVotes {

    static final List<Parliament> PARLIAMENTS = Parliament.fromResources(
            "/data/world/natural-earth/middles.csv", "/data/world/v-dem/systems.csv");

    /** On the first map, every parliament has a circle of this size. */
    static final Length SAME_FOR_ALL = new Length(250, Length.Unit.km);
    /** On the second map, every person gets this much land: 50 by 50 meters. */
    static final Area LAND_FOR_A_PERSON = new Area(2_500, Area.Unit.m2);

    public static void main(String[] args) {
        // Step 1
        parliamentMap().show();

        // Your program starts here
    }

    /** Step 1: the parliaments that are chosen in this way. */
    static List<Parliament> with(List<Parliament> parliaments, ElectoralSystem system) {
        return null; // TODO
    }

    /** Step 1: a circle for every parliament, all of the same size. */
    static WorldMap parliamentMap() {
        WorldMap map = emptyMap("How is every parliament chosen?");
        // TODO: add a circle for every parliament, in the color of its system
        return map;
    }

    /** Step 2: the radius of a circle, in which every person gets the same amount of land. */
    static Length radius(int people) {
        return null; // TODO
    }

    /** Step 2: a circle for every parliament, with the size of its people. */
    static WorldMap peopleMap() {
        WorldMap map = emptyMap("Every person gets the same amount of land");
        // TODO: add a circle for every parliament, with the right radius
        return map;
    }

    /** Step 3: which part of all these people live in a country with this system? From 0 to 1. */
    static double partOfPeople(List<Parliament> parliaments, ElectoralSystem system) {
        return 0; // TODO
    }

    /** Step 4: the parliament closest to this one, but not this one itself. */
    static Parliament nearest(Parliament parliament, List<Parliament> parliaments) {
        return null; // TODO
    }

    /** Step 4: how many parliaments have the same system as the one closest to them? */
    static long sameAsNearest() {
        return 0; // TODO
    }

    /** Step 4: how many would you expect, if neighbors had nothing to do with each other? */
    static double sameByChance() {
        return 0; // TODO
    }

    static Parliament parliament(String country) {
        return PARLIAMENTS.stream().filter(parliament -> parliament.country().equals(country)).findFirst().orElseThrow();
    }

    static Color color(ElectoralSystem system) {
        return switch (system) {
            case PLURALITY -> new Color(0xC8452F);
            case TWO_ROUNDS -> new Color(0xD98200);
            case RANKED -> new Color(0x8E44AD);
            case LIST -> new Color(0x1F5FA8);
            case MIXED -> new Color(0x2F8F4E);
            case ONE_VOTE -> new Color(0x59616D);
        };
    }

    /** A map of the world without circles yet. On this map, every circle has the right size. */
    static WorldMap emptyMap(String title) {
        WorldMap map = new WorldMap(title);
        map.setLand(GeoPolygon.fromResource("/data/world/natural-earth/land.csv"));
        map.startWith("Equal area");
        map.addSource("Electoral systems: V-Dem", "https://doi.org/10.23696/vdemds26");
        map.addSource("Made with Natural Earth", "https://www.naturalearthdata.com");
        return map;
    }

    /** Such as "49.8%". */
    static String percent(double part) {
        return String.format("%.1f%%", 100 * part);
    }
}
