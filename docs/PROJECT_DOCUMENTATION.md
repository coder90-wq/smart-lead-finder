# Smart Lead Finder — Project Documentation

## 1. Purpose

Smart Lead Finder is a sample-data lead management application for keeping a business prospect list clean and actionable. It supports lead entry, search and filtering, duplicate prevention, transparent prioritization, and CSV handoff. The application does not scrape sites or enrich real people and companies.

## 2. Screenshots

The screenshots below were captured from the running application with sample records.

### Desktop dashboard

![Smart Lead Finder desktop dashboard](screenshots/dashboard-light.png)

### Narrow-screen dashboard

![Smart Lead Finder narrow-screen dashboard](screenshots/dashboard-mobile.png)

Use the theme control in the header to switch between light and dark appearance. The preference is saved in browser storage.

## 3. Main user flows

1. **Review pipeline:** dashboard cards show the saved lead count, leads scoring at least 70, duplicate records currently stored, and average score.
2. **Find prospects:** search by company name; filter by industry or score band. The same filters apply to CSV export.
3. **Add or update a lead:** the form validates required contact and company data. The API normalizes email addresses and checks for an existing match before saving. Industry and employee count determine a new score.
4. **Prioritize:** each lead has a score and a “Why this score?” disclosure with the factor breakdown.
5. **Export:** download the visible filtered results as CSV.

## 4. Architecture

```mermaid
flowchart LR
    U[React dashboard] -->|JSON REST / CSV| C[LeadController]
    C --> S[LeadService]
    S --> R[LeadRepository]
    S --> Q[LeadScoringService]
    R --> D[(PostgreSQL)]
    C --> E[Validation and API errors]
```

Backend package layout:

```text
com.student.smartleadfinder
├── config        WebConfig, DemoData
├── controller    LeadController
├── dto           LeadRequest, LeadResponse
├── entity        Lead
├── exception     ApiExceptionHandler, DuplicateLeadException
├── repository    LeadRepository
└── service       LeadService, LeadScoringService
```

Backend responsibilities:

- `LeadController`: HTTP routes and response codes.
- `LeadRequest` / `LeadResponse`: validated input and API response shapes.
- `LeadService`: filtering, normalized-email duplicate checks, CRUD, dashboard counts, and CSV formatting.
- `LeadScoringService`: deterministic scoring rubric and explanation.
- `LeadRepository`: JPA persistence and normalized-email lookup.
- `ApiExceptionHandler`: clear validation and duplicate error payloads.
- `DemoData`: adds six fictitious records only if the lead table is empty and seeding is enabled.

Frontend responsibilities:

- `frontend/src/App.jsx`: API calls, search/filter state, lead form, and actions.
- `frontend/src/styles.css`: responsive layout and light/dark themes.

## 5. Data and constraints

Each lead stores company and contact names, email, optional phone, industry, employee count, location, status, score, score explanation, and creation/update timestamps. The database stores a trimmed lowercase `normalized_email` alongside the original display email. A unique constraint/index on the normalized address enforces uniqueness even when two requests race. Input validation also limits lengths and requires a valid email and positive employee count.

Status values accepted by the API are `New`, `Contacted`, `Qualified`, and `Unqualified`.

## 6. Scoring rubric

| Factor | Points |
|---|---:|
| Industry fit: software, technology, SaaS, finance, healthcare | 40 |
| Industry fit: manufacturing, professional services, logistics, education | 30 |
| Other industries | 20 |
| Team size: 200+ employees | 40 |
| Team size: 50–199 employees | 30 |
| Team size: 10–49 employees | 20 |
| Team size: 1–9 employees | 10 |
| Valid contactability baseline | 20 |

The sum is capped at 100. For example, Software + 240 employees scores `100` (`40 + 40 + 20`). An unknown industry + 8 employees scores `50` (`20 + 10 + 20`). The explanation is stored with the lead and returned from the API. Change the thresholds and industry groups in `LeadScoringService` to tune the rubric.

## 7. Duplicate handling

Email comparison uses `trim().toLowerCase(Locale.ROOT)`. The frontend calls `GET /api/leads/duplicate-check?email=...` to show an early warning. `POST /api/leads` and `PUT /api/leads/{id}` repeat the check on the server and respond with `409 Conflict` when the normalized address belongs to a different lead. The database unique constraint is the final guard. Duplicate leads are not kept in the database; therefore the duplicate-record dashboard count is zero unless the data has been imported outside the application.

## 8. API summary

Base URL: `http://localhost:8080/api`.

| Method | Endpoint | Result |
|---|---|---|
| GET | `/leads` | List leads; optional `q`, `industry`, `minScore`, `maxScore` |
| GET | `/leads/{id}` | One lead |
| POST | `/leads` | Create lead (`201`); duplicate email (`409`) |
| PUT | `/leads/{id}` | Update lead |
| DELETE | `/leads/{id}` | Delete lead (`204`) |
| GET | `/leads/duplicate-check?email=...` | Normalized email check |
| GET | `/dashboard/stats` | Dashboard metrics |
| GET | `/leads/export` | CSV download; accepts the list filters |

See [API_TESTING.md](../API_TESTING.md) for a ready-to-send JSON example and duplicate check steps.

## 9. Local setup

### Requirements

- Java 17 or newer JDK (the Maven compiler targets Java 17).
- PostgreSQL and a database named `smart_lead_db`.
- Node.js 20 or newer.

### Database and backend

Create the database if needed:

```sql
CREATE DATABASE smart_lead_db;
```

Set the password in the shell before running Spring Boot. Do not put it in a committed properties file:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/smart_lead_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your-local-password"
.\mvnw.cmd spring-boot:run
```

`src/main/resources/application.properties` reads these environment variables. Hibernate updates the schema for this assignment MVP. Set `SEED_DEMO_DATA=false` to disable the sample records.

### Frontend

In another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Set `VITE_API_URL` in an ignored `frontend/.env.local` if the backend uses another URL. Production assets can be built with `npm run build`.

### Tests

From the repository root:

```powershell
.\mvnw.cmd test
```

Tests use an in-memory H2 database; the local PostgreSQL database is not modified by the test suite. Unit tests cover scoring and duplicate logic. API integration tests cover create, list/filter, duplicate check/rejection, CSV export, get, update, delete, and stats.

## 10. GitHub and secrets

- Commit source, documentation, screenshots, and the safe `frontend/.env.example` template.
- Do not commit `.env` files, database credentials, IDE run configurations, `target`, `node_modules`, or frontend build output.
- `application.properties` uses `${DB_PASSWORD:}` and has no literal password.
- Before pushing, scan staged changes for credentials and check `git status`.


