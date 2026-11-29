# ADR 0010: Email alerts through a transactional outbox and Brevo's HTTP API

- **Status:** Accepted
- **Date:** 2026-11-29

## Context

A signed-in user can save a search (the feed's filters, as the same query string the page URL holds,
[ADR 0005](0005-frontend-url-as-state.md)). The useful part of a saved search is hearing about new
postings without coming back every day, so saved searches can send an email alert.

Constraints:

- The public instance runs on Render's free plan, which blocks outgoing SMTP. Email has to go through an
  HTTP API.
- The instance sleeps when idle and starts again on the next visit, so a "once a day at 8:00" timer cannot
  be trusted.
- A posting should be announced once: never twice, and not lost when the email provider is down.

## Decision

- **Brevo's transactional email API** (`POST https://api.brevo.com/v3/smtp/email`, `api-key` header,
  answered with 201 and a `messageId`). It allows sending from a verified sender address without owning a
  domain, and its free plan covers a small project. The key and the sender come from the environment
  (`BREVO_API_KEY`, `ALERTS_SENDER_EMAIL`); without them, or with `ALERTS_ENABLED` unset, nothing is sent
  and the rest of the application works as before.
- **Transactional outbox** (`email_outbox`, migration V9). The digest finds, per user, the postings that
  are new for each saved search with alerts since that search's `last_alerted_at`, writes **one email per
  user** into the outbox and advances `last_alerted_at`, all in one transaction. A separate pass sends
  what the outbox holds and marks each email sent or failed on its own; a failed email is retried on the
  next pass, up to 5 attempts. Sent emails are deleted after 30 days.
- **Due, not timed.** One job runs every 5 minutes while the instance is awake: it queues the searches
  whose last alert is at least 24 hours old, then sends the outbox. A restart therefore neither skips a day
  nor sends twice. Switching alerts on starts the clock: the first email comes a day later.
- **"New" means first seen by Init** (`postings.first_seen_at`), not the date the company printed, so a
  posting that appears with an old date is still announced once.
- **The email links to Init's posting page**, not to the company, so the snippet rules hold
  ([data rules](../../README.md#data-sources-and-legal-stance)) and the user sees the match score and the
  tracker. It lists at most 30 postings and links to the saved searches page, where alerts are switched off.
  Every value in it is HTML-escaped.
- **Alerts need an email address.** Google always shares one; GitHub only when the user made it public.
  The API refuses alerts for an account without one and the page says why.

## Consequences

- Emails are delayed by up to five minutes after they are due, and by however long the free instance
  sleeps; an always-on instance (or a keep-awake ping) makes them punctual.
- Sending holds a database transaction during the HTTP calls of one pass (at most 50 emails). That is fine
  at this size; a larger volume would mark emails as "sending" first and call the provider outside the
  transaction.
- The provider is one class (`BrevoEmailSender`); another HTTP email API replaces it without touching the
  digest or the outbox.
- With a free sender address (for example a Gmail one) some providers put the emails in spam; a sending
  domain with SPF and DKIM records fixes that when the project has one.
