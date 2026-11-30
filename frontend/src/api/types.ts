// Mirrors the JSON of the backend API (see docs/ARCHITECTURE.md, "REST API").
// The value lists are `as const` arrays rather than enums: they double as the allowed values when
// parsing the URL, and the TypeScript config forbids enums.

export const DOMAINS = [
  'SOFTWARE',
  'DATA',
  'ENGINEERING',
  'DESIGN',
  'PRODUCT',
  'FINANCE',
  'MARKETING',
  'SALES',
  'HR',
  'LEGAL',
  'OPERATIONS',
  'CUSTOMER_SUPPORT',
  'RESEARCH',
  'OTHER',
] as const
export type Domain = (typeof DOMAINS)[number]

export const OPPORTUNITY_TYPES = [
  'INTERNSHIP',
  'WORKING_STUDENT',
  'GRADUATE_PROGRAM',
  'JUNIOR',
  'OTHER',
] as const
export type OpportunityType = (typeof OPPORTUNITY_TYPES)[number]

export const REMOTE_TYPES = ['ONSITE', 'HYBRID', 'REMOTE', 'UNKNOWN'] as const
export type RemoteType = (typeof REMOTE_TYPES)[number]

export type Seniority = 'INTERN' | 'ENTRY' | 'JUNIOR' | 'MID' | 'SENIOR' | 'LEAD' | 'UNKNOWN'

export type PostingStatus = 'OPEN' | 'CLOSED'

export interface CompanyRef {
  name: string
  slug: string
}

/** A posting: a short snippet and a link to the original, never the full description. */
export interface Posting {
  id: number
  title: string
  company: CompanyRef
  url: string
  locations: string[]
  remoteType: RemoteType
  snippet: string | null
  postedAt: string | null
  firstSeenAt: string
  lastSeenAt: string
  closedAt: string | null
  status: PostingStatus
  earlyCareer: boolean
  locationEligible: boolean
  opportunityType: OpportunityType
  domain: Domain
  seniority: Seniority
  language: string | null
  paid: boolean | null
  /** Skills the posting mentions, from a fixed vocabulary (e.g. "Java", "Power BI", "German"). */
  skills: string[]
}

export interface Profile {
  fieldOfStudy: string | null
  /** 1-6, or null when not said. */
  studyYear: number | null
  /** Names from `GET /api/skills`. */
  skills: string[]
  cities: string[]
}

/** The signed-in user (`GET /api/me`); the API answers 401 to visitors. */
export interface Me {
  /** `github` or `google`. */
  provider: string
  displayName: string | null
  email: string | null
  /** `en` or `ro`: the language of the user's alert emails. */
  language: string
  profile: Profile
}

export const MATCH_REASON_CODES = [
  'SKILLS_HAVE',
  'SKILLS_MISSING',
  'NO_SKILLS_LISTED',
  'REMOTE',
  'IN_YOUR_CITY',
  'NOT_IN_YOUR_CITIES',
  'FOR_STUDENTS',
  'FOR_FINAL_YEARS',
  'JUNIOR_OR_GRADUATE',
  'NOT_EARLY_CAREER',
  'FITS_FIELD',
] as const
export type MatchReasonCode = (typeof MATCH_REASON_CODES)[number]

/** One part of a score's explanation; the page writes it as a sentence in the reader's language. */
export interface MatchReason {
  code: MatchReasonCode
  /** Skills, a location, a year of study or a field, depending on the code. */
  values: string[]
}

/** How well a posting fits the signed-in user's profile (`GET /api/me/matches`). */
export interface MatchScore {
  postingId: number
  /** 0-100, or null when the profile says nothing that can be compared with the posting. */
  score: number | null
  matchedSkills: string[]
  missingSkills: string[]
  /** One per part of the score, most important first. */
  reasons: MatchReason[]
}

export interface Recommendation {
  posting: Posting
  match: MatchScore
}

/** Where an application stands, in the order it usually goes; REJECTED can follow any step. */
export const APPLICATION_STATUSES = ['SAVED', 'APPLIED', 'INTERVIEW', 'OFFER', 'REJECTED'] as const
export type ApplicationStatus = (typeof APPLICATION_STATUSES)[number]

/** A posting in the signed-in user's tracker (`GET /api/me/applications`). */
export interface TrackedApplication {
  posting: Posting
  status: ApplicationStatus
  note: string | null
  createdAt: string
  updatedAt: string
}

/** A saved search (`GET /api/me/searches`). */
export interface SavedSearch {
  id: number
  name: string
  /** The postings API query string, e.g. `q=java&city=cluj`; also the page URL's query. */
  query: string
  emailAlerts: boolean
  /** Postings first seen since the search was last opened. */
  newPostings: number
  lastViewedAt: string
  createdAt: string
}

/** A company with many recent early-career postings (`GET /api/companies/hiring-now`). */
export interface HiringCompany {
  name: string
  slug: string
  newPostings: number
}

export interface Page<T> {
  items: T[]
  page: number
  size: number
  totalItems: number
  totalPages: number
}

export interface Company {
  name: string
  slug: string
  website: string | null
  openPostings: number
  earlyCareerPostings: number
}
