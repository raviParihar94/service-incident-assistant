# Service Incident Assistant

Incident tickets ke liye chat. Abhi sirf banavati data hai.

Chahiye: Docker Desktop, JDK 25 ya naya, Maven.

## Chalana

1. `.env.example` ko `.env` naam se copy karke chaaron passwords bharo. `.env` kabhi GitHub par mat daalna.
2. Database: `docker compose up -d --wait`
3. App banana: `mvn -f backend/pom.xml package` (saath mein saare tests chalte hain; Docker chalu hona chahiye)
4. App chalana: `java -jar backend/target/backend-0.1.0.jar`
5. Browser: http://127.0.0.1:8080

Login naam: `dealer` (chat, aur usi type ke 15 purane incidents), `team` (Top 15 incidents par fix ka draft banana), `approver` (draft manzoor karna). Passwords `.env` mein hain.
Help link: `http://127.0.0.1:8080/?screen=BIL-01` (screen code `screens` table se).

Band karna: app par Ctrl+C, phir `docker compose stop`. Data bacha rehta hai.

## AI (Ollama, isi computer par)

- Chalu karna: `ollama serve` (ya Ollama app kholo). Model: `nomic-embed-text`.
- Kaam: alag shabdon mein likhi problem ka matlab samajhkar options dikhana. Faisla user karta hai, step hamesha approved fix se aate hain.
- Ollama band ho to chat shabdon wali search se chalti rehti hai. AI poori tarah band: `.env` mein `AI_ENABLED=false`.
- `simple-words` (AI se step dobara likhwana) band hai, kyunki jaanch mein `llama3.2` aur `llama3` dono ne kuch steps ka matlab badal diya.

## Excel se purane incidents daalna

- `team` ya `approver` se login karke **Upload Excel** kholo. "Check file" batata hai ki kya judega aur kis line mein galti hai; kuch save nahi hota. Jodna sirf `approver` kar sakta hai.
- Zaroori columns: Ticket number, Title, Type, Status, Date created. Solution ho to achha. **Steps followed** mein har kadam nayi line par (Alt+Enter) likho; wahi "See steps followed" link par dikhte hain. Na ho to solution note dikhta hai, saaf likhkar ki steps likhe nahi gaye the. Heading ke doosre naam `upload/Column.java` mein hain. Namoona: "Download sample file".
- Baaki columns (jaise customer ka naam) padhe hi nahi jaate. Phone, email, GSTIN, VIN aur gaadi number chhip jaate hain. **Title ya Solution ke andar likha naam aur pata nahi chhipta.**
- Seema: `.xlsx`, 5 MB, 5000 incidents. File khud kahin save nahi hoti.
- Galat file jud gayi to: `delete from tickets where upload_id = <number>` (number `uploads` table mein).

## Accuracy naapna

- `team` ya `approver` se login karke **Accuracy** kholo aur "Check accuracy now" dabao. Naap wahi search chalata hai jo chat chalati hai.
- Sawaal: `backend/src/main/resources/quality/questions.txt`. `TUNE` wale dekhkar search sudhar sakte ho. `CHECK` wale sirf naapne ke liye hain; unhe dekhkar search badloge to number jhootha ho jaayega.
- Search badalte waqt: `mvn -f backend/pom.xml test -Dtest=MeasureWithOllama` (Ollama chalu ho). Ye `TUNE` sawaal chalata hai.
- Sawaal abhi banavati hain. Asli accuracy asli sawaalon se hi pata chalegi.

## Backend (`backend/src/main/java/com/incidentassistant`)

Har package ka ek kaam hai:

| Package | Kaam |
|---|---|
| `chat` | Baatcheet. `ChatService` message baantta hai, `ProblemFinder` sahi fix tak le jaata hai, `StepGuide` steps chalata hai, `Escalation` ticket likhta hai |
| `matching` | Bot ka dimaag. `ProblemMatcher` shabdon (`WordSearch`) aur matlab (`MeaningSearch`) se problem pehchanta hai |
| `upload` | Excel padhna (`WorkbookReader`), columns pehchanna (`IncidentTable`), line jaanchna (`RowChecker`), jodna (`UploadService`) |
| `quality` | Accuracy ka naap |
| `fix` | Fix save, edit, approve, delete |
| `incident` | Purane tickets, Top 15, ginti |
| `ai` | Ollama. Baaki code sirf `MeaningEncoder` aur `StepRewriter` interface jaanta hai, isliye AI badalna aasan hai |
| `security`, `text`, `error` | Login aur roles, personal data chhipana, HTTP errors |

Tables: `backend/src/main/resources/db/migration`. Banavati data: `db/demo`.

## Frontend (`frontend/src`)

Atomic design, bina kisi framework ya build ke (browser ke apne ES modules):

| Folder | Kya hai |
|---|---|
| `js/atoms` | Sabse chhote hisse: button, bar, tag |
| `js/molecules` | Atoms jodkar: incident card, chat bubble, form field |
| `js/organisms` | Poora hissa: search form, chat, solution panel, Top 15 board, fix form |
| `js/templates` | Page ka dhaancha: header aur jagah |
| `js/pages` | Chat, Manage fixes, Upload Excel, Accuracy. Data yahin aata hai |
| `js/services`, `js/lib` | API, chat ki haalat, chhote niyam |
| `styles` | Rang aur naap `tokens.css` mein |

Tests: `cd frontend`, phir `npm test` (kuch install nahi karna).

## CI/CD (GitHub Actions, `.github/workflows/ci-cd.yml`)

- Har push aur pull request par: frontend tests, backend tests, phir Docker image banakar khaali database ke saath chalayi jaati hai.
- `main` par sab pass ho to image `ghcr.io/raviparihar94/service-incident-assistant` mein jaati hai (`latest` aur commit ka number).
- Server par apne aap daalna abhi nahi hai, kyunki server tay nahi hua.
- Image ko `DB_URL`, `DB_PASSWORD`, teeno login ke password, aur AI ke liye `OLLAMA_URL` (ya `AI_ENABLED=false`) dene hote hain.
- Image khud jaanchna: `docker build -t app .` phir `bash scripts/smoke-test.sh app` (pehle jar bana ho).

## Asli data se pehle

- Data ke maalik ki likhit permission.
- `application.yml` se `classpath:db/demo` hatao aur naya khaali database lo.
- Demo login ki jagah company ka login, aur HTTPS.
- Search ki seemayein (`ProblemMatcher` ke upar) asli tickets par test karke badlo.
- Naam aur pata abhi nahi chhipte; uske niyam jodne honge.
