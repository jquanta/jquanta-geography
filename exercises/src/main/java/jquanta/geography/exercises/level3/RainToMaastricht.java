package jquanta.geography.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.ColorScale;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.SimpleMap;
import jquanta.geography.Resources;
import jquanta.geography.water.Watershed;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Exercise: When does the rain from the Ardennes reach Maastricht?
 *
 * The assignment is in exercises/docs/level-3/2_rain_to_maastricht/rain_to_maastricht.md. Every method below that says TODO
 * is yours to finish.
 */
public class RainToMaastricht {

    /** Nine days, from 13 to 21 July 2021. Hour 0 starts on 13 July at 0:00, on the clocks in Maastricht. */
    static final int HOURS = 9 * 24;

    static final List<Watershed> BASINS = Watershed.fromResources("/data/belgium/spw/meuse_basins.csv",
            "/data/belgium/rmi/meuse_rain_july_2021.csv", HOURS);
    /** The rivers in the east. They come together in Liège. */
    static final List<String> EAST = List.of("Vesdre", "Amblève", "Ourthe");

    /** What really flowed by in Maastricht, in cubic meters per second. */
    static final double[] MEASURED = measured();
    /** The part of it that came from France. */
    static final double[] FRANCE = fromFrance();

    /** Which part of its water does a bucket lose every hour? This is only a first guess: find a better one in step 4. */
    static final double HOLE = 0.1;

    static final GeoPlace MAASTRICHT = new GeoPlace(50.8303, 5.6973);
    static final GeoPlace LIEGE = new GeoPlace(50.6326, 5.5797);
    static final GeoPlace CHOOZ = new GeoPlace(50.0923, 4.8066);

    public static void main(String[] args) {
        rainMap().show();

        // Your program starts here
    }

    /** Step 1: the rain in every hour, in millimeters, on average on the land of all these rivers. A large basin counts more. */
    static double[] rain(List<Watershed> basins) {
        // TODO
        return null;
    }

    /** Step 1: the hour with the highest number. */
    static int top(double[] numbers) {
        // TODO
        return 0;
    }

    /** Step 2: all water that flowed by, in cubic kilometers. */
    static double cubicKilometers(double[] flow) {
        // TODO
        return 0;
    }

    /** Step 2: all rain that fell on the land of the rivers, in cubic kilometers. */
    static double cubicKilometersOfRain() {
        // TODO
        return 0;
    }

    /** Step 2: which part of the rain came to Maastricht, from 0 to 1? The water from France isn't our rain. */
    static double partInRiver() {
        // TODO
        return 0;
    }

    /** Step 3: water goes in a bucket. In every hour, a part of what is in it runs out through the hole. */
    static double[] bucket(double[] in, double hole) {
        // TODO
        return null;
    }

    /** Step 4: the water of one river when it comes by in Maastricht, in cubic meters per second. */
    static double[] atMaastricht(Watershed basin, double hole) {
        // TODO
        return null;
    }

    /** Step 4: the whole Meuse at Maastricht, with the water from France. */
    static double[] river(List<Watershed> basins, double hole) {
        // TODO
        return null;
    }

    /** Step 5: the same storm, but in the east it rains a number of hours later. */
    static List<Watershed> eastLater(int hours) {
        // TODO
        return null;
    }

    /** Step 6: only the rain that has fallen before this hour. */
    static List<Watershed> until(int hour) {
        // TODO
        return null;
    }

    /** Step 6: the first hour with more than this. If there is none, -1. */
    static int firstAbove(double[] flow, double limit) {
        // TODO
        return 0;
    }

    /** Step 6: when do we know that the river will go over this limit, if we only know the rain so far? If never, -1. */
    static int knownAt(double limit) {
        // TODO
        return 0;
    }

    /** Step 7: how much water comes by above this limit, in millions of cubic meters? */
    static double millionsAbove(double[] flow, double limit) {
        // TODO
        return 0;
    }

    /** The highest number itself. This one is ready, as soon as your top works. */
    static double highest(double[] numbers) {
        return numbers[top(numbers)];
    }

    /** The measurements at Maastricht. */
    private static double[] measured() {
        double[] flow = new double[HOURS];
        for (String[] parts : Resources.parts("/data/netherlands/rijkswaterstaat/meuse_maastricht_july_2021.csv", 2)) {
            flow[Integer.parseInt(parts[0])] = Double.parseDouble(parts[1]);
        }
        return flow;
    }

    /**
     * The water that came over the French border, 16 hours later in Maastricht. The French numbers are averages of a day. We put
     * each of them in the middle of its day, and draw a straight line from day to day.
     */
    private static double[] fromFrance() {
        List<String[]> days = Resources.parts("/data/france/hubeau/meuse_chooz_july_2021.csv", 2);
        double[] flow = new double[HOURS];
        for (int hour = 0; hour < HOURS; hour++) {
            // The file starts on 12 July
            double day = 1 + (hour - 16 - 12) / 24.0;
            int before = Math.clamp((int) Math.floor(day), 0, days.size() - 2);
            double first = Double.parseDouble(days.get(before)[1]);
            double second = Double.parseDouble(days.get(before + 1)[1]);
            flow[hour] = first + (second - first) * Math.clamp(day - before, 0, 1);
        }
        return flow;
    }

    /** The land around the rivers, with the rain. */
    static SimpleMap rainMap() {
        SimpleMap map = new SimpleMap("The rain of July 2021 around the Meuse");
        ColorScale scale = ColorScale.water(80, 200, "mm");
        for (Watershed basin : BASINS) {
            double rain = basin.totalRain().getInUnit(Length.Unit.mm);
            map.addArea(String.format("%s, %.0f mm, %.0f hours", basin.name(), rain, basin.travelTime().getInUnit(Duration.Unit.h)),
                    basin.outline(), scale.color(rain));
        }
        map.addPlace("Maastricht", MAASTRICHT);
        map.addPlace("Liège", LIEGE);
        map.addPlace("Chooz", CHOOZ);
        map.addSource("Rain: RMI, SPW, HIC and VMM", "https://zenodo.org/records/7739983");
        map.addSource("Basins: SPW", "https://geoservices.wallonie.be/arcgis/rest/services/EAU/BASSINS/MapServer/2");
        return map;
    }

    /** Step 1: the rain and the river in one chart, each as a part of its top. This one is ready, as soon as your rain works. */
    static SimpleChart rainAndRiver() {
        SimpleChart chart = new SimpleChart("Rain and river");
        chart.setXAxis("Days after 13 July 2021, 0:00");
        chart.setYAxis("Percent of the highest hour");
        double[] rain = rain(BASINS);
        for (int hour = 0; hour < HOURS; hour++) {
            chart.addPoint("The rain", hour / 24.0, 100 * rain[hour] / highest(rain));
            chart.addPoint("The Meuse at Maastricht", hour / 24.0, 100 * MEASURED[hour] / highest(MEASURED));
        }
        return chart;
    }

    /** Step 3: what goes in the bucket of the Ourthe, and what comes out. This one is ready, as soon as your bucket works. */
    static SimpleChart bucketChart(double hole) {
        SimpleChart chart = new SimpleChart("The bucket of the Ourthe");
        chart.setXAxis("Days after 13 July 2021, 0:00");
        chart.setYAxis("Millimeters in an hour");
        double[] in = rain(List.of(BASINS.get(2)));
        double[] out = bucket(in, hole);
        for (int hour = 0; hour < HOURS; hour++) {
            chart.addPoint("Rain that goes in", hour / 24.0, in[hour]);
            chart.addPoint("Water that comes out", hour / 24.0, out[hour]);
        }
        return chart;
    }

    /** Step 4: a calculated river, next to the real one. This one is ready for you. */
    static SimpleChart compare(String name, double[] flow) {
        SimpleChart chart = new SimpleChart("The Meuse at Maastricht");
        chart.setXAxis("Days after 13 July 2021, 0:00");
        chart.setYAxis("Cubic meters per second");
        for (int hour = 0; hour < HOURS; hour++) {
            chart.addPoint(name, hour / 24.0, flow[hour]);
            chart.addPoint("Measured", hour / 24.0, MEASURED[hour]);
        }
        return chart;
    }

    /** The top of a river, and when it is there. */
    static void print(String name, double[] flow) {
        System.out.println(name + ": " + flow(highest(flow)) + " on " + clock(top(flow)));
    }

    static String flow(double perSecond) {
        return String.format("%.0f m³/s", perSecond);
    }

    /** The start of an hour on the clock in Maastricht, such as 15 July 23:00. */
    static String clock(int hour) {
        return String.format("%d July %d:00", 13 + hour / 24, hour % 24);
    }
}
