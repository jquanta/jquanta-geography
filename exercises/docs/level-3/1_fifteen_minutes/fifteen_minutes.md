# What can you reach in Rotterdam in 15 minutes?

**You leave Central Station, and you have a quarter of an hour. How much of the city is yours, on foot, by bike and by car?**

![The part of Rotterdam that you can reach on foot from Central Station in 15 minutes. It has a rough edge, and it is much smaller than the dashed circle around it](walk_from_the_station.svg)

In 1956, a young man from Rotterdam was shopping in Amsterdam with his fiancée. They got tired, and sat down on the terrace of a café. There, he thought about a question: what is the shortest way from Rotterdam to Groningen? Twenty minutes later, he knew how to find it, without pencil and paper.

His name was Edsger Dijkstra, and the route planners of today still build on his idea. In this exercise, you write it yourself, and you let it loose on the streets of his own city.

- **Level:** 3, from about 17 years old
- **Geography:** why time matters more than distance, what a bridge does for a city, and what people have close to home
- **Java:** a graph, a priority queue, and the algorithm of Dijkstra on 38,875 crossings
- **You get:** the streets of a large part of Rotterdam, with the schools, food shops, doctors and parks

## The geography: a map of time

A normal map shows distances. But for people, time often matters more. A shop on the other side of a river can be 300 meters away, and still take half an hour.

So geographers also draw maps of time. The edge of the area that you reach in 15 minutes is called an **isochrone**, from the Greek words for equal and time. If nothing was in the way, it would be a circle. In a real city, it isn't.

For a computer, a city is a set of **crossings**, with streets between them. Mathematicians call that a **graph**. It doesn't matter how the streets bend. Only one thing counts: how long do you need from one crossing to the next? The first one who looked at a city like this was Leonhard Euler, in [The bridges of Königsberg](https://jquanta.dev/maths/exercises/docs/level-3/1_the_bridges/the_bridges.html).

**Guess first:** a bike is three times as fast as your feet. How many times as much of the city can you reach in the same time: **3**, **8** or **15** times as much?

## Step 1: one street

Open `exercises/src/main/java/jquanta/geography/exercises/level3/FifteenMinutes.java` and run it. You see four places in Rotterdam. The river, the Nieuwe Maas, runs between them.

`ROTTERDAM` has all crossings. Each has a number. Look at the one at the station:

```java
int start = ROTTERDAM.nearest(STATION.place(), ON_FOOT);
for (RoadSegment street : ROTTERDAM.from(start)) {
    System.out.println(street.length() + " to " + street.to()
            + " for " + street.modes());
}
```

1. How many crossings are there, with `ROTTERDAM.size()`? And how many streets start at the station?
2. Finish the method `speed`. You walk with `WALKING` and cycle with `CYCLING`. A car drives `PART_OF_LIMIT` of the speed limit, because it has to stop for traffic lights and other cars.
3. Finish the method `seconds`: a length divided by a speed is a time.

<details>
<summary>Hint: the speed</summary>

```java
return switch (mode) {
    case ON_FOOT -> WALKING;
    case BIKE -> CYCLING;
    case CAR -> new Speed(street.limit().si * PART_OF_LIMIT,
            Speed.Unit.m_s);
};
```

</details>

<details>
<summary>Hint: the seconds</summary>

```java
return street.length().divide(speed(street, mode)).si;
```

</details>

<details>
<summary>The answer</summary>

There are **38,875** crossings. At the station, 3 paths start, all for walkers: 38, 2 and 20 meters long.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/geography/exercises/level3/FifteenMinutesTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: the idea of Dijkstra

Start small, with a village of four crossings:

![Four crossings, A, B, C and D. From A to B takes 2 minutes, from A to C 5, from B to C 2, from B to D 6, and from C to D 1 minute](village.svg)

You are in A. How quickly can you be in B, C and D? Do it by hand first. Always go on from the crossing where you can be the **earliest**:

| You go on from | At | What you find out |
|---|---|---|
| A | 0 | B in 2 minutes, C in 5 |
| B | 2 | C in 2 + 2 = 4, that's better than 5! D in 2 + 6 = 8 |
| C | 4 | D in 4 + 1 = 5, that's better than 8 |
| D | 5 | nothing new |

Why does this work? The crossing with the earliest time can't get any better. Every other way goes through a crossing where you are later.

The computer needs a list that always gives you the earliest one first. Java has that: a `PriorityQueue`. Put an `Arrival` in it, a crossing with a time.

1. Finish the method `secondsFrom`. It gives the time to every crossing, and `Double.POSITIVE_INFINITY` if you can't come there.
2. Skip the streets that aren't for you: `street.isFor(mode)`.
3. How long do you need to the Wilhelminapier, on the other side of the river? Try it on foot, by bike and by car:

```java
Isochrone walk = isochrone(ROTTERDAM, STATION, ON_FOOT);
System.out.println(text(walk.timeTo(PIER.place())));
```

<details>
<summary>Hint: the start</summary>

```java
double[] best = new double[city.size()];
Arrays.fill(best, Double.POSITIVE_INFINITY);
best[start] = 0;
PriorityQueue<Arrival> queue = new PriorityQueue<>(
        Comparator.comparingDouble(Arrival::seconds));
queue.add(new Arrival(start, 0));
```

Repeat while the queue isn't empty: take the earliest `Arrival` out with `queue.remove()`, and look at all streets from there.

</details>

<details>
<summary>Hint: one street</summary>

```java
double seconds = here.seconds() + seconds(street, mode);
if (seconds < best[street.to()]) {
    best[street.to()] = seconds;
    queue.add(new Arrival(street.to(), seconds));
}
```

A crossing can be in the queue twice, with an old time and with a better one. If `here.seconds()` is more than `best[here.crossing()]`, you can skip it with `continue`.

</details>

<details>
<summary>The answer</summary>

**35 minutes** on foot, **12** by bike and **9** by car.

</details>

## Step 3: 15 minutes on the map

Your [`Isochrone`](https://github.com/jquanta/jquanta-geography/blob/master/lib/src/main/java/jquanta/geography/transport/Isochrone.java) can make a map of your times: `isochrone.minutes(longest)` gives squares of 50 by 50 meters, and `isochrone.area(longest)` tells how large they are together.

1. Finish the method `reachMap`, with a slider for the time.
2. Look at the maps on foot, by bike and by car. How large is the area after 15 minutes?
3. As the crow flies, you walk 1.25 kilometers in 15 minutes. How large would that circle be? Which part of it do you get?
4. Move the slider. What happens at the river?

<details>
<summary>Hint</summary>

```java
Isochrone isochrone = isochrone(city, start, mode);
Slider time = map.addSlider("Your time", 1, 30, 15, "min");
map.addGrid("Minutes from the start",
        () -> isochrone.minutes(minutes(time.value())),
        ColorScale.of(0, 30, "min"));
map.addInfo("You can reach", () -> squareKilometers(
        isochrone.area(minutes(time.value()))));
```

The `() ->` makes the map ask again every time you move the slider.

</details>

<details>
<summary>What the maps should look like</summary>

On foot:

![A map of Rotterdam with a small colored area around Central Station. It doesn't come to the river](foot_map.png)

By bike:

![The same map, with a much larger area. Most of it is north of the river, with a small piece south of it](bike_map.png)

By car:

![The same map, with an area that is twice as large again. It reaches far along the big roads, and also covers a large part of the south](car_map.png)

</details>

<details>
<summary>The answer</summary>

| | In 15 minutes |
|---|---|
| On foot | 3.0 km² |
| By bike | 24.6 km² |
| By car | 51.9 km² |

The bike is **3** times as fast, but gives you about **8** times as much of the city. If you get 3 times as far in every direction, the area is 3 × 3 = 9 times as large. The river takes a piece away.

The circle for a walker is π × 1.25² = 4.9 km². You get about 60% of it, because streets don't go straight to where you want to be.

In 15 minutes, the car drives off our map in the west and the north. In reality, it gets a bit farther.

</details>

## Step 4: what's in it for you?

Square kilometers don't teach you anything, and you can't eat them. So count what is there: [`SCHOOLS`](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/netherlands/openstreetmap/rotterdam_schools.csv), [`SHOPS`](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/netherlands/openstreetmap/rotterdam_shops.csv) with food, [`DOCTORS`](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/netherlands/openstreetmap/rotterdam_doctors.csv) and [`PARKS`](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/netherlands/openstreetmap/rotterdam_parks.csv).

1. Finish the method `count`, with `isochrone.reaches(place, longest)`.
2. Make a table for the station: on foot, by bike and by car.
3. A car doesn't stop in front of the door. You look for a parking place, and you walk from there. What's left if that takes 5 minutes? And 10 minutes?

<details>
<summary>Hint: parking</summary>

If parking takes 5 minutes, you have 10 minutes left to drive. So ask for `minutes(10)`.

</details>

<details>
<summary>The answer</summary>

| From Central Station | Area | Schools | Food shops | Doctors | Parks |
|---|---|---|---|---|---|
| On foot | 3.0 km² | 20 | 51 | 2 | 2 |
| By bike | 24.6 km² | 111 | 215 | 27 | 23 |
| By car | 51.9 km² | 205 | 357 | 38 | 44 |
| By car, 5 minutes to park | 20.6 km² | 97 | 217 | 26 | 18 |
| By car, 10 minutes to park | 2.5 km² | 19 | 44 | 5 | 2 |

With 5 minutes to park, the car reaches about as much as the bike. With 10 minutes, its area is smaller than on foot!

For a longer trip, it's the other way around. The parking stays the same, and the car wins it back on the road.

</details>

So for a short trip in a city, the car isn't faster. What it costs is another story: see [A tank of petrol vs. its exhaust](https://jquanta.dev/chemistry/exercises/docs/level-1/3_petrol_and_exhaust/petrol_and_exhaust.html).

## Step 5: two sides of the river

Rotterdam has a north and a south, with the river in between. Do you have the same things close to home on both sides?

1. Make the table for Middelland, in the north, and Bloemhof, in the south. Take 15 minutes, on foot and by bike.
2. Do the same for the Wilhelminapier. It is in the south as well, right at the bridge. Why does it have so little within walking distance?

<details>
<summary>The answer</summary>

| On foot | Area | Schools | Food shops | Doctors | Parks |
|---|---|---|---|---|---|
| Middelland (north) | 3.0 km² | 21 | 43 | 1 | 2 |
| Bloemhof (south) | 2.9 km² | 22 | 46 | 5 | 1 |
| Wilhelminapier | 1.6 km² | 6 | 8 | 4 | 1 |

| By bike | Area | Schools | Food shops | Doctors | Parks |
|---|---|---|---|---|---|
| Middelland (north) | 21.2 km² | 97 | 210 | 23 | 22 |
| Bloemhof (south) | 20.9 km² | 97 | 152 | 14 | 20 |
| Wilhelminapier | 18.8 km² | 91 | 221 | 20 | 17 |

On foot, the two neighborhoods are nearly equal. By bike, you reach just as many schools, but the north has more shops and doctors.

The Wilhelminapier is a strip of land in the river, with water on three sides. On foot, you hardly get off it. With a bike, you do: over the bridge to the center, or into the south.

This says how many places there are, and not how good they are, or whether a doctor still has room for you.

</details>

## Step 6: close the bridge

The Erasmusbrug opened in 1996. It is 802 meters long, and Rotterdam is proud of it. What if it has to close for a repair?

```java
StreetGraph closed = ROTTERDAM.without("Erasmusbrug");
```

1. How long do you need from the Wilhelminapier to the station, with and without the bridge?
2. What do you still reach by bike in 15 minutes? Look at both maps.
3. Who has the most trouble: somebody on foot, on a bike, or in a car?

<details>
<summary>What the maps should look like</summary>

With the bridge:

![A map of Rotterdam. By bike from the Wilhelminapier, you reach a wide area on both sides of the river](bridge_open.png)

Without the bridge:

![The same map. The south didn't change, but in the north, the west of the center is gone](bridge_closed.png)

</details>

<details>
<summary>The answer</summary>

| From the pier to the station | With the bridge | Without it |
|---|---|---|
| On foot | 35 min | 52 min |
| By bike | 12 min | 19 min |
| By car | 11 min | 14 min |

The way now goes over the Willemsbrug, farther to the east. Somebody on foot loses the most: 16 minutes. By bike, the area goes from 18.8 to **12.7 km²**, and you can reach 148 food shops instead of 221.

One bridge of 802 meters gives the people here 6 km² of city.

</details>

## What it means for people

A city can think in minutes instead of kilometers. In 2016, the scientist Carlos Moreno gave that a name: the **15-minute city**. Everybody should have work, school, shops, a doctor and a park within 15 minutes from home, on foot or by bike. In 2020, the mayor of Paris made it a plan for the whole city, and other cities followed.

People don't agree about it. Those who like it say: less traffic, less noise, and children and old people can go everywhere by themselves. Those who doubt it say: houses in such a neighborhood can get so expensive that others have to leave, and not all work can be around the corner. In 2023, some people were afraid that nobody could drive out of the neighborhood anymore. The plans don't say that. They are about what is close to you, and not about where you may go.

Your map can't tell who is right. But it can show where people already have everything close, and where they don't. And you just saw what helps: a shop around the corner, a bike, or a bridge.

## How sure is this?

- **Exact:** the idea of Dijkstra. For these streets and these speeds, there is no quicker way than the one that you find.
- **From real sources:** the streets, the one-way signs, the bridges and the places, from OpenStreetMap on 26 December 2026.
- **Our choice:** 5 kilometers per hour on foot, 15 by bike, and 60% of the speed limit by car. The first two are usual numbers. For cars, the navigation company TomTom measured 31 kilometers per hour in Rotterdam, on average in 2025. That is about 60% of 50.

**Left out:**

- **Waiting.** Our walkers and bikes never stop for a traffic light, and no bridge opens for a ship.
- **The metro, the tram and the ferry.** With the metro, you cross the river in a few minutes.
- **The last steps.** You are there as soon as you are at the closest crossing. For a large park, that is the path closest to its middle.
- **What isn't on the map.** People make OpenStreetMap together. If nobody has added a shop yet, we don't count it. Doctors are easy to miss, so be careful with small numbers such as 1 and 5.

We asked a real route planner for six trips through the city. On foot, it needed 10% more time than we do, by bike 19% more, and by car 16% less. So don't trust the last digit.

## Extra challenges

**A slower walker.** Somebody of 85 may walk 3 kilometers per hour. What do they reach in 15 minutes? You can find out without changing your program.

<details>
<summary>The answer</summary>

With 3 kilometers per hour, you get as far in 15 minutes as with 5 kilometers per hour in 9 minutes. So ask for `minutes(9)`: **1.0 km²**, with 6 schools, 20 food shops, no doctor and 1 park. That's a third of the area.

</details>

**Show the way.** You know how long it takes, but not which way to go. Write a method `route` that gives the streets of the quickest way from the station to the pier. Is it the same for a walker, a bike and a car?

<details>
<summary>Hint</summary>

Look at every street from `a` to `b`. If `best[a]` plus the seconds of the street is exactly `best[b]`, then this street is the last piece of a quickest way to `b`. Remember it, for every crossing. Then walk back from the end to the start.

</details>

<details>
<summary>The answer</summary>

They all take the Erasmusbrug, but different streets before it. The walker needs 2.9 kilometers, the bike 3.1 and the car 3.7.

![A map of the center with three lines from Central Station to the Wilhelminapier. On foot, by bike and by car, you take other streets to the same bridge](route_map.png)

</details>

**There and back.** By car, is the way from the pier to the station as quick as the way from the station to the pier? Why?

<details>
<summary>The answer</summary>

No. It's **9 minutes** from the station to the pier, and **11 minutes** back. Some streets go only one way for cars.

</details>

**Your own place.** Choose another place in the city. Can you find one that has everything within 15 minutes on foot? And one that has almost nothing?

<details>
<summary>The answer</summary>

Here are two that we found:

| On foot | Area | Schools | Food shops | Doctors | Parks |
|---|---|---|---|---|---|
| Pompenburg, in the center | 3.5 km² | 15 | 81 | 6 | 2 |
| Waalhavenweg, in the harbor | 1.3 km² | 0 | 0 | 0 | 0 |

Pompenburg is at `new GeoPlace(51.92463, 4.48008)`, and the Waalhavenweg at `new GeoPlace(51.88611, 4.42652)`. In the harbor, the nearest food shop is 2.3 kilometers away in a straight line.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The streets, the schools, the food shops, the doctors and the parks:** © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), with the license ODbL 1.0.
- **Dijkstra on the terrace:** [Dijkstra's algorithm](https://en.wikipedia.org/wiki/Dijkstra%27s_algorithm) and [Edsger W. Dijkstra](https://en.wikipedia.org/wiki/Edsger_W._Dijkstra) on Wikipedia.
- **5 kilometers per hour on foot:** [Preferred walking speed](https://en.wikipedia.org/wiki/Preferred_walking_speed) on Wikipedia.
- **15 kilometers per hour by bike:** [CPB, the Netherlands Bureau for Economic Policy Analysis](https://cpb.nl/sites/default/files/omnidownload/CPB_oplegger-fietspaden-en-hun-invloed-op-wonen-werken-en-reizen.pdf), in Dutch.
- **The speed of cars in Rotterdam:** the [TomTom Traffic Index](https://www.tomtom.com/traffic-index/city/rotterdam/). In 2025, 10 kilometers took 19 minutes and 18 seconds.
- **The other route planner:** [routing.openstreetmap.de](https://routing.openstreetmap.de), on 26 December 2026.
- **The bridge:** [Erasmusbrug](https://en.wikipedia.org/wiki/Erasmusbrug) on Wikipedia.
- **The 15-minute city:** [15-minute city](https://en.wikipedia.org/wiki/15-minute_city) on Wikipedia.

**Next:** [How strong is Luxembourg in the European Union?](../2_how_strong_is_luxembourg/how_strong_is_luxembourg.md), about a country with a vote that never counted.
