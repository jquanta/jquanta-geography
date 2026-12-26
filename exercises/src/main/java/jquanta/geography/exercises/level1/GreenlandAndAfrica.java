package jquanta.geography.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.GreatCircle;
import jquanta.common.maps.MapProjection;
import jquanta.common.maps.WorldMap;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;

/** Solution of the exercise in exercises/docs/level-1/2_greenland_and_africa/greenland_and_africa.md. */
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

        // Step 2
        System.out.println("Greenland: " + squareKilometers(GREENLAND.area()));
        System.out.println("Africa: " + squareKilometers(AFRICA.area()));
        System.out.println("Greenlands in Africa: " + timesAsLarge(AFRICA.area(), GREENLAND.area()));

        // Step 3
        for (MapProjection map : List.of(MERCATOR, EQUAL_AREA, EQUIRECTANGULAR)) {
            int greenland = countSquares(GREENLAND, map);
            int africa = countSquares(AFRICA, map);
            System.out.println(map + ": " + greenland + " and " + africa + " squares, " + (double) africa / greenland);
        }

        // Step 4
        System.out.println("One square: " + squareKilometers(areaOnMap(1)));
        for (GeoPolygon land : List.of(GREENLAND, AFRICA)) {
            Area onMap = areaOnMap(countSquares(land, MERCATOR));
            System.out.println("On the map: " + squareKilometers(onMap) + ", " + timesAsLarge(onMap, land.area())
                    + " times too large");
        }

        // Step 5
        for (int latitude : List.of(0, 45, 60, 72, 80)) {
            System.out.println(latitude + " degrees: " + timesTooLarge(latitude));
        }
        chart().show();

        // Extra challenges
        GeoPolygon moved = moved(GREENLAND, new GeoPlace(72, -40), new GeoPlace(5, 20));
        System.out.println("Greenland in Africa: " + squareKilometers(moved.area()) + ", "
                + countSquares(moved, MERCATOR) + " squares");
        movedMap().show();
        System.out.println("Larger squares: " + countSquares(GREENLAND, MERCATOR, 0.1) + " and "
                + countSquares(AFRICA, MERCATOR, 0.1));
        System.out.println("The Netherlands, at 52 degrees: " + timesTooLarge(52));
        for (String name : List.of("norway", "nigeria", "algeria", "netherlands")) {
            GeoPolygon country = country(name);
            System.out.println(name + ": " + squareKilometers(country.area()) + ", "
                    + countSquares(country, MERCATOR) + " squares");
        }
    }

    /** Step 2: how many times the small area fits in the large one. */
    static double timesAsLarge(Area large, Area small) {
        return large.divide(small).si;
    }

    /** Step 3: puts squared paper on the map, and counts the squares with this land in the middle. */
    static int countSquares(GeoPolygon land, MapProjection map) {
        return countSquares(land, map, SIDE);
    }

    static int countSquares(GeoPolygon land, MapProjection map, double side) {
        int count = 0;
        for (double x = -map.width() / 2 + side / 2; x < map.width() / 2; x += side) {
            for (double y = -map.height() / 2 + side / 2; y < map.height() / 2; y += side) {
                GeoPlace place = map.toPlace(new MapProjection.Point(x, y));
                if (land.contains(place)) {
                    count++;
                }
            }
        }
        return count;
    }

    /** Step 4: how large the squares are together, if the whole map had the scale of the equator. */
    static Area areaOnMap(int squares) {
        Length side = GeoPlace.EARTH_RADIUS.scaleBy(SIDE);
        return side.multiply(side).scaleBy(squares);
    }

    /** Step 5: how many times too large the map of Mercator draws a small piece of land at this latitude. */
    static double timesTooLarge(double latitude) {
        double tooWide = 1 / Math.cos(Math.toRadians(latitude));
        return tooWide * tooWide;
    }

    /** Step 5: from the equator to 80 degrees north. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How many times too large is the land?");
        chart.setXAxis("Latitude (degrees)");
        chart.setYAxis("Times too large");
        for (int latitude = 0; latitude <= 80; latitude += 2) {
            chart.addPoint("Map of Mercator", latitude, timesTooLarge(latitude));
            chart.addPoint("Equal area", latitude, EQUAL_AREA.stretch(new GeoPlace(latitude, 0)).area());
        }
        return chart;
    }

    /** Extra: the outline of a country, such as "norway". */
    static GeoPolygon country(String name) {
        return GeoPolygon.fromResource("/data/world/natural-earth/countries/" + name + ".csv");
    }

    /** Extra: the same land in another place. Every point keeps its distance and its course from the middle. */
    static GeoPolygon moved(GeoPolygon land, GeoPlace from, GeoPlace to) {
        List<GeoPlace> places = new ArrayList<>();
        for (GeoPlace place : land.rings().getFirst().places()) {
            GreatCircle way = new GreatCircle(from, place);
            places.add(to.destination(way.startCourse(), way.length()));
        }
        return GeoPolygon.of(places.toArray(new GeoPlace[0]));
    }

    static WorldMap movedMap() {
        WorldMap map = map();
        map.addArea("Greenland, moved to Africa", moved(GREENLAND, new GeoPlace(72, -40), new GeoPlace(5, 20)));
        return map;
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
