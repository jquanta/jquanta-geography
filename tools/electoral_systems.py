"""Makes the list of parliaments of the world: where they are and how many people live there, in
exercises/src/main/resources/data/world/natural-earth/middles.csv, and how they are chosen, in world/v-dem/systems.csv.

    pip install pyreadr
    python3 tools/electoral_systems.py

It downloads the data of V-Dem, version 16, from the pages of its R package (32 MB), and the countries of Natural Earth, version
5.1.2, 1:50 million. You need Python 3.9 or newer, and pyreadr to read a file of R.
"""
import hashlib
import json
import pathlib
import tempfile
import urllib.request

import pyreadr

V_DEM = "https://raw.githubusercontent.com/vdeminstitute/vdemdata/master/data/vdem.RData"
NATURAL_EARTH = "https://raw.githubusercontent.com/nvkelso/natural-earth-vector/v5.1.2/geojson/ne_50m_admin_0_countries.geojson"
SHA_256 = {
    V_DEM: "39b412d39a061c18f20c98e4ad4d6355b05a0441df31be4ee9aec420dc3d95ea",
    NATURAL_EARTH: "3e458fc036ad0a66411f2c1e6cac49c5d7bfb81cb1123bc513b22511a2b7fdeb",
}
WORLD = pathlib.Path(__file__).parent.parent / "exercises/src/main/resources/data/world"
YEAR = 2025

# The 13 groups of V-Dem, in 6 families. Its groups 4, 11 and 12 have no parliament now
FAMILIES = {0: "PLURALITY", 3: "PLURALITY", 1: "TWO_ROUNDS", 2: "RANKED", 9: "RANKED", 5: "MIXED", 6: "MIXED",
            7: "LIST", 8: "LIST", 10: "ONE_VOTE"}
# Here we chose another family, because other sources say something else. SOURCE.md tells which ones
CORRECTIONS = {"HND": "LIST", "IRQ": "LIST", "SGP": "PLURALITY"}
# V-Dem has numbers for the parliament of Zanzibar, but this is a part of Tanzania
LEFT_OUT = ["ZZB"]
# Two places have another code in Natural Earth
CODES = {"XKX": "KOS", "SML": "SOL"}
# Short names, for on the map
NAMES = {"United States of America": "United States", "Burma/Myanmar": "Myanmar", "Palestine/West Bank": "Palestine",
         "Republic of the Congo": "Congo-Brazzaville"}


def download(address):
    with urllib.request.urlopen(address) as answer:
        data = answer.read()
    if hashlib.sha256(data).hexdigest() != SHA_256[address]:
        raise SystemExit(address + " is another file than the one we used. Look at it first.")
    return data


def main():
    places = {}
    for feature in json.loads(download(NATURAL_EARTH))["features"]:
        place = feature["properties"]
        for key in "ADM0_A3", "ISO_A3_EH":
            places.setdefault(place[key], place)

    with tempfile.NamedTemporaryFile(suffix=".RData") as file:
        file.write(download(V_DEM))
        file.flush()
        table = next(iter(pyreadr.read_r(file.name).values()))
    table = table[["country_name", "country_text_id", "year", "v2elloelsy"]]
    today = set(table[table.year == YEAR].country_text_id) - set(LEFT_OUT)
    elections = table[table.country_text_id.isin(today)].dropna(subset=["v2elloelsy"]).sort_values("year")
    last = elections.groupby("country_text_id").tail(1).sort_values("country_name")

    middles, systems = [], []
    for name, code, year, group in last.itertuples(index=False):
        place = places[CODES.get(code, code)]
        family = CORRECTIONS.get(code, FAMILIES[int(group)])
        middles.append(f"{code}, {NAMES.get(name, name)}, {place['LABEL_Y']:.2f}, {place['LABEL_X']:.2f}, {int(place['POP_EST'])}")
        systems.append(f"{code}, {family}, {int(year)}")

    (WORLD / "natural-earth/middles.csv").write_text("\n".join([
        "# A place in the middle of every country on our list, and how many people live there, about.",
        "# Made with Natural Earth, 1:50 million, version 5.1.2: see SOURCE.md.",
        "# The code of the country, its name, the latitude and the longitude of the place, and the people.",
        *middles]) + "\n", encoding="utf-8")
    (WORLD / "v-dem").mkdir(exist_ok=True)
    (WORLD / "v-dem/systems.csv").write_text("\n".join([
        "# How every country on our list chose its parliament, or the lower house of it, in the last election until 2025.",
        "# Made with the data of V-Dem, version 16: see SOURCE.md, also for what we changed.",
        "# The code of the country, the family of its electoral system, and the year of the election.",
        *systems]) + "\n", encoding="utf-8")
    print(len(systems), "parliaments")


if __name__ == "__main__":
    main()
