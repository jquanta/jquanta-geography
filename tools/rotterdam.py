"""Makes the streets and the places of Rotterdam for the exercise about what you can reach in 15 minutes, in the files
rotterdam_*.csv of exercises/src/main/resources/data/netherlands/openstreetmap.

    python3 tools/rotterdam.py

It asks OpenStreetMap for all streets and paths in a part of Rotterdam, as they were on 26 December 2026, and for the schools,
the food shops, the doctors and the parks. From the streets it keeps only the crossings and the ways between them. The data of
OpenStreetMap have the license ODbL 1.0. You need Python 3.9 or newer, and nothing else.
"""
import json
import math
import pathlib
import urllib.parse
import urllib.request

SERVER = "https://overpass-api.de/api/interpreter"
SOUTH, WEST, NORTH, EAST = 51.861, 4.404, 51.958, 4.554
START = f'[out:json][timeout:120][date:"2026-12-26T16:00:00Z"][bbox:{SOUTH},{WEST},{NORTH},{EAST}];'
STREETS = START + """
way["highway"~"^(motorway|trunk|primary|secondary|tertiary|unclassified|residential|living_street|service|pedestrian|footway|cycleway|path|steps|track|bridleway|motorway_link|trunk_link|primary_link|secondary_link|tertiary_link)$"]["area"!="yes"]["indoor"!="yes"];
out body; >; out skel qt;"""
PLACES = START + """
(nwr["amenity"~"^(school|doctors)$"]; nwr["healthcare"="doctor"];
 nwr["shop"~"^(supermarket|convenience|greengrocer|bakery|butcher)$"];);
out tags center;
way["leisure"="park"]; out geom;
relation["leisure"="park"]; out geom;"""
FOLDER = pathlib.Path(__file__).parent.parent / "exercises/src/main/resources/data/netherlands/openstreetmap"
EARTH_RADIUS = 6_371_000

FAST = {"motorway", "motorway_link", "trunk", "trunk_link"}
NOT_FOR_CARS = {"pedestrian", "footway", "cycleway", "path", "steps", "track", "bridleway"}
NOT_FOR_BIKES = {"pedestrian", "footway", "steps", "bridleway"}
NOT_FOR_YOU = {"no", "private", "customers", "permit", "delivery", "emergency", "use_sidepath"}
# In kilometers per hour, if OpenStreetMap doesn't know the sign
SPEEDS = {"motorway": 100, "trunk": 70, "residential": 30, "living_street": 15, "service": 15}

SHOPS = {"supermarket", "convenience", "greengrocer", "bakery", "butcher"}
SMALLEST_PARK = 10_000  # square meters
SHORTEST_DEAD_END = 50  # meters


def ask(question):
    data = urllib.parse.urlencode({"data": question}).encode()
    request = urllib.request.Request(SERVER, data, {"User-Agent": "education-exercise-builder/1.0"})
    with urllib.request.urlopen(request) as answer:
        return json.load(answer)["elements"]


def meters(a, b):
    """The distance between two places that are close together."""
    x = math.radians(b[1] - a[1]) * math.cos(math.radians((a[0] + b[0]) / 2))
    return math.hypot(x, math.radians(b[0] - a[0])) * EARTH_RADIUS


def who(tags):
    """Who may use this way: the letters f for on foot, b for by bike and c for by car, there and back."""
    kind = tags["highway"]
    foot = bike = kind not in FAST and tags.get("motorroad") != "yes"
    car = kind not in NOT_FOR_CARS and "service" not in tags
    if kind in NOT_FOR_BIKES:
        bike = False
    if tags.get("access") in NOT_FOR_YOU:
        foot = bike = car = False
    if tags.get("vehicle") in NOT_FOR_YOU:
        bike = car = False
    if tags.get("motor_vehicle") in NOT_FOR_YOU or tags.get("motorcar") in NOT_FOR_YOU:
        car = False
    if "foot" in tags:
        foot = tags["foot"] not in NOT_FOR_YOU
    if "bicycle" in tags:
        # On normal stairs, you can't take your bike. On an escalator you can, such as in the Maastunnel
        bike = tags["bicycle"] not in NOT_FOR_YOU and (kind != "steps" or "conveying" in tags)
    one_way = tags.get("oneway") == "yes" or tags.get("junction") in ("roundabout", "circular") or kind == "motorway"
    bike_one_way = one_way if "oneway:bicycle" not in tags else tags["oneway:bicycle"] == "yes"
    there = {letter for letter, may in zip("fbc", (foot, bike, car)) if may}
    back = {letter for letter in there if letter == "f" or letter == "b" and not bike_one_way or letter == "c" and not one_way}
    return there, back


def speed(tags):
    sign = tags.get("maxspeed", "")
    return int(sign) if sign.isdigit() else SPEEDS.get(tags["highway"].replace("_link", ""), 50)


def pieces(elements):
    """All streets in pieces from one crossing to the next one: from, to, meters, there, back, speed, name."""
    nodes = {element["id"]: (element["lat"], element["lon"]) for element in elements if element["type"] == "node"}
    ways = [element for element in elements if element["type"] == "way" and any(who(element["tags"]))]
    ways.sort(key=lambda way: way["id"])
    count = {}
    for way in ways:
        for node in way["nodes"]:
            count[node] = count.get(node, 0) + 1
        for node in (way["nodes"][0], way["nodes"][-1]):
            count[node] += 1
    result = []
    for way in ways:
        there, back = who(way["tags"])
        name = way["tags"].get("name", "").replace(",", "")
        here, length = way["nodes"][0], 0
        for before, node in zip(way["nodes"], way["nodes"][1:]):
            length += meters(nodes[before], nodes[node])
            if count[node] > 1:
                result.append((here, node, length, there, back, speed(way["tags"]) if "c" in there else 0, name))
                here, length = node, 0
    return nodes, result


def together(streets, letter):
    """The largest group of crossings where you can come from every one to every other one, on foot, by bike or by car."""
    out, back = {}, {}
    for a, b, _, there, again, *_ in streets:
        for start, end, may in ((a, b, there), (b, a, again)):
            if letter in may:
                out.setdefault(start, []).append(end)
                back.setdefault(end, []).append(start)

    def reach(start, ways):
        found, waiting = {start}, [start]
        while waiting:
            for node in ways.get(waiting.pop(), []):
                if node not in found:
                    found.add(node)
                    waiting.append(node)
        return found

    left, best = set(out), set()
    while len(left) > len(best):
        start = min(left)
        group = reach(start, out) & reach(start, back)
        left -= group
        best = max(best, group, key=len)
    return best


def without_dead_letters(streets):
    groups = {letter: together(streets, letter) for letter in "fbc"}
    result = []
    for a, b, length, there, back, sign, name in streets:
        may = {letter for letter in "fbc" if a in groups[letter] and b in groups[letter]}
        if a != b and may & (there | back):
            result.append((a, b, length, there & may, back & may, sign if "c" in may & (there | back) else 0, name))
    return result


def without_short_dead_ends(streets):
    """Leaves out the path to a front door or a corner of a parking lot, again and again until there are none."""
    while True:
        count = {}
        for street in streets:
            for node in street[:2]:
                count[node] = count.get(node, 0) + 1
        left = [street for street in streets if min(count[street[0]], count[street[1]]) > 1 or street[2] >= SHORTEST_DEAD_END]
        if len(left) == len(streets):
            return streets
        streets = left


def joined(streets):
    """Two pieces in a row become one, if there is no crossing between them and the rules are the same."""
    streets = dict(enumerate(streets))
    at = {}
    for i, street in streets.items():
        at.setdefault(street[0], []).append(i)
        at.setdefault(street[1], []).append(i)
    for node, own in at.items():
        if len(own) != 2 or own[0] == own[1]:
            continue
        first, second = (streets[i] for i in own)
        a, _, length, there, back, sign, name = first if first[1] == node else turned(first)
        _, b, length2, there2, back2, sign2, name2 = second if second[0] == node else turned(second)
        if a != b and (there, back, sign, name) == (there2, back2, sign2, name2):
            streets[own[0]] = (a, b, length + length2, there, back, sign, name)
            del streets[own[1]]
            at[b][at[b].index(own[1])] = own[0]
            at[node] = []
    return list(streets.values())


def turned(street):
    a, b, length, there, back, sign, name = street
    return b, a, length, back, there, sign, name


def letters(may):
    return "".join(letter for letter in "fbc" if letter in may) or "-"


def write(name, lines):
    file = FOLDER / name
    file.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(name, sum(not line.startswith("#") for line in lines), "lines,", file.stat().st_size, "bytes")


def write_streets():
    nodes, streets = pieces(ask(STREETS))
    streets = joined(without_short_dead_ends(joined(without_dead_letters(streets))))
    used = sorted({node for street in streets for node in street[:2]}, key=lambda node: (-nodes[node][0], nodes[node][1], node))
    number = {node: i for i, node in enumerate(used)}
    write("rotterdam_crossings.csv",
          ["# The crossings and dead ends of Rotterdam, from OpenStreetMap on 26 December 2026: see SOURCE.md. On every line the",
           "# latitude and the longitude. The first one is number 0."]
          + [f"{nodes[node][0]:.5f},{nodes[node][1]:.5f}" for node in used])
    lines = []
    for street in streets:
        if number[street[0]] > number[street[1]]:
            street = turned(street)
        a, b, length, there, back, sign, name = street
        lines.append((number[a], number[b], f"{max(1, round(length))},{letters(there)},{letters(back)},{sign},{name or '-'}"))
    write("rotterdam_streets.csv",
          ["# The streets and paths between the crossings of Rotterdam, from OpenStreetMap on 26 December 2026: see SOURCE.md. On",
           "# every line the numbers of both crossings, the meters, who may go there and who may go back (f on foot, b by bike,",
           "# c by car, - nobody), the speed limit for cars in kilometers per hour (0 without cars) and the name (- without a name)."]
          + [f"{a},{b},{rest}" for a, b, rest in sorted(lines)])
    return [nodes[node] for node in used]


def area(ring):
    """In square meters."""
    x = [math.radians(lon) * EARTH_RADIUS * math.cos(math.radians(ring[0][0])) for _, lon in ring]
    y = [math.radians(lat) * EARTH_RADIUS for lat, _ in ring]
    return abs(sum(x[i - 1] * y[i] - x[i] * y[i - 1] for i in range(len(ring)))) / 2


def inside(place, ring):
    result = False
    for a, b in zip(ring, ring[1:] + ring[:1]):
        if (a[0] > place[0]) != (b[0] > place[0]):
            if place[1] < a[1] + (b[1] - a[1]) * (place[0] - a[0]) / (b[0] - a[0]):
                result = not result
    return result


def outer_ring(element):
    if element["type"] == "way":
        return [(place["lat"], place["lon"]) for place in element["geometry"]]
    parts = [[(place["lat"], place["lon"]) for place in member["geometry"]]
             for member in element["members"] if member["role"] == "outer" and "geometry" in member]
    ring = parts.pop(0)
    while parts and ring[0] != ring[-1]:
        for part in parts:
            if ring[-1] in (part[0], part[-1]):
                ring += part[1:] if part[0] == ring[-1] else part[-2::-1]
                parts.remove(part)
                break
        else:
            break
    return ring


def write_places(crossings):
    found = []
    for element in ask(PLACES):
        tags = element["tags"]
        if tags.get("leisure") == "park":
            ring = outer_ring(element)
            size = area(ring)
            middle = tuple(sum(values) / len(ring) for values in zip(*ring))
            paths = [crossing for crossing in crossings if inside(crossing, ring)]
            if size < SMALLEST_PARK or not paths:
                continue
            kind, place = "parks", min(paths, key=lambda crossing: meters(crossing, middle))
        else:
            center = element.get("center", element)
            place = center["lat"], center["lon"]
            if tags.get("shop") in SHOPS:
                kind = "shops"
            elif tags.get("amenity") == "school":
                kind = "schools"
            elif tags.get("healthcare:speciality", "general") == "general":
                kind = "doctors"
            else:
                continue
        if SOUTH <= place[0] <= NORTH and WEST <= place[1] <= EAST:
            found.append((kind, tags.get("name", "-").replace(",", ""), place))
    found.sort()
    kept = []
    for kind, name, place in found:
        # Some places are there twice: the building and the school in it
        if not any(kind == other and name == same and name != "-" and meters(place, there) < 150 for other, same, there in kept):
            kept.append((kind, name, place))
    for kind in ("schools", "shops", "doctors", "parks"):
        write(f"rotterdam_{kind}.csv",
              [f"# The {'food ' if kind == 'shops' else ''}{kind} of Rotterdam, from OpenStreetMap on 26 December 2026: see SOURCE.md. On",
               "# every line the latitude, the longitude and the name (- without a name)."]
              + [f"{place[0]:.5f}, {place[1]:.5f}, {name}" for other, name, place in kept if other == kind])


if __name__ == "__main__":
    write_places(write_streets())
