"""Makes the coastlines of the world, in exercises/src/main/resources/data/world/natural-earth/land.csv.

    python3 tools/natural_earth.py

It downloads the land of Natural Earth, 1:110 million, version 5.1.2. Natural Earth is in the public domain.
You need Python 3.9 or newer, and nothing else.
"""
import hashlib
import json
import pathlib
import urllib.request

ADDRESS = "https://raw.githubusercontent.com/nvkelso/natural-earth-vector/v5.1.2/geojson/ne_110m_land.geojson"
SHA_256 = "9e0729ee253ca7d7a5c4ae9395fb1902264c5377c52e224d13dd85010e2835d9"
FOLDER = pathlib.Path(__file__).parent.parent / "exercises/src/main/resources/data/world/natural-earth"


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


def main():
    with urllib.request.urlopen(ADDRESS) as answer:
        data = answer.read()
    if hashlib.sha256(data).hexdigest() != SHA_256:
        raise SystemExit("This is another file than the one we used. Look at it first.")
    cut, land = [], []
    for feature in json.loads(data)["features"]:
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
    lines = ["# The land of the Earth. Made with Natural Earth, 1:110 million, version 5.1.2: see SOURCE.md.",
             "# After every line with \"part\", a new piece of land starts, and after \"hole\" a sea inside the land.",
             "# Each place is a latitude and a longitude."]
    for kind, ring in land:
        lines.append(kind)
        lines += [f"{round(latitude, 3)}, {round(longitude, 3)}" for longitude, latitude in ring]
    (FOLDER / "land.csv").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(len(land), "pieces")


if __name__ == "__main__":
    main()
