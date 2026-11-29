import { toSearchParams } from './filters.ts'
import type { SearchFilters } from './filters.ts'
import { DOMAIN_LABELS, OPPORTUNITY_TYPE_LABELS, REMOTE_LABELS } from './labels.ts'

/** What a saved search stores: the filters' query string, always from the first page. */
export function savedSearchQuery(filters: SearchFilters): string {
  return toSearchParams({ ...filters, page: 0 }).toString()
}

/** A name suggested for saving the current filters, e.g. "java · Cluj · Internship". */
export function suggestSearchName(filters: SearchFilters): string {
  const parts = [
    filters.q,
    filters.city,
    filters.company,
    ...filters.types.map((type) => OPPORTUNITY_TYPE_LABELS[type]),
    ...filters.domains.map((domain) => DOMAIN_LABELS[domain]),
    filters.remote ? REMOTE_LABELS[filters.remote] : '',
  ].filter((part) => part !== '')
  const name = parts.length > 0 ? parts.join(' · ') : 'All postings'
  return name.length <= 100 ? name : `${name.slice(0, 99)}…`
}
