package jquanta.geography.water;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WatershedTest {

    private static final String BASINS = "/water/basins.csv";
    private static final String RAIN = "/water/rain.csv";

    private static final Watershed LONG = Watershed.fromResources(BASINS, RAIN, 5).getFirst();

    @Test
    public void testTwoFilesTogether() {
        List<Watershed> basins = Watershed.fromResources(BASINS, RAIN, 5);
        assertEquals(List.of("Long River", "Short River"), basins.stream().map(Watershed::name).toList());
        assertEquals(1000, LONG.area().getInUnit(Area.Unit.km2), 1e-9);
        assertEquals(12, LONG.travelTime().getInUnit(Duration.Unit.h), 1e-9);
        assertEquals(5, LONG.hours());
        assertRain(LONG, 0, 10, 0, 1.5, 0);
        assertEquals(11.5, LONG.totalRain().getInUnit(Length.Unit.mm), 1e-9);
        // The columns of the rain have another order than the rivers
        assertRain(basins.getLast(), 0, 2.5, 0, 0, 0);
        assertTrue(basins.getLast().outline().contains(new GeoPlace(51.2, 5.5)));
        assertFalse(basins.getLast().outline().contains(new GeoPlace(51.5, 5.5)), "the hole");
    }

    @Test
    public void testWrongFiles() {
        assertThrows(IllegalArgumentException.class, () -> Watershed.fromResources("/water/none.csv", RAIN, 5));
        // The two files the wrong way around
        assertThrows(IllegalArgumentException.class, () -> Watershed.fromResources(RAIN, BASINS, 5));
        // A basin without rain
        assertThrows(IllegalArgumentException.class, () -> Watershed.fromResources(BASINS, BASINS, 5));
        // Hour 3 has rain
        assertThrows(IllegalArgumentException.class, () -> Watershed.fromResources(BASINS, RAIN, 3));
        assertEquals(4, Watershed.fromResources(BASINS, RAIN, 4).getFirst().hours());
    }

    @Test
    public void testLater() {
        assertRain(LONG.later(0), 0, 10, 0, 1.5, 0);
        assertRain(LONG.later(1), 0, 0, 10, 0, 1.5);
        assertRain(LONG.later(3), 0, 0, 0, 0, 10);
        assertRain(LONG.later(50), 0, 0, 0, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> LONG.later(-1));
        assertRain(LONG, 0, 10, 0, 1.5, 0);
    }

    @Test
    public void testUntil() {
        assertRain(LONG.until(0), 0, 0, 0, 0, 0);
        assertRain(LONG.until(1), 0, 0, 0, 0, 0);
        assertRain(LONG.until(2), 0, 10, 0, 0, 0);
        assertRain(LONG.until(99), 0, 10, 0, 1.5, 0);
    }

    @Test
    public void testWrongNumbers() {
        List<Length> rain = new ArrayList<>(List.of(Length.ZERO));
        GeoPolygon outline = LONG.outline();
        Area land = LONG.area();
        assertThrows(IllegalArgumentException.class, () -> new Watershed("Dry", Area.ZERO, Duration.ZERO, outline, rain));
        assertThrows(IllegalArgumentException.class,
                () -> new Watershed("Too early", land, new Duration(-1, Duration.Unit.h), outline, rain));
        Watershed basin = new Watershed("Fine", land, Duration.ZERO, outline, rain);
        rain.add(Length.ZERO);
        assertEquals(1, basin.hours(), "it keeps its own list");
    }

    private static void assertRain(Watershed basin, double... millimeters) {
        assertArrayEquals(millimeters, basin.rain().stream().mapToDouble(length -> length.getInUnit(Length.Unit.mm)).toArray(), 1e-9);
    }
}
