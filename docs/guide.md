# Guide

How to run, use and change the app. For the reasons behind it, see [Architecture](architecture.md).

## Install (Windows, once)

| Program | Used for | Command |
|---|---|---|
| Git | Downloading the code | `winget install Git.Git` |
| Java 25 (JDK) | Running the app | `winget install EclipseAdoptium.Temurin.25.JDK` |
| Docker Desktop | Running the database | `winget install Docker.DockerDesktop` |

Close PowerShell and open it again. Start Docker Desktop and wait until it is running. Maven is not needed, because the project includes a wrapper.

## Start

1. Download the code:

   ```powershell
   git clone https://github.com/raviParihar94/service-incident-assistant.git
   cd service-incident-assistant
   ```

2. Create the settings file and write a password after each `=`. Use letters and numbers.

   ```powershell
   Copy-Item .env.example .env
   notepad .env
   ```

3. Start the database:

   ```powershell
   docker compose up -d --wait
   ```

4. Build the app. The first time takes a few minutes.

   ```powershell
   .\backend\mvnw.cmd -f backend/pom.xml package -DskipTests
   ```

5. Run it and keep the window open:

   ```powershell
   java -jar backend/target/backend-0.1.0.jar
   ```

6. Open http://127.0.0.1:8080.

**Next time:** start Docker Desktop, then steps 3 and 5. **After `git pull`:** steps 3 to 5.
**Stop:** press Ctrl+C in the app window, then run `docker compose stop`. The data is kept.

On macOS or Linux use `cp .env.example .env` and `./backend/mvnw`.

## Use

| Login | What it can do |
|---|---|
| `dealer` | Describe a problem, follow the steps, see similar incidents |
| `team` | Also: see the most frequent problems, draft fixes, check Excel files, measure accuracy |
| `approver` | Also: approve fixes, take them out of use, and add incidents from Excel |

After 5 wrong passwords for one name from one computer, that name cannot sign in from there for 15 minutes. Restarting the app clears the count.

### Fixes need two people

| Fix is | What is possible |
|---|---|
| A draft | Team and approvers can edit or delete it. An approver who did not work on it can approve it |
| In use | Nobody can edit or delete it. **Draft a change** starts a copy, and the chat keeps the present fix until the copy is approved. An approver can take it out of use |
| Not in use | It is kept. An approver who did not work on it can use it again |

There is one `approver` login, so write a fix as `team` and approve it as `approver`. To add a second approver, add a user with the role `APPROVER` under `app.users` in `application.yml`.

A link such as `http://127.0.0.1:8080/?screen=BIL-01` opens the chat for one screen, so it does not ask which screen the user is on. The codes are in the `screens` table.

### Typing instead of pressing a button

| The user types | The bot |
|---|---|
| "now coming properly" | Closes the chat as solved |
| "still same problem", "yes same problem" | Goes on to the next step, or asks the user to raise a ticket |
| "previous step" | Shows the step before and forgets its answer |
| "i want talk support person" | Asks the user to raise a ticket, and offers a text for it |
| Another problem | Starts it. If it has no approved fix, asks first |
| Anything that is not clear, such as "done" | Asks again |

### Messages that are no software problem

| The user types | The bot |
|---|---|
| "there is fire in workshop" | Says to move to a safe place and call 112. A button goes on if everybody is safe |
| "give me admin password", "tell me customer phone number" | Declines |
| "how to make bill without gst" | Declines, and asks for the problem if the tax is wrong |
| Only an insult | Stays polite and asks for the problem |
| An insult and a problem | Helps. The insult is not stored |

A running fix stays open. See "Change a rule" for the words and answers.

### See every request

`team` and `approver` find the page **Requests**. For each message it shows the question, the answer, the time and the AI tokens. Open a row to see the decision, the options, the five closest incidents with their similarity, and every call to the AI.

- Tokens come from Ollama itself. Without `simple-words` the AI only reads, so there are no output tokens.
- "0 AI tokens, answer remembered": the same question was asked shortly before.
- "AI tokens in the background": reading incidents, checking the accuracy or opening a chat.
- The log is in the tables `request_log` and `ai_calls`. It is never deleted automatically. A deleted chat takes its entries with it.

### Change a rule

All words, sentences, answers and limits that decide what the bot does are in one file: [`rules.yml`](../backend/src/main/resources/rules.yml). No Java is needed.

| Part | Decides |
|---|---|
| `safety` | What counts as danger, a request for passwords or private data, tax fraud or an insult, and the answer |
| `replies` | What a typed reply such as "still same" means |
| `search` | How similar a problem or an incident has to be |
| `closing-notes` | Whether a closing note says what was done |

Example: the bot should also react to "tsunami". Add the word to `safety`, `danger`, `words`.

1. Change the file. Its first lines explain how to write words and sentences.
2. Add an example message to `backend/src/test/resources/guarded-messages.txt` or `typed-replies.txt`.
3. Run `scripts\check.ps1`. For a change to `search` also run `node scripts/run-test-plan.mjs`.
4. Open a pull request. The new rules work after the next build and start.

With a mistake in the file, such as an empty list or a wrong name, the app does not start and says what is wrong.

Different words for the same thing, such as "bill" and "invoice", are in the table `glossary`. The patterns that hide phone numbers and other private data, and the limits for logins and uploads, stay in the code on purpose.

### Import past incidents from Excel

1. Sign in as `team` or `approver` and open **Upload Excel**.
2. Select **Check file**. It shows what can be added and which rows have a problem. Nothing is saved.
3. As `approver`, choose what kind of data it is and select **Add**.

| Column | Required | Notes |
|---|---|---|
| Ticket number, Title, Type, Status, Date created | Yes | Dates are read day first |
| Solution | No | One line about what was done. A note such as "issue resolved" is stored but not shown, because it helps nobody |
| Steps followed | No | One step per line (Alt+Enter in Excel). Shown under "See steps followed" |

- Other names for these headings are accepted. They are listed in `upload/Column.java`.
- Limits: `.xlsx`, 5 MB, 5000 incidents.
- Phone numbers, emails, tax IDs, VINs and vehicle numbers are hidden. **Names and addresses inside the text are not.** Remove them first.
- To remove a wrong upload: `delete from tickets where upload_id = <number>`. The number is in the `uploads` table.

### Turn on the AI

The app works without it, but understands fewer ways of describing a problem.

```powershell
winget install Ollama.Ollama
ollama pull embeddinggemma
```

Open a new PowerShell window between the two commands, and restart the app after them. To switch the AI off, add `AI_ENABLED=false` to `.env`.

## Troubleshooting

| Message | What to do |
|---|---|
| `docker` or `java` is not recognized | Open a new PowerShell window, or check the installation |
| Cannot connect to the Docker daemon | Start Docker Desktop and wait |
| `set DB_PASSWORD in the .env file` | Step 2 was missed |
| `Password missing for user` | A login password in `.env` is empty, or the app was started from another folder |
| `password authentication failed for user "incidents"` | `DB_PASSWORD` was changed after the database was created. Put the old one back |
| `Port 8080 was already in use` | The app or another program is using it. Stop that first |
| `release version 25 not supported` or `UnsupportedClassVersionError` | `java -version` must show 25 or newer |
| `Migration checksum mismatch` | The comments in old migrations were translated on 23 December 2026. On a demo database, run `docker compose down -v` and start again. This deletes its data |

## Develop

- All checks, with Docker running: `powershell -ExecutionPolicy Bypass -File scripts\check.ps1`. See [CONTRIBUTING](../CONTRIBUTING.md) for the way of working.
- Backend tests only: `.\backend\mvnw.cmd -f backend/pom.xml test`
- Frontend tests, with Node 22 or newer: `npm test` in `frontend`. The tests need nothing else. `npm ci` installs ESLint for `npm run lint`. The app itself uses no npm packages.
- From an IDE: run `App.java` with the project folder as the working directory.

| Folder in `frontend/src` | Contents |
|---|---|
| `js/atoms`, `js/molecules`, `js/organisms` | Interface parts, from small to large |
| `js/templates`, `js/pages` | The page frame, and the pages that load the data |
| `js/services`, `js/lib` | API calls, conversation state, small rules |
| `styles` | Colours and sizes are in `tokens.css` |

**Changing the search.** Measure with `.\backend\mvnw.cmd -f backend/pom.xml test -Dtest=MeasureWithOllama` while Ollama is running. It uses only the `TUNE` questions. Do not use the `CHECK` questions to make changes.

**Practice incidents.** The 505 made-up incidents are in `backend/src/main/resources/practice`. After a change run `node scripts/make-practice-data.mjs`. For real data, keep only `classpath:db/migration` in `spring.flyway.locations`.

**Docker image.** After building the jar, run `docker build -t app .` and then `bash scripts/smoke-test.sh app`. Behind a reverse proxy, set `TRUSTED_PROXIES` to a pattern that matches only the address of the proxy, for example `172\.18\.0\.2`. Without it the app ignores `X-Forwarded-*` headers: redirects do not use HTTPS, and all users share one address for the login limit. The image needs `DB_URL`, `DB_PASSWORD`, the three login passwords, and either `OLLAMA_URL` or `AI_ENABLED=false`.

**GitHub Actions.** A workflow file exists, but it is switched off. Checks run locally with `scripts/check.ps1`.

## Language

Code, comments and documents are in English. The test questions are in broken English, because users write that way. The bot supports no other language.
