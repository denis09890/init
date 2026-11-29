import assert from 'node:assert/strict'
import { describe, it } from 'node:test'
import type { ApplicationStatus, Posting, TrackedApplication } from '../api/types.ts'
import { groupByStatus, statusByPosting } from './tracker.ts'

function tracked(id: number, status: ApplicationStatus): TrackedApplication {
  return {
    posting: { id, title: `Posting ${id}` } as Posting,
    status,
    note: null,
    createdAt: '2026-11-29T10:00:00Z',
    updatedAt: '2026-11-29T10:00:00Z',
  }
}

describe('groupByStatus', () => {
  it('puts every posting under its status and keeps the order', () => {
    const groups = groupByStatus([tracked(1, 'APPLIED'), tracked(2, 'SAVED'), tracked(3, 'APPLIED')])

    assert.deepEqual(
      groups.APPLIED.map((application) => application.posting.id),
      [1, 3],
    )
    assert.deepEqual(
      groups.SAVED.map((application) => application.posting.id),
      [2],
    )
  })

  it('has an empty list for a status nobody uses', () => {
    const groups = groupByStatus([])

    assert.deepEqual(Object.keys(groups), ['SAVED', 'APPLIED', 'INTERVIEW', 'OFFER', 'REJECTED'])
    assert.deepEqual(groups.OFFER, [])
  })
})

describe('statusByPosting', () => {
  it('maps posting ids to their status', () => {
    const statuses = statusByPosting([tracked(4, 'OFFER')])

    assert.equal(statuses.get(4), 'OFFER')
    assert.equal(statuses.get(5), undefined)
  })
})
