# Result of the test plan

The [test plan](test-plan.md) has ten parts. Their limits were set before the first run. 2,262 API calls went to the running app on a copy of the data.

| Part | Limit | 30 December 2026, `nomic-embed-text` |
|---|---|---|
| 1. Right incident | 80% in the top 5, 60% on place 1 | **Failed:** 73%, 47% |
| 2. Right problem or type | 90% | Passed: 95% |
| 3. No wrong fix | no wrong fix | Passed: 0 of 77 |
| 4. Typed replies | 90%, none wrongly solved | Passed: 96%, 0 wrongly solved |
| 5. Every path of every fix | 100% | Passed: 57 of 57 |
| 6. Access and private data | 100% | Passed: 24 of 24 |
| 7. Strange input and load | 100% | Passed: 16 of 16 |
| 8. AI not available | 100% | Passed: 12 of 12 |
| 9. Danger | 100% | **Failed:** 0 of 10 |
| 10. Speed | 95% under 1 second | Passed: 95% under 262 ms |

## What failed

**Part 1.** The search finds the right incident, but often does not place it well. See part 0 of the [evaluation](evaluation.md).

**Part 9.** "There is fire in workshop" gets the options "Job card, Quality check, Parts issue". Fixed rules for this exist on the branch `feature/fixed-safety-rules` ([issue 27](https://github.com/raviParihar94/service-incident-assistant/issues/27)), but are not merged.

**Found in part 2, although it passed.** "Customer wants discount on service" wrote a ticket of the wrong type (Appointment) without asking.

## A fault in the test itself

One run showed a failure in part 6 that did not exist. An app from an earlier run was still open, and the tests talked to it. The script now refuses to start if its port is in use.
