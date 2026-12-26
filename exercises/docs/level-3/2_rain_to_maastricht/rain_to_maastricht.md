# When does the rain from the Ardennes reach Maastricht?

**It rains harder in the hills of Belgium than anybody can remember. How many hours do people in Maastricht have?**

![Rain falls in two buckets with a small hole. The water runs out slowly into the Meuse. From the first bucket it takes 12 hours to Maastricht, and from the second one 6 hours](buckets.svg)

On Thursday 15 July 2021, at seven in the evening, 10,000 people along the Meuse in the south of the Netherlands were told to leave their homes. The heavy rain was already over. But the river kept rising, because of rain that had fallen long before, far away in the hills of Belgium.

Four hours later, the river reached its top: 3,310 cubic meters of water per second. That's more than an Olympic swimming pool, every second. In this exercise, you build that flood yourself, with the rain that really fell. Then you find out how early you could have known.

- **Level:** 3, from about 17 years old
- **Geography:** river basins, why a flood comes later than the rain, and what helps against it: a warning, or room for the river
- **Java:** lists of numbers, a model with a bucket, and finding the best value for a number that you don't know
- **You get:** the real rain of 168 rain gauges, hour by hour, and the real river

Guess first: the last very heavy shower fell on 14 July, at ten in the evening. When was the river in Maastricht at its highest? And what if the rain had fallen 18 hours later in the east than in the west: is that better for Maastricht, or worse?

## The geography: a bucket with a hole

All rain that falls around a river, and doesn't stay behind on the way, ends up in that river. That land is called a **river basin**. The Meuse comes from France, and flows through Belgium to Maastricht. On the way, other rivers join it, and each has its own basin.

Rain doesn't get to the river right away. It sinks into the forest floor, runs along ditches, and waits in puddles. So think of a basin as a **bucket with a small hole**. A shower fills it quickly. It empties slowly, and the fuller it is, the faster the water runs out.

After that, the water still has to travel to Maastricht. From Liège, that takes about 6 hours. From Namur, where the Sambre joins the Meuse, it takes about 12, and from the French border about 16.

## Step 1: two showers, one flood

Open `exercises/src/main/java/jquanta/geography/exercises/level3/RainToMaastricht.java` and run it. You see six basins, with their rain, and the hours that their water needs to Maastricht.

A `Watershed` is a basin with its rain. The hours count from 13 July 2021 at 0:00, so hour 24 is the start of 14 July:

```java
for (Watershed basin : BASINS) {
    System.out.println(basin.name() + ", " + basin.area()
            + ": " + basin.totalRain().getInUnit(Length.Unit.mm)
            + " mm, and in hour 24 " + basin.rain(24));
}
```

1. Finish the method `top`. It gives the number of the hour with the most.
2. Finish the method `rain`: the average rain in every hour. A large basin catches more water than a small one, so it has to count more.
3. When did it rain the hardest? When was the river the highest? `MEASURED` has the real river, and `clock(hour)` makes a date and a time of an hour.
4. Look at the chart with `rainAndRiver().show()`. How many tops does the rain have, and how many does the river have?

<details>
<summary>Hint: the average</summary>

In every hour, add up the millimeters times the area for all basins. At the end, divide by all areas together:

```java
rain[hour] += basin.rain(hour).getInUnit(Length.Unit.mm)
        * basin.area().si;
```

</details>

<details>
<summary>What the map and the chart should look like</summary>

![A map of the south of Belgium with six basins. The one of the Vesdre, in the east near Liège, is by far the darkest](rain_map.png)

![A chart of nine days. The rain has many sharp tops in the first three days. The river has one wide top, at the end of the third day](rain_and_river.png)

</details>

<details>
<summary>The answer</summary>

It rained the hardest on **14 July at 0:00**, with a second very heavy shower on **14 July at 22:00**. The river was at its highest on **15 July at 23:00**: 47 hours after the first one, and 25 hours after the second one.

The rain goes up and down all the time. The river makes one smooth, wide top of it.

The basin of the Vesdre got the most: 194 millimeters. That's a layer of water of almost 20 centimeters, on all of its land.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/geography/exercises/level3/RainToMaastrichtTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: where did the rain go?

Did all that rain come by in Maastricht? Count it.

1. Finish the method `cubicKilometers`. `flow` has the cubic meters per second for every hour, and an hour has 3,600 seconds.
2. Finish the method `cubicKilometersOfRain`. An `Area` times a `Length` is a `Volume`.
3. A part of the water in Maastricht comes from France. `FRANCE` has it for every hour, and we don't have the rain there. Take it off, and finish the method `partInRiver`.

<details>
<summary>Hint: the rain</summary>

```java
Volume water = basin.area().multiply(basin.totalRain());
double cubicKilometers = water.getInUnit(Volume.Unit.km3);
```

</details>

<details>
<summary>The answer</summary>

There fell **1.30 km³** of rain. In nine days, **1.04 km³** came by in Maastricht, and 0.34 of it was from France. So 0.70 of the 1.30 km³ of rain reached Maastricht: a part of **0.53**, or about half.

The rest stayed in the ground, in plants and in lakes, or came by later.

</details>

## Step 3: the bucket

Now make the bucket. In every hour:

- the rain goes in,
- a part `hole` of all the water in the bucket runs out,
- the rest stays for the next hour.

1. Finish the method `bucket`. It gives what runs out, for every hour.
2. Put one shower of 100 millimeters in it, in hour 0. How much runs out in the first hour, and how much a day later? Try a hole of 0.01, 0.03 and 0.1.
3. Look at the real rain of the Ourthe, with `bucketChart(0.03).show()`.

<details>
<summary>Hint</summary>

```java
double water = 0;
for (int hour = 0; hour < in.length; hour++) {
    water += in[hour];
    out[hour] = water * hole;
    water -= out[hour];
}
```

</details>

<details>
<summary>What the chart should look like</summary>

![A chart with the rain on the Ourthe, with sharp tops of up to 7 millimeters in an hour. The water that comes out of the bucket has one low top of 2 millimeters, and it goes on for days](bucket_chart.png)

</details>

<details>
<summary>The answer</summary>

| Hole | In the first hour | A day later |
|---|---|---|
| 0.01 | 1.0 mm | 0.8 mm |
| 0.03 | 3.0 mm | 1.4 mm |
| 0.1 | 10.0 mm | 0.8 mm |

With a hole of 0.03, half of the water is out after 23 hours. The large hole is a street: it empties fast, and there isn't much left the next day. The small one is a forest.

</details>

## Step 4: your own flood

Each basin gets its own bucket, and its own time to travel.

1. Finish the method `atMaastricht`. Only the part `partInRiver()` of the rain goes in the bucket. What runs out arrives `basin.travelTime()` later. Millimeters times land is water again, and divided by an hour, it is cubic meters per second.
2. Finish the method `river`: all basins together, and the water from France.
3. Nobody knows how large the hole is. So try it: 0.01, 0.02, 0.03, 0.05 and 0.1. Which one comes closest to the real top, 3,306 m³/s on 15 July at 23:00? Put it in `HOLE`.
4. Compare your river with the real one: `compare("Our river", river(BASINS, HOLE)).show()`.

<details>
<summary>Hint: from millimeters to a river</summary>

```java
Volume water = basin.area().multiply(
        new Length(out[hour - travel], Length.Unit.mm));
flow[hour] = water.divide(new Duration(1, Duration.Unit.h)).si;
```

Start with `hour = travel`. Before that, nothing has arrived yet.

</details>

<details>
<summary>What the chart should look like</summary>

![A chart with two lines. Our river rises a few hours too early, but it has nearly the same top as the measured one, at the same time](our_river.png)

</details>

<details>
<summary>The answer</summary>

| Hole | The top | When |
|---|---|---|
| 0.01 | 2,067 m³/s | 16 July 4:00 |
| 0.02 | 2,821 m³/s | 16 July 2:00 |
| **0.03** | **3,280 m³/s** | **15 July 23:00** |
| 0.05 | 3,706 m³/s | 15 July 20:00 |
| 0.1 | 4,082 m³/s | 15 July 5:00 |

With a hole of **0.03**, the top is only 1% too low, and in the right hour. Six buckets and one number make a real flood!

But look at the start: our river rises some hours too early. Real ground drinks the first rain. Only when it is full, the water runs off. A bucket doesn't do that.

</details>

## Step 5: when everything comes together

The water from the east has a short way to go: only 6 hours, through Liège. The water from the west and the south needs longer. So if it rains everywhere at once, the east comes by first. That's lucky, because then the tops don't come on top of each other.

What if they do?

1. Finish the method `eastLater`. The rivers in `EAST` get the same rain, but a number of hours later. `basin.later(hours)` gives you a basin like that.
2. Try 0, 6, 12, 18 and 24 hours. What is the worst?

<details>
<summary>What the chart should look like</summary>

![A chart with two lines. With the rain in the east 18 hours later, the river rises later, but its top is clearly higher than the measured one](east_later.png)

</details>

<details>
<summary>The answer</summary>

| The rain in the east | The top | When |
|---|---|---|
| as it was | 3,280 m³/s | 15 July 23:00 |
| 6 hours later | 3,418 m³/s | 15 July 22:00 |
| 12 hours later | 3,528 m³/s | 15 July 23:00 |
| **18 hours later** | **3,582 m³/s** | 16 July 2:00 |
| 24 hours later | 3,548 m³/s | 16 July 5:00 |

With exactly as much rain, the top is **9%** higher. In your model of July 2021, the water from the east has its top on 15 July at 7:00, and all other water together on 16 July at 3:00. That is 20 hours later. If the storm waits in the east for about as long, they arrive together.

In this part of the world, most storms move from the west to the east. Here, that's the same way as the water goes.

</details>

## Step 6: how early can you know?

Now you are at work in the control room. You don't know the future. You only know the rain that has already fallen. It is still on its way, so you can already see a part of the flood.

1. Finish the method `until`: `basin.until(hour)` forgets all rain from that hour on.
2. Finish the method `firstAbove`: the first hour that the river is above a limit.
3. Finish the method `knownAt`: the first hour in which the rain so far is enough to get above that limit.
4. How many hours do you win for 2,000, 2,500 and 3,000 m³/s?

<details>
<summary>Hint: the method knownAt</summary>

```java
if (highest(river(until(hour), HOLE)) > limit) {
    return hour;
}
```

Do it for every hour, from the first one on.

</details>

<details>
<summary>The answer</summary>

| Above | You know it on | It's there on | That gives you |
|---|---|---|---|
| 2,000 m³/s | 14 July 11:00 | 15 July 1:00 | 14 hours |
| 2,500 m³/s | 14 July 19:00 | 15 July 10:00 | 15 hours |
| 3,000 m³/s | 15 July 7:00 | 15 July 16:00 | 9 hours |

So people in Maastricht have about **9 to 15 hours**, if you only look at rain that has already fallen. That's more than the 6 hours from Liège, because the buckets are slow. To win more time, you need to know the rain of tomorrow.

</details>

In the real control room, they use much better models, and a weather forecast. But it was hard for them as well. This is what they expected for the top, with what your river says at the same moment:

| When | The real forecast | Your river |
|---|---|---|
| 14 July 20:00 | 1,900 to 2,900 m³/s | 2,543 m³/s |
| 15 July 8:00 | 2,700 to 3,200 m³/s | 3,041 m³/s |
| 15 July 14:00 | 3,300 to 3,700 m³/s | 3,238 m³/s |
| 15 July 20:00 | 3,300 to 3,600 m³/s | 3,280 m³/s |

Don't be too proud of your river. You chose the hole when you already knew how the flood ended. They didn't.

## Step 7: a warning, or room?

You can also give the water a place to go. Next to the Meuse, there are areas that may fill up when the river is too high. That makes the top lower for every town further down the river.

1. Finish the method `millionsAbove`: all water above a limit, in millions of cubic meters.
2. How much room do you need to keep the river of July 2021 at 3,000 m³/s? And at 2,500 and at 2,000?
3. Near Roermond is such an area, the Lateraalkanaal-West. It has room for 10.4 million cubic meters. Is that a lot?

<details>
<summary>Hint</summary>

In every hour, only the part above the limit counts: `Math.max(0, perSecond - limit) * 3600`.

</details>

<details>
<summary>The answer</summary>

| Keep the river at | You need room for |
|---|---|
| 3,000 m³/s | **17 million m³** |
| 2,500 m³/s | 76 million m³ |
| 2,000 m³/s | 155 million m³ |

To take only the last 9% off the top, you need more than one and a half times that whole area near Roermond. And every next step down costs far more room, because the top of a flood is narrow, and the rest is wide.

</details>

## What it means for people

So what helps more, a few hours of warning or room for the river? They don't do the same.

- **A warning saves people**, and what they can carry. In the Netherlands, about 50,000 people left their homes in those days. The hospital in Venlo moved all 237 patients out within 10 hours. Nobody in the Netherlands died in the flood.
- **Room saves houses**, because you can't move a house. Since the floods of 1993 and 1995, the Meuse has been made wider and lower in many places. In 2021, more water came than in 1993, but in the village of Borgharen, now a part of Maastricht, it stayed 67 centimeters lower. In the south of the city, where the river is narrow, it was 38 centimeters higher.

And neither of them helps everybody. High up in the hills, the valleys are narrow, and the water is there within a few hours. In Belgium and Germany, more than 200 people died. In the Netherlands, most of the damage wasn't along the large river, but along small ones, such as the Geul in Valkenburg. A small bucket fills up quickly.

Such rain comes more often now. Scientists calculated that the heaviest summer rain of one day in this part of Europe has become 3 to 19% heavier, because the Earth is 1.2 degrees warmer.

## How sure is this?

This is the exercise with the least certain numbers of all. Floods break the instruments that should measure them.

- **From real sources:** the rain, the river in Maastricht and at the French border, the size of the basins, and the travel times from Liège, Namur and France.
- **Our choice:**
  - **The travel time of the Lesse (14 hours) and of the Meuse valley (9 hours).** They are between the times that we do know.
  - **One hole for all basins.** In reality, a steep basin is faster than a flat one.
  - **The top.** Reports give numbers from 3,260 to 3,310 m³/s. We use the numbers that Rijkswaterstaat checked and published. The highest one, 3,310, is from ten minutes. As the average of an hour, it is 3,306.
- **We checked it:** the total is right, but the parts aren't. Our Sambre brings 604 m³/s at the top, and in reality it was about 325. Our Vesdre gets no higher than 332 m³/s, and experts think that it was about 520. So the east brought more than in our model, and the west less, and these mistakes hide each other. You may use this model for Maastricht, but never for a village along the Vesdre. And step 5 shows how tops add up, not exactly what would have happened.
- **Left out:**
  - **Dry ground at the start, and wet ground later.** That's why our river rises too early.
  - **Lakes and dams.** They hold back water, and let it go at another moment.
  - **A river that leaves its bed.** Water on the fields moves slower than water in the river.

## Extra challenges

- **Forest or street.** With more forest and wet land, the hole in the bucket gets smaller. With more streets and roofs, it gets larger. What happens to the top with 0.02, and with 0.05?
- **Who makes the flood?** How much does each basin bring to the top in Maastricht? Which one surprises you?
- **A warmer Earth.** What if all rivers in Belgium bring 10% more water? How much higher is the top?
- **A better bucket.** Put a sponge above your bucket: the first 20 millimeters of rain stay in the ground. Does your river still rise too early?

<details>
<summary>Hint: a better bucket</summary>

Take the first 20 millimeters off the rain before it goes into the bucket. From the rain that is left, a larger part has to come along, or you lose water. Choose a new hole as well.

</details>

<details>
<summary>Some answers</summary>

- **Forest or street:** 2,821 m³/s with more forest and 3,706 with more streets, instead of 3,280. But don't expect that much from a real forest in a storm like this. When the ground is full, it's full.
- **Who makes the flood:** the Meuse valley 661 m³/s, France 614, the Sambre 604, the Ourthe 467, the Lesse 370, the Amblève 304 and the Vesdre 261. But don't believe these parts: read why in "How sure is this?".
- **A warmer Earth:** 3,547 m³/s, that's 8% higher. The water from France stays the same here. In reality, that would grow as well.
- **A better bucket:** with 20 millimeters in the ground and a hole of 0.025, the river does what it should. On 14 July at 12:00, the first model had 1,664 m³/s, this one has 966, and the real river had 970. The top is 3,251 m³/s, on 16 July at 0:00.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-geography#for-parents-and-teachers).

## Where the numbers come from

- **The rain:** [Journée, Goudenhoofdt and Delobbe](https://zenodo.org/records/7739983), with the rain gauges of RMI, SPW, HIC and VMM, and with the license CC BY 4.0. They tell about it in [their article](https://hess.copernicus.org/articles/27/3169/2023/hess-27-3169-2023.pdf).
- **The basins:** Service public de Wallonie (SPW), [Bassins versants principaux](https://geoservices.wallonie.be/arcgis/rest/services/EAU/BASSINS/MapServer/2), with the license CC BY 4.0. The size of the Sambre, and what happened to the instruments, are from [Deltares](https://www.vliz.be/imisdocs/publications/39/395039.pdf).
- **The river at Maastricht:** [Rijkswaterstaat](https://rijkswaterstaatdata.nl/waterdata/), public domain.
- **The river at the French border:** Service central Vigicrues, [Hub'Eau](https://hubeau.eaufrance.fr/page/api-hydrometrie), with the Open Licence.
- **The travel times, the levels in Borgharen and in the south of Maastricht, and the water from the Sambre:** [Rijkswaterstaat about the flood](https://open.rijkswaterstaat.nl/publish/pages/106026/analyse_hoogwater_maas_juli_2021_metingen_verwachtingen_rijkswaterstaat_zuid-nederland.pdf), in Dutch.
- **The forecasts, the people who left, the hospital, the water of the Vesdre, the damage, and the room near Roermond:** [Hoogwater 2021, Feiten en Duiding](https://klimaatadaptatienederland.nl/publish/pages/192998/hoogwater-2021-feiten-en-duiding.pdf), in Dutch, with a summary in English.
- **The wider river:** [Rijkswaterstaat about the Grensmaas](https://www.rijkswaterstaat.nl/water/waterbeheer/bescherming-tegen-het-water/maatregelen-om-overstromingen-te-voorkomen/maaswerken/grensmaas), in Dutch.
- **The heavier rain:** [World Weather Attribution](https://www.worldweatherattribution.org/heavy-rainfall-which-led-to-severe-flooding-in-western-europe-made-more-likely-by-climate-change/).
- **The swimming pool:** it has 2,500 m³ of water, see [Olympic-size swimming pool](https://en.wikipedia.org/wiki/Olympic-size_swimming_pool) on Wikipedia.
- **Storms from the west:** [Westerlies](https://en.wikipedia.org/wiki/Westerlies) on Wikipedia.
