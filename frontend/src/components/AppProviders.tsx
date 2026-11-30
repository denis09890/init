import { Fragment, useCallback, useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import { useNavigate } from 'react-router'
import { ApiError, sendJson } from '../api/client.ts'
import { LANGUAGE_URL, ME_URL, PROVIDERS_URL } from '../api/endpoints.ts'
import type { Me } from '../api/types.ts'
import { useJson } from '../api/useJson.ts'
import { I18nContext } from '../i18n/context.ts'
import type { I18n } from '../i18n/context.ts'
import { detectLanguage, splitTemplate, translate, translatePlural } from '../i18n/i18n.ts'
import type { UiLanguage } from '../i18n/i18n.ts'
import { isDark, LANGUAGE_KEY, parseTheme, THEME_KEY } from '../lib/preferences.ts'
import type { Theme } from '../lib/preferences.ts'
import { readStored, takeReturnPath, writeStored } from '../lib/storage.ts'
import { SessionContext } from '../session/context.ts'
import type { Session } from '../session/context.ts'

interface AppProvidersProps {
  children: ReactNode
}

/**
 * The language, the theme and the signed-in user, for every page: one request for the user instead of
 * one per component, and the place where the page goes back to after signing in.
 */
export default function AppProviders({ children }: AppProvidersProps) {
  const [language, setLanguageState] = useState<UiLanguage>(() =>
    detectLanguage(readStored(LANGUAGE_KEY), navigator.languages),
  )
  const [theme, setThemeState] = useState<Theme>(() => parseTheme(readStored(THEME_KEY)))
  const me = useJson<Me>(ME_URL)
  const providers = useJson<string[]>(PROVIDERS_URL)
  const navigate = useNavigate()

  const status: Session['status'] = me.data
    ? 'signedIn'
    : me.error instanceof ApiError && me.error.status === 401
      ? 'signedOut'
      : me.error
        ? 'error'
        : 'loading'

  // the theme is a class on <html> (Tailwind's dark variant); "system" follows the operating system live
  useEffect(() => {
    const media = window.matchMedia('(prefers-color-scheme: dark)')
    const apply = () => {
      const dark = isDark(theme, media.matches)
      document.documentElement.classList.toggle('dark', dark)
      document.documentElement.style.colorScheme = dark ? 'dark' : 'light'
    }
    apply()
    media.addEventListener('change', apply)
    return () => media.removeEventListener('change', apply)
  }, [theme])

  useEffect(() => {
    document.documentElement.lang = language
  }, [language])

  // alert emails are written in the language the user reads the site in
  const accountLanguage = me.data?.language
  useEffect(() => {
    if (accountLanguage !== undefined && accountLanguage !== language) {
      void sendJson('PUT', LANGUAGE_URL, { language }).catch(() => undefined)
    }
  }, [accountLanguage, language])

  // back to the page where signing in started (the server always lands on "/")
  useEffect(() => {
    if (status === 'signedIn') {
      const target = takeReturnPath()
      const here = window.location.pathname + window.location.search
      if (target !== null && target !== here) {
        void navigate(target, { replace: true })
      }
    } else if (status === 'signedOut') {
      takeReturnPath()
    }
  }, [status, navigate])

  const setLanguage = useCallback((next: UiLanguage) => {
    writeStored(LANGUAGE_KEY, next)
    setLanguageState(next)
  }, [])

  const setTheme = useCallback((next: Theme) => {
    writeStored(THEME_KEY, next)
    setThemeState(next)
  }, [])

  const i18n = useMemo<I18n>(
    () => ({
      language,
      setLanguage,
      t: (key, params) => translate(language, key, params),
      tp: (key, count, params) => translatePlural(language, key, count, params),
      rich: (key, nodes, params) =>
        splitTemplate(translate(language, key, params), nodes).map((part, index) => (
          <Fragment key={index}>{part}</Fragment>
        )),
    }),
    [language, setLanguage],
  )

  const refresh = me.retry
  const error = status === 'error' ? me.error : null
  const session = useMemo<Session>(
    () => ({ me: me.data, status, error, providers: providers.data ?? [], refresh, theme, setTheme }),
    [me.data, status, error, providers.data, refresh, theme, setTheme],
  )

  return (
    <I18nContext.Provider value={i18n}>
      <SessionContext.Provider value={session}>{children}</SessionContext.Provider>
    </I18nContext.Provider>
  )
}
