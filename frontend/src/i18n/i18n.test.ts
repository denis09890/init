import assert from 'node:assert/strict'
import { describe, it } from 'node:test'
import { detectLanguage, formatList, splitTemplate, translate, translatePlural } from './i18n.ts'
import { en, ro } from './messages.ts'

describe('detectLanguage', () => {
  it('keeps the language the visitor chose', () => {
    assert.equal(detectLanguage('ro', ['en-US']), 'ro')
    assert.equal(detectLanguage('en', ['ro-RO']), 'en')
  })

  it('otherwise follows the browser, and falls back to English', () => {
    assert.equal(detectLanguage(null, ['ro-RO', 'en']), 'ro')
    assert.equal(detectLanguage(null, ['de-DE', 'ro']), 'ro')
    assert.equal(detectLanguage('fr', ['fr-FR']), 'en')
    assert.equal(detectLanguage(null, []), 'en')
  })
})

describe('translate', () => {
  it('fills in the placeholders', () => {
    assert.equal(translate('en', 'pagination.page', { page: 2, total: 5 }), 'Page 2 of 5')
    assert.equal(translate('ro', 'pagination.page', { page: 2, total: 5 }), 'Pagina 2 din 5')
  })

  it('has every Romanian text, none of them empty', () => {
    assert.deepEqual(Object.keys(ro).sort(), Object.keys(en).sort())
    assert.deepEqual(
      Object.entries(ro).filter(([, text]) => text.trim() === ''),
      [],
    )
  })
})

describe('translatePlural', () => {
  it('uses the Romanian "de" from twenty on', () => {
    assert.equal(translatePlural('ro', 'feed.count', 1), '1 anunț')
    assert.equal(translatePlural('ro', 'feed.count', 3), '3 anunțuri')
    assert.equal(translatePlural('ro', 'feed.count', 20), '20 de anunțuri')
    assert.equal(translatePlural('ro', 'feed.count', 101), '101 anunțuri')
  })

  it('has one plural in English', () => {
    assert.equal(translatePlural('en', 'feed.count', 1), '1 posting')
    assert.equal(translatePlural('en', 'feed.count', 20), '20 postings')
  })
})

describe('formatList', () => {
  it('joins with the right conjunction', () => {
    assert.equal(formatList('en', ['Java', 'SQL', 'Docker']), 'Java, SQL, and Docker')
    assert.equal(formatList('ro', ['Java', 'SQL']), 'Java și SQL')
  })
})

describe('splitTemplate', () => {
  it('puts the nodes between the text', () => {
    assert.deepEqual(splitTemplate('Go to {link} now', { link: 'LINK' }), ['Go to ', 'LINK', ' now'])
    assert.deepEqual(splitTemplate('{link} first', { link: 1 }), [1, ' first'])
    assert.deepEqual(splitTemplate('no {other} here', { link: 1 }), ['no {other}', ' here'])
  })
})
