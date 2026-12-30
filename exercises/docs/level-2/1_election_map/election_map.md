# Why does the election map have one color?

**After an election, the map of the country is nearly red. But the votes were almost equal. Who is right, the map or the votes?**

![A small country with 8 counties, shown twice. On the left, its map: 6 counties are red and 2 are blue. On the right, its votes: 12 red dots and 11 blue dots](land_and_votes.svg)

On 5 November 2024, more than 155 million people in the United States voted for a new president. That night, a map was on every screen. It was red from left to right, with a few blue spots.

Was it that clear? Donald Trump won, but he got only a bit more votes than Kamala Harris. The map isn't false: every spot has the right color. Still, it gives you the wrong idea. In this exercise, you find out how that happens, and you make two maps that tell more.

- **Level:** 2, from about 15 years old
- **Geography:** maps with data, land and people, and how a good map can still fool you
- **Java:** lists of objects, adding up with a condition, the radius of a circle, and colors
- **You get:** the outlines and the votes of 3,113 areas, and an empty map

## The geography: a map colors land, not people

The United States has 50 states, and most states are divided into **counties**. A county is a bit like a large municipality. There are more than 3,000 of them.

On the map of an election, every county gets the color of the candidate with the most votes there. In the United States, red is for the Republican Party of Trump, and blue for the Democratic Party of Harris. That's only a habit, since the election of 2000. Before that, it was often the other way around.

Such a map is called a **choropleth map**: every area gets one color, for one number. It is a good map, as long as you remember one thing. A large area gets a lot of color, no matter how many people live there.

The picture at the top shows it for a small country that doesn't exist. Its map is mostly red, and its votes are almost equal.

**Guess first:** on this map, you don't see the people who voted for Harris in a red county, or for Trump in a blue one. How many voters is that: **1 out of 10**, **1 out of 5**, or **more than 1 out of 3**?

## Step 1: color the map

Open `exercises/src/main/java/jquanta/geography/exercises/level2/ElectionMap.java` and run it. You see the United States, without any color.

`COUNTIES` is a list with a [`VotingArea`](https://github.com/jquanta/jquanta-geography/blob/master/lib/src/main/java/jquanta/geography/elections/VotingArea.java#L31) for every county. Such an area knows its name, its land, its outline, and [its votes](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/usa/mit-election-lab/votes_2024.csv): `county.votes(TRUMP)`.

1. Finish the method `winner`: `TRUMP` or `HARRIS`, who has the most votes in this county?
2. Finish the method `winnerMap`. Go through all counties, and give each one the color of its winner. The method `color` is ready for you.
3. Which color do you see the most? How many counties did each of them win?

<details>
<summary>Hint</summary>

```java
for (VotingArea county : COUNTIES) {
    String winner = winner(county);
    map.addArea(winner, county.outline(), color(winner));
}
```

To count, make a variable `count` that starts at 0. In the same kind of loop, add 1 if `winner(county).equals(TRUMP)`. Compare two texts in Java with `equals`, not with `==`.

</details>

<details>
<summary>What the map should look like</summary>

![A map of the United States with the borders of all counties. Nearly everything is red. There are blue counties along both coasts, around some large cities, and on Hawaii](winner_map.png)

</details>

<details>
<summary>The answer</summary>

Red, by far. Trump won **2,661** of the 3,113 areas, and Harris **452**.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/geography/exercises/level2/ElectionMapTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: land and votes

How red is this map exactly? And how red were the votes?

1. Finish the method `partOfLand`. Add up the land of the counties where this candidate won, and divide it by the land of all counties. `county.land()` is an area with a unit, so `.si` makes a plain number of it.
2. Finish the method `partOfVotes`. Now it doesn't matter who won the county: every vote for this candidate counts.
3. Print both numbers for both candidates.

<details>
<summary>Hint</summary>

```java
double own = 0;
double all = 0;
for (VotingArea county : counties) {
    all += county.land().si;
    if (winner(county).equals(candidate)) {
        own += county.land().si;
    }
}
return own / all;
```

For the votes, `county.totalVotes()` gives you all votes, also those for the other candidates.

</details>

<details>
<summary>The answer</summary>

| | Part of the land | Part of the votes |
|---|---|---|
| Donald Trump | 87.8% | 49.8% |
| Kamala Harris | 12.2% | 48.3% |

The other votes, almost 2%, were for other candidates. So the map shows a difference of 88 to 12, and the voters made it 50 to 48.

</details>

## Step 3: give every vote the same land

Where does all that red come from? Compare two places. In Los Angeles County, 3,728,427 people voted. In Loving County, in Texas, 97 people did. On the map, Los Angeles is only 6 times as large.

So let's make a fair map: every vote gets the same piece of land, 100 by 100 meters. Every county becomes a circle, and all its votes have to fit in it.

1. Finish the method `radius`. How large is the circle of Los Angeles County? And the one of Loving County?
2. Finish the method `circleMap`. Where are the large circles?
3. Some small circles hide under a large one. How do you solve that?

<details>
<summary>Hint: the radius</summary>

The area of a circle is π times the radius times the radius. You know the area, so you go back: divide by π, and take the square root.

```java
double area = votes * LAND_FOR_A_VOTE.si;
double meters = Math.sqrt(area / Math.PI);
return new Length(meters, Length.Unit.m);
```

</details>

<details>
<summary>Hint: the circles</summary>

`county.middle()` is the place in the middle of a county. So this is its circle:

```java
GeoPolygon circle = GeoPolygon.circle(county.middle(),
        radius(county.totalVotes()));
```

The map draws the areas in the order in which you add them. The last one is on top.

</details>

<details>
<summary>What the map should look like</summary>

![The same map with circles. Large blue circles and large red circles lie around the big cities, most of them in the east and in California. In the wide middle of the country, there are only tiny red dots](circle_map.png)

</details>

<details>
<summary>The answer</summary>

1. The circle of Los Angeles County has a radius of **109 kilometers**. The one of Loving County has **0.56 kilometers**, too small to see.
2. Around the big cities. In the wide red middle of the map, not many people live.
3. Add the largest circles first, and the small ones after that:

```java
List<VotingArea> sorted = COUNTIES.stream()
        .sorted(Comparator.comparingInt(VotingArea::totalVotes)
                .reversed()).toList();
```

</details>

## Step 4: how close was it?

There is a second problem. A county with 51% for Trump gets the same red as a county with 95%. All the voters for the other one disappear.

So let's make five groups. For that, we only count the votes for Trump and Harris. The method `shade` makes the color: the closer it was, the lighter.

1. Finish the method `partOfTrump`: 1 if everybody voted for Trump, 0 if everybody voted for Harris.
2. Finish the method `group`. It turns 0 to 0.2 into group 0, 0.2 to 0.4 into group 1, and so on until group 4.
3. Finish the method `closeMap`. `GROUPS.get(group)` is the name of a group, and `shade((group + 0.5) / 5)` its color.
4. How many people voted in a county where it was close, so where both had less than 60%?

<details>
<summary>Hint</summary>

Times 5, that's 0 to 5. With `(int)`, you throw away everything after the point:

```java
int group = (int) (part * 5);
```

What happens if the part is exactly 1? There is no group 5. With `Math.min(group, 4)`, it stays in group 4.

</details>

<details>
<summary>What the map should look like</summary>

![The first map again, in five shades from dark red to dark blue. The middle of the country is dark red. Along the coasts and around the big lakes, many counties are nearly white](close_map.png)

</details>

<details>
<summary>The answer</summary>

| Group | Counties | Votes |
|---|---|---|
| Harris more than 80% | 21 | 3.7 million |
| Harris 60 to 80% | 194 | 38.6 million |
| Both less than 60% | 621 | 66.6 million |
| Trump 60 to 80% | 1,483 | 40.0 million |
| Trump more than 80% | 794 | 6.2 million |

**66.6 million**, more than 4 out of 10 voters. And the darkest red covers a large part of the map, but only 4 out of 100 voters live there.

</details>

## Step 5: the voters that you don't see

On the map of step 1, a county is red or blue. How many people live in a county with the color of the other one?

Finish the method `votesInCountiesOf`. How many people voted for Harris in a red county? And how many voted for Trump in a blue one?

<details>
<summary>The answer</summary>

**28.1 million** people voted for Harris in a red county, and **27.8 million** people voted for Trump in a blue one. It's almost the same. Together, that is **more than 1 out of 3** voters, and the first map shows none of them. Did you guess that?

</details>

## What it means for people

A map feels like a fact. If you look at a map that is nearly all red, you may think that nearly everybody agrees. Somebody who lives there and voted for Harris may think: I'm the only one. And the same happens to a voter for Trump in a blue city.

In 2019, the data scientist Karim Douïeb made the same kind of map with circles, for the election of 2016. Some people say it in five words: "Land doesn't vote. People do."

You see the same trick, often by accident, on maps about illnesses, money or the internet. So ask yourself with every map: does the color stand for land, or for people?

## How sure is this?

- **From real sources:** the votes for every county, its outline and its land. If you add up all counties, you miss about 5,000 of the 155 million votes that are in the official results.
- **Our choice:** 100 by 100 meters for a vote. With more land, all circles grow, and they cover each other more. The borders of the five groups are our choice too.

**Left out:**

- **How a president really wins.** Not with land, and not with the most votes in the whole country either. Every state has a number of **electors**, 538 together. In 48 states and in Washington, D.C., the winner gets all of them. Trump got 312, and Harris 226.
- **The parts of Alaska.** Alaska doesn't count its votes in the way of the counties, so here it is one large area. That matters for the land: it is 16% of the whole country. See the extra challenges.
- **People who didn't vote.** Children, people who stayed at home, and people who weren't allowed to vote aren't on any of these maps.

These are votes that people counted, so the numbers are nearly exact. Only the drawing can fool you.

## Extra challenges

**Half of the votes.** Start with the county with the most votes, then the next one, and so on. How many counties do you need for half of all votes?

<details>
<summary>The answer</summary>

**160 counties**, only 5% of them. The other 2,953 counties have the other half.

</details>

**Without Alaska.** Leave Alaska out, and calculate the land again. Does it change the story?

<details>
<summary>The answer</summary>

Hardly. Trump has 85.5% of the land, and Harris 14.5%.

</details>

**Whole states.** Give every state one color. In how many states did each of them get the most votes?

<details>
<summary>Hint</summary>

`county.state()` is the name of the state. This gives you a list of all states:

```java
List<String> states = COUNTIES.stream().map(VotingArea::state)
        .distinct().toList();
```

And this gives you the counties of one state:

```java
List<VotingArea> own = COUNTIES.stream()
        .filter(county -> county.state().equals(state)).toList();
```

`partOfVotes` takes any list of counties, so also this one.

</details>

<details>
<summary>The answer</summary>

Trump **31**, and Harris **20** with Washington, D.C., which isn't a state. So the map with states is less red than the map with counties.

</details>

**Your own country.** Find the results of an election in your own country, for every town. Is there a color that looks larger than it is?

<details>
<summary>The answer</summary>

It depends on your country. In many countries, a few cities have a lot of people on little land. So a party that is strong in the cities looks too small on the map, and a party that is strong in the countryside looks too large.

To be sure, do what you did in step 2: compare its part of the land with its part of the votes.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The votes:** MIT Election Data and Science Lab, [County Presidential Election Returns 2000-2024](https://doi.org/10.7910/DVN/VOQCHQ), free for everybody.
- **The outlines and the land of the counties:** [U.S. Census Bureau](https://www.census.gov/geographies/mapping-files/time-series/geo/cartographic-boundary.html).
- **The land around them:** made with [Natural Earth](https://www.naturalearthdata.com).
- **The official results, to check ours, and the 312 and 226 electors:** [Federal Election Commission](https://www.fec.gov/resources/cms-content/documents/2024presgeresults.pdf).
- **How the electors work:** [National Archives](https://www.archives.gov/electoral-college/about).
- **Why red and blue:** [Red states and blue states](https://en.wikipedia.org/wiki/Red_states_and_blue_states) on Wikipedia.
- **The map of Karim Douïeb:** [Core77, 15 October 2019](https://www.core77.com/posts/90771/A-Great-Example-of-Better-Data-Visualization-This-Voting-Map-GIF).

**Next:** [How does the world vote?](../4_how_the_world_votes/how_the_world_votes.md), about 171 parliaments, and a question with two answers.
