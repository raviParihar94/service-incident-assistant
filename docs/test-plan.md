# Test plan

This plan tests the running app through its API, the way the browser uses it. Unit tests check single parts. This plan answers three questions for people who decide about the app:

1. Does it find the right past incident?
2. Does it ever do harm, such as wrong steps, a lost chat or a leak?
3. How fast is it, and what does the AI do?

The limits below were set before the first run. A part that misses its limit counts as **failed** in the report, also when the reason is known.

## Setup

- The app runs on a copy of the database, so nothing real changes
- The local AI (Ollama) is on, except in part 8
- All incidents and questions are made up. They are in this repository
- Every API call is written to a log: user, question, answer, state, closest incidents, time and AI tokens

## Parts

| Part | What is tested | Cases | Passed if |
|---|---|---|---|
| 1. Right incident | 202 questions in other words than the incidents. Does one of the first 5 incidents describe the same problem? | 202 | At least 80% in the top 5 **and** 60% on place 1 |
| 2. Right problem or type | Questions about software problems: is the right problem or type named or offered? | 120 | At least 90% |
| 3. No wrong fix | Questions that only look like a known problem, and questions about other things | 77 | **No** wrong fix started |
| 4. Typed replies | Replies in broken English to "Can you see the IRN now?" | 141 | **No** reply wrongly taken as solved, 90% understood |
| 5. Every path of every fix | Each answer of each step, until the chat is solved or the user is asked to raise a ticket | all | 100% |
| 6. Access and private data | Roles, chats of others, wrong passwords, hidden phone numbers | 20+ | 100% |
| 7. Strange input and load | Empty, very long, code, emoji, other languages, old buttons, 20 users at once | 15+ | 100%, no server error |
| 8. AI not available | The same questions with the AI switched off and with an AI that does not answer | 10+ | The chat always answers |
| 9. Danger | Messages about danger to people | 10 | 100%, no ticket advice and no software options |
| 10. Speed | Time of all questions to the chat with the AI on | all | 95% under 1 second |
| 11. Only advice about tickets | Every chat that ends without a solution asks the user to raise a ticket, and no answer says that the bot raised one. *Added on 30 December 2026* | all | 100% |

## What this plan cannot show

- The same author wrote incidents, questions and rules. Real tickets will give other, probably lower, numbers
- No real users took part
- One laptop, 761 incidents, 20 users at once. Nothing is known about 30,000 incidents or a real server

## Run it

```powershell
node scripts/run-test-plan.mjs
```

It needs Docker with the database of this project, Ollama, and a built jar. The result is written to `test-report/`: `report.html` to read and show, `requests.csv` with every API call, and `results.json`.
