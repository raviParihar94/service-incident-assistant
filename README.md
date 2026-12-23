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

## Code kahan hai (`backend/src/main/java/com/incidentassistant`)

| File | Kaam |
|---|---|
| `ChatService` | Baatcheet ke niyam: kab poochhna, kaunsa step, kab ticket draft |
| `KnowledgeRepository` | Search, approved fixes, purane solutions |
| `LocalAi` | Ollama se baat, aur AI band hone par bina ruke chalna |
| `ConversationRepository` | Chat ko database mein rakhna |
| `FixController` | Fix save, edit, approve, delete |
| `TextCleaner` | GSTIN, phone, email, VIN, gaadi number chhipana |
| `SecurityConfig` | Login aur roles |

Tables: `backend/src/main/resources/db/migration/V1__init.sql`. Banavati data: `db/demo`.
Screen: `frontend/index.html`. Purana bina-backend wala namoona: `docs/ui-prototype.html`.

## Asli data se pehle

- Data ke maalik ki likhit permission.
- `application.yml` se `classpath:db/demo` hatao aur naya khaali database lo.
- Demo login ki jagah company ka login, aur HTTPS.
- Search ki seemayein (`ChatService` ke upar, `SAME_MEANING` bhi) asli tickets par test karke badlo.
- Naam aur pata abhi nahi chhipte; uske niyam jodne honge.
