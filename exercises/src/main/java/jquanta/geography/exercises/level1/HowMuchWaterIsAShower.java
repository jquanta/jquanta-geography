package jquanta.geography.exercises.level1;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.Area;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Volume;

/**
 * Exercise: how much water is a shower, on a schoolyard and on a whole valley?
 *
 * The assignment is in exercises/docs/level-1/4_how_much_water_is_a_shower. Every method below
 * that says TODO is yours to finish.
 */
public class HowMuchWaterIsAShower {

    static final Volume BATHTUB = new Volume(150, Volume.Unit.L);
    static final Volume SWIMMING_POOL = new Volume(2500, Volume.Unit.m3);

    /** A schoolyard of 50 by 40 meters. */
    static final Area SCHOOLYARD = new Area(50 * 40, Area.Unit.m2);
    /** All land from which the rain runs to the Vesdre, a river in the east of Belgium. */
    static final Area VALLEY = new Area(696, Area.Unit.km2);

    /** What comes by in the Meuse at Maastricht in one second, at the top of the flood of 2021. */
    static final Volume MEUSE_IN_ONE_SECOND = new Volume(3310, Volume.Unit.m3);

    public static void main(String[] args) {
        System.out.println("The schoolyard: " + SCHOOLYARD.format(Area.Unit.m2));

        // Your program starts here
    }

    static Length millimeters(double millimeters) {
        return new Length(millimeters, Length.Unit.mm);
    }

    /** Step 1: the water of this much rain on this much land. */
    static Volume water(Area land, Length rain) {
        return null; // TODO
    }

    /** Step 2: how many times something fits in this water, such as a bathtub. */
    static double howMany(Volume water, Volume one) {
        return 0; // TODO
    }

    /** Step 3: how long the Meuse at its top needs to carry this water away. */
    static Duration timeInTheMeuse(Volume water) {
        return null; // TODO
    }

    /** Step 2: the bathtubs on the schoolyard, for every millimeter of rain. It works when your methods are ready. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How much water falls on the schoolyard?");
        chart.setXAxis("Rain (mm)");
        chart.setYAxis("Bathtubs");
        for (int rain = 0; rain <= 50; rain++) {
            chart.addPoint("Schoolyard", rain, howMany(water(SCHOOLYARD, millimeters(rain)), BATHTUB));
        }
        return chart;
    }
}
