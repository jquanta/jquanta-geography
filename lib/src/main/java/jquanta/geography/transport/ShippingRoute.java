package jquanta.geography.transport;

import jquanta.common.maps.GeoCorridor;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.GreatCircle;
import org.djunits.quantity.Length;

import java.util.List;

/// The way of a ship over the sea: a list of places, from the first harbor to the last one. Between two places, the ship goes the
/// shortest way over the round Earth. So a route needs enough places to go around the land.
///
/// ```
/// ShippingRoute suez = ShippingRoute.fromResource("Through the Suez Canal", "/routes/rotterdam_singapore_suez.csv");
/// suez.length();
/// map.addCorridor(suez.name(), suez.corridor());
/// ```
///
/// @param name   what you call this route, such as "Through the Suez Canal"
/// @param places from the first harbor to the last one, at least two
public record ShippingRoute(String name, List<GeoPlace> places) {

    /// How precisely [#overLand] looks: a piece of the route is at most 2 km long.
    private static final double PIECE = 2_000;

    /// Makes a route. Later changes to your list don't change the route.
    ///
    /// @throws IllegalArgumentException if there are fewer than two places
    public ShippingRoute {
        places = List.copyOf(places);
        if (places.size() < 2) {
            throw new IllegalArgumentException("A route needs at least two places, not " + places.size());
        }
    }

    /// Reads a route from a file in the folder src/main/resources of your project. Every line is one place: first the latitude,
    /// then the longitude, with a comma between them. Lines that start with # are skipped.
    ///
    /// @param name what you call this route
    /// @param file such as "/routes/rotterdam_singapore_suez.csv"
    public static ShippingRoute fromResource(String name, String file) {
        return new ShippingRoute(name, GeoCorridor.fromResource(file).places());
    }

    /// How far the ship sails: all pieces together.
    public Length length() {
        return corridor().length();
    }

    /// How much of this route goes over land. For a good route, that is nothing, or only a canal.
    ///
    /// This is as precise as the coastlines that you give. On a rough map of the world, a narrow sea can be land.
    ///
    /// @param land such as `GeoPolygon.fromResource("/data/world/natural-earth/land.csv")`
    public Length overLand(GeoPolygon land) {
        double meters = 0;
        for (int i = 1; i < places.size(); i++) {
            GeoPlace from = places.get(i - 1);
            GeoPlace to = places.get(i);
            double length = from.distanceTo(to).si();
            if (length == 0) {
                continue;
            }
            GreatCircle leg = new GreatCircle(from, to);
            int pieces = (int) Math.ceil(length / PIECE);
            int onLand = 0;
            for (int piece = 0; piece < pieces; piece++) {
                if (land.contains(leg.pointAt((piece + 0.5) / pieces))) {
                    onLand++;
                }
            }
            meters += length * onLand / pieces;
        }
        return new Length(meters, Length.Unit.m);
    }

    /// This route for on a map.
    public GeoCorridor corridor() {
        return new GeoCorridor(places);
    }
}
