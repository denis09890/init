import { Link } from 'react-router'
import { HIRING_NOW_URL } from '../api/endpoints.ts'
import type { HiringCompany } from '../api/types.ts'
import { useJson } from '../api/useJson.ts'
import { useI18n } from '../i18n/context.ts'

/** The companies with the most early-career postings in the last two weeks. */
export default function HiringNow() {
  const { t, tp } = useI18n()
  const companies = useJson<HiringCompany[]>(HIRING_NOW_URL)
  if (!companies.data || companies.data.length === 0) {
    return null
  }
  return (
    <section aria-labelledby="hiring-now-heading" className="card mb-4 p-4">
      <h2 id="hiring-now-heading" className="text-sm font-medium text-slate-500 dark:text-slate-400">
        {t('hiring.title')}
      </h2>
      <ul className="mt-2 flex flex-wrap gap-2">
        {companies.data.map((company) => (
          <li key={company.slug}>
            <Link to={`/?company=${encodeURIComponent(company.slug)}`} className="chip hover:border-indigo-300">
              {company.name}
              <span className="ml-1 text-slate-500 dark:text-slate-400">
                {tp('common.newPostings', company.newPostings)}
              </span>
            </Link>
          </li>
        ))}
      </ul>
    </section>
  )
}
