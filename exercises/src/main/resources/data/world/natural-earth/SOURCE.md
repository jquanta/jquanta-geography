# Natural Earth

- **What:** the land of the whole Earth, 1:110 million: `land.csv`. And cut out of it: Africa with the island of Madagascar, `africa.csv`, and Greenland, `greenland.csv`
- **Made by:** [Natural Earth](https://www.naturalearthdata.com), by Tom Patterson, Nathaniel Vaughn Kelso and many others
- **License:** public domain. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Made with Natural Earth."
- **From:** [ne_110m_land.geojson, version 5.1.2](https://raw.githubusercontent.com/nvkelso/natural-earth-vector/v5.1.2/geojson/ne_110m_land.geojson), downloaded on 26 December 2026
- **What we changed:** the program [natural_earth.py](../../../../../../../tools/natural_earth.py) turns it into a list of latitudes and longitudes, with three digits after the point. In the file, the map ends at 180 degrees, and at the South Pole. We joined the land again there: the east of Russia, two islands and Antarctica. We cut Africa from Asia with a straight line along the Suez Canal.
- **Good to know:** this is a map for the whole world, so it is rough. A coast can be tens of kilometers off, and small islands and narrow seas are missing, such as the Gulf of Suez. Never use it to navigate.
