import assert from 'node:assert/strict'
import { describe, it } from 'node:test'
import { formatDate, formatLocations, formatRelative, postedLabel } from './format.ts'

const NOW = new Date('2026-11-23T10:00:00Z')

describe('formatRelative', () => {
  it('says how many days ago', () => {
    assert.equal(formatRelative('2026-11-20T10:00:00Z', 'en', NOW), '3 days ago')
    assert.equal(formatRelative('2026-11-20T10:00:00Z', 'ro', NOW), 'acum 3 zile')
  })

  it('says today and yesterday in words', () => {
    assert.equal(formatRelative('2026-11-23T08:00:00Z', 'en', NOW), 'today')
    assert.equal(formatRelative('2026-11-22T10:00:00Z', 'en', NOW), 'yesterday')
    assert.equal(formatRelative('2026-11-22T10:00:00Z', 'ro', NOW), 'ieri')
  })

  it('switches to months and years for older dates', () => {
    assert.equal(formatRelative('2026-09-24T10:00:00Z', 'en', NOW), '2 months ago')
    assert.equal(formatRelative('2025-10-20T10:00:00Z', 'en', NOW), 'last year')
  })

  it('returns an empty string for an unreadable date', () => {
    assert.equal(formatRelative('not a date', 'en', NOW), '')
  })
})

describe('formatDate', () => {
  it('writes the day, month name and year', () => {
    assert.equal(formatDate('2026-11-20T10:00:00Z', 'en', 'UTC'), '20 Nov 2026')
    assert.match(formatDate('2026-11-20T10:00:00Z', 'ro', 'UTC'), /^20 nov\.? 2026$/)
  })

  it('returns an empty string for an unreadable date', () => {
    assert.equal(formatDate('nope', 'en'), '')
  })
})

describe('formatLocations', () => {
  it('joins several locations', () => {
    assert.equal(formatLocations(['Cluj-Napoca', 'Bucharest, RO'], 'en'), 'Cluj-Napoca / Bucharest, RO')
  })

  it('says so when there is none', () => {
    assert.equal(formatLocations([], 'en'), 'Location not specified')
    assert.equal(formatLocations([], 'ro'), 'Locație nespecificată')
  })
})

describe('postedLabel', () => {
  it('prefers the date of the posting itself', () => {
    const label = postedLabel({ postedAt: '2026-11-20T10:00:00Z', firstSeenAt: '2026-11-22T10:00:00Z' }, 'en')

    assert.match(label, /^Posted /)
  })

  it('falls back to when Init first saw it', () => {
    assert.match(postedLabel({ postedAt: null, firstSeenAt: '2026-11-22T10:00:00Z' }, 'en'), /^Added /)
    assert.match(postedLabel({ postedAt: null, firstSeenAt: '2026-11-22T10:00:00Z' }, 'ro'), /^Adăugat /)
  })
})
