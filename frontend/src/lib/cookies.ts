/**
 * The value of one cookie in a `document.cookie` string, or null. Used to send the CSRF token back:
 * the server sets `XSRF-TOKEN` and expects it in the `X-XSRF-TOKEN` header of every change.
 */
export function readCookie(cookies: string, name: string): string | null {
  for (const part of cookies.split(';')) {
    const separator = part.indexOf('=')
    if (separator === -1) {
      continue
    }
    if (part.slice(0, separator).trim() === name) {
      return decodeURIComponent(part.slice(separator + 1).trim())
    }
  }
  return null
}
