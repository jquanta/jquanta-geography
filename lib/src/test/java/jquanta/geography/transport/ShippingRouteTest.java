package jquanta.geography.transport;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import org.djunits.quantity.Length;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ShippingRouteTest {

    private static final double QUARTER = 6371.0088 * Math.PI / 2;

    private static GeoPlace place(double latitude, double longitude) {
        return new GeoPlace(latitude, longitude);
    }

    /** From the equator to the North Pole, and down again on another side: half of the way around the Earth. */
    @Test
    public void testTheLengthIsAllPiecesTogether() {
        ShippingRoute route = new ShippingRoute("Over the pole", List.of(place(0, 0), place(90, 0), place(0, 70)));
        assertEquals(2 * QUARTER, route.length().getInUnit(Length.Unit.km), 30);
        assertEquals(route.length().si(), route.corridor().length().si(), 1e-6);
        assertEquals(3, route.corridor().places().size());
    }

    @Test
    public void testAFile() {
        ShippingRoute route = ShippingRoute.fromResource("Test", "/routes/test.csv");
        assertEquals("Test", route.name());
        assertEquals(List.of(place(0, -10), place(0, 0), place(0, 10)), route.places());
        assertThrows(IllegalArgumentException.class, () -> ShippingRoute.fromResource("Test", "/routes/no_such_file.csv"));
    }

    /** A square island on the equator, 10 degrees wide. The route goes right through the middle: over half of its 20 degrees. */
    @Test
    public void testOverLand() {
        GeoPolygon island = GeoPolygon.of(place(-5, -5), place(-5, 5), place(5, 5), place(5, -5));
        ShippingRoute through = ShippingRoute.fromResource("Through", "/routes/test.csv");
        assertEquals(0.5, through.overLand(island).si() / through.length().si(), 0.002);
        ShippingRoute around = new ShippingRoute("Around",
                List.of(place(0, -10), place(-6, -6), place(-6, 6), place(0, 10)));
        assertEquals(0, around.overLand(island).si(), 0);
        assertTrue(around.length().gt(through.length()));
        // The ship waits: the same place twice
        ShippingRoute waits = new ShippingRoute("Waits", List.of(place(0, -10), place(0, 0), place(0, 0), place(0, 10)));
        assertEquals(through.overLand(island).si(), waits.overLand(island).si(), 1e-6);
    }

    @Test
    public void testAtLeastTwoPlaces() {
        assertThrows(IllegalArgumentException.class, () -> new ShippingRoute("Nowhere", List.of(place(0, 0))));
    }

    @Test
    public void testLaterChangesDontMatter() {
        List<GeoPlace> places = new ArrayList<>(List.of(place(0, 0), place(0, 1)));
        ShippingRoute route = new ShippingRoute("Fixed", places);
        places.clear();
        assertEquals(2, route.places().size());
    }
}
