# Evaluation

How good is the bot, where does it fail, and what would fix it?

> **Read the numbers with care.** All incidents and questions are made up, by the same author, and the sets are small. They are good for comparing methods and finding faults. They do not predict accuracy with real users.

## 1. The check built into the app

The Accuracy page runs 32 fixed questions through the same code as the chat. Questions live in [`questions.txt`](../backend/src/main/resources/quality/questions.txt) in two groups: `TUNE` may be used to improve the search, `CHECK` is only for measuring.

| Outcome | Meaning |
|---|---|
| Correct | The right problem was found, or the bot said there is no fix when there is none |
| Offered | The right problem was one of the options shown |
| Missed | The right problem was not found |
| Wrong | Steps for another problem were shown. This must stay at zero |

An improvement to the matching gave this result:

| Group | Before | After |
|---|---|---|
| `TUNE` | 78% | 88% |
| `CHECK` | 84% | **84%** |

The change helped only the questions I had looked at while making it. Without a separate group, I would have reported a 10-point gain that does not exist. No question in these two groups got steps for another problem. That was not the whole truth, see part 3.

## 2. Finding the real weakness

The built-in check covers only problems that have a fix. For a wider test I used 256 incidents of 40 types and 75 new [questions](evaluation-questions.txt): 65 about the service software, 24 of them in mixed Hindi and English, and 10 about other things.

### Does search find the right type?

| Method | Best result | In the top 3 | In the top 5 |
|---|---|---|---|
| Similar spelling (`pg_trgm`) | 49 of 65 | 56 | 60 |
| Similar meaning (`nomic-embed-text`) | **55** | 60 | **63** |
| Similar meaning (`all-minilm`) | 49 | 60 | 61 |
| Spelling and meaning combined | 52 | **62** | 63 |

### Does the user get something useful?

Useful means that the bot named the right type or offered it as an option. The limits for the new rule were chosen on Set 1. This table shows the 30 questions of Set 2.

| Version | Useful | Wrong type chosen | Off-topic questions declined |
|---|---|---|---|
| App today | **6 of 30** | 0 | 9 of 10 |
| New decision rule | **24 of 30** | 0 | 4 of 10 |
| New rule and an 8B language model as a gate | **28 of 30** | 0 | 10 of 10 |

The new rule without a language model also gave a type to one of the 10 off-topic questions.

One more limit, the lowest score at which options are shown, was compared on Set 2 itself. So the second row is slightly optimistic. A stricter value declined 9 of 10 off-topic questions, but was useful for only 19 of 30.

### What this means

The search was not the problem. For the 24 mixed-language questions, the right type was in the top 5 for 22, yet the app answered "I did not understand" to 21. The rule after the search threw the result away, because it only offers problems that already have a fix.

I had expected to need a better model. The cheapest change, a new decision rule, has the largest effect.

## 3. Questions that only share words with a known problem

The questions above contained no near misses, so the "wrong" column looked better than the bot was. While using the app, "gate pass not generating" started the fix for "IRN not generated". The two texts have a similarity of 0.40, which was enough.

I wrote 28 short questions close to a known problem, then 60 more before writing the rule: 30 near misses and 30 normal questions. They are in [`similar-questions.txt`](../backend/src/test/resources/similar-questions.txt).

| | Before | After |
|---|---|---|
| Near misses that started a wrong fix, first 28 | 19 | **0** |
| Near misses that started a wrong fix, new 30 | 20 | **0** |
| Normal questions that go straight to the right problem, new 30 | 29 | 29 |
| Built-in check, `CHECK` | 84% | 84% |
| Of those 32, answered directly instead of offered as an option | 13 | 9 |

**The rule.** Similar spelling is no longer enough. Every word that names a subject must belong to the problem, and one whole phrase of the problem must be in the question. Otherwise the bot offers options.

**The cost.** More questions need one extra click. The options can still contain an unrelated problem, but the user decides.

## 4. The RAG triad

One accuracy number does not say what to work on. The RAG triad splits it into three questions. Tools for it usually ask a language model to judge generated text. This bot shows approved text and the test questions have known answers, so the parts are counted instead.

| Measure | Question | Before | After |
|---|---|---|---|
| Context relevance | Do the 5 closest incidents have the right type? | 78% | **93%** |
| Groundedness | Is every step word for word in the approved fix? | not measured | counted in real chats, 100% expected |
| Answer relevance | How much of what the bot shows is about the question? | 60% | **81%** |
| Accuracy | Right problem found or offered | 84% | 84% |

Measured on the 32 `CHECK` questions with the local AI on. Context relevance covers the 24 that have a fix. No near miss from part 3 starts a wrong fix.

**What changed**

- *Context:* similar incidents are ordered by meaning. Before, only spelling counted. On the wider sets from part 2 this moved from 41% to 57% (Set 1) and from 40% to 48% (Set 2).
- *Answer:* options that are much further away in meaning than the best one are left out. The distance was chosen on `TUNE`. The right option was never lost, in either group.

**What did not change.** Accuracy counts a question as right if the right option is among those shown, so removing noise does not raise it. The five missed questions need something else: four ask about things without a fix, and one is in Hinglish.

The triad measures. It does not improve an answer by itself.

## 5. Other findings

- **A language model did not choose better than search.** See [decision 5](decisions/0005-llm-as-a-gate.md).
- **Off-topic examples made things worse.** Adding sample off-topic sentences to the search caught 9 of 10 such questions, but also blocked 16 of 65 real ones, all in Hinglish. The model seems to group those by language more than by meaning.
- **Similarity scores do not show what is off-topic.** The middle score was 0.66 for real questions and 0.51 for others, but the ranges overlap.

## 6. Next steps

1. Build the new decision rule from part 2. Release it only if no question starts a wrong fix, including the near misses in part 3.
2. Add fixed safety rules, tested in English and Hinglish.
3. Compare multilingual embedding models on the same questions.
4. Repeat everything with real questions, labelled by two people, after written permission.

The comparison in part 2 was done with separate scripts that are not in this repository yet. The questions are.
