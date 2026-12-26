package jquanta.geography.services;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/// Reads files with parts between commas.
class Resources {

    private Resources() {
    }

    /// The parts of every line, without the lines that start with #.
    ///
    /// @param size how many parts every line should have
    static List<String[]> lines(String file, int size) {
        try (InputStream stream = Resources.class.getResourceAsStream(file)) {
            if (stream == null) {
                throw new IllegalArgumentException("There is no file " + file + " in src/main/resources.");
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8).lines().map(String::strip)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#")).map(line -> {
                        String[] parts = line.split(",\\s*");
                        if (parts.length != size) {
                            throw new IllegalArgumentException("Not " + size + " parts in " + file + ": " + line);
                        }
                        return parts;
                    }).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
