import { APPLICATION_STATUSES } from '../api/types.ts'
import type { ApplicationStatus, TrackedApplication } from '../api/types.ts'

/** The tracked postings per status, every status present, each list in the order given. */
export function groupByStatus(applications: readonly TrackedApplication[]): Record<ApplicationStatus, TrackedApplication[]> {
  const groups = Object.fromEntries(APPLICATION_STATUSES.map((status) => [status, [] as TrackedApplication[]])) as Record<
    ApplicationStatus,
    TrackedApplication[]
  >
  for (const application of applications) {
    groups[application.status].push(application)
  }
  return groups
}

/** The status of each tracked posting, by posting id. */
export function statusByPosting(applications: readonly TrackedApplication[]): Map<number, ApplicationStatus> {
  return new Map(applications.map((application) => [application.posting.id, application.status]))
}
