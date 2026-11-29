import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router'
import { ApiError, sendJson } from '../api/client.ts'
import { SEARCHES_URL } from '../api/endpoints.ts'
import type { SavedSearch } from '../api/types.ts'
import type { SearchFilters } from '../lib/filters.ts'
import { savedSearchQuery, suggestSearchName } from '../lib/searches.ts'

interface SaveSearchProps {
  filters: SearchFilters
  /** Whether the account has an email address alerts can go to. */
  canEmail: boolean
}

/** "Save this search", with an optional daily email of its new postings. */
export default function SaveSearch({ filters, canEmail }: SaveSearchProps) {
  const query = savedSearchQuery(filters)
  // a new set of filters starts a new form
  return <SaveSearchForm key={query} filters={filters} canEmail={canEmail} />
}

function SaveSearchForm({ filters, canEmail }: SaveSearchProps) {
  const [open, setOpen] = useState(false)
  const [name, setName] = useState(() => suggestSearchName(filters))
  const [emailAlerts, setEmailAlerts] = useState(false)
  const [state, setState] = useState<'idle' | 'saving' | 'saved'>('idle')
  const [error, setError] = useState<string | null>(null)

  async function save(event: FormEvent) {
    event.preventDefault()
    setState('saving')
    setError(null)
    try {
      await sendJson<SavedSearch>('POST', SEARCHES_URL, { name: name.trim(), query: savedSearchQuery(filters), emailAlerts })
      setState('saved')
    } catch (failure) {
      setError(failure instanceof ApiError && failure.detail ? failure.detail : 'The search could not be saved.')
      setState('idle')
    }
  }

  if (state === 'saved') {
    return (
      <p role="status" className="text-sm text-slate-600 dark:text-slate-300">
        Search saved.{' '}
        <Link to="/searches" className="text-indigo-600 hover:underline dark:text-indigo-400">
          Your saved searches
        </Link>
      </p>
    )
  }
  if (!open) {
    return (
      <button type="button" className="btn-secondary px-3 py-1 text-sm" onClick={() => setOpen(true)}>
        Save this search
      </button>
    )
  }
  return (
    <form className="card grid gap-3 p-4" onSubmit={(event) => void save(event)}>
      <label className="grid gap-1">
        <span className="text-sm font-medium">Name</span>
        <input className="field" value={name} maxLength={100} required onChange={(event) => setName(event.target.value)} />
      </label>
      <label className="flex items-center gap-2 text-sm">
        <input
          type="checkbox"
          checked={emailAlerts}
          disabled={!canEmail}
          onChange={(event) => setEmailAlerts(event.target.checked)}
        />
        Email me new postings once a day
      </label>
      {!canEmail && (
        <p className="text-xs text-slate-500 dark:text-slate-400">
          Your account shares no email address. Sign in with Google, or make your GitHub email public, to get alerts.
        </p>
      )}
      <div className="flex items-center gap-3">
        <button type="submit" className="btn-primary" disabled={state === 'saving' || name.trim() === ''}>
          {state === 'saving' ? 'Saving…' : 'Save search'}
        </button>
        <button type="button" className="btn-secondary" onClick={() => setOpen(false)}>
          Cancel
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
