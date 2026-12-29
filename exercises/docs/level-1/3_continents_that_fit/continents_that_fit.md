# Continents that fit

**Look at a map of the world. The coast of Brazil seems to fit into the coast of Africa, like two pieces of a puzzle. Is that an accident? And if they were one, when did they break?**

![Brazil and Africa, with an ocean of 5,079 kilometers in between. Arrows show that they move apart, 3 centimeters every year](two_coasts.svg)

In 1912, Alfred Wegener said that it was no accident. He studied the weather, not the ground, so many geologists laughed at him. A whole continent that moves? What could push it?

He was right. Today, we measure it with satellites, to the millimeter. The ground under your feet is on a **plate**: a piece of the hard shell of the Earth, with everything on it. All plates move, about as fast as your fingernails grow.

- **Level:** 1, from about 13 years old
- **Geography:** plates that move, and how to measure millions of years
- **Java:** your own methods, a `for` loop, units and a map
- **You get:** the movement of ten plates, the shape of both continents, and the code for the map

Guess first: how long ago did you need no boat to go from Brazil to Africa? 10,000 years, a million years, or 100 million years?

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

**3.1 cm** in a year, and **2.4 meters** in 80 years. That's as high as a room.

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

**166 million years** ago. It was the time of the dinosaurs.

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
2. What is the real speed? Greenland is on the plate `NORTH_AMERICA`, and Europe on `EURASIA`. Take the place `new GeoPlace(70, -22)`.

<details>
<summary>The answer</summary>

1. **1.1 km** in 100 years. You would see that on every map.
2. **1.7 cm** a year. Wegener was about 600 times too high.

The old measurements weren't good enough. The Earth turns, so if your clock is one second wrong, you think that you are 160 meters away from where you really are. Wegener knew that his number wasn't exact.

</details>

So his proof was wrong, and he was right. That happens in science. Others didn't believe him, also because he couldn't say what pushes a continent. He died in 1930 on the ice of Greenland, when he was 50. More than 30 years later, the bottom of the ocean gave the real proof: the closer to the middle, the younger the rock.

## What it means for people

Where plates meet, the ground isn't quiet. They get stuck for a hundred years, and then jump some meters in one minute: an earthquake. Nobody can say on which day. But the speed tells you how much has to come loose in the end. So people in Japan, Chile and California know that they must build houses that can shake.

## How sure is this?

- **Measured:** the shape of the coasts, and the age of the rocks.
- **From scientists:** the movement of the plates. It's an average over the last few million years, and it fits what satellites measure now.
- **Our choice:** the two places. Take two others on the same coasts, and you get another answer: between about 160 and 220 million years.
- **Left out:**
  - **The real edge.** A continent goes on under water. With that edge, the puzzle fits even better than with the coast.
  - **Bending.** When Africa broke, it also stretched a little. That's why there is a gap in the south.
  - **Different speeds.** See step 5.

## Extra challenges

- **Los Angeles and San Francisco.** Los Angeles is on the plate `PACIFIC`, and San Francisco on `NORTH_AMERICA`. Los Angeles moves in the direction of San Francisco. When will they be neighbors? Their places are `new GeoPlace(34.05, -118.24)` and `new GeoPlace(37.77, -122.42)`.
- **Your own town.** How fast does it move, and in which direction? A plate has the methods `speed(place)` and `course(place)`. The course is a compass: 0 degrees is north, and 90 is east.
- **The fastest one.** Go through `TectonicPlate.ALL`. Which plate moves the fastest at its fastest place?
- **The future.** Show the map with `map(-100)`. How wide is the ocean then?

<details>
<summary>Some answers</summary>

- **Los Angeles and San Francisco:** 5.0 cm a year, so in about 11 million years.
- **Your own town:** Amsterdam goes 2.2 cm a year to the northeast, New York 1.7 cm to the west, and Honolulu 6.9 cm to the northwest.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-geography#for-parents-and-teachers).

## Where the numbers come from

- **The movement of the plates:** D. Argus, R. Gordon and C. DeMets, [Geologically current motion of 56 plates relative to the no-net-rotation reference frame](https://doi.org/10.1029/2011GC003751), 2011.
- **When the continents broke:** [Southern Methodist University](https://www.smu.edu/news/research/angola-geology-reveals-ancient-africa-south-america-split), about the rocks of Angola.
- **Wegener and Greenland:** [Physical Geology](https://opentextbc.ca/physicalgeologyh5p/chapter/alfred-wegener-the-father-of-plate-tectonics/), a free book by Steven Earle. For the real speed, it gives about 2.5 cm a year. Our plates give 1.7 cm, for the east coast of Greenland.
- **The coasts:** made with [Natural Earth](https://www.naturalearthdata.com), free for everybody.

**Next:** [Why does the election map have one color?](../../level-2/1_election_map/election_map.md), about a map that is right, and still fools you. It is the first exercise of level 2.
