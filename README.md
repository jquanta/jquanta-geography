# JQuanta Geography

**Find out how the world works, in Java, with real data.** Follow a ship around Africa, catch a map that lies, and find the voters behind an election map. Part of [Learn and play with science, in Java](https://jquanta.dev/).

| Exercise | Level | The question |
|---|---|---|
| [The long way around Africa](exercises/docs/level-1/1_around_africa/around_africa.md) | 1 | The short way to Asia became dangerous. How much longer is the way around Africa, and how much more fuel does it take? |
| [Why does Greenland look as big as Africa?](exercises/docs/level-1/2_greenland_and_africa/greenland_and_africa.md) | 1 | On the map, they are equally large. How many times does Greenland really fit in Africa? |
| [Continents that fit](exercises/docs/level-1/3_continents_that_fit/continents_that_fit.md) | 1 | Brazil fits into Africa, like two pieces of a puzzle. When did they break? |
| [Why does the election map have one color?](exercises/docs/level-2/1_election_map/election_map.md) | 2 | The map is nearly red, but the votes were almost equal. How do you draw voters instead of land? |
| [Where do you put five ambulance stations?](exercises/docs/level-2/2_ambulance_stations/ambulance_stations.md) | 2 | Zeeland is full of water, and an ambulance can't swim. Which five places save the most people, and is that fair? |
| [Which part of the Netherlands is below the storm?](exercises/docs/level-2/3_below_the_storm/below_the_storm.md) | 2 | Millions of people live lower than the sea. Take away all dikes: how far does the water come? |
| [How does the world vote?](exercises/docs/level-2/4_how_the_world_votes/how_the_world_votes.md) | 2 | Lists of parties are the most common way to choose a parliament. So why do most people vote in another way? |
| [Who draws the borders?](exercises/docs/level-2/5_who_draws_the_borders/who_draws_the_borders.md) | 2 | Nobody changes their vote, and still another party wins. Can you do that with a pencil, and can you catch somebody who did? |
| [What can you reach in Rotterdam in 15 minutes?](exercises/docs/level-3/1_fifteen_minutes/fifteen_minutes.md) | 3 | On foot, by bike or by car: how much of the city is yours? And what if a bridge closes? |
| [When does the rain from the Ardennes reach Maastricht?](exercises/docs/level-3/2_rain_to_maastricht/rain_to_maastricht.md) | 3 | It rains very hard in the hills of Belgium. How many hours do people in Maastricht have? |

- **Start:** open `exercises/src/main/java/jquanta/geography/exercises/level1/AroundAfrica.java` and run it. You need Java 25 or newer.
- **To check that everything works:** `./mvnw test` in a terminal, or `.\mvnw test` on Windows. You need only Java: it gets Maven for you.
- **Library:** the folder `lib` knows the routes of ships, the votes of an election, the parliaments of the world, the way over land from one place to another, the height of the land, the streets of a city, the rain around a river, and the plates that carry the continents. [JQuanta Common](https://github.com/jquanta/jquanta-common) does the math on a round Earth, and draws the maps and the charts.
- **Pages:** the [homepage](https://jquanta.dev/geography/) is `index.html`. There is also a page [for teachers](docs/for_teachers.md).
- **After changing the text:** `sh exercises/docs/make-html.sh` makes the pages again.

## Real data

All data are in `exercises/src/main/resources/data`, in a folder for each country, with a folder for each source in it. There, `SOURCE.md` tells where the data come from and what we changed, and `LICENSE.md` what you may do with them.

| Data | Country | Made by | License |
|---|---|---|---|
| [The land of the Earth, 33 countries, and the middle of 171](exercises/src/main/resources/data/world/natural-earth/SOURCE.md) | The whole world | Natural Earth | Public domain |
| [How 171 countries choose their parliament](exercises/src/main/resources/data/world/v-dem/SOURCE.md) | The whole world | V-Dem | CC BY-SA 4.0 |
| [The counties](exercises/src/main/resources/data/usa/census-bureau/SOURCE.md) | The United States | U.S. Census Bureau | Free, if you name them |
| [The votes for president in 2024](exercises/src/main/resources/data/usa/mit-election-lab/SOURCE.md) | The United States | MIT Election Data and Science Lab | CC0 1.0 |
| [The districts of Iowa](exercises/src/main/resources/data/usa/iowa-legislature/SOURCE.md) | The United States | Iowa Legislature | Public domain |
| [The height of the land](exercises/src/main/resources/data/netherlands/ahn/SOURCE.md) | The Netherlands | AHN | CC0 1.0 |
| [The people in every square](exercises/src/main/resources/data/netherlands/cbs/SOURCE.md) | The Netherlands | CBS and Kadaster | CC BY 4.0 |
| [The villages and bridges of Zeeland, and the streets of Rotterdam](exercises/src/main/resources/data/netherlands/openstreetmap/SOURCE.md) | The Netherlands | OpenStreetMap contributors | ODbL 1.0 |
| [The Meuse at Maastricht](exercises/src/main/resources/data/netherlands/rijkswaterstaat/SOURCE.md) | The Netherlands | Rijkswaterstaat | Public domain |
| [The rain of July 2021](exercises/src/main/resources/data/belgium/rmi/SOURCE.md) | Belgium | RMI, SPW, HIC and VMM | CC BY 4.0 |
| [The land around the rivers](exercises/src/main/resources/data/belgium/spw/SOURCE.md) | Belgium | Service public de Wallonie | CC BY 4.0 |
| [The Meuse at the French border](exercises/src/main/resources/data/france/hubeau/SOURCE.md) | France | Service central Vigicrues, Hub'Eau | Open Licence 2.0 |

The routes of the ships, in `exercises/src/main/resources/routes`, are our own. They are not for navigation.

## For parents and teachers

There is a solution for every exercise. To make cheating a bit less easy, they are not in this download, but on a separate branch: [`solutions`](https://github.com/jquanta/jquanta-geography/tree/solutions/exercises/src/main/java/jquanta/geography/exercises).

## Free to use

You may use, change and share the code and the texts under the [BSD 3-Clause license](LICENSE). The data have their own licenses, see the table above.
