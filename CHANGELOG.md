# What changed

Every version of JQuanta Geography, newest first. The version on top, with "Not released yet", is the one that is being made: add a line there for every change that you notice when you use it. Start a version with one sentence that sums it up: the page Development shows it on the line of that version.

## 0.2.0

Not released yet.

Two exercises about votes and power.

### The exercises

- [The same votes, another parliament](https://jquanta.dev/geography/exercises/docs/level-2/6_another_parliament/another_parliament.html): count the British votes of 2024 with the rules of the Netherlands, Germany, Denmark, Spain and Scotland, and let a party lose a seat because the parliament grows.
- [How strong is Luxembourg in the European Union?](https://jquanta.dev/geography/exercises/docs/level-3/2_how_strong_is_luxembourg/how_strong_is_luxembourg.html): count how often a country really decides, in 1958 and today, and find out who can say no.
- The exercises use JQuanta Maths now, for the rules of these votes.
- On many exercise pages, the names of data and of ready-made code are links now. One click shows you the numbers or the code on GitHub.
- All exercises are clearer now. Each one starts with a question that you can guess, and ends with how sure the answer is. Every extra challenge has an answer, with new ones such as a neat map that is still unfair, a new country in the European Union that makes Luxembourg stronger, and what a threshold does to a parliament.
- Seven pictures don't give away the answer anymore, or are easier to read.

### Uses

- JQuanta Common 0.7.0. The maps and charts work as before.

## 0.1.0 (29 December 2026)

The first version, with real data and maps of the whole world.

### The exercises

- [The long way around Africa](https://jquanta.dev/geography/exercises/docs/level-1/1_around_africa/around_africa.html): the short way from Rotterdam to Singapore became dangerous. How much longer is the way around Africa, and what does it take to be there just as quickly?
- [Why does Greenland look as big as Africa?](https://jquanta.dev/geography/exercises/docs/level-1/2_greenland_and_africa/greenland_and_africa.html): measure both of them on three maps, and find out why Gerardus Mercator drew the world like this.
- [Continents that fit](https://jquanta.dev/geography/exercises/docs/level-1/3_continents_that_fit/continents_that_fit.html): move Brazil back to Africa, find out when they were one, and why nobody believed Alfred Wegener.
- [How much water is a shower?](https://jquanta.dev/geography/exercises/docs/level-1/4_how_much_water_is_a_shower/how_much_water_is_a_shower.html): turn millimeters of rain into bathtubs and swimming pools, for a schoolyard and for the valley of the Vesdre in July 2021.
- [Why does the election map have one color?](https://jquanta.dev/geography/exercises/docs/level-2/1_election_map/election_map.html): the map of the American election of 2024 is nearly red, but the votes were almost equal. Make two maps that show the voters.
- [How does the world vote?](https://jquanta.dev/geography/exercises/docs/level-2/4_how_the_world_votes/how_the_world_votes.html): put 171 parliaments on the map, find out why "the most common way" has two answers, and check if neighbors vote in the same way.
- [Who draws the borders?](https://jquanta.dev/geography/exercises/docs/level-2/5_who_draws_the_borders/who_draws_the_borders.html): let another party win in Iowa without changing one vote, and find out with thousands of random maps how to catch somebody who does that.
- [What can you reach in Rotterdam in 15 minutes?](https://jquanta.dev/geography/exercises/docs/level-3/1_fifteen_minutes/fifteen_minutes.html): write the algorithm of Dijkstra, let it loose on the streets of Rotterdam, on foot, by bike and by car, and close a bridge.
- Two exercises about floods are now in [JQuanta Climate](https://jquanta.dev/climate/), with their data and their part of the library: Which part of the Netherlands is below the storm?, and When does the rain from the Ardennes reach Maastricht? The old links still work.
- Where do you put five ambulance stations? is now in [JQuanta Health](https://jquanta.dev/health/), a new part about public health. The old address leads you there. The long way around Africa shows you how to go on.

### The website

- [The homepage](https://jquanta.dev/geography/) shows all exercises, and what you can do with a map of your own.
- [For teachers](https://jquanta.dev/geography/docs/for_teachers.html) shows which topics the exercises cover, and helps you choose an exercise, do it for real, and discuss it.

### The library

- `ShippingRoute` is the way of a ship over the sea: read it from a file, ask how long it is, and check that it doesn't go over land.
- `VotingArea` is a part of a country with its votes, such as a county: read a whole country from two files, and ask for its land, its outline and the votes for every candidate, or if it touches another area.
- `Parliament` is the parliament of a country, with its place, its people and its `ElectoralSystem`: one of the six families of ways to choose it.
- `ServicePoint` is a place where people get help or service, such as a school or a doctor.
- `StreetGraph` is a city full of streets, with a `RoadSegment` for every piece of a street: read it from two files, ask who may go where, and close a street. `Isochrone` makes a map of the times that you calculated, and tells how large the area is.
- `TectonicPlate` moves a place or a whole continent, for millions of years. Ten plates are ready. `DeepTime` counts in millions of years.
