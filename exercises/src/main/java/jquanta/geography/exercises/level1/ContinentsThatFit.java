package jquanta.geography.exercises.level1;

import jquanta.geography.plates.DeepTime;
import jquanta.geography.plates.TectonicPlate;
import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.WorldMap;
import org.djunits.quantity.*;

import java.awt.Color;
import java.util.List;

/** Solution of the exercise in exercises/docs/level-1/3_continents_that_fit/continents_that_fit.md. */
public class ContinentsThatFit {

    /** The most eastern part of Brazil. */
    static final GeoPlace BRAZIL = new GeoPlace(-7.5, -34.8);
    /** The corner of Africa, in Cameroon. */
    static final GeoPlace CAMEROON = new GeoPlace(4.0, 9.5);
    static final TectonicPlate AFRICA = TectonicPlate.AFRICA;
    static final TectonicPlate SOUTH_AMERICA = TectonicPlate.SOUTH_AMERICA;
    static final Duration ONE_YEAR = new Duration(365.25, Duration.Unit.day);

    public static void main(String[] args) {
        map(0).show();

        // Step 1
        System.out.printf("From Brazil to Cameroon: %.0f km%n", CAMEROON.distanceTo(BRAZIL).getInUnit(Length.Unit.km));

        // Step 2
        Speed apart = SOUTH_AMERICA.speedSeenFrom(AFRICA, BRAZIL);
        System.out.printf("Brazil moves away from Africa with %.1f cm a year, so %.1f m in 80 years%n", centimeters(inOneYear(apart)),
                inOneYear(apart).scaleBy(80).si);

        // Step 3
        Duration time = time(CAMEROON.distanceTo(BRAZIL), apart);
        System.out.printf("Together %.0f million years ago%n", DeepTime.inMillionYears(time));

        // Step 4
        for (double million : new double[] {0, 50, 100, 150, 200}) {
            System.out.printf("%.0f million years ago: %.0f km%n", million, distance(million).getInUnit(Length.Unit.km));
        }
        System.out.printf("The closest: %d million years ago, %.0f km%n", closest(), distance(closest()).getInUnit(Length.Unit.km));
        map(closest()).show();

        // Step 5
        Speed real = speed(CAMEROON.distanceTo(BRAZIL), DeepTime.millionYears(130));
        System.out.printf("If they broke 130 million years ago: %.1f cm a year on average%n", centimeters(inOneYear(real)));

        // Step 6
        Length hundredYears = new Length(11, Length.Unit.m).scaleBy(100);
        System.out.printf("Wegener: %.1f km in 100 years, and Greenland really %.2f cm a year%n",
                hundredYears.getInUnit(Length.Unit.km),
                centimeters(inOneYear(TectonicPlate.NORTH_AMERICA.speedSeenFrom(TectonicPlate.EURASIA, new GeoPlace(70, -22)))));

        // Extra challenges
        GeoPlace losAngeles = new GeoPlace(34.05, -118.24);
        GeoPlace sanFrancisco = new GeoPlace(37.77, -122.42);
        Speed california = TectonicPlate.PACIFIC.speedSeenFrom(TectonicPlate.NORTH_AMERICA, losAngeles);
        System.out.printf("Los Angeles: %.1f cm a year, next to San Francisco in %.0f million years%n",
                centimeters(inOneYear(california)),
                DeepTime.inMillionYears(time(losAngeles.distanceTo(sanFrancisco), california)));
        print("Amsterdam", TectonicPlate.EURASIA, new GeoPlace(52.37, 4.90));
        print("New York", TectonicPlate.NORTH_AMERICA, new GeoPlace(40.71, -74.01));
        print("Honolulu", TectonicPlate.PACIFIC, new GeoPlace(21.31, -157.86));
        print("Delhi", TectonicPlate.INDIA, new GeoPlace(28.61, 77.21));
        print("Sydney", TectonicPlate.AUSTRALIA, new GeoPlace(-33.87, 151.21));
        print("Lagos", TectonicPlate.AFRICA, new GeoPlace(6.45, 3.39));
        print("Lima", TectonicPlate.SOUTH_AMERICA, new GeoPlace(-12.05, -77.04));
        print("Easter Island", TectonicPlate.NAZCA, new GeoPlace(-27.12, -109.35));
        for (TectonicPlate plate : TectonicPlate.ALL) {
            System.out.printf("%s: at most %.1f cm a year%n", plate.name(), centimeters(inOneYear(fastest(plate))));
        }
        for (double million : new double[] {50, 100}) {
            System.out.printf("In %.0f million years: %.0f km%n", million, distance(-million).getInUnit(Length.Unit.km));
        }
        map(-100).show();
    }

    /** Step 2: how far something with this speed goes in a year. */
    static Length inOneYear(Speed speed) {
        return speed.multiply(ONE_YEAR);
    }

    /** Step 3: how long it takes to go this far with this speed. */
    static Duration time(Length distance, Speed speed) {
        return distance.divide(speed);
    }

    /** Step 4: how far Brazil was from Cameroon, this many million years ago. */
    static Length distance(double millionYearsAgo) {
        Duration back = DeepTime.millionYears(-millionYearsAgo);
        GeoPlace brazil = SOUTH_AMERICA.move(BRAZIL, back);
        GeoPlace cameroon = AFRICA.move(CAMEROON, back);
        return brazil.distanceTo(cameroon);
    }

    /** Step 4: how many million years ago they were the closest, from 0 to 250. */
    static int closest() {
        int best = 0;
        for (int million = 0; million <= 250; million++) {
            if (distance(million).lt(distance(best))) {
                best = million;
            }
        }
        return best;
    }

    /** Step 5: the speed that you need to go this far in this time. */
    static Speed speed(Length distance, Duration time) {
        return distance.divide(time);
    }

    /** Extra: tries a place at every degree of the Earth. The plate itself is only at some of them. */
    static Speed fastest(TectonicPlate plate) {
        Speed best = Speed.ZERO;
        for (int latitude = -89; latitude < 90; latitude++) {
            for (int longitude = -180; longitude < 180; longitude++) {
                Speed speed = plate.speed(new GeoPlace(latitude, longitude));
                if (speed.gt(best)) {
                    best = speed;
                }
            }
        }
        return best;
    }

    static double centimeters(Length length) {
        return length.getInUnit(Length.Unit.cm);
    }

    static void print(String town, TectonicPlate plate, GeoPlace place) {
        System.out.printf("%s moves %.1f cm a year, in the direction of %.0f degrees%n", town,
                centimeters(inOneYear(plate.speed(place))), plate.course(place).getInUnit(Angle.Unit.deg));
    }

    /** The two continents, this many million years ago. Ready for you. */
    static WorldMap map(double millionYearsAgo) {
        Duration back = DeepTime.millionYears(-millionYearsAgo);
        String title = millionYearsAgo < 0 ? "In %.0f million years" : "%.0f million years ago";
        WorldMap map = new WorldMap(String.format(title, Math.abs(millionYearsAgo)));
        map.setView(new GeoBounds(-62, -100, 45, 70));
        map.startWith("Equirectangular");
        map.addArea("Africa", AFRICA.move(GeoPolygon.fromResource("/data/world/natural-earth/africa.csv"), back),
                new Color(0xE07B39));
        map.addArea("South America", SOUTH_AMERICA.move(GeoPolygon.fromResource("/data/world/natural-earth/south_america.csv"), back),
                new Color(0x2F7F79));
        for (var town : List.of(CAMEROON, BRAZIL)) {
            boolean africa = town.equals(CAMEROON);
            map.addPlace(africa ? "Cameroon" : "Brazil", (africa ? AFRICA : SOUTH_AMERICA).move(town, back));
        }
        map.addSource("Made with Natural Earth", "https://www.naturalearthdata.com");
        return map;
    }
}
