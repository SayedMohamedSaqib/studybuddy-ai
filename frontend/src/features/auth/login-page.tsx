import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { Link, useLocation, useNavigate } from 'react-router'
import { Button } from '@/components/ui/button'
import { Field, Input } from '@/components/ui/input'
import { errorMessage } from '@/lib/api/errors'
import { useAuthStore } from '@/lib/auth/auth-store'
import { homeFor } from '@/lib/auth/roles'
import { authApi } from './api'
import { AuthLayout } from './auth-layout'
import { loginSchema, type LoginForm } from './schemas'

export function LoginPage() {
  const setSession = useAuthStore((s) => s.setSession)
  const navigate = useNavigate()
  const location = useLocation()
  const [serverError, setServerError] = useState<string | null>(null)
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginForm>({ resolver: zodResolver(loginSchema) })

  async function onSubmit(values: LoginForm) {
    setServerError(null)
    try {
      const session = await authApi.login(values)
      setSession(session)
      const from = (location.state as { from?: string } | null)?.from
      navigate(session.user.mustChangePassword ? '/account/password' : (from ?? homeFor(session.user.role)), {
        replace: true,
      })
    } catch (e) {
      setServerError(errorMessage(e))
    }
  }

  return (
    <AuthLayout title="Welcome back" subtitle="Sign in to continue learning.">
      <form className="space-y-4" onSubmit={handleSubmit(onSubmit)} noValidate>
        <Field label="Email" htmlFor="email" error={errors.email?.message}>
          <Input id="email" type="email" autoComplete="email" aria-invalid={!!errors.email} {...register('email')} />
        </Field>
        <Field label="Password" htmlFor="password" error={errors.password?.message}>
          <Input
            id="password"
            type="password"
            autoComplete="current-password"
            aria-invalid={!!errors.password}
            {...register('password')}
          />
        </Field>
        {serverError && (
          <p className="rounded-[var(--radius-control)] bg-danger-soft px-3 py-2 text-sm text-danger" role="alert">
            {serverError}
          </p>
        )}
        <Button type="submit" className="w-full" size="lg" loading={isSubmitting}>
          Sign in
        </Button>
      </form>
      <p className="mt-6 text-center text-sm text-muted">
        New student?{' '}
        <Link to="/signup" className="font-semibold text-primary hover:underline">
          Join your class
        </Link>
      </p>
      <p className="mt-2 text-center text-xs text-muted">Teachers get their account from the school admin.</p>
    </AuthLayout>
  )
}
