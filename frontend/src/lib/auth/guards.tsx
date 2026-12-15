import { Navigate, Outlet, useLocation } from 'react-router'
import type { Role } from '@/lib/api/types'
import { FullPageSpinner } from '@/components/ui/spinner'
import { useAuthStore } from './auth-store'
import { homeFor } from './roles'

/**
 * Protects a group of routes. The backend enforces the same rules; this only decides what to show.
 * - not signed in → /login (and come back afterwards)
 * - temporary password → /account/password first
 * - wrong role → that role's home page
 */
export function RequireAuth({ roles }: { roles?: Role[] }) {
  const { status, user } = useAuthStore()
  const location = useLocation()

  if (status === 'loading') return <FullPageSpinner />
  if (status === 'anonymous' || !user) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />
  }
  if (user.mustChangePassword && location.pathname !== '/account/password') {
    return <Navigate to="/account/password" replace />
  }
  if (roles && !roles.includes(user.role)) {
    return <Navigate to={homeFor(user.role)} replace />
  }
  return <Outlet />
}

/** Login and sign-up pages: signed-in users go straight to their home page. */
export function PublicOnly() {
  const { status, user } = useAuthStore()
  if (status === 'loading') return <FullPageSpinner />
  if (status === 'authenticated' && user) return <Navigate to={homeFor(user.role)} replace />
  return <Outlet />
}

export function RootRedirect() {
  const { status, user } = useAuthStore()
  if (status === 'loading') return <FullPageSpinner />
  return <Navigate to={status === 'authenticated' ? homeFor(user?.role) : '/login'} replace />
}
