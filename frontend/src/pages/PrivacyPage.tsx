import type { ReactNode } from 'react'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'

export default function PrivacyPage() {
  useDocumentTitle('Privacy | Init')
  return (
    <article className="mx-auto max-w-3xl space-y-5 text-slate-700 dark:text-slate-200">
      <h1 className="text-3xl font-bold tracking-tight text-slate-900 dark:text-slate-100">Privacy policy</h1>
      <p className="text-sm text-slate-500 dark:text-slate-400">Last updated: 29 November 2026</p>

      <p>
        Init lists early-career opportunities in Romania. Browsing never needs an account. This page explains
        what Init keeps when you sign in, and how to remove it.
      </p>

      <Section title="What Init stores">
        <ul className="list-disc space-y-1 pl-6">
          <li>
            Which provider you signed in with (GitHub or Google) and the user id that provider gives Init. Init
            never sees or stores your password.
          </li>
          <li>The display name and email address that the provider shares with Init.</li>
          <li>
            The profile you choose to fill in: field of study, year of study, skills and preferred cities.
          </li>
          <li>
            The postings you save to your applications, with the status and the private note you give them.
          </li>
          <li>
            Your saved searches (a name and the filters) and whether you want email alerts for them. Alert emails
            waiting to be sent are kept until they are sent, and for 30 days afterwards.
          </li>
          <li>A session cookie that keeps you signed in, and a security cookie that protects your changes.</li>
        </ul>
      </Section>

      <Section title="What Init does with it">
        <p>
          Only what you see on the site: your profile and the match score built on it, your applications and saved
          searches. If you switch on email alerts, your email address and the list of new postings go to Brevo, the
          service that delivers the email, and nothing else. Init does not sell or share your data, shows no
          advertising and uses no tracking or analytics cookies.
        </p>
      </Section>

      <Section title="Where it is kept">
        <p>
          The application runs on Render and the database on Neon, both in Frankfurt, Germany. Sign-in goes through
          GitHub or Google under their own privacy policies; Init asks them only for your basic profile and email.
        </p>
      </Section>

      <Section title="How long, and how to delete it">
        <p>
          Your data stays until you delete your account. On your profile page, &ldquo;Delete my account&rdquo;
          removes your account, profile, applications, saved searches and pending emails at once. Signing out ends
          your session.
        </p>
      </Section>

      <Section title="Job postings">
        <p>
          Postings come from companies&rsquo; public career pages and job-board APIs. Init shows a short preview and
          links to the original posting; it stores no personal data of recruiters.
        </p>
      </Section>

      <Section title="Contact">
        <p>
          Questions or requests about your data: open an issue on{' '}
          <a
            href="https://github.com/denis09890/init/issues"
            target="_blank"
            rel="noopener noreferrer"
            className="text-indigo-600 hover:underline dark:text-indigo-400"
          >
            the project&rsquo;s GitHub page
          </a>
          .
        </p>
      </Section>
    </article>
  )
}

interface SectionProps {
  title: string
  children: ReactNode
}

function Section({ title, children }: SectionProps) {
  return (
    <section className="space-y-2">
      <h2 className="text-lg font-semibold text-slate-900 dark:text-slate-100">{title}</h2>
      {children}
    </section>
  )
}
