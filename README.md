# Service Incident Assistant

Car service centre ke incident tickets ke liye chat. User problem likhta hai, app approved fix ke steps aur waise hi purane incidents dikhati hai. **Saara data banavati hai.**

## Download karke kaise chalayein (Windows)

Commands **PowerShell** mein chalao. Pehli baar mein internet chahiye, kyunki kuch cheezein download hoti hain.

### 1. Ye programs install karo (sirf ek baar)

| Program | Kis liye | Command |
|---|---|---|
| Git | Code download karna | `winget install Git.Git` |
| Java 25 (JDK) | App chalana | `winget install EclipseAdoptium.Temurin.25.JDK` |
| Docker Desktop | Database chalana | `winget install Docker.DockerDesktop` |

Install ke baad PowerShell band karke dobara kholo (Docker computer restart karne ko bole to kar do). Phir **Docker Desktop kholo** aur uske "running" hone tak ruko. Maven alag se install nahi karna hai.

### 2. Code download karo

```powershell
git clone https://github.com/raviParihar94/service-incident-assistant.git
cd service-incident-assistant
```

Git ke bina: GitHub par **Code → Download ZIP**, ZIP kholo, aur us folder mein PowerShell kholo.

### 3. Passwords banao

```powershell
Copy-Item .env.example .env
notepad .env
```

Chaaron line mein `=` ke baad apna password likho aur save karo. Sirf letters aur numbers rakho:

| Naam | Kiska password |
|---|---|
| `DB_PASSWORD` | Database |
| `DEALER_PASSWORD` | `dealer` login |
| `TEAM_PASSWORD` | `team` login |
| `APPROVER_PASSWORD` | `approver` login |

`.env` kabhi GitHub par mat daalna.

### 4. Database chalu karo

```powershell
docker compose up -d --wait
```

### 5. App banao

```powershell
.\backend\mvnw.cmd -f backend/pom.xml package -DskipTests
```

Pehli baar kuch minute lag sakte hain.

### 6. App chalao

```powershell
java -jar backend/target/backend-0.1.0.jar
```

`Started App` dikhe to browser mein kholo: **http://127.0.0.1:8080**. Ye PowerShell window khuli rakhna.

### 7. Login karke dekho

| Login | Kya karke dekhein |
|---|---|
| `dealer` | "irn not generated" likho, steps follow karo, phir "See steps followed" kholo |
| `team` | Top 15 mein **Draft fix**, **Upload Excel** mein file jaanchna, **Accuracy** |
| `approver` | Draft manzoor karna, Excel ke incidents jodna |

### Band karna aur dobara chalana

- Band: app wali window mein **Ctrl + C**, phir `docker compose stop`. Data bacha rehta hai.
- Dobara: Docker Desktop kholo, phir sirf **kadam 4 aur 6**.
- Naya code lena: `git pull`, phir **kadam 5 aur 6**.

### AI jodna (zaroori nahi)

AI ke bina bhi app chalti hai, bas alag shabdon mein likhe sawaal kam samajhti hai. AI isi computer par chalta hai, data bahar nahi jaata.

```powershell
winget install Ollama.Ollama
```

PowerShell dobara kholo, phir model download karo (kareeb 274 MB):

```powershell
ollama pull nomic-embed-text
```

App dobara chalao.

### Atak jao to

| Kya dikh raha hai | Kya karna hai |
|---|---|
| `docker` ya `java` "not recognized" | PowerShell band karke dobara kholo. Phir bhi na ho to install dobara dekho |
| `cannot connect to the Docker daemon` / `dockerDesktopLinuxEngine` | Docker Desktop kholo aur chalu hone do |
| `.env file mein DB_PASSWORD likho` | Kadam 3 chhoot gaya hai |
| `Password missing for user` | `.env` mein us login ka password khaali hai. App isi folder se chalao |
| `password authentication failed for user "incidents"` | `DB_PASSWORD` database banne ke baad badla gaya. Purana password wapas likho |
| `Port 8080 was already in use` | App pehle se chal rahi hai, ya koi aur program. Use band karo |
| `release version 25 not supported` / `UnsupportedClassVersionError` | Java purana hai. `java -version` mein 25 ya usse naya hona chahiye |

### Mac ya Linux

Kadam wahi hain. Farak: `cp .env.example .env`, aur kadam 5 mein `./backend/mvnw -f backend/pom.xml package -DskipTests`.

## Developer ke liye

- Backend tests (Docker chalu ho): `.\backend\mvnw.cmd -f backend/pom.xml test`
- Frontend tests (Node 22 ya naya): `cd frontend`, phir `npm test`
- IDE se chalana: `App.java` run karo, working directory is project ka main folder rakho.
- Help link: `http://127.0.0.1:8080/?screen=BIL-01` (screen code `screens` table se).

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
