# Who draws the borders?

**Nobody changes their vote, and still another party wins. How do you win an election with a pencil?**

![Twice the same 15 voters: 9 red and 6 blue, in 3 districts of 5. With the borders on the left, red wins all 3 districts. With the borders on the right, blue wins 2 of the 3](two_maps.svg)

In 1812, the state of Massachusetts drew new borders for its elections. One of the districts had such a strange shape that people saw a salamander in it. The governor was called Elbridge Gerry, so a newspaper in Boston named the beast the **gerrymander**. More than 200 years later, that is still the word for drawing borders to win.

In this exercise, you do it yourself, with real votes. You also find out how to catch somebody who did it.

- **Level:** 2, from about 15 years old
- **Geography:** districts, neighbors on a map, and how a border decides who wins
- **Java:** maps, sets, a queue, and a search that sometimes takes a step back
- **You get:** the 99 counties of Iowa with [their votes](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/usa/mit-election-lab/votes_2024.csv), [the real districts](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/usa/iowa-legislature/districts.csv), and the search

## The geography: four districts in Iowa

Iowa is a state in the middle of the United States. It has 99 **counties**, a bit like large municipalities. For the House of Representatives, the counties are divided into four **districts**. Every district chooses one person: the candidate with the most votes.

After every count of the people, every ten years, the districts are drawn again. In many states, politicians do that. Iowa is special. There, the law forbids using the results of older elections, and districts don't cut through counties.

We use the votes for president of November 2024, for Donald Trump and Kamala Harris. They were not elected in these districts, but the votes show how people think in every county.

**Guess first:** Donald Trump got 56% of the votes in Iowa, and Kamala Harris 43%. In how many of the 4 districts can Harris win, if a computer searches for the best borders: **1**, **2** or **3**?

## Step 1: who wins the real districts?

Open `exercises/src/main/java/jquanta/geography/exercises/level2/WhoDrawsTheBorders.java` and run it. You see the four real districts. The program can't count votes yet, so for now, it makes all of them red.

A map of districts is a `Map<String, Integer>` here, which we call a **plan**: for every county, the number of its district. `REAL` is the real one. `COUNTIES.get("Polk County")` gives you the votes of a county, and `countiesOf(plan, 2)` gives you the names of the counties in district 2.

1. Finish the method `votes`: all votes for this candidate in one district.
2. Finish the method `districtsOf`: in how many districts does this candidate have more votes than the other one?
3. How many districts does each of them win, on the real map?

<details>
<summary>Hint</summary>

```java
int sum = 0;
for (String county : countiesOf(plan, district)) {
    sum += COUNTIES.get(county).votes(candidate);
}
return sum;
```

`other(candidate)` is the name of the other one.

</details>

<details>
<summary>What the map should look like</summary>

![The 99 counties of Iowa in four shades of red, one for each district](real_map.png)

</details>

<details>
<summary>The answer</summary>

| District | Counties | Trump | Harris |
|---|---|---|---|
| 1 | 20 | 53.3% | 44.9% |
| 2 | 22 | 54.1% | 44.2% |
| 3 | 21 | 51.3% | 46.9% |
| 4 | 36 | 64.8% | 33.5% |

Trump wins **all 4**, with 56% of the votes. Harris has 43%, and wins none.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/geography/exercises/level2/WhoDrawsTheBordersTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: which maps are allowed?

You can't just do anything. We have two rules, a lot like the real ones:

- Every district is **in one piece**. You can walk from each county to every other one, without leaving the district.
- Every district has about **a quarter of the votes**, at most 6% more or less.

1. Finish the method `sizeDifference`. A district with 5% more votes than a quarter gives 0.05, and so does one with 5% less. `QUARTER` is a quarter of all votes.
2. Finish the method `isConnected`. Start in one county, and visit its neighbors, and their neighbors. Did you see them all?
3. Finish the method `isAllowed`: both rules, for all districts. Is the real map allowed?

<details>
<summary>Hint: in one piece</summary>

You need a set of counties that you have seen, and a queue of counties that you still have to visit:

```java
while (!toVisit.isEmpty()) {
    String county = toVisit.remove();
    for (String neighbor : NEIGHBORS.get(county)) {
        if (counties.contains(neighbor) && seen.add(neighbor)) {
            toVisit.add(neighbor);
        }
    }
}
```

`seen.add` gives you `false` if the county was in the set already. In the same way, the sea found its way in [Which part of the Netherlands is below the storm?](https://jquanta.dev/climate/exercises/docs/level-2/2_below_the_storm/below_the_storm.html), in JQuanta Climate.

</details>

<details>
<summary>The answer</summary>

Yes. The largest difference is in district 4: **5.4%** less than a quarter. The real districts have almost exactly the same number of *people*. But not everybody votes, and children can't.

</details>

## Step 3: take the pencil

Now you want Harris to win two districts. There are far too many maps to try them all. So let the computer search:

- Start with the real map, and move one county to the district next to it.
- Is the new map closer to what you want? Keep it.
- Is it worse? Then *sometimes* keep it anyway, above all at the start. If you never take a step back, you get stuck.

This way of searching is called **simulated annealing**, after the way in which hot metal slowly cools down. The method `search` does it for you, but it doesn't know yet what you want.

1. Finish the method `leads`. For every district, it gives the lead of a candidate in percent: 48% against 52% is a lead of -4. The best one comes first.
2. Finish the method `distanceToGoal`. It is 0 if the map is perfect. Add the percents that a district is too large or too small, after the first 6. For the best districts of your candidate, add what is missing to a lead of 1%.
3. Show the map of `search(HARRIS, 2, 40_000, new Random(5))`. How do the districts look?

<details>
<summary>Hint</summary>

`Math.max(0, ...)` keeps only what is wrong, and forgets the rest:

```java
double tooMuch = sizeDifference(plan, district) - ROOM;
distance += Math.max(0, 100 * tooMuch);
```

For the leads, `leads(plan, candidate).subList(0, districts)` gives you only the best ones, and each of them adds `Math.max(0, LEAD - lead)`.

With another number in `Random`, you get another map. Sometimes the search fails, and then you get `null`.

</details>

<details>
<summary>What the map should look like</summary>

![The same counties. Two blue districts lie in the middle of Iowa. A dark red district winds between them, and a light red one lies along the north and the west of the state](map_for_harris.png)

</details>

<details>
<summary>The answer</summary>

| District | Counties | Trump | Harris |
|---|---|---|---|
| 1 | 30 | 60.5% | 37.7% |
| 2 | 15 | 48.2% | **50.0%** |
| 3 | 11 | 47.8% | **50.4%** |
| 4 | 43 | 65.9% | 32.4% |

Harris wins **2 of the 4**, and not one voter changed their mind. The two districts of Harris are just large enough to win. In the other two, Trump wins with a lot more than he needs. That is the whole trick, and it works for every party.

</details>

## Step 4: count the wasted votes

How can you measure this? One idea is to count the votes that did nothing. If you lose a district, all your votes there are **wasted**. If you win it, only the ones above half are.

1. Finish the method `wastedVotes`. Only count the votes for the two.
2. Finish the method `efficiencyGap`. Take the wasted votes of Harris, minus those of Trump, and divide by all votes for the two.
3. In the United States, some people said that more than 7% is suspicious. Which of the two maps is suspicious?

<details>
<summary>The answer</summary>

| | Trump wasted | Harris wasted | Efficiency gap |
|---|---|---|---|
| The real map | 110,000 | 707,000 | 36.6% for Trump |
| Your map | 512,000 | 305,000 | 12.6% for Harris |

Both. And the real map is much worse! But wait: by law, nobody was allowed to look at the votes when that map was drawn. So did somebody cheat, or is something wrong with our measure?

</details>

## Step 5: ask a thousand blind people

Imagine thousands of people who draw a map by accident, without knowing the votes. If the real map looks like theirs, it's nothing special. If it doesn't, somebody has something to explain.

1. Finish the method `randomMaps`. Start with the real map and call `change` many times. Only keep a change if the map is allowed. After every 100 changes, put the map in the list.
2. Make 3,000 maps. On how many of them does Harris win no district? And one, or two?
3. Show the `secondBestChart`. To win two districts, she has to win her second best one too. Where is the real map, and where is yours?

<details>
<summary>Hint</summary>

```java
Map<String, Integer> changed = change(plan, random);
if (isAllowed(changed)) {
    plan = changed;
}
```

It takes a few seconds.

</details>

<details>
<summary>What the chart should look like</summary>

![A chart with a hill between -12 and -5 percent, for the random maps. The line of the real map goes through the hill, at -8.6. The line of the map of step 3 is far to the right, at 1.8](random_maps.png)

</details>

<details>
<summary>The answer</summary>

| Districts for Harris | Maps |
|---|---|
| 0 | 2,837 |
| 1 | 163 |
| 2 or more | 0 |

The line of the real map goes through the hill. It is a normal map. **Your** map is far away from all others. Nobody would draw it by accident.

So why does Harris win nothing on a normal map? Because of where people live. Her voters are in a few cities, and around each of them, there are many voters for Trump. That's geography, and nobody cheated.

</details>

## What it means for people

If a district is drawn for a party, its voters hardly matter anymore: everybody knows who will win. The politician chooses the voters, instead of the other way around.

That's why scientists make random maps like yours, in much larger numbers. For Pennsylvania, researchers compared the real map of 2012 with 20,000 others, and it was far outside of them. The highest court of that state had thrown that map away.

But look at Iowa again. The map is honest, and still 43% of the voters get nothing. An honest pencil is not the same as a fair result. With lists of parties, there are no borders to draw. In [How does the world vote?](../4_how_the_world_votes/how_the_world_votes.md), you see who does that.

## How sure is this?

- **From real sources:** the votes, the counties and the four districts.
- **Our choice:** 6% room, and 100 changes between two maps.
- **By chance:** the search and the random maps. With other numbers in `Random`, you get other maps. With `new Random(2)`, one district for Harris comes up 288 times instead of 163, and two still never.

**Left out:**

- **People.** By law, the real districts have nearly the same number of *people*, with much less room than our 6% of the votes.
- **Other rules.** Real districts in Iowa must also be compact, without long tails. Your map from step 3 would not pass that. But see the extra challenges: a neat map can be unfair too.
- **Other votes.** In an election for the House, people choose another candidate, and some of them another party than for president.

So nobody can say how many seats Harris's party would really win with your map. But that borders can decide who wins is certain: you just did it.

## Extra challenges

**Three for Harris.** Can the search find a map with three districts for her?

<details>
<summary>The answer</summary>

We didn't find one. With 43% of the votes, she would need three narrow wins and one very big loss. That doesn't prove that there is none.

</details>

**Your own measure.** Your map from step 3 looks strange. So make a rule for a nice shape: count the pairs of neighbors that are in different districts. A map with short borders has fewer of them. Can Harris still win two districts on a neat map?

<details>
<summary>Hint</summary>

Go through `NEIGHBORS`, and count every pair only once. Then use your number in `distanceToGoal`: for every pair above 40, add 0.25. Now the search looks for a map that is good for Harris *and* neat.

</details>

<details>
<summary>The answer</summary>

| Map | Pairs in different districts |
|---|---|
| The real map | 51 |
| The random maps, on average | 62 |
| Your map from step 3 | 73 |
| A neat map for Harris | **40** |

Yes, she can. This map is neater than the real one, and Harris still wins **two** districts:

![The counties of Iowa in four districts with short borders. A blue block of 6 counties lies in the middle, and a second blue district lies in the east](neat_map.png)

So a nice shape doesn't prove that a map is honest.

</details>

**Another state.** [`VotingArea`](https://github.com/jquanta/jquanta-geography/blob/master/lib/src/main/java/jquanta/geography/elections/VotingArea.java) has all states. Wisconsin was very close in 2024: 49.6% for Trump and 48.7% for Harris. It has 8 real districts. You don't have those, so make your own first map. Can you make 8 districts of whole counties?

<details>
<summary>The answer</summary>

No. With 8 districts, each one needs 12.5% of the votes. But Milwaukee County alone has 13.6%. That's 9% too much, and our rule allows only 6%. In reality, the borders in Wisconsin cut through counties.

Take 4 districts instead. Then Milwaukee County fits, and you can start to draw.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The votes:** MIT Election Data and Science Lab, [County Presidential Election Returns 2000-2024](https://doi.org/10.7910/DVN/VOQCHQ), free for everybody.
- **The outlines of the counties:** [U.S. Census Bureau](https://www.census.gov/geographies/mapping-files/time-series/geo/cartographic-boundary.html).
- **The real districts:** [Iowa Code, section 40.1](https://www.legis.iowa.gov/docs/code/2026/40.1.pdf).
- **The rules for drawing them:** [Iowa Code, chapter 42](https://www.legis.iowa.gov/docs/code/2027/42.pdf).
- **The salamander:** [Library of Congress](https://blogs.loc.gov/loc/2024/07/gerrymandering-the-origin-story/).
- **Wasted votes and the 7%:** [Efficiency gap](https://en.wikipedia.org/wiki/Efficiency_gap) on Wikipedia.
- **The 20,000 maps of Pennsylvania:** [States of Disarray](https://arxiv.org/html/2503.13521v1), a study from 2025.

**Next:** [The same votes, another parliament](../6_another_parliament/another_parliament.md), about a real election, counted with the rules of other countries.
