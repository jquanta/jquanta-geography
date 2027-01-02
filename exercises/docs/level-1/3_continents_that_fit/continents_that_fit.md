# Continents that fit

**Look at a map of the world. The coast of Brazil seems to fit into the coast of Africa, like two pieces of a puzzle. Were they ever one? And when did they break?**

![Brazil and Africa, with an ocean in between. The coasts look like two pieces of a puzzle. Arrows show that they move apart, very slowly](two_coasts.svg)

In 1912, Alfred Wegener gave an answer: yes, the continents were once one, and they moved. He studied the weather, not the ground, and most geologists didn't believe him. A whole continent that moves? What could push it?

He was right. Today, we measure it with satellites. The ground under your feet is on a **plate**: a piece of the hard shell of the Earth, with everything on it. All plates move, even while you read this.

- **Level:** 1, from about 13 years old
- **Geography:** plates that move, and how to measure millions of years
- **Java:** your own methods, a `for` loop, units and a map
- **You get:** the movement of ten plates, the shape of both continents, and the code for the map

**Guess first:** how long ago could you walk from Brazil to Africa: **10,000 years**, **a million years**, or **more than 100 million years** ago?

## Step 1: how wide is the ocean?

Open `exercises/src/main/java/jquanta/geography/exercises/level1/ContinentsThatFit.java`, and run it. You see both continents, as they are now. The two dots are places in your program: `BRAZIL` is the most eastern part of South America. `CAMEROON` is the corner of Africa where it could have been.

How far apart are they? A `GeoPlace` knows that the Earth is round, and has the method `distanceTo`.

<details>
<summary>Hint</summary>

```java
Length ocean = CAMEROON.distanceTo(BRAZIL);
System.out.println(ocean.getInUnit(Length.Unit.km));
```

</details>

<details>
<summary>The answer</summary>

**5,079 km.**

</details>

## Step 2: how fast do they move?

If you stand in Africa and look at Brazil, how fast does it move away? The library knows:

```java
Speed apart = SOUTH_AMERICA.speedSeenFrom(AFRICA, BRAZIL);
```

It gives a speed, but in meters per second it is a number with nine zeros. Nobody can imagine that. So finish the method `inOneYear`: how far does something with this speed go in one year?

How many centimeters is it? And how much wider does the ocean get in a life of 80 years?

<details>
<summary>Hint</summary>

A speed times a time is a length: `speed.multiply(ONE_YEAR)`. The method `centimeters` makes a number of it.

</details>

<details>
<summary>The answer</summary>

**3.1 cm** in a year, almost as fast as your fingernails grow. In 80 years, it's **2.4 meters**. That's as high as a room.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/geography/exercises/level1/ContinentsThatFitTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 3: turn back the time

Suppose the speed was always the same. Finish the method `time`: how long does it take to go this far with this speed? How long ago were the two places together?

`DeepTime.inMillionYears(time)` tells you how many million years it is.

<details>
<summary>Hint</summary>

If you ride 30 km at 15 km an hour, you need 2 hours. What did you do with 30 and 15?

</details>

<details>
<summary>The answer</summary>

**166 million years** ago, in the time of the dinosaurs. So "more than 100 million years" was the right guess.

</details>

What if you make a mistake and calculate `speed.divide(distance)`? Try it. Java stops you: that isn't a `Duration`.

## Step 4: move the continents

A plate doesn't go in a straight line. The Earth is a ball, so a plate turns around a fixed place, like a record on a record player. The library can do that: `SOUTH_AMERICA.move(BRAZIL, time)` tells you where Brazil is after that time. For the past, use a time below zero.

1. Finish the method `distance`: how far was Brazil from Cameroon, this many million years ago? Both of them move!
2. How far was it 50, 100, 150 and 200 million years ago?
3. Finish the method `closest`: try every million years from 0 to 250, and remember the best one.
4. Show the map of that moment: `map(closest()).show()`. Do the coasts fit?

<details>
<summary>Hint: the distance</summary>

```java
Duration back = DeepTime.millionYears(-millionYearsAgo);
GeoPlace brazil = SOUTH_AMERICA.move(BRAZIL, back);
// The same for Cameroon, on its own plate
```

</details>

<details>
<summary>Hint: the closest</summary>

`distance(a).lt(distance(b))` is `true` if the first one is less than the second one.

```java
int best = 0;
for (int million = 0; million <= 250; million++) {
    // Is this one closer than the best one? Then it is the best one
}
return best;
```

</details>

<details>
<summary>What the map should look like</summary>

![Africa in orange and South America in green, 161 million years ago. The east of Brazil lies in the corner of Africa, and the coasts fit almost everywhere. In the north they overlap a bit, and in the south there is a gap](together_map.png)

</details>

<details>
<summary>The answer</summary>

| Million years ago | Distance |
|---|---|
| 0 | 5,079 km |
| 50 | 3,547 km |
| 100 | 1,964 km |
| 150 | 354 km |
| 200 | 1,291 km |

The closest was **161 million years** ago, with only 78 km in between. And you used nothing but the speed of today!

</details>

Look again at 200 million years ago. The distance is larger than at 150. Did they come from the other side? No: your program pushes the continents through each other. It doesn't know that they were one piece of rock before that.

## Step 5: ask the rocks

When a continent breaks, lava comes up in the crack. Such lava has an age that you can measure. The rocks at both sides of the ocean say: it began to break around **140 million years** ago, and about **130 million years** ago, there was sea in the south.

That's later than your answer. So what do you know about the speed? Finish the method `speed`, and calculate how fast they moved on average, if they broke 130 million years ago.

<details>
<summary>The answer</summary>

**3.9 cm** a year, and not 3.1. So the continents moved faster in the past than now. A speed that stays the same for 100 million years was a bold guess. Still, you were only about a quarter wrong!

</details>

## Step 6: the mistake of Wegener

Wegener wanted proof. In his time, there was only one way to measure where Greenland was: look at the sky, and at a clock. From such measurements, he calculated that Greenland moved away from Europe with **11 meters** a year.

1. How far would Greenland go in 100 years with that speed?
2. What is the real speed? Greenland is on the plate [`NORTH_AMERICA`](https://github.com/jquanta/jquanta-geography/blob/master/lib/src/main/java/jquanta/geography/plates/TectonicPlate.java#L34), and Europe on [`EURASIA`](https://github.com/jquanta/jquanta-geography/blob/master/lib/src/main/java/jquanta/geography/plates/TectonicPlate.java#L36). Take the place `new GeoPlace(70, -22)`.

<details>
<summary>The answer</summary>

1. **1.1 km** in 100 years. You would see that on every map.
2. **1.7 cm** a year. Wegener was about 600 times too high.

The old measurements weren't good enough. The Earth turns, so if your clock is one second wrong, you think that you are 160 meters away from where you really are. Wegener knew that his number wasn't exact.

</details>

So his proof was wrong, and he was right. That happens in science. Others didn't believe him, also because he couldn't say what pushes a continent. He died in 1930 on the ice of Greenland, when he was 50. In the 1960s, the bottom of the ocean gave the real proof. In the middle of the ocean, new rock comes up, and it moves away to both sides. So the closer to the middle, the younger the rock.

## What it means for people

Where plates meet, the ground isn't quiet. They can get stuck for many years, and then suddenly jump: an earthquake. Nobody can say on which day. But the plates never stop, so in the end, it has to come loose. All around the Pacific Ocean, from Chile to California and Japan, people know that the ground will shake again. So they need houses that can stand it.

## How sure is this?

- **From real sources:** the shape of the coasts, the age of the rocks, and the movement of the plates. That movement is an average over the last few million years, and it fits what satellites measure now.
- **Our choice:** the two places. Take two others on the same coasts, and you get another answer: between about 160 and 220 million years.

**Left out:**

- **Different speeds.** You saw in step 5 that they were faster in the past.
- **Bending.** Our continents never change their shape. Real ones stretch a bit when they break.
- **The real edge.** A continent goes on under water, until the deep sea begins. We only used the coast.

The rocks say 130 to 140 million years, and your program says 161. So the answer can easily be 30 million years wrong. But 10,000 years or a million years is impossible.

## Extra challenges

**Los Angeles and San Francisco.** Los Angeles is on the plate [`PACIFIC`](https://github.com/jquanta/jquanta-geography/blob/master/lib/src/main/java/jquanta/geography/plates/TectonicPlate.java#L41), and San Francisco on `NORTH_AMERICA`. Los Angeles moves in the direction of San Francisco. When will they be neighbors? Their places are `new GeoPlace(34.05, -118.24)` and `new GeoPlace(37.77, -122.42)`.

<details>
<summary>The answer</summary>

Los Angeles comes 5.0 cm closer every year, so in about **11 million years**.

</details>

**Your own town.** How fast does it move, and in which direction? A plate has the methods `speed(place)` and `course(place)`. The course is a compass: 0 degrees is north, and 90 is east.

<details>
<summary>The answer</summary>

It depends on your plate. Amsterdam goes 2.2 cm a year to the northeast, New York 1.7 cm to the west, and Honolulu 6.9 cm to the northwest.

</details>

**The fastest one.** Go through [`TectonicPlate.ALL`](https://github.com/jquanta/jquanta-geography/blob/master/lib/src/main/java/jquanta/geography/plates/TectonicPlate.java#L47-L48). Which plate moves the fastest at its fastest place?

<details>
<summary>Hint</summary>

A plate turns around a point, so not every place on it is equally fast. Try every degree of latitude and longitude with `plate.speed(place)`, and remember the highest speed. The plate itself lies at only some of those places, but it's a good first answer.

</details>

<details>
<summary>The answer</summary>

**Nazca**, a plate under the ocean, west of South America: at most 7.7 cm a year. Then come the Pacific with 7.2 and Australia with 7.0. South America is the slowest of our ten, with at most 1.2.

Easter Island really lies on Nazca, and it moves 7.4 cm a year.

</details>

**The future.** Show the map with `map(-100)`. How wide is the ocean then?

<details>
<summary>The answer</summary>

**7,881 kilometers** in 100 million years, if nothing changes. After 50 million years, it's 6,534.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The movement of the plates:** D. Argus, R. Gordon and C. DeMets, [Geologically current motion of 56 plates relative to the no-net-rotation reference frame](https://doi.org/10.1029/2011GC003751), 2011.
- **When the continents broke:** [Southern Methodist University](https://www.smu.edu/news/research/angola-geology-reveals-ancient-africa-south-america-split), about the rocks of Angola.
- **Wegener and Greenland:** [Physical Geology](https://opentextbc.ca/physicalgeologyh5p/chapter/alfred-wegener-the-father-of-plate-tectonics/), a free book by Steven Earle. For the real speed, it gives about 2.5 cm a year. Our plates give 1.7 cm, for the east coast of Greenland.
- **The life of Wegener:** [Alfred Wegener](https://en.wikipedia.org/wiki/Alfred_Wegener) on Wikipedia.
- **The bottom of the ocean, and earthquakes:** [This Dynamic Earth](https://pubs.usgs.gov/gip/dynamic/dynamic.html), a free book of the U.S. Geological Survey. The proof is in [Developing the theory](https://pubs.usgs.gov/gip/dynamic/developing.html), and the earthquakes are in [Plate tectonics and people](https://pubs.usgs.gov/gip/dynamic/tectonics.html).
- **Your fingernails:** about 3.5 millimeters a month, from [Nail (anatomy)](https://en.wikipedia.org/wiki/Nail_(anatomy)) on Wikipedia.
- **The coasts:** made with [Natural Earth](https://www.naturalearthdata.com), free for everybody.

**Next:** [How much water is a shower?](../4_how_much_water_is_a_shower/how_much_water_is_a_shower.md), about rain on your schoolyard, and on a whole valley.
