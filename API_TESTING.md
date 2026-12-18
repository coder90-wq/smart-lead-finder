# API testing quick guide

Base URL: `http://localhost:8080/api`

## Create a lead

`POST /leads` (JSON):

```json
{
  "companyName": "Northstar Analytics",
  "contactName": "Maya Chen",
  "email": "maya@northstar.example",
  "phone": "+1 555 010 0180",
  "industry": "Software",
  "employeeCount": 240,
  "location": "Austin, TX",
  "status": "New"
}
```

Expected: `201 Created`, with calculated `score` and `scoreExplanation`.
Repeat with `MAYA@NORTHSTAR.EXAMPLE` to check normalized duplicate handling: expected `409 Conflict` and `error: duplicate_email`.

## Main requests

| Method | Path | Purpose |
|---|---|---|
| GET | `/leads` | List (optional `q`, `industry`, `minScore`, `maxScore`) |
| GET | `/leads/{id}` | Read one lead |
| POST | `/leads` | Create a lead |
| PUT | `/leads/{id}` | Update a lead |
| DELETE | `/leads/{id}` | Delete a lead |
| GET | `/leads/duplicate-check?email=...` | Check normalized email |
| GET | `/dashboard/stats` | Dashboard counts |
| GET | `/leads/export` | Download filtered CSV |

The included JUnit tests cover scoring, score explanation, email normalization and duplicate rejection. Run them with `./mvnw test` (Windows: `mvnw.cmd test`).
