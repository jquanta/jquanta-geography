"""Makes the coastlines of the world, in exercises/src/main/resources/data/world/natural-earth: land.csv, and from the same
coastlines africa.csv, antarctica.csv, greenland.csv and south_america.csv. And the outlines of countries, in the folder
countries.

    python3 tools/natural_earth.py

It downloads three files of Natural Earth, version 5.1.2: the land and the countries of 1:110 million, and the countries of
1:50 million. Natural Earth is in the public domain. You need Python 3.9 or newer, and nothing else.
"""
import hashlib
import json
import pathlib
import urllib.request

ADDRESS = "https://raw.githubusercontent.com/nvkelso/natural-earth-vector/v5.1.2/geojson/"
SHA_256 = {
    "ne_110m_land.geojson": "9e0729ee253ca7d7a5c4ae9395fb1902264c5377c52e224d13dd85010e2835d9",
    "ne_110m_admin_0_countries.geojson": "6866c877d39cba9c357620878839b336d569f8c662d3cfab4cb1dbe2d39c977f",
    "ne_50m_admin_0_countries.geojson": "3e458fc036ad0a66411f2c1e6cac49c5d7bfb81cb1123bc513b22511a2b7fdeb",
}
FOLDER = pathlib.Path(__file__).parent.parent / "exercises/src/main/resources/data/world/natural-earth"

# On this map, Africa and Asia are one piece of land. We cut it along the Suez Canal, between these two places on the coast
NORTH_END = (32.193, 31.26)
SOUTH_END = (32.32, 29.76)

# North and South America are one piece too. We cut it at the border between Panama and Colombia, between these two places
CARIBBEAN_END = (-77.353, 8.67)
PACIFIC_END = (-77.882, 7.224)

# The countries in Europe are small, so they get the outlines of 1:50 million. For the others, 1:110 million is enough.
# We left out countries with a large disagreement about a border: a map would have to choose a side
IN_EUROPE = ["Austria", "Belgium", "Denmark", "Finland", "France", "Germany", "Iceland", "Ireland", "Italy", "Netherlands",
             "Norway", "Poland", "Portugal", "Spain", "Sweden", "Switzerland", "United Kingdom"]
IN_THE_WORLD = ["Algeria", "Australia", "Brazil", "Canada", "Colombia", "Dem. Rep. Congo", "Indonesia", "Kazakhstan",
                "Madagascar", "Mexico", "Mongolia", "New Zealand", "Nigeria", "Peru", "South Africa",
                "United States of America"]
# These two have parts far away, such as French Guiana and Bonaire. We only take the part in Europe
ONLY_THE_PART_IN_EUROPE = ["France", "Netherlands"]
FILE_NAMES = {"Dem. Rep. Congo": "congo_kinshasa", "United States of America": "united_states"}


def is_cut(first, second):
    """A flat map ends at 180 degrees, and at the South Pole. The land doesn't: these lines are not real coasts."""
    return first[1] <= -90 or second[1] <= -90 or (abs(first[0]) == 180 and abs(second[0]) == 180)


def chains(ring):
    """The pieces of real coast in one ring. A ring that isn't cut stays one piece."""
    points = ring[:-1]
    cuts = [i for i in range(len(points)) if is_cut(points[i - 1], points[i])]
    if not cuts:
        return [], [points]
    pieces = []
    for number, start in enumerate(cuts):
        end = cuts[(number + 1) % len(cuts)]
        length = (end - start) % len(points) or len(points)
        pieces.append([points[(start + i) % len(points)] for i in range(length)])
    # Only the South Pole itself
    return [piece for piece in pieces if len(piece) > 1], []


def meet(first, second):
    """If two pieces meet at 180 degrees. The latitudes in the file are up to 0.0002 degrees different: 20 meters."""
    return abs(first[1] - second[1]) < 0.001


def joined(pieces):
    """Puts the pieces together again: 180 degrees east is the same place as 180 degrees west."""
    rings = []
    while pieces:
        ring = pieces.pop()
        while not meet(ring[0], ring[-1]):
            following = next(piece for piece in pieces if meet(piece[0], ring[-1]))
            pieces.remove(following)
            ring = ring + following[1:]
        rings.append(ring[:-1])
    return rings


def piece_around(land, latitude, longitude):
    """The piece of land with this place in it. It counts how often a line to the east crosses the coast."""
    for kind, ring in land:
        crossings = 0
        for (x1, y1), (x2, y2) in zip(ring, ring[1:] + ring[:1]):
            if abs(x1 - x2) < 180 and (y1 > latitude) != (y2 > latitude):
                crossings += x1 + (latitude - y1) / (y2 - y1) * (x2 - x1) > longitude
        if kind == "part" and crossings % 2 == 1:
            return ring
    raise SystemExit("No land there")


def coast(ring, start, end):
    """The part of the coast from one place to the other."""
    rounded = [(round(longitude, 3), round(latitude, 3)) for longitude, latitude in ring]
    first, last = rounded.index(start), rounded.index(end)
    return ring[first:last + 1] if first < last else ring[first:] + ring[:last + 1]


def africa(land):
    """Africa up to the Suez Canal, and the island of Madagascar."""
    return [("part", coast(piece_around(land, 9.0, 7.5), SOUTH_END, NORTH_END)), ("part", piece_around(land, -19.0, 47.0))]


def south_america(land):
    """South America up to the border of Panama, and the large island in the south, Tierra del Fuego."""
    return [("part", coast(piece_around(land, -10.0, -55.0), CARIBBEAN_END, PACIFIC_END)),
            ("part", piece_around(land, -54.0, -69.0))]


def antarctica(land):
    """Everything around the South Pole, with the islands."""
    return [(kind, ring) for kind, ring in land if max(latitude for _, latitude in ring) < -60]


def country(features, name):
    """All parts of a country, with the holes in them, such as Lesotho in South Africa."""
    shape = next(feature["geometry"] for feature in features if feature["properties"]["NAME"] == name)
    land = []
    for outside, *holes in [shape["coordinates"]] if shape["type"] == "Polygon" else shape["coordinates"]:
        assert not chains(outside)[0], name + " is cut at 180 degrees"
        if name in ONLY_THE_PART_IN_EUROPE and not (-12 < outside[0][0] < 30 and outside[0][1] > 35):
            continue
        land.append(("part", outside[:-1]))
        land += [("hole", hole[:-1]) for hole in holes]
    return land


def download(name):
    with urllib.request.urlopen(ADDRESS + name) as answer:
        data = answer.read()
    if hashlib.sha256(data).hexdigest() != SHA_256[name]:
        raise SystemExit(name + " is another file than the one we used. Look at it first.")
    return json.loads(data)["features"]


def write(name, title, land, scale=110, hole="a sea"):
    lines = [f"# {title}. Made with Natural Earth, 1:{scale} million, version 5.1.2: see SOURCE.md.",
             f"# After every line with \"part\", a new piece of land starts, and after \"hole\" {hole} inside the land.",
             "# Each place is a latitude and a longitude."]
    for kind, ring in land:
        lines.append(kind)
        lines += [f"{round(latitude, 3)}, {round(longitude, 3)}" for longitude, latitude in ring]
    (FOLDER / name).write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(name, len(land), "pieces")


def main():
    cut, land = [], []
    for feature in download("ne_110m_land.geojson"):
        assert feature["geometry"]["type"] == "Polygon"
        outside, *holes = feature["geometry"]["coordinates"]
        pieces, ring = chains(outside)
        cut += pieces
        land += [("part", whole) for whole in ring]
        # The Caspian Sea is a hole in the land
        for hole in holes:
            assert chains(hole)[1], "a hole that is cut at 180 degrees"
            land.append(("hole", hole[:-1]))
    land += [("part", ring) for ring in joined(cut)]
    write("land.csv", "The land of the Earth", land)
    write("africa.csv", "Africa", africa(land))
    write("greenland.csv", "Greenland", [("part", piece_around(land, 72.0, -40.0))])
    write("south_america.csv", "South America", south_america(land))
    write("antarctica.csv", "Antarctica", antarctica(land))
    (FOLDER / "countries").mkdir(exist_ok=True)
    for scale, names in (50, IN_EUROPE), (110, IN_THE_WORLD):
        features = download(f"ne_{scale}m_admin_0_countries.geojson")
        for name in names:
            file = FILE_NAMES.get(name, name.lower().replace(" ", "_"))
            title = name + ", the part in Europe" if name in ONLY_THE_PART_IN_EUROPE else name
            write(f"countries/{file}.csv", title, country(features, name), scale, "another country")


if __name__ == "__main__":
    main()
