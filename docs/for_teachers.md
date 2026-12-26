# For teachers: choose a geography exercise

**Seven exercises in which students answer a question about the world, with real data and a program of their own. This page helps you choose one, prepare it and discuss it.**

**Read first:** [For teachers](https://jquanta.dev/docs/for_teachers.html) tells you what is the same for every subject: how an exercise works, and what your school computers need.

**On this page:** [What is different in geography](#what-is-different-in-geography) · [Choose an exercise](#choose-an-exercise) · [Do it for real](#do-it-for-real) · [Questions to discuss](#questions-to-discuss) · [Solutions and tests](#solutions-and-tests)

## What is different in geography

**The data are real.** Students work with the votes of 3,113 areas, the streets of Rotterdam and the rain of July 2021. The data are in the download, so after the first run, nobody needs internet. [The table on GitHub](https://github.com/jquanta/jquanta-geography#real-data) shows who made them, and what you may do with them.

**The program starts with a map.** Every exercise opens with a map that already works. Students fill in the methods, and the map changes. So they see at once if something is wrong.

**The answer is never the end.** Every exercise closes with "What it means for people" and "How sure is this?". There, students read what comes from a source, what we chose ourselves, and what we left out. That is often the best part to talk about.

## Choose an exercise

Short on time? After the step in the last column, students have the answer to the main question.

### Level 1: from about 13 years old

| Exercise | Geography | Java | Stop after |
|---|---|---|---|
| [1. The long way around Africa](../exercises/docs/level-1/1_around_africa/around_africa.md) | Trade routes, canals and straits, distances on a round Earth | Methods, a `for` loop, units, a chart | Step 3 |
| [2. Why does Greenland look as big as Africa?](../exercises/docs/level-1/2_greenland_and_africa/greenland_and_africa.md) | Latitude, projections, which map fits which question | A loop in a loop, counting, a chart. The cosine is given | Step 4 |

### Level 2: from about 15 years old

| Exercise | Geography | Java | Stop after |
|---|---|---|---|
| [1. Why does the election map have one color?](../exercises/docs/level-2/1_election_map/election_map.md) | Maps with data, land and people | A list of objects, adding up with a condition | Step 3 |
| [2. Where do you put five ambulance stations?](../exercises/docs/level-2/2_ambulance_stations/ambulance_stations.md) | Where people live, distance to help, water in the way | A method that takes a method, searching for the best, averages | Step 3 |
| [3. Which part of the Netherlands is below the storm?](../exercises/docs/level-2/3_below_the_storm/below_the_storm.md) | The height of land and sea, the rising sea, dikes | A set, a queue, letting water run over a map | Step 3 |

### Level 3: from about 17 years old

| Exercise | Geography | Java | Stop after |
|---|---|---|---|
| [1. What can you reach in Rotterdam in 15 minutes?](../exercises/docs/level-3/1_fifteen_minutes/fifteen_minutes.md) | Time instead of distance, what is close to home, what a bridge does | A graph, a priority queue, the algorithm of Dijkstra | Step 3 |
| [2. When does the rain from the Ardennes reach Maastricht?](../exercises/docs/level-3/2_rain_to_maastricht/rain_to_maastricht.md) | River basins, why a flood comes later than the rain | Lists of numbers, a model with buckets, finding the best value | Step 4 |

**They are new to Java:** begin with [The race](https://jquanta.dev/physics/exercises/docs/level-1/1_the_race/the_race.html) in JQuanta Physics. That program is almost finished. After that, do The long way around Africa: the methods are there already, and students only fill them in.

**Do these first:** it helps to do

- The long way around Africa before Why does Greenland look as big as Africa?
- Why does Greenland look as big as Africa? before Why does the election map have one color? Both are about maps that fool you
- Where do you put five ambulance stations? before What can you reach in Rotterdam in 15 minutes?
- [The bridges of Königsberg](https://jquanta.dev/maths/exercises/docs/level-3/1_the_bridges/the_bridges.html), in JQuanta Maths, before What can you reach in Rotterdam in 15 minutes?, if networks are new

## Do it for real

| Exercise | What you do | What you need |
|---|---|---|
| The long way around Africa | Pull a string tight over a globe, from Rotterdam to Singapore. Then lay it along the way of the ship | A globe, string |
| Why does Greenland look as big as Africa? | Draw a face on an orange, peel it, and press the peel flat | Oranges, a pen |
| Why does the election map have one color? | Vote about something small, such as a snack. Give one group nearly all the floor, and the others one corner. Then compare the floor with the votes | Tape, a floor |
| Where do you put five ambulance stations? | Choose two places in school for the first aid kit. Walk, and measure who is the farthest away | A map of the school, a stopwatch |
| Which part of the Netherlands is below the storm? | Make a landscape with a deep hole behind a wall. Fill the tray with water, slowly, and see when the hole gets wet | A tray, clay, water |
| What can you reach in Rotterdam in 15 minutes? | Walk for five minutes from school, each group in another direction. Draw where everybody was on one map | A map, a stopwatch |
| When does the rain from the Ardennes reach Maastricht? | Make a small hole in a cup, pour water in it all at once, and write down every ten seconds how much came out | Cups, a measuring jug, a stopwatch |

**Take care:** walk for What can you reach in Rotterdam in 15 minutes? in groups, on streets that students know.

Some of these questions are about real people. In the floods of 1953 and 2021, many people died, and others lost their homes. In the Red Sea, attacks killed people on ships. Somebody in your class may know such a story from close by. So tell students in advance what the exercise is about.

The election map isn't about who should have won. The exercise works the same with any country and any party: is the color about land, or about people?

## Questions to discuss

**Guess, and then be surprised**

- **The long way around Africa, step 5:** the ship goes 1.42 times as fast. Why does it need 2.83 times as much fuel for the whole trip?
- **Why does Greenland look as big as Africa?, step 5:** why can't you find the North Pole on this map?
- **Which part of the Netherlands is below the storm?, step 2:** why does one meter matter so much here, and hardly in a country with mountains?
- **What can you reach in Rotterdam in 15 minutes?, step 3:** a bike is 3 times as fast. Why do you get about 8 times as much of the city?
- **When does the rain from the Ardennes reach Maastricht?, step 1:** the rain had two tops. Where did the second top of the river go?

**Can you trust the map?**

- **Why does Greenland look as big as Africa?, step 6:** which map would you hang in your classroom, and why?
- **Why does the election map have one color?, step 5:** every color on the first map is right. Can a map with only right colors still give you a wrong idea?
- **Why does the election map have one color?, step 3:** find a map in the news. Does the color stand for land, or for people?
- **Which part of the Netherlands is below the storm?, step 5:** the real flood was about ten times smaller. Is our map wrong, or does it answer another question?
- **When does the rain from the Ardennes reach Maastricht?, step 4:** the total is right, but the parts aren't. When is a model like this good enough?

**What would you choose?**

- **The long way around Africa, step 6:** you are the captain. Do you choose the short way, the fast way, or the way with the least fuel? Who has to agree?
- **Where do you put five ambulance stations?, step 6:** three plans, and each one wins at its own game. Which one is fair? Who should decide?
- **What can you reach in Rotterdam in 15 minutes?, step 6:** the bridge has to close for a repair. Whom do you help, and how?
- **When does the rain from the Ardennes reach Maastricht?, step 7:** you have money for a better warning, or for more room for the river. What do you choose?

## Solutions and tests

The complete programs are on a separate branch on GitHub, with the name `solutions`.

- [See the solutions](https://github.com/jquanta/jquanta-geography/tree/solutions/exercises/src/main/java/jquanta/geography/exercises), in a folder for each level
- [See their tests](https://github.com/jquanta/jquanta-geography/tree/solutions/exercises/src/test/java/jquanta/geography/exercises)
- [Download everything with the solutions](https://github.com/jquanta/jquanta-geography/archive/refs/heads/solutions.zip), to run them yourself

The tests only fit our own programs, because students choose their own names for methods.
