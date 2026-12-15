import { env } from '@/lib/env'
import { useAuthStore } from '@/lib/auth/auth-store'
import { ApiError } from './errors'
import type { AuthResponse } from './types'

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'
  body?: unknown
  /** false for login/signup: never send a (possibly expired) token there. */
  auth?: boolean
  signal?: AbortSignal
}

let refreshInFlight: Promise<boolean> | null = null

/**
 * Exchanges the httpOnly refresh cookie for a new access token.
 * Shared promise: if five requests get a 401 at once, only one refresh call is made.
 */
export function refreshSession(): Promise<boolean> {
  if (!refreshInFlight) {
    refreshInFlight = (async () => {
      try {
        const res = await fetch(`${env.apiBaseUrl}/auth/refresh`, {
          method: 'POST',
          credentials: 'include',
          headers: { 'X-CSRF-Guard': '1' },
        })
        if (!res.ok) {
          useAuthStore.getState().clear()
          return false
        }
        useAuthStore.getState().setSession((await res.json()) as AuthResponse)
        return true
      } catch {
        useAuthStore.getState().clear()
        return false
      }
    })().finally(() => {
      refreshInFlight = null
    })
  }
  return refreshInFlight
}

/** Calls our API. Throws ApiError for error responses; retries once after refreshing on 401. */
export async function api<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const useAuth = options.auth !== false

  const send = () => {
    const headers: Record<string, string> = { Accept: 'application/json' }
    if (options.body !== undefined) headers['Content-Type'] = 'application/json'
    const token = useAuthStore.getState().accessToken
    if (useAuth && token) headers.Authorization = `Bearer ${token}`
    return fetch(`${env.apiBaseUrl}${path}`, {
      method: options.method ?? 'GET',
      headers,
      body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
      credentials: 'include',
      signal: options.signal,
    })
  }

  let res = await send()
  if (res.status === 401 && useAuth && (await refreshSession())) {
    res = await send()
  }
  if (!res.ok) {
    throw await ApiError.from(res)
  }
  if (res.status === 204) {
    return undefined as T
  }
  return (await res.json()) as T
}

/** Ends the session on the server (revokes the refresh cookie) and locally. */
export async function logout() {
  try {
    await fetch(`${env.apiBaseUrl}/auth/logout`, {
      method: 'POST',
      credentials: 'include',
      headers: { 'X-CSRF-Guard': '1' },
    })
  } finally {
    useAuthStore.getState().clear()
  }
}
