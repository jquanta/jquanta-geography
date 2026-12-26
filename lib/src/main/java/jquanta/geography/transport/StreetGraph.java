package jquanta.geography.transport;

import jquanta.common.maps.GeoPlace;
import jquanta.geography.Resources;
import org.djunits.quantity.Length;
import org.djunits.quantity.Speed;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/// All streets and paths of a city, as crossings with streets between them. Every crossing has a number, from 0 to size() - 1. In
/// mathematics, such a net is called a graph.
///
/// ```
/// StreetGraph city = StreetGraph.fromResources("/data/.../crossings.csv", "/data/.../streets.csv");
/// int start = city.nearest(new GeoPlace(51.9244, 4.4698), TravelMode.BIKE);
/// for (RoadSegment street : city.from(start)) {
///     street.to();
///     street.length();
/// }
/// ```
public final class StreetGraph {

    private final List<GeoPlace> crossings;
    /// For every crossing, the streets that start there.
    private final List<List<RoadSegment>> from = new ArrayList<>();
    /// For every crossing, who comes there.
    private final List<Set<TravelMode>> visitors = new ArrayList<>();

    /// Makes a graph.
    ///
    /// @param crossings the place of every crossing. The first one gets number 0
    /// @param segments  the streets between them, in one direction each
    /// @throws IllegalArgumentException if there are no crossings, or if a street starts or ends at a number without a crossing
    public StreetGraph(List<GeoPlace> crossings, List<RoadSegment> segments) {
        if (crossings.isEmpty()) {
            throw new IllegalArgumentException("A city needs at least one crossing.");
        }
        this.crossings = List.copyOf(crossings);
        for (int i = 0; i < crossings.size(); i++) {
            from.add(new ArrayList<>());
            visitors.add(EnumSet.noneOf(TravelMode.class));
        }
        for (RoadSegment segment : segments) {
            check(segment.from());
            check(segment.to());
            from.get(segment.from()).add(segment);
            visitors.get(segment.from()).addAll(segment.modes());
            visitors.get(segment.to()).addAll(segment.modes());
        }
    }

    /// Reads a city from two files in the folder src/main/resources of your project. Lines that start with # are skipped.
    ///
    /// @param crossings a file with for every crossing a line with its latitude and its longitude
    /// @param streets   a file with for every street a line with the numbers of both crossings, the meters, who may go there, who
    ///                  may go back, the speed limit for cars in kilometers per hour, and the name. For who, it has the letters f
    ///                  on foot, b by bike and c by car. A - stands for nobody, or for no name
    /// @throws IllegalArgumentException if a file doesn't exist, or if a line has another number of parts
    public static StreetGraph fromResources(String crossings, String streets) {
        List<GeoPlace> places = Resources.parts(crossings, 2).stream()
                .map(parts -> new GeoPlace(Double.parseDouble(parts[0]), Double.parseDouble(parts[1]))).toList();
        List<RoadSegment> segments = new ArrayList<>();
        for (String[] parts : Resources.parts(streets, 7)) {
            int one = Integer.parseInt(parts[0]);
            int other = Integer.parseInt(parts[1]);
            Length length = new Length(Double.parseDouble(parts[2]), Length.Unit.m);
            Speed limit = new Speed(Double.parseDouble(parts[5]), Speed.Unit.km_h);
            String name = parts[6].equals("-") ? "" : parts[6];
            if (!parts[3].equals("-")) {
                segments.add(new RoadSegment(one, other, length, modes(parts[3]), limit, name));
            }
            if (!parts[4].equals("-")) {
                segments.add(new RoadSegment(other, one, length, modes(parts[4]), limit, name));
            }
        }
        return new StreetGraph(places, segments);
    }

    private static Set<TravelMode> modes(String letters) {
        Set<TravelMode> modes = EnumSet.noneOf(TravelMode.class);
        for (TravelMode mode : TravelMode.values()) {
            if (letters.indexOf(mode.letter) >= 0) {
                modes.add(mode);
            }
        }
        return modes;
    }

    /// The number of crossings. Dead ends count as well.
    public int size() {
        return crossings.size();
    }

    /// Where a crossing is.
    ///
    /// @throws IllegalArgumentException if there is no crossing with this number
    public GeoPlace place(int crossing) {
        check(crossing);
        return crossings.get(crossing);
    }

    /// All streets that start at a crossing.
    ///
    /// @throws IllegalArgumentException if there is no crossing with this number
    public List<RoadSegment> from(int crossing) {
        check(crossing);
        return Collections.unmodifiableList(from.get(crossing));
    }

    /// Whether you can come to a crossing like this, or leave from it. A car doesn't come in a park.
    ///
    /// @throws IllegalArgumentException if there is no crossing with this number
    public boolean isFor(int crossing, TravelMode mode) {
        check(crossing);
        return visitors.get(crossing).contains(mode);
    }

    /// The number of the closest crossing where you can come like this, as the crow flies.
    ///
    /// @throws IllegalArgumentException if there is no crossing for this mode
    public int nearest(GeoPlace place, TravelMode mode) {
        // In a city, the Earth is flat enough. That is much quicker than place.distanceTo
        double narrower = Math.cos(Math.toRadians(place.latitude()));
        int best = -1;
        double smallest = Double.POSITIVE_INFINITY;
        for (int i = 0; i < crossings.size(); i++) {
            if (visitors.get(i).contains(mode)) {
                double x = (crossings.get(i).longitude() - place.longitude()) * narrower;
                double y = crossings.get(i).latitude() - place.latitude();
                if (x * x + y * y < smallest) {
                    smallest = x * x + y * y;
                    best = i;
                }
            }
        }
        if (best < 0) {
            throw new IllegalArgumentException("There is no crossing for " + mode + ".");
        }
        return best;
    }

    /// The same city without one street, such as a bridge that is closed. The crossings keep their numbers.
    ///
    /// @throws IllegalArgumentException if no street has this name
    public StreetGraph without(String name) {
        List<RoadSegment> all = from.stream().flatMap(List::stream).toList();
        List<RoadSegment> others = all.stream().filter(segment -> !segment.name().equals(name)).toList();
        if (others.size() == all.size()) {
            throw new IllegalArgumentException("There is no street with the name " + name + ".");
        }
        return new StreetGraph(crossings, others);
    }

    private void check(int crossing) {
        if (crossing < 0 || crossing >= crossings.size()) {
            throw new IllegalArgumentException("There is no crossing " + crossing + ", only 0 to " + (crossings.size() - 1) + ".");
        }
    }
}
