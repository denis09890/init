import assert from 'node:assert/strict'
import { describe, it } from 'node:test'
import { readCookie } from './cookies.ts'

describe('readCookie', () => {
  it('finds a cookie among several', () => {
    assert.equal(readCookie('theme=dark; XSRF-TOKEN=abc123; other=1', 'XSRF-TOKEN'), 'abc123')
  })

  it('decodes the value', () => {
    assert.equal(readCookie('XSRF-TOKEN=a%2Bb%3D', 'XSRF-TOKEN'), 'a+b=')
  })

  it('does not match a cookie whose name only ends the same way', () => {
    assert.equal(readCookie('MY-XSRF-TOKEN=nope', 'XSRF-TOKEN'), null)
  })

  it('is null when the cookie is missing or the string is empty', () => {
    assert.equal(readCookie('theme=dark', 'XSRF-TOKEN'), null)
    assert.equal(readCookie('', 'XSRF-TOKEN'), null)
  })
})
