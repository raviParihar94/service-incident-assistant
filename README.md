# Service Incident Assistant

A chat assistant that helps vehicle service centre staff fix common software problems, one step at a time.

**AI finds the right problem. People write the fix.** The assistant only shows steps that a person has approved, so it cannot make up a repair step. Models run on the same server, so ticket text never leaves it.

![A user reports a missing invoice number. The assistant asks for the screen and guides the first step, next to similar past incidents.](docs/images/chat.jpg)

*Demo with made-up data.*

## What it does

- Understands short, misspelled messages in broken English, using error codes, similar spelling and similar meaning
- Guides the user through an approved fix and asks what happened after each step
- Asks the user to raise a ticket when the fix does not help, and offers a text for it with the steps already tried. It never raises a ticket itself
- Shows how similar incidents were solved before, step by step
- Shows the support team its most frequent problems, so they know which fix to write next
- Imports past incidents from Excel, checks every row and hides personal data
- Measures its own accuracy with a fixed set of questions

## Read more

| Document | What you will find |
|---|---|
| [Architecture](docs/architecture.md) | Constraints, components, the path of a message, failure handling, known limits |
| [Decisions](docs/decisions/) | Six choices with the options, the evidence and the cost |
| [Evaluation](docs/evaluation.md) | What was measured, including an improvement that turned out not to be one |
| [Guide](docs/guide.md) | Installation, use, troubleshooting and developer notes |

## Three results worth knowing

1. **A hard test changed the picture.** Counting only the type, the search looked almost perfect. Counting the same problem, with questions in other words, the first incident was right for 37%. Searching the solution and the steps too raised it to 47%, and a better embedding model to 59%. One of the first five is now right for 89%, up from 67%.
2. **Rules after the search hid good results.** The right type is in the top 3 for all 65 test questions, but strict rules hid it from users. Changing only the rules raised useful answers from 17 to 30 of 30.
3. **A language model was not better at choosing the problem,** and made the order of the incidents worse. It was better at noticing questions that do not belong here.

These come from small, made-up test sets. The [evaluation](docs/evaluation.md) explains the limits.

## Technology

Java 25, Spring Boot 4, Spring Security, PostgreSQL 17 with pgvector and pg_trgm, Flyway, Ollama, plain JavaScript modules, Docker. More than 120 automated tests, the backend ones against a real PostgreSQL through Testcontainers.

## Run it on Windows

You need Git, a Java 25 JDK and Docker Desktop, with Docker running. Use PowerShell.

```powershell
git clone https://github.com/raviParihar94/service-incident-assistant.git
cd service-incident-assistant
Copy-Item .env.example .env
notepad .env
```

Write a password of your choice after each `=` in `.env`, using letters and numbers, and save the file. Then:

```powershell
docker compose up -d --wait
.\backend\mvnw.cmd -f backend/pom.xml package -DskipTests
java -jar backend/target/backend-0.1.0.jar
```

Open http://127.0.0.1:8080 and sign in as `dealer`, `team` or `approver` with the passwords from `.env`. Try "irn not generated" as `dealer`. An IRN is the invoice reference number that the Indian tax portal gives to an e-invoice.

On macOS or Linux use `cp` and `./backend/mvnw`.

**Optional AI.** Without it the app uses spelling search only. Install [Ollama](https://ollama.com), run `ollama pull embeddinggemma` and restart the app.

**Tests:** `.\backend\mvnw.cmd -f backend/pom.xml test` with Docker running, and `npm test` in `frontend`.

## Status

A working prototype, not ready for production. Real use still needs single sign-on, hiding of names and addresses, backups, and an accuracy test with real questions. The full list is in [known limits](docs/architecture.md#known-limits).
