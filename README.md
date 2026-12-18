# Smart Lead Finder

Smart Lead Finder is a sample-data B2B lead workflow built for the Caprae Capital Full Stack Developer assignment. It takes cues from SaaSquatch Leads’ company discovery, enrichment, scoring, filtering and export workflow, then focuses the MVP on maintaining a clean, prioritized prospect list. It does not scrape or enrich real people or companies.

## Features

- Dashboard metrics for total leads, high quality leads (score ≥ 70), duplicate records blocked, and average score.
- Search company name and filter by industry and score range.
- Create, view, update and delete leads.
- Case-insensitive email normalization and database uniqueness constraint; duplicate check endpoint and clear `409` response.
- Explainable lead score from 0 to 100, returned with each lead.
- Export the current filtered list as correctly escaped CSV.
- Six fictitious sample companies seeded into an empty database.
- Responsive React dashboard with status, contact and score information.
- Light and dark themes with the selected theme saved in the browser.

## Screenshots

![Smart Lead Finder desktop dashboard](docs/screenshots/dashboard-light.png)

See [Project Documentation](docs/PROJECT_DOCUMENTATION.md) for the architecture, scoring and duplicate rules, setup, API summary, screenshots, and demo walkthrough. A narrow-screen capture is available at [dashboard-mobile.png](docs/screenshots/dashboard-mobile.png).

## Technology

- Java 17, Spring Boot 3.4, Spring Web, Spring Data JPA, Hibernate, Bean Validation, Maven.
- PostgreSQL database `smart_lead_db`.
- React, JavaScript and Vite.
- H2 is used only for tests.

## Architecture

`controller/LeadController` exposes REST endpoints; `service/LeadService` handles normalization, filtering and export; `repository/LeadRepository` persists `entity/Lead`; and `service/LeadScoringService` owns the transparent rubric. `dto/LeadRequest` and `dto/LeadResponse` keep API payloads separate from the entity. `exception/ApiExceptionHandler` returns useful validation and duplicate errors. The React app calls the backend directly; CORS is configured for localhost Vite.

### Scoring rubric

| Factor | Points |
|---|---:|
| Industry fit: software, technology, SaaS, finance, healthcare | 40 |
| Industry fit: manufacturing, professional services, logistics, education | 30 |
| Other industries | 20 |
| Team size: 200+ | 40 |
| Team size: 50–199 | 30 |
| Team size: 10–49 | 20 |
| Team size: 1–9 | 10 |
| Contactability baseline | 20 |

The total is capped at 100. The factor breakdown is persisted as `scoreExplanation` and returned in API responses. Adjust the thresholds in `LeadScoringService` to tune the model.

## Database configuration

Create the local database once:

```sql
CREATE DATABASE smart_lead_db;
```

Configure credentials through environment variables; no password is stored in the repository:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/smart_lead_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your-local-password"
```

The defaults target local PostgreSQL with user `postgres` and a blank password. Hibernate uses `ddl-auto=update` for this assignment MVP and creates the `leads` table/indexes. Set `SEED_DEMO_DATA=false` to skip the fictitious starter data. For a production deployment, replace auto-DDL with migrations and provision secrets through the hosting platform.

## Run backend

Install Java 17 and Maven (or use the included Maven wrapper), make sure PostgreSQL is running and create the database above, then from the repository root:

```powershell
.\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080`. Keep the server terminal open.

## Run frontend

Install Node.js 20+ and in another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. To use another API host, copy `frontend/.env.example` to `frontend/.env.local` and set `VITE_API_URL`. For a production static build, run `npm run build`; output is generated under ignored `frontend/dist`.

## REST API

Base URL: `http://localhost:8080/api`.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/leads?q=...&industry=...&minScore=...&maxScore=...` | Search/filter leads |
| GET | `/leads/{id}` | Get lead by ID |
| POST | `/leads` | Add lead |
| PUT | `/leads/{id}` | Update lead |
| DELETE | `/leads/{id}` | Delete lead |
| GET | `/leads/duplicate-check?email=...` | Check a normalized email |
| GET | `/dashboard/stats` | Dashboard metrics |
| GET | `/leads/export` | Download filtered CSV |

See [API_TESTING.md](API_TESTING.md) for a sample payload and expected duplicate response. Run backend tests using `mvnw.cmd test`.

## GitHub hygiene

`.gitignore` excludes IDE files, Maven output, frontend dependencies/build files and local `.env` files. Use `frontend/.env.example` as the safe template. Do not commit real DB passwords or API keys.

