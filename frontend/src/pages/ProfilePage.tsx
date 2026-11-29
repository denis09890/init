import { useState } from 'react'
import type { FormEvent } from 'react'
import { ApiError, sendJson } from '../api/client.ts'
import { ME_URL, PROFILE_URL, PROVIDERS_URL, SKILLS_URL, signInUrl } from '../api/endpoints.ts'
import type { Me, Profile } from '../api/types.ts'
import { useJson } from '../api/useJson.ts'
import { ErrorPanel, LoadingDetail } from '../components/StatusViews.tsx'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'

const STUDY_YEARS = [1, 2, 3, 4, 5, 6] as const

export default function ProfilePage() {
  useDocumentTitle('Your profile | Init')
  const me = useJson<Me>(ME_URL)
  const skills = useJson<string[]>(SKILLS_URL)
  const providers = useJson<string[]>(PROVIDERS_URL)

  if (me.error instanceof ApiError && me.error.status === 401) {
    return (
      <section className="mx-auto max-w-xl">
        <h1 className="text-2xl font-bold tracking-tight">Your profile</h1>
        <p className="mt-2 text-slate-600 dark:text-slate-300">
          Sign in to keep a profile: what you study, your skills and the cities you would work in.
        </p>
        <div className="mt-4 flex gap-2">
          {(providers.data ?? []).map((provider) => (
            <a key={provider} href={signInUrl(provider)} className="btn-primary">
              Sign in with {provider === 'github' ? 'GitHub' : provider === 'google' ? 'Google' : provider}
            </a>
          ))}
        </div>
      </section>
    )
  }
  if (me.error) {
    return <ErrorPanel error={me.error} onRetry={me.retry} />
  }
  if (!me.data || !skills.data) {
    return <LoadingDetail />
  }
  return <ProfileForm me={me.data} vocabulary={skills.data} />
}

interface ProfileFormProps {
  me: Me
  vocabulary: string[]
}

function ProfileForm({ me, vocabulary }: ProfileFormProps) {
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
      setStatus('Saved.')
    } catch (error) {
      setStatus(error instanceof ApiError && error.detail ? error.detail : 'The profile could not be saved.')
    } finally {
      setSaving(false)
    }
  }

  async function deleteAccount() {
    if (!window.confirm('Delete your account, profile, applications and saved searches? This cannot be undone.')) {
      return
    }
    try {
      await sendJson('DELETE', ME_URL)
      window.location.assign('/')
    } catch {
      setStatus('The account could not be deleted.')
    }
  }

  return (
    <section className="mx-auto max-w-3xl">
      <h1 className="text-2xl font-bold tracking-tight">Your profile</h1>
      <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
        Signed in with {me.provider === 'github' ? 'GitHub' : 'Google'}
        {me.email ? ` as ${me.email}` : ''}. Everything here is optional.
      </p>

      <form className="card mt-6 grid gap-5 p-5" onSubmit={(event) => void save(event)}>
        <label className="grid gap-1">
          <span className="text-sm font-medium">Field of study</span>
          <input
            className="field"
            value={fieldOfStudy}
            maxLength={100}
            placeholder="e.g. Computer Science, Economics, Law"
            onChange={(event) => setFieldOfStudy(event.target.value)}
          />
        </label>

        <label className="grid gap-1">
          <span className="text-sm font-medium">Year of study</span>
          <select className="field" value={studyYear} onChange={(event) => setStudyYear(event.target.value)}>
            <option value="">Not a student / not saying</option>
            {STUDY_YEARS.map((year) => (
              <option key={year} value={year}>
                Year {year}
              </option>
            ))}
          </select>
        </label>

        <fieldset className="grid gap-2">
          <legend className="text-sm font-medium">Skills ({skills.length} selected)</legend>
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
          <span className="text-sm font-medium">Preferred cities</span>
          <input
            className="field"
            value={cities}
            placeholder="e.g. Cluj-Napoca, București, Remote"
            onChange={(event) => setCities(event.target.value)}
          />
          <span className="text-xs text-slate-500 dark:text-slate-400">Separate them with commas.</span>
        </label>

        <div className="flex items-center gap-3">
          <button type="submit" className="btn-primary" disabled={saving}>
            {saving ? 'Saving…' : 'Save profile'}
          </button>
          <p role="status" className="text-sm text-slate-600 dark:text-slate-300">
            {status}
          </p>
        </div>
      </form>

      <div className="mt-8 border-t border-slate-200 pt-4 dark:border-slate-800">
        <h2 className="text-sm font-medium">Delete account</h2>
        <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
          Removes your account, profile, applications and saved searches from Init. Your GitHub or Google account is
          not affected.
        </p>
        <button type="button" className="btn-secondary mt-3" onClick={() => void deleteAccount()}>
          Delete my account
        </button>
      </div>
    </section>
  )
}
