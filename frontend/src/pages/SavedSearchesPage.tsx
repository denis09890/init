import { useState } from 'react'
import { Link } from 'react-router'
import { ApiError, sendJson } from '../api/client.ts'
import { ME_URL, savedSearchUrl, savedSearchViewedUrl, SEARCHES_URL } from '../api/endpoints.ts'
import type { Me, SavedSearch } from '../api/types.ts'
import { useJson } from '../api/useJson.ts'
import SignInPrompt from '../components/SignInPrompt.tsx'
import { ErrorPanel, LoadingList } from '../components/StatusViews.tsx'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'

/** The signed-in user's saved searches, with their new postings and email alerts. */
export default function SavedSearchesPage() {
  useDocumentTitle('Saved searches | Init')
  const me = useJson<Me>(ME_URL)
  const searches = useJson<SavedSearch[]>(me.data ? SEARCHES_URL : null)
  const [error, setError] = useState<string | null>(null)

  if (me.error instanceof ApiError && me.error.status === 401) {
    return (
      <SignInPrompt
        title="Saved searches"
        text="Sign in to save your filters, see what is new since your last visit and get an email when new postings appear."
      />
    )
  }
  if (me.error) {
    return <ErrorPanel error={me.error} onRetry={me.retry} />
  }
  if (searches.error) {
    return <ErrorPanel error={searches.error} onRetry={searches.retry} />
  }

  const canEmail = me.data?.email != null

  async function toggleAlerts(search: SavedSearch) {
    setError(null)
    try {
      await sendJson('PUT', savedSearchUrl(search.id), {
        name: search.name,
        query: search.query,
        emailAlerts: !search.emailAlerts,
      })
      searches.retry()
    } catch (failure) {
      setError(failure instanceof ApiError && failure.detail ? failure.detail : 'The change could not be saved.')
    }
  }

  async function remove(search: SavedSearch) {
    if (!window.confirm(`Delete the saved search "${search.name}"?`)) {
      return
    }
    setError(null)
    try {
      await sendJson('DELETE', savedSearchUrl(search.id))
      searches.retry()
    } catch {
      setError('The search could not be deleted.')
    }
  }

  function markViewed(search: SavedSearch) {
    // the page changes right away; the count is only a convenience, so a failure is ignored
    void sendJson('POST', savedSearchViewedUrl(search.id)).catch(() => undefined)
  }

  return (
    <section className="mx-auto max-w-3xl" aria-busy={searches.loading}>
      <h1 className="text-2xl font-bold tracking-tight">Saved searches</h1>
      <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
        Save a search from the postings page with &ldquo;Save this search&rdquo;. New postings are counted since you
        last opened the search; with email alerts on you get at most one email a day.
      </p>
      {!canEmail && me.data && (
        <p className="mt-3 text-sm text-slate-500 dark:text-slate-400">
          Your account shares no email address, so email alerts are not available. Sign in with Google, or make your
          GitHub email public and sign in again.
        </p>
      )}
      {error && (
        <p role="alert" className="mt-3 text-sm text-red-700 dark:text-red-400">
          {error}
        </p>
      )}

      <div className="mt-6">
        {!searches.data ? (
          <LoadingList />
        ) : searches.data.length === 0 ? (
          <div className="card p-8 text-center text-sm text-slate-600 dark:text-slate-300">
            No saved searches yet.{' '}
            <Link to="/" className="text-indigo-600 hover:underline dark:text-indigo-400">
              Choose some filters
            </Link>{' '}
            and save them.
          </div>
        ) : (
          <ul className="space-y-3">
            {searches.data.map((search) => (
              <li key={search.id} className="card flex flex-wrap items-center justify-between gap-3 p-4">
                <div className="min-w-0">
                  <Link
                    to={search.query ? `/?${search.query}` : '/'}
                    onClick={() => markViewed(search)}
                    className="font-medium hover:text-indigo-600 hover:underline dark:hover:text-indigo-400"
                  >
                    {search.name}
                  </Link>
                  {search.newPostings > 0 && (
                    <span className="ml-2 rounded-full bg-emerald-100 px-2 py-0.5 text-xs font-semibold text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300">
                      {search.newPostings} new
                    </span>
                  )}
                </div>
                <div className="flex items-center gap-4 text-sm">
                  <label className="flex items-center gap-2">
                    <input
                      type="checkbox"
                      checked={search.emailAlerts}
                      disabled={!canEmail && !search.emailAlerts}
                      onChange={() => void toggleAlerts(search)}
                    />
                    Email alerts
                  </label>
                  <button
                    type="button"
                    className="text-slate-500 hover:text-red-700 hover:underline dark:text-slate-400"
                    onClick={() => void remove(search)}
                  >
                    Delete
                  </button>
                </div>
              </li>
            ))}
          </ul>
        )}
      </div>
    </section>
  )
}
