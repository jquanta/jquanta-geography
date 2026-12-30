# How much water is a shower?

**"Tonight, 20 millimeters of rain." That doesn't sound like much. How much water is it, on your schoolyard and on a whole valley?**

![Rain falls on the hills around a river. All of it runs down to the same river, and to the town behind the hills](valley.svg)

The rain of a day often fits under your finger. Nobody is afraid of that. But the water doesn't stay where it falls. It runs down, and comes together with all the other rain around it.

In July 2021, it rained for days on the hills of Belgium and Germany. Small rivers became so wild that they took houses and bridges with them. In this exercise, you find out how a few centimeters of rain can do that. You start with one square meter, and you end with a whole valley.

- **Level:** 1, from about 13 years old
- **Geography:** rain, the land around a river, and why a flood is so large
- **Java:** methods of one line that use each other, units, and a chart
- **You get:** the sizes of a schoolyard and a valley, and the code for the chart

**Guess first:** a shower of 20 millimeters falls on a schoolyard of 50 by 40 meters. How many bathtubs of water is that: **3**, **30** or **300**?

## Step 1: one millimeter

If nothing ran away, 1 millimeter of rain would be a layer of water of 1 millimeter, everywhere. So the water is the land times the height of the layer.

Open `exercises/src/main/java/jquanta/geography/exercises/level1/HowMuchWaterIsAShower.java`, and run it. Then finish the method `water`. How much water is 1 millimeter of rain on 1 square meter?

<details>
<summary>Hint</summary>

An `Area` times a `Length` is a `Volume`: `land.multiply(rain)`. To see it in liters, use `getInUnit(Volume.Unit.L)`.

```java
Volume drop = water(new Area(1, Area.Unit.m2), millimeters(1));
System.out.println(drop.getInUnit(Volume.Unit.L));
```

</details>

<details>
<summary>The answer</summary>

**Exactly 1 liter.** That's easy to remember: a millimeter of rain is a carton of milk on every square meter.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/geography/exercises/level1/HowMuchWaterIsAShowerTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: the schoolyard

A heavy shower brings 20 millimeters. How much water falls on `SCHOOLYARD`? Finish the method `howMany`, and find out how many bathtubs it is.

<details>
<summary>Hint</summary>

`water.divide(one).si` tells you how many times `one` fits in the water.

</details>

<details>
<summary>The answer</summary>

**40 cubic meters**, or **267 bathtubs**. So 300 was the best guess! And one cubic meter of water weighs 1,000 kilograms, so 40 tons fell on your schoolyard. Where did it all go?

</details>

Show the chart with `chart().show()`. How many bathtubs is it with 50 millimeters?

<details>
<summary>What the chart should look like</summary>

![A straight line, from 0 to 667 bathtubs at 50 millimeters of rain](bathtubs_chart.png)

</details>

## Step 3: a whole valley

A schoolyard has a drain. A valley has a river. All rain that falls on the hills around it, and that doesn't stay in the ground, runs down to that river. This land is called the **river basin**.

The Vesdre is a small river in the east of Belgium. Its basin is 696 square kilometers. In the storm of July 2021, **194 millimeters** fell there: a layer of almost 20 centimeters.

1. How much water is that? How many Olympic swimming pools?
2. The Vesdre flows to the Meuse, and the Meuse to Maastricht, in the Netherlands. At the top of the flood, 3,310 cubic meters came by there every second. Finish the method `timeInTheMeuse`. How long would the Meuse need to carry away only the rain of this one valley?

<details>
<summary>Hint</summary>

How many times does `MEUSE_IN_ONE_SECOND` fit in the water? That is the number of seconds. You have a method for that already.

```java
new Duration(howMany(water, MEUSE_IN_ONE_SECOND), Duration.Unit.s)
```

</details>

<details>
<summary>The answer</summary>

1. **135 million cubic meters**, or **54,000 swimming pools**.
2. **11.3 hours**, with the river as full as it was at the top of that flood.

And the Vesdre is only one of the rivers that come together in the Meuse. That's why rain far away can be dangerous for a town where the sun shines.

</details>

## What it means for people

So the most important question isn't only how much rain falls. It is also: when does the water get here? If you know that, you can warn people in time. In a large river, the top of the flood comes days after the first rain. In a narrow valley, it can be a matter of hours. More than 200 people died in Belgium and Germany in that flood.

## How sure is this?

- **Exact:** 1 millimeter of rain on 1 square meter is 1 liter.
- **From real sources:** the size of the basin, the rain, and the river at the top of the flood.
- **Our choice:** the schoolyard, a shower of 20 millimeters, and a bathtub of 150 liters.

**Left out:**

- **The ground.** It drinks a part of the rain, and so do the plants. In JQuanta Climate, you can calculate it for this storm: [about half of all rain in the hills](https://jquanta.dev/climate/exercises/docs/level-3/4_rain_to_maastricht/rain_to_maastricht.html) reached Maastricht.

So 135 million cubic meters is what *fell* in the valley. What came out of it is less, perhaps only half.

## Extra challenges

**Your own roof.** Suppose that the roof of a house is 60 square meters, and that 800 millimeters of rain fall in a year. How many bathtubs could you fill? Look up how much it rains where you live.

<details>
<summary>The answer</summary>

**320 bathtubs.** That's almost one for every day of the year.

</details>

**Your own schoolyard.** Measure it with steps, or on a map. How many bathtubs is it after a shower of 20 millimeters? And how wrong can you be, if you measure with steps?

<details>
<summary>The answer</summary>

It depends on your schoolyard. Suppose that it is 60 steps long and 45 steps wide, and that your steps are 70 centimeters. Then it has 1,323 square meters, and it gets 26 cubic meters of water: **176 bathtubs**.

If your steps are 75 centimeters instead of 70, that's only 7% more. But you use them twice, for the length and the width. So the answer becomes **15%** larger.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The rain:** [Journée, Goudenhoofdt and Delobbe](https://zenodo.org/records/7739983), with the rain gauges of RMI, SPW, HIC and VMM.
- **The size of the basin:** Service public de Wallonie, [Bassins versants principaux](https://geoservices.wallonie.be/arcgis/rest/services/EAU/BASSINS/MapServer/2).
- **The river at Maastricht, and the people who died:** [Hoogwater 2021, Feiten en Duiding](https://klimaatadaptatienederland.nl/publish/pages/192998/hoogwater-2021-feiten-en-duiding.pdf), in Dutch, with a summary in English.
- **The swimming pool:** 2,500 cubic meters, from [Olympic-size swimming pool](https://en.wikipedia.org/wiki/Olympic-size_swimming_pool) on Wikipedia.

## Go on in JQuanta Climate

You know how much water it is. In [JQuanta Climate](https://jquanta.dev/climate/), you find out where it goes:

- [When does the rain from the Ardennes reach Maastricht?](https://jquanta.dev/climate/exercises/docs/level-3/4_rain_to_maastricht/rain_to_maastricht.html): build the flood of 2021 with the real rain of every hour, and find out how many hours people have.
- [Which part of the Netherlands is below the storm?](https://jquanta.dev/climate/exercises/docs/level-2/2_below_the_storm/below_the_storm.html): here, the water comes from the other side, the sea.
- [Will this dike hold?](https://jquanta.dev/climate/exercises/docs/level-1/1_will_this_dike_hold/will_this_dike_hold.html): this one is level 1 too.

**Next:** [Why does the election map have one color?](../../level-2/1_election_map/election_map.md), about a map that is right, and still fools you. It is the first exercise of level 2.
