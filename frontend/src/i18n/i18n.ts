import { en, ro } from './messages.ts'
import type { MessageKey } from './messages.ts'

/** The languages the site is written in. */
export const UI_LANGUAGES = ['en', 'ro'] as const
export type UiLanguage = (typeof UI_LANGUAGES)[number]

export const LANGUAGE_NAMES: Record<UiLanguage, string> = { en: 'English', ro: 'Română' }

const DICTIONARIES: Record<UiLanguage, Record<MessageKey, string>> = { en, ro }

/** Values for `{name}` placeholders. */
export type MessageParams = Record<string, string | number>

/** The keys that have `.one`, `.few` and `.other` forms. */
export type PluralKey = {
  [K in MessageKey]: K extends `${infer Base}.other` ? Base : never
}[MessageKey]

/**
 * The language a visitor sees: the one they chose before, else Romanian when the browser prefers it,
 * else English.
 */
export function detectLanguage(stored: string | null, browserLanguages: readonly string[]): UiLanguage {
  const chosen = UI_LANGUAGES.find((language) => language === stored)
  if (chosen) {
    return chosen
  }
  for (const tag of browserLanguages) {
    const primary = tag.toLowerCase().split('-')[0]
    const match = UI_LANGUAGES.find((language) => language === primary)
    if (match) {
      return match
    }
  }
  return 'en'
}

/** The text for `key`, with its placeholders filled in. */
export function translate(language: UiLanguage, key: MessageKey, params: MessageParams = {}): string {
  return fill(DICTIONARIES[language][key], params)
}

/** The plural form for `count` ("1 posting", "2 anunțuri", "20 de anunțuri"); `{count}` is filled in. */
export function translatePlural(
  language: UiLanguage,
  key: PluralKey,
  count: number,
  params: MessageParams = {},
): string {
  const category = new Intl.PluralRules(language).select(count)
  const form = (category === 'one' || category === 'few' ? `${key}.${category}` : `${key}.other`) as MessageKey
  return fill(DICTIONARIES[language][form], { count: count.toLocaleString(locale(language)), ...params })
}

/** "Java, SQL and Docker" / "Java, SQL și Docker". */
export function formatList(language: UiLanguage, items: readonly string[]): string {
  return new Intl.ListFormat(language, { style: 'long', type: 'conjunction' }).format(items)
}

/** The locale for dates and numbers: day-month-year in both languages. */
export function locale(language: UiLanguage): string {
  return language === 'ro' ? 'ro-RO' : 'en-GB'
}

/**
 * Splits a text around its `{name}` placeholders so React elements (links) can go in between:
 * `"Go to {link} now"` with `{ link: <a/> }` gives `["Go to ", <a/>, " now"]`.
 */
export function splitTemplate<T>(template: string, nodes: Record<string, T>): (string | T)[] {
  const parts: (string | T)[] = []
  let rest = template
  for (;;) {
    const match = /\{(\w+)\}/.exec(rest)
    if (!match) {
      break
    }
    const name = match[1]
    if (name in nodes) {
      parts.push(rest.slice(0, match.index), nodes[name])
    } else {
      parts.push(rest.slice(0, match.index + match[0].length))
    }
    rest = rest.slice(match.index + match[0].length)
  }
  parts.push(rest)
  return parts.filter((part) => part !== '')
}

function fill(template: string, params: MessageParams): string {
  return template.replace(/\{(\w+)\}/g, (placeholder, name: string) =>
    name in params ? String(params[name]) : placeholder,
  )
}
