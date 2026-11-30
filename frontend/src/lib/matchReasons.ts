import type { MatchReason } from '../api/types.ts'
import { formatList, translate, translatePlural } from '../i18n/i18n.ts'
import type { UiLanguage } from '../i18n/i18n.ts'

/** A match reason as a sentence: `SKILLS_HAVE ["Java", "SQL"]` is "You have Java and SQL" / "Ai Java și SQL". */
export function describeReason(language: UiLanguage, reason: MatchReason): string {
  const [first = ''] = reason.values
  switch (reason.code) {
    case 'SKILLS_HAVE':
      return translate(language, 'match.SKILLS_HAVE', { items: formatList(language, reason.values) })
    case 'SKILLS_MISSING':
      return translatePlural(language, 'match.SKILLS_MISSING', reason.values.length, {
        items: formatList(language, reason.values),
      })
    case 'IN_YOUR_CITY':
      return translate(language, 'match.IN_YOUR_CITY', { place: first })
    case 'FOR_STUDENTS':
      return translate(language, 'match.FOR_STUDENTS', { year: first })
    case 'FITS_FIELD':
      return translate(language, 'match.FITS_FIELD', { field: first })
    default:
      return translate(language, `match.${reason.code}`)
  }
}
