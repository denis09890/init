import { Link } from 'react-router'
import { ApiError, sendJson } from '../api/client.ts'
import { LOGOUT_URL, ME_URL, PROVIDERS_URL, signInUrl } from '../api/endpoints.ts'
import type { Me } from '../api/types.ts'
import { useJson } from '../api/useJson.ts'

const PROVIDER_NAMES: Record<string, string> = { github: 'GitHub', google: 'Google' }

/** Sign-in buttons for visitors; the profile link and sign-out for a signed-in user. */
export default function AccountMenu() {
  const me = useJson<Me>(ME_URL)
  const providers = useJson<string[]>(PROVIDERS_URL)

  if (me.data) {
    return (
      <nav aria-label="Your account" className="flex flex-wrap items-center gap-x-3 gap-y-1 text-sm">
        <Link to="/for-you" className="font-medium hover:text-indigo-600 dark:hover:text-indigo-400">
          For you
        </Link>
        <Link to="/applications" className="font-medium hover:text-indigo-600 dark:hover:text-indigo-400">
          Applications
        </Link>
        <Link to="/searches" className="font-medium hover:text-indigo-600 dark:hover:text-indigo-400">
          Searches
        </Link>
        <Link to="/profile" className="font-medium hover:text-indigo-600 dark:hover:text-indigo-400">
          {me.data.displayName ?? 'Your profile'}
        </Link>
        <button type="button" className="btn-secondary px-3 py-1" onClick={() => void signOut()}>
          Sign out
        </button>
      </nav>
    )
  }

  const signedOut = me.error instanceof ApiError && me.error.status === 401
  if (!signedOut || !providers.data || providers.data.length === 0) {
    return null
  }
  return (
    <div className="flex items-center gap-2 text-sm">
      <span className="hidden text-slate-500 sm:inline dark:text-slate-400">Sign in with</span>
      {providers.data.map((provider) => (
        <a key={provider} href={signInUrl(provider)} className="btn-secondary px-3 py-1">
          {PROVIDER_NAMES[provider] ?? provider}
        </a>
      ))}
    </div>
  )
}

async function signOut(): Promise<void> {
  try {
    await sendJson('POST', LOGOUT_URL)
  } finally {
    window.location.assign('/')
  }
}
