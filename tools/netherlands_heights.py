"""Makes the squares of the whole country for the exercise about the storm: how high the land is, in
exercises/src/main/resources/data/netherlands/ahn/heights.txt, and how many people live there, in
exercises/src/main/resources/data/netherlands/cbs/people.txt.

    python3 tools/netherlands_heights.py

It downloads the height of the ground at places 100 meters apart (AHN, the license is CC0), and the residents and the outlines
of the provinces of Statistics Netherlands (CBS, CC BY 4.0). You need Python 3.9 or newer, and nothing else.
"""
import array
import itertools
import json
import pathlib
import struct
import sys
import zlib

from zeeland import PROVINCES, SIDE, SQUARES, download, parts, residents

WEST, SOUTH, EAST, NORTH = 10_000, 306_500, 280_000, 618_500
HEIGHTS = ("https://service.pdok.nl/rws/ahn/wcs/v1_0?SERVICE=WCS&VERSION=2.0.1&REQUEST=GetCoverage&COVERAGEID=dtm_05m"
           "&FORMAT=image/tiff&SUBSET=x(10000,280000)&SUBSET=y(306500,618500)&SCALESIZE=x(2700),y(3120)",
           "c7f1997600c89d988aadb8af4c44c341005e88ad62626205acd047a695415a85")
FOLDER = pathlib.Path(__file__).parent.parent / "exercises/src/main/resources/data/netherlands"

# A square is land if we know the height of at least 13 of its 25 places, and if half of it is in a Dutch province
PLACES, HALF = 5, 50


def read_tiff(data):
    """The numbers in a TIFF file of this one kind: strips, packed with deflate, with the bytes of a row in another order."""
    start, = struct.unpack("<I", data[4:8])
    count, = struct.unpack("<H", data[start:start + 2])
    tags = {}
    for i in range(count):
        entry = start + 2 + 12 * i
        tag, kind, size = struct.unpack("<HHI", data[entry:entry + 8])
        if kind in (3, 4):
            letter, length = ("H", 2) if kind == 3 else ("I", 4)
            place = entry + 8 if length * size <= 4 else struct.unpack("<I", data[entry + 8:entry + 12])[0]
            tags[tag] = struct.unpack(f"<{size}{letter}", data[place:place + length * size])
    if (tags[259][0], tags[317][0], tags[339][0]) not in ((8, 3, 3), (32946, 3, 3)):
        raise SystemExit("This is another kind of TIFF file.")
    width, rows = tags[256][0], []
    for place, size in zip(tags[273], tags[279]):
        strip = zlib.decompress(data[place:place + size])
        for row in range(0, len(strip), 4 * width):
            # Every byte is the difference with the one before it, and the first bytes of all numbers come first
            summed = bytes(total & 255 for total in itertools.accumulate(strip[row:row + 4 * width]))
            mixed = bytearray(4 * width)
            for k in range(4):
                mixed[k::4] = summed[k * width:(k + 1) * width]
            numbers = array.array("f", bytes(mixed))
            if sys.byteorder == "little":
                numbers.byteswap()
            rows.append(numbers)
    return rows


def averages(rows):
    """The average height in every square, in whole decimeters, if enough of its places have a height."""
    result = {}
    for top in range(0, len(rows), PLACES):
        for left in range(0, len(rows[0]), PLACES):
            # A place without a height, such as water, has a very large number
            known = [height for row in rows[top:top + PLACES] for height in row[left:left + PLACES] if height < 1000]
            if len(known) > PLACES * PLACES / 2:
                corner = (WEST + left * SIDE // PLACES, NORTH - (top // PLACES + 1) * SIDE)
                result[corner] = round(10 * sum(known) / len(known))
    return result


def is_dutch_water(x, y):
    """The land stops the flood that finds Belgium and Germany, but at three places there is water on the border. There we
    draw the border by hand: at the Zwin, in the Western Scheldt, and in the Dollard."""
    return x < 16_000 and y >= 377_500 or x < 75_000 and y >= 372_000 and x > 60_000 \
        or x < 276_500 and y >= 583_000 and (y < 595_000 or x < 264_000)


def find_abroad(land, inside):
    """All squares of Belgium and Germany: what you can reach from the south and the east, around the land."""
    waiting = [(x, SOUTH) for x in range(WEST, EAST, SIDE)] + [(EAST - SIDE, y) for y in range(SOUTH, NORTH, SIDE)]
    abroad = set()
    while waiting:
        x, y = waiting.pop()
        if (x, y) in abroad or not (WEST <= x < EAST and SOUTH <= y < NORTH) or (x, y) in land \
                or inside.get((x, y), 0) >= HALF or is_dutch_water(x, y):
            continue
        abroad.add((x, y))
        waiting += [(x + SIDE, y), (x - SIDE, y), (x, y + SIDE), (x, y - SIDE)]
    return abroad


def write(file, first_lines, square):
    """Writes one line for every row, from north to south. Equal squares of water or abroad become one word, such as w120."""
    lines = ["# " + line for line in first_lines]
    for y in range(NORTH - SIDE, SOUTH - SIDE, -SIDE):
        words = []
        for word, same in itertools.groupby(square(x, y) for x in range(WEST, EAST, SIDE)):
            number = len(list(same))
            words += [word] * number if word[-1].isdigit() else [word + str(number)]
        lines.append(" ".join(words))
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(file.name, file.stat().st_size, "bytes")


def main():
    known = averages(read_tiff(download(HEIGHTS)))
    inside = {}
    for feature in json.loads(download(PROVINCES))["features"]:
        rings = [ring for part in feature["geometry"]["coordinates"] for ring in part]
        for corner, part in parts(rings, (WEST, SOUTH, EAST, NORTH)).items():
            inside[corner] = inside.get(corner, 0) + part
    land = {corner: height for corner, height in known.items() if inside.get(corner, 0) >= HALF}
    abroad = find_abroad(land, inside)
    people = residents(download(SQUARES))

    def height(x, y):
        return str(land[x, y]) if (x, y) in land else "x" if (x, y) in abroad else "w"

    def residents_of(x, y):
        return str(people.get((x, y), 0)) if (x, y) in land else "n"

    layout = ["One line is one row, from north to south, and a row goes from west to east. The first square has its corner in the",
              f"northwest at x = {WEST} and y = {NORTH} in the Dutch grid, in meters."]
    write(FOLDER / "ahn/heights.txt",
          ["The average height of the ground in squares of 500 by 500 meters, in decimeters above NAP, which is about the height",
           "of the sea. Made with the AHN: see SOURCE.md. w120 is 120 squares of water, and x53 is 53 squares in another country."]
          + layout, height)
    write(FOLDER / "cbs/people.txt",
          ["The number of residents on 1 January 2023 in squares of 500 by 500 meters, by Statistics Netherlands (CBS): see",
           "SOURCE.md. n120 is 120 squares that are not land."] + layout, residents_of)
    all_people = sum(people.values())
    print(len(land), "squares of land,", sum(people.get(corner, 0) for corner in land), "of", all_people, "people on them,",
          round(100 * sum(height < 0 for height in land.values()) / len(land), 1), "% below 0")


if __name__ == "__main__":
    main()
