package jquanta.geography.transport;

import org.djunits.quantity.Length;
import org.djunits.quantity.Speed;

import java.util.Set;

/// A piece of a street, from one crossing to the next one. It goes in one direction. The way back is another segment, because in
/// many streets a car may not go back, and a bike may.
///
/// @param from  the number of the crossing where it starts
/// @param to    the number of the crossing where it ends
/// @param length with all bends
/// @param modes who may use it in this direction
/// @param limit how fast a car may drive here, or 0 if there are no cars
/// @param name  the name of the street, or an empty text
public record RoadSegment(int from, int to, Length length, Set<TravelMode> modes, Speed limit, String name) {

    /// Makes a segment. Later changes to your set of modes don't change it.
    public RoadSegment {
        modes = Set.copyOf(modes);
    }

    /// Whether you may use it like this, such as with TravelMode.BIKE.
    public boolean isFor(TravelMode mode) {
        return modes.contains(mode);
    }
}
