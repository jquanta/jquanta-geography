"""Makes the data for the exercise about the rain in the Ardennes, in four files in exercises/src/main/resources/data:

- belgium/spw/meuse_basins.csv: the areas around the rivers that flow to Maastricht
- belgium/rmi/meuse_rain_july_2021.csv: the rain in each of them, for every hour
- netherlands/rijkswaterstaat/meuse_maastricht_july_2021.csv: the water in the Meuse at Maastricht, for every hour
- france/hubeau/meuse_chooz_july_2021.csv: the water in the Meuse at the French border, for every day

    python3 tools/meuse.py

It downloads about 13 MB, and it needs less than a minute. You need Python 3.9 or newer, and nothing else.
"""
import collections
import datetime
import json
import pathlib
import urllib.parse
import urllib.request

DATA = pathlib.Path(__file__).parent.parent / "exercises/src/main/resources/data"
BASINS = "https://geoservices.wallonie.be/arcgis/rest/services/EAU/BASSINS/MapServer/2/query"
RAIN = "https://zenodo.org/api/records/7739983/files/RainGaugesData_FLOOD21_5min.csv/content"
MAASTRICHT = "https://ddapi20-waterwebservices.rijkswaterstaat.nl/ONLINEWAARNEMINGENSERVICES/OphalenWaarnemingen"
CHOOZ = "https://hubeau.eaufrance.fr/api/v2/hydrometrie/obs_elab"

# Our name, the names in the data of Wallonia, the area in square kilometers, and the hours to Maastricht. The part of the Sambre
# in France isn't in the data of Wallonia, but its water does come by, so the area is the one of the whole river. See SOURCE.md.
RIVERS = [
    ("Vesdre", ["Vesdre"], 696, 6),
    ("Amblève", ["Amblève"], 1075, 6),
    ("Ourthe", ["Ourthe"], 1846, 6),
    ("Lesse", ["Lesse"], 1339, 14),
    ("Sambre", ["Sambre"], 2842, 12),
    ("Meuse valley", ["Meuse amont", "Hermeton", "Mehaigne", "Meuse aval"], 2680, 9),
]

# Hour 0 starts on 13 July 2021 at 0:00 on the clocks in Maastricht, two hours earlier than in UTC
START = datetime.datetime(2021, 7, 12, 22)
HOURS = 9 * 24
# Rain between the gauges: the average of the closest ones, and the closer, the heavier it counts
GAUGES = 12
KM_NORTH, KM_EAST = 111.2, 71.0


def ask(address, question=None, body=None):
    if question:
        address += "?" + urllib.parse.urlencode(question)
    headers = {"User-Agent": "education-exercise-builder/1.0", "Content-Type": "application/json"}
    data = json.dumps(body).encode() if body else None
    with urllib.request.urlopen(urllib.request.Request(address, data, headers)) as answer:
        return answer.read().decode("utf-8")


def write(name, lines):
    file = DATA / name
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(name, file.stat().st_size, "bytes")


def outlines(degrees):
    """The rings of every basin, simplified: a corner that is closer than this to the line without it is left out."""
    answer = json.loads(ask(BASINS, {
        "where": "ID_BASSIN_FL='BE_MEUSE_RW_M'", "outFields": "NOM_BASSIN_PR", "outSR": 4326, "geometryPrecision": 4,
        "maxAllowableOffset": degrees, "f": "json"}))
    return {basin["attributes"]["NOM_BASSIN_PR"]: basin["geometry"]["rings"] for basin in answer["features"]}


def is_hole(ring):
    """In this format, an outline goes with the clock, and a hole against it."""
    return sum((x2 - x1) * (y2 + y1) for (x1, y1), (x2, y2) in zip(ring, ring[1:])) < 0


def contains(rings, x, y):
    inside = False
    for ring in rings:
        for (x1, y1), (x2, y2) in zip(ring, ring[1:]):
            if (y1 > y) != (y2 > y) and x < (x2 - x1) * (y - y1) / (y2 - y1) + x1:
                inside = not inside
    return inside


def gauges():
    """The place of every rain gauge, and its millimeters in every hour."""
    places = {}
    rain = collections.defaultdict(lambda: [0.0] * HOURS)
    for line in ask(RAIN).splitlines():
        parts = line.split(";")
        if len(parts) != 7 or parts[0] in ("PROVIDER", "#PROVIDER") or line.startswith("#"):
            continue
        # 5 minutes that end at this time. The last ones of a day end at 24:00
        day, clock = parts[5].split(" ")
        hour, minute = (int(part) for part in clock.split(":")[:2])
        end = datetime.datetime.strptime(day, "%Y-%m-%d") + datetime.timedelta(hours=hour, minutes=minute)
        middle = end - datetime.timedelta(minutes=2.5)
        places[parts[1]] = (float(parts[3]), float(parts[4]))
        rain[parts[1]][int((middle - START).total_seconds() // 3600)] += float(parts[6])
    return places, rain


def basin_rain(rings, places, rain):
    """The average in points 2.5 kilometers apart."""
    xs = [x for ring in rings for x, _ in ring]
    ys = [y for ring in rings for _, y in ring]
    total, points = [0.0] * HOURS, 0
    y = min(ys)
    while y < max(ys):
        x = min(xs)
        while x < max(xs):
            if contains(rings, x, y):
                squares = sorted((max(0.01, ((lat - y) * KM_NORTH) ** 2 + ((lon - x) * KM_EAST) ** 2), gauge)
                                 for gauge, (lat, lon) in places.items())[:GAUGES]
                weights = sum(1 / square for square, _ in squares)
                for square, gauge in squares:
                    for hour, millimeters in enumerate(rain[gauge]):
                        total[hour] += millimeters / square / weights
                points += 1
            x += 2.5 / KM_EAST
        y += 2.5 / KM_NORTH
    return [millimeters / points for millimeters in total]


def basins():
    rings = outlines(0.004)
    lines = ["# The areas around the rivers that flow to the Meuse before Maastricht, by the Service public de Wallonie: see SOURCE.md.",
             "# After \"area\": the name of the river, its square kilometers, and how many hours its water needs to Maastricht.",
             "# After \"part\", a new piece of land starts, and after \"hole\" a hole in it. Each place is a latitude and a longitude."]
    for name, parts, area, hours in RIVERS:
        lines.append(f"area {name}, {area}, {hours}")
        for ring in (ring for part in parts for ring in rings[part]):
            lines.append("hole" if is_hole(ring) else "part")
            lines += [f"{y:.3f}, {x:.3f}" for x, y in ring[:-1]]
    write("belgium/spw/meuse_basins.csv", lines)


def rain():
    rings = outlines(0.002)
    places, measured = gauges()
    print(len(places), "rain gauges")
    columns = [basin_rain([ring for part in parts for ring in rings[part]], places, measured) for _, parts, _, _ in RIVERS]
    for (name, _, _, _), column in zip(RIVERS, columns):
        print(name, round(sum(column), 1), "mm")
    lines = ["# The rain in July 2021 around the rivers that flow to Maastricht, from 168 rain gauges in Belgium: see SOURCE.md.",
             "# The first line has the names of the rivers. After that: the hour, and the millimeters of rain in it for every river.",
             "# Hour 0 starts on 13 July at 0:00 on the clocks in Maastricht. The measurements are for the hours 2 to 97.",
             "hour, " + ", ".join(name for name, _, _, _ in RIVERS)]
    for hour in range(2, 98):
        lines.append(f"{hour}, " + ", ".join(f"{column[hour]:.2f}" for column in columns))
    write("belgium/rmi/meuse_rain_july_2021.csv", lines)


def maastricht():
    answer = json.loads(ask(MAASTRICHT, body={
        "Locatie": {"Code": "maastricht.sintpieter"},
        "AquoPlusWaarnemingMetadata": {"AquoMetadata": {"Grootheid": {"Code": "Q"}}},
        "Periode": {"Begindatumtijd": "2021-07-12T00:00:00.000+01:00", "Einddatumtijd": "2021-07-22T00:00:00.000+01:00"}}))
    hours = [[] for _ in range(HOURS)]
    for series in answer["WaarnemingenLijst"]:
        # The other series is the average of every day
        if len(series["MetingenLijst"]) > 100:
            for value in series["MetingenLijst"]:
                time = datetime.datetime.fromisoformat(value["Tijdstip"]).astimezone(datetime.timezone.utc).replace(tzinfo=None)
                hour = int((time - START).total_seconds() // 3600)
                if 0 <= hour < HOURS:
                    hours[hour].append(value["Meetwaarde"]["Waarde_Numeriek"])
    lines = ["# The water in the Meuse at Maastricht (St Pieter) in July 2021, by Rijkswaterstaat: see SOURCE.md.",
             "# On every line the hour, and the cubic meters that flow by in a second, on average in that hour.",
             "# Hour 0 starts on 13 July at 0:00 on the clocks in Maastricht."]
    lines += [f"{hour}, {sum(values) / len(values):.0f}" for hour, values in enumerate(hours)]
    write("netherlands/rijkswaterstaat/meuse_maastricht_july_2021.csv", lines)


def chooz():
    answer = json.loads(ask(CHOOZ, {"code_entite": "B720000002", "grandeur_hydro_elab": "QmnJ", "date_debut_obs_elab": "2021-07-12",
                                    "date_fin_obs_elab": "2021-07-21"}))
    lines = ["# The water in the Meuse at Chooz, where it leaves France, in July 2021, by Vigicrues: see SOURCE.md.",
             "# On every line the day in July, and the cubic meters that flow by in a second, on average on that day."]
    lines += [f"{int(day['date_obs_elab'][-2:])}, {day['resultat_obs_elab'] / 1000:.0f}"
              for day in sorted(answer["data"], key=lambda day: day["date_obs_elab"])]
    write("france/hubeau/meuse_chooz_july_2021.csv", lines)


def main():
    basins()
    maastricht()
    chooz()
    rain()


if __name__ == "__main__":
    main()
