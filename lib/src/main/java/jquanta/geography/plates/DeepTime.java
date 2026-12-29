package jquanta.geography.plates;

import org.djunits.quantity.Duration;

/// Time in millions of years, for things that go so slowly that nobody sees them move.
public final class DeepTime {

    /// One million years. A year has 365.25 days on average.
    public static final Duration MILLION_YEARS = new Duration(365.25e6, Duration.Unit.day);

    private DeepTime() {
    }

    /// This many million years. For the past, give a number below zero.
    public static Duration millionYears(double number) {
        return MILLION_YEARS.scaleBy(number);
    }

    /// How many million years this is.
    public static double inMillionYears(Duration time) {
        return time.si() / MILLION_YEARS.si();
    }
}
