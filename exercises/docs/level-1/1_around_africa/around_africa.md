# The long way around Africa

**A ship sails from Rotterdam to Singapore. The short way goes through the Suez Canal, but that way became dangerous. How much longer is the way around Africa, and what does it take to be there just as quickly?**

![A map with Europe, Africa and Asia. A red line goes from Rotterdam around the south of Africa to Singapore. A blue line is much shorter: it goes through the Mediterranean Sea, the Suez Canal and the Red Sea. At the south end of the Red Sea, there is a warning sign](two_ways.svg)

Your shoes, your phone and your bike may have come from Asia, in a big steel box on a ship. Many of those ships took a shortcut: the **Suez Canal** in Egypt, from the Mediterranean Sea to the Red Sea.

At the end of 2023, that changed. The canal itself stayed open. But at the other end of the Red Sea, near Yemen, armed men began to attack ships. That is dangerous for the people on board, and some of them were killed. So most big container ships took the long way, around the south of Africa. In this exercise, you find out what that means: in kilometers, in days, and in fuel.

- **Level:** 1, from about 13 years old
- **Geography:** trade routes, canals and straits, and distances on a round Earth
- **Java:** your own methods, a `for` loop, units and a chart
- **You get:** both routes, as a list of places at sea, and the code for the map

## The geography: why everybody goes through one narrow place

Look at the map. Ships can't sail over land, so a **canal** saves a lot of time: it's a way for ships that people have dug. The Suez Canal cuts through the narrow piece of land between Africa and Asia.

At the south end of the Red Sea is a **strait**, a narrow piece of sea between two coasts: Bab el-Mandeb. Every ship from the Suez Canal to Asia has to go through it. When such a narrow place isn't safe, there is no way around it close by. The next way to Asia goes around a whole continent.

**Guess first:** how much longer is the way around Africa: **10%**, **40%**, or **twice as far**?

## Step 1: look at the map

Open `exercises/src/main/java/jquanta/geography/exercises/level1/AroundAfrica.java` and run it. You see a map of the world with three lines. The blue one and the red one are the two ways for a ship. The green one is the shortest way, for a plane that could fly straight to Singapore.

1. How far is it straight to Singapore, in kilometers? Print it.
2. The green line is the shortest way. Why is it bent on the map?

<details>
<summary>Hint</summary>

`ROTTERDAM` and `SINGAPORE` are places, with a latitude and a longitude. A place knows how far away another place is, over the round Earth. The method `kilometers` is ready for you, to print it nicely:

```java
Length straight = ROTTERDAM.distanceTo(SINGAPORE);
System.out.println("Straight: " + kilometers(straight));
```

</details>

<details>
<summary>What the map should look like</summary>

![A map of the whole world with three lines from Rotterdam to Singapore. The blue line goes through the Suez Canal, the red line around the south of Africa, and the green line bends over Europe and Asia. Above the map, there are three buttons: Mercator, Equal area and Equirectangular](routes_map.png)

</details>

<details>
<summary>The answer</summary>

1. **10,562 kilometers.**
2. The Earth is round, and the map is flat. You can't make a ball flat without pulling it out of shape. So a straight way over the Earth often looks bent on a map. Try the buttons above the map: each one makes the Earth flat in another way. Take a ball or a globe and a piece of string to see that the way is really straight.

</details>

## Step 2: how far does the ship sail?

A ship can't go straight. Its route is a list of places at sea. From each place, it goes straight to the next one.

1. Finish the method `sailedDistance`. It adds up all the pieces of a route.
2. How long is the way through the Suez Canal, and the way around Africa?
3. How much longer is the way around Africa, in kilometers and in percent?
4. The library can do it too: `SUEZ.length()`. Do you get the same?

<details>
<summary>Hint: from place to place</summary>

`route.places()` gives you the list. With 5 places, there are only 4 pieces between them. So start the loop at 1, and look back to the place before:

```java
List<GeoPlace> places = route.places();
Length total = Length.ZERO;
for (int i = 1; i < places.size(); i++) {
    // Add the way from places.get(i - 1) to places.get(i)
}
return total;
```

`total = total.add(piece)` adds a piece. You need `import java.util.List;` at the top of the file.

</details>

<details>
<summary>Hint: in percent</summary>

If `suez` and `africa` are your two distances, `africa.divide(suez).si` tells you how many times as long the way around Africa is. 1.10 times as long is 10% longer.

</details>

<details>
<summary>The answer</summary>

2. Through the Suez Canal, it's **15,485 kilometers**, and around Africa **21,913 kilometers**.
3. That's 6,429 kilometers or **42%** longer. Was your guess close? (With the rounded numbers of question 2, you get 6,428.)
4. Yes, the same.

The port of Rotterdam gives 15,349 and 21,770 kilometers. We are less than 1% off, with our own lists of places.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/geography/exercises/level1/AroundAfricaTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 3: how many days?

The speed of a ship is given in **knots**. One knot is 1 nautical mile an hour, and a nautical mile is 1.852 kilometers. Our ship sails at **16 knots**, day and night. In your file, that's `USUAL_SPEED`.

1. How fast is that in km/h?
2. Finish the method `sailingTime`. How many days does the ship need for each way?
3. How many days longer do you have to wait for your shoes?

<details>
<summary>Hint</summary>

If you ride 30 kilometers at 15 km/h, how long does it take? And what did you do with the two numbers? With units, it works the same: `distance.divide(speed)` gives you a `Duration`.

`USUAL_SPEED.getInUnit(Speed.Unit.km_h)` gives you the speed in km/h, and `days(time)` makes a text of a time.

</details>

<details>
<summary>The answer</summary>

1. 29.6 km/h. You can go faster on a racing bike, but not day and night for three weeks.
2. **21.8 days** through the Suez Canal, and **30.8 days** around Africa.
3. **9.0 days.** The port of Rotterdam says 8 to 12 days for container ships.

</details>

## Step 4: how much fuel?

A ship has to push the water away. The faster it goes, the harder that gets, and very quickly so. For ships there is a simple rule: **twice as fast takes 2 × 2 × 2 = 8 times as much fuel a day**. And three times as fast? 3 × 3 × 3 = 27 times as much.

One number is known: a ship for about 8,000 containers uses about **150 tons of fuel a day at 21 knots**. In your file, those are `KNOWN_FUEL` and `KNOWN_SPEED`. A ton is 1000 kilograms, about as much as a small car.

1. Finish the method `fuelPerDay`. How much does the ship use a day at 16 knots?
2. At 24 knots, a ship like this uses about 225 tons a day. What does your method say?
3. Finish the method `fuel`, for a whole trip. How much fuel does each way take, at 16 knots?
4. How much more is that, in percent? Have you seen that number before?

<details>
<summary>Hint: a day</summary>

First, how many times as fast is this speed as the known one? `speed.divide(KNOWN_SPEED).si` gives you a plain number. At 16 knots, it is less than 1. Multiply it by itself, and again: that's how many times as much fuel you need. `KNOWN_FUEL.scaleBy(number)` does the rest.

</details>

<details>
<summary>Hint: the whole trip</summary>

You know the fuel of one day, and you have a method for the time. How many days is that time?

```java
Duration time = sailingTime(distance, speed);
double days = time.getInUnit(Duration.Unit.day);
```

</details>

<details>
<summary>The answer</summary>

1. **66 tons a day.** A bit slower, and less than half the fuel!
2. 224 tons. The simple rule works well here.
3. **1,445 tons** through the Suez Canal, and **2,044 tons** around Africa. That's 600 tons more.
4. **42%**, the same as the distance. At the same speed, every kilometer takes the same amount of fuel.

</details>

## Step 5: be there just as quickly

The shops in Singapore are waiting. The captain wants to go around Africa, but be there **on the same day** as through the Suez Canal.

What do you think? The ship has to go 42% faster. Does that take 42% more fuel than through Suez, twice as much, or even more?

1. Finish the method `speedFor`. How fast does the ship have to go?
2. How much fuel does that take, a day and for the whole trip?
3. How many times as much is that as through the Suez Canal, at 16 knots?

<details>
<summary>Hint</summary>

How long may it take? That's `sailingTime` of the way through Suez, at the usual speed. And a distance divided by a time is a speed. Then you can use your method `fuel` again, with the new speed.

</details>

<details>
<summary>The answer</summary>

1. **22.6 knots**, or 41.9 km/h.
2. 188 tons a day, and **4,094 tons** for the whole trip.
3. **2.83 times** as much! The trip takes just as many days. But the ship goes 1.42 times as fast, and so every day takes 1.42 × 1.42 × 1.42 times as much fuel.

So going faster is very expensive, and much worse for the climate. In the real world, many ships went a bit faster, but not that much. They just came later.

</details>

## Step 6: a chart

Draw a chart of the fuel for the whole trip against the speed, from 10 to 24 knots. Make a line for each way.

How slowly does the ship have to go around Africa, to use no more fuel than through the Suez Canal at 16 knots? And how long does that take?

<details>
<summary>Hint</summary>

```java
SimpleChart chart = new SimpleChart("How much fuel?");
chart.setXAxis("Speed", Speed.Unit.kt);
chart.setYAxis("Fuel", Mass.Unit.t);
for (int knots = 10; knots <= 24; knots++) {
    Speed speed = new Speed(knots, Speed.Unit.kt);
    chart.addPoint("Around Africa", speed, fuel(africa, speed));
    // And the other way
}
chart.show();
```

You need `import jquanta.common.charts.SimpleChart;` at the top of the file. A line with only one point is drawn as a dot: that's how you show the trips of step 4 and 5.

For the question, find the dot of Suez at 16 knots. Go straight to the left, until you are at the other line.

</details>

<details>
<summary>What the chart should look like</summary>

![A chart with two lines that both bend up. The red line, around Africa, goes from 800 tons at 10 knots to 4,600 tons at 24 knots. The blue line, through the Suez Canal, stays below it: from 560 to 3,250 tons. There are dots at 16 knots on both lines, and one far up the red line, at 22.6 knots and 4,094 tons](fuel_chart.png)

</details>

<details>
<summary>The answer</summary>

At almost **13.5 knots**. Then the trip takes 37 days, 15 days longer than through Suez. So you can save fuel or time, but around Africa you can't save both.

</details>

## What it means for people

More days and more fuel cost money. The United Nations warned that this makes things more expensive, also food, and that it could hit people in poor countries hardest. And a ship that is away longer can't bring other boxes, so you need more ships for the same work.

It isn't only about money. The people on board sail through a dangerous strait, or they are away from home longer.

And it can change again. At the beginning of December 2026, Maersk, a very big container company, said that three of its services would go back through the Suez Canal, the first one on 4 December. Can you find out which way the ships go today?

## How sure is this?

- **From real sources:** the 150 tons of fuel a day at 21 knots, the rule of 2 × 2 × 2, and the land on the map. We also used sources to check our answers: the distances of the port of Rotterdam, and the 225 tons at 24 knots. The United Nations say that going from 14 to 16 knots takes 31% more fuel for the same distance, and your method `fuel` says so too.
- **Our choice:** the two routes. We picked the places at sea ourselves, so that the ship doesn't sail over land. A real captain also looks at the weather, the depth and other ships. And 16 knots: ships often go a bit slower, to save fuel. The port of Rotterdam gives 33 km/h for container ships, or 18 knots.

**Left out:**

- **Harbors and the canal.** A real ship stops on the way. In the canal, it has to go slowly, and sometimes it has to wait.
- **Wind, waves and currents.** At the south of Africa, the sea can be very rough.
- **The size of the ship.** A bigger ship uses more fuel, but less for each container.
- **Other machines on board.** Lamps, kitchens and cooled containers also use fuel, at any speed.

So the 42% is quite sure: our distances are less than 1% off. The tons of fuel are different for every ship. But "2.83 times as much" is true for every ship that follows the rule of 2 × 2 × 2.

## Extra challenges

**Another canal.** From New York to San Francisco, ships go through the Panama Canal. Without it, they'd have to go around the south of South America. The two routes are in `/routes/new_york_san_francisco_panama.csv` and `/routes/new_york_san_francisco_cape_horn.csv`. Which canal saves more, Suez or Panama?

<details>
<summary>The answer</summary>

**Panama.** It's 9,786 kilometers through the canal, and 25,027 around South America. That's **156%** longer, or 21.4 days more at 16 knots. In a dry year, though, there isn't enough water in the Panama Canal for all the ships.

</details>

**The climate.** One ton of this fuel gives 3.114 tons of CO₂. How is it possible that the CO₂ is heavier than the fuel? And how much more CO₂ does the way around Africa give, at 16 knots?

<details>
<summary>The answer</summary>

**1,867 tons** more. When fuel burns, each bit of carbon takes oxygen from the air with it. That's where the extra weight comes from.

</details>

**A ship every week.** A company wants a ship to leave Rotterdam every week. The ships go to Singapore and back. How many ships does it need for each way?

<details>
<summary>The answer</summary>

**7 ships** through Suez, and **9** around Africa. There and back takes 43.6 days or 61.6 days. Divide that by 7, and round up. Without the time in the harbors, that is. In the real world, you need more.

</details>

**70% more.** The United Nations expected that ships would speed up, and so give up to 70% more greenhouse gas than through Suez. Which speed around Africa fits that?

<details>
<summary>The answer</summary>

**17.5 knots**, only a bit faster than 16.

</details>

**Your own route.** Make a file with your own route in `exercises/src/main/resources/routes`, such as from your own country to Australia. Does your ship stay at sea? `route.overLand(land)` tells you, and `land` is `GeoPolygon.fromResource("/data/world/natural-earth/land.csv")`.

<details>
<summary>The answer</summary>

Here is one from Lisbon to Rio de Janeiro. It goes past the west of Africa and the corner of Brazil:

```text
38.5, -9.5
20, -18.5
15, -18.5
-8, -34
-23.5, -41.5
-23.1, -43.2
```

This is **7,943 kilometers**, and 0 of them over land. At 16 knots, it takes 11.2 days. A straight line is only 245 kilometers shorter, but 1,448 kilometers of it are over land.

Does your ship sail over land near a canal? A canal counts as land, and so does the Gulf of Suez: our map of the world is too rough to show it. So the way through Suez has 391 kilometers "over land".

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The distances, the 8 to 12 extra days, and the usual speed of 33 km/h:** the port of Rotterdam, in January 2024, from [Hellenic Shipping News](https://www.hellenicshippingnews.com/?p=1021740). It gives 8,288 and 11,755 nautical miles.
- **The attacks:** the [page about the Red Sea](https://www.imo.org/en/MediaCentre/HotTopics/Pages/Red-Sea.aspx) of the IMO, the organization of the United Nations for ships.
- **What it means for trade, prices, poor countries and the climate, and the dry year in Panama:** [UN News, 22 February 2024](https://news.un.org/en/story/2024/02/1146862).
- **The fuel at 21 and 24 knots:** [Fuel consumption by containership size and speed](https://transportgeography.org/contents/chapter4/transportation-and-energy/fuel-consumption-containerships/), from the website of the book The Geography of Transport Systems.
- **The rule of 2 × 2 × 2, and the 3.114 tons of CO₂:** the [Fourth IMO Greenhouse Gas Study](https://ghgsmart.imo.org/wp-content/uploads/2023/05/Fourth-IMO-GHG-Study-2020-Full-report-and-annexes_compressed.pdf) of 2020.
- **31% more fuel from 14 to 16 knots:** UNCTAD, the organization of the United Nations for trade, from [Hellenic Shipping News](https://www.hellenicshippingnews.com/?p=1029524).
- **Back through the canal:** [Maersk, 2 December 2026](https://www.maersk.com/news/articles/2026/12/02/india-middle-east-and-africa-market-update-december).
- **New York to San Francisco:** the [distances between ports](https://nauticalcharts.noaa.gov/publications/docs/distances.pdf) of NOAA, from the United States, give 5,288 nautical miles through Panama, or 9,793 kilometers.
- **The land on the map:** made with [Natural Earth](https://www.naturalearthdata.com), free for everybody.

## Go on in JQuanta Health

The short way isn't always possible. In [JQuanta Health](https://jquanta.dev/health/), that can cost somebody's life:

- [Where do you put five ambulance stations?](https://jquanta.dev/health/exercises/docs/level-2/3_ambulance_stations/ambulance_stations.html): Zeeland is full of water, and an ambulance can't swim. You choose the places, and then the computer tries to beat you.
- [How far is the nearest intensive care?](https://jquanta.dev/health/exercises/docs/level-2/4_the_nearest_icu/the_nearest_icu.html): divide a whole country over its hospitals, with the bridges and tunnels that are really there.

**Next:** [Why does Greenland look as big as Africa?](../2_greenland_and_africa/greenland_and_africa.md), about maps that lie.
