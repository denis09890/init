import assert from 'node:assert/strict'
import { describe, it } from 'node:test'
import { isDark, parseTheme, safeReturnPath } from './preferences.ts'

describe('parseTheme', () => {
  it('reads a known theme and falls back to the system one', () => {
    assert.equal(parseTheme('dark'), 'dark')
    assert.equal(parseTheme('light'), 'light')
    assert.equal(parseTheme('purple'), 'system')
    assert.equal(parseTheme(null), 'system')
  })
})

describe('isDark', () => {
  it('follows the choice, or the system when there is none', () => {
    assert.equal(isDark('dark', false), true)
    assert.equal(isDark('light', true), false)
    assert.equal(isDark('system', true), true)
    assert.equal(isDark('system', false), false)
  })
})

describe('safeReturnPath', () => {
  it('accepts paths on this site', () => {
    assert.equal(safeReturnPath('/postings/42'), '/postings/42')
    assert.equal(safeReturnPath('/?q=java&city=cluj'), '/?q=java&city=cluj')
  })

  it('refuses anything that could leave the site', () => {
    assert.equal(safeReturnPath('https://evil.example'), null)
    assert.equal(safeReturnPath('//evil.example/x'), null)
    assert.equal(safeReturnPath('/\\evil.example'), null)
    assert.equal(safeReturnPath(null), null)
  })
})
