# How strong is Luxembourg in the European Union?

**Luxembourg once had a vote that never made a difference. How strong is it now?**

![Three groups of countries in 1958. 4, 4 and 2 votes are 10, and with the 1 of Luxembourg 11, which is not enough. 4, 4 and 4 are 12, and 4, 4, 2 and 2 are 12 as well: enough without Luxembourg](one_vote.svg)

In 1958, six countries started to work together: Germany, France, Italy, Belgium, the Netherlands and Luxembourg. Their ministers met in a council, and voted about new rules. The large countries got 4 votes each, Belgium and the Netherlands got 2, and little Luxembourg got 1. To say yes, they needed 12 of the 17 votes.

That looks very kind to Luxembourg. It had one of every 17 votes, for far fewer people than that. But look again at the picture. In this exercise, you find out what that vote was worth. Then you do the same for the European Union of today, with 27 countries and 454 million people.

- **Level:** 3, from about 17 years old
- **Geography:** how countries share power, and what a small country gets when it joins a large group
- **Java:** making every group that is possible, counting with sets, and knowing when you need a smarter method
- **You get:** the people and the seats of all 27 countries, and a map that is ready for your circles

## The geography: votes are not power

A country gives a part of its power away when it joins the European Union. In return, it gets a say in what all others do. So every country wants to know: how much?

You could count its votes. But that can fool you. Think of three friends with 49, 49 and 2 votes, who need more than half. Any two of them can win together. So the friend with 2 votes is exactly as strong as the others!

So we use another idea. A country is strong if it often **decides**: with that country it passes, and without it, it doesn't. Count how often that happens, over all groups that you can make. This is the **Banzhaf index**, named after the American lawyer John Banzhaf. The British doctor Lionel Penrose had thought of it 19 years earlier.

**Guess first:** Germany has 121 times as many people as Luxembourg. How many times as strong is it in the council of today: **7**, **40** or **121** times?

## Step 1: does it pass?

Open `exercises/src/main/java/jquanta/geography/exercises/level3/HowStrongIsLuxembourg.java` and run it. You see the 27 countries, with their people and their seats, and an empty map of Europe. In step 4, you put the countries on it.

[`COUNCIL_1958`](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/java/jquanta/geography/exercises/level3/HowStrongIsLuxembourg.java#L34-L35) has the votes of every country, and `NEEDED_1958` is 12.

1. Finish the method `passes`: do these countries have enough votes together?
2. Try it. Do Germany, France, Belgium and Luxembourg have enough?
3. The method `groups` is ready. It makes every group of countries: nobody, everybody, and all in between. How many groups are there with 6 countries? And in how many of them does it pass?

<details>
<summary>Hint</summary>

```java
int sum = 0;
for (String country : inFavor) {
    sum += votes.get(country);
}
```

</details>

<details>
<summary>The answer</summary>

Together, they have 11 votes, so it doesn't pass.

There are **64** groups. Every country is in the group or not, so that's 2 × 2 × 2 × 2 × 2 × 2. In **14** of them, it passes.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/geography/exercises/level3/HowStrongIsLuxembourgTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: who decides?

1. Finish the method `timesItDecides`. Count the groups with this country in which it passes, but not anymore if this country leaves.
2. Do it for all six countries. What do you see for Luxembourg?
3. Can you explain it, without a computer?
4. Finish the method `power`: which part of all those times is for each country?

<details>
<summary>Hint</summary>

Never change a group while you still need it. Make a copy first:

```java
Set<String> without = new HashSet<>(group);
without.remove(country);
```

</details>

<details>
<summary>The answer</summary>

| Country | Votes | Times that it decides | Power |
|---|---|---|---|
| Germany, France and Italy | 4 each | 10 each | 23.8% each |
| Belgium and the Netherlands | 2 each | 6 each | 14.3% each |
| **Luxembourg** | 1 | **0** | **0%** |

Luxembourg **never** decides. All others have 4 or 2 votes, and those are even numbers. So together, they always have an even number: 10, or 12, but never 11. And only with 11 votes from the others, the vote of Luxembourg would make 12.

Belgium has half the votes of Germany, but more than half of its power.

</details>

There was a second rule. If the proposal didn't come from the European Commission, at least 4 countries had to agree as well. Then Luxembourg could help after all, a tiny bit. You find it in the extra challenges.

## Step 3: a smaller part, and more power

In 1973, three countries joined: the United Kingdom, Denmark and Ireland. All countries got new votes, and they needed 41 of the 58. Luxembourg got 2 votes. So its part went down, from 1 of 17 to 2 of 58.

1. Calculate the power with [`COUNCIL_1973`](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/java/jquanta/geography/exercises/level3/HowStrongIsLuxembourg.java#L39-L40) and `NEEDED_1973`.
2. What happened to Luxembourg?

<details>
<summary>The answer</summary>

| Country | Votes | Times that it decides | Power |
|---|---|---|---|
| Germany, France, Italy and the United Kingdom | 10 each | 53 each | 16.7% each |
| Belgium and the Netherlands | 5 each | 29 each | 9.1% each |
| Denmark and Ireland | 3 each | 21 each | 6.6% each |
| **Luxembourg** | 2 | **5** | **1.6%** |

Its part of the votes became smaller, and its power became **larger**. From nothing to a bit. So you can't see power by looking at the votes. You have to count.

</details>

## Step 4: the European Union today

Since 2014, countries don't have a fixed number of votes anymore. A proposal passes if two things are true:

- at least **15** of the 27 countries are in favor,
- and at least **65%** of all people live in those countries.

If at least 24 countries are in favor, it always passes.

How many groups can you make with 27 countries? More than 134 million. Your method makes them all at once, and your computer doesn't have enough memory for that. The library JQuanta Maths counts them in a smarter way, in less than a second.

1. Finish the method `council`, with the class `WeightedVote` from `jquanta.maths.voting`, and `Fraction` from `jquanta.common`.
2. Look at `powerNow()`. How strong are Germany and Luxembourg? How many times is that their part of the people?
3. Finish the method `circleMap`. All circles together are 1.5 million square kilometers, and each country gets its part. Then make a map of the power, next to the one of the people.

<details>
<summary>Hint: the council</summary>

```java
return WeightedVote.of(PEOPLE, new Fraction(65, 100))
        .withMembersAtLeast(15).alwaysWith(24);
```

</details>

<details>
<summary>Hint: the circles</summary>

The area of a circle is π times the radius times the radius. So the radius is `Math.sqrt(area / Math.PI)`.

</details>

<details>
<summary>What your maps should look like</summary>

![Two maps of Europe with a circle for every country. On the left, for the people, Germany is very large, and Luxembourg and Malta are dots. On the right, for the power, the large circles are smaller, and the dots have become real circles](people_and_power.png)

</details>

<details>
<summary>The answer</summary>

| Country | People | Power | Power for its people |
|---|---|---|---|
| Germany | 18.4% | 12.0% | 0.7 times |
| France | 15.2% | 10.2% | 0.7 times |
| Italy | 13.2% | 8.9% | 0.7 times |
| Spain | 10.9% | 7.9% | 0.7 times |
| Poland | 8.2% | 6.3% | 0.8 times |
| Netherlands | 4.0% | 3.8% | 0.9 times |
| Belgium | 2.6% | 3.1% | 1.2 times |
| Ireland | 1.2% | 2.3% | 1.9 times |
| **Luxembourg** | 0.15% | **1.7%** | **11.5 times** |
| Malta | 0.13% | 1.7% | 13.4 times |

Luxembourg has far more power than its people would give it. That comes from the first rule: for the 15 countries, Luxembourg counts just as much as Germany.

And your guess? Germany has 121 times as many people, but only **7 times** as much power.

</details>

## Step 5: who can say no?

To stop something is power too. A group of countries can **block** a proposal if it doesn't pass without them.

1. Finish the method `canBlock`: these countries are against, and all others are in favor.
2. Can Germany and France do it together? And with Italy?
3. Finish the method `blockingGroupsOfFour`. How many groups of four countries can block? In how many of them is Germany? And Luxembourg?

<details>
<summary>Hint: every group of four</summary>

Use four loops in each other. Each loop starts one further than the one before, so you never get the same group twice:

```java
for (int b = a + 1; b < names.size(); b++) {
```

</details>

<details>
<summary>The answer</summary>

Germany and France can't. With Italy, they have 46.8% of all people, and they **still can't**. Then 24 countries are in favor, and that is always enough. So the three largest countries can never stop the others alone.

They need one more, and any country is good enough. Even Malta.

| Groups of four that can block | |
|---|---|
| All | 507 of the 17,550 |
| With Germany | 439 |
| With France | 334 |
| With the Netherlands | 62 |
| With Luxembourg | 22 |

There is another way to block: with many small countries. If 13 are against, only 14 are left, and you need 15. The 13 smallest countries have less than 10% of all people, and they can stop everything.

</details>

## Step 6: the parliament

The European Union has a parliament too, with 720 members. People choose them themselves. Every country has a fixed number of seats, in [`PARLIAMENT`](https://github.com/jquanta/jquanta-geography/blob/master/exercises/src/main/resources/data/europe/european-union/countries.csv). The rule: at least 6, at most 96, and a member from a large country speaks for more people than a member from a small one.

1. Finish the method `peopleForASeat`. Compare Germany and Luxembourg.
2. Divide the 720 seats again, only by people, with `DivisorMethod.SAINTE_LAGUE`. How many does Luxembourg get?
3. Is the rule really true? Finish the method `exceptions`. Put the countries in order, from small to large. In which of them does a member speak for *fewer* people than in the country just before it?

<details>
<summary>Hint</summary>

Sort with `Comparator.comparingLong(PEOPLE::of)`. Then compare every country with the one before it.

</details>

<details>
<summary>The answer</summary>

| Country | Seats | People for one seat | Seats, only by people |
|---|---|---|---|
| Germany | 96 | 868,913 | 132 |
| France | 81 | 853,238 | 109 |
| Netherlands | 31 | 589,612 | 29 |
| Ireland | 14 | 393,647 | 9 |
| **Luxembourg** | **6** | **114,865** | **1** |
| Malta | 6 | 98,042 | 1 |

So a vote for this parliament weighs over 7 times as much in Luxembourg as in Germany. With only one seat, all people of Luxembourg would have one voice, from one party.

There are six exceptions: Finland, Bulgaria, Hungary, Belgium, Romania and Italy. But the rule isn't broken. It counts *before* the seats are rounded to a whole number. And the seats were divided in 2023, when the countries had other numbers of people.

</details>

## What it means for people

Is it fair that Luxembourg has so much power? You can look at it in two ways.

- **Every person counts the same.** Then a small country should have a small voice. A German voter may ask: why is my vote worth less?
- **Every country counts the same.** Then a small country needs protection. If only people counted, the four largest countries would have more than half of everything. Why would Luxembourg join?

The European Union does a bit of both. In the council, you see it in the two rules: 15 countries *and* 65% of the people. The United States does it too, in another way: there, the House is by people, and every state has two senators.

A formula can't tell you what is fair. But it can tell you what a rule really does. In 1958, nobody had to lie to Luxembourg. The vote was there, and everybody could see it. It just didn't do anything.

## How sure is this?

- **Exact:** the counting. For the councils of 1958 and 1973, your own method and the library give the same answers.
- **From real sources:** the votes of 1958 and 1973, the rules, the people of 2027 and the seats.
- **Our choice:** every group is just as likely. Banzhaf counts a group of Malta and Germany the same as any other. In reality, countries have friends, and often vote with them. There are other ways to count too, and they give other numbers. You find one in the extra challenges.

**Left out:**

- **Talking.** Countries make deals before they vote.
- **No vote at all.** A country may also say nothing. For the rules of step 4, that's the same as no.
- **Other subjects.** About taxes and foreign policy, all countries have to agree. Then every country can block alone, and Luxembourg is just as strong as Germany.
- **Parties.** In the parliament, members sit with their party, and not with their country.

So this is the power that the *rules* give, and not who really gets what they want.

## Extra challenges

**The second rule of 1958.** What is the power of Luxembourg if at least 4 countries have to agree as well?

<details>
<summary>The answer</summary>

**2.4%.** There is only one group in which it decides: with exactly Germany, France and Italy, it is the fourth country.

</details>

**Another way to count.** Lloyd Shapley and Martin Shubik let the countries say yes one by one, and look who makes it pass. Calculate it with `council().shapleyShubik()`. Who wins the most, compared with Banzhaf?

<details>
<summary>The answer</summary>

**Germany**, from 12.0% to 17.4%. Luxembourg goes from 1.7% to 0.9%. The order of the countries stays the same, but the differences are larger.

</details>

**The square root.** Lionel Penrose found that a country should get power by the *square root* of its people. Then every person has the same power, through their country. How much would Germany, the Netherlands and Luxembourg get?

<details>
<summary>The answer</summary>

Germany would get 9.9%, the Netherlands 4.6% and Luxembourg 0.9%. So by this rule, both the largest and the smallest have too much now.

</details>

**A new member.** Montenegro wants to be a member by 2028. It has 622,902 people, a bit fewer than Luxembourg. Add it to the council. Does Luxembourg get weaker?

<details>
<summary>Hint</summary>

Make a new `Tally` with one more country. With 28 countries, 55% is 16 of them. And 25 countries in favor are always enough:

```java
Map<String, Long> all = new LinkedHashMap<>(PEOPLE.votes());
all.put("Montenegro", 622_902L);
WeightedVote larger = WeightedVote
        .of(Tally.of(all), new Fraction(65, 100))
        .withMembersAtLeast(16).alwaysWith(25);
```

</details>

<details>
<summary>The answer</summary>

No, it gets **stronger**! Its power goes from 1.7% to 1.9%. Germany loses the most, from 12.0% to 10.8%. The seven largest countries lose, and the twenty others win.

How can that be? Now you need 16 countries instead of 15. For that rule, every country counts the same. So it matters more, and that helps the small ones. Montenegro itself gets 1.9% of the power, with 0.14% of the people.

Try a large country as well. With Ukraine and its 41 million people, Luxembourg gets 1.8%, and Ukraine 5.9%.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The people:** [Council Decision 2026/2607](https://eur-lex.europa.eu/eli/dec/2026/2607/oj), in the text of [this document](https://data.consilium.europa.eu/doc/document/ST-14916-2026-INIT/en/pdf). Source: EUR-Lex, © European Union.
- **The seats, and the rule for them:** [European Council Decision 2023/2061](https://eur-lex.europa.eu/eli/dec/2023/2061/oj).
- **The rules of today:** [Council of the European Union](https://www.consilium.europa.eu/en/council-eu/voting-system/qualified-majority/), also about [the subjects on which all have to agree](https://www.consilium.europa.eu/en/council-eu/voting-system/unanimity/).
- **The votes of 1958 and 1973:** [Voting in the Council of the European Union](https://en.wikipedia.org/wiki/Voting_in_the_Council_of_the_European_Union) on Wikipedia. About Luxembourg, there is [a study in Games](https://www.mdpi.com/2073-4336/9/2/29).
- **Banzhaf and Penrose:** [Banzhaf power index](https://en.wikipedia.org/wiki/Banzhaf_power_index) and [Penrose method](https://en.wikipedia.org/wiki/Penrose_method) on Wikipedia.
- **Montenegro and Ukraine:** the people are from [Eurostat](https://ec.europa.eu/eurostat/databrowser/view/demo_gind/default/table?lang=en), on 1 January 2026 and 1 January 2022. The plan for 2028 is in [Potential enlargement of the European Union](https://en.wikipedia.org/wiki/Potential_enlargement_of_the_European_Union) on Wikipedia.
- **The map:** [Natural Earth](https://www.naturalearthdata.com).

**Next:** this was the last exercise about geography. Do you want to go on with rivers? In JQuanta Climate, [When does the rain from the Ardennes reach Maastricht?](https://jquanta.dev/climate/exercises/docs/level-3/4_rain_to_maastricht/rain_to_maastricht.html) is about the flood of 2021, and how early you could have known.
