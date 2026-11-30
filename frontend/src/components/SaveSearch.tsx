import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router'
import { ApiError, sendJson } from '../api/client.ts'
import { SEARCHES_URL } from '../api/endpoints.ts'
import type { SavedSearch } from '../api/types.ts'
import { useI18n } from '../i18n/context.ts'
import type { SearchFilters } from '../lib/filters.ts'
import { savedSearchQuery, suggestSearchName } from '../lib/searches.ts'
import { useSession } from '../session/context.ts'
import SignInDialog from './SignInDialog.tsx'

interface SaveSearchProps {
  filters: SearchFilters
}

/** "Save this search", with an optional daily email; a visitor is asked to sign in first. */
export default function SaveSearch({ filters }: SaveSearchProps) {
  const query = savedSearchQuery(filters)
  // a new set of filters starts a new form
  return <SaveSearchForm key={query} filters={filters} />
}

function SaveSearchForm({ filters }: SaveSearchProps) {
  const { t, language } = useI18n()
  const { me } = useSession()
  const [open, setOpen] = useState(false)
  const [askSignIn, setAskSignIn] = useState(false)
  const [name, setName] = useState(() => suggestSearchName(filters, language))
  const [emailAlerts, setEmailAlerts] = useState(false)
  const [state, setState] = useState<'idle' | 'saving' | 'saved'>('idle')
  const [error, setError] = useState<string | null>(null)
  const canEmail = me?.email != null

  async function save(event: FormEvent) {
    event.preventDefault()
    setState('saving')
    setError(null)
    try {
      await sendJson<SavedSearch>('POST', SEARCHES_URL, { name: name.trim(), query: savedSearchQuery(filters), emailAlerts })
      setState('saved')
    } catch (failure) {
      setError(failure instanceof ApiError && failure.detail ? failure.detail : t('saveSearch.error'))
      setState('idle')
    }
  }

  if (state === 'saved') {
    return (
      <p role="status" className="text-sm text-slate-600 dark:text-slate-300">
        {t('saveSearch.saved')}{' '}
        <Link to="/searches" className="text-indigo-600 hover:underline dark:text-indigo-400">
          {t('saveSearch.seeAll')}
        </Link>
      </p>
    )
  }
  if (!open) {
    return (
      <>
        <button
          type="button"
          className="btn-secondary px-3 py-1 text-sm"
          onClick={() => (me ? setOpen(true) : setAskSignIn(true))}
        >
          {t('saveSearch.button')}
        </button>
        <SignInDialog open={askSignIn} onClose={() => setAskSignIn(false)} />
      </>
    )
  }
  return (
    <form className="card grid gap-3 p-4" onSubmit={(event) => void save(event)}>
      <label className="grid gap-1">
        <span className="text-sm font-medium">{t('saveSearch.name')}</span>
        <input className="field" value={name} maxLength={100} required onChange={(event) => setName(event.target.value)} />
      </label>
      <label className="flex items-center gap-2 text-sm">
        <input
          type="checkbox"
          checked={emailAlerts}
          disabled={!canEmail}
          onChange={(event) => setEmailAlerts(event.target.checked)}
        />
        {t('saveSearch.email')}
      </label>
      {!canEmail && <p className="text-xs text-slate-500 dark:text-slate-400">{t('saveSearch.noEmail')}</p>}
      <div className="flex items-center gap-3">
        <button type="submit" className="btn-primary" disabled={state === 'saving' || name.trim() === ''}>
          {state === 'saving' ? t('common.saving') : t('saveSearch.save')}
        </button>
        <button type="button" className="btn-secondary" onClick={() => setOpen(false)}>
          {t('common.cancel')}
        </button>
      </div>
      {error && (
        <p role="alert" className="text-sm text-red-700 dark:text-red-400">
          {error}
        </p>
      )}
    </form>
  )
}
