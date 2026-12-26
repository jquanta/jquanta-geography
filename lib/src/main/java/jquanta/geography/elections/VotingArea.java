package jquanta.geography.elections;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import org.djunits.quantity.Area;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// A part of a country that counts its votes together, such as a county in the United States or a town in the Netherlands.
///
/// ```
/// for (VotingArea area : VotingArea.fromResources("/data/usa/.../counties.csv", "/data/usa/.../votes_2024.csv")) {
///     area.name();
///     area.votes("Kamala Harris");
/// }
/// ```
///
/// @param name    such as "Orange County"
/// @param state   the larger part of the country around it, such as "California"
/// @param land    how much land it has, without lakes and the sea
/// @param outline where it is. It can be rough, so don't measure the land with it
/// @param votes   the number of votes for every candidate or party
public record VotingArea(String name, String state, Area land, GeoPolygon outline, Map<String, Integer> votes) {

    /// Makes an area. Later changes to your map of votes don't change it.
    ///
    /// @throws IllegalArgumentException if there are no candidates, or if a number of votes is less than 0
    public VotingArea {
        votes = Collections.unmodifiableMap(new LinkedHashMap<>(votes));
        if (votes.isEmpty()) {
            throw new IllegalArgumentException(name + " has no candidates.");
        }
        for (Map.Entry<String, Integer> candidate : votes.entrySet()) {
            if (candidate.getValue() < 0) {
                throw new IllegalArgumentException(candidate.getKey() + " can't have " + candidate.getValue() + " votes in " + name + ".");
            }
        }
    }

    /// Reads all areas of a country from two files in the folder src/main/resources of your project. In both of them, an area
    /// has the same number. Lines that start with # are skipped.
    ///
    /// @param areas a file with for every area a line with "area", its number, its name, its state and its land in square
    ///              kilometers. After that comes its outline, in the way of [GeoPolygon#fromResource]
    /// @param votes a file with the names of the candidates on the first line, and after that for every area a line with its
    ///              number and its votes
    /// @throws IllegalArgumentException if a file doesn't exist, or if an area is in only one of the two files
    public static List<VotingArea> fromResources(String areas, String votes) {
        Map<String, Map<String, Integer>> allVotes = readVotes(votes);
        List<VotingArea> result = new ArrayList<>();
        List<String> lines = lines(areas);
        int start = 0;
        while (start < lines.size()) {
            String[] parts = lines.get(start).split(",\\s*");
            if (!parts[0].startsWith("area ") || parts.length != 4) {
                throw new IllegalArgumentException("This is not the start of an area in " + areas + ": " + lines.get(start));
            }
            int end = start + 1;
            while (end < lines.size() && !lines.get(end).startsWith("area ")) {
                end++;
            }
            String number = parts[0].substring("area ".length());
            Map<String, Integer> own = allVotes.remove(number);
            if (own == null) {
                throw new IllegalArgumentException(parts[1] + ", number " + number + ", has no votes in " + votes);
            }
            result.add(new VotingArea(parts[1], parts[2], new Area(Double.parseDouble(parts[3]), Area.Unit.km2),
                    new GeoPolygon(rings(lines.subList(start + 1, end))), own));
            start = end;
        }
        if (!allVotes.isEmpty()) {
            throw new IllegalArgumentException("These numbers have votes, but no outline: " + allVotes.keySet());
        }
        return result;
    }

    private static Map<String, Map<String, Integer>> readVotes(String file) {
        List<String> lines = lines(file);
        String[] names = lines.getFirst().split(",\\s*");
        Map<String, Map<String, Integer>> result = new HashMap<>();
        for (String line : lines.subList(1, lines.size())) {
            String[] parts = line.split(",\\s*");
            if (parts.length != names.length) {
                throw new IllegalArgumentException("Not " + names.length + " parts in " + file + ": " + line);
            }
            Map<String, Integer> votes = new LinkedHashMap<>();
            for (int i = 1; i < names.length; i++) {
                votes.put(names[i], Integer.parseInt(parts[i]));
            }
            result.put(parts[0], votes);
        }
        return result;
    }

    private static List<GeoPolygon.Ring> rings(List<String> lines) {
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
        return rings;
    }

    private static List<String> lines(String file) {
        try (InputStream stream = VotingArea.class.getResourceAsStream(file)) {
            if (stream == null) {
                throw new IllegalArgumentException("There is no file " + file + " in src/main/resources.");
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8).lines().map(String::strip)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#")).toList();
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /// The votes for this candidate or party.
    ///
    /// @throws IllegalArgumentException if nobody has this name
    public int votes(String candidate) {
        Integer number = votes.get(candidate);
        if (number == null) {
            throw new IllegalArgumentException("Nobody has the name " + candidate + ". There are: " + String.join(", ", votes.keySet()));
        }
        return number;
    }

    /// All votes together.
    public int totalVotes() {
        return votes.values().stream().mapToInt(Integer::intValue).sum();
    }

    /// The middle: on this place, a map of this area with the same thickness everywhere would be in balance. For an area with a
    /// strange shape, it can be outside of it.
    public GeoPlace middle() {
        double[] sum = new double[3];
        for (GeoPolygon.Ring ring : outline.rings()) {
            double[] own = new double[3];
            List<GeoPlace> places = ring.places();
            for (int i = 0; i < places.size(); i++) {
                addSide(own, vector(places.get(i)), vector(places.get((i + 1) % places.size())));
            }
            // A ring can go with the clock or against it. The middle is always on the side of the ring itself
            double[] first = vector(places.getFirst());
            boolean turned = own[0] * first[0] + own[1] * first[1] + own[2] * first[2] < 0;
            for (int i = 0; i < 3; i++) {
                sum[i] += turned == ring.hole() ? own[i] : -own[i];
            }
        }
        return new GeoPlace(Math.toDegrees(Math.atan2(sum[2], Math.hypot(sum[0], sum[1]))), Math.toDegrees(Math.atan2(sum[1], sum[0])));
    }

    /// On a ball with radius 1, the average of all places in an area comes from its sides: for each side its length, times the
    /// direction that makes a right angle with it.
    private static void addSide(double[] sum, double[] from, double[] to) {
        double[] across = {from[1] * to[2] - from[2] * to[1], from[2] * to[0] - from[0] * to[2], from[0] * to[1] - from[1] * to[0]};
        double sine = Math.hypot(Math.hypot(across[0], across[1]), across[2]);
        if (sine == 0) {
            return;
        }
        double length = Math.atan2(sine, from[0] * to[0] + from[1] * to[1] + from[2] * to[2]);
        for (int i = 0; i < 3; i++) {
            sum[i] += across[i] / sine * length;
        }
    }

    private static double[] vector(GeoPlace place) {
        double latitude = Math.toRadians(place.latitude());
        double longitude = Math.toRadians(place.longitude());
        return new double[] {Math.cos(latitude) * Math.cos(longitude), Math.cos(latitude) * Math.sin(longitude), Math.sin(latitude)};
    }
}
