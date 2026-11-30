import { useI18n } from '../i18n/context.ts'

interface PaginationProps {
  /** Zero-based current page. */
  page: number
  totalPages: number
  onPage: (page: number) => void
}

export default function Pagination({ page, totalPages, onPage }: PaginationProps) {
  const { t } = useI18n()
  if (totalPages <= 1) {
    return null
  }
  return (
    <nav aria-label={t('pagination.label')} className="mt-6 flex items-center justify-between gap-4">
      <button type="button" className="btn-secondary" disabled={page <= 0} onClick={() => onPage(page - 1)}>
        {t('pagination.previous')}
      </button>
      <p className="text-sm text-slate-600 dark:text-slate-400">
        {t('pagination.page', { page: page + 1, total: totalPages })}
      </p>
      <button
        type="button"
        className="btn-secondary"
        disabled={page + 1 >= totalPages}
        onClick={() => onPage(page + 1)}
      >
        {t('pagination.next')}
      </button>
    </nav>
  )
}
