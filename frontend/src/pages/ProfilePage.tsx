import { useState } from 'react'
import type { FormEvent } from 'react'
import { ApiError, sendJson } from '../api/client.ts'
import { ME_URL, PROFILE_URL, SKILLS_URL } from '../api/endpoints.ts'
import type { Me, Profile } from '../api/types.ts'
import { useJson } from '../api/useJson.ts'
import SignInPrompt from '../components/SignInPrompt.tsx'
import { ErrorPanel, LoadingDetail } from '../components/StatusViews.tsx'
import { useI18n } from '../i18n/context.ts'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'
import { useSession } from '../session/context.ts'

const STUDY_YEARS = [1, 2, 3, 4, 5, 6] as const

const PROVIDER_NAMES: Record<string, string> = { github: 'GitHub', google: 'Google' }

export default function ProfilePage() {
  const { t } = useI18n()
  const { me, status, error, refresh } = useSession()
  useDocumentTitle(`${t('profile.title')} | Init`)
  const skills = useJson<string[]>(SKILLS_URL)

  if (status === 'signedOut') {
    return <SignInPrompt title={t('profile.title')} text={t('profile.signIn')} />
  }
  if (status === 'error') {
    return <ErrorPanel error={error ?? new Error()} onRetry={refresh} />
  }
  if (!me || !skills.data) {
    return <LoadingDetail />
  }
  return <ProfileForm me={me} vocabulary={skills.data} onSaved={refresh} />
}

interface ProfileFormProps {
  me: Me
  vocabulary: string[]
  /** Reloads the signed-in user, so other pages see the new profile. */
  onSaved: () => void
}

function ProfileForm({ me, vocabulary, onSaved }: ProfileFormProps) {
  const { t } = useI18n()
  const [fieldOfStudy, setFieldOfStudy] = useState(me.profile.fieldOfStudy ?? '')
  const [studyYear, setStudyYear] = useState(me.profile.studyYear === null ? '' : String(me.profile.studyYear))
  const [skills, setSkills] = useState<string[]>(me.profile.skills)
  const [cities, setCities] = useState(me.profile.cities.join(', '))
  const [status, setStatus] = useState<string | null>(null)
  const [saving, setSaving] = useState(false)

  function toggleSkill(skill: string) {
    setSkills((current) => (current.includes(skill) ? current.filter((s) => s !== skill) : [...current, skill]))
  }

  async function save(event: FormEvent) {
    event.preventDefault()
    setSaving(true)
    setStatus(null)
    const profile: Profile = {
      fieldOfStudy: fieldOfStudy.trim() || null,
      studyYear: studyYear === '' ? null : Number(studyYear),
      skills,
      cities: cities
        .split(',')
        .map((city) => city.trim())
        .filter((city) => city !== ''),
    }
    try {
      await sendJson<Me>('PUT', PROFILE_URL, profile)
      setStatus(t('profile.saved'))
      onSaved()
    } catch (error) {
      setStatus(error instanceof ApiError && error.detail ? error.detail : t('profile.saveError'))
    } finally {
      setSaving(false)
    }
  }

  async function deleteAccount() {
    if (!window.confirm(t('profile.deleteConfirm'))) {
      return
    }
    try {
      await sendJson('DELETE', ME_URL)
      window.location.assign('/')
    } catch {
      setStatus(t('profile.deleteError'))
    }
  }

  const provider = PROVIDER_NAMES[me.provider] ?? me.provider
  return (
    <section className="mx-auto max-w-3xl">
      <h1 className="text-2xl font-bold tracking-tight">{t('profile.title')}</h1>
      <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
        {me.email
          ? t('profile.signedInWithEmail', { provider, email: me.email })
          : t('profile.signedInWith', { provider })}
      </p>

      <form className="card mt-6 grid gap-5 p-5" onSubmit={(event) => void save(event)}>
        <label className="grid gap-1">
          <span className="text-sm font-medium">{t('profile.field')}</span>
          <input
            className="field"
            value={fieldOfStudy}
            maxLength={100}
            placeholder={t('profile.fieldPlaceholder')}
            onChange={(event) => setFieldOfStudy(event.target.value)}
          />
        </label>

        <label className="grid gap-1">
          <span className="text-sm font-medium">{t('profile.year')}</span>
          <select className="field" value={studyYear} onChange={(event) => setStudyYear(event.target.value)}>
            <option value="">{t('profile.yearNone')}</option>
            {STUDY_YEARS.map((year) => (
              <option key={year} value={year}>
                {t('profile.yearOption', { year })}
              </option>
            ))}
          </select>
        </label>

        <fieldset className="grid gap-2">
          <legend className="text-sm font-medium">{t('profile.skills', { count: skills.length })}</legend>
          <div className="flex flex-wrap gap-2">
            {vocabulary.map((skill) => (
              <button
                key={skill}
                type="button"
                className="chip"
                aria-pressed={skills.includes(skill)}
                onClick={() => toggleSkill(skill)}
              >
                {skill}
              </button>
            ))}
          </div>
        </fieldset>

        <label className="grid gap-1">
          <span className="text-sm font-medium">{t('profile.cities')}</span>
          <input
            className="field"
            value={cities}
            placeholder={t('profile.citiesPlaceholder')}
            onChange={(event) => setCities(event.target.value)}
          />
          <span className="text-xs text-slate-500 dark:text-slate-400">{t('profile.citiesHint')}</span>
        </label>

        <div className="flex items-center gap-3">
          <button type="submit" className="btn-primary" disabled={saving}>
            {saving ? t('common.saving') : t('profile.save')}
          </button>
          <p role="status" className="text-sm text-slate-600 dark:text-slate-300">
            {status}
          </p>
        </div>
      </form>

      <div className="mt-8 border-t border-slate-200 pt-4 dark:border-slate-800">
        <h2 className="text-sm font-medium">{t('profile.deleteTitle')}</h2>
        <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">{t('profile.deleteText')}</p>
        <button type="button" className="btn-secondary mt-3" onClick={() => void deleteAccount()}>
          {t('profile.deleteButton')}
        </button>
      </div>
    </section>
  )
}
