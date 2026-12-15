import type { Role } from '@/lib/api/types'

/** Where each role lands after signing in. */
export function homeFor(role: Role | undefined): string {
  switch (role) {
    case 'ADMIN':
      return '/a'
    case 'TEACHER':
      return '/t'
    case 'STUDENT':
      return '/s'
    default:
      return '/login'
  }
}

export const roleLabel: Record<Role, string> = {
  ADMIN: 'Admin',
  TEACHER: 'Teacher',
  STUDENT: 'Student',
}
