package jquanta.geography.elections;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class VotingAreaTest {

    private static final Area LAND = new Area(1, Area.Unit.km2);

    @Test
    public void testTwoFilesTogether() {
        List<VotingArea> areas = VotingArea.fromResources("/elections/areas.csv", "/elections/votes.csv");
        assertEquals(List.of("Lakeside", "Twin Islands"), areas.stream().map(VotingArea::name).toList());
        VotingArea lakeside = areas.getFirst();
        assertEquals("North", lakeside.state());
        assertEquals(90.5, lakeside.land().getInUnit(Area.Unit.km2), 1e-9);
        assertEquals(10, lakeside.votes("Red"));
        assertEquals(0, lakeside.votes("Blue"));
        assertTrue(lakeside.outline().contains(new GeoPlace(10.2, 20.2)));
        assertFalse(lakeside.outline().contains(new GeoPlace(10.5, 20.5)), "the lake");
        VotingArea islands = areas.getLast();
        assertEquals(12, islands.totalVotes());
        assertEquals(List.of("Red", "Blue"), List.copyOf(islands.votes().keySet()));
        assertTrue(islands.outline().contains(new GeoPlace(-0.5, 180)));
        assertTrue(islands.outline().contains(new GeoPlace(0.5, 180)));
    }

    @Test
    public void testWrongFiles() {
        assertThrows(IllegalArgumentException.class, () -> VotingArea.fromResources("/elections/none.csv", "/elections/votes.csv"));
        // The two files the wrong way around
        assertThrows(IllegalArgumentException.class, () -> VotingArea.fromResources("/elections/votes.csv", "/elections/votes.csv"));
        assertThrows(IllegalArgumentException.class, () -> VotingArea.fromResources("/elections/areas.csv", "/elections/areas.csv"));
    }

    /** Four squares, as on a chessboard. */
    @Test
    public void testTouches() {
        VotingArea southWest = square(0, 0);
        VotingArea southEast = square(0, 1);
        VotingArea northEast = square(1, 1);
        assertTrue(southWest.touches(southEast));
        assertTrue(southEast.touches(southWest));
        assertTrue(southEast.touches(northEast));
        assertFalse(southWest.touches(northEast), "they share only one corner");
        assertFalse(southWest.touches(square(5, 5)));
    }

    private static VotingArea square(double south, double west) {
        return area(GeoPolygon.of(List.of(new GeoPlace(south, west), new GeoPlace(south, west + 1),
                new GeoPlace(south + 1, west + 1), new GeoPlace(south + 1, west))), Map.of("A", 1));
    }

    /** Around the line of 180 degrees, and with the corners in both directions. */
    @Test
    public void testTheMiddle() {
        List<VotingArea> areas = VotingArea.fromResources("/elections/areas.csv", "/elections/votes.csv");
        // On a round Earth, the north side of this area is a bit shorter, and the sides bend a bit to the north
        assertEquals(0, areas.getFirst().middle().distanceTo(new GeoPlace(10.5, 20.5)).getInUnit(Length.Unit.km), 0.2);
        assertEquals(0, areas.getLast().middle().distanceTo(new GeoPlace(0, 180)).getInUnit(Length.Unit.km), 0.01);
        GeoPlace center = new GeoPlace(-60, 100);
        List<GeoPlace> circle = GeoPolygon.circle(center, new Length(900, Length.Unit.km)).rings().getFirst().places();
        for (List<GeoPlace> places : List.of(circle, circle.reversed())) {
            assertEquals(0, area(GeoPolygon.of(places), Map.of("A", 1)).middle().distanceTo(center).si(), 1);
        }
        // With a hole on the west side, the middle moves to the east
        GeoPolygon hole = GeoPolygon.circle(new GeoPlace(-60, 95), new Length(200, Length.Unit.km));
        VotingArea lake = area(GeoPolygon.of(circle).without(hole), Map.of("A", 1));
        double moved = lake.middle().longitude() - 100;
        assertEquals(5 * 4.0 / 77, moved, 0.02);
    }

    @Test
    public void testVotes() {
        GeoPolygon land = GeoPolygon.circle(new GeoPlace(0, 0), new Length(1, Length.Unit.km));
        Map<String, Integer> votes = new HashMap<>(Map.of("Red", 3));
        VotingArea area = area(land, votes);
        votes.put("Red", 4);
        assertEquals(3, area.votes("Red"));
        assertThrows(IllegalArgumentException.class, () -> area.votes("Green"));
        assertThrows(IllegalArgumentException.class, () -> area(land, Map.of()));
        assertThrows(IllegalArgumentException.class, () -> area(land, Map.of("Red", -1)));
    }

    private static VotingArea area(GeoPolygon outline, Map<String, Integer> votes) {
        return new VotingArea("Test", "Test", LAND, outline, votes);
    }
}
