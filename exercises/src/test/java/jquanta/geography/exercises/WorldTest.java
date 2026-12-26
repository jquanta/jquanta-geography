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
    public void testSouthAmericaAndAntarctica() {
        GeoPolygon southAmerica = GeoPolygon.fromResource("/data/world/natural-earth/south_america.csv");
        GeoPolygon antarctica = GeoPolygon.fromResource("/data/world/natural-earth/antarctica.csv");

        assertEquals(17.8e6, southAmerica.area().getInUnit(Area.Unit.km2), 0.3e6);
        assertTrue(southAmerica.contains(new GeoPlace(4.71, -74.07)), "Bogota");
        assertTrue(southAmerica.contains(new GeoPlace(-54, -68)), "Tierra del Fuego");
        assertFalse(southAmerica.contains(new GeoPlace(8.5, -80.5)), "Panama");
        // Natural Earth leaves out most of the ice that floats on the sea. With it, books give 14 million
        assertEquals(12.3e6, antarctica.area().getInUnit(Area.Unit.km2), 0.3e6);
        assertTrue(antarctica.contains(new GeoPlace(-90, 0)), "the South Pole");
        assertFalse(antarctica.contains(new GeoPlace(-54, -68)), "Tierra del Fuego");
    }

    @Test
    public void testTheCountriesAreInTheRightPlaceAndHaveTheRightSize() {
        // The file, its size in a book in square kilometers, and a place in the middle of the country
        String countries = """
                algeria, 2381741, 28, 3
                australia, 7688287, -25, 134
                austria, 83879, 47.5, 14
                belgium, 30689, 50.6, 4.7
                brazil, 8510346, -10, -53
                canada, 9984670, 60, -110
                colombia, 1141748, 4.7, -74.1
                congo_kinshasa, 2344858, -3, 23
                denmark, 42951, 56.2, 9.4
                finland, 338462, 64, 27
                france, 551500, 46.7, 2.5
                germany, 357600, 51, 10
                iceland, 103125, 64.8, -18.5
                indonesia, 1904569, -0.5, 114
                ireland, 70273, 53.3, -8
                italy, 301340, 43, 12.5
                kazakhstan, 2724900, 48, 67
                madagascar, 587041, -19, 47
                mexico, 1972550, 23.5, -102.5
                mongolia, 1564116, 47, 104
                netherlands, 37390, 52.09, 5.12
                new_zealand, 268021, -43.5, 171.5
                nigeria, 923769, 9.5, 8
                norway, 385207, 61.5, 9
                peru, 1285216, -10, -75.5
                poland, 312696, 52, 19.5
                portugal, 92212, 39.5, -8
                south_africa, 1221037, -29, 24
                spain, 505990, 40, -4
                sweden, 450295, 63, 16
                switzerland, 41285, 46.8, 8.2
                united_kingdom, 243610, 52.5, -1.5
                united_states, 9525067, 40, -100
                """;
        for (String line : countries.lines().toList()) {
            String[] parts = line.split(", ");
            GeoPolygon country = country(parts[0]);
            GeoPlace middle = new GeoPlace(Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
            assertTrue(country.contains(middle), parts[0]);
            // A rough outline is a few percent off
            double timesTheBook = country.area().getInUnit(Area.Unit.km2) / Double.parseDouble(parts[1]);
            assertEquals(1, timesTheBook, 0.05, parts[0]);
        }
    }

    @Test
    public void testLesothoIsNotInSouthAfrica() {
        assertFalse(country("south_africa").contains(new GeoPlace(-29.5, 28.2)));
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

    private static GeoPolygon country(String file) {
        return GeoPolygon.fromResource("/data/world/natural-earth/countries/" + file + ".csv");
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
