# V-Dem

- **What:** how 171 countries chose their parliament in the last election until 2025, in six families: `systems.csv`. If a parliament has two houses, it is the lower house, such as the House of Commons
- **Made by:** [V-Dem](https://www.v-dem.net), Varieties of Democracy, a project of thousands of experts, led by the University of Gothenburg in Sweden
- **License:** CC BY-SA 4.0. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Source: V-Dem, Varieties of Democracy." Coppedge, Michael, and others, 2026: V-Dem Country-Year Dataset v16, [doi.org/10.23696/vdemds26](https://doi.org/10.23696/vdemds26)
- **From:** [version 16](https://github.com/vdeminstitute/vdemdata), the column `v2elloelsy`, downloaded on 28 December 2026
- **What we changed:**
  - The program [electoral_systems.py](../../../../../../../tools/electoral_systems.py) takes the last election of every country, and puts the 13 groups of V-Dem in six families.
  - Honduras and Iraq are in the family of the lists. V-Dem has them in another one, but [IDEA](https://www.idea.int/node/137427) says so about Honduras, and the [Arab Center](https://www.dohainstitute.org/en/PoliticalStudies/Pages/iraq-parliamentary-elections-2025.aspx) about the election of 2025 in Iraq.
  - Singapore is in the family where the most votes win. V-Dem puts it with the two rounds, because it mixes two ways, but there is only [one round](https://en.wikipedia.org/wiki/General_elections_in_Singapore).
  - Zanzibar is left out, because it is a part of Tanzania.
- **Which countries are missing:** the ones without a number at V-Dem. Some of them never had an election with voters for the whole parliament, such as China and Saudi Arabia. Very small countries are missing as well.
- **Good to know:** this is the list of V-Dem. It includes places such as Kosovo, Palestine, Somaliland and Taiwan. Not everybody agrees about who is a country, and we don't choose a side. Experts can also disagree about a family. Look it up again if you need to be sure about one country.
