package jquanta.geography;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/// Reads the files with data for the other classes of this library. A file is in the folder src/main/resources of your project.
/// Empty lines and lines that start with # are skipped.
public final class Resources {

    private Resources() {
    }

    /// All lines, without the spaces around them.
    ///
    /// @param file such as "/data/netherlands/openstreetmap/villages_zeeland.csv"
    /// @throws IllegalArgumentException if the file doesn't exist
    public static List<String> lines(String file) {
        try (InputStream stream = Resources.class.getResourceAsStream(file)) {
            if (stream == null) {
                throw new IllegalArgumentException("There is no file " + file + " in src/main/resources.");
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8).lines().map(String::strip)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#")).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The parts of every line, with commas between them.
    ///
    /// @param size how many parts every line should have
    /// @throws IllegalArgumentException if the file doesn't exist, or if a line has another number of parts
    public static List<String[]> parts(String file, int size) {
        return lines(file).stream().map(line -> {
            String[] parts = line.split(",\\s*");
            if (parts.length != size) {
                throw new IllegalArgumentException("Not " + size + " parts in " + file + ": " + line);
            }
            return parts;
        }).toList();
    }

    /// The outline in a few lines of a file, in the way of [GeoPolygon#fromResource]: after "part", a new piece of land starts, and
    /// after "hole" a hole in it. Every other line is a place, with its latitude and its longitude.
    public static GeoPolygon outline(List<String> lines) {
        List<GeoPolygon.Ring> rings = new ArrayList<>();
        int start = 0;
        for (int i = 1; i <= lines.size(); i++) {
            if (i == lines.size() || lines.get(i).equals("part") || lines.get(i).equals("hole")) {
                List<GeoPlace> places = lines.subList(start + 1, i).stream().map(line -> {
                    String[] parts = line.split(",");
                    return new GeoPlace(Double.parseDouble(parts[0]), Double.parseDouble(parts[1]));
                }).toList();
                rings.add(new GeoPolygon.Ring(places, lines.get(start).equals("hole")));
                start = i;
            }
        }
        return new GeoPolygon(rings);
    }
}
