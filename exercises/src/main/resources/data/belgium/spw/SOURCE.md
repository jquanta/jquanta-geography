# The river basins of Wallonia (SPW)

- **What:** the land around the rivers that flow to Maastricht, with its size: `meuse_basins.csv`
- **Made by:** the [Service public de Wallonie](https://geoportail.wallonie.be) (SPW), the government of the south of Belgium
- **License:** CC BY 4.0. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Source: Service public de Wallonie (SPW) - Bassins versants principaux (2020-09-09) https://geodata.wallonie.be/id/25d56977-de06-4504-9e35-ca28447c3a45"
- **From:** the [map service of Wallonia](https://geoservices.wallonie.be/arcgis/rest/services/EAU/BASSINS/MapServer/2), downloaded on 26 December 2026
- **What we changed:** the program [meuse.py](../../../../../../../tools/meuse.py) makes the outlines simpler, about 400 meters wrong at most. It puts four pieces along the Meuse together, with the name Meuse valley: Meuse amont, Hermeton, Mehaigne and Meuse aval. We left out the basins that flow to the Meuse in France, because the French numbers already have their water, and the ones that flow to it after Maastricht.
- **Good to know:** the area of the Sambre is for the whole river, 2,842 square kilometers, from [a report of Deltares](https://www.vliz.be/imisdocs/publications/39/395039.pdf). The outline only has the 1,705 in Wallonia. The hours to Maastricht are ours: see the exercise for how we chose them.
