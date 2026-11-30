# Deployment

Init runs as **one container** and **one PostgreSQL database**. The [`Dockerfile`](../Dockerfile)
builds the frontend, puts it inside the Spring Boot jar as static files and starts the jar with the
`prod` profile, so the API and the web pages share one origin: no CORS, no second service.

## What the container needs

| Variable | Purpose |
|---|---|
| `SPRING_DATASOURCE_URL` | Full JDBC URL of the database, e.g. `jdbc:postgresql://host:5432/init?sslmode=require` (managed databases usually require TLS). Alternatively `DB_HOST`, `DB_PORT` and `DB_NAME`. |
| `DB_USERNAME`, `DB_PASSWORD` | Database credentials. |
| `PORT` | Port to listen on; set by most platforms, 8080 otherwise. |
| `LLM_ENABLED`, `GROQ_API_KEY` | Optional LLM classifier ([ADR 0007](adr/0007-llm-classifier.md)); off when unset. |
| `GITHUB_CLIENT_ID`, `GITHUB_CLIENT_SECRET`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Sign-in ([ADR 0008](adr/0008-accounts-with-oauth2-login.md)); a provider without both values is switched off. Register the callback `https://<host>/login/oauth2/code/github` (and `/google`). |
| `ALERTS_ENABLED`, `BREVO_API_KEY`, `ALERTS_SENDER_EMAIL`, `PUBLIC_BASE_URL` | Optional email alerts for saved searches ([ADR 0010](adr/0010-email-alerts-through-an-outbox.md)). `ALERTS_ENABLED=true`, a Brevo API key, a sender address verified in Brevo, and the public URL the links in the emails point to (e.g. `https://init-yddc.onrender.com`). Off when unset. |

Secrets go into the platform's secret settings, never into the repository.

The `prod` profile ([`application-prod.yaml`](../backend/src/main/resources/application-prod.yaml))
listens on `PORT`, trusts the platform's HTTPS proxy headers, keeps the database pool at 5 connections
(free database plans allow few) and starts the first ingestion two minutes after boot, then every
6 hours. Flyway creates the schema on the first start. The admin endpoints exist only in the `dev`
profile, so the public instance has none.

## Try the production image locally

With the database from `docker-compose.yml` running and `.env` filled in, from the repository root:

```powershell
docker build -t init .
docker run --rm -p 8080:8080 --env-file .env -e DB_HOST=host.docker.internal init
```

Open http://localhost:8080: the same pages as with `npm run dev`, now served by Spring Boot.
`host.docker.internal` lets the container reach the database published on the host.

## The public instance

[init-yddc.onrender.com](https://init-yddc.onrender.com) runs on free plans:

- **Render** web service (512 MB, 0.1 CPU) built from the `Dockerfile` on every merge to `main`, in
  Frankfurt, with health check `/actuator/health`. It sleeps after 15 minutes without traffic and wakes
  up on the next request in about a minute.
- **Neon** PostgreSQL 18 in AWS Frankfurt (`eu-central-1`), permanent free plan, 1 GB. The service
  connects to the direct (not pooled) endpoint with `sslmode=require`, set through
  `SPRING_DATASOURCE_URL`, `DB_USERNAME` and `DB_PASSWORD` in Render's environment settings. The
  database also scales to zero when idle.

## On a hosting platform

Any platform that builds a Dockerfile from a GitHub repository works the same way:

1. Create a PostgreSQL database (managed, or one from the platform) and note its JDBC URL and
   credentials.
2. Create a web service from the repository, using the `Dockerfile` at the root.
3. Set the variables above; set the health check path to `/actuator/health`.
4. Deploy. The first ingestion fills the database a few minutes after the service starts.

CI builds the image on every pull request (`Docker image` job), so a broken Dockerfile is caught
before it reaches the platform.

## Things to know

- **Memory.** The JVM uses at most 75% of the container's memory (`-XX:MaxRAMPercentage=75`); 512 MB
  is enough for the current catalog.
- **Sleeping instances.** Free plans often stop an idle service. The scheduled ingestion and the email
  alerts then run only while the service is awake; data stays in the database, and alerts that became
  due while it slept go out a few minutes after it wakes up.
- **Caching.** The frontend's hashed files under `/assets/` are cached for a year (a new build gives them
  new names); pages and API answers are never cached, so a deploy shows on the next page load. A tab left
  open from before a deploy keeps the old version until it is reloaded.
- **Brevo API key.** Create it with restricted access (only "Transactional email: All") and without IP
  restrictions: free web services have no fixed outgoing IP. Brevo expires a key after 90 days without
  use; if no alert was sent in that time, generate a new one (the logs show `Sending email ... failed`
  with an authentication error).
- **Data stored.** Postings outside Romania from large boards are stored too (see "Duplicates" and the
  connector notes in [ARCHITECTURE.md](ARCHITECTURE.md)); a few thousand rows fit any free database plan.
