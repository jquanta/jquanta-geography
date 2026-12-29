package jquanta.geography.plates;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import org.djunits.quantity.Angle;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Speed;

import java.util.List;

/// A piece of the hard shell of the Earth, with everything that is on it. It turns around a fixed place, its pole, like a record
/// on a record player. So a town close to the pole moves slowly, and a town far away moves faster.
///
/// ```
/// GeoPlace honolulu = new GeoPlace(21.3, -157.9);
/// GeoPlace later = TectonicPlate.PACIFIC.move(honolulu, DeepTime.millionYears(1));
/// ```
///
/// The plates in this class are from NNR-MORVEL56, a model that fits the movement of the plates over the last few million years.
/// It was made by Donald Argus, Richard Gordon and Charles DeMets, in
/// [Geologically current motion of 56 plates](https://doi.org/10.1029/2011GC003751), 2011. The whole shell together doesn't
/// turn in it, so it is a fair way to say how fast one plate moves.
///
/// @param name                   such as "Africa"
/// @param pole                   the place around which the plate turns. Seen from above this place, it turns to the left
/// @param degreesPerMillionYears how far it turns in a million years
public record TectonicPlate(String name, GeoPlace pole, double degreesPerMillionYears) {

    /// Africa, west of its great valley. Scientists call this plate Nubia.
    public static final TectonicPlate AFRICA = new TectonicPlate("Africa", new GeoPlace(47.68, -68.44), 0.292);
    public static final TectonicPlate SOUTH_AMERICA = new TectonicPlate("South America", new GeoPlace(-22.62, -112.83), 0.109);
    /// With Greenland, and with the half of Iceland that is in the west.
    public static final TectonicPlate NORTH_AMERICA = new TectonicPlate("North America", new GeoPlace(-4.85, -80.64), 0.209);
    /// Europe, and the largest part of Asia.
    public static final TectonicPlate EURASIA = new TectonicPlate("Eurasia", new GeoPlace(48.85, -106.50), 0.223);
    public static final TectonicPlate INDIA = new TectonicPlate("India", new GeoPlace(50.37, -3.29), 0.544);
    public static final TectonicPlate AUSTRALIA = new TectonicPlate("Australia", new GeoPlace(33.86, 37.94), 0.632);
    public static final TectonicPlate ANTARCTICA = new TectonicPlate("Antarctica", new GeoPlace(65.42, -118.11), 0.250);
    /// The bottom of the largest ocean, with Hawaii, and with a strip of California.
    public static final TectonicPlate PACIFIC = new TectonicPlate("Pacific", new GeoPlace(-63.58, 114.70), 0.651);
    /// The bottom of the ocean west of South America. It dives below that continent.
    public static final TectonicPlate NAZCA = new TectonicPlate("Nazca", new GeoPlace(46.23, -101.06), 0.696);
    public static final TectonicPlate ARABIA = new TectonicPlate("Arabia", new GeoPlace(48.88, -8.49), 0.559);

    /// All plates of this class.
    public static final List<TectonicPlate> ALL = List.of(AFRICA, SOUTH_AMERICA, NORTH_AMERICA, EURASIA, INDIA, AUSTRALIA,
            ANTARCTICA, PACIFIC, NAZCA, ARABIA);

    private static final double MILLION_YEARS = DeepTime.MILLION_YEARS.si();

    /// Where a place on this plate is after some time. For the past, give a time below zero.
    public GeoPlace move(GeoPlace place, Duration time) {
        // Rodrigues' formula: https://en.wikipedia.org/wiki/Rodrigues%27_rotation_formula
        double angle = Math.toRadians(degreesPerMillionYears) * time.si() / MILLION_YEARS;
        double[] axis = arrow(pole);
        double[] from = arrow(place);
        double[] side = cross(axis, from);
        double along = dot(axis, from) * (1 - Math.cos(angle));
        double[] to = new double[3];
        for (int i = 0; i < 3; i++) {
            to[i] = from[i] * Math.cos(angle) + side[i] * Math.sin(angle) + axis[i] * along;
        }
        return place(to);
    }

    /// Where a whole area on this plate is after some time, such as a continent. For the past, give a time below zero.
    public GeoPolygon move(GeoPolygon area, Duration time) {
        return new GeoPolygon(area.rings().stream().map(ring -> new GeoPolygon.Ring(
                ring.places().stream().map(place -> move(place, time)).toList(), ring.hole())).toList());
    }

    /// How fast this place on the plate moves.
    public Speed speed(GeoPlace place) {
        return speed(velocity(place));
    }

    /// The compass course in which this place on the plate moves.
    public Angle course(GeoPlace place) {
        double[] velocity = velocity(place);
        double latitude = Math.toRadians(place.latitude());
        double longitude = Math.toRadians(place.longitude());
        double east = -Math.sin(longitude) * velocity[0] + Math.cos(longitude) * velocity[1];
        double north = -Math.sin(latitude) * (Math.cos(longitude) * velocity[0] + Math.sin(longitude) * velocity[1])
                + Math.cos(latitude) * velocity[2];
        return new Angle((Math.toDegrees(Math.atan2(east, north)) + 360) % 360, Angle.Unit.deg);
    }

    /// How fast this plate moves at this place, if you stand on the other plate and look at it. Do both plates move the same
    /// way? Then it is less than the speed of this plate. Do they move apart, or toward each other? Then it is more.
    public Speed speedSeenFrom(TectonicPlate other, GeoPlace place) {
        double[] mine = velocity(place);
        double[] theirs = other.velocity(place);
        return speed(new double[] {mine[0] - theirs[0], mine[1] - theirs[1], mine[2] - theirs[2]});
    }

    /// In meters per second, as an arrow from the center of the Earth.
    private double[] velocity(GeoPlace place) {
        double turn = Math.toRadians(degreesPerMillionYears) / MILLION_YEARS * GeoPlace.EARTH_RADIUS.si();
        double[] side = cross(arrow(pole), arrow(place));
        return new double[] {side[0] * turn, side[1] * turn, side[2] * turn};
    }

    private static Speed speed(double[] velocity) {
        return new Speed(Math.sqrt(dot(velocity, velocity)), Speed.Unit.m_s);
    }

    /// An arrow of length 1 from the center of the Earth to a place.
    private static double[] arrow(GeoPlace place) {
        double latitude = Math.toRadians(place.latitude());
        double longitude = Math.toRadians(place.longitude());
        return new double[] {Math.cos(latitude) * Math.cos(longitude), Math.cos(latitude) * Math.sin(longitude),
                Math.sin(latitude)};
    }

    private static GeoPlace place(double[] arrow) {
        return new GeoPlace(Math.toDegrees(Math.atan2(arrow[2], Math.hypot(arrow[0], arrow[1]))),
                Math.toDegrees(Math.atan2(arrow[1], arrow[0])));
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    /// The length that this place travels in some time.
    public Length distance(GeoPlace place, Duration time) {
        return new Length(speed(place).si() * time.si(), Length.Unit.m);
    }
}
