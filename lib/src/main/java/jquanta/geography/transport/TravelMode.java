package jquanta.geography.transport;

/// How somebody goes through a city.
public enum TravelMode {

    ON_FOOT('f'), BIKE('b'), CAR('c');

    /// How a file with streets writes it.
    final char letter;

    TravelMode(char letter) {
        this.letter = letter;
    }
}
