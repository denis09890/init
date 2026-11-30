import { Link } from 'react-router'
import type { ApplicationStatus, MatchScore, Posting } from '../api/types.ts'
import { useI18n } from '../i18n/context.ts'
import { formatLocations, postedLabel } from '../lib/format.ts'
import MatchSummary from './MatchSummary.tsx'
import PostingBadges from './PostingBadges.tsx'

interface PostingCardProps {
  posting: Posting
  /** The page to go back to from the detail view, so the filters are not lost. */
  from: string
  /** Shown to signed-in users. */
  match?: MatchScore
  /** Where the signed-in user's application stands, when they track this posting. */
  status?: ApplicationStatus
}

export default function PostingCard({ posting, from, match, status }: PostingCardProps) {
  const { t, language } = useI18n()
  return (
    <article className="card p-4 transition-colors hover:border-indigo-300 dark:hover:border-indigo-700">
      <div className="flex flex-wrap items-start justify-between gap-x-4 gap-y-1">
        <h2 className="text-lg leading-snug font-semibold">
          <Link
            to={`/postings/${posting.id}`}
            state={{ from }}
            className="hover:text-indigo-600 hover:underline dark:hover:text-indigo-400"
          >
            {posting.title}
          </Link>
        </h2>
        <p className="flex items-center gap-2 text-sm text-slate-500 dark:text-slate-400">
          {status && (
            <span className="rounded-full bg-indigo-100 px-2 py-0.5 text-xs font-medium text-indigo-800 dark:bg-indigo-950 dark:text-indigo-300">
              {t(`status.${status}`)}
            </span>
          )}
          {postedLabel(posting, language)}
        </p>
      </div>

      <p className="mt-1 text-sm text-slate-600 dark:text-slate-300">
        {posting.company.name} · {formatLocations(posting.locations, language)}
      </p>

      <div className="mt-3">
        <PostingBadges posting={posting} />
      </div>

      {match && (
        <div className="mt-3">
          <MatchSummary match={match} />
        </div>
      )}

      {posting.snippet && (
        <p className="mt-3 line-clamp-3 text-sm text-slate-600 dark:text-slate-300">{posting.snippet}</p>
      )}
    </article>
  )
}
