package jquanta.geography.water;

import jquanta.common.maps.DutchGrid;
import jquanta.common.maps.GeoGrid;
import jquanta.common.maps.GeoPlace;
import org.djunits.quantity.Area;
import org.djunits.quantity.Length;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;

/// The height of the land in squares of 500 by 500 meters, with the people who live there, and the water around it.
///
/// ```
/// ElevationGrid country = ElevationGrid.fromResources(new DutchGrid(10_000, 618_500), "/data/.../heights.txt",
///         "/data/.../people.txt");
/// for (Square square : country.land()) {
///     Length height = country.height(square);
/// }
/// ```
///
/// A height is the average of a whole square. So a dike, which is much narrower, is not in it.
public final class ElevationGrid {

    /// The side of a square: 500 meters.
    public static final Length SIDE = new Length(500, Length.Unit.m);

    private static final int WATER = Integer.MIN_VALUE;
    private static final int ABROAD = Integer.MAX_VALUE;
    private static final int[][] STEPS = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}};

    /// One square.
    ///
    /// @param row    0 is the north row
    /// @param column 0 is the west column
    public record Square(int row, int column) {
    }

    private final DutchGrid northWest;
    /// In decimeters, or WATER, or ABROAD.
    private final int[][] heights;
    private final int[][] people;
    private final List<Square> land = new ArrayList<>();

    private ElevationGrid(DutchGrid northWest, int[][] heights, int[][] people) {
        this.northWest = northWest;
        this.heights = heights;
        this.people = people;
        if (heights.length == 0 || heights.length != people.length) {
            throw new IllegalArgumentException("There are " + heights.length + " rows with heights, and " + people.length
                    + " with people.");
        }
        for (int row = 0; row < heights.length; row++) {
            if (heights[row].length != people[row].length || heights[row].length != heights[0].length) {
                throw new IllegalArgumentException("The rows with the heights and the rows with the people are not equally long.");
            }
            for (int column = 0; column < heights[row].length; column++) {
                if (heights[row][column] != WATER && heights[row][column] != ABROAD) {
                    land.add(new Square(row, column));
                }
            }
        }
    }

    /// Reads the squares from two files in the folder src/main/resources of your project. Lines that start with # are skipped.
    /// Every other line is a row, from north to south, with its squares from west to east.
    ///
    /// @param northWest the corner in the northwest of the first square
    /// @param heights   a file with the height of every square in decimeters. `w120` is 120 squares of water, and `x53` is 53
    ///                  squares in another country
    /// @param people    a file with the number of people in every square. `n120` is 120 squares that are not land
    /// @throws IllegalArgumentException if a file doesn't exist, or if the rows are not equally long
    public static ElevationGrid fromResources(DutchGrid northWest, String heights, String people) {
        return new ElevationGrid(northWest, rows(heights), rows(people));
    }

    private static int[][] rows(String file) {
        try (InputStream stream = ElevationGrid.class.getResourceAsStream(file)) {
            if (stream == null) {
                throw new IllegalArgumentException("There is no file " + file + " in src/main/resources.");
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8).lines().map(String::strip)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#")).map(ElevationGrid::row).toArray(int[][]::new);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static int[] row(String line) {
        return Arrays.stream(line.split(" ")).flatMapToInt(word -> switch (word.charAt(0)) {
            case 'w' -> same(word, WATER);
            case 'x' -> same(word, ABROAD);
            case 'n' -> same(word, 0);
            default -> IntStream.of(Integer.parseInt(word));
        }).toArray();
    }

    private static IntStream same(String word, int value) {
        return IntStream.generate(() -> value).limit(Integer.parseInt(word.substring(1)));
    }

    /// All squares of land.
    public List<Square> land() {
        return Collections.unmodifiableList(land);
    }

    /// Whether this is a square of land in this country.
    public boolean isLand(Square square) {
        return isInside(square) && heights[square.row()][square.column()] != WATER
                && heights[square.row()][square.column()] != ABROAD;
    }

    /// Whether this is a square of water: the sea, or a wide river or lake.
    public boolean isWater(Square square) {
        return isInside(square) && heights[square.row()][square.column()] == WATER;
    }

    /// How high the land is, on average, above the Dutch zero for heights (NAP). That is about the height of the sea.
    ///
    /// @throws IllegalArgumentException if this is not land
    public Length height(Square square) {
        if (!isLand(square)) {
            throw new IllegalArgumentException("There is no land in " + square + ".");
        }
        return new Length(heights[square.row()][square.column()] / 10.0, Length.Unit.m);
    }

    /// The squares to the north, the east, the south and the west, without the ones in another country.
    public List<Square> neighbors(Square square) {
        List<Square> result = new ArrayList<>(4);
        for (int[] step : STEPS) {
            Square next = new Square(square.row() + step[0], square.column() + step[1]);
            if (isInside(next) && heights[next.row()][next.column()] != ABROAD) {
                result.add(next);
            }
        }
        return result;
    }

    /// A square in the open sea: the one in the corner in the northwest.
    ///
    /// @throws IllegalStateException if there is no water in that corner
    public Square openSea() {
        Square corner = new Square(0, 0);
        if (!isWater(corner)) {
            throw new IllegalStateException("There is no sea in the northwest.");
        }
        return corner;
    }

    /// The square with this place in it.
    ///
    /// @throws IllegalArgumentException if the place is outside all squares
    public Square squareAt(GeoPlace place) {
        DutchGrid point = DutchGrid.of(place);
        Square square = new Square((int) Math.floor((northWest.y() - point.y()) / SIDE.si),
                (int) Math.floor((point.x() - northWest.x()) / SIDE.si));
        if (!isInside(square)) {
            throw new IllegalArgumentException(place + " is not on this map.");
        }
        return square;
    }

    /// How much land there is in these squares. A square of water doesn't count.
    public Area area(Collection<Square> squares) {
        return new Area(squares.stream().filter(this::isLand).count() * SIDE.si * SIDE.si, Area.Unit.m2);
    }

    /// How many people live in these squares.
    public int people(Collection<Square> squares) {
        return squares.stream().filter(this::isInside).mapToInt(square -> people[square.row()][square.column()]).sum();
    }

    /// A grid for on the map, with one value for every square of land.
    ///
    /// @param value the value of a square, or Double.NaN for no color
    public GeoGrid grid(ToDoubleFunction<Square> value) {
        double[][] values = new double[heights.length][heights[0].length];
        for (double[] row : values) {
            Arrays.fill(row, Double.NaN);
        }
        for (Square square : land) {
            values[square.row()][square.column()] = value.applyAsDouble(square);
        }
        return GeoGrid.ofDutchGrid(new DutchGrid(northWest.x(), northWest.y() - heights.length * SIDE.si), SIDE, values);
    }

    private boolean isInside(Square square) {
        return square.row() >= 0 && square.row() < heights.length && square.column() >= 0
                && square.column() < heights[square.row()].length;
    }
}
