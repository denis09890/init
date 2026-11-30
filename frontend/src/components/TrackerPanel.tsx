import { useState } from 'react'
import { Link } from 'react-router'
import { ApiError, sendJson } from '../api/client.ts'
import { applicationUrl } from '../api/endpoints.ts'
import { APPLICATION_STATUSES } from '../api/types.ts'
import type { ApplicationStatus, TrackedApplication } from '../api/types.ts'
import { useI18n } from '../i18n/context.ts'
import { useSession } from '../session/context.ts'
import SignInDialog from './SignInDialog.tsx'

interface TrackerPanelProps {
  postingId: number
  /** The posting's entry in the tracker, or undefined when it is not tracked. */
  application: TrackedApplication | undefined
  /** Called after every change, to reload the tracker. */
  onChange: () => void
}

/**
 * Save a posting to the application tracker, move it through the stages, keep a note. A visitor sees the
 * button too, and is asked to sign in when they press it.
 */
export default function TrackerPanel({ postingId, application, onChange }: TrackerPanelProps) {
  // keyed by the saved note, so the text box starts over when the saved note changes
  return (
    <TrackerForm
      key={`${application?.status ?? 'none'}|${application?.note ?? ''}`}
      postingId={postingId}
      application={application}
      onChange={onChange}
    />
  )
}

function TrackerForm({ postingId, application, onChange }: TrackerPanelProps) {
  const { t } = useI18n()
  const { me } = useSession()
  const [note, setNote] = useState(application?.note ?? '')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [askSignIn, setAskSignIn] = useState(false)

  async function save(status: ApplicationStatus, nextNote: string) {
    if (!me) {
      setAskSignIn(true)
      return
    }
    setBusy(true)
    setError(null)
    try {
      await sendJson('PUT', applicationUrl(postingId), { status, note: nextNote.trim() || null })
      onChange()
    } catch (failure) {
      setError(failure instanceof ApiError && failure.detail ? failure.detail : t('tracker.error'))
    } finally {
      setBusy(false)
    }
  }

  async function remove() {
    setBusy(true)
    setError(null)
    try {
      await sendJson('DELETE', applicationUrl(postingId))
      onChange()
    } catch {
      setError(t('tracker.removeError'))
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="card mt-6 p-4" aria-labelledby="tracker-heading">
      <h2 id="tracker-heading" className="text-sm font-medium text-slate-500 dark:text-slate-400">
        {t('tracker.heading')}
      </h2>
      {application === undefined ? (
        <div className="mt-2 flex flex-wrap items-center gap-3">
          <button type="button" className="btn-secondary" disabled={busy} onClick={() => void save('SAVED', '')}>
            {t('tracker.save')}
          </button>
          <span className="text-sm text-slate-500 dark:text-slate-400">{t('tracker.saveHint')}</span>
        </div>
      ) : (
        <div className="mt-2 grid gap-3">
          <div className="flex flex-wrap gap-2" role="group" aria-label={t('tracker.status')}>
            {APPLICATION_STATUSES.map((status) => (
              <button
                key={status}
                type="button"
                className="chip"
                aria-pressed={application.status === status}
                disabled={busy}
                onClick={() => void save(status, note)}
              >
                {t(`status.${status}`)}
              </button>
            ))}
          </div>
          <label className="grid gap-1">
            <span className="text-sm">{t('tracker.note')}</span>
            <textarea
              className="field min-h-20"
              value={note}
              maxLength={1000}
              placeholder={t('tracker.notePlaceholder')}
              onChange={(event) => setNote(event.target.value)}
            />
          </label>
          <div className="flex flex-wrap items-center gap-3">
            <button
              type="button"
              className="btn-primary"
              disabled={busy || note.trim() === (application.note ?? '')}
              onClick={() => void save(application.status, note)}
            >
              {t('tracker.saveNote')}
            </button>
            <button type="button" className="btn-secondary" disabled={busy} onClick={() => void remove()}>
              {t('tracker.remove')}
            </button>
            <Link to="/applications" className="text-sm text-indigo-600 hover:underline dark:text-indigo-400">
              {t('tracker.all')}
            </Link>
          </div>
        </div>
      )}
      {error && (
        <p role="alert" className="mt-2 text-sm text-red-700 dark:text-red-400">
          {error}
        </p>
      )}
      <SignInDialog open={askSignIn} onClose={() => setAskSignIn(false)} />
    </section>
  )
}
