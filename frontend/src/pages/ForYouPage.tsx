import { Link } from 'react-router'
import { ApiError } from '../api/client.ts'
import { ME_URL, PROVIDERS_URL, RECOMMENDATIONS_URL, signInUrl } from '../api/endpoints.ts'
import type { Me, Recommendation } from '../api/types.ts'
import { useJson } from '../api/useJson.ts'
import PostingCard from '../components/PostingCard.tsx'
import { ErrorPanel, LoadingList } from '../components/StatusViews.tsx'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'

/** The early-career postings that fit the signed-in user's profile best. */
export default function ForYouPage() {
  useDocumentTitle('For you | Init')
  const me = useJson<Me>(ME_URL)
  const recommendations = useJson<Recommendation[]>(me.data ? RECOMMENDATIONS_URL : null)
  const providers = useJson<string[]>(PROVIDERS_URL)

  if (me.error instanceof ApiError && me.error.status === 401) {
    return (
      <section className="mx-auto max-w-xl">
        <h1 className="text-2xl font-bold tracking-tight">For you</h1>
        <p className="mt-2 text-slate-600 dark:text-slate-300">
          Sign in and fill in your profile to see the postings that fit you best, and why.
        </p>
        <div className="mt-4 flex gap-2">
          {(providers.data ?? []).map((provider) => (
            <a key={provider} href={signInUrl(provider)} className="btn-primary">
              Sign in with {provider === 'github' ? 'GitHub' : provider === 'google' ? 'Google' : provider}
            </a>
          ))}
        </div>
      </section>
    )
  }
  if (me.error) {
    return <ErrorPanel error={me.error} onRetry={me.retry} />
  }
  if (recommendations.error) {
    return <ErrorPanel error={recommendations.error} onRetry={recommendations.retry} />
  }

  const profile = me.data?.profile
  const emptyProfile =
    profile !== undefined &&
    profile.skills.length === 0 &&
    profile.cities.length === 0 &&
    !profile.fieldOfStudy &&
    profile.studyYear === null

  return (
    <section className="mx-auto max-w-3xl" aria-busy={recommendations.loading}>
      <h1 className="text-2xl font-bold tracking-tight">For you</h1>
      <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
        Open early-career postings ranked by how well they fit your{' '}
        <Link to="/profile" className="text-indigo-600 hover:underline dark:text-indigo-400">
          profile
        </Link>
        : skills, cities, year of study and field.
      </p>

      {emptyProfile && (
        <p className="mt-4 rounded-lg border border-indigo-200 bg-indigo-50 px-4 py-3 text-sm text-indigo-900 dark:border-indigo-900 dark:bg-indigo-950 dark:text-indigo-200">
          Your profile is empty, so every posting scores about the same.{' '}
          <Link to="/profile" className="font-medium underline">
            Add your skills and cities
          </Link>{' '}
          for a useful ranking.
        </p>
      )}

      <div className="mt-6">
        {!recommendations.data ? (
          <LoadingList />
        ) : recommendations.data.length === 0 ? (
          <div className="card p-8 text-center text-sm text-slate-600 dark:text-slate-300">
            There are no open early-career postings right now.
          </div>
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
