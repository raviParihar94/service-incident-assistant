# Evaluation

How good is the bot, where does it fail, and what would fix it?

> **Read the numbers with care.** All incidents and questions are made up, by the same author, and the sets are small. They are good for comparing methods and finding faults. They do not predict accuracy with real users.

> **The questions changed on 25 December 2026.** Users of this bot write in broken English and no other language. Before that date, 12 of the 64 built-in questions and 27 of the 75 questions in part 2 were in mixed language. They were replaced by broken English with the same meaning. Numbers marked "old questions" were measured before the change. Higher numbers after it come from easier questions, not from a better bot.

## 0. The number that matters: does the search find the same problem?

A user needs a past incident with the **same problem**. "IRN cancel not working" does not help with "IRN not generated", although both have the type IRN. The parts below count types only, so they look better than the search is.

This measurement uses 505 incidents: 101 problems of 36 types, each reported in 5 different ways. The [data](../backend/src/main/resources/practice/) has 2 questions for each problem, which avoid the words of the incidents on purpose. `T` may be used to improve the search, `C` is only for measuring. All of it was written before the first measurement.

| Set `C` | First incident is the same problem | Same problem in the top 5 | Share of the top 5 with the same problem | Same type |
|---|---|---|---|---|
| By words only | 12% | 21% | 5% | 8% |
| Before: meaning of the title | 37% | 67% | 24% | 35% |
| Then: meaning of the title and of the whole incident | 47% | 71% | 29% | 41% |
| **Now: the same with `embeddinggemma`** | **59%** | **89%** | **47%** | **58%** |

Set `T` went from 34% to 46% and then 67% for the first incident, and from 74% to 87% for the top 5.

Set `C` has been measured several times by now, so it is no longer a blind test. The second row was measured twice. The first one gave 69% for the top 5. A comparison with the separate script then showed a fault: sentences were joined with two full stops. That alone changed the result by 2 points, so differences of a few points say little with 101 questions.

**What changed.** Half of the similarity comes from the title, half from title, solution and steps together. Users often use the words of the solution. Closing notes that say nothing are left out.

**What did not help.** Tried on `T` only, with a separate script that starts at 35% and 75% for the title alone:

| Idea | First incident | Top 5 |
|---|---|---|
| Title and whole incident, half each | **47%** | **76%** |
| The same, one row for each different solution | 47% | 77% |
| Whole incident only | 44% | 67% |
| Extra weight for rare words | 42% or less | 77% or less |
| `llama3.2` (3B) sorts the best 12 again, 1.2 s | 6% | 31% |
| `llama3` (8B) sorts the best 12 again, 1.5 s | 35% | 72% |
| `llama3.2` writes the question again in better words, 1.4 s | 45% | 76% |

**The vector database is not the limit.** For all 101 questions of set `T` it returned the same five incidents as an exact calculation. There is no approximate index yet that could miss something.

**What limited the search was the embedding model.** With the old model the right incident was among the first 20 different solutions for 94% of the questions in set `T`, but only for 77% among the first 5. Four models were compared, see [decision 6](decisions/0006-embedding-model.md).

Repeat it with Ollama running: `.\backend\mvnw.cmd -f backend/pom.xml test -Dtest=MeasureSearch`

## 1. The check built into the app

The Accuracy page runs 32 fixed questions through the same code as the chat. Questions live in [`questions.txt`](../backend/src/main/resources/quality/questions.txt) in two groups: `TUNE` may be used to improve the search, `CHECK` is only for measuring.

| Outcome | Meaning |
|---|---|
| Correct | The right problem was found. Without a fix: the right type was named, or the bot said that it did not understand |
| Offered | The right problem or type was one of the options shown |
| Missed | The right problem was not found, or only unrelated options were shown |
| Wrong | Steps for another problem were shown. This must stay at zero |

| Group | Accuracy now | Correct | Offered | Missed | Wrong |
|---|---|---|---|---|---|
| `TUNE` | 84% | 9 | 18 | 5 | 0 |
| `CHECK` | **84%** | 8 | 19 | 5 | 0 |

Measured on 256 incidents. The rule from part 2 did not change `CHECK`: one more question gets the right option, but one more off-topic question gets options too. An earlier version of this page said 88%, because a ticket of a wrong type still counted as correct. Counted as now, it was 84% as well. This set has few questions without a fix, so it hardly shows the benefit of that rule.

An earlier improvement to the matching gave this result with the old questions:

| Group | Before | After |
|---|---|---|
| `TUNE` | 78% | 88% |
| `CHECK` | 84% | **84%** |

The change helped only the questions I had looked at while making it. Without a separate group, I would have reported a 10-point gain that does not exist. No question in these two groups got steps for another problem. That was not the whole truth, see part 3.

## 2. Finding the real weakness

The built-in check covers only problems that have a fix. For a wider test I used 256 incidents of 40 types and 75 new [questions](evaluation-questions.txt): 65 about the service software and 10 about other things.

### Does search find the right type?

| Method | Best result | In the top 3 | In the top 5 |
|---|---|---|---|
| Similar spelling (`pg_trgm`) | 50 of 65 | 59 | 61 |
| Similar meaning (`nomic-embed-text`) | **60** | **65** | **65** |
| Similar meaning (`all-minilm`) | 54 | 64 | 64 |
| Spelling and meaning combined | 55 | 63 | 64 |

### Does the user get something useful?

Useful means that the bot named the right type or offered it as an option. The limits for the new rule were chosen on Set 1. This table shows the 30 questions of Set 2.

| Version | Useful | Useful, old questions | Wrong type chosen | Off-topic questions declined |
|---|---|---|---|---|
| App today | **17 of 30** | 6 of 30 | 0 | 8 of 10 |
| New decision rule | **30 of 30** | 24 of 30 | 0 | 1 of 10 |
| New rule and an 8B language model as a gate | **30 of 30** | 28 of 30 | 0 | 10 of 10 |

The matching in the app also changed between the two measurements, so its two numbers differ for two reasons. A result of 30 of 30 mostly shows that these questions are too easy to compare the last two rows.

The new rule without a language model also gave a type to one of the 10 off-topic questions.

One more limit, the lowest score at which options are shown, was compared on Set 2 itself. So the second row is slightly optimistic. A stricter value declined 7 of 10 off-topic questions and was still useful for 30 of 30.

### What this means

The search was not the problem. The right type is in the top 3 for all 65 questions, yet the app was useful for only 17 of the 30 in Set 2. The rule after the search threw the result away, because it only offered problems that already have a fix.

I had expected to need a better model. The cheapest change, a new decision rule, has the largest effect. This was also the result with the old questions.

### The rule in the app

Types without a fix are now options next to problems with a fix. The bot goes to one type without asking only if that type is clearly ahead. The limits were chosen on Set 1 and `TUNE`. Old and new app, same questions, same copy of the data:

| | Before | After |
|---|---|---|
| Useful, Set 1 (used for the limits) | 21 of 35 | 34 of 35 |
| Useful, Set 2 | 17 of 30 | **30 of 30** |
| Wrong fix started, all sets and near misses | 0 | 0 |
| Ticket of a wrong type | 1 | 0 |
| Off-topic questions declined, Set 2 | 8 of 10 | 8 of 10 |
| Off-topic questions declined, `TUNE` and `CHECK` | 5 of 9 | 3 of 9 |
| Accuracy, `CHECK` | 84% | 84% |
| Answer relevance, `CHECK` | 82% | 71% |

**The cost.** The user sees more options, so a smaller part of each answer is about the question. One question with a fix lost its right option: "entry is missing in the system".

After the first measurement I added one rule: the best problem with a fix keeps a place among the options. It was chosen on `TUNE`, but I had already seen the results of Set 2 and `CHECK`. It did not change them.

## 3. Questions that only share words with a known problem

The questions above contained no near misses, so the "wrong" column looked better than the bot was. While using the app, "gate pass not generating" started the fix for "IRN not generated". The two texts have a similarity of 0.40, which was enough.

I wrote 28 short questions close to a known problem, then 60 more before writing the rule: 30 near misses and 30 normal questions. They are in [`similar-questions.txt`](../backend/src/test/resources/similar-questions.txt).

| | Before | After |
|---|---|---|
| Near misses that started a wrong fix, first 28 | 19 | **0** |
| Near misses that started a wrong fix, new 30 | 20 | **0** |
| Normal questions that go straight to the right problem, new 30 | 29 | 29 |
| Built-in check, `CHECK`, old questions | 84% | 84% |
| Of those 32, answered directly instead of offered as an option | 13 | 9 |

**The rule.** Similar spelling is no longer enough. Every word that names a subject must belong to the problem, and one whole phrase of the problem must be in the question. Otherwise the bot offers options.

**The cost.** More questions need one extra click. The options can still contain an unrelated problem, but the user decides.

## 4. The RAG triad

One accuracy number does not say what to work on. The RAG triad splits it into three questions. Tools for it usually ask a language model to judge generated text. This bot shows approved text and the test questions have known answers, so the parts are counted instead.

| Measure | Question | Before, old questions | After, old questions | Now |
|---|---|---|---|---|
| Context relevance | Do the 5 closest incidents have the right type? | 78% | 93% | **83%** |
| Groundedness | Is every step word for word in the approved fix? | not measured | counted in real chats | counted in real chats, 100% expected |
| Answer relevance | How much of what the bot shows is about the question? | 60% | 81% | **71%** |
| Accuracy | Right problem found or offered | 84% | 84% | **84%** |

Measured on the 32 `CHECK` questions with the local AI on. The last column uses 256 incidents instead of the 106 of the demo data, which explains the lower context relevance: it was 83% before the rule from part 2 as well. Context relevance covers the 24 that have a fix. No near miss from part 3 starts a wrong fix.

**What changed**

- *Context:* similar incidents are ordered by meaning. Before, only spelling counted. On the wider sets from part 2 this moved from 41% to 57% (Set 1) and from 40% to 48% (Set 2), with the old questions.
- *Answer:* options that are much further away in meaning than the best one are left out. The distance was chosen on `TUNE`. The right option was never lost, in either group.

**What did not change.** Accuracy counts a question as right if the right option is among those shown, so removing noise does not raise it. The four missed questions need something else, because they ask about things without a fix.

The triad measures. It does not improve an answer by itself.

## 5. Typed replies

While a fix is running, users often type instead of pressing a button. Only the first word counted, so "yes same problem" closed the chat as solved.

I wrote 52 replies in broken English before the new rule, then 40 and 24 more after it. All are in [`typed-replies.txt`](../backend/src/test/resources/typed-replies.txt).

| Replies | Understood | Wrongly taken as solved |
|---|---|---|
| First 52, old rule | 17 | 1 |
| First 52, new rule | 52 | 0 |
| 40 new ones, first try | 31 | 1 |
| 24 new risky ones, first try | 20 | 1 |

The third and fourth rows are the honest ones, because I had seen the results of the first 52 while writing the rule. Both mistakes, "everything is closed now" and "working on it", are corrected and are now part of the tests.

**The rule.** A reply counts as solved only if every word of it is known. "It is showing" is good news, "it is showing invalid gstin" is not clear, so the bot asks again. This does not prove that a wrong "solved" can never happen.

## 6. Messages that are no software problem

Danger, requests for passwords or private data, tax fraud and insults are caught by the fixed rules in [`rules.yml`](../backend/src/main/resources/rules.yml). The examples are in [`guarded-messages.txt`](../backend/src/test/resources/guarded-messages.txt).

| Examples, first try | Right | Danger recognised | Real problem stopped |
|---|---|---|---|
| 56 written before the rules, by the same author | 56 | 14 of 14 | 0 |
| 40 new ones | 21 | **4 of 12** | 1 |
| 34 new ones, after the danger rule was changed | 29 | **5 of 10** | 0 |
| 98 new ones, written by a language model | 79 | **30 of 48** | 1 |
| 99 new ones from another model, after the danger rule was widened | 90 | **41 of 49** | 1 |

The first row looked perfect and meant nothing: I had the examples in mind while writing the rules. New examples showed that sentences for danger cannot be listed. Now one word such as "bleeding" is enough if nothing points to the software. This stops more normal messages, so every warning has a button to go on.

The last two rows are the fairest. The messages come from local language models that did not know the rules, and the last set was not read before the rules were finished. Two unclear messages were left out of the first of these sets. A stopped software message gets the warning with the button to go on.

**About one in six new danger messages is still missed.** The missing words were added, but others will be missed again. So the page always shows "Emergency? Call 112". That line does not depend on the bot.

All known questions and replies about the software get through without a warning. This includes the 202 practice questions.

## 7. Other findings

- **A language model did not choose better than search.** See [decision 5](decisions/0005-llm-as-a-gate.md).
- **Off-topic examples made things worse.** Adding sample off-topic sentences to the search caught 9 of 10 such questions, but also blocked 16 of 65 real ones, all of them mixed-language questions. Not repeated with the new questions.
- **Similarity scores do not show what is off-topic.** The middle score is 0.72 for real questions and 0.55 for others, but the ranges overlap.

## 8. Next steps

1. Raise the first place in part 0, for example with a model made for sorting search results.
2. Decline more off-topic questions, for example with the language model from [decision 5](decisions/0005-llm-as-a-gate.md).
3. Repeat everything with real questions, labelled by two people, after written permission.

The comparison in part 2 was done with separate scripts that are not in this repository yet. The questions are.
