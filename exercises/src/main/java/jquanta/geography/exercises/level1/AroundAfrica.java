package jquanta.geography.exercises.level1;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.GreatCircle;
import jquanta.common.maps.WorldMap;
import jquanta.geography.transport.ShippingRoute;
import org.djunits.quantity.*;

/**
 * Exercise: how much longer is the way around Africa, and how much more fuel does a ship need for it?
 *
 * The assignment is in exercises/docs/level-1/1_around_africa. Every method below that says TODO is yours to finish.
 */
public class AroundAfrica {

    static final GeoPlace ROTTERDAM = new GeoPlace(51.98, 4.05);
    static final GeoPlace SINGAPORE = new GeoPlace(1.23, 103.75);

    static final ShippingRoute SUEZ =
            ShippingRoute.fromResource("Through the Suez Canal", "/routes/rotterdam_singapore_suez.csv");
    static final ShippingRoute AFRICA =
            ShippingRoute.fromResource("Around Africa", "/routes/rotterdam_singapore_africa.csv");

    static final Speed USUAL_SPEED = new Speed(16, Speed.Unit.kt);

    /** A ship for about 8000 containers uses 150 tons of fuel a day at 21 knots. */
    static final Speed KNOWN_SPEED = new Speed(21, Speed.Unit.kt);
    static final Mass KNOWN_FUEL = new Mass(150, Mass.Unit.t);

    public static void main(String[] args) {
        // Step 1
        showMap();

        // Your program starts here
    }

    /** Step 2: adds up all pieces of the route. */
    static Length sailedDistance(ShippingRoute route) {
        return null; // TODO
    }

    /** Step 3: how long the ship needs for this distance. */
    static Duration sailingTime(Length distance, Speed speed) {
        return null; // TODO
    }

    /** Step 4: the fuel of one day. Twice as fast is 2 x 2 x 2 = 8 times as much. */
    static Mass fuelPerDay(Speed speed) {
        return null; // TODO
    }

    /** Step 4: the fuel of the whole trip. */
    static Mass fuel(Length distance, Speed speed) {
        return null; // TODO
    }

    /** Step 5: how fast the ship must go to be there in this time. */
    static Speed speedFor(Length distance, Duration time) {
        return null; // TODO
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

    /** Such as "15485 km", to print a distance. */
    static String kilometers(Length length) {
        return String.format("%.0f km", length.getInUnit(Length.Unit.km));
    }

    /** Such as "21.8 days", to print a time. */
    static String days(Duration time) {
        return String.format("%.1f days", time.getInUnit(Duration.Unit.day));
    }

    /** Such as "150 t", to print a mass. One ton (t) is 1000 kilograms. */
    static String tons(Mass mass) {
        return String.format("%.0f t", mass.getInUnit(Mass.Unit.t));
    }
}
