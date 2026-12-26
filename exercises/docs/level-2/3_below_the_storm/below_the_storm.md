# Which part of the Netherlands is below the storm?

**Millions of people in the Netherlands live lower than the sea. Take away all dikes, on the computer. How far does the water come, and who gets wet feet?**

![The height of the land from the beach near The Hague to the hills near Utrecht. Behind the dunes, most of the land is lower than the sea. Zoetermeer, Waddinxveen and Woerden lie below the blue line of the sea today. Utrecht lies above it, but below the red line of the storm of 1953](beach_to_hills.svg)

This drawing is made from real numbers. Only the height is stretched, because a real dune would be too small to see. Walk from the beach to the hills, and you go over the dunes, and then down. For more than 40 kilometers, you are lower than the fish in the sea.

In the night of 31 January 1953, a heavy storm pushed the sea against the coast. At Vlissingen, the water came to 4.55 meters. That is the red line. In more than 150 places, the dikes broke. In the Netherlands, 1,836 people died.

How large is the part of the country that needs dikes? You can calculate it, because the height of every piece of the Netherlands has been measured from an airplane.

- **Level:** 2, from about 15 years old
- **Geography:** the height of the land, the height of the sea, and why a low place isn't always a wet place
- **Java:** a set, a queue, and an algorithm that also fills an area in a drawing program
- **You get:** the whole country in 139,000 squares, with the height and the people of every square

Guess first: how much of the country would be under water today, without dikes? And in a storm like that of 1953?

## The geography: zero is in Amsterdam

A height needs a zero. In the Netherlands, that is NAP, in full *Normaal Amsterdams Peil*. Zero is about the average height of the sea. So a field at -4 meters is 4 meters lower than the sea.

The sea doesn't stay at zero. Twice a day, the tide makes it rise and fall. And a storm that blows toward the land can push it up by some meters more.

Our map has squares of 500 by 500 meters. Each one has one height: the average of its ground, without houses and trees. A dike is only some tens of meters wide, so you don't see it in the average. That is just what we need: **our country has no dikes**. And it has no pumps.

## Step 1: lower than the sea

Open `exercises/src/main/java/jquanta/geography/exercises/level2/BelowTheStorm.java` and run it. You see how high the land is. Press **+** once, to see the country larger. Where are the hills? And where is the lowest land?

1. Finish the method `below`. It gives back all squares of land that are lower than the sea.
2. Finish the method `percentOfLand`. `COUNTRY.area(squares)` tells you how much land there is in some squares, and `COUNTRY.land()` are all squares of land.
3. Print the answer with `print("Below the sea", below(TODAY))`, and show it with `depthMap`. How much land is it, and how many people live there?

<details>
<summary>Hint</summary>

```java
Set<Square> low = new HashSet<>();
for (Square square : COUNTRY.land()) {
    if (COUNTRY.height(square).si < sea.si) {
        low.add(square);
    }
}
return low;
```

</details>

<details>
<summary>What the map should look like</summary>

![A map of the Netherlands. Large parts of the west and the north are blue: around Rotterdam and Amsterdam, the polders of Flevoland, and parts of Friesland and Groningen. The darkest places are 5 to 6 meters below the sea](below_map.png)

```java
depthMap("Below the sea today", below(TODAY), TODAY).show();
```

</details>

<details>
<summary>The answer</summary>

**25.6%** of the land: 8,903 square kilometers, with 4,579,575 people.

Is that right? PBL, the institute of the Dutch government for the environment, says 26%. So our squares do well.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/geography/exercises/level2/BelowTheStormTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: one meter more

The sea is rising, because the Earth gets warmer. How fast it goes, depends on what people do now. The Dutch weather institute KNMI expects 26 to 73 centimeters more at the Dutch coast in 2100 if the world puts little CO₂ into the air, and 59 to 124 centimeters if it is a lot.

Take a sea that is 1 meter higher. How much land is below it now? Guess first: does one meter matter much, for a country that is already so low?

<details>
<summary>The answer</summary>

**37.9%** of the land, with 7,478,555 people. That's almost half as much land again, and almost 3 million people more.

The Netherlands is very flat. There is a lot of land just above zero, so a little more water makes a big difference.

</details>

## Step 3: can the water get there?

A bowl on the table is lower than the water in a glass next to it. Still, it stays dry. A low field is the same: if there is higher land all around it, the sea can't get in.

So don't ask only how low a square is. Let the water run, from the open sea to the next square, and the next one:

1. Finish the method `canBeWet`. A square can be wet if it is water, or if it is lower than the sea.
2. Finish the method `flooded`. Begin with `COUNTRY.openSea()`. Then look at its neighbors. Can a neighbor be wet, and is it new? Then it is wet, and you have to look at *its* neighbors later. Stop if there is nothing left to look at.
3. How much land gets wet today, and how much with a sea that is 1 meter higher?
4. Which low places stay dry? Make a map of them.

This is called a **flood fill**. The paint bucket in a drawing program does it too: it colors everything that is connected to the place where you click.

<details>
<summary>Hint: a queue</summary>

A `Queue` is a line of people at the bakery: you add somebody at the back with `add`, and you take somebody from the front with `remove`. An `ArrayDeque` is a good one.

A `Set` helps you too: `wet.add(next)` gives back `true` only if `next` wasn't in it yet.

</details>

<details>
<summary>Hint: the whole method</summary>

```java
Set<Square> wet = new HashSet<>();
Queue<Square> waiting = new ArrayDeque<>();
wet.add(COUNTRY.openSea());
waiting.add(COUNTRY.openSea());
while (!waiting.isEmpty()) {
    for (Square next : COUNTRY.neighbors(waiting.remove())) {
        if (canBeWet(next, sea) && wet.add(next)) {
            waiting.add(next);
        }
    }
}
return wet;
```

</details>

<details>
<summary>Hint: the low places that stay dry</summary>

```java
Set<Square> dry = below(TODAY);
dry.removeAll(flooded(TODAY));
depthMap("Low, but dry", dry, TODAY).show();
```

</details>

<details>
<summary>The answer</summary>

| | Lower than the sea | Reached by the sea | People there |
|---|---|---|---|
| Today | 25.6% | 23.4% | 3,982,595 |
| 1 meter higher | 37.9% | 36.7% | 7,379,945 |

Today, 784 square kilometers are low, but stay dry. The largest places are west of the city of Groningen, in the south of Rotterdam, and on Walcheren, in Zeeland. The one near Rotterdam is only 94 square kilometers, but 299,830 people live there. The land around it, with the harbors, is higher, so it works like a dike.

But look at the sea that is 1 meter higher: almost all of these places are wet now. The water only has to find one low spot in the edge.

</details>

## Step 4: a sea that you can move

Now the best part: a map with a slider.

1. Finish the method `floodMap`. Give it a slider for the height of the sea, from -2 to 8 meters, and the depth of the water.
2. Move the slider slowly from -2 up to 2. Where does the water come in first?
3. Finish the method `areaChart`: one line for `below`, and one for `flooded`, for a sea from -7 to 20 meters.
4. Where is the chart the steepest? What does that mean for people?

<details>
<summary>Hint: the map</summary>

The `() ->` makes the map ask again every time you move the slider:

```java
Slider slider = map.addSlider("The sea", -2, 8, 0, "m");
map.addGrid("Depth of the water", () -> {
    Length sea = meters(slider.value());
    return depths(flooded(sea), sea);
}, DEPTH);
```

</details>

<details>
<summary>Hint: the chart</summary>

```java
for (double height = -7; height <= 20; height += 0.5) {
    chart.addPoint("Lower than the sea", height,
            percentOfLand(below(meters(height))));
    chart.addPoint("Reached by the sea", height,
            percentOfLand(flooded(meters(height))));
}
```

</details>

<details>
<summary>What the map and the chart should look like</summary>

![The map with a sea that is 1 meter higher. Nearly the whole west is blue, from Zeeland to the north of Noord-Holland, and also Flevoland, Friesland and Groningen](flood_map.png)

![A chart with two lines. The red one, for land that is lower than the sea, goes up from 0 percent at -6 meters to 85 percent at 20 meters. The blue one, for land that the sea reaches, stays below it until 2 meters. After that, they are the same](area_chart.png)

</details>

<details>
<summary>The answer</summary>

The chart is the steepest between -1 and 2 meters. There, every half meter counts. That's the height of the sea now, and the height that it may get. Between -1 and -0.5 meters, the blue line even jumps from 7% to 17%: there, the water finds its way into the west. Above 2 meters, the lines are almost the same: then there is no edge left that keeps the water out.

</details>

## Step 5: the night of the storm

Set the sea to `STORM`, 4.55 meters. How much of the country does it reach? How many people live there now?

Then compare it with 1953. In the real flood, 1,500 to 2,000 square kilometers were under water. Why is your answer so different?

<details>
<summary>What the map should look like</summary>

![The map with the storm of 1953. More than half of the country is blue. Only the dunes, the south and the east stay dry](storm_map.png)

</details>

<details>
<summary>The answer</summary>

**54.0%** of the land: 18,754 square kilometers, where 10,898,010 people live now. That's more than 6 out of 10 people in the country. In nearly 9 out of 10 of these squares, the water is more than 2 meters deep.

The real flood was about ten times smaller:

- **Most dikes held.** In our country, there are none.
- **A storm ends.** After some hours, the sea goes down again. Our water has all the time to get everywhere.
- **The sea wasn't equally high everywhere.** Vlissingen had the 4.55 meters. At Hoek van Holland, it was 3.85. That matters the least: with 3.85 meters everywhere, our map still gets 52.1%.

Does our map say something useful then? Yes: it shows how much land needs its dikes in a storm like that. PBL says that 55% of the Netherlands lies inside a ring of dikes, to protect it against floods.

</details>

## What it means for people

The Netherlands is dry because people work on it, every day. After 1953, they built the Delta Works: dams and storm barriers that close off the sea. They made dikes higher and stronger. And pumps keep the low land dry, because the rain can't run away to a sea that is higher.

You can calculate that yourself. In [A finger in the dike](https://jquanta.dev/physics/exercises/docs/level-2/10_a_finger_in_the_dike/a_finger_in_the_dike.html), you find out how hard the sea pushes. In [Dry a lake with windmills](https://jquanta.dev/physics/exercises/docs/level-2/9_dry_a_lake_with_windmills/dry_a_lake_with_windmills.html), you pump a lake empty, as people did 400 years ago.

And the rising sea? It doesn't put the country under water tomorrow: the dikes are there. But dikes, pumps and barriers have to grow with it, and that costs money and space, for a very long time. Other low places have the same problem, often with less money.

## How sure is this?

This is not a warning for your street. It is a thought experiment: a country without dikes.

- **From real sources:** the height of the land, the people in every square on 1 January 2023, the height of the sea in 1953, and what KNMI expects.
- **Our choice:** a sea that is equally high everywhere, and that stays high until all water has gone as far as it can.
- **Left out:**
  - **Dikes, dams, pumps and storm barriers.** That was the plan.
  - **Everything smaller than a square.** A dike, a road on a bank of sand, or a narrow canal can stop the water or let it in. So don't trust the map for one village, and look again at the places that were low but dry: one canal could fill them.
  - **Rivers.** After a lot of rain, the water can also come from the other side, from Germany and Belgium.
- **Small differences:** lakes and wide rivers are not land. Small ones are still in our squares, so our country has about 34,750 square kilometers of land, a bit too much. If fewer than five people live in a square, CBS keeps the number secret, and here it counts as 0.

## Extra challenges

- **Low tide.** The sea goes down to -1 meter. Does the land get dry again?
- **Your own town.** From which height does the sea reach it? Let the computer find it, to 10 centimeters. Trying every height takes long. Can you do it in 12 tries? You find the place of your town on a map on the internet, such as `new GeoPlace(51.9225, 4.4792)` for Rotterdam, and its square with `COUNTRY.squareAt(place)`.
- **All ice melted.** If all glaciers and ice caps on Earth would melt, the sea would be about 70 meters higher. That would take many centuries at least. What is left of the Netherlands?
- **Build a dike.** Choose squares that are always dry, and let `canBeWet` say no for them. Where do you need the fewest squares, to keep the most people dry in the storm?

<details>
<summary>Some answers</summary>

- **Low tide:** no. The sea still reaches 7.0% of the land, with 738,520 people. The rest is dry only as long as it is low tide. To dry out the lowest land, you need pumps.
- **Your own town:** Rotterdam 0.3 meters, Amsterdam 1.2, Utrecht 4.6, Groningen 5.3 and Maastricht 56.3. That's for the center of the town. Rotterdam gets wet first, but the lowest squares of the country are a bit to the northeast of it, at 6.5 meters below zero. For few tries, begin in the middle, at 150 meters. Is the town wet? Then look in the lower half, and otherwise in the upper half. That is how you look for a name in a phone book, and it's called a *binary search*.
- **All ice melted:** 98.2% of the land is gone. Some hills in the south and the east become islands.
- **Build a dike:** there is no best answer that we know. Look at the real one: the Afsluitdijk, a dam of 32 kilometers, made the whole IJsselmeer safe behind it.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-geography#for-parents-and-teachers).

## Where the numbers come from

- **The height of the land:** [Actueel Hoogtebestand Nederland](https://www.ahn.nl) (AHN), measured from airplanes, [free for everybody](https://data.overheid.nl/dataset/47567-actueel-hoogtebestand-nederland--ahn--dtm) (CC0 1.0).
- **The people in the squares, and the outline of the country:** [Statistics Netherlands (CBS)](https://www.cbs.nl/nl-nl/dossier/nederland-regionaal/geografische-data/kaart-van-500-meter-bij-500-meter-met-statistieken) and Kadaster, with the license CC BY 4.0.
- **The background of the maps:** © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright).
- **The storm of 1953:** [Rijkswaterstaat](https://www.rijkswaterstaat.nl/water/waterbeheer/bescherming-tegen-het-water/watersnoodramp-1953) and [KNMI](https://www.knmi.nl/kennis-en-datacentrum/achtergrond/watersnoodramp-1953), both in Dutch. Rijkswaterstaat says that more than 1,500 square kilometers were flooded, and KNMI about 2,000.
- **The rising sea:** the [KNMI'23 climate scenarios](https://klimaatadaptatienederland.nl/kennisdossiers/overstroming/neemt-kans-overstroming-toe/zeespiegelstijging), in Dutch. The sea in 2100 is compared with the beginning of this century.
- **The 26% and the 55%:** [PBL Netherlands Environmental Assessment Agency](https://www.pbl.nl/correctie-formulering-over-overstromingsrisico), in Dutch.
- **The 70 meters:** [U.S. Geological Survey](https://www.usgs.gov/faqs/how-would-sea-level-change-if-all-glaciers-melted).
- **The Afsluitdijk:** [Afsluitdijk](https://en.wikipedia.org/wiki/Afsluitdijk) on Wikipedia.

**Next:** [What can you reach in Rotterdam in 15 minutes?](../../level-3/1_fifteen_minutes/fifteen_minutes.md), about the streets of a city, a bridge that closes, and an idea that came up on a café terrace.
