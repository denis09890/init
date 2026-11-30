import type { Posting } from '../api/types.ts'
import { locale, translate } from '../i18n/i18n.ts'
import type { UiLanguage } from '../i18n/i18n.ts'

const DAY_MS = 86_400_000

/** "3 days ago" / "acum 3 zile", "yesterday" / "ieri"; an empty string for an unreadable date. */
export function formatRelative(iso: string, language: UiLanguage, now: Date = new Date()): string {
  const milliseconds = new Date(iso).getTime() - now.getTime()
  if (Number.isNaN(milliseconds)) {
    return ''
  }
  const days = Math.round(milliseconds / DAY_MS)
  const formatter = new Intl.RelativeTimeFormat(language, { numeric: 'auto' })
  if (Math.abs(days) < 30) {
    return formatter.format(days, 'day')
  }
  const months = Math.round(days / 30.44)
  if (Math.abs(months) < 12) {
    return formatter.format(months, 'month')
  }
  return formatter.format(Math.round(days / 365.25), 'year')
}

/** "20 Nov 2026" / "20 nov. 2026". */
export function formatDate(iso: string, language: UiLanguage, timeZone?: string): string {
  const date = new Date(iso)
  if (Number.isNaN(date.getTime())) {
    return ''
  }
  return new Intl.DateTimeFormat(locale(language), { dateStyle: 'medium', timeZone }).format(date)
}

export function formatLocations(locations: readonly string[], language: UiLanguage): string {
  return locations.length === 0 ? translate(language, 'format.noLocation') : locations.join(' / ')
}

/** When the posting appeared: its own date if the source gave one, else when Init first saw it. */
export function postedLabel(posting: Pick<Posting, 'postedAt' | 'firstSeenAt'>, language: UiLanguage): string {
  return posting.postedAt
    ? translate(language, 'format.posted', { when: formatRelative(posting.postedAt, language) })
    : translate(language, 'format.added', { when: formatRelative(posting.firstSeenAt, language) })
}
