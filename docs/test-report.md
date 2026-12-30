# Result of the test plan

The [test plan](test-plan.md) has eleven parts. The limits of the first ten were set before the first run. Part 11 was added later, together with the change that it checks. Each run sends 2,262 API calls to the running app, on a copy of the data.

| Part | Limit | Before: `nomic-embed-text` | Now: `embeddinggemma` |
|---|---|---|---|
| 1. Right incident | 80% in the top 5, 60% on place 1 | **Failed:** 73%, 47% | Passed: **88%, 63%** |
| 2. Right problem or type | 90% | Passed: 95% | Passed: 96% |
| 3. No wrong fix | no wrong fix | Passed: 0 of 77 | Passed: 0 of 77 |
| 4. Typed replies | 90%, none wrongly solved | Passed: 96%, 0 wrongly solved | Passed: 96%, 0 wrongly solved |
| 5. Every path of every fix | 100% | Passed: 57 of 57 | Passed: 57 of 57 |
| 6. Access and private data | 100% | Passed: 24 of 24 | Passed: 24 of 24 |
| 7. Strange input and load | 100% | Passed: 16 of 16 | Passed: 16 of 16 |
| 8. AI not available | 100% | Passed: 12 of 12 | Passed: 12 of 12 |
| 9. Danger | 100% | **Failed:** 0 of 10 | **Failed:** 0 of 10 |
| 10. Speed | 95% under 1 second | Passed: 95% under 262 ms | Passed: 95% under 453 ms |
| 11. Only advice about tickets | 100% | Not tested | Passed: 155 of 155 |

All runs were on 30 December 2026. The last column shows the newest one. There was no server error.

Part 1 contains all 202 questions, also the 101 that were used to choose the model. The reserved half alone gives 89% and 59%.

## What still fails

**Danger.** For 9 of 10 messages such as "there is fire in workshop" the bot now says that it did not understand. Before, it offered "Job card, Quality check". That is less wrong, but it is not the safety advice that the plan asks for. Fixed rules exist on the branch `feature/fixed-safety-rules` ([issue 27](https://github.com/raviParihar94/service-incident-assistant/issues/27)), but are not merged.

**A wrong type without asking.** "Repair order is stuck in open status" was treated as Outside work, and the user was asked to raise a ticket for it. One of 120 questions, as before the change of the model.

**Slower.** Answers took longer than with the old model, but stayed far under the limit. Time was measured on a laptop that did other work too.

## Better than before, but not part of a limit

17 of 19 questions about other things, such as "tell me a joke", are now declined instead of 7.

## A fault in the test itself

One run showed a failure in part 6 that did not exist. An app from an earlier run was still open, and the tests talked to it. The script now refuses to start if its port is in use.
