# U.S. Census Bureau

- **What:** the counties of the United States in 2020, with their names, their land and their outlines, 1:20 million: `counties.csv`
- **Made by:** the [U.S. Census Bureau](https://www.census.gov), the office that counts the people of the United States
- **License:** free to use, if you name the U.S. Census Bureau. The rules are in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Source: U.S. Census Bureau."
- **From:** [cb_2020_us_county_20m.zip](https://www2.census.gov/geo/tiger/GENZ2020/shp/cb_2020_us_county_20m.zip), one of the [cartographic boundary files](https://www.census.gov/geographies/mapping-files/time-series/geo/cartographic-boundary.html), downloaded on 26 December 2026
- **What we changed:** the program [us_election.py](../../../../../../../tools/us_election.py) turns it into a list of latitudes and longitudes, with three digits after the point. We made one area of all parts of Alaska, and we added little Kalawao County to Maui County, in Hawaii. Puerto Rico isn't in it, because the people there don't vote for a president.
- **Good to know:** the outlines are rough, and only made to draw a map of the whole country. Don't measure the land with them. For that, there is a number next to every name: the official size of the land, without the water.
