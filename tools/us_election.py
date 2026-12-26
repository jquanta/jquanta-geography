"""Makes the votes and the map of the counties for the exercise about the election map, in
exercises/src/main/resources/data/usa: mit-election-lab/votes_2024.csv and census-bureau/counties.csv.

    python3 tools/us_election.py

It downloads the votes of the MIT Election Data and Science Lab (CC0), and the outlines of the U.S. Census Bureau.
You need Python 3.9 or newer, and nothing else.
"""
import collections
import csv
import hashlib
import io
import pathlib
import struct
import urllib.request
import zipfile

# A copy of the file in https://doi.org/10.7910/DVN/VOQCHQ, made by a course of ENSAE Paris
VOTES = ("https://minio.lab.sspcloud.fr/lgaliana/data/python-ENSAE/countypres_2000-2024.csv",
         "9299583148f5f8264baf50b5d929c260699c46d915909b13ea3c3850918946f8")
OUTLINES = ("https://www2.census.gov/geo/tiger/GENZ2020/shp/cb_2020_us_county_20m.zip",
            "9394913edbd6f72791b06b84509e59ea2d275d10b73ae27ef87df3bdb061890c")
FOLDER = pathlib.Path(__file__).parent.parent / "exercises/src/main/resources/data/usa"

# Some rows in the file are no candidates
NOBODY = {"TOTAL VOTES CAST", "UNDERVOTES", "OVERVOTES", "SPOILED"}
# These areas count their votes together with a neighbor, or have another number in the two files
SAME = {"36000": "29095",  # Kansas City, most of it in Jackson County
        "46113": "46102",  # Oglala Lakota County, before 2015 Shannon County
        "15005": "15009"}  # Kalawao County, with Maui County


def download(source):
    address, sha_256 = source
    with urllib.request.urlopen(address) as answer:
        data = answer.read()
    if hashlib.sha256(data).hexdigest() != sha_256:
        raise SystemExit("This is another file than the one we used. Look at it first: " + address)
    return data


def code(number):
    """Alaska doesn't count its votes by borough. So here, it is one area: 02."""
    number = number.zfill(5)
    return "02" if number.startswith("02") else SAME.get(number, number)


def votes(data):
    """For every area the votes for Trump, for Harris and for all others."""
    rows = collections.defaultdict(lambda: collections.defaultdict(list))
    for row in csv.DictReader(io.StringIO(data.decode("utf-8"))):
        if row["year"] == "2024" and row["candidate"] not in NOBODY:
            rows[row["county_fips"]][row["mode"]].append(row)
    result = collections.defaultdict(lambda: [0, 0, 0])
    for number, modes in rows.items():
        # Some states count early votes and votes by mail apart, most of them with a total
        total = "TOTAL VOTES" if "TOTAL VOTES" in modes else "TOTAL" if "TOTAL" in modes else None
        for row in modes[total] if total else [row for mode in modes.values() for row in mode]:
            place = {"REPUBLICAN": 0, "DEMOCRAT": 1}.get(row["party"], 2)
            # New Mexico has no number for one small candidate
            result[code(number)][place] += 0 if row["candidatevotes"] == "NA" else int(float(row["candidatevotes"]))
    return result


def records(dbf):
    """The table next to the outlines: one row for every county."""
    count, header, length = struct.unpack("<IHH", dbf[4:12])
    fields = []
    for start in range(32, header - 1, 32):
        fields.append((dbf[start:start + 11].split(b"\0")[0].decode(), dbf[start + 16]))
    for i in range(count):
        place = header + i * length + 1
        row = {}
        for name, size in fields:
            row[name] = dbf[place:place + size].decode("utf-8").strip()
            place += size
        yield row


def shapes(shp):
    """The outlines: for every county a list of rings, each a list of places."""
    place = 100
    while place < len(shp):
        size = struct.unpack(">i", shp[place + 4:place + 8])[0] * 2
        body = shp[place + 8:place + 8 + size]
        assert struct.unpack("<i", body[:4])[0] == 5, "not a polygon"
        parts, points = struct.unpack("<ii", body[36:44])
        starts = list(struct.unpack(f"<{parts}i", body[44:44 + 4 * parts])) + [points]
        numbers = struct.unpack(f"<{2 * points}d", body[44 + 4 * parts:44 + 4 * parts + 16 * points])
        places = [(round(numbers[2 * i + 1], 3), round(numbers[2 * i], 3)) for i in range(points)]
        yield [clean(places[starts[i]:starts[i + 1]]) for i in range(parts)]
        place += 8 + size


def clean(ring):
    """Without two times the same place after each other, and without the first place at the end."""
    return [place for i, place in enumerate(ring) if place != ring[i - 1]]


def is_part(ring):
    """In these files, the land goes with the clock, and a hole in it against the clock."""
    return sum(x1 * y2 - x2 * y1 for (y1, x1), (y2, x2) in zip(ring, ring[1:] + ring[:1])) < 0


def joined(rings):
    """Several counties together: without the borders between them."""
    lines = {(a, b) for ring in rings for a, b in zip(ring, ring[1:] + ring[:1])}
    follow = collections.defaultdict(list)
    for a, b in sorted(lines):
        if (b, a) not in lines:
            follow[a].append(b)
    result = []
    while follow:
        start = next(iter(follow))
        ring, here = [], start
        while not ring or here != start:
            ring.append(here)
            following = follow[here].pop()
            if not follow[here]:
                del follow[here]
            here = following
        if len(ring) > 2:
            result.append(ring)
    return result


def main():
    cast = votes(download(VOTES))
    archive = zipfile.ZipFile(io.BytesIO(download(OUTLINES)))
    counties = {}
    for row, rings in zip(records(archive.read("cb_2020_us_county_20m.dbf")),
                          shapes(archive.read("cb_2020_us_county_20m.shp"))):
        number = code(row["GEOID"])
        if number not in cast:
            assert row["STUSPS"] == "PR", row  # The people of Puerto Rico don't vote for president
            continue
        name = "Alaska" if number == "02" else row["NAMELSAD"]
        counties.setdefault(number, []).append((name, row["STATE_NAME"], int(row["ALAND"]), rings))
    assert counties.keys() == cast.keys(), counties.keys() ^ cast.keys()

    lines = ["# The counties of the United States in 2020, 1:20 million, by the U.S. Census Bureau: see SOURCE.md.",
             "# After \"area\": the number of the county, its name, its state, and its land in square kilometers.",
             "# After \"part\", a new piece of land starts, and after \"hole\" a hole in it. Each place is a latitude and a longitude."]
    for number, pieces in sorted(counties.items()):
        # The largest one gives the name
        name, state, _, _ = max(pieces, key=lambda piece: piece[2])
        land = sum(piece[2] for piece in pieces) / 1e6
        rings = [ring for piece in pieces for ring in piece[3]]
        lines.append(f"area {number}, {name}, {state}, {land:.1f}")
        for ring in rings if len(pieces) == 1 else joined(rings):
            lines.append("part" if is_part(ring) else "hole")
            lines += [f"{latitude}, {longitude}" for latitude, longitude in ring]
    write("census-bureau/counties.csv", lines)

    lines = ["# The votes for president of the United States on 5 November 2024, by the MIT Election Data and Science Lab:",
             "# see SOURCE.md. The first line has the names of the candidates. After that: the number of the county, and its votes.",
             "county, Donald Trump, Kamala Harris, Others"]
    lines += [f"{number}, " + ", ".join(map(str, numbers)) for number, numbers in sorted(cast.items())]
    write("mit-election-lab/votes_2024.csv", lines)
    print(len(cast), "areas, votes:", [sum(numbers) for numbers in zip(*cast.values())])


def write(name, lines):
    file = FOLDER / name
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(name, file.stat().st_size, "bytes")


if __name__ == "__main__":
    main()
