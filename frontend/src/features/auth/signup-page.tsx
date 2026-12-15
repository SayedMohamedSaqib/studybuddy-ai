import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { Link, useNavigate } from 'react-router'
import { Button } from '@/components/ui/button'
import { Field, Input } from '@/components/ui/input'
import { errorMessage } from '@/lib/api/errors'
import { useAuthStore } from '@/lib/auth/auth-store'
import { authApi } from './api'
import { AuthLayout } from './auth-layout'
import { signupSchema, type SignupForm } from './schemas'

export function SignupPage() {
  const setSession = useAuthStore((s) => s.setSession)
  const navigate = useNavigate()
  const [serverError, setServerError] = useState<string | null>(null)
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<SignupForm>({ resolver: zodResolver(signupSchema) })

  async function onSubmit(values: SignupForm) {
    setServerError(null)
    try {
      setSession(await authApi.signup({ ...values, joinCode: values.joinCode.trim().toUpperCase() }))
      navigate('/s', { replace: true })
    } catch (e) {
      setServerError(errorMessage(e))
    }
  }

  return (
    <AuthLayout title="Join your class" subtitle="Create your student account with the code from your teacher.">
      <form className="space-y-4" onSubmit={handleSubmit(onSubmit)} noValidate>
        <Field label="Class code" htmlFor="joinCode" error={errors.joinCode?.message} hint="8 characters, e.g. K7MPQ2XR">
          <Input
            id="joinCode"
            autoComplete="off"
            className="font-mono uppercase tracking-widest"
            aria-invalid={!!errors.joinCode}
            {...register('joinCode')}
          />
        </Field>
        <Field label="Full name" htmlFor="fullName" error={errors.fullName?.message}>
          <Input id="fullName" autoComplete="name" aria-invalid={!!errors.fullName} {...register('fullName')} />
        </Field>
        <Field label="Email" htmlFor="email" error={errors.email?.message}>
          <Input id="email" type="email" autoComplete="email" aria-invalid={!!errors.email} {...register('email')} />
        </Field>
        <Field
          label="Password"
          htmlFor="password"
          error={errors.password?.message}
          hint="At least 8 characters, with a letter and a number"
        >
          <Input
            id="password"
            type="password"
            autoComplete="new-password"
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
          Create account
        </Button>
      </form>
      <p className="mt-6 text-center text-sm text-muted">
        Already have an account?{' '}
        <Link to="/login" className="font-semibold text-primary hover:underline">
          Sign in
        </Link>
      </p>
    </AuthLayout>
  )
}
