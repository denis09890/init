# ADR 0012: JSON-LD from job pages linked by a listing page

- **Status:** Accepted
- **Date:** 2026-11-30

## Context

By the end of Milestone 3 the catalog had 24 companies, all on a public job-board API. A third lookup
round read the careers pages of 33 large employers in Romania. None uses a supported ATS: they use SAP
SuccessFactors, Workday, Avature, Radancy, Oracle, Phenom, softgarden or their own sites, and several
answered 403 or 404 to a plain request. As ADR 0006 notes, none of these products offers a documented
public API for third parties.

Some of these sites do publish schema.org `JobPosting` structured data, so that search engines can show
their jobs. The existing JSON-LD connector reads it from one page, but these sites have one page per
job and a listing page that links to them. Three sites were checked on 2026-11-30 with the `InitBot`
User-Agent:

| Site | Structured data on a job page | robots.txt | Terms | Outcome |
|---|---|---|---|---|
| ING (careers.ing.com, Radancy) | JSON-LD `JobPosting`: identifier, title, date, employment type, address with `addressCountry`, description | Disallows only `/search-jobs/` | No clause on automated access found | Added |
| BCR (erstegroup-careers.com, SuccessFactors) | Microdata only, no JSON-LD | Allows job pages | The legal notice forbids reproducing or publishing the content in any form | Not added |
| Deloitte (apply.deloittece.com, Avature) | None | Allows job pages | Not checked | Not added |

The job URLs are not in ING's or Deloitte's sitemaps, but ING has a location page for Romania that
lists its jobs there, 15 per page, with a plain page number at the end of the URL.

## Decision

Add a `JSON_LD_LISTING` source type and `JsonLdListingConnector`:

- The identifier is `<listing URL>|<job path prefix>`. A `{page}` placeholder in the URL is replaced by
  1, 2, 3 ... until a page adds no new job link, a page answers 404 or 410, or 20 pages were read.
  Without the placeholder only that page is read.
- Only links on the listing's own host whose path starts with the prefix are followed, without their
  query string or fragment, and each at most once; at most 300 job pages per run.
- `robots.txt` is read once per run and checked for every listing and job page before it is fetched.
  If the first listing page is disallowed, the run fails.
- Each job page goes through the JSON-LD connector's parser, so the raw payload and the normalization are
  the same as for a single JSON-LD page.
- A job page that answers 404 or 410 was closed between the listing and the visit and is skipped. Any
  other failure fails the whole run, so a partial fetch can never close postings that are still
  published.
- All requests go through the shared HTTP client: the `InitBot` User-Agent, at most two requests at a
  time per host with 200 ms between them, retries with backoff.

A site is added to the catalog only when its job pages carry `JobPosting` JSON-LD, `robots.txt` allows
the listing and job pages, and its terms do not forbid automated access or reproduction. The usual
public output applies: an excerpt of at most about 300 characters and a link to the original.

## Alternatives considered

- **Read the sitemap.** It is the cleanest discovery method where it works, but only BCR's sitemap
  lists its jobs, and BCR is excluded by its terms.
- **Use the JSON behind the career site's search page.** It is not documented for third parties and
  ING's `robots.txt` disallows the search pages, so ADR 0002 rules it out.
- **A connector per career-site product (Radancy, Avature, ...).** It needs no structured data, but it
  depends on each product's page layout and breaks when the layout changes. `JobPosting` is a published
  standard, and the sites keep it correct because search engines rely on it.

## Consequences

- ING (ING Hubs Romania and ING Bank Romania) joins the catalog with about 80 jobs in Romania. A run
  costs about 85 requests to careers.ing.com every six hours.
- Every job page is fetched on every run, because the listing page has no modification date. With the
  rate limit this takes well under a minute for ING; if larger sites are added, unchanged job pages
  could be skipped using the posting identifier.
- Adding another site with the same pattern is a catalog entry, not code. The lookup must still be done
  by hand: check `JobPosting` on a job page, `robots.txt` and the terms.
- If a site changes its listing URLs, the run fails or finds no links. Ingestion records this per
  source, and the postings already stored are kept.
