# Init

> **Init your career.** Internships, working-student roles, graduate programs and junior jobs in Romania,
> collected from the companies themselves and searchable in one place.

[![CI](https://github.com/denis09890/init/actions/workflows/ci.yml/badge.svg)](https://github.com/denis09890/init/actions/workflows/ci.yml)
![Milestones](https://img.shields.io/badge/milestones-1%E2%80%933%20complete-brightgreen)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

**Live: [init-yddc.onrender.com](https://init-yddc.onrender.com)**, in English and Romanian. It runs on a
free instance that sleeps after 15 minutes without visitors, so the first page can take about a minute.

| Postings feed | A posting, for a signed-in student |
|---|---|
| ![The feed with filters and the companies hiring now](docs/images/feed.png) | ![A posting with its match score and the application tracker](docs/images/posting.png) |
| **Application tracker** | **Profile and account menu** |
| ![Tracked postings in one column per stage](docs/images/applications.png) | ![The profile form and the account menu with theme and language](docs/images/profile.png) |

---

## Why

Early-career roles in Romania are spread over dozens of company career sites, and on general job boards
they drown among senior positions. Students often hear about an internship after it closed.

Init reads the companies' own public job boards every few hours, keeps the roles meant for students and
graduates with 0–2 years of experience, **in every field** (software, engineering, finance, marketing, HR,
legal and more), and tracks when each one opens and closes. Every posting links to the original: Init
shows a short preview, never the full text.

## What it does

**For students**

- One feed of early-career postings with full-text search (diacritics ignored: `practica` finds
  `Practică`) and filters for type, domain, company, city, workplace, language and pay
- "Hiring now": the companies with the most new early-career postings in the last two weeks
- Sign in with GitHub or Google, only when you want to save something; browsing needs no account
- A profile (field of study, year, skills, cities) and an **explained match score** on every posting:
  *"85% match · You have Java and SQL · Missing Docker · In Cluj-Napoca, one of your cities"*, plus a
  "For you" page with the best fits ([ADR 0009](docs/adr/0009-explainable-match-score.md))
- An **application tracker**: Saved → Applied → Interview → Offer (or Rejected), with private notes
- **Saved searches** with a "new since your last visit" count and optional **daily email alerts**
  ([ADR 0010](docs/adr/0010-email-alerts-through-an-outbox.md))
- English and Romanian (match reasons and emails included), light and dark themes
  ([ADR 0011](docs/adr/0011-two-languages-and-themes.md))

**Under the hood**

- Connectors for the public APIs of Greenhouse, Lever, SmartRecruiters and Ashby, Personio XML feeds and
  schema.org `JobPosting` data on career pages, including sites that link one page per job (with
  `robots.txt` checked for every page; [ADR 0012](docs/adr/0012-json-ld-listing-connector.md));
  25 verified companies
- Ingestion on virtual threads with per-host rate limiting and retries, raw payloads kept as JSONB, and
  NEW / UPDATED / CLOSED detection with a history of every run
- A rule-based classifier in English and Romanian (opportunity type, domain, seniority, location),
  **measured** on a hand-labelled sample of real postings: 100% precision, 95.8% recall
  ([evaluation](docs/EVALUATION.md)); an optional LLM pass was measured against it and kept off
  ([ADR 0007](docs/adr/0007-llm-classifier.md))
- Cross-source duplicate detection with `pg_trgm`, and skills extraction from a fixed vocabulary
- Email alerts through a **transactional outbox**: an alert is written in the same transaction that
  marks its postings as announced, then sent through Brevo's HTTP API with retries
- Security: OAuth2 login, no passwords stored, session cookie, CSRF protection for the single-page app,
  read-side SQL with bound parameters only ([ADR 0004](docs/adr/0004-read-api-with-plain-sql.md)),
  account deletion that removes everything
- Shipped as one Docker image (API and frontend together), deployed from `main` on every merge

## Architecture

A **modular monolith**: one Spring Boot application with feature modules that depend on each other in
one direction only ([ADR 0001](docs/adr/0001-modular-monolith.md)).

```mermaid
flowchart LR
    subgraph Sources["Public company sources"]
        ATS[Greenhouse · Lever ·<br/>SmartRecruiters · Ashby APIs]
        PE[Personio XML feeds]
        LD[Career pages<br/>schema.org JSON-LD]
    end

    subgraph Backend["Spring Boot application"]
        ING[ingestion<br/>scheduler · rate limits · retries]
        CLS[classification<br/>rules · skills · duplicates]
        API[posting · company<br/>public REST API]
        ACC[account · match · tracker · alert<br/>signed-in features]
    end

    DB[(PostgreSQL)]
    FE[React frontend<br/>EN / RO]
    OAUTH[GitHub · Google<br/>sign-in]
    MAIL[Brevo<br/>email API]

    ATS & PE & LD --> ING --> CLS --> DB
    DB --> API --> FE
    DB <--> ACC <--> FE
    OAUTH --> ACC
    ACC -- outbox --> MAIL
```

| Module | Responsibility |
|---|---|
| `source` | One connector per source type; fetches public data, no persistence |
| `ingestion` | Scheduling, parallel fetching, raw storage, normalisation, change detection, run history |
| `classification` | Early-career rules, skills extraction, the optional LLM pass; pure functions |
| `posting`, `company` | Postings, search and the public API; the company catalog (`companies.yml`) |
| `account` | GitHub and Google sign-in, profiles, CSRF and session rules |
| `match`, `tracker`, `alert` | Match score, application tracker, saved searches, email outbox |

More in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), including the data model and every endpoint.

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4 (Spring 7, Spring Security OAuth2 client), Maven wrapper |
| Data | PostgreSQL 18, Flyway (10 migrations), Spring Data JPA for writes, `JdbcClient` for reads |
| Integration | Spring `RestClient` on the JDK HTTP client, virtual threads, jsoup, the JDK XML parser |
| Frontend | React 19, TypeScript 6, Vite 8, React Router, Tailwind CSS 4; no UI or i18n library |
| Testing | JUnit, AssertJ, Mockito, Testcontainers, MockMvc; `node --test` for the frontend |
| Delivery | Docker, GitHub Actions, Render (application) and Neon (database), both in Frankfurt |

## Engineering practices

- **Tests:** 400+ backend tests (unit, and integration tests on a real PostgreSQL in Testcontainers) and
  50+ frontend tests; the classifier has a labelled evaluation set with accuracy floors, so a rule change
  cannot make it silently worse.
- **CI:** every pull request builds and tests the backend, lints, tests and builds the frontend, and builds
  the production image; `main` only accepts pull requests that pass.
- **Decisions are written down** as [architecture decision records](docs/adr/) (11 so far), including the
  ones that were measured and rejected.
- **Data ethics:** only sources meant for public consumption, no scraping of job boards, short excerpts
  only, no personal data of recruiters ([ADR 0002](docs/adr/0002-data-sources-and-legal-stance.md)).

## Running it locally

**Prerequisites:** JDK 21 or newer, Node.js 24 (22.18+ also works), Docker Desktop.

```powershell
# 1. Configuration (fill in what you need; everything optional is off by default)
Copy-Item .env.example .env

# 2. Database
docker compose up -d

# 3. Backend on http://localhost:8080 (the first ingestion starts 10 seconds after startup)
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"

# 4. Frontend on http://localhost:5173, in a second terminal (it proxies /api to the backend)
cd frontend
npm install
npm run dev
```

On macOS or Linux use `cp` and `./mvnw`. If a PostgreSQL installed on your machine already uses port
5432, set `DB_PORT=5433` in `.env`.

### Optional features

| Feature | Variables (in `.env`) | Without them |
|---|---|---|
| Sign-in | `GITHUB_CLIENT_ID`, `GITHUB_CLIENT_SECRET`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | that provider's button is hidden |
| Email alerts | `ALERTS_ENABLED`, `BREVO_API_KEY`, `ALERTS_SENDER_EMAIL`, `PUBLIC_BASE_URL` | alerts are queued, not sent |
| LLM classifier | `LLM_ENABLED`, `GROQ_API_KEY` | the rules alone classify |

How to register the OAuth apps and run the production image is in [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md).

### Trying the API

```powershell
curl.exe -s "http://localhost:8080/api/postings?size=5"
curl.exe -s "http://localhost:8080/api/postings?q=student&city=timisoara"
curl.exe -s "http://localhost:8080/api/companies/hiring-now"
```

The numbers change with what the companies publish. All parameters are listed in
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md#rest-api-milestone-1).

## Running the tests

```powershell
cd backend;  .\mvnw.cmd verify                       # Docker must be running (Testcontainers)
cd frontend; npm run lint; npm test; npm run build
```

## Project layout

```
backend/    Spring Boot application: src/main/java/dev/init/<module>, Flyway migrations, companies.yml
frontend/   React app: api/ (client), i18n/ (EN and RO), lib/ (pure, tested logic), components/, pages/
scripts/    Looking up a company's public job board before it joins the catalog
docs/       Architecture, roadmap, evaluation, deployment, decision records, screenshots
Dockerfile  One image with the API and the built frontend
```

## Roadmap

| Milestone | Scope | Status |
|---|---|---|
| 1. Foundation | Ingestion pipeline, connectors, rule-based classifier, search API, web UI, CI | Complete |
| 2. Intelligence | More companies and connectors, evaluation set, deduplication, skills, LLM classifier, public deployment | Complete |
| 3. Users | Accounts, match score, application tracker, saved searches and email alerts, two languages | Complete |
| 4. Growth | Public market insights, company pages, Telegram alerts, manual submissions, more sources | Planned |

Details in [docs/ROADMAP.md](docs/ROADMAP.md).

## Data sources and legal stance

Init uses only sources that are **meant to be read publicly**: the job-board APIs that companies'
applicant tracking systems publish, and the `JobPosting` data companies embed in their own career pages.
It does not scrape LinkedIn, eJobs, BestJobs or any site whose terms forbid automated access, it respects
`robots.txt` and identifies itself as `InitBot`, and it shows only an excerpt of at most about 300
characters with a link to the original. A company that wants a posting removed can
[open an issue](https://github.com/denis09890/init/issues).

## Privacy and terms

Browsing needs no account. Init stores no passwords; for a signed-in user it keeps the provider's user id,
the name and email the provider shares, the profile, tracked postings, saved searches and the language for
emails, and "Delete my account" removes all of it. The full texts are on the site:
[privacy policy](https://init-yddc.onrender.com/privacy) and
[terms of use](https://init-yddc.onrender.com/terms).

## License

[MIT](LICENSE). Company names and posting texts belong to their owners.

## Documentation

- [Architecture](docs/ARCHITECTURE.md): modules, data model, REST API, configuration
- [Roadmap](docs/ROADMAP.md)
- [Classifier evaluation](docs/EVALUATION.md)
- [Deployment](docs/DEPLOYMENT.md)
- [Architecture decision records](docs/adr/)
