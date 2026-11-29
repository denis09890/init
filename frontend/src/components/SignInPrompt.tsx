import { PROVIDERS_URL, signInUrl } from '../api/endpoints.ts'
import { useJson } from '../api/useJson.ts'

const PROVIDER_NAMES: Record<string, string> = { github: 'GitHub', google: 'Google' }

interface SignInPromptProps {
  title: string
  text: string
}

/** What a page for signed-in users shows to a visitor. */
export default function SignInPrompt({ title, text }: SignInPromptProps) {
  const providers = useJson<string[]>(PROVIDERS_URL)
  return (
    <section className="mx-auto max-w-xl">
      <h1 className="text-2xl font-bold tracking-tight">{title}</h1>
      <p className="mt-2 text-slate-600 dark:text-slate-300">{text}</p>
      <div className="mt-4 flex gap-2">
        {(providers.data ?? []).map((provider) => (
          <a key={provider} href={signInUrl(provider)} className="btn-primary">
            Sign in with {PROVIDER_NAMES[provider] ?? provider}
          </a>
        ))}
      </div>
    </section>
  )
}
