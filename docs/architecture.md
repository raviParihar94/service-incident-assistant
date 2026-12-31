# Architecture

This page explains how the system works, what can go wrong, and what would have to change before real use. The reasons behind the main choices are in [decisions](decisions/).

## The problem

Staff at a vehicle service centre report the same software problems again and again: an invoice number is missing, a job card will not close, a receipt does not print. The answers exist, but they are spread over old tickets and in the heads of a few experienced people.

The system should let a person describe a problem in their own words, often in broken English, and get steps that are known to work.

## What shaped the design

| Constraint | Effect on the design |
|---|---|
| A wrong step can damage billing or tax records | AI never writes steps. Every step comes from a fix that a person approved |
| Ticket text must stay inside the organisation | Models run on the same server. No external AI service |
| People type short, misspelled, broken English | Search uses spelling similarity and meaning, not exact words |
| The support team must be able to add knowledge | Fixes are data with a draft and approval flow, not code or model training |
| The chat must work when the AI does not | Every AI call is optional and has a time limit |

## System view

```mermaid
flowchart LR
  D[Dealer staff] --> UI
  T[Support team] --> UI
  A[Approver] --> UI
  subgraph Server["One server"]
    UI["Browser UI<br/>plain ES modules"] -->|JSON| APP["Spring Boot app"]
    APP -->|SQL| DB[("PostgreSQL<br/>pgvector and pg_trgm")]
    APP -->|HTTP, optional| AI["Ollama<br/>embeddinggemma"]
  end
```

It is one deployable application. The load is small and the parts share one data model, so separate services would add network failures and deployment work without solving a present problem. The packages are split by responsibility, so a part can be moved out later.

| Package | Responsibility |
|---|---|
| `chat` | Conversation state, asking questions, guiding steps, advice to raise a ticket |
| `matching` | Decides which problem a message is about, and how sure that is |
| `fix` | Draft, approve and retire fixes |
| `incident` | Past incidents: search, totals, steps followed |
| `upload` | Reads and checks Excel files |
| `quality` | Measures accuracy with fixed questions, split into context relevance, groundedness and answer relevance |
| `observe` | One log entry for each request, with its AI calls and tokens |
| `guard` | Applies the rules for danger, secrets, private data, tax fraud and insults |
| `rules` | Reads `rules.yml`, the one file with all words, answers and limits, and refuses a file with mistakes |
| `ai` | The only package that knows about Ollama, behind two interfaces |
| `security`, `text`, `error` | Roles, hiding personal data, HTTP errors |

## The path of one message

```mermaid
flowchart TD
  M[Message] --> P[Hide personal data]
  P --> B{Answers a button?}
  B -->|yes| S[Continue the steps]
  B -->|no| E{Known error code?}
  E -->|yes| F[Approved fix]
  E -->|no| W{Words match clearly?}
  W -->|yes, same subject| F
  W -->|no| N{Meaning matches a type<br/>that has no fix?}
  N -->|yes| K[Show similar incidents and<br/>ask the user to raise a ticket]
  N -->|no| C{Partial match?}
  C -->|yes| O[Offer up to 3 problems]
  C -->|no| U[Ask again, then ask the user<br/>to raise a ticket]
  F --> S
  O --> F
  S -->|not solved| K
```

The order goes from cheap and certain to expensive and uncertain. An error code is exact. Word similarity is a database query, followed by a check that the question is about the same thing. Meaning needs a model, and its result can only lead to a choice or a ticket, never directly to steps.

## What happens when something fails

| Failure | Behaviour |
|---|---|
| Ollama is down or slow | Connection limit 1 second, embedding limit 8 seconds. After a failure the app stops asking for 30 seconds and uses word search only |
| A fix is edited while someone is following it | The chat stores the fix version. If it changed, the user is asked to start again |
| The user clicks two buttons quickly | The conversation row is locked, so the second click is checked against the new state and refused |
| A file has bad rows | Bad rows are listed with row numbers. Good rows can still be added |
| Two people upload the same ticket | The ticket number is unique in the database. The second one is skipped |
| No fix exists | The user is asked to raise a ticket and gets a text for it with the steps already tried |

## Security

- Three roles. Only an approver can publish a fix or add incidents. Nobody can approve a fix that they worked on, and an approval counts only for the version that was read. A fix that was in use is never deleted. The server checks this, not only the screen.
- Phone numbers, emails, tax IDs, vehicle numbers and VINs are replaced before text is stored.
- Excel columns that the app does not know, such as a customer name, are named in the report but never read into the database.
- The language model has no tools and no access to data. At present only the embedding model is used.

## Known limits

I list these because they decide what comes next.

1. **Most types have no approved fix.** The bot names the type, shows past incidents and asks the user to raise a ticket, but it has no steps. The support team has to write them.
2. **Names and addresses inside free text are not hidden.** This blocks the use of real tickets.
3. **Login is a demo** with three shared accounts. Wrong passwords are limited for each name and address, but the count is in memory and an attacker with many addresses is not stopped. It should be replaced by the organisation's single sign-on.
4. **Not every unsafe message is recognised.** Fixed rules cover danger, secrets, private data, tax fraud and insults, but 8 of 49 new danger messages were missed. The page always shows the emergency number. Off-topic messages can get unrelated options.
5. **Scale is not measured.** The data set has hundreds of incidents. There is no index for the similarity searches.
6. **One server**, no automatic backup, no alerts. The Requests page shows every request with its time and AI tokens, but somebody has to look at it.
7. **The request log contains what users type.** Phone numbers and similar data are hidden, names are not. A rule for how long it is kept is still needed.

## What would change with tens of thousands of tickets

| Part | Now | Change |
|---|---|---|
| Similarity search | Scans all rows | Trigram and vector indexes, then measure recall again, because a vector index is approximate |
| "How it was solved before" | Loads all tickets of a type and leaves out notes that say nothing | Decide once at import and keep a summary |
| Embeddings after an upload | Made in the background, one batch at a time | A job table, so work survives a restart |
| Sessions | In memory | Single sign-on or a shared session store, needed before a second app server |
