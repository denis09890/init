import assert from 'node:assert/strict'
import { describe, it } from 'node:test'
import { describeReason } from './matchReasons.ts'

describe('describeReason', () => {
  it('writes the skills as a sentence in either language', () => {
    assert.equal(describeReason('en', { code: 'SKILLS_HAVE', values: ['Java', 'SQL'] }), 'You have Java and SQL')
    assert.equal(describeReason('ro', { code: 'SKILLS_HAVE', values: ['Java', 'SQL'] }), 'Ai Java și SQL')
  })

  it('agrees the Romanian verb with the number of missing skills', () => {
    assert.equal(describeReason('ro', { code: 'SKILLS_MISSING', values: ['Docker'] }), 'Lipsește Docker')
    assert.equal(describeReason('ro', { code: 'SKILLS_MISSING', values: ['Docker', 'AWS'] }), 'Lipsesc Docker și AWS')
  })

  it('fills in the place, the year and the field', () => {
    assert.equal(
      describeReason('en', { code: 'IN_YOUR_CITY', values: ['Cluj-Napoca'] }),
      'In Cluj-Napoca, one of your cities',
    )
    assert.equal(describeReason('ro', { code: 'FOR_STUDENTS', values: ['3'] }), 'Potrivit pentru studenți ca tine (anul 3)')
    assert.equal(describeReason('en', { code: 'FITS_FIELD', values: ['Law'] }), 'Fits your field (Law)')
  })

  it('needs no values for the other reasons', () => {
    assert.equal(describeReason('en', { code: 'REMOTE', values: [] }), 'Remote')
    assert.equal(describeReason('ro', { code: 'NOT_IN_YOUR_CITIES', values: [] }), 'Nu e în orașele tale preferate')
  })
})
