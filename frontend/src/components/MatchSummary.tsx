import type { MatchScore } from '../api/types.ts'
import { useI18n } from '../i18n/context.ts'
import { describeReason } from '../lib/matchReasons.ts'

interface MatchSummaryProps {
  match: MatchScore
  /** All reasons (posting page) or only the first two (cards). */
  detailed?: boolean
}

/** "78% match" and why, for a signed-in user, in the page's language; nothing without a score. */
export default function MatchSummary({ match, detailed = false }: MatchSummaryProps) {
  const { t, language } = useI18n()
  if (match.score === null) {
    return null
  }
  const tone =
    match.score >= 75
      ? 'bg-emerald-100 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300'
      : match.score >= 50
        ? 'bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300'
        : 'bg-slate-100 text-slate-700 dark:bg-slate-800 dark:text-slate-300'
  const reasons = (detailed ? match.reasons : match.reasons.slice(0, 2)).map((reason) =>
    describeReason(language, reason),
  )
  return (
    <div className="flex flex-wrap items-baseline gap-x-2 gap-y-1 text-sm">
      <span className={`rounded-full px-2.5 py-0.5 font-semibold ${tone}`}>
        {t('match.percent', { score: match.score })}
      </span>
      {reasons.length > 0 && <span className="text-slate-600 dark:text-slate-300">{reasons.join(' · ')}</span>}
    </div>
  )
}
