# The same votes, another parliament

**Take all votes of a real election, and count them with the rules of another country. Who wins now?**

![Two bars of 650 seats. In the real parliament, Labour has 411 seats, more than half, and Reform UK has 5. The second bar, with the rules of the Netherlands, is still empty](two_parliaments.svg)

On 4 July 2024, nearly 29 million people voted for the parliament of the United Kingdom. One of every three chose Labour. The next day, that party had almost two of every three seats, and it could govern alone.

More than four million people voted for Reform UK. That party got 5 seats. The Liberal Democrats had fewer votes, and got 72. Nobody cheated, and nobody made a mistake. These are the rules, and other countries have other rules. In this exercise, you try five of them.

- **Level:** 2, from about 15 years old
- **Geography:** how a country turns votes into power, and why the place where you vote can matter
- **Java:** choosing from a list with a rule, and working with a library that somebody else made
- **You get:** the real votes for 15 parties, in the whole country and in each of its 12 regions

## The geography: from votes to seats

The United Kingdom is divided into 650 **districts**. In each of them, one person wins: the one with the most votes. All other votes in that district do nothing. If your party comes second everywhere, you can have millions of votes and no seats.

Many other countries use **lists**. A party with 10% of the votes gets about 10% of the seats. But "about" is a problem, because you can't cut a seat into pieces. So every country needs a rule for the last seats. Many countries also have a **threshold**: a party that gets too few votes gets nothing at all.

You don't have to write those rules yourself. They are in the library JQuanta Maths, and you give them the votes:

- `DivisorMethod.D_HONDT` is a bit better for large parties.
- `DivisorMethod.SAINTE_LAGUE` treats large and small parties the same.
- `QuotaMethod.HARE` gives everybody their full seats first. The seats that are left go to the largest remainders.

Would you like to know how they work inside? You build them in [Who won the vote?](https://jquanta.dev/maths/exercises/docs/level-2/8_who_won_the_vote/who_won_the_vote.html), in JQuanta Maths.

The classes for voting are in the package `jquanta.maths.voting`, and `Fraction` is in `jquanta.common`. Your editor can add the `import` lines for you.

**Guess first:** Labour has 411 of the 650 seats. How many would it have with the rules of the Netherlands: about **230**, **330** or **410**?

## Step 1: the real parliament

Open `exercises/src/main/java/jquanta/geography/exercises/level2/AnotherParliament.java` and run it. You see every party, with its part of the seats and its part of the votes.

[`VOTES`](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/united-kingdom/parliament/parties.csv) is a `Tally`: all votes together. `REAL` is of the class `Seats`: the parliament that came out. You ask both of them in the same way:

```java
System.out.println(VOTES.of("Labour") + " votes");
System.out.println(REAL.of("Labour") + " seats");
System.out.println(REAL.total() + " seats in all");
```

1. Finish the method `majority`. It gives the party with **more than half** of all seats, or `"nobody"`.
2. How many votes did Labour need for one seat? And Reform UK?
3. The program also prints a **distance**. That is one number for how far the seats are from the votes, and 0 is perfect. A political scientist, Michael Gallagher, thought of it. How large is it here?

<details>
<summary>Hint</summary>

Go through all parties with `seats.seats().keySet()`. Half of 650 is 325, and that's not *more* than half.

</details>

<details>
<summary>The answer</summary>

| Party | Votes | Seats | Votes for one seat |
|---|---|---|---|
| Labour | 33.7% | 411 | 23,622 |
| Conservatives | 23.7% | 121 | 56,437 |
| Liberal Democrats | 12.2% | 72 | 48,877 |
| Reform UK | 14.3% | 5 | 823,522 |
| Greens | 6.4% | 4 | 460,781 |

Labour has more than half. A seat of Reform UK took 35 times as many votes as a seat of Labour.

The distance is **23.7**. That's a lot. In the United Kingdom, it had never been so large.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/geography/exercises/level2/AnotherParliamentTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: the Netherlands

The Netherlands doesn't have districts that win or lose. The whole country is one list. Divide all votes by the number of seats, and you know the price of one seat. A party that can't pay for one full seat gets nothing. The rest is divided with the method of D'Hondt.

1. Finish the method `netherlands`. Keep only the parties with at least 1/650 of all votes.
2. Take `OTHERS` out as well. Those are many small parties and people without a party. Together they are large, but they aren't one party.
3. Who has more than half now? What is the distance?

<details>
<summary>Hint</summary>

Both rules in one go, and then the seats:

```java
Tally<String> enough = VOTES
        .withAtLeast(new Fraction(1, SEATS))
        .only(party -> !party.equals(OTHERS));
return DivisorMethod.D_HONDT.divide(enough, SEATS);
```

</details>

<details>
<summary>The answer</summary>

| Party | Real | As in the Netherlands |
|---|---|---|
| Labour | 411 | **227** |
| Conservatives | 121 | 160 |
| Reform UK | 5 | **96** |
| Liberal Democrats | 72 | 82 |
| Greens | 4 | 43 |
| Scottish National Party | 9 | 17 |

Labour goes from 411 seats to **227**, so about 230 was the right guess. **Nobody** has more than half now. The distance is only 2.4.

Labour is still the largest, but it has to work together with others. With the Liberal Democrats, it has 309 seats. That's not enough: more than half is 326.

</details>

## Step 3: Germany and Denmark

These two countries have a real threshold, and also a way around it:

- **Germany:** you need 5% of the votes, *or* the most votes in at least 3 districts. The seats go by the method of Sainte-Laguë.
- **Denmark:** you need 2% of the votes, *or* a seat from a district. The seats go by the largest remainder.

1. Finish the method `reaches`: did this party get at least so many percent of all votes?
2. Finish the method `germany`. For the districts, use the real ones: `REAL.of(party)`.
3. Finish the method `denmark`. It gets the number of seats, because you need that in step 6.
4. Which small parties are in the German parliament, and why?

<details>
<summary>Hint</summary>

"Or" is `||` in Java. And without decimals, you can't make a mistake with rounding: `100 * votes >= percent * all`.

</details>

<details>
<summary>The answer</summary>

| Party | As in Germany | As in Denmark |
|---|---|---|
| Labour | 231 | 228 |
| Conservatives | 162 | 160 |
| Reform UK | 98 | 97 |
| Liberal Democrats | 84 | 83 |
| Greens | 44 | 43 |
| Scottish National Party | 17 | 17 |
| All others | 14 | 22 |

Nobody has more than half. The distances are 2.8 and 2.5.

In Germany, the others are Plaid Cymru from Wales, and Sinn Féin and the Democratic Unionists from Northern Ireland. They have less than 1% of the votes. But they live close together, so they win at least 3 districts. The Scottish National Party is far below 5% too, and gets in the same way. The Workers Party had almost as many votes as Sinn Féin, but they were spread out over the country. It gets nothing.

So even with a list for the whole country, **where** your voters live can matter.

</details>

## Step 4: Spain

In Spain, every province has its own seats and its own lists. So a party can't add up its votes from the whole country. In every province, it needs at least 3%, and the seats go by D'Hondt.

[`REGIONS`](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/united-kingdom/parliament/regions.csv) has the 12 regions of the United Kingdom. Each `Region` has a name, a number of `districts` and its own `votes`.

1. Finish the method `spain`. Divide the seats of every region, and add them up. Every region gets as many seats as it has districts now.
2. Compare it with the Netherlands. Which parties win a bit, and which parties lose a bit?

<details>
<summary>Hint</summary>

Start with a parliament without anybody: `new Seats<>(Map.of())`. Then, for every region:

```java
all = all.plus(DivisorMethod.D_HONDT.divide(
        enough, region.districts()));
```

</details>

<details>
<summary>The answer</summary>

| Party | As in the Netherlands | As in Spain |
|---|---|---|
| Labour | 227 | 235 |
| Conservatives | 160 | 158 |
| Reform UK | 96 | 96 |
| Liberal Democrats | 82 | 78 |
| Greens | 43 | 40 |
| Scottish National Party | 17 | 18 |

The largest party wins a bit: D'Hondt helps it in every region again. The distance is 2.8.

In real Spain, that is much stronger. More than half of our regions have 57 seats or more. Spain divides 350 seats over 52 places, so most of them have only a few. If there are only 4 seats, a party with 10% usually gets nothing.

</details>

## Step 5: Scotland repairs it

Scotland is in the United Kingdom, but it has a parliament of its own, with other rules. There, 73 seats come from districts, just as in step 1. Then there are 56 **extra seats**. They go to the parties that got too few.

It works with the method of D'Hondt, but it doesn't start at zero. It counts the seats that a party has already. So Labour, with its 411 seats, has to wait very long.

1. Finish the method `scotland`. The library can do it: `D_HONDT.addTo(seats, votes, extra)`.
2. Add 100 seats for the whole United Kingdom. Does Labour still have more than half?
3. Finish the method `extraSeatsWithoutMajority`. How many extra seats do you need, until nobody has more than half?
4. Look at the chart with `distanceChart().show()`. When does adding more seats stop helping?

<details>
<summary>What the chart should look like</summary>

![A chart with one line. Without extra seats, the distance is almost 24. It goes down to 16 with 100 extra seats and 7 with 300, and from about 520 extra seats, it stays close to 2](distance_chart.png)

</details>

<details>
<summary>The answer</summary>

With 100 extra seats, Labour has 411 of 750. That's still more than half, and the distance is 16.5.

You need **172** extra seats. Then Labour has exactly half of 822, and that's not more than half.

From about 520 extra seats, the line is nearly flat. Then the districts are repaired completely. In Scotland itself, there are 56 extra seats for 73 districts. For 650 districts, that would be about 500. So Scotland chose nearly enough.

</details>

## Step 6: more seats, and you lose one

Here is something strange. In 1880, the clerks in Washington calculated how many seats every state would get. They used the largest remainder, as in your method `denmark`. With 299 seats in all, Alabama got 8. With 300 seats, Alabama got 7.

There was one seat *more* to give away, and Alabama *lost* one! It is called the **Alabama paradox**.

1. Finish the method `losers`: the parties that have fewer seats after than before.
2. Let the parliament grow from 650 to 700 seats, one by one, with the rules of Denmark. Who loses a seat, and when?
3. Do the same with D'Hondt or Sainte-Laguë. What do you see?

<details>
<summary>Hint</summary>

```java
for (int seats = SEATS; seats < 700; seats++) {
    List<String> losers =
            losers(denmark(seats), denmark(seats + 1));
    // ...
}
```

</details>

<details>
<summary>The answer</summary>

| Seats | Who loses one |
|---|---|
| 668 to 669 | Scottish National Party, from 18 to 17 |
| 682 to 683 | Greens, from 46 to 45 |
| 686 to 687 | Ulster Unionists, from 3 to 2 |
| 690 to 691 | Ulster Unionists, from 3 to 2 |
| 694 to 695 | Democratic Unionists, from 5 to 4, and Ulster Unionists, from 3 to 2 |
| 696 to 697 | Ulster Unionists, from 3 to 2 |

If all parties need a bit more, a large party grows faster than a small one. So its remainder can jump over the remainder of a small party. The small one loses its last seat.

With D'Hondt and Sainte-Laguë, it **never** happens. They give the seats away one by one, and never take one back. The United States doesn't use the largest remainder for its states anymore. Now they use a method that gives the seats one by one as well.

Denmark isn't in trouble, by the way. Its parliament always has the same number of these seats: 175.

</details>

## What it means for people

The votes didn't change, and one party had 411 seats or 227. So the rules matter as much as the voters.

Which rules are better? People don't agree, and there is no answer in the numbers. You can only see what you choose:

- **With districts**, there is usually one clear winner. Everybody knows who governs, and at the next election, who to blame. You also have one person who speaks for your town. But millions of votes do nothing.
- **With lists**, nearly every vote counts. But parties have to make a deal after the election, and that can take months. Voters don't know in advance which deal it will be.

Scotland, Germany and New Zealand try to have both.

And remember who makes these rules: the parliament itself. The parties that could change them are the ones that just won with them.

## How sure is this?

- **Exact:** the counting. With the same votes and the same rules, you always get the same seats.
- **From real sources:** all votes, all seats, and the rules of the countries.
- **Our choice:** every parliament has 650 seats. The real ones of the other countries have between 129 and 630. And the Greens of England and Wales are one party here.

**The biggest problem: people would vote differently.** In a district, many people don't vote for the party that they like most, but for one that can win there. With a list, they don't have to. Other parties would try as well, and they would campaign in other places.

**Left out:**

- **The others.** Without `OTHERS`, 2.9% of all votes get no seats. Most of those parties are too small in every country. But in the real parliament, seven of these people did win: six without a party, and the Speaker, who leads the meetings.
- **The others in the regions.** The source doesn't have them. We checked that it doesn't change who has 3%.
- **Which places get the seats.** Denmark and Germany have rules for that too. They don't change the total of a party.
- **Ireland and Australia.** There, voters put the candidates in order: first, second, third. British voters only made one cross. So nobody can know what would have come out.

So this isn't what *would* have happened. It is what these votes would have given.

## Extra challenges

**Make a government.** Which parties can make more than half together in the Dutch parliament? Write a method that adds up their seats.

<details>
<summary>The answer</summary>

Labour, the Liberal Democrats and the Greens have **352** seats, and that's enough. The Conservatives and Reform UK have 256, and that isn't.

</details>

**Close the back door.** What happens in Germany without the rule of the 3 districts?

<details>
<summary>The answer</summary>

Only **five** parties are left. Labour gets 242 seats, the Conservatives 171, Reform UK 103, the Liberal Democrats 88 and the Greens 46.

</details>

**Every threshold.** Use the Dutch rules, but with a threshold of 0 to 10%. How many parties are left? And how many votes do nothing? Turkey had 10% until 2022.

<details>
<summary>The answer</summary>

| Threshold | Parties | Labour | Greens |
|---|---|---|---|
| 0% | 15 | 227 | 43 |
| 1 or 2% | 6 | 237 | 45 |
| 3 to 6% | 5 | 243 | 46 |
| 7 to 10% | 4 | 261 | 0 |

At 1%, nine small parties disappear at once. From 7%, the Greens are gone as well, with more than 1.8 million votes. Then **16.1%** of all votes do nothing, against 2.9% without a threshold. And the distance grows from 2.4 to 8.2.

</details>

**Your own country.** Find the votes of your last election, and try the British way. You can't do it with only the total. Why not?

<details>
<summary>The answer</summary>

You need the votes in every district, because the winner is chosen there. The total doesn't tell you where the voters live.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The votes and the seats:** [UK Parliament election results](https://electionresults.parliament.uk/general-elections/6). Contains Parliamentary information licensed under the Open Parliament Licence v3.0.
- **The distance:** [Gallagher index](https://en.wikipedia.org/wiki/Gallagher_index) on Wikipedia. It has never been so large before: [Nation.Cymru](https://nation.cymru/news/general-election-2024-the-most-disproportional-on-record).
- **The Netherlands:** [House of Representatives](https://houseofrepresentatives.nl/node/1050).
- **Germany:** [Die Bundeswahlleiterin](https://bundeswahlleiterin.de/en/service/glossar/s/sitzverteilung.html).
- **Denmark:** [The electoral system in Denmark](https://cdn2.gopublic.dk/indenrigssundhedsminvalg/media/10507/the-electoral-system-in-denmark.pdf), by the ministry.
- **Spain:** [Congress of Deputies](https://en.wikipedia.org/wiki/Congress_of_Deputies) on Wikipedia.
- **Scotland:** [Scottish Parliament](https://www.parliament.scot/-/media/files/spice/factsheets/parliamentary-business/scottish-parliament-electoral-system-12-may-2021.pdf).
- **Alabama:** [Apportionment paradox](https://en.wikipedia.org/wiki/Apportionment_paradox) on Wikipedia, and the [U.S. Census Bureau](https://census.gov/topics/public-sector/congressional-apportionment/about/historical-perspective.html) about the methods since then.
- **Turkey:** [Council of Europe](https://www.coe.int/web/portal/-/turkiye-reducing-threshold-for-parliamentary-elections-is-welcome-but-other-amendments-could-hamper-inclusive-democracy-and-impartiality-of-elections).

**Next:** [What can you reach in Rotterdam in 15 minutes?](../../level-3/1_fifteen_minutes/fifteen_minutes.md), about the streets of a city, a bridge that closes, and an idea that came up on a café terrace.
