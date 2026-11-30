import type { ReactNode } from 'react'
import { useI18n } from '../i18n/context.ts'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'

/** The privacy policy, written out in each language rather than assembled from fragments. */
export default function PrivacyPage() {
  const { t, language } = useI18n()
  useDocumentTitle(`${t('privacy.title')} | Init`)
  return (
    <article className="mx-auto max-w-3xl space-y-5 text-slate-700 dark:text-slate-200">
      <h1 className="text-3xl font-bold tracking-tight text-slate-900 dark:text-slate-100">{t('privacy.title')}</h1>
      {language === 'ro' ? <Romanian /> : <English />}
    </article>
  )
}

const ISSUES_URL = 'https://github.com/denis09890/init/issues'

function English() {
  return (
    <>
      <p className="text-sm text-slate-500 dark:text-slate-400">Last updated: 30 November 2026</p>

      <p>
        Init lists early-career opportunities in Romania. Browsing never needs an account. This page explains what
        Init keeps when you sign in, and how to remove it.
      </p>

      <Section title="What Init stores">
        <ul className="list-disc space-y-1 pl-6">
          <li>
            Which provider you signed in with (GitHub or Google) and the user id that provider gives Init. Init never
            sees or stores your password.
          </li>
          <li>The display name and email address that the provider shares with Init.</li>
          <li>The profile you choose to fill in: field of study, year of study, skills and preferred cities.</li>
          <li>The postings you save to your applications, with the status and the private note you give them.</li>
          <li>
            Your saved searches (a name and the filters) and whether you want email alerts for them. Alert emails
            waiting to be sent are kept until they are sent, and for 30 days afterwards.
          </li>
          <li>
            The language you read Init in, so alert emails use it too. Your theme and language choices are also kept in
            your browser, for visitors as well.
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
          Your data stays until you delete your account. On your profile page, &ldquo;Delete my account&rdquo; removes
          your account, profile, applications, saved searches and pending emails at once. Signing out ends your
          session.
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
          Questions or requests about your data: open an issue on <IssuesLink>the project&rsquo;s GitHub page</IssuesLink>.
        </p>
      </Section>
    </>
  )
}

function Romanian() {
  return (
    <>
      <p className="text-sm text-slate-500 dark:text-slate-400">Ultima actualizare: 30 noiembrie 2026</p>

      <p>
        Init adună oportunități pentru început de carieră în România. Pentru a răsfoi anunțurile nu ai nevoie de cont.
        Pagina aceasta explică ce păstrează Init când te conectezi și cum ștergi aceste date.
      </p>

      <Section title="Ce păstrează Init">
        <ul className="list-disc space-y-1 pl-6">
          <li>
            Serviciul cu care te-ai conectat (GitHub sau Google) și identificatorul de utilizator pe care ni-l dă acesta.
            Init nu vede și nu păstrează niciodată parola ta.
          </li>
          <li>Numele afișat și adresa de email pe care serviciul le împărtășește cu Init.</li>
          <li>Profilul pe care alegi să-l completezi: domeniul de studiu, anul, skill-urile și orașele preferate.</li>
          <li>Anunțurile salvate în aplicările tale, cu statusul și notița privată pe care le adaugi.</li>
          <li>
            Căutările salvate (un nume și filtrele) și dacă vrei alerte pe email pentru ele. Emailurile de alertă care
            așteaptă să fie trimise sunt păstrate până la trimitere și încă 30 de zile după aceea.
          </li>
          <li>
            Limba în care folosești Init, ca alertele pe email să fie în aceeași limbă. Tema și limba alese sunt păstrate
            și în browserul tău, inclusiv pentru vizitatori.
          </li>
          <li>Un cookie de sesiune care te ține conectat și un cookie de securitate care îți protejează modificările.</li>
        </ul>
      </Section>

      <Section title="Ce face Init cu ele">
        <p>
          Doar ce vezi pe site: profilul tău și scorul de potrivire construit pe el, aplicările și căutările salvate.
          Dacă pornești alertele pe email, adresa ta de email și lista anunțurilor noi ajung la Brevo, serviciul care
          livrează emailul, și nimic altceva. Init nu vinde și nu împărtășește datele tale, nu are reclame și nu
          folosește cookie-uri de urmărire sau de analiză.
        </p>
      </Section>

      <Section title="Unde sunt păstrate">
        <p>
          Aplicația rulează pe Render, iar baza de date pe Neon, ambele la Frankfurt, în Germania. Conectarea trece prin
          GitHub sau Google, conform politicilor lor de confidențialitate; Init le cere doar profilul de bază și emailul.
        </p>
      </Section>

      <Section title="Cât timp și cum le ștergi">
        <p>
          Datele rămân până îți ștergi contul. Pe pagina de profil, &bdquo;Șterge-mi contul&rdquo; elimină dintr-odată
          contul, profilul, aplicările, căutările salvate și emailurile în așteptare. Deconectarea îți încheie sesiunea.
        </p>
      </Section>

      <Section title="Anunțurile">
        <p>
          Anunțurile provin din paginile publice de cariere ale companiilor și din API-urile platformelor de recrutare.
          Init arată o scurtă previzualizare și trimite la anunțul original; nu păstrează date personale ale
          recrutorilor.
        </p>
      </Section>

      <Section title="Contact">
        <p>
          Întrebări sau cereri despre datele tale: deschide un issue pe{' '}
          <IssuesLink>pagina de GitHub a proiectului</IssuesLink>.
        </p>
      </Section>
    </>
  )
}

function IssuesLink({ children }: { children: ReactNode }) {
  return (
    <a
      href={ISSUES_URL}
      target="_blank"
      rel="noopener noreferrer"
      className="text-indigo-600 hover:underline dark:text-indigo-400"
    >
      {children}
    </a>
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
