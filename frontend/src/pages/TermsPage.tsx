import type { ReactNode } from 'react'
import { Link } from 'react-router'
import { useI18n } from '../i18n/context.ts'
import { useDocumentTitle } from '../lib/useDocumentTitle.ts'

/** The terms of use, written out in each language like the privacy policy. */
export default function TermsPage() {
  const { t, language } = useI18n()
  useDocumentTitle(`${t('terms.title')} | Init`)
  return (
    <article className="mx-auto max-w-3xl space-y-5 text-slate-700 dark:text-slate-200">
      <h1 className="text-3xl font-bold tracking-tight text-slate-900 dark:text-slate-100">{t('terms.title')}</h1>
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
        Init is a free, non-commercial project that gathers early-career opportunities in Romania in one place. By
        using the site you accept these terms. If you do not, please do not use it.
      </p>

      <Section title="1. What Init is">
        <p>
          Init collects job postings from companies&rsquo; public career pages and job-board APIs, shows a short
          preview and links to the original posting. Init is not an employer, a recruiter or a recruitment agency,
          takes no part in any hiring process and does not receive applications: you apply on the company&rsquo;s own
          site.
        </p>
      </Section>

      <Section title="2. The postings">
        <ul className="list-disc space-y-1 pl-6">
          <li>
            The postings belong to the companies that published them. Init shows only an excerpt; the full text, the
            conditions and the deadline are on the original page.
          </li>
          <li>
            Init does not guarantee that a posting is accurate, complete or still open. Postings are refreshed
            automatically every few hours, so a role may already be closed.
          </li>
          <li>
            The type, domain, skills and match score of a posting are worked out automatically and can be wrong.
            Always check the original posting before you decide or apply.
          </li>
          <li>
            A company that wants a posting corrected or removed can ask for it through the contact below.
          </li>
        </ul>
      </Section>

      <Section title="3. Your account">
        <p>
          An account is optional; browsing needs none. You sign in with GitHub or Google, so the security of your
          account depends on them as well. You can delete your account at any time from your profile page. Accounts
          used to disrupt the site or to reach other users&rsquo; data may be suspended.
        </p>
      </Section>

      <Section title="4. Fair use">
        <ul className="list-disc space-y-1 pl-6">
          <li>Do not overload the site or its API, for example with automated mass requests.</li>
          <li>Do not try to reach other users&rsquo; data or to get around the site&rsquo;s security.</li>
          <li>Do not use the site to send spam or to collect information about other people.</li>
        </ul>
      </Section>

      <Section title="5. Email alerts">
        <p>
          Init sends emails only for the saved searches you switched alerts on for, at most one a day per search.
          Every email has a link to switch them off, and you can do it any time on your saved searches page.
        </p>
      </Section>

      <Section title="6. Availability and changes">
        <p>
          Init runs on free hosting and is offered &ldquo;as is&rdquo;, without any warranty. It may be slow to wake
          up, briefly unavailable, change its features or stop altogether.
        </p>
      </Section>

      <Section title="7. Liability">
        <p>
          As far as the law allows, the author of Init is not liable for decisions made on the basis of the site,
          for missed opportunities or deadlines, or for the content of the companies&rsquo; own sites.
        </p>
      </Section>

      <Section title="8. Code and trademarks">
        <p>
          The source code of Init is open under the MIT license. Company names, logos and posting texts belong to
          their owners.
        </p>
      </Section>

      <Section title="9. Privacy">
        <p>
          What Init stores about you and how to delete it is explained in the{' '}
          <Link to="/privacy" className="text-indigo-600 hover:underline dark:text-indigo-400">
            privacy policy
          </Link>
          .
        </p>
      </Section>

      <Section title="10. Changes to these terms, law and contact">
        <p>
          The date at the top shows the latest change; using the site after a change means you accept it. These
          terms are governed by Romanian law. Questions, requests and reports: open an issue on{' '}
          <IssuesLink>the project&rsquo;s GitHub page</IssuesLink>.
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
        Init este un proiect gratuit și necomercial care adună într-un singur loc oportunitățile pentru început de
        carieră din România. Folosind site-ul, accepți acești termeni. Dacă nu ești de acord, te rugăm să nu îl
        folosești.
      </p>

      <Section title="1. Ce este Init">
        <p>
          Init preia anunțuri din paginile publice de cariere ale companiilor și din API-urile platformelor de
          recrutare, arată o scurtă previzualizare și trimite la anunțul original. Init nu este angajator, recrutor sau
          agenție de recrutare, nu participă la niciun proces de angajare și nu primește aplicări: aplici pe site-ul
          companiei.
        </p>
      </Section>

      <Section title="2. Anunțurile">
        <ul className="list-disc space-y-1 pl-6">
          <li>
            Anunțurile aparțin companiilor care le-au publicat. Init arată doar un fragment; textul complet, condițiile și
            termenul limită sunt pe pagina originală.
          </li>
          <li>
            Init nu garantează că un anunț este corect, complet sau încă deschis. Anunțurile se actualizează automat la
            câteva ore, așa că un post poate fi deja închis.
          </li>
          <li>
            Tipul, domeniul, skill-urile și scorul de potrivire sunt stabilite automat și pot fi greșite. Verifică
            întotdeauna anunțul original înainte să decizi sau să aplici.
          </li>
          <li>O companie care vrea un anunț corectat sau scos poate cere asta prin datele de contact de mai jos.</li>
        </ul>
      </Section>

      <Section title="3. Contul tău">
        <p>
          Contul este opțional; pentru a răsfoi anunțurile nu ai nevoie de el. Te conectezi cu GitHub sau Google, deci
          securitatea contului depinde și de ele. Îți poți șterge contul oricând din pagina de profil. Conturile folosite
          pentru a perturba site-ul sau pentru a ajunge la datele altor utilizatori pot fi suspendate.
        </p>
      </Section>

      <Section title="4. Folosire corectă">
        <ul className="list-disc space-y-1 pl-6">
          <li>Nu suprasolicita site-ul sau API-ul lui, de exemplu cu cereri automate în masă.</li>
          <li>Nu încerca să ajungi la datele altor utilizatori sau să ocolești securitatea site-ului.</li>
          <li>Nu folosi site-ul pentru spam sau pentru a strânge informații despre alte persoane.</li>
        </ul>
      </Section>

      <Section title="5. Alertele pe email">
        <p>
          Init trimite emailuri doar pentru căutările salvate pentru care ai pornit alertele, cel mult unul pe zi pentru
          fiecare căutare. Fiecare email are un link pentru oprirea lor, iar din pagina căutărilor salvate le poți opri
          oricând.
        </p>
      </Section>

      <Section title="6. Disponibilitate și schimbări">
        <p>
          Init rulează pe găzduire gratuită și este oferit &bdquo;ca atare&rdquo;, fără nicio garanție. Se poate trezi
          greu, poate fi indisponibil pentru scurt timp, își poate schimba funcțiile sau poate fi oprit.
        </p>
      </Section>

      <Section title="7. Răspundere">
        <p>
          În limitele permise de lege, autorul Init nu răspunde pentru deciziile luate pe baza site-ului, pentru
          oportunități sau termene ratate ori pentru conținutul site-urilor companiilor.
        </p>
      </Section>

      <Section title="8. Cod și mărci">
        <p>
          Codul sursă al Init este deschis, sub licența MIT. Numele companiilor, siglele și textele anunțurilor aparțin
          proprietarilor lor.
        </p>
      </Section>

      <Section title="9. Confidențialitate">
        <p>
          Ce păstrează Init despre tine și cum ștergi aceste date este explicat în{' '}
          <Link to="/privacy" className="text-indigo-600 hover:underline dark:text-indigo-400">
            politica de confidențialitate
          </Link>
          .
        </p>
      </Section>

      <Section title="10. Modificări, lege aplicabilă și contact">
        <p>
          Data de sus arată ultima modificare; dacă folosești site-ul după o modificare, o accepți. Acești termeni sunt
          guvernați de legea română. Întrebări, cereri și sesizări: deschide un issue pe{' '}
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
