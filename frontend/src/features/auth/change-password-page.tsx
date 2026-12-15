import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { useNavigate } from 'react-router'
import { toast } from 'sonner'
import { Button } from '@/components/ui/button'
import { Field, Input } from '@/components/ui/input'
import { logout } from '@/lib/api/client'
import { errorMessage } from '@/lib/api/errors'
import { useAuthStore } from '@/lib/auth/auth-store'
import { homeFor } from '@/lib/auth/roles'
import { authApi } from './api'
import { AuthLayout } from './auth-layout'
import { changePasswordSchema, type ChangePasswordForm } from './schemas'

export function ChangePasswordPage() {
  const { user, setSession } = useAuthStore()
  const navigate = useNavigate()
  const [serverError, setServerError] = useState<string | null>(null)
  const forced = user?.mustChangePassword ?? false
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<ChangePasswordForm>({ resolver: zodResolver(changePasswordSchema) })

  async function onSubmit(values: ChangePasswordForm) {
    setServerError(null)
    try {
      const session = await authApi.changePassword({
        currentPassword: values.currentPassword,
        newPassword: values.newPassword,
      })
      setSession(session)
      toast.success('Password updated')
      navigate(homeFor(session.user.role), { replace: true })
    } catch (e) {
      setServerError(errorMessage(e))
    }
  }

  return (
    <AuthLayout
      title={forced ? 'Set your own password' : 'Change password'}
      subtitle={
        forced
          ? 'You signed in with a temporary password. Choose a new one to continue.'
          : 'Other devices will be signed out.'
      }
    >
      <form className="space-y-4" onSubmit={handleSubmit(onSubmit)} noValidate>
        <Field
          label={forced ? 'Temporary password' : 'Current password'}
          htmlFor="currentPassword"
          error={errors.currentPassword?.message}
        >
          <Input
            id="currentPassword"
            type="password"
            autoComplete="current-password"
            aria-invalid={!!errors.currentPassword}
            {...register('currentPassword')}
          />
        </Field>
        <Field label="New password" htmlFor="newPassword" error={errors.newPassword?.message}>
          <Input
            id="newPassword"
            type="password"
            autoComplete="new-password"
            aria-invalid={!!errors.newPassword}
            {...register('newPassword')}
          />
        </Field>
        <Field label="Confirm new password" htmlFor="confirmPassword" error={errors.confirmPassword?.message}>
          <Input
            id="confirmPassword"
            type="password"
            autoComplete="new-password"
            aria-invalid={!!errors.confirmPassword}
            {...register('confirmPassword')}
          />
        </Field>
        {serverError && (
          <p className="rounded-[var(--radius-control)] bg-danger-soft px-3 py-2 text-sm text-danger" role="alert">
            {serverError}
          </p>
        )}
        <Button type="submit" className="w-full" size="lg" loading={isSubmitting}>
          Save password
        </Button>
        {forced ? (
          <Button
            type="button"
            variant="ghost"
            className="w-full"
            onClick={async () => {
              await logout()
              navigate('/login', { replace: true })
            }}
          >
            Sign out instead
          </Button>
        ) : (
          <Button type="button" variant="ghost" className="w-full" onClick={() => navigate(-1)}>
            Cancel
          </Button>
        )}
      </form>
    </AuthLayout>
  )
}
