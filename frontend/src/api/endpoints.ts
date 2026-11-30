import { toSearchParams } from '../lib/filters.ts'
import type { SearchFilters } from '../lib/filters.ts'

export const COMPANIES_URL = '/api/companies'

export const ME_URL = '/api/me'

export const PROFILE_URL = '/api/me/profile'

export const SKILLS_URL = '/api/skills'

export const PROVIDERS_URL = '/api/auth/providers'

export const LOGOUT_URL = '/api/logout'

export const LANGUAGE_URL = '/api/me/language'

export const RECOMMENDATIONS_URL = '/api/me/recommendations'

export const APPLICATIONS_URL = '/api/me/applications'

export const SEARCHES_URL = '/api/me/searches'

export const HIRING_NOW_URL = '/api/companies/hiring-now'

export function applicationUrl(postingId: number): string {
  return `${APPLICATIONS_URL}/${postingId}`
}

export function savedSearchUrl(id: number): string {
  return `${SEARCHES_URL}/${id}`
}

/** Marks a saved search as opened, so its postings stop counting as new. */
export function savedSearchViewedUrl(id: number): string {
  return `${SEARCHES_URL}/${id}/viewed`
}

/** Scores for the given postings, for the signed-in user. */
export function matchesUrl(ids: number[]): string {
  return `/api/me/matches?ids=${ids.join(',')}`
}

/** Starts signing in with `github` or `google`; the server redirects to the provider. */
export function signInUrl(provider: string): string {
  return `/oauth2/authorization/${encodeURIComponent(provider)}`
}

export function postingsUrl(filters: SearchFilters): string {
  const query = toSearchParams(filters).toString()
  return query ? `/api/postings?${query}` : '/api/postings'
}

export function postingUrl(id: string): string {
  return `/api/postings/${encodeURIComponent(id)}`
}
