import { signInUrl } from '../api/endpoints.ts'
import { useI18n } from '../i18n/context.ts'
import { rememberReturnPath } from '../lib/storage.ts'
import { useSession } from '../session/context.ts'

const PROVIDER_NAMES: Record<string, string> = { github: 'GitHub', google: 'Google' }

interface SignInButtonsProps {
  /** `primary` for a call to action, `secondary` inside a menu. */
  variant?: 'primary' | 'secondary'
}

/** One button per configured provider; the current page is remembered, so signing in comes back to it. */
export default function SignInButtons({ variant = 'primary' }: SignInButtonsProps) {
  const { t } = useI18n()
  const { providers } = useSession()
  if (providers.length === 0) {
    return <p className="text-sm text-slate-500 dark:text-slate-400">{t('signIn.unavailable')}</p>
  }
  return (
    <div className="flex flex-wrap gap-2">
      {providers.map((provider) => (
        <a
          key={provider}
          href={signInUrl(provider)}
          className={variant === 'primary' ? 'btn-primary' : 'btn-secondary px-3 py-1.5'}
          onClick={() => rememberReturnPath(window.location.pathname + window.location.search)}
        >
          {t('menu.signInWith', { provider: PROVIDER_NAMES[provider] ?? provider })}
        </a>
      ))}
    </div>
  )
}
