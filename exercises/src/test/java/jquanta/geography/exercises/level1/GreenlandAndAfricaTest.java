package jquanta.geography.exercises.level1;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in GreenlandAndAfrica. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class GreenlandAndAfricaTest {

    /** 60 by 60 degrees, with the equator through the middle. */
    private static final GeoPolygon AT_THE_EQUATOR = GeoPolygon.of(
            new GeoPlace(-30, 0), new GeoPlace(-30, 60), new GeoPlace(30, 60), new GeoPlace(30, 0));

    @Disabled("Step 2: remove this line")
    @Test
    public void testTimesAsLarge() {
        double times = GreenlandAndAfrica.timesAsLarge(new Area(20, Area.Unit.km2), new Area(5, Area.Unit.km2));

        assertEquals(4, times, 0.001);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testCountSquares() {
        // On both maps, it is a rectangle. Times 100, because a square is 0.01 wide:
        // Mercator is 1.047 wide and 1.099 high, and the map with equal areas 0.740 wide and 1.414 high
        int mercator = GreenlandAndAfrica.countSquares(AT_THE_EQUATOR, GreenlandAndAfrica.MERCATOR);
        int equalArea = GreenlandAndAfrica.countSquares(AT_THE_EQUATOR, GreenlandAndAfrica.EQUAL_AREA);

        assertEquals(104.7 * 109.9, mercator, 200);
        assertEquals(74.0 * 141.4, equalArea, 200);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testAreaOnMap() {
        Area area = GreenlandAndAfrica.areaOnMap(100);

        assertNotNull(area, "areaOnMap still returns null");
        // 100 squares of 63.71 by 63.71 kilometers
        assertEquals(637.1 * 637.1, area.getInUnit(Area.Unit.km2), 100);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testTimesTooLarge() {
        assertEquals(1, GreenlandAndAfrica.timesTooLarge(0), 0.001);
        assertEquals(4, GreenlandAndAfrica.timesTooLarge(60), 0.001);
        // Just as much in the south
        assertEquals(4, GreenlandAndAfrica.timesTooLarge(-60), 0.001);
    }
}
