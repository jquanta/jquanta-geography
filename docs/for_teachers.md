# For teachers: choose a geography exercise

**Ten exercises in which students answer a question about the world, with real data and a program of their own. This page helps you choose one, prepare it and discuss it.**

**Read first:** [For teachers and parents](https://jquanta.dev/docs/for_teachers.html) has everything that is the same for every subject: how you can help, how to install it, and what the three levels mean.

**On this page:** [Where to start](#where-to-start) · [What is different in geography](#what-is-different-in-geography) · [What it covers](#what-it-covers) · [Choose an exercise](#choose-an-exercise) · [Do it for real](#do-it-for-real) · [Questions to discuss](#questions-to-discuss) · [Solutions and tests](#solutions-and-tests)

## Where to start

- **They are new to Java:** begin with [The race](https://jquanta.dev/physics/exercises/docs/level-1/1_the_race/the_race.html) in JQuanta Physics. That program is almost finished. After that, do The long way around Africa: the methods are there already, and students only fill them in.
- **They know some Java:** choose what fits your lesson. Nearly every exercise starts with a map that works.

**The maths:** level 1 needs percentages, and the cosine is given. Level 2 needs averages, percentages and a square root. Level 3 needs percentages, a little arithmetic with minutes, and patience for a long algorithm.

## What is different in geography

**The data are real.** Students work with the votes of 3,113 areas, the streets of Rotterdam and the parliaments of 171 countries. The data are in the download, and they don't change: everybody gets the same answers, also next year. [The table on GitHub](https://github.com/jquanta/jquanta-geography#real-data) shows who made them, and what you may do with them.

**Internet, only for the map behind the data.** Rotterdam is drawn on top of OpenStreetMap. Without internet, that map is missing, but the data and the answers are still right. The other nine exercises work offline after the first run.

**The program starts with a map.** Nearly every exercise opens with a map that already works. Students fill in the methods, and the map changes. So they see at once if something is wrong.

**The answer is never the end.** Every exercise closes with "What it means for people" and "How sure is this?". There, students read what comes from a source, what we chose ourselves, and what we left out. That is often the best part to talk about.

## What it covers

The topics in this table are close to those of the [IB Diploma](https://ibo.org/contentassets/5895a05412144fe890312bad52b17044/geography-sl-hl-2017-en.pdf), because schools in many countries use it. Your own curriculum may put them in another order. An exercise shows one part of a topic, and doesn't replace a chapter.

| Topic | Exercises | In the library |
|---|---|---|
| Maps, and how they can fool you | [Why does Greenland look as big as Africa?](../exercises/docs/level-1/2_greenland_and_africa/greenland_and_africa.md), [Why does the election map have one color?](../exercises/docs/level-2/1_election_map/election_map.md) | `VotingArea`. The maps are in JQuanta Common |
| Politics, elections and power | [How does the world vote?](../exercises/docs/level-2/4_how_the_world_votes/how_the_world_votes.md), [Who draws the borders?](../exercises/docs/level-2/5_who_draws_the_borders/who_draws_the_borders.md), [The same votes, another parliament](../exercises/docs/level-2/6_another_parliament/another_parliament.md), [How strong is Luxembourg in the European Union?](../exercises/docs/level-3/2_how_strong_is_luxembourg/how_strong_is_luxembourg.md), [Why does the election map have one color?](../exercises/docs/level-2/1_election_map/election_map.md) | `Parliament`, `ElectoralSystem`, `VotingArea`. The rules for the seats are in JQuanta Maths |
| Where people live | [Why does the election map have one color?](../exercises/docs/level-2/1_election_map/election_map.md) | `VotingArea` |
| Cities and transport | [What can you reach in Rotterdam in 15 minutes?](../exercises/docs/level-3/1_fifteen_minutes/fifteen_minutes.md) | `StreetGraph`, `TravelMode`, `Isochrone`, `ServicePoint` |
| Trade, and how places depend on each other | [The long way around Africa](../exercises/docs/level-1/1_around_africa/around_africa.md), [How strong is Luxembourg in the European Union?](../exercises/docs/level-3/2_how_strong_is_luxembourg/how_strong_is_luxembourg.md) | `ShippingRoute` |
| Rivers and rain | [How much water is a shower?](../exercises/docs/level-1/4_how_much_water_is_a_shower/how_much_water_is_a_shower.md) | The types `Area`, `Length` and `Volume` are in DJUnits |
| Plates that move, and how science changes its mind | [Continents that fit](../exercises/docs/level-1/3_continents_that_fit/continents_that_fit.md) | `TectonicPlate`, `DeepTime` |
| **Not yet** | Migration, food and health, tourism, resources, rich and poor countries, deserts and other extreme places, volcanoes. For earthquakes, there is [Where was the earthquake?](https://jquanta.dev/physics/exercises/docs/level-2/15_where_was_the_earthquake/where_was_the_earthquake.html) in JQuanta Physics |  |

**In JQuanta Climate:** [Which part of the Netherlands is below the storm?](https://jquanta.dev/climate/exercises/docs/level-2/2_below_the_storm/below_the_storm.html) and [When does the rain from the Ardennes reach Maastricht?](https://jquanta.dev/climate/exercises/docs/level-3/4_rain_to_maastricht/rain_to_maastricht.html) They are about coasts, rivers and floods, and they were here before, so there is a gap in the numbers of level 2. How much water is a shower? is a short exercise to begin with.

**In JQuanta Health:** [Where do you put five ambulance stations?](https://jquanta.dev/health/exercises/docs/level-2/3_ambulance_stations/ambulance_stations.html) was here before as well. It is about where people live, and how far they are from help. The long way around Africa is a good start for it: in both, you have to go around.

## Choose an exercise

Short on time? After the step in the last column, students have the answer to the main question.

### Level 1: from about 13 years old

| Exercise | Geography | Java | Stop after |
|---|---|---|---|
| [1. The long way around Africa](../exercises/docs/level-1/1_around_africa/around_africa.md) | Trade routes, canals and straits, distances on a round Earth | Methods, a `for` loop, units, a chart | Step 3 |
| [2. Why does Greenland look as big as Africa?](../exercises/docs/level-1/2_greenland_and_africa/greenland_and_africa.md) | Latitude, projections, which map fits which question | A loop in a loop, counting, a chart. The cosine is given | Step 4 |
| [3. Continents that fit](../exercises/docs/level-1/3_continents_that_fit/continents_that_fit.md) | Plates, their speed, and how to measure millions of years | Methods, a `for` loop, units, a map | Step 4 |
| [4. How much water is a shower?](../exercises/docs/level-1/4_how_much_water_is_a_shower/how_much_water_is_a_shower.md) | Rain, river basins, from millimeters to cubic meters | Methods of one line, units, a chart | Step 3 |

### Level 2: from about 15 years old

| Exercise | Geography | Java | Stop after |
|---|---|---|---|
| [1. Why does the election map have one color?](../exercises/docs/level-2/1_election_map/election_map.md) | Maps with data, land and people | A list of objects, adding up with a condition | Step 3 |
| [4. How does the world vote?](../exercises/docs/level-2/4_how_the_world_votes/how_the_world_votes.md) | Electoral systems, countries and people, patterns on a map | A list of objects, an `enum`, the nearest one, chance | Step 3 |
| [5. Who draws the borders?](../exercises/docs/level-2/5_who_draws_the_borders/who_draws_the_borders.md) | Districts, gerrymandering, how to measure if it is fair | Maps, sets, a queue, a search with random steps | Step 3 |
| [6. The same votes, another parliament](../exercises/docs/level-2/6_another_parliament/another_parliament.md) | From votes to seats, thresholds, regions | Choosing from a list with a rule, a library, a chart | Step 2 |

### Level 3: from about 17 years old

| Exercise | Geography | Java | Stop after |
|---|---|---|---|
| [1. What can you reach in Rotterdam in 15 minutes?](../exercises/docs/level-3/1_fifteen_minutes/fifteen_minutes.md) | Time instead of distance, what is close to home, what a bridge does | A graph, a priority queue, the algorithm of Dijkstra | Step 3 |
| [2. How strong is Luxembourg in the European Union?](../exercises/docs/level-3/2_how_strong_is_luxembourg/how_strong_is_luxembourg.md) | How countries share power, small and large countries | Sets, all groups that are possible, loops in loops | Step 4 |

**Do these first:** it helps to do

- The long way around Africa before Why does Greenland look as big as Africa?
- The long way around Africa before Continents that fit, if distances on a round Earth are new
- Why does Greenland look as big as Africa? before Why does the election map have one color? Both are about maps that fool you
- Why does the election map have one color? before Who draws the borders? They use the same counties and the same votes
- [Who won the vote?](https://jquanta.dev/maths/exercises/docs/level-2/8_who_won_the_vote/who_won_the_vote.html), in JQuanta Maths, before or after How does the world vote? It is about the math behind the rules, also those of The same votes, another parliament
- How does the world vote? before The same votes, another parliament. First the families of rules, and then what they do
- The same votes, another parliament before How strong is Luxembourg in the European Union?
- How much water is a shower? before [When does the rain from the Ardennes reach Maastricht?](https://jquanta.dev/climate/exercises/docs/level-3/4_rain_to_maastricht/rain_to_maastricht.html), in JQuanta Climate
- [The bridges of Königsberg](https://jquanta.dev/maths/exercises/docs/level-3/1_the_bridges/the_bridges.html), in JQuanta Maths, before What can you reach in Rotterdam in 15 minutes?, if networks are new

## Do it for real

| Exercise | What you do | What you need |
|---|---|---|
| The long way around Africa | Pull a string tight over a globe, from Rotterdam to Singapore. Then lay it along the way of the ship | A globe, string |
| Why does Greenland look as big as Africa? | Draw a face on an orange, peel it, and press the peel flat | Oranges, a pen |
| Continents that fit | Cut Africa and South America out of a paper map, and fit them. Then push them over the table, one millimeter for every million years | An old map, scissors |
| How much water is a shower? | Put a straight glass outside when it rains, and measure the millimeters. Then measure your schoolyard or a roof, and calculate how much water came down | A glass with straight sides, a ruler, a tape measure, rain |
| Why does the election map have one color? | Vote about something small, such as a snack. Give one group nearly all the floor, and the others one corner. Then compare the floor with the votes | Tape, a floor |
| How does the world vote? | Vote for a snack in groups of five, with three snacks to choose from. First, the most votes win in every group. Then count all votes together, and divide the snacks by them | Paper, pens, snacks |
| Who draws the borders? | Sit in rows, and give everybody a red or a blue card: 9 red and 6 blue. Let two teams divide the same 15 people in 3 districts of 5, with a rope, each for their own color | Cards, a long rope |
| The same votes, another parliament | Vote for a snack. Divide 10 snacks by the votes, and then 11. Try it with the largest remainder, and one by one. Does anybody lose a snack? | Paper, pens, snacks |
| What can you reach in Rotterdam in 15 minutes? | Walk for five minutes from school, each group in another direction. Draw where everybody was on one map | A map, a stopwatch |
| How strong is Luxembourg in the European Union? | Six students are the council of 1958, with cards of 4, 4, 4, 2, 2 and 1. Vote about ten questions, with 12 votes needed. After each vote, ask: who could have changed it alone? | Cards |

**Take care:** walk for What can you reach in Rotterdam in 15 minutes? in groups, on streets that students know.

Some of these questions are about real people. In the flood of 2021, many people died, and others lost their homes. In the Red Sea, attacks killed people on ships. Somebody in your class may know such a story from close by. So tell students in advance what the exercise is about.

The four exercises about elections aren't about who should have won. They work the same with any country and any party. In Who draws the borders?, students draw a map for Kamala Harris, only because Donald Trump wins all four real districts already. In How does the world vote?, the list of countries is the one of V-Dem. Students may come from a place that is missing, or about which people disagree. So tell them that this list doesn't choose a side. How strong is Luxembourg in the European Union? shows how much each country has to say, and not if the European Union is a good idea.

## Questions to discuss

**Guess, and then be surprised**

- **The long way around Africa, step 5:** the ship goes 1.42 times as fast. Why does it need 2.83 times as much fuel for the whole trip?
- **Why does Greenland look as big as Africa?, step 5:** why can't you find the North Pole on this map?
- **Continents that fit, step 4:** your program doesn't stop when the continents touch. What else does it not know?
- **How much water is a shower?, step 3:** a layer of not even 20 centimeters. How can that be more than 50,000 swimming pools?
- **How does the world vote?, step 3:** nearly half of these people live under "the most votes win". How many of them live in one single country?
- **Who draws the borders?, step 5:** Harris has 43% of the votes. Why does she win nothing on nearly every random map?
- **The same votes, another parliament, step 6:** there is one seat more to give away. How can a party lose one?
- **What can you reach in Rotterdam in 15 minutes?, step 3:** a bike is 3 times as fast. Why do you get about 8 times as much of the city?
- **How strong is Luxembourg in the European Union?, step 3:** its part of the votes went down. Why did its power go up?

**Can you trust the map?**

- **Continents that fit, step 6:** Wegener had the right idea, with a wrong number. When may you believe somebody like that?
- **Why does Greenland look as big as Africa?, step 6:** which map would you hang in your classroom, and why?
- **Why does the election map have one color?, step 5:** every color on the first map is right. Can a map with only right colors still give you a wrong idea?
- **Why does the election map have one color?, step 3:** find a map in the news. Does the color stand for land, or for people?
- **How does the world vote?, step 4:** would you have seen that neighbors look like each other, without counting? And could you have been wrong?
- **Who draws the borders?, step 4:** the efficiency gap calls an honest map suspicious. Is it a bad measure, or does it measure something else?
- **The same votes, another parliament, step 2:** would the same people have voted in the same way with Dutch rules? What does this table tell you, and what not?

**What would you choose?**

- **The long way around Africa, step 6:** you are the captain. Do you choose the short way, the fast way, or the way with the least fuel? Who has to agree?
- **How does the world vote?, step 3:** you start a new country. Which of the six ways do you choose, and what do you lose with it?
- **Who draws the borders?, step 5:** who should draw the borders: politicians, judges, a group of citizens, or a computer?
- **The same votes, another parliament, step 3:** should a parliament have a threshold? Who is happy with it, and who isn't?
- **What can you reach in Rotterdam in 15 minutes?, step 6:** the bridge has to close for a repair. Whom do you help, and how?
- **How strong is Luxembourg in the European Union?, step 6:** should every person count the same, or every country?

## Solutions and tests

The complete programs are on the branch `solutions`: [see the solutions](https://github.com/jquanta/jquanta-geography/tree/solutions/exercises/src/main/java/jquanta/geography/exercises), in a folder for each level, [see their tests](https://github.com/jquanta/jquanta-geography/tree/solutions/exercises/src/test/java/jquanta/geography/exercises), or [download everything](https://github.com/jquanta/jquanta-geography/archive/refs/heads/solutions.zip) to run them yourself.

**Tests for students:** every exercise comes with tests for the methods that students fill in. They switch them on themselves.
