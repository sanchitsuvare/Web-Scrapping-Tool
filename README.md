# Web Scraping Tool

Assignment-ready demo that scrapes company websites from a **search query** or **seed URLs**, extracts Basic (Level 1) and Medium (Level 2) fields, stores jobs/results in PostgreSQL, and shows them in an Angular UI with JSON/CSV export.

**Project path:** `D:\Web Scrappping Tool\Web-Scrapping-Tool`

## Implemented features

### Minimal (core) / Level 1 — Basic
- Accept search query **or** seed URLs (seed URLs win when both are provided)
- Validate HTTP(S) URL format and normalize hosts
- Attempt page fetch with timeouts; return clear unreachable/failed statuses
- Extract per company: **name**, **website URL**, **emails**, **phones** (when present)
- Persist scrape jobs + company rows in Postgres
- Export structured **JSON** and **CSV**
- API error payloads and server logs for network / missing-data cases

### Level 2 — Medium
When present on the same page HTML:
- Social profiles (LinkedIn, Twitter/X, Facebook, Instagram, YouTube, GitHub)
- Address / location
- Short description / tagline
- Year founded and coarse status (Active / hiring / acquired / closed heuristics)
- Products / services
- Industry / sector hints

### Intentionally deferred (Level 3+)
- LinkedIn / Clearbit (or other paid) enrichment APIs
- Advanced competitor / market positioning beyond page text
- Schema columns `enrichment_json` and `competitor_notes` exist as extension points only

## Stack

| Layer | Choice |
| --- | --- |
| Backend | Java 11 language level, Spring Boot 2.7, Maven, Jsoup |
| DB | PostgreSQL 16 + Flyway |
| Frontend | Angular 18 (standalone) |
| Optional | Docker Compose for Postgres |

The machine may run a newer JDK (17/21). The backend is compiled with `--release 11`.

## Project layout

```
backend/     Spring Boot API + scrapers
frontend/    Angular UI
samples/     Example JSON/CSV export shapes
scripts/     Helper scripts
docker-compose.yml
```

## Setup and run

### 1) Database

```powershell
cd "D:\Web Scrappping Tool\Web-Scrapping-Tool"
docker compose up -d
```

Defaults in `backend/src/main/resources/application.yml`:

- JDBC: `jdbc:postgresql://localhost:5433/webscraping` (Compose maps container `5432` → host `5433` to avoid clashing with a local Windows Postgres)
- User / password: `webscraping` / `webscraping`

If Docker is unavailable, point those properties at any local Postgres database and create an empty DB named `webscraping`.

### 2) Backend

```powershell
cd "D:\Web Scrappping Tool\Web-Scrapping-Tool\backend"
mvn spring-boot:run
```

- Health: `http://localhost:8080/api/health`
- Create job: `POST http://localhost:8080/api/jobs`
- List jobs: `GET http://localhost:8080/api/jobs`
- Job detail: `GET http://localhost:8080/api/jobs/{id}`
- Export: `GET /api/jobs/{id}/export.json` and `/export.csv`

Example create body:

```json
{
  "seedUrls": ["https://example.com"]
}
```

or

```json
{
  "searchQuery": "example.com"
}
```

### 3) Frontend

```powershell
cd "D:\Web Scrappping Tool\Web-Scrapping-Tool\frontend"
npm install
npm start
```

Open `http://localhost:4200`. The UI polls job status and links to JSON/CSV exports.

Helper: `scripts/dev-up.ps1` starts Postgres and prints the same commands.

## Tests

Backend unit tests (URL validation + extractors):

```powershell
cd "D:\Web Scrappping Tool\Web-Scrapping-Tool\backend"
mvn test
```

## Design decisions / assumptions

1. **No paid enrichment** — extraction is HTML-only via Jsoup with polite timeouts and a demo user-agent.
2. **Search resolution is best-effort** — queries try DuckDuckGo HTML results, then a simple `www.{slug}.com` guess. Prefer seed URLs for reliable demos.
3. **Async jobs** — `POST /api/jobs` returns immediately (`PENDING`/`RUNNING`); workers scrape in a small thread pool.
4. **Partial success is first-class** — pages can be reachable while contact/medium fields are missing (`PARTIAL` / clear error text).
5. **Level 3 ready** — `ExtractionLevel.ADVANCED`, `enrichment_json`, and `competitor_notes` are reserved without blocking this pass.
6. **Local defaults** — Compose credentials are intentionally simple for assignment demos; change them before any shared deployment.

## Sample output

See:

- `samples/sample-job-result.json`
- `samples/sample-job-result.csv`

## Git

Feature work lives on branch `cursor/web-scraping-tool-6b22` as a sequence of conventional commits. Commits were left **local** (not pushed) so you can review and push step by step.
