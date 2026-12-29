# OpenStreetMap

- **What:** for a part of Rotterdam: the crossings, `rotterdam_crossings.csv`, the streets and paths between them, `rotterdam_streets.csv`, and the schools, food shops, doctors and parks, in four files
- **Made by:** the contributors of [OpenStreetMap](https://www.openstreetmap.org), a map of the world that everybody can help to make
- **License:** Open Database License (ODbL) 1.0. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "© OpenStreetMap contributors", with a link to [openstreetmap.org/copyright](https://www.openstreetmap.org/copyright)
- **From:** the [Overpass API](https://overpass-api.de), a program that answers questions about the map, on 26 December 2026
- **What we changed:** the program [rotterdam.py](../../../../../../../tools/rotterdam.py) keeps only the crossings of Rotterdam, with for every street the length with all bends, who may use it and the speed limit. If OpenStreetMap doesn't know the speed limit, it is a usual one for that kind of street. Dead ends shorter than 50 meters are left out. Every park is one point, on the path closest to its middle, and parks smaller than a hectare are left out.
- **Good to know:** a place that nobody has put on the map yet is missing here as well.
