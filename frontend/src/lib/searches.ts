import { translate } from '../i18n/i18n.ts'
import type { UiLanguage } from '../i18n/i18n.ts'
import { toSearchParams } from './filters.ts'
import type { SearchFilters } from './filters.ts'

/** What a saved search stores: the filters' query string, always from the first page. */
export function savedSearchQuery(filters: SearchFilters): string {
  return toSearchParams({ ...filters, page: 0 }).toString()
}

/** A name suggested for saving the current filters, e.g. "java · Cluj · Internship". */
export function suggestSearchName(filters: SearchFilters, language: UiLanguage): string {
  const parts = [
    filters.q,
    filters.city,
    filters.company,
    ...filters.types.map((type) => translate(language, `type.${type}`)),
    ...filters.domains.map((domain) => translate(language, `domain.${domain}`)),
    filters.remote ? translate(language, `remote.${filters.remote}`) : '',
  ].filter((part) => part !== '')
  const name = parts.length > 0 ? parts.join(' · ') : translate(language, 'saveSearch.allPostings')
  return name.length <= 100 ? name : `${name.slice(0, 99)}…`
}
