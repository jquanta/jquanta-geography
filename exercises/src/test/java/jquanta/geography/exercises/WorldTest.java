package jquanta.geography.exercises;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.geography.transport.ShippingRoute;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the land of the world, and the routes of the ships.
 */
public class WorldTest {

    private static final GeoPolygon LAND = GeoPolygon.fromResource("/data/world/natural-earth/land.csv");

    @Test
    public void testTheSizeOfTheLand() {
        // About 29% of the Earth is land: 149 million square kilometers. A rough map is 1 or 2 percent off
        assertEquals(149e6, LAND.area().getInUnit(Area.Unit.km2), 3e6);
    }

    @Test
    public void testPlacesOnLandAndAtSea() {
        assertTrue(LAND.contains(new GeoPlace(52.09, 5.12)), "Utrecht");
        assertTrue(LAND.contains(new GeoPlace(-1.29, 36.82)), "Nairobi");
        assertTrue(LAND.contains(new GeoPlace(-90, 0)), "the South Pole");
        assertTrue(LAND.contains(new GeoPlace(66.5, 179.9)), "the east of Russia, before 180 degrees");
        assertTrue(LAND.contains(new GeoPlace(66.5, -179.9)), "the east of Russia, after 180 degrees");
        assertFalse(LAND.contains(new GeoPlace(90, 0)), "the North Pole");
        assertFalse(LAND.contains(new GeoPlace(56, 3)), "the North Sea");
        assertFalse(LAND.contains(new GeoPlace(42, 50.5)), "the Caspian Sea");
        assertFalse(LAND.contains(new GeoPlace(0, 180)), "the Pacific Ocean");
    }

    @Test
    public void testGreenlandAndAfrica() {
        GeoPolygon greenland = GeoPolygon.fromResource("/data/world/natural-earth/greenland.csv");
        GeoPolygon africa = GeoPolygon.fromResource("/data/world/natural-earth/africa.csv");

        assertTrue(greenland.contains(new GeoPlace(72, -40)), "the middle of Greenland");
        assertFalse(greenland.contains(new GeoPlace(65, -18)), "Iceland");
        assertTrue(africa.contains(new GeoPlace(30.04, 31.24)), "Cairo");
        assertTrue(africa.contains(new GeoPlace(-33.5, 19.5)), "South Africa");
        assertTrue(africa.contains(new GeoPlace(-20, 47)), "Madagascar");
        assertFalse(africa.contains(new GeoPlace(29.5, 34)), "the Sinai, on the other side of the Suez Canal");
    }

    @Test
    public void testTheShipsStayAtSea() {
        // The Panama Canal is about 80 kilometers long. The Suez Canal is 193 kilometers long, and this rough map doesn't have
        // the Gulf of Suez, 300 kilometers more
        Map<String, Double> maxKilometers = Map.of("rotterdam_singapore_africa", 5.0, "new_york_san_francisco_cape_horn", 5.0,
                "new_york_san_francisco_panama", 100.0, "rotterdam_singapore_suez", 500.0);
        // All routes at the same time, because each of them takes a while
        maxKilometers.entrySet().parallelStream().forEach(entry -> assertOverLand(entry.getValue(), route(entry.getKey())));
    }

    @Test
    public void testTwoRoutesStartAndEndInTheSamePlace() {
        assertSameEnds(route("rotterdam_singapore_suez"), route("rotterdam_singapore_africa"));
        assertSameEnds(route("new_york_san_francisco_panama"), route("new_york_san_francisco_cape_horn"));
    }

    private static ShippingRoute route(String file) {
        return ShippingRoute.fromResource(file, "/routes/" + file + ".csv");
    }

    private static void assertOverLand(double maxKilometers, ShippingRoute route) {
        double kilometers = route.overLand(LAND).getInUnit(Length.Unit.km);
        assertTrue(kilometers <= maxKilometers, route.name() + " goes " + kilometers + " km over land");
    }

    private static void assertSameEnds(ShippingRoute first, ShippingRoute second) {
        List<GeoPlace> one = first.places();
        List<GeoPlace> two = second.places();
        assertEquals(one.getFirst(), two.getFirst());
        assertEquals(one.getLast(), two.getLast());
    }
}
