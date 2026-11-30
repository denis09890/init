import { Link } from 'react-router'
import { useI18n } from '../i18n/context.ts'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'

interface NotFoundPageProps {
  title?: string
  message?: string
}

export default function NotFoundPage({ title, message }: NotFoundPageProps) {
  const { t } = useI18n()
  const heading = title ?? t('notFound.title')
  useDocumentTitle(`${heading} | Init`)

  return (
    <div className="mx-auto max-w-xl space-y-4 py-16 text-center">
      <h1 className="text-3xl font-bold tracking-tight">{heading}</h1>
      <p className="text-slate-600 dark:text-slate-300">{message ?? t('notFound.text')}</p>
      <Link to="/" className="btn-primary">
        {t('notFound.back')}
      </Link>
    </div>
  )
}
