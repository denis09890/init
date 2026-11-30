# ADR 0011: Romanian and English without an i18n library, and a theme the visitor chooses

- **Status:** Accepted
- **Date:** 2026-11-30

## Context

Init's users are students in Romania, its other readers are recruiters who may not read Romanian. The
site was English only and followed the operating system's light or dark mode. Visitors should be able to
pick the language and the theme without an account, and everything they read (match reasons, alert
emails) should be in the language they picked.

## Decision

- **Two dictionaries in the frontend** (`src/i18n/messages.ts`), English and Romanian, with the Romanian
  one typed after the English one: a missing translation does not compile. A few functions on top of
  the platform's `Intl` API (`PluralRules`, `ListFormat`, `RelativeTimeFormat`, `DateTimeFormat`) handle
  placeholders, Romanian plurals ("1 anunț", "3 anunțuri", "20 de anunțuri"), lists ("Java și SQL"),
  relative dates ("acum 3 zile") and links inside sentences. No i18n library: two languages and about
  250 texts do not need one, and the whole mechanism is about a hundred lines with tests.
- **The first language comes from the browser** (Romanian when it prefers Romanian, otherwise English);
  the visitor's choice is kept in `localStorage`.
- **The backend sends codes, not sentences.** A match reason is `{ "code": "SKILLS_HAVE", "values":
  ["Java", "SQL"] }` and the page writes the sentence. Postings stay in the language the company wrote
  them in; only their labels (type, domain, workplace) are translated.
- **Emails follow the account's language.** `users.language` (migration V10) is updated when a signed-in
  user's site language differs from it (`PUT /api/me/language`); the alert email is written in it.
- **The theme is Light, Dark or System**, kept in `localStorage`. Tailwind's `dark:` variant follows a
  `dark` class on `<html>`; a small inline script in `index.html` sets it before the page is drawn, so a
  dark page does not flash white.
- **Visitors browse freely; saving asks for an account.** "Save to my applications" and "Save this
  search" are shown to everyone and open a sign-in dialog for a visitor. The page remembers where signing
  in started (`sessionStorage`, same-site paths only) and goes back there after GitHub or Google.

## Consequences

- A new text needs an entry in both dictionaries; the compiler and a test check that none is missing or
  empty.
- Error details written by the server (validation messages) stay in English.
- A third language would be a third dictionary; at that point a library with translation files and
  tooling for translators would be worth it.
