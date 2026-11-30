// The visitor's settings live in this browser (localStorage): they work without an account and belong
// to the device. Every access is guarded, since a private window or blocked site data can make it throw.
import { RETURN_TO_KEY, safeReturnPath } from './preferences.ts'

export function readStored(key: string): string | null {
  try {
    return window.localStorage.getItem(key)
  } catch {
    return null
  }
}

export function writeStored(key: string, value: string): void {
  try {
    window.localStorage.setItem(key, value)
  } catch {
    // the setting then lasts until the page is reloaded
  }
}

/** Remembers the current page before leaving for GitHub or Google. */
export function rememberReturnPath(path: string): void {
  try {
    window.sessionStorage.setItem(RETURN_TO_KEY, path)
  } catch {
    // the user then lands on the postings page
  }
}

/** The page to go back to after signing in, once. */
export function takeReturnPath(): string | null {
  try {
    const value = window.sessionStorage.getItem(RETURN_TO_KEY)
    window.sessionStorage.removeItem(RETURN_TO_KEY)
    return safeReturnPath(value)
  } catch {
    return null
  }
}
