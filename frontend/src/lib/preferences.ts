// The visitor's own settings and where they are kept. Pure functions only, so they can be tested with
// node --test; reading and writing the browser's storage is in storage.ts.

export const THEMES = ['system', 'light', 'dark'] as const
export type Theme = (typeof THEMES)[number]

export const THEME_KEY = 'init.theme'
export const LANGUAGE_KEY = 'init.language'
export const RETURN_TO_KEY = 'init.returnTo'

export function parseTheme(value: string | null): Theme {
  return THEMES.find((theme) => theme === value) ?? 'system'
}

/** Whether the page is dark: chosen, or following a system that prefers dark. */
export function isDark(theme: Theme, systemPrefersDark: boolean): boolean {
  return theme === 'dark' || (theme === 'system' && systemPrefersDark)
}

/**
 * A path on this site to go back to after signing in, or null for anything else: an absolute URL or a
 * `//host` path would make the sign-in an open redirect.
 */
export function safeReturnPath(value: string | null): string | null {
  if (value === null || !value.startsWith('/') || value.startsWith('//') || value.includes('\\')) {
    return null
  }
  return value
}
