# Natural Earth

- **What:**
  - **The land** of the whole Earth, 1:110 million: `land.csv`
  - **Cut out of it:** Africa with the island of Madagascar, `africa.csv`, South America with Tierra del Fuego, `south_america.csv`, Antarctica, `antarctica.csv`, and Greenland, `greenland.csv`
  - **33 countries**, in the folder `countries`. The 17 in Europe are small, so they are 1:50 million. The 16 others are 1:110 million
  - **The middle of 171 countries**, and how many people live there, in most cases in 2019: `middles.csv`. It is the list of [V-Dem](../v-dem/SOURCE.md). There are no borders in it
- **Made by:** [Natural Earth](https://www.naturalearthdata.com), by Tom Patterson, Nathaniel Vaughn Kelso and many others
- **License:** public domain. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Made with Natural Earth."
- **From:** version 5.1.2 of [the land](https://raw.githubusercontent.com/nvkelso/natural-earth-vector/v5.1.2/geojson/ne_110m_land.geojson), [the countries, 1:110 million](https://raw.githubusercontent.com/nvkelso/natural-earth-vector/v5.1.2/geojson/ne_110m_admin_0_countries.geojson) and [the countries, 1:50 million](https://raw.githubusercontent.com/nvkelso/natural-earth-vector/v5.1.2/geojson/ne_50m_admin_0_countries.geojson), downloaded on 26 December 2026
- **What we changed:** the program [natural_earth.py](../../../../../../../tools/natural_earth.py) turns it into a list of latitudes and longitudes, with three digits after the point. In the file, the map ends at 180 degrees, and at the South Pole. We joined the land again there: the east of Russia, two islands and Antarctica. We cut Africa from Asia with a straight line along the Suez Canal, and South America from North America with a straight line at the border between Colombia and Panama. Of France and the Netherlands, we took only the part in Europe. The program [electoral_systems.py](../../../../../../../tools/electoral_systems.py) makes the list of the middles. A middle is the place where a map writes the name of the country.
- **Which countries are missing:** most of them, to keep the download small. And we left out countries with a large disagreement about a border, because then a map has to choose a side. Do you need another country? Add its name to the program, and run it.
- **Good to know:** these are maps for the whole world, so they are rough. The size of every country is within 5% of the one in books. A coast can be tens of kilometers off, and small islands and narrow seas are missing, such as the Gulf of Suez. Never use it to navigate.
