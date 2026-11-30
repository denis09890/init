import { createContext, useContext } from 'react'
import type { Me } from '../api/types.ts'
import type { Theme } from '../lib/preferences.ts'

/** Who is using the page, and the settings that do not need an account. */
export interface Session {
  /** The signed-in user, or null for a visitor or while loading. */
  me: Me | null
  /** `loading` until the server answered, `error` when it could not be asked. */
  status: 'loading' | 'signedIn' | 'signedOut' | 'error'
  /** Why the user could not be loaded, when `status` is `error`. */
  error: Error | null
  /** Sign-in providers that are configured, e.g. `["github", "google"]`. */
  providers: string[]
  /** Reloads the user after a change to the account. */
  refresh: () => void
  theme: Theme
  setTheme: (theme: Theme) => void
}

export const SessionContext = createContext<Session | null>(null)

export function useSession(): Session {
  const session = useContext(SessionContext)
  if (session === null) {
    throw new Error('useSession needs the AppProviders component above it')
  }
  return session
}
