import { create } from 'zustand'
import type { AuthResponse, Me } from '@/lib/api/types'

type Status = 'loading' | 'authenticated' | 'anonymous'

interface AuthState {
  /** "loading" until the first refresh attempt on page load has finished. */
  status: Status
  /** Kept only in memory (never localStorage), so scripts on the page can't steal it from storage. */
  accessToken: string | null
  user: Me | null
  setSession: (response: AuthResponse) => void
  setUser: (user: Me) => void
  clear: () => void
}

export const useAuthStore = create<AuthState>((set) => ({
  status: 'loading',
  accessToken: null,
  user: null,
  setSession: (response) => set({ status: 'authenticated', accessToken: response.accessToken, user: response.user }),
  setUser: (user) => set({ user }),
  clear: () => set({ status: 'anonymous', accessToken: null, user: null }),
}))
