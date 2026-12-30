# Why does Greenland look as big as Africa?

**On many maps of the world, Greenland looks as large as Africa. It isn't, by far. Why would anybody draw a map like that?**

![Two pictures next to each other. Left, on the map, Greenland and Africa are equally large. Right, in reality, there is only a question mark](two_sizes.svg)

Look at a map of the world on the wall of a classroom, or online. In the north lies Greenland, white and enormous. It is an island with a lot of ice and about 57,000 people. Africa is a continent with 54 countries. On the map, they look equally large.

In this exercise, you measure both of them, on the map and on the real Earth. And you find out that the man who made this map did it on purpose, and had a very good reason.

- **Level:** 1, from about 13 years old
- **Geography:** maps, latitude, and how to make a round Earth flat
- **Java:** a loop in a loop, counting, methods of your own and a chart
- **You get:** the outlines of Greenland and Africa, three ways to make the Earth flat, and the code for the map

## The geography: you can't flatten a ball

Peel an orange, and try to press the peel flat on the table. It tears. The Earth is round too, so nobody can make a flat map that is right about everything. You always have to stretch something.

A way to make the Earth flat is called a **projection**. There are hundreds of them. Three of them are in your program:

- **Mercator:** made by Gerardus Mercator in 1569. Many maps online still use it.
- **Equal area:** every country gets the right size, compared with the others.
- **Equirectangular:** a simple one. Every degree is equally long on the map.

The **latitude** tells how far north or south a place is: 0 degrees at the equator, and 90 degrees at the North Pole.

**Guess first:** how many times does Greenland fit in Africa: **once**, **5 times** or **14 times**?

## Step 1: look at the map

Open `exercises/src/main/java/jquanta/geography/exercises/level1/GreenlandAndAfrica.java` and run it. Greenland is red, and Africa is blue.

1. How many times does Greenland fit in Africa on the map of Mercator? You only have to look.
2. Press the button `Equal area`. And now?
3. What happens to the shape of Greenland?

<details>
<summary>What the map should look like</summary>

![A map of the whole world. Greenland, in red at the top, looks a bit larger than Africa, in blue in the middle](mercator_map.png)

With the button `Equal area`:

![The same world on another map. Africa is long and very large. Greenland is a small flat patch at the top](equal_area_map.png)

</details>

<details>
<summary>The answer</summary>

1. About once. Greenland even looks a bit larger.
2. Now it fits many times.
3. It gets flat and wide. And Africa gets too long. The sizes are right now, but the shapes are wrong.

</details>

## Step 2: how large are they really?

[`GREENLAND`](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/world/natural-earth/greenland.csv) and [`AFRICA`](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/world/natural-earth/africa.csv) are areas on the round Earth, so no map can fool them. `GREENLAND.area()` gives you the real size.

1. Print both sizes. The method `squareKilometers` is ready for you, to print them nicely.
2. Finish the method `timesAsLarge`. How many times does Greenland fit in Africa?

<details>
<summary>Hint</summary>

How many times does 5 fit in 20? You divide. With units it works the same, and `.si` makes a plain number of it:

```java
return large.divide(small).si;
```

</details>

<details>
<summary>The answer</summary>

1. Greenland is **2.19 million square kilometers**, and Africa **29.98 million**.
2. **13.7 times**, so almost 14. Was your guess close?

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/geography/exercises/level1/GreenlandAndAfricaTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 3: put squared paper on the map

How large is Greenland *on the map*? You could print the map on squared paper, and count the squares in Greenland. Your program does that for you, with 394,000 squares.

Finish the method `countSquares`. It goes over the whole map, square by square. For each square, it asks which place on Earth is in the middle of it. Is that place in this land? Then count it.

1. How many squares are in Greenland on the map of Mercator, and how many in Africa? Which one is larger?
2. Do the same with `EQUAL_AREA`. How many times does Greenland fit in Africa now?

<details>
<summary>Hint: all the squares</summary>

On the map, x goes to the right and y goes up. The point (0, 0) is in the middle of the map. So x starts at the left side, `-map.width() / 2`, and half a square further is the middle of the first square:

```java
double left = -map.width() / 2 + SIDE / 2;
double bottom = -map.height() / 2 + SIDE / 2;
for (double x = left; x < map.width() / 2; x += SIDE) {
    for (double y = bottom; y < map.height() / 2; y += SIDE) {
        // Look at the square with (x, y) in the middle
    }
}
```

The second loop is inside the first one. So for every x, it goes through all the y's.

</details>

<details>
<summary>Hint: one square</summary>

```java
MapProjection.Point point = new MapProjection.Point(x, y);
GeoPlace place = map.toPlace(point);
```

And `land.contains(place)` is true if the place is in the land.

</details>

<details>
<summary>The answer</summary>

1. **8,919 squares** in Greenland, and **8,230 squares** in Africa. On this map, Greenland is the largest!
2. 519 and 7,378 squares. Greenland fits **14.2 times**. That's almost the 13.7 of step 2. It isn't exactly the same, because you count whole squares, and some of them are half in the sea.

</details>

## Step 4: how much too large?

At the equator, the map of Mercator is right. So let's use the size of a square there. Your squares have a side of 0.01, and on these maps, 1 is as long as the radius of the Earth: 6371 kilometers.

1. Finish the method `areaOnMap`. It gives the size of a number of squares together. How large is one square?
2. How large does Greenland look on the map, in square kilometers? How many times too large is that?
3. And Africa?

<details>
<summary>Hint</summary>

`GeoPlace.EARTH_RADIUS.scaleBy(SIDE)` is the side of one square: 0.01 times the radius of the Earth. A side times a side is the area of a square: `side.multiply(side)`. And `scaleBy` works for an area too.

For "how many times too large", you already have a method: `timesAsLarge`.

</details>

<details>
<summary>The answer</summary>

1. 4,059 square kilometers. That's 64 by 64 kilometers.
2. 36.20 million square kilometers. That's **16.5 times too large**.
3. 33.41 million, only **1.1 times** too large.

So the map doesn't lie about Africa. It lies about Greenland.

</details>

## Step 5: the higher, the larger

Why Greenland? Walk around the Earth along the equator, and you go 40,000 kilometers. At a latitude of 60 degrees, one time around is only half as long. But on the map of Mercator, both lines are equally long. So there, everything is drawn 2 times too wide.

Mercator didn't want to change the shapes. So he also made everything 2 times too high. 2 times too wide and 2 times too high: that's 2 × 2 = 4 times too large.

1. Finish the method `timesTooLarge`. How many times too large is the land at 45 degrees? And at 72 degrees, in the middle of Greenland?
2. Draw a chart, from the equator to 80 degrees.
3. The North Pole is at 90 degrees. Where is it on the map of Mercator?

<details>
<summary>Hint: the cosine</summary>

How long is one time around the Earth at another latitude? The **cosine** tells you: it is 1 at the equator, 0.5 at 60 degrees and 0 at the pole. Java wants the angle in radians, so:

```java
double partOfEquator = Math.cos(Math.toRadians(latitude));
double tooWide = 1 / partOfEquator;
```

It is just as much too high as it is too wide.

</details>

<details>
<summary>Hint: the chart</summary>

```java
SimpleChart chart = new SimpleChart("Times too large");
chart.setXAxis("Latitude (degrees)");
chart.setYAxis("Times too large");
for (int latitude = 0; latitude <= 80; latitude += 2) {
    double times = timesTooLarge(latitude);
    chart.addPoint("Map of Mercator", latitude, times);
}
chart.show();
```

You need `import jquanta.common.charts.SimpleChart;` at the top of the file.

</details>

<details>
<summary>What the chart should look like</summary>

![A chart with a red line that is almost flat until 30 degrees, then bends up faster and faster: 2 at 45 degrees, 4 at 60 degrees, 10 at 72 degrees and 33 at 80 degrees. A blue line for the map with equal areas stays at 1](stretch_chart.png)

</details>

<details>
<summary>The answer</summary>

1. **2 times** at 45 degrees, and **10.5 times** at 72 degrees. The north of Greenland is even closer to the pole, and that pulls the whole island up to 16.5 times.
2. The line goes up faster and faster.
3. Nowhere! At 90 degrees, you'd have to divide by 0. The pole is infinitely far away. That's why this map always stops before the pole.

</details>

## Step 6: which map is right?

So was Mercator a bad map maker? Look at the title of his map. In Latin, it says that it is made *for sailors*.

A sailor had no satellites, only a compass. On the map of Mercator, you put a ruler from your harbor to the other side. The angle of that line is your compass course, and you can keep the same course all the way. For that, all the little shapes and angles have to be right. That's exactly why everything in the north has to get larger.

Which map would you take, Mercator or equal area?

1. You want to know which country has the largest forests.
2. You sail with a compass from Lisbon to New York.
3. You show on your phone how to walk to the station, and the streets have to cross at the right angle.
4. You color the countries of the world by the number of people in each square kilometer.

<details>
<summary>The answer</summary>

1. **Equal area.** You compare sizes.
2. **Mercator.** That's what it was made for.
3. **Mercator.** In one city, everything is equally much too large, so you don't notice it. And the corners are right.
4. **Equal area.** On the map of Mercator, a cold country with few people gets far too much color.

There is no best map. There is only a best map for your question.

</details>

## What it means for people

Many people know the world from the map of Mercator. They may think that Europe and Greenland are larger than they are, and that Africa and South America are smaller. Without a word, a map can make a part of the world look less important. In 1973, Arno Peters used that argument for the map with equal areas that you saw in step 1.

In 2018, Google Maps changed its map on computers. When you zoom out far enough, you now see a ball. And on a ball, everything is right.

## How sure is this?

- **Exact:** the formulas of the three maps, and so the 4 times at 60 degrees.
- **From real sources:** the outlines of the land. To check ours, we used the areas in books: Greenland has 2.17 million square kilometers, and Africa about 30.3 million, with the islands.
- **Our choice:** where Africa ends. The land goes on into Asia, so we cut it at the Suez Canal. The part of Egypt on the other side of the canal is in Asia. And we count the big island of Madagascar, because it belongs to Africa.

**Left out:**

- **Small bays and islands.** The outlines are from a map of the whole world, so they are rough.
- **The Earth isn't a perfect ball.** It is a tiny bit flat at the poles. That's less than 1%.

Together, our areas are about 1% off. For a question about 14 times, that doesn't matter.

## Extra challenges

**Move Greenland.** Take Greenland, and put it in the middle of Africa. For each place on the coast, measure how far it is from the middle of Greenland, and in which direction. Then go just as far in the same direction, from a place in Africa. How large does it look on the map now?

<details>
<summary>Hint</summary>

`GREENLAND.rings().getFirst().places()` is the list of places on the coast. A `GreatCircle` is the shortest way between two places. It knows its length and its course at the start:

```java
GeoPlace middle = new GeoPlace(72, -40);
GeoPlace inAfrica = new GeoPlace(5, 20);
GreatCircle way = new GreatCircle(middle, place);
Angle course = way.startCourse();
places.add(inAfrica.destination(course, way.length()));
```

Make an area of the new list with `GeoPolygon.of(places)`, and add it to the map with `map.addArea("Moved", ...)`.

</details>

<details>
<summary>The answer</summary>

It still has 2.19 million square kilometers, but on the map only **559 squares** instead of 8,919.

![The map of Mercator, with a third area: Greenland, moved to the middle of Africa. It is a small green patch there](moved_map.png)

</details>

**Which one is larger?** Norway or Nigeria? And Greenland or Algeria? Say what you think, and then measure them, on the map and in reality.

<details>
<summary>Hint: a country</summary>

The outlines of 33 countries are in the folder `exercises/src/main/resources/data/world/natural-earth/countries`. The name of the file is the name of the country in English:

```java
String folder = "/data/world/natural-earth/countries/";
GeoPolygon norway = GeoPolygon.fromResource(folder + "norway.csv");
```

Now you can use it just like `GREENLAND`. Do you want to see it on the map? Add it with `map.addArea("Norway", norway)`.

</details>

<details>
<summary>The answer</summary>

On the map, Norway is much larger: 843 squares, and Nigeria has only 231. In reality, Nigeria is **2.4 times** as large as Norway: 0.91 million square kilometers against 0.38 million.

And Algeria is a little larger than Greenland: 2.32 against 2.19 million. But on the map, Greenland looks **12 times** as large.

</details>

**Your own country.** At what latitude do you live? How many times too large is your country on the map of Mercator? Is your country in the folder of the last hint? Then you can draw it as well.

<details>
<summary>The answer</summary>

It depends on where you live. The Netherlands, for example, is at 52 degrees, so it's **2.6 times** too large. Close to the equator, the answer is almost 1.

</details>

**Bigger squares.** Count with squares of 0.1 instead of 0.01. That's 100 times less work. How far off are you?

<details>
<summary>The answer</summary>

**87** for Greenland and **79** for Africa. So with only a few squares, you'd still see that Greenland is a bit larger on the map.

</details>

**The other map.** How many squares do Greenland and Africa get with `EQUIRECTANGULAR`? Is it better or worse than Mercator?

<details>
<summary>The answer</summary>

2,069 and 7,776 squares. Greenland fits **3.8 times**. That's better than Mercator, but still wrong.

</details>

**A straight line that isn't.** The same map bends the route of a plane. Find out how in [Why does a plane fly a curve?](https://jquanta.dev/physics/exercises/docs/level-3/10_why_does_a_plane_fly_a_curve/why_does_a_plane_fly_a_curve.html), an exercise of JQuanta Physics.

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The outlines of the land and the countries:** made with [Natural Earth](https://www.naturalearthdata.com), free for everybody.
- **The size of Greenland, and the people who live there:** [Greenland](https://en.wikipedia.org/wiki/Greenland) on Wikipedia, 2,166,086 square kilometers.
- **The size of Africa and the 54 countries:** [Africa](https://en.wikipedia.org/wiki/Africa) on Wikipedia.
- **The map of 1569 and its title:** [Mercator 1569 world map](https://en.wikipedia.org/wiki/Mercator_1569_world_map) on Wikipedia.
- **Who uses the map of Mercator online:** [Web Mercator projection](https://en.wikipedia.org/wiki/Web_Mercator_projection) on Wikipedia.
- **The map of Arno Peters:** [Gall-Peters projection](https://en.wikipedia.org/wiki/Gall%E2%80%93Peters_projection) on Wikipedia.
- **The ball in Google Maps:** [Engadget, 3 August 2018](https://www.engadget.com/2018/08/03/google-maps-globe-mode/).
- **The formulas of the maps:** John P. Snyder, [Map Projections: A Working Manual](https://doi.org/10.3133/pp1395), a free book of the U.S. Geological Survey.

**Next:** [Continents that fit](../3_continents_that_fit/continents_that_fit.md), about land that moves, very slowly.
