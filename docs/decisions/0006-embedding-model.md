# 6. Use embeddinggemma to understand questions

**Status:** Accepted. Replaces the choice of model in [decision 2](0002-local-models-only.md).

## Situation

The search found the right incident, but did not place it well. The vector database was not the reason: it returned the same incidents as an exact calculation. `nomic-embed-text` was the model at hand and never the winner of a comparison.

## What we measured

101 questions of set `T`, 505 incidents, half title and half whole incident, each model with the text form from its model card:

| Model | Size | License | First incident right | Right one in the top 5 | Time for a question |
|---|---|---|---|---|---|
| `nomic-embed-text` | 274 MB | Apache 2.0 | 47% | 74% | 23 ms |
| `qwen3-embedding:0.6b` | 639 MB | Apache 2.0 | 46% | 74% | 29 ms |
| `bge-m3` | 1,158 MB | MIT | 43% | 79% | 28 ms |
| **`embeddinggemma`** | 622 MB | Gemma terms | **67%** | **87%** | 23 ms |

On the reserved questions (set `C`) the app went from 47% to 59% for the first incident, and from 71% to 89% for the top 5.

`embeddinggemma` also separates off-topic questions better. On the tuning questions, the best score of every real question is 0.54 or more, and of every off-topic question 0.48 or less. With the old model these ranges overlapped.

## Decision

`embeddinggemma`. It gives 768 numbers for a text, like the old model, so the database does not change.

## Cost

- **The Gemma terms are not an open source license.** They allow commercial use with conditions. An organisation has to read them before it uses the app. If they are not acceptable, `bge-m3` is the next best choice for the top 5.
- Every limit for a score had to be set again. With the old limit for showing an incident, the right one was hidden for 5 of 101 questions.
- After the update, all incidents are read again once. 761 incidents take less than a minute.
