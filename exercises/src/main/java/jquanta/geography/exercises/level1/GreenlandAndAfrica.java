package jquanta.geography.exercises.level1;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.MapProjection;
import jquanta.common.maps.WorldMap;
import org.djunits.quantity.*;

/**
 * Exercise: how many times does Greenland fit in Africa, on the map and in reality?
 *
 * The assignment is in exercises/docs/level-1/2_greenland_and_africa. Every method below that says TODO is yours to finish.
 */
public class GreenlandAndAfrica {

    static final GeoPolygon GREENLAND = GeoPolygon.fromResource("/data/world/natural-earth/greenland.csv");
    static final GeoPolygon AFRICA = GeoPolygon.fromResource("/data/world/natural-earth/africa.csv");

    static final MapProjection MERCATOR = new MapProjection.Mercator();
    static final MapProjection EQUAL_AREA = new MapProjection.EqualArea();
    static final MapProjection EQUIRECTANGULAR = new MapProjection.Equirectangular();

    /** The side of one square of our squared paper. On the map, one radius of the Earth is 1. */
    static final double SIDE = 0.01;

    public static void main(String[] args) {
        // Step 1
        showMap();

        // Your program starts here
    }

    /** Step 2: how many times the small area fits in the large one. */
    static double timesAsLarge(Area large, Area small) {
        return 0; // TODO
    }

    /** Step 3: puts squared paper on the map, and counts the squares with this land in the middle. */
    static int countSquares(GeoPolygon land, MapProjection map) {
        return 0; // TODO
    }

    /** Step 4: how large the squares are together, if the whole map had the scale of the equator. */
    static Area areaOnMap(int squares) {
        return null; // TODO
    }

    /** Step 5: how many times too large the map of Mercator draws a small piece of land at this latitude. */
    static double timesTooLarge(double latitude) {
        return 0; // TODO
    }

    /** Step 1: Greenland and Africa on a map of the world. You don't need internet for it. */
    static void showMap() {
        map().show();
    }

    static WorldMap map() {
        WorldMap map = new WorldMap("Greenland and Africa");
        map.setLand(GeoPolygon.fromResource("/data/world/natural-earth/land.csv"));
        map.addSource("Made with Natural Earth", "https://www.naturalearthdata.com");
        map.addArea("Greenland", GREENLAND);
        map.addArea("Africa", AFRICA);
        return map;
    }

    /** Such as "30.37 million km2", to print an area. */
    static String squareKilometers(Area area) {
        double millions = area.getInUnit(Area.Unit.km2) / 1_000_000;
        return millions < 0.1 ? String.format("%.0f km2", millions * 1_000_000) : String.format("%.2f million km2", millions);
    }
}
