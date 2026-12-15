import { api } from '@/lib/api/client'
import type { AuthResponse } from '@/lib/api/types'

export interface LoginInput {
  email: string
  password: string
}

export interface SignupInput {
  fullName: string
  email: string
  password: string
  joinCode: string
}

export interface ChangePasswordInput {
  currentPassword: string
  newPassword: string
}

export const authApi = {
  login: (input: LoginInput) => api<AuthResponse>('/auth/login', { method: 'POST', body: input, auth: false }),
  signup: (input: SignupInput) => api<AuthResponse>('/auth/signup', { method: 'POST', body: input, auth: false }),
  changePassword: (input: ChangePasswordInput) =>
    api<AuthResponse>('/auth/change-password', { method: 'POST', body: input }),
}
