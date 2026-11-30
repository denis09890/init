import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import { sendJson } from '../api/client.ts'
import { LOGOUT_URL } from '../api/endpoints.ts'
import { useI18n } from '../i18n/context.ts'
import { LANGUAGE_NAMES, UI_LANGUAGES } from '../i18n/i18n.ts'
import { THEMES } from '../lib/preferences.ts'
import { useSession } from '../session/context.ts'
import SignInButtons from './SignInButtons.tsx'

/**
 * The account button at the top right. For everyone: theme, language and the privacy page; for a
 * visitor the sign-in buttons, for a signed-in user their pages and signing out.
 */
export default function AccountMenu() {
  const { t, language, setLanguage } = useI18n()
  const { me, status, theme, setTheme } = useSession()
  const [open, setOpen] = useState(false)
  const container = useRef<HTMLDivElement>(null)

  // close on a click outside or on Escape
  useEffect(() => {
    if (!open) {
      return
    }
    const onPointer = (event: PointerEvent) => {
      if (container.current && !container.current.contains(event.target as Node)) {
        setOpen(false)
      }
    }
    const onKey = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        setOpen(false)
      }
    }
    document.addEventListener('pointerdown', onPointer)
    document.addEventListener('keydown', onKey)
    return () => {
      document.removeEventListener('pointerdown', onPointer)
      document.removeEventListener('keydown', onKey)
    }
  }, [open])

  const close = () => setOpen(false)
  const name = me?.displayName ?? me?.email ?? ''
  const pageLinks = [
    { to: '/for-you', label: t('menu.forYou') },
    { to: '/applications', label: t('menu.applications') },
    { to: '/searches', label: t('menu.searches') },
    { to: '/profile', label: t('menu.profile') },
  ]

  return (
    <div ref={container} className="relative">
      <button
        type="button"
        aria-haspopup="true"
        aria-expanded={open}
        aria-controls="account-menu"
        aria-label={t('menu.open')}
        onClick={() => setOpen((value) => !value)}
        className="flex items-center gap-2 rounded-full border border-slate-300 py-1 pr-3 pl-1 text-sm font-medium hover:border-indigo-400 dark:border-slate-700 dark:hover:border-indigo-500"
      >
        <span
          aria-hidden="true"
          className="flex size-7 items-center justify-center rounded-full bg-indigo-600 text-xs font-semibold text-white dark:bg-indigo-500"
        >
          {me ? initials(name) : <PersonIcon />}
        </span>
        <span className="hidden max-w-36 truncate sm:inline">{me ? name : t('menu.signIn')}</span>
      </button>

      {open && (
        <div
          id="account-menu"
          className="card absolute top-full right-0 z-20 mt-2 w-72 space-y-4 p-4 text-sm"
        >
          {me ? (
            <div>
              <p className="text-xs text-slate-500 dark:text-slate-400">{t('menu.signedInAs')}</p>
              <p className="truncate font-medium">{name}</p>
              <nav aria-label={t('menu.open')} className="mt-3 grid gap-1">
                {pageLinks.map((link) => (
                  <Link
                    key={link.to}
                    to={link.to}
                    onClick={close}
                    className="rounded-md px-2 py-1.5 hover:bg-slate-100 dark:hover:bg-slate-800"
                  >
                    {link.label}
                  </Link>
                ))}
              </nav>
            </div>
          ) : (
            status !== 'loading' && (
              <div className="space-y-3">
                <p className="text-slate-600 dark:text-slate-300">{t('menu.signInHint')}</p>
                <SignInButtons variant="secondary" />
              </div>
            )
          )}

          <fieldset className="border-t border-slate-200 pt-3 dark:border-slate-800">
            <legend className="mb-2 text-xs text-slate-500 dark:text-slate-400">{t('menu.theme')}</legend>
            <div className="flex flex-wrap gap-2">
              {THEMES.map((option) => (
                <button
                  key={option}
                  type="button"
                  className="chip px-2.5 py-0.5"
                  aria-pressed={theme === option}
                  onClick={() => setTheme(option)}
                >
                  {t(`theme.${option}`)}
                </button>
              ))}
            </div>
          </fieldset>

          <fieldset>
            <legend className="mb-2 text-xs text-slate-500 dark:text-slate-400">{t('menu.language')}</legend>
            <div className="flex flex-wrap gap-2">
              {UI_LANGUAGES.map((option) => (
                <button
                  key={option}
                  type="button"
                  lang={option}
                  className="chip px-2.5 py-0.5"
                  aria-pressed={language === option}
                  onClick={() => setLanguage(option)}
                >
                  {LANGUAGE_NAMES[option]}
                </button>
              ))}
            </div>
          </fieldset>

          <div className="flex items-center justify-between border-t border-slate-200 pt-3 dark:border-slate-800">
            <span className="flex gap-3">
              <Link to="/privacy" onClick={close} className="text-slate-600 hover:underline dark:text-slate-300">
                {t('layout.privacy')}
              </Link>
              <Link to="/terms" onClick={close} className="text-slate-600 hover:underline dark:text-slate-300">
                {t('layout.terms')}
              </Link>
            </span>
            {me && (
              <button type="button" className="btn-secondary px-3 py-1" onClick={() => void signOut()}>
                {t('menu.signOut')}
              </button>
            )}
          </div>
        </div>
      )}
    </div>
  )
}

/** "Denis Pintilii" gives "DP"; an email gives its first letter. */
function initials(name: string): string {
  const words = name.split(/[\s@._-]+/).filter((word) => word !== '')
  const letters = words.length > 1 && !name.includes('@') ? words[0][0] + words[1][0] : (words[0]?.[0] ?? '?')
  return letters.toUpperCase()
}

function PersonIcon() {
  return (
    <svg viewBox="0 0 20 20" fill="currentColor" className="size-4">
      <path d="M10 10a4 4 0 1 0 0-8 4 4 0 0 0 0 8Zm-7 8a7 7 0 0 1 14 0H3Z" />
    </svg>
  )
}

async function signOut(): Promise<void> {
  try {
    await sendJson('POST', LOGOUT_URL)
  } finally {
    window.location.assign('/')
  }
}
