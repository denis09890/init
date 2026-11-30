import SignInButtons from './SignInButtons.tsx'

interface SignInPromptProps {
  title: string
  text: string
}

/** What a page for signed-in users shows to a visitor. */
export default function SignInPrompt({ title, text }: SignInPromptProps) {
  return (
    <section className="mx-auto max-w-xl">
      <h1 className="text-2xl font-bold tracking-tight">{title}</h1>
      <p className="mt-2 text-slate-600 dark:text-slate-300">{text}</p>
      <div className="mt-4">
        <SignInButtons />
      </div>
    </section>
  )
}
