import { useState } from 'react'
import { Link } from 'react-router'
import { ApiError, sendJson } from '../api/client.ts'
import { APPLICATIONS_URL, applicationUrl, ME_URL } from '../api/endpoints.ts'
import { APPLICATION_STATUSES } from '../api/types.ts'
import type { ApplicationStatus, Me, TrackedApplication } from '../api/types.ts'
import { useJson } from '../api/useJson.ts'
import SignInPrompt from '../components/SignInPrompt.tsx'
import { ErrorPanel, LoadingList } from '../components/StatusViews.tsx'
import { formatRelative } from '../lib/format.ts'
import { APPLICATION_STATUS_LABELS } from '../lib/labels.ts'
import { groupByStatus } from '../lib/tracker.ts'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'

/** The application tracker: every tracked posting, one column per stage. */
export default function ApplicationsPage() {
  useDocumentTitle('My applications | Init')
  const me = useJson<Me>(ME_URL)
  const applications = useJson<TrackedApplication[]>(me.data ? APPLICATIONS_URL : null)
  const [error, setError] = useState<string | null>(null)

  if (me.error instanceof ApiError && me.error.status === 401) {
    return (
      <SignInPrompt title="My applications" text="Sign in to keep track of the postings you saved and applied to." />
    )
  }
  if (me.error) {
    return <ErrorPanel error={me.error} onRetry={me.retry} />
  }
  if (applications.error) {
    return <ErrorPanel error={applications.error} onRetry={applications.retry} />
  }

  async function move(application: TrackedApplication, status: ApplicationStatus) {
    setError(null)
    try {
      await sendJson('PUT', applicationUrl(application.posting.id), { status, note: application.note })
      applications.retry()
    } catch {
      setError('The change could not be saved.')
    }
  }

  async function remove(application: TrackedApplication) {
    setError(null)
    try {
      await sendJson('DELETE', applicationUrl(application.posting.id))
      applications.retry()
    } catch {
      setError('The posting could not be removed.')
    }
  }

  const groups = groupByStatus(applications.data ?? [])
  return (
    <section aria-busy={applications.loading}>
      <h1 className="text-2xl font-bold tracking-tight">My applications</h1>
      <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
        Postings you saved, and how far each application got. Only you can see this.
      </p>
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
          Nothing here yet. Open a posting and choose &ldquo;Save to my applications&rdquo;.{' '}
          <Link to="/" className="text-indigo-600 hover:underline dark:text-indigo-400">
            Browse postings
          </Link>
        </div>
      ) : (
        <div className="mt-6 grid gap-4 md:grid-cols-2 lg:grid-cols-5">
          {APPLICATION_STATUSES.map((status) => (
            <section key={status} aria-labelledby={`column-${status}`} className="min-w-0">
              <h2 id={`column-${status}`} className="text-sm font-semibold text-slate-600 dark:text-slate-300">
                {APPLICATION_STATUS_LABELS[status]}{' '}
                <span className="font-normal text-slate-400">({groups[status].length})</span>
              </h2>
              <ul className="mt-2 space-y-3">
                {groups[status].map((application) => (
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
                      <p className="mt-1 text-xs text-amber-700 dark:text-amber-400">No longer listed by the company</p>
                    )}
                    {application.note && (
                      <p className="mt-1 line-clamp-3 text-slate-600 dark:text-slate-300">{application.note}</p>
                    )}
                    <p className="mt-1 text-xs text-slate-400">Updated {formatRelative(application.updatedAt)}</p>
                    <div className="mt-2 flex items-center gap-2">
                      <label className="sr-only" htmlFor={`status-${application.posting.id}`}>
                        Status
                      </label>
                      <select
                        id={`status-${application.posting.id}`}
                        className="field py-1 text-xs"
                        value={application.status}
                        onChange={(event) => void move(application, event.target.value as ApplicationStatus)}
                      >
                        {APPLICATION_STATUSES.map((option) => (
                          <option key={option} value={option}>
                            {APPLICATION_STATUS_LABELS[option]}
                          </option>
                        ))}
                      </select>
                      <button
                        type="button"
                        className="text-xs text-slate-500 hover:text-red-700 hover:underline dark:text-slate-400"
                        onClick={() => void remove(application)}
                      >
                        Remove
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
