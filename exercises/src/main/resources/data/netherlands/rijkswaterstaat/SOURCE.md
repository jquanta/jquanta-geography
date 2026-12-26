# The Meuse at Maastricht (Rijkswaterstaat)

- **What:** the water in the Meuse at Maastricht, in cubic meters per second, for every hour from 13 to 21 July 2021: `meuse_maastricht_july_2021.csv`
- **Made by:** [Rijkswaterstaat](https://www.rijkswaterstaat.nl), which takes care of the large rivers of the Netherlands
- **License:** public domain, see [LICENSE.md](LICENSE.md)
- **How to thank them:** "Source: Rijkswaterstaat."
- **From:** the [web service of Rijkswaterstaat](https://rijkswaterstaatdata.nl/waterdata/), the place `maastricht.sintpieter`, downloaded on 26 December 2026
- **What we changed:** the program [meuse.py](../../../../../../../tools/meuse.py) takes the average of the six measurements in every hour, and counts the hours from 13 July at 0:00 on the clocks in Maastricht.
- **Good to know:** all these numbers have been checked by Rijkswaterstaat. The highest one, of ten minutes, is 3,310 cubic meters per second, on 15 July at 23:10. In some reports, you find numbers from 3,260 to 3,310. Before the flood, the numbers go up and down, because of the weirs in the river.
