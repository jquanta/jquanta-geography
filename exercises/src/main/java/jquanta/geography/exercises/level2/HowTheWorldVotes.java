package jquanta.geography.exercises.level2;

import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.WorldMap;
import jquanta.geography.elections.ElectoralSystem;
import jquanta.geography.elections.Parliament;
import org.djunits.quantity.*;

import java.awt.Color;
import java.util.Comparator;
import java.util.List;

/** Solution of the exercise in exercises/docs/level-2/4_how_the_world_votes/how_the_world_votes.md. */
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
        for (ElectoralSystem system : ElectoralSystem.values()) {
            System.out.println(system.description() + ": " + with(PARLIAMENTS, system).size() + " parliaments");
        }

        // Step 2
        peopleMap().show();
        for (String country : List.of("India", "Netherlands", "Malta")) {
            Parliament parliament = parliament(country);
            System.out.println(country + ": " + parliament.people() + " people, radius "
                    + radius(parliament.people()).getInUnit(Length.Unit.km) + " km");
        }

        // Step 3
        List<Parliament> withoutIndia = PARLIAMENTS.stream().filter(parliament -> !parliament.country().equals("India")).toList();
        for (ElectoralSystem system : ElectoralSystem.values()) {
            System.out.println(system.description() + ": " + percent(partOfPeople(PARLIAMENTS, system)) + " of the people, "
                    + percent(partOfPeople(withoutIndia, system)) + " without India");
        }

        // Step 4
        System.out.println("The same as the nearest one: " + sameAsNearest() + " of " + PARLIAMENTS.size());
        System.out.println("By chance: " + sameByChance());

        // Extra challenges
        for (ElectoralSystem system : ElectoralSystem.values()) {
            System.out.println(system.description() + ", the largest: " + largest(system).stream().limit(4)
                    .map(Parliament::country).toList());
        }
        Parliament alone = mostAlone(ElectoralSystem.LIST);
        System.out.println("The loneliest with lists: " + alone.country() + ", "
                + nearest(alone, with(PARLIAMENTS, ElectoralSystem.LIST)).country());
    }

    /** Step 1: the parliaments that are chosen in this way. */
    static List<Parliament> with(List<Parliament> parliaments, ElectoralSystem system) {
        return parliaments.stream().filter(parliament -> parliament.system() == system).toList();
    }

    /** Step 1: a circle for every parliament, all of the same size. */
    static WorldMap parliamentMap() {
        WorldMap map = emptyMap("How is every parliament chosen?");
        for (ElectoralSystem system : ElectoralSystem.values()) {
            for (Parliament parliament : with(PARLIAMENTS, system)) {
                map.addArea(system.description(), GeoPolygon.circle(parliament.middle(), SAME_FOR_ALL), color(system));
            }
        }
        return map;
    }

    /** Step 2: the radius of a circle, in which every person gets the same amount of land. */
    static Length radius(int people) {
        double area = people * LAND_FOR_A_PERSON.si;
        return new Length(Math.sqrt(area / Math.PI), Length.Unit.m);
    }

    /** Step 2: a circle for every parliament, with the size of its people. The large ones first. */
    static WorldMap peopleMap() {
        WorldMap map = emptyMap("Every person gets the same amount of land");
        for (Parliament parliament : PARLIAMENTS.stream().sorted(Comparator.comparingInt(Parliament::people).reversed()).toList()) {
            map.addArea(parliament.system().description(), GeoPolygon.circle(parliament.middle(), radius(parliament.people())),
                    color(parliament.system()));
        }
        return map;
    }

    /** Step 3: which part of all these people live in a country with this system? From 0 to 1. */
    static double partOfPeople(List<Parliament> parliaments, ElectoralSystem system) {
        double own = 0;
        double all = 0;
        for (Parliament parliament : parliaments) {
            all += parliament.people();
            if (parliament.system() == system) {
                own += parliament.people();
            }
        }
        return own / all;
    }

    /** Step 4: the parliament closest to this one, but not this one itself. */
    static Parliament nearest(Parliament parliament, List<Parliament> parliaments) {
        return parliaments.stream().filter(other -> other != parliament)
                .min(Comparator.comparingDouble(other -> parliament.middle().distanceTo(other.middle()).si)).orElseThrow();
    }

    /** Step 4: how many parliaments have the same system as the one closest to them? */
    static long sameAsNearest() {
        return PARLIAMENTS.stream().filter(parliament -> nearest(parliament, PARLIAMENTS).system() == parliament.system()).count();
    }

    /** Step 4: how many would you expect, if neighbors had nothing to do with each other? */
    static double sameByChance() {
        double sum = 0;
        for (ElectoralSystem system : ElectoralSystem.values()) {
            double count = with(PARLIAMENTS, system).size();
            // Each of them has this chance that one of the others has the same system
            sum += count * (count - 1) / (PARLIAMENTS.size() - 1);
        }
        return sum;
    }

    /** Extra: the countries with this system, the one with the most people first. */
    static List<Parliament> largest(ElectoralSystem system) {
        return with(PARLIAMENTS, system).stream().sorted(Comparator.comparingInt(Parliament::people).reversed()).toList();
    }

    /** Extra: the country with this system that is the farthest away from the next one with the same system. */
    static Parliament mostAlone(ElectoralSystem system) {
        List<Parliament> own = with(PARLIAMENTS, system);
        return own.stream().max(Comparator.comparingDouble(
                parliament -> parliament.middle().distanceTo(nearest(parliament, own).middle()).si)).orElseThrow();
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
