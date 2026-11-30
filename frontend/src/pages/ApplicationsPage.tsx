import { useState } from 'react'
import { Link } from 'react-router'
import { sendJson } from '../api/client.ts'
import { APPLICATIONS_URL, applicationUrl } from '../api/endpoints.ts'
import { APPLICATION_STATUSES } from '../api/types.ts'
import type { ApplicationStatus, TrackedApplication } from '../api/types.ts'
import { useJson } from '../api/useJson.ts'
import SignInPrompt from '../components/SignInPrompt.tsx'
import { ErrorPanel, LoadingList } from '../components/StatusViews.tsx'
import { useI18n } from '../i18n/context.ts'
import { formatRelative } from '../lib/format.ts'
import { groupByStatus } from '../lib/tracker.ts'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'
import { useSession } from '../session/context.ts'

/** The application tracker: every tracked posting, one column per stage. */
export default function ApplicationsPage() {
  const { t, rich, language } = useI18n()
  const { me, status, error: sessionError, refresh } = useSession()
  useDocumentTitle(`${t('applications.title')} | Init`)
  const applications = useJson<TrackedApplication[]>(me ? APPLICATIONS_URL : null)
  const [error, setError] = useState<string | null>(null)

  if (status === 'signedOut') {
    return <SignInPrompt title={t('applications.title')} text={t('applications.signIn')} />
  }
  if (status === 'error') {
    return <ErrorPanel error={sessionError ?? new Error()} onRetry={refresh} />
  }
  if (applications.error) {
    return <ErrorPanel error={applications.error} onRetry={applications.retry} />
  }

  async function move(application: TrackedApplication, next: ApplicationStatus) {
    setError(null)
    try {
      await sendJson('PUT', applicationUrl(application.posting.id), { status: next, note: application.note })
      applications.retry()
    } catch {
      setError(t('tracker.error'))
    }
  }

  async function remove(application: TrackedApplication) {
    setError(null)
    try {
      await sendJson('DELETE', applicationUrl(application.posting.id))
      applications.retry()
    } catch {
      setError(t('applications.removeError'))
    }
  }

  const groups = groupByStatus(applications.data ?? [])
  return (
    <section aria-busy={applications.loading}>
      <h1 className="text-2xl font-bold tracking-tight">{t('applications.title')}</h1>
      <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">{t('applications.intro')}</p>
      {error && (
        <p role="alert" className="mt-3 text-sm text-red-700 dark:text-red-400">
          {error}
        </p>
      )}

      {!applications.data ? (
        <div className="mt-6">
          <LoadingList />
        </div>
      ) : applications.data.length === 0 ? (
        <div className="card mt-6 p-8 text-center text-sm text-slate-600 dark:text-slate-300">
          {rich('applications.empty', {
            link: (
              <Link to="/" className="text-indigo-600 hover:underline dark:text-indigo-400">
                {t('applications.browse')}
              </Link>
            ),
          })}
        </div>
      ) : (
        <div className="mt-6 grid gap-4 md:grid-cols-2 lg:grid-cols-5">
          {APPLICATION_STATUSES.map((column) => (
            <section key={column} aria-labelledby={`column-${column}`} className="min-w-0">
              <h2 id={`column-${column}`} className="text-sm font-semibold text-slate-600 dark:text-slate-300">
                {t(`status.${column}`)} <span className="font-normal text-slate-400">({groups[column].length})</span>
              </h2>
              <ul className="mt-2 space-y-3">
                {groups[column].map((application) => (
                  <li key={application.posting.id} className="card p-3 text-sm">
                    <Link
                      to={`/postings/${application.posting.id}`}
                      state={{ from: '/applications' }}
                      className="font-medium hover:text-indigo-600 hover:underline dark:hover:text-indigo-400"
                    >
                      {application.posting.title}
                    </Link>
                    <p className="text-slate-500 dark:text-slate-400">{application.posting.company.name}</p>
                    {application.posting.status === 'CLOSED' && (
                      <p className="mt-1 text-xs text-amber-700 dark:text-amber-400">{t('applications.closed')}</p>
                    )}
                    {application.note && (
                      <p className="mt-1 line-clamp-3 text-slate-600 dark:text-slate-300">{application.note}</p>
                    )}
                    <p className="mt-1 text-xs text-slate-400">
                      {t('applications.updated', { when: formatRelative(application.updatedAt, language) })}
                    </p>
                    <div className="mt-2 flex items-center gap-2">
                      <label className="sr-only" htmlFor={`status-${application.posting.id}`}>
                        {t('tracker.status')}
                      </label>
                      <select
                        id={`status-${application.posting.id}`}
                        className="field py-1 text-xs"
                        value={application.status}
                        onChange={(event) => void move(application, event.target.value as ApplicationStatus)}
                      >
                        {APPLICATION_STATUSES.map((option) => (
                          <option key={option} value={option}>
                            {t(`status.${option}`)}
                          </option>
                        ))}
                      </select>
                      <button
                        type="button"
                        className="text-xs text-slate-500 hover:text-red-700 hover:underline dark:text-slate-400"
                        onClick={() => void remove(application)}
                      >
                        {t('tracker.remove')}
                      </button>
                    </div>
                  </li>
                ))}
              </ul>
            </section>
          ))}
        </div>
      )}
    </section>
  )
}
