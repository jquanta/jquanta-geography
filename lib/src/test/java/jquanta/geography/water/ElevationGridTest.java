package jquanta.geography.water;

import jquanta.common.maps.DutchGrid;
import jquanta.common.maps.GeoGrid;
import jquanta.geography.water.ElevationGrid.Square;
import org.djunits.quantity.Area;
import org.djunits.quantity.Length;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ElevationGridTest {

    private static final DutchGrid CORNER = new DutchGrid(100_000, 402_000);
    private static final ElevationGrid COAST = ElevationGrid.fromResources(CORNER, "/water/heights.txt", "/water/people.txt");

    @Test
    public void testReadTheFiles() {
        assertEquals(11, COAST.land().size());
        assertEquals(new Square(0, 3), COAST.land().getFirst());
        assertEquals(1.2, COAST.height(new Square(0, 3)).si, 1e-9);
        assertEquals(-1.5, COAST.height(new Square(1, 2)).getInUnit(Length.Unit.m), 1e-9);
        assertThrows(IllegalArgumentException.class,
                () -> ElevationGrid.fromResources(CORNER, "/water/none.txt", "/water/people.txt"));
        // The people of another map, with rows of another length
        assertThrows(IllegalArgumentException.class,
                () -> ElevationGrid.fromResources(CORNER, "/water/heights.txt", "/water/short.txt"));
    }

    @Test
    public void testLandWaterAndAbroad() {
        assertTrue(COAST.isWater(COAST.openSea()));
        assertFalse(COAST.isLand(COAST.openSea()));
        assertTrue(COAST.isLand(new Square(1, 1)));
        Square abroad = new Square(1, 4);
        assertFalse(COAST.isLand(abroad) || COAST.isWater(abroad));
        Square outside = new Square(-1, 0);
        assertFalse(COAST.isLand(outside) || COAST.isWater(outside));
        assertThrows(IllegalArgumentException.class, () -> COAST.height(COAST.openSea()));
        assertThrows(IllegalArgumentException.class, () -> COAST.height(abroad));
    }

    @Test
    public void testNeighbors() {
        // In the corner, two sides are outside the map
        assertEquals(List.of(new Square(0, 1), new Square(1, 0)), COAST.neighbors(COAST.openSea()));
        // The east is another country
        assertEquals(List.of(new Square(0, 3), new Square(2, 3), new Square(1, 2)), COAST.neighbors(new Square(1, 3)));
    }

    @Test
    public void testAreaAndPeople() {
        List<Square> squares = List.of(COAST.openSea(), new Square(1, 2), new Square(2, 2));
        assertEquals(0.5, COAST.area(squares).getInUnit(Area.Unit.km2), 1e-9);
        assertEquals(300, COAST.people(squares));
        assertEquals(375, COAST.people(COAST.land()));
    }

    @Test
    public void testOnTheMap() {
        assertEquals(new Square(1, 2), COAST.squareAt(new DutchGrid(101_250, 401_250).toPlace()));
        assertThrows(IllegalArgumentException.class, () -> COAST.squareAt(new DutchGrid(99_000, 401_250).toPlace()));
        GeoGrid heights = COAST.grid(square -> COAST.height(square).si);
        assertEquals(-1.5, heights.valueAt(new DutchGrid(101_250, 401_250).toPlace()), 1e-9);
        assertEquals(0.2, heights.valueAt(new DutchGrid(100_750, 400_250).toPlace()), 1e-9);
        assertTrue(Double.isNaN(heights.valueAt(new DutchGrid(100_250, 400_250).toPlace())));
    }
}
