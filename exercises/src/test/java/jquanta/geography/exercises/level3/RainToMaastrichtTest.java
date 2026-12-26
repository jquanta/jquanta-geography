package jquanta.geography.exercises.level3;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.geography.water.Watershed;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static jquanta.geography.exercises.level3.RainToMaastricht.*;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in RainToMaastricht. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class RainToMaastrichtTest {

    /** 10 millimeters in hour 0 on 100 square kilometers, and 2 in hour 0 and 4 in hour 1 on 300. */
    private static final Watershed SMALL = basin("Vesdre", 100, 6, 10);
    private static final Watershed LARGE = basin("Sambre", 300, 12, 2, 4);

    @Disabled("Step 1: remove this line")
    @Test
    public void testTop() {
        assertEquals(2, top(new double[]{3, 1, 8, 5}));
        assertEquals(0, top(new double[]{9, 1, 8, 5}));
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testRain() {
        double[] rain = rain(List.of(SMALL, LARGE));

        assertNotNull(rain, "rain still returns null");
        assertEquals(HOURS, rain.length);
        // One part of 10 and three parts of 2
        assertEquals(4, rain[0], 1e-9);
        assertEquals(3, rain[1], 1e-9);
        assertEquals(0, rain[2], 1e-9);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testCubicKilometers() {
        // 1,000 cubic meters per second, for 10 hours of 3,600 seconds
        double[] flow = new double[10];
        Arrays.fill(flow, 1000);
        assertEquals(0.036, cubicKilometers(flow), 1e-9);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testPartInRiver() {
        assertEquals(1.30, cubicKilometersOfRain(), 0.005);
        assertEquals(0.53, partInRiver(), 0.005);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testBucket() {
        double[] out = bucket(new double[]{100, 0, 0}, 0.1);

        assertNotNull(out, "bucket still returns null");
        // 10 of 100, then 9 of 90, then 8.1 of 81
        assertArrayEquals(new double[]{10, 9, 8.1}, out, 1e-9);
        // 40 more in the second hour: 13 of 130
        assertArrayEquals(new double[]{10, 13}, bucket(new double[]{100, 40}, 0.1), 1e-9);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testAtMaastricht() {
        double[] flow = atMaastricht(SMALL, 0.1);

        assertNotNull(flow, "atMaastricht still returns null");
        assertEquals(HOURS, flow.length);
        assertEquals(0, flow[5], 1e-9);
        // 1 millimeter on 100 square kilometers is 100,000 cubic meters
        assertEquals(100_000 / 3600.0 * partInRiver(), flow[6], 1e-6);
        assertEquals(90_000 / 3600.0 * partInRiver(), flow[7], 1e-6);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testRiver() {
        double[] flow = river(List.of(SMALL, LARGE), 0.1);

        assertNotNull(flow, "river still returns null");
        assertEquals(FRANCE[5], flow[5], 1e-6);
        assertEquals(FRANCE[20] + atMaastricht(SMALL, 0.1)[20] + atMaastricht(LARGE, 0.1)[20], flow[20], 1e-6);
        assertArrayEquals(FRANCE, river(List.of(), 0.1), 1e-9, "Don't change the numbers in FRANCE itself");
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testEastLater() {
        List<Watershed> basins = eastLater(6);

        assertNotNull(basins, "eastLater still returns null");
        assertEquals(BASINS.size(), basins.size());
        for (int i = 0; i < basins.size(); i++) {
            int later = EAST.contains(basins.get(i).name()) ? 6 : 0;
            assertEquals(BASINS.get(i).rain(24).si, basins.get(i).rain(24 + later).si, 1e-9, basins.get(i).name());
        }
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testUntil() {
        List<Watershed> basins = until(30);

        assertNotNull(basins, "until still returns null");
        assertEquals(BASINS.size(), basins.size());
        for (int i = 0; i < basins.size(); i++) {
            assertEquals(BASINS.get(i).rain(29).si, basins.get(i).rain(29).si, 1e-9);
            assertEquals(0, basins.get(i).rain(30).si, 1e-9);
        }
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testFirstAbove() {
        double[] flow = new double[HOURS];
        flow[40] = 500;
        flow[41] = 700;
        assertEquals(41, firstAbove(flow, 600));
        assertEquals(40, firstAbove(flow, 400));
        assertEquals(-1, firstAbove(flow, 700));
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testKnownAt() {
        assertEquals(-1, knownAt(100_000));
        // The water from France is there without any rain
        assertEquals(0, knownAt(700));
    }

    @Disabled("Step 7: remove this line")
    @Test
    public void testMillionsAbove() {
        // 1,000 too much for one hour, and 2,000 for the next one
        assertEquals(3.6 + 7.2, millionsAbove(new double[]{500, 3000, 4000, 2000}, 2000), 1e-9);
    }

    private static Watershed basin(String name, double squareKilometers, double hours, double... millimeters) {
        List<Length> rain = new ArrayList<>(Collections.nCopies(HOURS, Length.ZERO));
        for (int hour = 0; hour < millimeters.length; hour++) {
            rain.set(hour, new Length(millimeters[hour], Length.Unit.mm));
        }
        GeoPolygon outline = new GeoPolygon(List.of(new GeoPolygon.Ring(List.of(new GeoPlace(50, 5), new GeoPlace(50, 6),
                new GeoPlace(51, 6)), false)));
        return new Watershed(name, new Area(squareKilometers, Area.Unit.km2), new Duration(hours, Duration.Unit.h), outline, rain);
    }
}
