# Roadmap

## Milestone 1 — Foundation and ingestion (complete)

- [x] 0. Scaffold: Spring Boot backend (Spring Initializr) and React + TypeScript frontend (Vite)
- [x] 1. Documentation skeleton: README, architecture, roadmap, ADRs
- [x] 2. Infrastructure: Docker Compose with PostgreSQL, Spring profiles (`dev`, `test`),
      environment-based configuration, `.env.example`, root `.gitignore`
- [x] 2b. GitHub Actions CI for backend and frontend (moved early so every pull request is checked)
- [x] 3. Flyway migrations and JPA mapping for the data model
- [x] 4. Company and source configuration from YAML, upserted at startup, with verified example companies
- [x] 5. Connectors with unit tests on recorded fixtures
  - [x] Connector contract and shared HTTP client
  - [x] Greenhouse
  - [x] Lever
  - [x] SmartRecruiters
  - [x] Generic schema.org JSON-LD (with `robots.txt` support)
- [x] 6. Rule-based classifier with English and Romanian test cases
- [x] 7. Ingestion pipeline with Testcontainers integration tests
  - [x] Raw storage, normalization, upsert, NEW / UPDATED / CLOSED detection
  - [x] Ingestion runs and per-source error isolation
  - [x] Parallel fetch on virtual threads, per-host rate limiting, retries with backoff
  - [x] Scheduler
- [x] 8. REST API: postings search and detail, companies, dev-only ingestion trigger, health
- [x] 9. Frontend: postings feed with filters and search, detail view
- [x] 10. CI hardening: branch protection on `main`, status badge in the README
- [x] 11. End-to-end check on a fresh clone, documentation pass

**Definition of done:** all tests pass locally and in CI; a fresh clone runs with the README
instructions; ingestion of the example companies works end to end and the postings appear in the
frontend.

## Milestone 2 — Intelligence (complete)

- [x] More companies: the catalog grew from 3 to 15 verified companies, with a lookup script
      (`scripts/check-ats-sources.ps1`); a second round of about 200 candidates
      (`scripts/ats-candidates-round2.txt`) added 9 more, 24 in all
- [x] Ashby and Personio connectors; Workable and Recruitee on hold
      ([ADR 0006](adr/0006-ashby-and-personio-connectors.md))
- [x] Manually labeled evaluation set and accuracy report for the rule-based classifier, then a
      measured improvement of the rules ([EVALUATION.md](EVALUATION.md))
- [x] Cross-source deduplication (same link, or title similarity with `pg_trgm` and a shared location)
- [x] Skills extraction (fixed vocabulary, shown on the posting page)
- [x] LLM-based classifier (Groq, strict structured output, caching by content hash, fallback to
      rules; [ADR 0007](adr/0007-llm-classifier.md)); off by default
- [x] Measure the LLM classifier against the same evaluation set: higher recall, lower precision and
      domain accuracy than the rules on excerpts, so it stays off ([EVALUATION.md](EVALUATION.md))
- [x] Production image: one container serving the API and the frontend, `prod` profile, built in CI
      ([DEPLOYMENT.md](DEPLOYMENT.md))
- [x] Public read-only deployment: [init-yddc.onrender.com](https://init-yddc.onrender.com) (Render web
      service from the Dockerfile, Neon PostgreSQL in Frankfurt)

## Milestone 3 — Users (complete)

- [x] Accounts and profiles: sign-in with GitHub or Google, profile with field of study, year, skills
      and preferred cities, account deletion ([ADR 0008](adr/0008-accounts-with-oauth2-login.md))
- [x] Match score with an explanation, a "For you" page with recommendations
      ([ADR 0009](adr/0009-explainable-match-score.md))
- [x] Saved searches with new-posting counts and daily email alerts (transactional outbox, Brevo HTTP
      API; [ADR 0010](adr/0010-email-alerts-through-an-outbox.md))
- [x] Application tracker (Saved → Applied → Interview → Offer, or Rejected) with private notes
- [x] "Hiring now" section (companies with the most early-career postings in the last 14 days)
- [x] Account menu with theme and language; the whole site in English and Romanian; sign-in asked only
      when saving ([ADR 0011](adr/0011-two-languages-and-themes.md))
- [x] Privacy policy and terms of use on the site, MIT license for the code
- [ ] ~~Deadline calendar~~: dropped, the job-board APIs Init reads almost never publish a deadline

## Milestone 4 — Growth

- [ ] Telegram bot for alerts
- [ ] Company pages with hiring history
- [ ] Public market insights (most requested skills per field and city, trends)
- [ ] Manual submissions with admin review
- [x] JSON-LD from the job pages a career site links from its listing pages, for employers without a
      job-board API; ING added ([ADR 0012](adr/0012-json-ld-listing-connector.md))
- [ ] More connectors where a documented public source exists (Workable and Recruitee are on hold,
      see ADR 0006)
- [ ] Source health monitoring and alerting
- [ ] Measure both classifiers on full descriptions instead of excerpts (local export, not committed)
