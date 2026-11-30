# ADR 0009: An explainable match score instead of a learned ranking

- **Status:** Accepted
- **Date:** 2026-11-29

## Context

With a profile ([ADR 0008](0008-accounts-with-oauth2-login.md)), a signed-in user should see which
postings fit them best. Init has no history of who applied where or who got hired, so there is nothing
to learn a ranking from. The users are students deciding whether a posting is worth their time: a number
they cannot check would not help them, a short reason would ("you have Java and SQL; missing Docker").

## Decision

- **A pure function** (`MatchScorer`) of the profile and the posting's public fields, out of 100, with
  one sentence per part that contributed:

  | Part | Points | Full points when |
  |---|---|---|
  | Skills | 50 | every skill the posting mentions is in the profile (the share of them otherwise) |
  | Place | 25 | the posting is remote, or in one of the preferred cities |
  | Stage | 15 | an internship or working-student role for a student; a junior or graduate role for a student from year 3 on |
  | Field | 10 | the posting's domain is one the field of study usually leads to |

- **Only what can be judged counts.** A part the profile says nothing about (no skills, no cities, no
  year, no recognised field) is left out, and so is the skills part of a posting that names no skills.
  The score is the share of the points of the parts that remain: with only skills filled in, "80%" means
  "you have 80% of the skills asked for". An empty profile gets **no score at all** and the page asks for
  a profile instead of showing a number. (The first version gave unknown parts half their points, which
  showed about 50% to users who had said nothing; it was changed on 2026-11-30.)
- **Skills use the extractor's vocabulary** on both sides (the profile form only offers those names), so
  matching is exact. Cities are compared by their distinctive words, ignoring case and diacritics
  (`Cluj-Napoca` matches `Cluj, Jucu`; `Bucharest` matches `București`). The field of study is free
  text, mapped to domains by English and Romanian keywords (`calculatoare` → software and data).
- **Only for the signed-in user, outside the public feed.** `GET /api/me/matches?ids=` scores the
  postings on screen (at most 100); `GET /api/me/recommendations?size=20` ranks the newest 1000 open
  early-career postings in Romania and returns the best ones with their scores. The `posting` module does
  not depend on accounts, and the public API answers exactly as before.
- **Computed on request, not stored.** It is a few comparisons per posting and changes whenever the
  profile or the posting changes, so a cache would only add invalidation.

- **Reasons are codes with values** (`SKILLS_HAVE ["Java", "SQL"]`), so the page can write them in
  English or Romanian ([ADR 0011](0011-two-languages-and-themes.md)).

## Consequences

- Every score can be explained and tested by hand; the weights are constants in one class.
- The weights are a judgement, not a measurement. If the application tracker later shows which postings
  users save and apply to, that data can check (or replace) them.
- Skills only count when the posting names them in the vocabulary's words; a posting describing a skill
  in other words scores as if it did not ask for it.
- Recommendations look at the newest 1000 eligible postings; with today's catalog that is all of them.
  A larger catalog would need the filtering done in SQL first.
