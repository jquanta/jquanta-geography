package jquanta.geography.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.ColorScale;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.SimpleMap;
import jquanta.geography.Resources;
import jquanta.geography.water.Watershed;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;

/** Solution of the exercise in exercises/docs/level-3/2_rain_to_maastricht/rain_to_maastricht.md. */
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

    /** Which part of its water does a bucket lose every hour? */
    static final double HOLE = 0.03;

    static final GeoPlace MAASTRICHT = new GeoPlace(50.8303, 5.6973);
    static final GeoPlace LIEGE = new GeoPlace(50.6326, 5.5797);
    static final GeoPlace CHOOZ = new GeoPlace(50.0923, 4.8066);

    public static void main(String[] args) {
        // Step 1
        rainMap().show();
        rainAndRiver().show();
        double[] rain = rain(BASINS);
        System.out.println("Heaviest rain: " + clock(top(rain)));
        System.out.println("Top of the river: " + clock(top(MEASURED)) + ", " + flow(MEASURED[top(MEASURED)]));
        for (Watershed basin : BASINS) {
            System.out.printf("%s: %.0f mm, heaviest hour %s%n", basin.name(), basin.totalRain().getInUnit(Length.Unit.mm),
                    clock(top(rain(List.of(basin)))));
        }

        // Step 2
        System.out.printf("%.2f km3 of rain, %.2f km3 in the river, and %.2f of it from France%n", cubicKilometersOfRain(),
                cubicKilometers(MEASURED), cubicKilometers(FRANCE));
        System.out.printf("This part of the rain came to Maastricht: %.2f%n", partInRiver());

        // Step 3
        double[] shower = new double[HOURS];
        shower[0] = 100;
        for (double hole : List.of(0.01, 0.03, 0.1)) {
            double[] out = bucket(shower, hole);
            System.out.printf("Hole %.2f: %.1f mm in the first hour, and %.1f after a day%n", hole, out[0], out[24]);
        }
        bucketChart(HOLE).show();

        // Step 4
        for (double hole : List.of(0.01, 0.02, 0.03, 0.05, 0.1)) {
            print("Hole " + hole, river(BASINS, hole));
        }
        compare("Our river", river(BASINS, HOLE)).show();

        // Step 5
        for (int hours : List.of(0, 6, 12, 18, 24)) {
            print("The east " + hours + " hours later", river(eastLater(hours), HOLE));
        }
        compare("The east 18 hours later", river(eastLater(18), HOLE)).show();

        // Step 6
        for (int hour : List.of(36, 44, 56, 62, 68)) {
            print("What we know on " + clock(hour), river(until(hour), HOLE));
        }
        for (double limit : List.of(2000.0, 2500.0, 3000.0)) {
            System.out.println(flow(limit) + ": we know it on " + clock(knownAt(limit)) + ", and it is there on "
                    + clock(firstAbove(MEASURED, limit)));
        }

        // Step 7
        for (double limit : List.of(3000.0, 2500.0, 2000.0)) {
            System.out.printf("Room for everything above %.0f m3/s: %.0f million m3%n", limit, millionsAbove(MEASURED, limit));
        }

        // Extra challenges
        double[] all = river(BASINS, HOLE);
        for (Watershed basin : BASINS) {
            double[] own = atMaastricht(basin, HOLE);
            System.out.printf("%s: %.0f m3/s at the top of the Meuse, its own top %.0f%n", basin.name(), own[top(all)],
                    highest(own));
        }
        System.out.printf("France: %.0f m3/s at the top of the Meuse%n", FRANCE[top(all)]);
        System.out.printf("The top with more forest, %.0f, and with more streets, %.0f%n", highest(river(BASINS, 0.02)),
                highest(river(BASINS, 0.05)));
        print("With 10% more water from Belgium", moreFromBelgium(all, 1.1));
        double[] sponge = withSponge(20, 0.025);
        print("With a sponge of 20 mm", sponge);
        System.out.println("On " + clock(36) + ": " + flow(all[36]) + ", with a sponge " + flow(sponge[36]) + ", and measured "
                + flow(MEASURED[36]));
    }

    /** Step 1: the rain in every hour, in millimeters, on average on the land of all these rivers. A large basin counts more. */
    static double[] rain(List<Watershed> basins) {
        double[] rain = new double[HOURS];
        double land = 0;
        for (Watershed basin : basins) {
            for (int hour = 0; hour < HOURS; hour++) {
                rain[hour] += basin.rain(hour).getInUnit(Length.Unit.mm) * basin.area().si;
            }
            land += basin.area().si;
        }
        for (int hour = 0; hour < HOURS; hour++) {
            rain[hour] /= land;
        }
        return rain;
    }

    /** Step 1: the hour with the highest number. */
    static int top(double[] numbers) {
        int top = 0;
        for (int hour = 1; hour < numbers.length; hour++) {
            if (numbers[hour] > numbers[top]) {
                top = hour;
            }
        }
        return top;
    }

    /** Step 2: all water that flowed by, in cubic kilometers. */
    static double cubicKilometers(double[] flow) {
        double cubicMeters = 0;
        for (double perSecond : flow) {
            cubicMeters += perSecond * 3600;
        }
        return cubicMeters / 1e9;
    }

    /** Step 2: all rain that fell on the land of the rivers, in cubic kilometers. */
    static double cubicKilometersOfRain() {
        double sum = 0;
        for (Watershed basin : BASINS) {
            sum += basin.area().multiply(basin.totalRain()).getInUnit(Volume.Unit.km3);
        }
        return sum;
    }

    /** Step 2: which part of the rain came to Maastricht, from 0 to 1? The water from France isn't our rain. */
    static double partInRiver() {
        return (cubicKilometers(MEASURED) - cubicKilometers(FRANCE)) / cubicKilometersOfRain();
    }

    /** Step 3: water goes in a bucket. In every hour, a part of what is in it runs out through the hole. */
    static double[] bucket(double[] in, double hole) {
        double[] out = new double[in.length];
        double water = 0;
        for (int hour = 0; hour < in.length; hour++) {
            water += in[hour];
            out[hour] = water * hole;
            water -= out[hour];
        }
        return out;
    }

    /** Step 4: the water of one river when it comes by in Maastricht, in cubic meters per second. */
    static double[] atMaastricht(Watershed basin, double hole) {
        double part = partInRiver();
        double[] in = new double[HOURS];
        for (int hour = 0; hour < HOURS; hour++) {
            in[hour] = basin.rain(hour).getInUnit(Length.Unit.mm) * part;
        }
        double[] out = bucket(in, hole);
        int travel = (int) basin.travelTime().getInUnit(Duration.Unit.h);
        double[] flow = new double[HOURS];
        for (int hour = travel; hour < HOURS; hour++) {
            Volume water = basin.area().multiply(new Length(out[hour - travel], Length.Unit.mm));
            flow[hour] = water.divide(new Duration(1, Duration.Unit.h)).si;
        }
        return flow;
    }

    /** Step 4: the whole Meuse at Maastricht, with the water from France. */
    static double[] river(List<Watershed> basins, double hole) {
        double[] sum = FRANCE.clone();
        for (Watershed basin : basins) {
            double[] flow = atMaastricht(basin, hole);
            for (int hour = 0; hour < HOURS; hour++) {
                sum[hour] += flow[hour];
            }
        }
        return sum;
    }

    /** Step 5: the same storm, but in the east it rains a number of hours later. */
    static List<Watershed> eastLater(int hours) {
        List<Watershed> basins = new ArrayList<>();
        for (Watershed basin : BASINS) {
            basins.add(EAST.contains(basin.name()) ? basin.later(hours) : basin);
        }
        return basins;
    }

    /** Step 6: only the rain that has fallen before this hour. */
    static List<Watershed> until(int hour) {
        List<Watershed> basins = new ArrayList<>();
        for (Watershed basin : BASINS) {
            basins.add(basin.until(hour));
        }
        return basins;
    }

    /** Step 6: the first hour with more than this. If there is none, -1. */
    static int firstAbove(double[] flow, double limit) {
        for (int hour = 0; hour < HOURS; hour++) {
            if (flow[hour] > limit) {
                return hour;
            }
        }
        return -1;
    }

    /** Step 6: when do we know that the river will go over this limit, if we only know the rain so far? If never, -1. */
    static int knownAt(double limit) {
        for (int hour = 0; hour < HOURS; hour++) {
            if (highest(river(until(hour), HOLE)) > limit) {
                return hour;
            }
        }
        return -1;
    }

    /** Step 7: how much water comes by above this limit, in millions of cubic meters? */
    static double millionsAbove(double[] flow, double limit) {
        double cubicMeters = 0;
        for (double perSecond : flow) {
            cubicMeters += Math.max(0, perSecond - limit) * 3600;
        }
        return cubicMeters / 1e6;
    }

    /** Extra challenge: more water from Belgium, and the same from France. */
    static double[] moreFromBelgium(double[] river, double times) {
        double[] more = new double[HOURS];
        for (int hour = 0; hour < HOURS; hour++) {
            more[hour] = FRANCE[hour] + (river[hour] - FRANCE[hour]) * times;
        }
        return more;
    }

    /** Extra challenge: the first millimeters stay in the ground. Then a larger part of the other rain comes to the river. */
    static double[] withSponge(double millimeters, double hole) {
        List<Watershed> basins = new ArrayList<>();
        double left = 0;
        for (Watershed basin : BASINS) {
            double sponge = millimeters;
            List<Length> rain = new ArrayList<>();
            for (Length length : basin.rain()) {
                double drunk = Math.min(sponge, length.getInUnit(Length.Unit.mm));
                sponge -= drunk;
                rain.add(new Length(length.getInUnit(Length.Unit.mm) - drunk, Length.Unit.mm));
            }
            Watershed wet = new Watershed(basin.name(), basin.area(), basin.travelTime(), basin.outline(), rain);
            basins.add(wet);
            left += wet.area().multiply(wet.totalRain()).getInUnit(Volume.Unit.km3);
        }
        return moreFromBelgium(river(basins, hole), cubicKilometersOfRain() / left);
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
