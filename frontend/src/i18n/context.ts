import { createContext, useContext } from 'react'
import type { ReactNode } from 'react'
import type { MessageKey } from './messages.ts'
import type { MessageParams, PluralKey, UiLanguage } from './i18n.ts'

/** The language of the page and the functions that write in it. */
export interface I18n {
  language: UiLanguage
  setLanguage: (language: UiLanguage) => void
  t: (key: MessageKey, params?: MessageParams) => string
  tp: (key: PluralKey, count: number, params?: MessageParams) => string
  /** Like `t`, with React elements (links) in place of some placeholders. */
  rich: (key: MessageKey, nodes: Record<string, ReactNode>, params?: MessageParams) => ReactNode[]
}

export const I18nContext = createContext<I18n | null>(null)

export function useI18n(): I18n {
  const i18n = useContext(I18nContext)
  if (i18n === null) {
    throw new Error('useI18n needs the AppProviders component above it')
  }
  return i18n
}
