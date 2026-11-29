import { toSearchParams } from '../lib/filters.ts'
import type { SearchFilters } from '../lib/filters.ts'

export const COMPANIES_URL = '/api/companies'

export const ME_URL = '/api/me'

export const PROFILE_URL = '/api/me/profile'

export const SKILLS_URL = '/api/skills'

export const PROVIDERS_URL = '/api/auth/providers'

export const LOGOUT_URL = '/api/logout'

export const RECOMMENDATIONS_URL = '/api/me/recommendations'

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
