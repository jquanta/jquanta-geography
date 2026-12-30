# How does the world vote?

**Lists of parties are the most common way to choose a parliament. So most people in the world vote like that. Right?**

![The same votes, counted in two ways. A purple party has 50% of the votes, and two others have 30% and 20%. If the most votes win in each of 10 districts, purple gets all 10 seats. With lists of parties, they get 5, 3 and 2](parliaments_and_people.svg)

In the Netherlands, a party with 20% of the votes gets about 20% of the seats in parliament. In the United Kingdom, that same party could end up with nearly nothing. The voters didn't change. The rules did.

Somebody once chose those rules, in every country. In this exercise, you put 171 parliaments on the map. Then you find out which way of voting is the most common, and why that question has two answers.

- **Level:** 2, from about 15 years old
- **Geography:** political geography, countries and people, and patterns on a map
- **Java:** lists of objects, an `enum`, searching for the nearest one, and a bit of chance
- **You get:** 171 parliaments with their electoral system, their place and their people, and an empty map

## The geography: six ways to choose a parliament

The rules that turn votes into seats are called an **electoral system**. There are hundreds of variations, but most of them belong to one of six families:

| In the program | How it works | For example in |
|---|---|---|
| `PLURALITY` | The country has districts. In each one, the candidate with the most votes wins, also with 35% | United Kingdom, India, Canada |
| `TWO_ROUNDS` | The same, but if nobody has more than half, there is a second round | France |
| `RANKED` | Voters put the candidates in order: 1, 2, 3 | Australia, Ireland |
| `LIST` | You choose a party or somebody on its list. The seats follow the votes | Netherlands, Brazil, South Africa |
| `MIXED` | Some seats are for districts, and others for lists | Germany, Mexico, Japan |
| `ONE_VOTE` | A district has a few seats, but you have one vote | Vanuatu, Kuwait |

The list comes from V-Dem, a project of thousands of experts who describe the rules in every country. It looks at the last election until 2025. If a parliament has two houses, it is the lower house, such as the House of Commons.

**Guess first:** which part of all these people live in a country with lists of parties: about **a quarter**, **half**, or **three quarters**?

## Step 1: a circle for every parliament

Open `exercises/src/main/java/jquanta/geography/exercises/level2/HowTheWorldVotes.java` and run it. You see the world, still empty.

[`PARLIAMENTS`](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/world/v-dem/systems.csv) is a list. Every [`Parliament`](https://github.com/jquanta/jquanta-geography/blob/master/lib/src/main/java/jquanta/geography/elections/Parliament.java) knows its `country()`, its `middle()`, its `people()` and its `system()`.

1. Finish the method `with`: only the parliaments with this electoral system.
2. Finish the method `parliamentMap`. Give every parliament a circle, all of the same size, in the color of its system.
3. Which system do you see the most? How many parliaments have it? Where do you see mostly red?

<details>
<summary>Hint</summary>

```java
for (Parliament parliament : PARLIAMENTS) {
    ElectoralSystem system = parliament.system();
    map.addArea(system.description(),
            GeoPolygon.circle(parliament.middle(), SAME_FOR_ALL),
            color(system));
}
```

`ElectoralSystem.values()` gives you all six, for a loop that counts.

</details>

<details>
<summary>What the map should look like</summary>

![A map of the world with 171 circles. Most of Europe and South America is blue. India and its neighbors, North America and parts of Africa are red](parliament_map.png)

</details>

<details>
<summary>The answer</summary>

| System | Parliaments |
|---|---|
| Lists of parties | **76** |
| Districts and lists | 35 |
| The most votes win | 33 |
| Two rounds | 18 |
| One vote for a few seats | 5 |
| Voters make an order | 4 |

Lists win easily. They are in most of Europe and South America. Red is in North America, around India, and in parts of Africa.

The circles look like eggs, because this map keeps the size of everything right, and not the shape. [Why does Greenland look as big as Africa?](../../level-1/2_greenland_and_africa/greenland_and_africa.md) is about that.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/geography/exercises/level2/HowTheWorldVotesTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: a circle for every person

On this map, Malta has the same circle as India. But India has more than 2,700 times as many people. So now every person gets the same piece of land: 50 by 50 meters.

1. Finish the method `radius`. How large is the circle of India? And the one of Malta?
2. Finish the method `peopleMap`. Add the large circles first, so that the small ones stay on top.
3. Which color do you see the most now?

<details>
<summary>Hint</summary>

All people together need `people * LAND_FOR_A_PERSON.si` square meters. The area of a circle is π times the radius times the radius. So divide by π, and take the square root with `Math.sqrt`.

For the order:

```java
List<Parliament> sorted = PARLIAMENTS.stream()
        .sorted(Comparator.comparingInt(Parliament::people)
                .reversed()).toList();
```

</details>

<details>
<summary>What the map should look like</summary>

![The same map, but the circles follow the number of people. A very large red circle covers India, and most circles in Europe are now small](people_map.png)

</details>

<details>
<summary>The answer</summary>

1. The circle of India has a radius of **1,043 kilometers**, and the one of Malta **20 kilometers**.
2. Now it is red that you see first. Most of the blue circles in Europe are small.

</details>

## Step 3: two answers to one question

1. Finish the method `partOfPeople`: which part of the people live in a country with this system?
2. Print it for all six systems. Compare it with your guess.
3. Do it once more, without India. What changes?

<details>
<summary>Hint</summary>

This makes a list without India:

```java
List<Parliament> withoutIndia = PARLIAMENTS.stream()
        .filter(p -> !p.country().equals("India")).toList();
```

</details>

<details>
<summary>The answer</summary>

| System | Part of the people | Without India |
|---|---|---|
| The most votes win | **47.3%** | 32.1% |
| Lists of parties | 24.0% | 30.9% |
| Districts and lists | 20.5% | 26.3% |
| Two rounds | 6.7% | 8.6% |
| One vote for a few seats | 1.0% | 1.2% |
| Voters make an order | 0.6% | 0.8% |

So only 33 countries use "the most votes win", but nearly half of the people live there. One country makes that difference. Without India, red and blue are almost equal.

And lists of parties? They have 76 of the 171 parliaments, but only about **a quarter** of the people. Was that your guess?

Both answers are right. One question is about countries, and the other one about people.

</details>

## Step 4: do neighbors vote in the same way?

On the map, the same colors often lie together. Or do you only think so? People see patterns everywhere, also in dots that fell by accident. So let's count.

1. Finish the method `nearest`: the parliament closest to this one. `distanceTo` gives you the distance over the round Earth.
2. Finish the method `sameAsNearest`: how many parliaments have the same system as the nearest one?
3. That number means nothing without a second one: what if somebody had mixed all the systems, and dealt them out like cards? Finish the method `sameByChance`.

<details>
<summary>Hint: by chance</summary>

Take a parliament with lists. There are 170 others, and 75 of them have lists too. So the chance that the nearest one has lists is 75 out of 170. And there are 76 parliaments like this one, so together you expect 76 × 75 / 170 = 33.5 of them.

Do this for all six systems, and add it up.

</details>

<details>
<summary>The answer</summary>

**66** of the 171 parliaments have the same system as the nearest one. By chance, you would expect about **49**. So neighbors do look like each other, but far from always.

One reason is history. The British took "the most votes win" with them to their colonies, and about 70% of the places that were British still had it when experts counted. Of 27 places that were French, 11 had two rounds, as in France.

</details>

## What it means for people

The rules decide who gets heard. With "the most votes win", you have one person who speaks for your town, and you know their name. But if you vote for a small party, your vote may do nothing. With lists, nearly every vote counts, but often no party has more than half of the seats, so parties have to work together.

Neither one is the right one, and countries do change their minds. In 1993, the people of New Zealand voted about their own rules. 53.9% wanted something new, so New Zealand went from red to green on your map.

Good rules are not enough. On this map, there are also countries where only one party may take part, or where voters are afraid. The color tells how votes are counted. It doesn't tell if people are free to vote.

## How sure is this?

- **From real sources:** the electoral systems, the places and the people. The number of people is in most cases from 2019, and it includes children.
- **Our choice:** six families. V-Dem has 13 groups. Germany and Japan are both green here, although their rules work out very differently. We also changed three countries, because other sources disagreed with V-Dem: [see what we changed](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/world/v-dem/SOURCE.md).

**Left out:**

- **Countries that aren't in the list.** V-Dem has no electoral system for China and Saudi Arabia, for example, and very small countries are missing. So our 100% is not the whole world. With China, all the parts would be smaller.
- **Changes after 2025.** Rules change. Look it up if you need to be sure about one country.
- **Who is a country.** Not everybody agrees about that. This is the list of V-Dem. We don't choose a side, and that's also why there are no borders on the map.

So don't trust the last digit. But 47% against 24% is a large difference. A few countries more or less don't change that, unless they are as large as India.

## Extra challenges

**The largest ones.** Which country has the most people, for every system?

<details>
<summary>The answer</summary>

| System | Largest country |
|---|---|
| The most votes win | India |
| Lists of parties | Indonesia |
| Districts and lists | Russia |
| Two rounds | Vietnam |
| One vote for a few seats | Afghanistan |
| Voters make an order | Australia |

Afghanistan had its last election for a parliament in 2018, before the Taliban took over.

</details>

**Very alone.** Which country with lists is the farthest away from the next country with lists?

<details>
<summary>The answer</summary>

**Fiji**, in the Pacific Ocean. The nearest other one is Timor-Leste.

</details>

**Two families.** Germany and Japan are both green on your map, with districts and lists. But they don't work in the same way. Look up their last elections. Which part of the votes did the largest party get, and which part of the seats?

<details>
<summary>The answer</summary>

| | Votes for its list | Seats |
|---|---|---|
| Germany, 2025: CDU/CSU | 28.5% | 208 of 630, or 33% |
| Japan, 2026: LDP | 36.7% | 316 of 465, or 68% |

In Germany, the lists decide about **all** seats. So they repair what the districts did wrong. The party still gets a bit more than 28.5%, because votes for parties that stayed too small don't count. New Zealand works like that too.

In Japan, the lists are only for **their own** seats. The districts are a second election next to it, and there, the most votes win. Nothing is repaired.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The electoral systems:** [V-Dem](https://doi.org/10.23696/vdemds26), Varieties of Democracy, version 16. You may use and share them with the license CC BY-SA 4.0.
- **The places, the people and the land:** made with [Natural Earth](https://www.naturalearthdata.com).
- **What the British and the French left behind:** [ACE Electoral Knowledge Network](https://aceproject.org/main/english/es/esb03.htm).
- **The vote in New Zealand:** [Electoral Commission of New Zealand](https://elections.nz/democracy-in-nz/25-years-of-mmp/a-royal-commission-and-two-referendums/).
- **The elections in Germany and Japan:** [2025 German federal election](https://en.wikipedia.org/wiki/2025_German_federal_election) and [2026 Japanese general election](https://en.wikipedia.org/wiki/2026_Japanese_general_election) on Wikipedia.

**Next:** [Who draws the borders?](../5_who_draws_the_borders/who_draws_the_borders.md), about winning an election with a pencil.
