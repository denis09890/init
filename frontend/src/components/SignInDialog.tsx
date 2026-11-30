import { useEffect, useRef } from 'react'
import { useI18n } from '../i18n/context.ts'
import SignInButtons from './SignInButtons.tsx'

interface SignInDialogProps {
  open: boolean
  onClose: () => void
}

/**
 * Asks a visitor to sign in when they try to save something. A native modal dialog: it keeps the focus
 * inside, closes with Escape and gives the focus back afterwards.
 */
export default function SignInDialog({ open, onClose }: SignInDialogProps) {
  const { t } = useI18n()
  const dialog = useRef<HTMLDialogElement>(null)

  useEffect(() => {
    const element = dialog.current
    if (element === null) {
      return
    }
    if (open && !element.open) {
      element.showModal()
    } else if (!open && element.open) {
      element.close()
    }
  }, [open])

  return (
    <dialog
      ref={dialog}
      onClose={onClose}
      aria-labelledby="sign-in-title"
      className="card m-auto w-[min(28rem,calc(100%-2rem))] p-6 text-slate-900 backdrop:bg-slate-950/50 dark:text-slate-100"
    >
      <h2 id="sign-in-title" className="text-lg font-semibold">
        {t('signIn.title')}
      </h2>
      <p className="mt-2 text-sm text-slate-600 dark:text-slate-300">{t('signIn.text')}</p>
      <div className="mt-4">
        <SignInButtons />
      </div>
      <button type="button" className="mt-4 text-sm text-slate-500 hover:underline dark:text-slate-400" onClick={onClose}>
        {t('signIn.later')}
      </button>
    </dialog>
  )
}
