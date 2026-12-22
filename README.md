# OnCall Arena

A production-incident flight simulator built as a single Spring Boot WAR monolith and React SPA. Engineers investigate realistic outages using clues (logs, metrics, config, recent changes), consult a prompt-guarded AI teammate that only sees unlocked clues, submit a root-cause diagnosis, and receive a scored postmortem with AI mentor feedback.

## Live Demo
- **Frontend (Vercel):** https://oncall-arena.vercel.app
- **Backend API (Render):** https://oncall-arena.onrender.com
- **Repository:** https://github.com/TejaVenkataSai66/Oncall-arena

## Architecture
```mermaid
flowchart LR
    U["Browser (React + Vite on Vercel)"] -->|REST + JWT + SSE| B["Spring Boot 4 WAR (Render)"]
    U -->|OAuth2 Login| G["Google OAuth2"]
    G -->|Callback + JWT| B
    B -->|JPA + JdbcTemplate / HikariCP| D["TiDB Cloud (MySQL 8.x)"]
    B -->|Spring AI 2.0 ChatClient| AI["Gemini 3.5 Flash Lite (prod) / Ollama (local)"]
```

## Tech Stack
- **Backend:** Java 21, Spring Boot 4.1.3 (WAR), Spring Security 7, JJWT 0.13.0, Google OAuth2 Client, Spring Data JPA, `JdbcTemplate` (HikariCP), Spring AI 2.0.3, Spring AOP
- **Frontend:** React, Vite, React Router
- **Database:** MySQL (local) / TiDB Cloud Serverless (prod)
- **AI:** Google Gemini (`gemini-3.5-flash-lite`) in production, Ollama (`qwen2.5:1.5b`) locally
- **Deployment:** Docker (multi-stage Maven + Temurin 21) on Render, SPA on Vercel

## Key Engineering Decisions
- **Prompt-guarded AI teammate (SSE streaming):** `AiTeammateService` streams responses over Server-Sent Events (`Flux<ServerSentEvent<String>>`) and restricts context strictly to `Fact` rows linked to `CLUE_OPENED` actions, preventing spoiler leaks. Rate-limited to 10 messages/minute per user.
- **Transaction boundary separation:** `AttemptController` calls `AiFeedbackService` *outside* `AttemptService.submit()`'s `@Transactional` block so slow LLM calls never hold open a database connection or lock rows.
- **AOP token & latency tracking:** A custom `@TrackAiCall` annotation and `AiCallLoggingAspect` (`@Around`) log model, prompt/completion/total tokens, and latency to `ai_calls` for both streaming and blocking AI calls.
- **Independent action audit log:** `AttemptActionLogService` uses `PROPAGATION.REQUIRES_NEW` so every clue opened and action taken persists even if a later step fails.
- **Session enforcement interceptor:** `AttemptTimeoutInterceptor` blocks non-`IN_PROGRESS` attempts (`409 Conflict`) and expired >60-minute sessions (`408 Request Timeout`).
- **Lightweight analytics:** `AnalyticsService` runs parameterized `JdbcTemplate` queries directly over HikariCP for user analytics and the leaderboard without ORM overhead.
- **Intentional simplicity:** Built as a modular monolith—no microservices, Kafka, vector databases, or RAG.

## Local Setup

### Prerequisites
- Java 21, Maven 3.9+, Node.js 18+, MySQL 8+, and Ollama (optional, for local AI)

### Backend
```bash
cd backend
# Configure DB credentials, JWT_SECRET, GOOGLE_CLIENT_ID, GOOGLE_CLIENT_SECRET in application-local.yml or env vars
./mvnw spring-boot:run
```
For local AI testing:
```bash
ollama pull qwen2.5:1.5b
```

### Frontend
```bash
cd frontend
npm install
# Set VITE_API_URL=http://localhost:8080 in .env
npm run dev
```

### Run Tests
```bash
cd backend
./mvnw test
```

## Production Environment Variables
| Variable | Service | Description |
| :--- | :--- | :--- |
| `DB_URL` | Render | Clean JDBC URL without embedded credentials |
| `DB_USERNAME` | Render | Database username |
| `DB_PASSWORD` | Render | Database password |
| `GEMINI_API_KEY` | Render | Google AI Studio API key |
| `CORS_ALLOWED_ORIGIN` | Render | Frontend origin (`https://oncall-arena.vercel.app`) |
| `JWT_SECRET` | Render | Secret key for signing JWTs |
| `GOOGLE_CLIENT_ID` | Render | Google OAuth2 client ID |
| `GOOGLE_CLIENT_SECRET` | Render | Google OAuth2 client secret |
| `VITE_API_URL` | Vercel | Backend base URL (`https://oncall-arena.onrender.com`) |

## License
MIT