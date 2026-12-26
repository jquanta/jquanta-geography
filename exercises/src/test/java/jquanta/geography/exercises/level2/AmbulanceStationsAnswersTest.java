package jquanta.geography.exercises.level2;

import jquanta.geography.services.PopulationCell;
import jquanta.geography.services.ServicePoint;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.geography.exercises.level2.AmbulanceStations.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class AmbulanceStationsAnswersTest {

    private static final List<ServicePoint> GREEDY = greedy(12, AmbulanceStations::peopleInTime);

    @Test
    public void testThePeople() {
        assertEquals(387_220, ZEELAND.people());
        assertEquals(2_820, HOMES.size());
        assertEquals(1_930, HOMES.stream().mapToInt(PopulationCell::people).max().orElseThrow());
        assertEquals(132, VILLAGES.size());
        // Two villages have the same name as another one: with villages, you get the first one
        assertEquals(130, VILLAGES.stream().map(ServicePoint::name).distinct().count());
    }

    @Test
    public void testStraightAndOverLand() {
        assertEquals("80.6%", percent(peopleInTimeStraight(BY_HAND)));
        assertEquals("79.6%", percent(peopleInTime(BY_HAND)));
        ServicePoint vlissingen = villages("Vlissingen").getFirst();
        PopulationCell breskens = ZEELAND.cellAt(villages("Breskens").getFirst().place());
        assertEquals("5.7", km(vlissingen.place().distanceTo(breskens.center())));
        assertEquals("43.7", km(distance(vlissingen, breskens)));
        // With one station in Vlissingen
        assertEquals(117_775, peopleInTimeStraight(List.of(vlissingen)));
        assertEquals(106_770, peopleInTime(List.of(vlissingen)));
    }

    @Test
    public void testTheZones() {
        assertEquals(List.of(124_180, 96_500, 82_070, 61_960, 22_510),
                BY_HAND.stream().map(station -> peopleOf(station, BY_HAND)).toList());
    }

    @Test
    public void testGreedyIsGoodButNotTheBest() {
        assertEquals(List.of("Arnemuiden", "Schore", "Zaamslag", "Sint Philipsland", "Kerkwerve"), names(GREEDY.subList(0, 5)));
        List<String> parts = List.of("33.7%", "53.6%", "72.0%", "80.1%", "86.7%");
        for (int i = 1; i <= 5; i++) {
            assertEquals(parts.get(i - 1), percent(peopleInTime(GREEDY.subList(0, i))));
        }
        List<ServicePoint> improved = improve(BY_HAND, AmbulanceStations::peopleInTime);
        assertEquals(List.of("Sint Laurens", "Goes", "Zaamslag", "Sint Philipsland", "Kerkwerve"), names(improved));
        assertPlan("87.2%", 8.3, 39, improved);
    }

    @Test
    public void testWhatIsFair() {
        assertPlan("79.6%", 7.8, 33, BY_HAND);
        assertPlan("86.7%", 8.9, 39, GREEDY.subList(0, 5));
        List<ServicePoint> average = improve(BY_HAND, stations -> -averageTime(stations).si);
        assertPlan("78.9%", 7.3, 28, average);
        assertEquals(List.of("Middelburg", "Kloetinge", "Spui", "Anna Jacobapolder", "Oostburg"), names(average));
        List<ServicePoint> longest = improve(BY_HAND, stations -> -longestTime(stations).si);
        assertPlan("61.0%", 10.9, 25, longest);
        assertEquals(List.of("Oosterland", "'s-Heerenhoek", "Axel", "Oud-Vossemeer", "Oostburg"), names(longest));
    }

    @Test
    public void testMoreStations() {
        // The rule asks for 97%
        assertTrue(peopleInTime(GREEDY.subList(0, 9)) < 0.97 * ZEELAND.people());
        assertEquals("97.0%", percent(peopleInTime(GREEDY.subList(0, 9))));
        assertEquals("98.0%", percent(peopleInTime(GREEDY.subList(0, 10))));
        assertEquals("92.6%", percent(peopleInTime(GREEDY.subList(0, 6))));
        Duration eight = new Duration(8, Duration.Unit.min);
        assertEquals("62.9%", percent(peopleWithin(eight, BY_HAND)));
        assertEquals("90.5%", percent(peopleWithin(eight, greedy(10, stations -> peopleWithin(eight, stations)))));
    }

    /** With another speed, an ambulance gets 10 or 14 kilometers far in 12 minutes. */
    @Test
    public void testAnotherSpeed() {
        assertEquals("71.5%", percent(peopleWithin(new Duration(10, Duration.Unit.min), BY_HAND)));
        assertEquals("83.9%", percent(peopleWithin(new Duration(14, Duration.Unit.min), BY_HAND)));
    }

    @Test
    public void testTheMaps() {
        assertNotNull(peopleMap(BY_HAND));
        assertNotNull(timeMap("By hand", BY_HAND));
        assertNotNull(zoneMap("By hand", BY_HAND));
    }

    private static void assertPlan(String inTime, double average, double longest, List<ServicePoint> stations) {
        assertEquals(inTime, percent(peopleInTime(stations)));
        assertEquals(average, averageTime(stations).getInUnit(Duration.Unit.min), 0.05);
        assertEquals(longest, longestTime(stations).getInUnit(Duration.Unit.min), 0.5);
    }

    private static List<String> names(List<ServicePoint> stations) {
        return stations.stream().map(ServicePoint::name).toList();
    }
}
