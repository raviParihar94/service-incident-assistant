# 5. Use a language model as a gate, not to pick the answer

**Status:** Proposed. Measured in an experiment, not built into the app.

## Situation

The bot should decline questions that are not about the service software, and choose the right problem for those that are. The expected solution was to give both jobs to a language model.

## What we measured

75 made-up questions, 65 about the service software and 10 about other things.

| Method | Right problem type | Off-topic questions noticed | Time per question |
|---|---|---|---|
| Embedding search, best result | **55 of 65** | not possible from the score | under 0.1 s |
| `llama3.2` (3B) chooses from 5 candidates | 53 of 65 | 1 of 10 | 1.3 s |
| `llama3` (8B) chooses from 5 candidates | 54 of 65 | **10 of 10** | 1.9 s |

About a third of these questions were in mixed language. On 25 December 2026 they were replaced by broken English, and two rows were measured again: embedding search was right for 60 of 65 and `llama3` for 59 of 65, with 10 of 10 off-topic questions noticed. The conclusion is the same.

The language models did not choose better than the search that gave them their candidates. The larger one was good at a different job: noticing that a question does not belong here.

Safety is a separate matter. Asked to sort 26 messages, the 8B model got 20 right and treated "there is a fire in the workshop", written in mixed language, as a normal software problem. This test was not repeated in English.

## Proposal

1. Fixed rules in code for danger, passwords, private data and tax fraud. *Built on 26 December 2026.*
2. The language model answers one question: does this message belong here?
3. Search and rules choose the problem.
4. If the model is not available, step 2 is skipped and the chat continues.

## Cost

- About 2 seconds more per new question, and about 5.5 GB of GPU memory for both models.
- 10 off-topic questions are few. A larger test is needed before building this.
