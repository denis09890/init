import { useEffect } from 'react'
import type { ReactNode } from 'react'
import { Link, useLocation, useParams } from 'react-router'
import { ApiError } from '../api/client.ts'
import { APPLICATIONS_URL, matchesUrl, postingUrl } from '../api/endpoints.ts'
import type { MatchScore, Posting, TrackedApplication } from '../api/types.ts'
import { useJson } from '../api/useJson.ts'
import MatchSummary from '../components/MatchSummary.tsx'
import PostingBadges from '../components/PostingBadges.tsx'
import { ErrorPanel, LoadingDetail } from '../components/StatusViews.tsx'
import TrackerPanel from '../components/TrackerPanel.tsx'
import { useI18n } from '../i18n/context.ts'
import { formatDate, formatLocations } from '../lib/format.ts'
import { safeExternalUrl } from '../lib/url.ts'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'
import { useSession } from '../session/context.ts'
import NotFoundPage from './NotFoundPage.tsx'

export default function PostingPage() {
  const { t, rich, language } = useI18n()
  const { me, status } = useSession()
  const { id = '' } = useParams()
  const location = useLocation()
  const from = backTarget(location.state)
  const resource = useJson<Posting>(postingUrl(id))
  // while another posting is loading, data may still be the previous one
  const posting = resource.data !== null && String(resource.data.id) === id ? resource.data : null
  const matches = useJson<MatchScore[]>(me && posting ? matchesUrl([posting.id]) : null)
  const match = matches.data?.find((candidate) => candidate.postingId === posting?.id)
  const tracked = useJson<TrackedApplication[]>(me ? APPLICATIONS_URL : null)
  const application = tracked.data?.find((candidate) => candidate.posting.id === posting?.id)
  // a visitor sees the tracker too (it asks them to sign in); a user once their list has loaded
  const showTracker = status === 'signedOut' || (me !== null && tracked.data !== null)

  useDocumentTitle(posting ? `${posting.title} · ${posting.company.name} | Init` : t('app.title'))
  useEffect(() => {
    window.scrollTo({ top: 0 })
  }, [id])

  if (resource.error) {
    const error = resource.error
    if (error instanceof ApiError && (error.status === 404 || error.status === 400)) {
      return <NotFoundPage title={t('posting.notFoundTitle')} message={t('posting.notFoundText')} />
    }
    return <ErrorPanel error={error} onRetry={resource.retry} />
  }
  if (!posting) {
    return <LoadingDetail />
  }

  const original = safeExternalUrl(posting.url)
  return (
    <article className="mx-auto max-w-3xl">
      <Link to={from} className="text-sm text-indigo-600 hover:underline dark:text-indigo-400">
        {t('posting.back')}
      </Link>

      {posting.status === 'CLOSED' && (
        <p
          role="status"
          className="mt-4 rounded-lg border border-amber-200 bg-amber-50 px-4 py-3 text-sm text-amber-900 dark:border-amber-900 dark:bg-amber-950 dark:text-amber-200"
        >
          {posting.closedAt
            ? t('posting.closedOn', { date: formatDate(posting.closedAt, language) })
            : t('posting.closed')}
        </p>
      )}

      <h1 className="mt-4 text-3xl font-bold tracking-tight">{posting.title}</h1>
      <p className="mt-2 text-slate-600 dark:text-slate-300">
        <Link
          to={`/?company=${encodeURIComponent(posting.company.slug)}`}
          className="font-medium hover:text-indigo-600 hover:underline dark:hover:text-indigo-400"
        >
          {posting.company.name}
        </Link>
      </p>

      <div className="mt-4">
        <PostingBadges posting={posting} />
      </div>

      {match && match.score !== null && (
        <section className="card mt-6 p-4" aria-labelledby="match-heading">
          <h2 id="match-heading" className="text-sm font-medium text-slate-500 dark:text-slate-400">
            {t('match.heading')}
          </h2>
          <div className="mt-2">
            <MatchSummary match={match} detailed />
          </div>
          <p className="mt-2 text-xs text-slate-500 dark:text-slate-400">
            {rich('match.note', {
              profile: (
                <Link to="/profile" className="underline">
                  {t('match.noteProfile')}
                </Link>
              ),
            })}
          </p>
        </section>
      )}

      {showTracker && <TrackerPanel postingId={posting.id} application={application} onChange={tracked.retry} />}

      <dl className="card mt-6 grid gap-4 p-4 sm:grid-cols-2">
        <Detail label={t('posting.location')}>{formatLocations(posting.locations, language)}</Detail>
        <Detail label={t('posting.workplace')}>{t(`remote.${posting.remoteType}`)}</Detail>
        <Detail label={t('posting.posted')}>
          {posting.postedAt ? formatDate(posting.postedAt, language) : t('posting.notStated')}
        </Detail>
        <Detail label={t('posting.firstSeen')}>{formatDate(posting.firstSeenAt, language)}</Detail>
      </dl>

      {posting.skills.length > 0 && (
        <section className="mt-6" aria-labelledby="skills-heading">
          <h2 id="skills-heading" className="text-sm font-medium text-slate-500 dark:text-slate-400">
            {t('posting.skills')}
          </h2>
          <ul className="mt-2 flex flex-wrap gap-2">
            {posting.skills.map((skill) => (
              <li key={skill} className="chip">
                {skill}
              </li>
            ))}
          </ul>
        </section>
      )}

      {posting.snippet && (
        <section className="mt-6">
          <h2 className="text-sm font-medium text-slate-500 dark:text-slate-400">{t('posting.preview')}</h2>
          <p className="mt-2 text-slate-700 dark:text-slate-200">{posting.snippet}</p>
        </section>
      )}

      <div className="mt-8">
        {original ? (
          <a href={original} target="_blank" rel="noopener noreferrer" className="btn-primary">
            {t('posting.apply')}
          </a>
        ) : (
          <p className="text-sm text-slate-500 dark:text-slate-400">{t('posting.noLink')}</p>
        )}
        <p className="mt-2 text-xs text-slate-500 dark:text-slate-400">{t('posting.leaving')}</p>
      </div>
    </article>
  )
}

interface DetailProps {
  label: string
  children: ReactNode
}

function Detail({ label, children }: DetailProps) {
  return (
    <div>
      <dt className="text-sm text-slate-500 dark:text-slate-400">{label}</dt>
      <dd className="mt-0.5 font-medium">{children}</dd>
    </div>
  )
}

/** Where "back" leads: the list with the filters the user came from, or the plain list. */
function backTarget(state: unknown): string {
  if (typeof state === 'object' && state !== null && 'from' in state) {
    const from = state.from
    if (typeof from === 'string' && from.startsWith('/')) {
      return from
    }
  }
  return '/'
}
