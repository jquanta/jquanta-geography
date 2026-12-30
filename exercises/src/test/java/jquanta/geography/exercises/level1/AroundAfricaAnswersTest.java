package jquanta.geography.exercises.level1;

import jquanta.common.maps.GeoPolygon;
import jquanta.geography.transport.ShippingRoute;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.geography.exercises.level1.AroundAfrica.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class AroundAfricaAnswersTest {

    private static final Length SUEZ_WAY = sailedDistance(SUEZ);
    private static final Length AFRICA_WAY = sailedDistance(AFRICA);
    private static final Duration SUEZ_TIME = sailingTime(SUEZ_WAY, USUAL_SPEED);
    private static final Duration AFRICA_TIME = sailingTime(AFRICA_WAY, USUAL_SPEED);
    private static final Speed IN_TIME = speedFor(AFRICA_WAY, SUEZ_TIME);

    @Test
    public void testTheDistances() {
        assertKilometers(10_562, ROTTERDAM.distanceTo(SINGAPORE), 0.5);
        assertKilometers(15_485, SUEZ_WAY, 0.5);
        assertKilometers(21_913, AFRICA_WAY, 0.5);
        assertKilometers(6_429, AFRICA_WAY.subtract(SUEZ_WAY), 0.5);
        assertEquals(42, percentMore(SUEZ_WAY.si, AFRICA_WAY.si));
        assertEquals(SUEZ.length().si, SUEZ_WAY.si, 0.001);
        assertEquals(AFRICA.length().si, AFRICA_WAY.si, 0.001);
    }

    @Test
    public void testThePortOfRotterdamHasAboutTheSameDistances() {
        Length suez = new Length(8_288, Length.Unit.NM);
        Length africa = new Length(11_755, Length.Unit.NM);
        assertKilometers(15_349, suez, 0.5);
        assertKilometers(21_770, africa, 0.5);
        assertEquals(1, SUEZ_WAY.divide(suez).si, 0.01);
        assertEquals(1, AFRICA_WAY.divide(africa).si, 0.01);
    }

    @Test
    public void testTheDays() {
        assertEquals(29.6, USUAL_SPEED.getInUnit(Speed.Unit.km_h), 0.05);
        assertDays(21.8, SUEZ_TIME);
        assertDays(30.8, AFRICA_TIME);
        assertDays(9.0, AFRICA_TIME.subtract(SUEZ_TIME));
    }

    @Test
    public void testTheFuelAtTheSameSpeed() {
        assertTons(66, fuelPerDay(USUAL_SPEED));
        // The source gives about 225 tons at 24 knots
        assertTons(224, fuelPerDay(new Speed(24, Speed.Unit.kt)));
        Mass suez = fuel(SUEZ_WAY, USUAL_SPEED);
        Mass africa = fuel(AFRICA_WAY, USUAL_SPEED);
        assertTons(1_445, suez);
        assertTons(2_044, africa);
        assertTons(600, africa.subtract(suez));
        assertEquals(42, percentMore(suez.si, africa.si));
    }

    @Test
    public void testUnctadSaysTheSameAboutGoingFaster() {
        // From 14 to 16 knots takes 31% more fuel for the same distance
        Length mile = new Length(1, Length.Unit.NM);
        assertEquals(31, percentMore(fuel(mile, new Speed(14, Speed.Unit.kt)).si, fuel(mile, USUAL_SPEED).si));
    }

    @Test
    public void testInTimeAroundAfrica() {
        assertEquals(22.6, IN_TIME.getInUnit(Speed.Unit.kt), 0.05);
        assertEquals(41.9, IN_TIME.getInUnit(Speed.Unit.km_h), 0.05);
        assertDays(21.8, sailingTime(AFRICA_WAY, IN_TIME));
        assertTons(188, fuelPerDay(IN_TIME));
        assertTons(4_094, fuel(AFRICA_WAY, IN_TIME));
        assertEquals(2.83, fuel(AFRICA_WAY, IN_TIME).divide(fuel(SUEZ_WAY, USUAL_SPEED)).si, 0.005);
        assertEquals(2.83, Math.pow(IN_TIME.divide(USUAL_SPEED).si, 3), 0.005);
    }

    @Test
    public void testTheChart() {
        assertNotNull(chart());
        Speed slowest = new Speed(10, Speed.Unit.kt);
        Speed fastest = new Speed(24, Speed.Unit.kt);
        assertEquals(800, fuel(AFRICA_WAY, slowest).getInUnit(Mass.Unit.t), 5);
        assertEquals(4_600, fuel(AFRICA_WAY, fastest).getInUnit(Mass.Unit.t), 5);
        assertEquals(560, fuel(SUEZ_WAY, slowest).getInUnit(Mass.Unit.t), 5);
        assertEquals(3_250, fuel(SUEZ_WAY, fastest).getInUnit(Mass.Unit.t), 5);
    }

    @Test
    public void testAsMuchFuelAsThroughSuez() {
        Speed slow = speedWithFuel(1);
        assertEquals(13.45, slow.getInUnit(Speed.Unit.kt), 0.02);
        assertTons(1_445, fuel(AFRICA_WAY, new Speed(16 * Math.sqrt(SUEZ_WAY.divide(AFRICA_WAY).si), Speed.Unit.kt)));
        Duration time = sailingTime(AFRICA_WAY, slow);
        assertEquals(37, time.getInUnit(Duration.Unit.day), 0.5);
        assertEquals(15, time.subtract(SUEZ_TIME).getInUnit(Duration.Unit.day), 0.5);
    }

    @Test
    public void testAroundSouthAmerica() {
        assertKilometers(9_786, PANAMA.length(), 0.5);
        assertKilometers(25_027, CAPE_HORN.length(), 0.5);
        assertEquals(156, percentMore(PANAMA.length().si, CAPE_HORN.length().si));
        assertDays(21.4, sailingTime(CAPE_HORN.length().subtract(PANAMA.length()), USUAL_SPEED));
        // NOAA: 2018 nautical miles to the other side of the canal, and 3270 to San Francisco
        Length noaa = new Length(2_018 + 3_270, Length.Unit.NM);
        assertKilometers(9_793, noaa, 0.5);
        assertEquals(1, PANAMA.length().divide(noaa).si, 0.01);
    }

    @Test
    public void testTheOtherExtraChallenges() {
        Mass extra = fuel(AFRICA_WAY, USUAL_SPEED).subtract(fuel(SUEZ_WAY, USUAL_SPEED));
        assertTons(1_867, extra.scaleBy(CO2_PER_TON));
        assertEquals(7, shipsNeeded(SUEZ_TIME));
        assertEquals(9, shipsNeeded(AFRICA_TIME));
        assertEquals(17.5, speedWithFuel(1.7).getInUnit(Speed.Unit.kt), 0.05);
    }

    @Test
    public void testTheCanalCountsAsLand() {
        GeoPolygon land = GeoPolygon.fromResource("/data/world/natural-earth/land.csv");
        assertKilometers(391, SUEZ.overLand(land), 0.5);
    }

    private static void assertKilometers(double expected, Length actual, double delta) {
        assertEquals(expected, actual.getInUnit(Length.Unit.km), delta);
    }

    private static void assertDays(double expected, Duration actual) {
        assertEquals(expected, actual.getInUnit(Duration.Unit.day), 0.05);
    }

    private static void assertTons(double expected, Mass actual) {
        assertEquals(expected, actual.getInUnit(Mass.Unit.t), 0.5);
    }

    @Test
    public void testYourOwnRoute() {
        GeoPolygon land = GeoPolygon.fromResource("/data/world/natural-earth/land.csv");
        assertKilometers(1448, new ShippingRoute("Straight", List.of(LISBON, RIO)).overLand(land), 0.5);
        assertKilometers(0, TO_RIO.overLand(land), 0.5);
        assertKilometers(7943, TO_RIO.length(), 0.5);
        assertKilometers(245, TO_RIO.length().subtract(LISBON.distanceTo(RIO)), 0.5);
        assertDays(11.2, sailingTime(TO_RIO.length(), USUAL_SPEED));
    }
}
