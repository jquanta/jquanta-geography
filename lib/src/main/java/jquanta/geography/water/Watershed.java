package jquanta.geography.water;

import jquanta.common.maps.GeoPolygon;
import jquanta.geography.Resources;
import org.djunits.quantity.Area;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/// The land around a river: all rain that falls here, and doesn't stay in the ground, flows to this river. Geographers also call
/// it a river basin. With it comes the rain of a number of hours.
///
/// ```
/// for (Watershed basin : Watershed.fromResources("/data/belgium/.../basins.csv", "/data/belgium/.../rain.csv", 72)) {
///     basin.name();
///     basin.rain(24);
/// }
/// ```
///
/// @param name       the river, such as "Ourthe"
/// @param area       how much land there is around it
/// @param travelTime how long its water needs from the mouth of the river to the place that you look at
/// @param outline    where it is. It can be rough, or miss a part in another country, so don't measure the land with it
/// @param rain       how much rain falls in every hour, on average on all of this land
public record Watershed(String name, Area area, Duration travelTime, GeoPolygon outline, List<Length> rain) {

    /// Makes a river basin. Later changes to your list of rain don't change it.
    ///
    /// @throws IllegalArgumentException if there is no land, or if the water would arrive before it leaves
    public Watershed {
        rain = List.copyOf(rain);
        if (!(area.si > 0)) {
            throw new IllegalArgumentException(name + " has no land.");
        }
        if (!(travelTime.si >= 0)) {
            throw new IllegalArgumentException("The water of " + name + " can't travel for " + travelTime + ".");
        }
    }

    /// Reads river basins from two files in the folder src/main/resources of your project. Lines that start with # are skipped.
    ///
    /// @param basins a file with for every river a line with "area", its name, its land in square kilometers, and its travel time
    ///               in hours. After that comes the outline, in the way of [GeoPolygon#fromResource]
    /// @param rain   a file with "hour" and the names of the rivers on the first line. After that a line for every hour, with its
    ///               number and the millimeters of rain for every river. The first hour is 0. An hour that isn't there is dry
    /// @param hours  how many hours of rain you want
    /// @throws IllegalArgumentException if a file doesn't exist, if a river has no rain, or if an hour is too late
    public static List<Watershed> fromResources(String basins, String rain, int hours) {
        List<String> lines = Resources.lines(basins);
        List<Watershed> result = new ArrayList<>();
        int start = 0;
        while (start < lines.size()) {
            String[] parts = lines.get(start).split(",\\s*");
            if (!parts[0].startsWith("area ") || parts.length != 3) {
                throw new IllegalArgumentException("This is not the start of a river in " + basins + ": " + lines.get(start));
            }
            int end = start + 1;
            while (end < lines.size() && !lines.get(end).startsWith("area ")) {
                end++;
            }
            String name = parts[0].substring("area ".length());
            result.add(new Watershed(name, new Area(Double.parseDouble(parts[1]), Area.Unit.km2),
                    new Duration(Double.parseDouble(parts[2]), Duration.Unit.h),
                    Resources.outline(lines.subList(start + 1, end)), readRain(rain, name, hours)));
            start = end;
        }
        return result;
    }

    private static List<Length> readRain(String file, String name, int hours) {
        List<String> lines = Resources.lines(file);
        List<String> names = List.of(lines.getFirst().split(",\\s*"));
        int column = names.indexOf(name);
        if (column < 1) {
            throw new IllegalArgumentException("There is no rain for " + name + " in " + file + ".");
        }
        List<Length> result = new ArrayList<>(Collections.nCopies(hours, Length.ZERO));
        for (String line : lines.subList(1, lines.size())) {
            String[] parts = line.split(",\\s*");
            int hour = Integer.parseInt(parts[0]);
            if (parts.length != names.size() || hour < 0 || hour >= hours) {
                throw new IllegalArgumentException("Not " + names.size() + " parts, or not an hour from 0 to " + (hours - 1)
                        + ", in " + file + ": " + line);
            }
            result.set(hour, new Length(Double.parseDouble(parts[column]), Length.Unit.mm));
        }
        return result;
    }

    /// How many hours of rain there are.
    public int hours() {
        return rain.size();
    }

    /// The rain that falls in this hour. The first hour is 0.
    ///
    /// @throws IndexOutOfBoundsException if the hour is less than 0, or after the last one
    public Length rain(int hour) {
        return rain.get(hour);
    }

    /// The rain of all hours together.
    public Length totalRain() {
        return new Length(rain.stream().mapToDouble(length -> length.si).sum(), Length.Unit.m);
    }

    /// The same river, but the storm comes a number of hours later. Rain that moves past the last hour is gone.
    ///
    /// @throws IllegalArgumentException if the number is less than 0
    public Watershed later(int hours) {
        if (hours < 0) {
            throw new IllegalArgumentException("A storm can't come " + hours + " hours later.");
        }
        List<Length> moved = new ArrayList<>(Collections.nCopies(Math.min(hours, hours()), Length.ZERO));
        moved.addAll(rain.subList(0, hours() - moved.size()));
        return new Watershed(name, area, travelTime, outline, moved);
    }

    /// The same river, but it stops raining at the start of this hour. This is all the rain that you know about if you don't know
    /// the future.
    public Watershed until(int hour) {
        List<Length> known = new ArrayList<>(rain);
        for (int i = Math.max(0, hour); i < known.size(); i++) {
            known.set(i, Length.ZERO);
        }
        return new Watershed(name, area, travelTime, outline, known);
    }
}
