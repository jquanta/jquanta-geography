package jquanta.geography.exercises.level1;

import jquanta.common.Rounded;
import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.GreatCircle;
import jquanta.common.maps.WorldMap;
import jquanta.geography.transport.ShippingRoute;
import org.djunits.quantity.*;

import java.util.List;

/** Solution of the exercise in exercises/docs/level-1/1_around_africa/around_africa.md. */
public class AroundAfrica {

    static final GeoPlace ROTTERDAM = new GeoPlace(51.98, 4.05);
    static final GeoPlace SINGAPORE = new GeoPlace(1.23, 103.75);

    static final ShippingRoute SUEZ =
            ShippingRoute.fromResource("Through the Suez Canal", "/routes/rotterdam_singapore_suez.csv");
    static final ShippingRoute AFRICA =
            ShippingRoute.fromResource("Around Africa", "/routes/rotterdam_singapore_africa.csv");

    static final Speed USUAL_SPEED = new Speed(16, Speed.Unit.kt);
    static final Duration ONE_DAY = new Duration(1, Duration.Unit.day);

    /** A ship for about 8000 containers uses 150 tons of fuel a day at 21 knots. */
    static final Speed KNOWN_SPEED = new Speed(21, Speed.Unit.kt);
    static final Mass KNOWN_FUEL = new Mass(150, Mass.Unit.t);

    // Extra challenges
    static final ShippingRoute PANAMA =
            ShippingRoute.fromResource("Through the Panama Canal", "/routes/new_york_san_francisco_panama.csv");
    static final ShippingRoute CAPE_HORN =
            ShippingRoute.fromResource("Around South America", "/routes/new_york_san_francisco_cape_horn.csv");
    /** From the IMO: one ton of heavy fuel oil gives 3.114 tons of CO2. */
    static final double CO2_PER_TON = 3.114;
    static final GeoPlace LISBON = new GeoPlace(38.5, -9.5);
    static final GeoPlace RIO = new GeoPlace(-23.1, -43.2);
    /** Past the west of Africa and the corner of Brazil, always over water. */
    static final ShippingRoute TO_RIO = new ShippingRoute("From Lisbon to Rio de Janeiro", List.of(LISBON,
            new GeoPlace(20, -18.5), new GeoPlace(15, -18.5), new GeoPlace(-8, -34), new GeoPlace(-23.5, -41.5), RIO));

    public static void main(String[] args) {
        // Step 1
        showMap();
        Length straight = ROTTERDAM.distanceTo(SINGAPORE);
        System.out.println("Straight to Singapore: " + kilometers(straight));

        // Step 2
        Length suez = sailedDistance(SUEZ);
        Length africa = sailedDistance(AFRICA);
        System.out.println("Through the Suez Canal: " + kilometers(suez) + ", the library says " + kilometers(SUEZ.length()));
        System.out.println("Around Africa: " + kilometers(africa) + ", the library says " + kilometers(AFRICA.length()));
        System.out.println("Longer: " + kilometers(africa.subtract(suez)) + ", or " + percentMore(suez.si, africa.si) + "%");

        // Step 3
        Duration suezTime = sailingTime(suez, USUAL_SPEED);
        Duration africaTime = sailingTime(africa, USUAL_SPEED);
        System.out.println("16 knots is " + Rounded.text(USUAL_SPEED, Speed.Unit.km_h));
        System.out.println(days(suezTime) + " and " + days(africaTime) + ": " + days(africaTime.subtract(suezTime)) + " more");

        // Step 4
        System.out.println("Fuel a day at 16 knots: " + tons(fuelPerDay(USUAL_SPEED)));
        Mass suezFuel = fuel(suez, USUAL_SPEED);
        Mass africaFuel = fuel(africa, USUAL_SPEED);
        System.out.println("Fuel: " + tons(suezFuel) + " and " + tons(africaFuel) + ", so "
                + tons(africaFuel.subtract(suezFuel)) + " or " + percentMore(suezFuel.si, africaFuel.si) + "% more");

        // Step 5
        Speed fast = speedFor(africa, suezTime);
        System.out.println("In time at " + Rounded.text(fast, Speed.Unit.kt) + ", " + Rounded.text(fast, Speed.Unit.km_h)
                + ": " + tons(fuelPerDay(fast)) + " a day, together " + tons(fuel(africa, fast)) + ", or "
                + String.format("%.2f", fuel(africa, fast).divide(suezFuel).si) + " times as much as through Suez");

        // Step 6
        chart().show();

        // Step 6, the question: as much fuel as through Suez at 16 knots
        Speed slow = speedWithFuel(1);
        System.out.println("As much fuel as through Suez at " + Rounded.text(slow, Speed.Unit.kt) + ", but that takes "
                + days(sailingTime(africa, slow)));

        // Extra challenges
        System.out.println("New York to San Francisco: " + kilometers(PANAMA.length()) + " through Panama and "
                + kilometers(CAPE_HORN.length()) + " around South America, " + percentMore(PANAMA.length().si, CAPE_HORN.length().si)
                + "% more, " + days(sailingTime(CAPE_HORN.length().subtract(PANAMA.length()), USUAL_SPEED)));
        System.out.println("CO2 of the extra fuel: " + tons(africaFuel.subtract(suezFuel).scaleBy(CO2_PER_TON)));
        System.out.println("Ships for one departure every week: " + shipsNeeded(suezTime) + " and " + shipsNeeded(africaTime));
        System.out.println("70% more fuel than through Suez at " + Rounded.text(speedWithFuel(1.7), Speed.Unit.kt));
        GeoPolygon land = GeoPolygon.fromResource("/data/world/natural-earth/land.csv");
        for (ShippingRoute route : List.of(new ShippingRoute("Straight", List.of(ROTTERDAM, SINGAPORE)), SUEZ, AFRICA,
                new ShippingRoute("Straight to Rio", List.of(LISBON, RIO)), TO_RIO)) {
            System.out.println(route.name() + ": " + kilometers(route.length()) + ", over land: " + kilometers(route.overLand(land))
                    + ", " + days(sailingTime(route.length(), USUAL_SPEED)));
        }
    }

    /** Step 2: adds up all pieces of the route. */
    static Length sailedDistance(ShippingRoute route) {
        List<GeoPlace> places = route.places();
        Length total = Length.ZERO;
        for (int i = 1; i < places.size(); i++) {
            total = total.add(places.get(i - 1).distanceTo(places.get(i)));
        }
        return total;
    }

    /** Step 3: how long the ship needs for this distance. */
    static Duration sailingTime(Length distance, Speed speed) {
        return distance.divide(speed);
    }

    /** Step 4: the fuel of one day. Twice as fast is 2 x 2 x 2 = 8 times as much. */
    static Mass fuelPerDay(Speed speed) {
        double timesAsFast = speed.divide(KNOWN_SPEED).si;
        return KNOWN_FUEL.scaleBy(timesAsFast * timesAsFast * timesAsFast);
    }

    /** Step 4: the fuel of the whole trip. */
    static Mass fuel(Length distance, Speed speed) {
        double days = sailingTime(distance, speed).divide(ONE_DAY).si;
        return fuelPerDay(speed).scaleBy(days);
    }

    /** Step 5: how fast the ship must go to be there in this time. */
    static Speed speedFor(Length distance, Duration time) {
        return distance.divide(time);
    }

    /** Step 6: the fuel of both routes, from 10 to 24 knots, with a dot for the trips of step 4 and 5. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How much fuel does the trip take?");
        chart.setXAxis("Speed", Speed.Unit.kt);
        chart.setYAxis("Fuel", Mass.Unit.t);
        for (int knots = 10; knots <= 24; knots++) {
            Speed speed = new Speed(knots, Speed.Unit.kt);
            chart.addPoint("Around Africa", speed, fuel(AFRICA.length(), speed));
            chart.addPoint("Through the Suez Canal", speed, fuel(SUEZ.length(), speed));
        }
        Speed fast = speedFor(AFRICA.length(), sailingTime(SUEZ.length(), USUAL_SPEED));
        chart.addPoint("Suez at 16 knots", USUAL_SPEED, fuel(SUEZ.length(), USUAL_SPEED));
        chart.addPoint("Africa at 16 knots", USUAL_SPEED, fuel(AFRICA.length(), USUAL_SPEED));
        chart.addPoint("Africa, just as quick as Suez", fast, fuel(AFRICA.length(), fast));
        return chart;
    }

    /** Extra: a ship goes there and back. It is back after so many weeks, and every week another ship has to leave. */
    static int shipsNeeded(Duration oneWay) {
        return (int) Math.ceil(oneWay.scaleBy(2).getInUnit(Duration.Unit.wk));
    }

    /** Tries faster and faster, until the way around Africa takes this many times the fuel through Suez at 16 knots. */
    static Speed speedWithFuel(double times) {
        Mass goal = fuel(SUEZ.length(), USUAL_SPEED).scaleBy(times);
        double knots = 10;
        while (fuel(AFRICA.length(), new Speed(knots, Speed.Unit.kt)).lt(goal)) {
            knots += 0.01;
        }
        return new Speed(knots, Speed.Unit.kt);
    }

    /** Step 1: the three ways on a map of the world. You don't need internet for it. */
    static void showMap() {
        map().show();
    }

    static WorldMap map() {
        WorldMap map = new WorldMap("From Rotterdam to Singapore");
        map.setLand(GeoPolygon.fromResource("/data/world/natural-earth/land.csv"));
        map.addSource("Made with Natural Earth", "https://www.naturalearthdata.com");
        map.addCorridor(AFRICA.name(), AFRICA.corridor());
        map.addCorridor(SUEZ.name(), SUEZ.corridor());
        map.addCorridor("Straight, like a plane", new GreatCircle(ROTTERDAM, SINGAPORE).corridor());
        map.addPlace("Rotterdam", ROTTERDAM);
        map.addPlace("Singapore", SINGAPORE);
        return map;
    }

    /** How many percent the second number is above the first one. */
    static long percentMore(double first, double second) {
        return Math.round(100 * (second / first - 1));
    }

    private static String kilometers(Length length) {
        return String.format("%.0f km", length.getInUnit(Length.Unit.km));
    }

    private static String days(Duration time) {
        return String.format("%.1f days", time.getInUnit(Duration.Unit.day));
    }

    private static String tons(Mass mass) {
        return String.format("%.0f t", mass.getInUnit(Mass.Unit.t));
    }
}
