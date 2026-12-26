package jquanta.geography.transport;

import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoGrid;
import jquanta.common.maps.GeoPlace;
import org.djunits.quantity.Area;
import org.djunits.quantity.Duration;

import java.util.Arrays;

/// How far you get in a city, from one place in a certain time. The name comes from the Greek words for equal and time: the edge
/// of the area on the map is equally far away in time everywhere.
///
/// ```
/// Isochrone byBike = new Isochrone(city, TravelMode.BIKE, seconds);
/// byBike.timeTo(school);
/// map.addGrid("By bike", byBike.minutes(new Duration(15, Duration.Unit.min)), ColorScale.of(0, 15, "min"));
/// ```
public final class Isochrone {

    /// The sides of the squares on the map, in meters.
    private static final double SIDE = 50;
    /// Farther than this from the closest crossing, a square gets no color. So there is no color on a wide river.
    private static final double MAX_FROM_CROSSING = 100;

    private final StreetGraph city;
    private final TravelMode mode;
    private final double[] seconds;

    /// Makes an isochrone from the times that you calculated.
    ///
    /// @param city    the streets
    /// @param mode    how you go
    /// @param seconds the time to every crossing in seconds, or Double.POSITIVE_INFINITY if you can't come there. Later changes to
    ///                your array don't change the isochrone
    /// @throws IllegalArgumentException if there is not exactly one time for every crossing
    public Isochrone(StreetGraph city, TravelMode mode, double[] seconds) {
        if (seconds.length != city.size()) {
            throw new IllegalArgumentException("There are " + city.size() + " crossings, but " + seconds.length + " times.");
        }
        this.city = city;
        this.mode = mode;
        this.seconds = seconds.clone();
    }

    /// The time to the crossing that is closest to a place. The last steps to the door don't count.
    ///
    /// @return an infinite time if you can't come there
    public Duration timeTo(GeoPlace place) {
        return new Duration(seconds[city.nearest(place, mode)], Duration.Unit.s);
    }

    /// Whether you can be at a place in this time.
    public boolean reaches(GeoPlace place, Duration longest) {
        return timeTo(place).si <= longest.si;
    }

    /// A grid for on the map, with the minutes to every square of 50 by 50 meters. Places that are farther away get no color.
    public GeoGrid minutes(Duration longest) {
        double south = Double.POSITIVE_INFINITY;
        double west = Double.POSITIVE_INFINITY;
        double north = Double.NEGATIVE_INFINITY;
        double east = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < city.size(); i++) {
            south = Math.min(south, city.place(i).latitude());
            north = Math.max(north, city.place(i).latitude());
            west = Math.min(west, city.place(i).longitude());
            east = Math.max(east, city.place(i).longitude());
        }
        double height = Math.toDegrees(SIDE / GeoPlace.EARTH_RADIUS.si);
        double width = height / Math.cos(Math.toRadians((south + north) / 2));
        int rows = (int) ((north - south) / height) + 1;
        int columns = (int) ((east - west) / width) + 1;
        double[][] values = new double[rows][columns];
        double[][] distances = new double[rows][columns];
        for (int row = 0; row < rows; row++) {
            Arrays.fill(values[row], Double.NaN);
            Arrays.fill(distances[row], MAX_FROM_CROSSING);
        }
        int around = (int) Math.ceil(MAX_FROM_CROSSING / SIDE);
        for (int i = 0; i < city.size(); i++) {
            if (!city.isFor(i, mode)) {
                continue;
            }
            // The first row is the north
            double y = (north - city.place(i).latitude()) / height;
            double x = (city.place(i).longitude() - west) / width;
            for (int row = Math.max(0, (int) y - around); row <= Math.min(rows - 1, (int) y + around); row++) {
                for (int column = Math.max(0, (int) x - around); column <= Math.min(columns - 1, (int) x + around); column++) {
                    double distance = Math.hypot(row + 0.5 - y, column + 0.5 - x) * SIDE;
                    if (distance < distances[row][column]) {
                        distances[row][column] = distance;
                        values[row][column] = seconds[i] <= longest.si ? seconds[i] / 60 : Double.NaN;
                    }
                }
            }
        }
        return GeoGrid.of(new GeoBounds(north - rows * height, west, north, west + columns * width), values);
    }

    /// How large the area is that you reach in this time: all squares with a color together.
    public Area area(Duration longest) {
        GeoGrid grid = minutes(longest);
        int squares = 0;
        for (int row = 0; row < grid.rows(); row++) {
            for (int column = 0; column < grid.columns(); column++) {
                if (!Double.isNaN(grid.value(row, column))) {
                    squares++;
                }
            }
        }
        return new Area(squares * SIDE * SIDE, Area.Unit.m2);
    }
}
