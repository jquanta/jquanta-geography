package jquanta.geography.services;

import jquanta.common.maps.DutchGrid;
import jquanta.common.maps.GeoPlace;
import org.djunits.quantity.Length;

/// A square of 500 by 500 meters, with the number of people who live there. Statistics Netherlands (CBS) counts the people in
/// all squares of the Netherlands.
///
/// @param corner the corner in the southwest. Its x and its y are a multiple of 500 meters
/// @param people the number of residents, 0 if nobody lives there
public record PopulationCell(DutchGrid corner, int people) {

    /// The side of a square: 500 meters.
    public static final Length SIDE = new Length(500, Length.Unit.m);

    /// Makes a square.
    ///
    /// @throws IllegalArgumentException if the corner is not a multiple of 500 meters, or if there are less than 0 people
    public PopulationCell {
        if (corner.x() % SIDE.si != 0 || corner.y() % SIDE.si != 0) {
            throw new IllegalArgumentException("The corner of a square is a multiple of 500 meters, and " + corner + " is not.");
        }
        if (people < 0) {
            throw new IllegalArgumentException("A square can't have " + people + " people.");
        }
    }

    /// The middle of the square.
    public GeoPlace center() {
        return new DutchGrid(corner.x() + SIDE.si / 2, corner.y() + SIDE.si / 2).toPlace();
    }
}
