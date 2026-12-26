package jquanta.geography.exercises.level2;

import jquanta.common.maps.GeoPlace;
import jquanta.geography.water.ElevationGrid.Square;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static jquanta.geography.exercises.level2.BelowTheStorm.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in BelowTheStorm. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class BelowTheStormTest {

    private static final Square ZOETERMEER = COUNTRY.squareAt(new GeoPlace(52.0607, 4.4940));
    private static final Square MAASTRICHT = COUNTRY.squareAt(new GeoPlace(50.8492, 5.6884));

    @Disabled("Step 1: remove this line")
    @Test
    public void testBelow() {
        Set<Square> low = below(TODAY);

        assertNotNull(low, "below still returns null");
        assertTrue(low.contains(ZOETERMEER));
        assertFalse(low.contains(MAASTRICHT));
        assertEquals(8_903, km2(low), 1);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testPercentOfLand() {
        assertEquals(100, percentOfLand(new HashSet<>(COUNTRY.land())), 0.01);
        assertEquals(50, percentOfLand(new HashSet<>(COUNTRY.land().subList(0, COUNTRY.land().size() / 2))), 0.01);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testCanBeWet() {
        assertTrue(canBeWet(ZOETERMEER, TODAY));
        assertFalse(canBeWet(MAASTRICHT, STORM));
        // Water is always wet
        assertTrue(canBeWet(COUNTRY.openSea(), TODAY));
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testFlooded() {
        Set<Square> wet = flooded(TODAY);

        assertNotNull(wet, "flooded still returns null");
        assertTrue(wet.contains(COUNTRY.openSea()));
        assertTrue(wet.contains(ZOETERMEER));
        // Low, but the water can't get there
        Square rotterdamSouth = COUNTRY.squareAt(new GeoPlace(51.8800, 4.5000));
        assertTrue(canBeWet(rotterdamSouth, TODAY));
        assertFalse(wet.contains(rotterdamSouth));
        assertEquals(8_119, km2(wet), 1);
    }

    private static double km2(Set<Square> squares) {
        return COUNTRY.area(squares).getInUnit(Area.Unit.km2);
    }
}
