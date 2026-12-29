package jquanta.geography.exercises.level1;

import jquanta.geography.plates.DeepTime;
import jquanta.geography.plates.TectonicPlate;
import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.WorldMap;
import org.djunits.quantity.*;

import java.awt.Color;
import java.util.List;

/**
 * Exercise: when were Brazil and Africa one piece of land?
 *
 * The assignment is in exercises/docs/level-1/3_continents_that_fit. Every method below
 * that says TODO is yours to finish.
 */
public class ContinentsThatFit {

    /** The most eastern part of Brazil. */
    static final GeoPlace BRAZIL = new GeoPlace(-7.5, -34.8);
    /** The corner of Africa, in Cameroon. */
    static final GeoPlace CAMEROON = new GeoPlace(4.0, 9.5);
    static final TectonicPlate AFRICA = TectonicPlate.AFRICA;
    static final TectonicPlate SOUTH_AMERICA = TectonicPlate.SOUTH_AMERICA;
    static final Duration ONE_YEAR = new Duration(365.25, Duration.Unit.day);

    public static void main(String[] args) {
        map(0).show();

        // Your program starts here
    }

    /** Step 2: how far something with this speed goes in a year. */
    static Length inOneYear(Speed speed) {
        return null; // TODO
    }

    /** Step 3: how long it takes to go this far with this speed. */
    static Duration time(Length distance, Speed speed) {
        return null; // TODO
    }

    /** Step 4: how far Brazil was from Cameroon, this many million years ago. */
    static Length distance(double millionYearsAgo) {
        return null; // TODO
    }

    /** Step 4: how many million years ago they were the closest, from 0 to 250. */
    static int closest() {
        return 0; // TODO
    }

    /** Step 5: the speed that you need to go this far in this time. */
    static Speed speed(Length distance, Duration time) {
        return null; // TODO
    }

    static double centimeters(Length length) {
        return length.getInUnit(Length.Unit.cm);
    }

    /** The two continents, this many million years ago. Ready for you. */
    static WorldMap map(double millionYearsAgo) {
        Duration back = DeepTime.millionYears(-millionYearsAgo);
        WorldMap map = new WorldMap(String.format("%.0f million years ago", millionYearsAgo));
        map.setView(new GeoBounds(-62, -100, 45, 70));
        map.startWith("Equirectangular");
        map.addArea("Africa", AFRICA.move(GeoPolygon.fromResource("/data/world/natural-earth/africa.csv"), back),
                new Color(0xE07B39));
        map.addArea("South America", SOUTH_AMERICA.move(GeoPolygon.fromResource("/data/world/natural-earth/south_america.csv"), back),
                new Color(0x2F7F79));
        for (var town : List.of(CAMEROON, BRAZIL)) {
            boolean africa = town.equals(CAMEROON);
            map.addPlace(africa ? "Cameroon" : "Brazil", (africa ? AFRICA : SOUTH_AMERICA).move(town, back));
        }
        map.addSource("Made with Natural Earth", "https://www.naturalearthdata.com");
        return map;
    }
}
