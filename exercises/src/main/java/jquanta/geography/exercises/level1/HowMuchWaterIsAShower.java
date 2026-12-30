package jquanta.geography.exercises.level1;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.Area;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Volume;

/** Solution of the exercise in exercises/docs/level-1/4_how_much_water_is_a_shower/how_much_water_is_a_shower.md. */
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
        // Step 1
        System.out.printf("1 mm on 1 square meter: %.0f liter%n",
                water(new Area(1, Area.Unit.m2), millimeters(1)).getInUnit(Volume.Unit.L));

        // Step 2
        Volume shower = water(SCHOOLYARD, millimeters(20));
        System.out.printf("On the schoolyard: %.0f cubic meters, or %.0f bathtubs%n", shower.si, howMany(shower, BATHTUB));
        chart().show();

        // Step 3
        Volume storm = water(VALLEY, millimeters(194));
        System.out.printf("On the valley: %.0f million cubic meters, or %.0f swimming pools%n", storm.si / 1e6,
                howMany(storm, SWIMMING_POOL));
        System.out.printf("The Meuse needs %.1f hours for it%n", timeInTheMeuse(storm).getInUnit(Duration.Unit.h));

        // Extra challenges
        System.out.printf("A roof of 60 square meters in a year: %.0f bathtubs%n",
                howMany(water(new Area(60, Area.Unit.m2), millimeters(800)), BATHTUB));
        Volume own = water(rectangle(60, 45, new Length(0.7, Length.Unit.m)), millimeters(20));
        System.out.printf("A schoolyard of 60 by 45 steps: %.0f cubic meters, or %.0f bathtubs%n", own.si, howMany(own, BATHTUB));
    }

    static Length millimeters(double millimeters) {
        return new Length(millimeters, Length.Unit.mm);
    }

    /** Extra: a schoolyard that you measured with steps. */
    static Area rectangle(int stepsLong, int stepsWide, Length step) {
        return step.scaleBy(stepsLong).multiply(step.scaleBy(stepsWide));
    }

    /** Step 1: the water of this much rain on this much land. */
    static Volume water(Area land, Length rain) {
        return land.multiply(rain);
    }

    /** Step 2: how many times something fits in this water, such as a bathtub. */
    static double howMany(Volume water, Volume one) {
        return water.divide(one).si;
    }

    /** Step 3: how long the Meuse at its top needs to carry this water away. */
    static Duration timeInTheMeuse(Volume water) {
        return new Duration(howMany(water, MEUSE_IN_ONE_SECOND), Duration.Unit.s);
    }

    /** The bathtubs on the schoolyard, for every millimeter of rain. */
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
