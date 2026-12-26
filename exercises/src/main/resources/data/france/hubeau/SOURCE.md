# The Meuse at Chooz (Hub'Eau)

- **What:** the water in the Meuse where it leaves France, in cubic meters per second, on average for every day from 12 to 21 July 2021: `meuse_chooz_july_2021.csv`
- **Made by:** the Service central Vigicrues, which watches the rivers of France. [Hub'Eau](https://hubeau.eaufrance.fr) shares the numbers
- **License:** Open Licence, see [the rules of Hub'Eau](https://hubeau.eaufrance.fr/page/conditions-generales). The full text of version 2.0 is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Source: Service central Vigicrues, Hub'Eau, July 2021."
- **From:** the [Hydrométrie service](https://hubeau.eaufrance.fr/page/api-hydrometrie) of Hub'Eau, the station `B720000002`, downloaded on 26 December 2026
- **What we changed:** the program [meuse.py](../../../../../../../tools/meuse.py) turns liters into cubic meters, without decimals.
- **Good to know:** these are averages of a whole day. The highest moment was a bit higher than the highest day.
