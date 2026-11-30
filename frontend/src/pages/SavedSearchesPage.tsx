import { useState } from 'react'
import { Link } from 'react-router'
import { ApiError, sendJson } from '../api/client.ts'
import { savedSearchUrl, savedSearchViewedUrl, SEARCHES_URL } from '../api/endpoints.ts'
import type { SavedSearch } from '../api/types.ts'
import { useJson } from '../api/useJson.ts'
import SignInPrompt from '../components/SignInPrompt.tsx'
import { ErrorPanel, LoadingList } from '../components/StatusViews.tsx'
import { useI18n } from '../i18n/context.ts'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'
import { useSession } from '../session/context.ts'

/** The signed-in user's saved searches, with their new postings and email alerts. */
export default function SavedSearchesPage() {
  const { t, tp, rich } = useI18n()
  const { me, status, error: sessionError, refresh } = useSession()
  useDocumentTitle(`${t('searches.title')} | Init`)
  const searches = useJson<SavedSearch[]>(me ? SEARCHES_URL : null)
  const [error, setError] = useState<string | null>(null)

  if (status === 'signedOut') {
    return <SignInPrompt title={t('searches.title')} text={t('searches.signIn')} />
  }
  if (status === 'error') {
    return <ErrorPanel error={sessionError ?? new Error()} onRetry={refresh} />
  }
  if (searches.error) {
    return <ErrorPanel error={searches.error} onRetry={searches.retry} />
  }

  const canEmail = me?.email != null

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
      setError(failure instanceof ApiError && failure.detail ? failure.detail : t('tracker.error'))
    }
  }

  async function remove(search: SavedSearch) {
    if (!window.confirm(t('searches.confirmDelete', { name: search.name }))) {
      return
    }
    setError(null)
    try {
      await sendJson('DELETE', savedSearchUrl(search.id))
      searches.retry()
    } catch {
      setError(t('searches.deleteError'))
    }
  }

  function markViewed(search: SavedSearch) {
    // the page changes right away; the count is only a convenience, so a failure is ignored
    void sendJson('POST', savedSearchViewedUrl(search.id)).catch(() => undefined)
  }

  return (
    <section className="mx-auto max-w-3xl" aria-busy={searches.loading}>
      <h1 className="text-2xl font-bold tracking-tight">{t('searches.title')}</h1>
      <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">{t('searches.intro')}</p>
      {!canEmail && me && <p className="mt-3 text-sm text-slate-500 dark:text-slate-400">{t('searches.noEmail')}</p>}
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
            {rich('searches.empty', {
              link: (
                <Link to="/" className="text-indigo-600 hover:underline dark:text-indigo-400">
                  {t('searches.emptyLink')}
                </Link>
              ),
            })}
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
                      {tp('common.newPostings', search.newPostings)}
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
                    {t('searches.alerts')}
                  </label>
                  <button
                    type="button"
                    className="text-slate-500 hover:text-red-700 hover:underline dark:text-slate-400"
                    onClick={() => void remove(search)}
                  >
                    {t('searches.delete')}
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
