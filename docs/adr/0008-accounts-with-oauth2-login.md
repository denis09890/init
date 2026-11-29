# ADR 0008: Accounts through GitHub and Google sign-in

- **Status:** Accepted
- **Date:** 2026-11-29

## Context

Milestone 3 adds features that belong to a person: a profile (what they study, their skills, the cities
they would work in), a match score built on it, an application tracker and saved searches. That needs
accounts. Students and graduates are the users; recruiters looking at the project should be able to try
it in seconds.

## Decision

- **Sign-in with GitHub or Google** through Spring Security's OAuth2 login
  (`spring-boot-starter-security-oauth2-client`). Init stores **no passwords**: no hashing, no reset
  emails, no breach of credentials to fear. Google is asked only for the OpenID Connect basics (name and
  email), GitHub for the public profile.
- **One `users` row per person** (migration V8): the provider and its user id (GitHub's numeric id,
  Google's `sub`), a display name, the email when the provider shares it, and the profile. The row is
  created on the first request after sign-in.
- **Session in an HttpOnly cookie**, kept by the server. **CSRF protection** with Spring Security's
  single-page-application setup: the token arrives in the `XSRF-TOKEN` cookie and goes back in the
  `X-XSRF-TOKEN` header; every change without it is refused.
- **Everything public stays public.** Only `/api/me` and what is under it needs a session; an API answers
  401, never a login-page redirect.
- **Deleting the account** (`DELETE /api/me`) removes the row and ends the session. Nothing else about the
  user exists yet; later features store their data with the account and are deleted with it.
- **Credentials from the environment** (`GITHUB_CLIENT_ID`, `GITHUB_CLIENT_SECRET`, `GOOGLE_CLIENT_ID`,
  `GOOGLE_CLIENT_SECRET`). A provider without them is switched off, so CI, tests and a fresh clone run
  without any account at GitHub or Google.

## Consequences

- Users without a GitHub or Google account cannot sign in; for the target audience that is rare.
- The profile is personal data: it is minimal, editable and deletable, and the README says what is kept.
- The dev-only admin endpoints are excluded from CSRF so they can still be called from a terminal; they
  do not exist outside the `dev` profile.
- A second provider-independent login (email links, passkeys) can be added later behind the same
  `users` table, keyed by provider.
