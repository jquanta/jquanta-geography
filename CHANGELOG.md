# What changed

Every version of JQuanta Geography, newest first. The version on top, with "Not released yet", is the one that is being made: add a line there for every change that you notice when you use it. Start a version with one sentence that sums it up: the page Development shows it on the line of that version.

## 0.1.0

Not released yet.

The first version, with real data and maps of the whole world.

### The exercises

- [The long way around Africa](https://jquanta.dev/geography/exercises/docs/level-1/1_around_africa/around_africa.html): the short way from Rotterdam to Singapore became dangerous. How much longer is the way around Africa, and what does it take to be there just as quickly?
- [Why does Greenland look as big as Africa?](https://jquanta.dev/geography/exercises/docs/level-1/2_greenland_and_africa/greenland_and_africa.html): measure both of them on three maps, and find out why Gerardus Mercator drew the world like this.
- [Continents that fit](https://jquanta.dev/geography/exercises/docs/level-1/3_continents_that_fit/continents_that_fit.html): move Brazil back to Africa, find out when they were one, and why nobody believed Alfred Wegener.
- [Why does the election map have one color?](https://jquanta.dev/geography/exercises/docs/level-2/1_election_map/election_map.html): the map of the American election of 2024 is nearly red, but the votes were almost equal. Make two maps that show the voters.
- [Where do you put five ambulance stations?](https://jquanta.dev/geography/exercises/docs/level-2/2_ambulance_stations/ambulance_stations.html): choose five places in Zeeland, let the computer try to beat you, and find out that the best plan isn't fair to everybody.
- [Which part of the Netherlands is below the storm?](https://jquanta.dev/geography/exercises/docs/level-2/3_below_the_storm/below_the_storm.html): take away all dikes, let the sea run over a map with real heights, and move the sea up and down with a slider.
- [How does the world vote?](https://jquanta.dev/geography/exercises/docs/level-2/4_how_the_world_votes/how_the_world_votes.html): put 171 parliaments on the map, find out why "the most common way" has two answers, and check if neighbors vote in the same way.
- [Who draws the borders?](https://jquanta.dev/geography/exercises/docs/level-2/5_who_draws_the_borders/who_draws_the_borders.html): let another party win in Iowa without changing one vote, and find out with thousands of random maps how to catch somebody who does that.
- [What can you reach in Rotterdam in 15 minutes?](https://jquanta.dev/geography/exercises/docs/level-3/1_fifteen_minutes/fifteen_minutes.html): write the algorithm of Dijkstra, let it loose on the streets of Rotterdam, on foot, by bike and by car, and close a bridge.
- [When does the rain from the Ardennes reach Maastricht?](https://jquanta.dev/geography/exercises/docs/level-3/2_rain_to_maastricht/rain_to_maastricht.html): build the flood of July 2021 from the real rain, with a few buckets with a hole, and find out how early you could have known.

### The website

- [The homepage](https://jquanta.dev/geography/) shows all exercises, and what you can do with a map of your own.
- [For teachers](https://jquanta.dev/geography/docs/for_teachers.html) shows which topics the exercises cover, and helps you choose an exercise, do it for real, and discuss it.

### The library

- `ShippingRoute` is the way of a ship over the sea: read it from a file, ask how long it is, and check that it doesn't go over land.
- `VotingArea` is a part of a country with its votes, such as a county: read a whole country from two files, and ask for its land, its outline and the votes for every candidate, or if it touches another area.
- `Parliament` is the parliament of a country, with its place, its people and its `ElectoralSystem`: one of the six families of ways to choose it.
- `Region` is a part of the Netherlands in squares of 500 by 500 meters, with the people who live there: read it from two files, and ask how far it is over land from a place to every square. `ServicePoint` is a place where help comes from, such as an ambulance station.
- `ElevationGrid` is a country in squares, with the height of the land and the people who live there: ask for the neighbors of a square, and let the water run from the open sea.
- `StreetGraph` is a city full of streets, with a `RoadSegment` for every piece of a street: read it from two files, ask who may go where, and close a street. `Isochrone` makes a map of the times that you calculated, and tells how large the area is.
- `Watershed` is the land around a river, with the rain of every hour: read it from two files, let the storm come later, or stop the rain at the hour until which you know it.
- `TectonicPlate` moves a place or a whole continent, for millions of years. Ten plates are ready. `DeepTime` counts in millions of years.
