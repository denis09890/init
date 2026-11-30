import assert from 'node:assert/strict'
import { describe, it } from 'node:test'
import { EMPTY_FILTERS } from './filters.ts'
import { savedSearchQuery, suggestSearchName } from './searches.ts'

describe('savedSearchQuery', () => {
  it('stores the filters with the API parameter names and without the page', () => {
    const query = savedSearchQuery({ ...EMPTY_FILTERS, q: 'java', city: 'Cluj', types: ['INTERNSHIP'], page: 3 })

    assert.equal(query, 'q=java&type=INTERNSHIP&city=Cluj')
  })

  it('is empty for the default feed', () => {
    assert.equal(savedSearchQuery(EMPTY_FILTERS), '')
  })
})

describe('suggestSearchName', () => {
  it('names the search after its filters, in the page language', () => {
    const filters = { ...EMPTY_FILTERS, q: 'java', city: 'Cluj', types: ['INTERNSHIP' as const], remote: 'HYBRID' as const }

    assert.equal(suggestSearchName(filters, 'en'), 'java · Cluj · Internship · Hybrid')
    assert.equal(suggestSearchName(filters, 'ro'), 'java · Cluj · Internship · Hibrid')
  })

  it('falls back to a generic name and stays within 100 characters', () => {
    assert.equal(suggestSearchName(EMPTY_FILTERS, 'en'), 'All postings')
    assert.equal(suggestSearchName(EMPTY_FILTERS, 'ro'), 'Toate anunțurile')
    assert.equal(suggestSearchName({ ...EMPTY_FILTERS, q: 'x'.repeat(150) }, 'en').length, 100)
  })
})
