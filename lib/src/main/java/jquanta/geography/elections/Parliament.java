package jquanta.geography.elections;

import jquanta.common.maps.GeoPlace;
import jquanta.geography.Resources;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/// The parliament of a country, and how it is chosen. If there are two houses, it is the lower house.
///
/// @param country such as "Netherlands"
/// @param middle  a place in the middle of the country
/// @param people  how many people live there, also those who don't vote
/// @param system  the family of its electoral system
/// @param year    the year of the election with this system
public record Parliament(String country, GeoPlace middle, int people, ElectoralSystem system, int year) {

    /// Makes a parliament.
    ///
    /// @throws IllegalArgumentException if nobody lives there
    public Parliament {
        if (people <= 0) {
            throw new IllegalArgumentException("Nobody lives in " + country + ".");
        }
    }

    /// Reads all parliaments from two files in the folder src/main/resources of your project. In both of them, a country has the
    /// same code. Lines that start with # are skipped.
    ///
    /// @param middles a file with for every country its code, its name, the latitude and the longitude of its middle, and its people
    /// @param systems a file with for every country its code, the name of an [ElectoralSystem], and the year of the election
    /// @throws IllegalArgumentException if a file doesn't exist, or if a country is in only one of the two files
    public static List<Parliament> fromResources(String middles, String systems) {
        Map<String, String[]> chosen = new HashMap<>();
        Resources.parts(systems, 3).forEach(parts -> chosen.put(parts[0], parts));
        List<Parliament> result = new ArrayList<>();
        for (String[] parts : Resources.parts(middles, 5)) {
            String[] own = chosen.remove(parts[0]);
            if (own == null) {
                throw new IllegalArgumentException(parts[1] + " has no electoral system in " + systems);
            }
            result.add(new Parliament(parts[1], new GeoPlace(Double.parseDouble(parts[2]), Double.parseDouble(parts[3])),
                    Integer.parseInt(parts[4]), ElectoralSystem.valueOf(own[1]), Integer.parseInt(own[2])));
        }
        if (!chosen.isEmpty()) {
            throw new IllegalArgumentException("These countries have an electoral system, but no place: " + chosen.keySet());
        }
        return result;
    }
}
