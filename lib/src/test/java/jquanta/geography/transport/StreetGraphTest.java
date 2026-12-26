package jquanta.geography.transport;

import jquanta.common.maps.GeoPlace;
import org.djunits.quantity.Length;
import org.djunits.quantity.Speed;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static jquanta.geography.transport.TravelMode.*;
import static org.junit.jupiter.api.Assertions.*;

public class StreetGraphTest {

    private static final StreetGraph CITY = StreetGraph.fromResources("/transport/crossings.csv", "/transport/streets.csv");

    @Test
    public void testTheCrossings() {
        assertEquals(5, CITY.size());
        assertEquals(new GeoPlace(52.005, 4.01), CITY.place(2));
        assertThrows(IllegalArgumentException.class, () -> CITY.place(5));
        assertThrows(IllegalArgumentException.class, () -> CITY.from(-1));
    }

    @Test
    public void testOneWay() {
        RoadSegment there = CITY.from(0).getFirst();
        assertEquals(1, CITY.from(0).size());
        assertEquals(1, there.to());
        assertEquals("High Street", there.name());
        assertEquals(700, there.length().si, 1e-9);
        assertEquals(50, there.limit().getInUnit(Speed.Unit.km_h), 1e-9);
        assertTrue(there.isFor(CAR));
        RoadSegment back = CITY.from(1).stream().filter(street -> street.to() == 0).findFirst().orElseThrow();
        assertEquals(Set.of(ON_FOOT, BIKE), back.modes());
        // Nobody may go from 0 to 3
        assertTrue(CITY.from(0).stream().noneMatch(street -> street.to() == 3));
    }

    @Test
    public void testAStreetWithoutAName() {
        assertEquals("", CITY.from(3).stream().filter(street -> street.to() == 2).findFirst().orElseThrow().name());
    }

    /** Between the crossings 4 and 2, but closer to 4. A car can't come there, and a bike can't go to 2 from there. */
    @Test
    public void testTheNearestCrossing() {
        GeoPlace place = new GeoPlace(52.0032, 4.0101);
        assertEquals(4, CITY.nearest(place, ON_FOOT));
        assertEquals(4, CITY.nearest(place, BIKE));
        assertEquals(2, CITY.nearest(place, CAR));
        assertFalse(CITY.isFor(4, CAR));
        StreetGraph park = new StreetGraph(List.of(place, place), List.of(street(0, 1, ON_FOOT)));
        assertThrows(IllegalArgumentException.class, () -> park.nearest(place, CAR));
    }

    @Test
    public void testAClosedStreet() {
        StreetGraph closed = CITY.without("Park Lane");
        assertEquals(5, closed.size());
        assertTrue(closed.from(4).isEmpty());
        assertFalse(closed.isFor(4, ON_FOOT));
        // The city itself didn't change
        assertEquals(2, CITY.from(4).size());
        assertThrows(IllegalArgumentException.class, () -> CITY.without("Low Street"));
    }

    @Test
    public void testMistakes() {
        GeoPlace place = new GeoPlace(52, 4);
        assertThrows(IllegalArgumentException.class, () -> new StreetGraph(List.of(), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new StreetGraph(List.of(place), List.of(street(0, 1, BIKE))));
        assertThrows(IllegalArgumentException.class,
                () -> StreetGraph.fromResources("/transport/none.csv", "/transport/streets.csv"));
        assertThrows(IllegalArgumentException.class,
                () -> StreetGraph.fromResources("/transport/streets.csv", "/transport/streets.csv"));
    }

    @Test
    public void testLaterChangesDontCount() {
        Set<TravelMode> modes = EnumSet.of(BIKE);
        RoadSegment street = new RoadSegment(0, 1, new Length(10, Length.Unit.m), modes, new Speed(0, Speed.Unit.km_h), "");
        modes.add(CAR);
        assertFalse(street.isFor(CAR));
        assertThrows(UnsupportedOperationException.class, () -> CITY.from(0).clear());
    }

    private static RoadSegment street(int from, int to, TravelMode mode) {
        return new RoadSegment(from, to, new Length(10, Length.Unit.m), Set.of(mode), new Speed(0, Speed.Unit.km_h), "");
    }
}
