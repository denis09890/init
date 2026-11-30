import { Link } from 'react-router'
import { RECOMMENDATIONS_URL } from '../api/endpoints.ts'
import type { Recommendation } from '../api/types.ts'
import { useJson } from '../api/useJson.ts'
import PostingCard from '../components/PostingCard.tsx'
import SignInPrompt from '../components/SignInPrompt.tsx'
import { ErrorPanel, LoadingList } from '../components/StatusViews.tsx'
import { useI18n } from '../i18n/context.ts'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'
import { useSession } from '../session/context.ts'

/** The early-career postings that fit the signed-in user's profile best. */
export default function ForYouPage() {
  const { t, rich } = useI18n()
  const { me, status, error, refresh } = useSession()
  useDocumentTitle(`${t('forYou.title')} | Init`)
  const recommendations = useJson<Recommendation[]>(me ? RECOMMENDATIONS_URL : null)

  if (status === 'signedOut') {
    return <SignInPrompt title={t('forYou.title')} text={t('forYou.signIn')} />
  }
  if (status === 'error') {
    return <ErrorPanel error={error ?? new Error()} onRetry={refresh} />
  }
  if (recommendations.error) {
    return <ErrorPanel error={recommendations.error} onRetry={recommendations.retry} />
  }

  const profile = me?.profile
  const emptyProfile =
    profile !== undefined &&
    profile.skills.length === 0 &&
    profile.cities.length === 0 &&
    !profile.fieldOfStudy &&
    profile.studyYear === null
  const profileLink = (text: string, className: string) => (
    <Link to="/profile" className={className}>
      {text}
    </Link>
  )

  return (
    <section className="mx-auto max-w-3xl" aria-busy={recommendations.loading}>
      <h1 className="text-2xl font-bold tracking-tight">{t('forYou.title')}</h1>
      <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
        {rich('forYou.intro', {
          profile: profileLink(t('forYou.profileLink'), 'text-indigo-600 hover:underline dark:text-indigo-400'),
        })}
      </p>

      {emptyProfile && (
        <p className="mt-4 rounded-lg border border-indigo-200 bg-indigo-50 px-4 py-3 text-sm text-indigo-900 dark:border-indigo-900 dark:bg-indigo-950 dark:text-indigo-200">
          {rich('forYou.emptyProfile', {
            link: profileLink(t('forYou.emptyProfileLink'), 'font-medium underline'),
          })}
        </p>
      )}

      <div className="mt-6">
        {!recommendations.data ? (
          <LoadingList />
        ) : recommendations.data.length === 0 ? (
          <div className="card p-8 text-center text-sm text-slate-600 dark:text-slate-300">{t('forYou.none')}</div>
        ) : (
          <ul className="space-y-4">
            {recommendations.data.map(({ posting, match }) => (
              <li key={posting.id}>
                <PostingCard posting={posting} from="/for-you" match={match} />
              </li>
            ))}
          </ul>
        )}
      </div>
    </section>
  )
}
