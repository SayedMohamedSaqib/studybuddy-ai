import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { UserPlus, Users } from 'lucide-react'
import { toast } from 'sonner'
import { z } from 'zod'
import { EmptyState, ErrorState, PageHeader } from '@/components/layout/page'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Field, Input } from '@/components/ui/input'
import { Spinner } from '@/components/ui/spinner'
import { errorMessage } from '@/lib/api/errors'
import type { UserSummary } from '@/lib/api/types'
import { formatDate } from '@/lib/utils'
import { useCreateTeacher, useResetPassword, useSetUserStatus, useTeachers } from './api'
import { TempPasswordNotice } from './temp-password-notice'

const schema = z.object({
  fullName: z.string().trim().min(2, 'Enter the full name').max(100),
  email: z.email('Enter a valid email'),
})
type Form = z.infer<typeof schema>

interface Notice {
  name: string
  email: string
  password: string
}

export function TeachersPage() {
  const teachers = useTeachers()
  const createTeacher = useCreateTeacher()
  const resetPassword = useResetPassword()
  const setStatus = useSetUserStatus()
  const [notice, setNotice] = useState<Notice | null>(null)
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<Form>({ resolver: zodResolver(schema) })

  function onCreate(values: Form) {
    createTeacher.mutate(values, {
      onSuccess: (res) => {
        setNotice({ name: res.user.fullName, email: res.user.email, password: res.temporaryPassword })
        reset()
        toast.success('Teacher account created')
      },
      onError: (e) => toast.error(errorMessage(e)),
    })
  }

  function onReset(t: UserSummary) {
    resetPassword.mutate(t.id, {
      onSuccess: (res) => setNotice({ name: t.fullName, email: t.email, password: res.temporaryPassword }),
      onError: (e) => toast.error(errorMessage(e)),
    })
  }

  function onToggleStatus(t: UserSummary) {
    const status = t.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
    setStatus.mutate(
      { userId: t.id, status },
      {
        onSuccess: () => toast.success(status === 'DISABLED' ? `${t.fullName} disabled` : `${t.fullName} enabled`),
        onError: (e) => toast.error(errorMessage(e)),
      },
    )
  }

  return (
    <>
      <PageHeader title="Teachers" description="Create teacher accounts. Teachers set their own password at first sign-in." />

      <div className="grid gap-6 lg:grid-cols-[minmax(0,1fr)_340px]">
        <div className="space-y-4">
          {notice && <TempPasswordNotice {...notice} onClose={() => setNotice(null)} />}

          {teachers.isPending ? (
            <div className="flex justify-center py-12 text-primary">
              <Spinner />
            </div>
          ) : teachers.isError ? (
            <ErrorState message={errorMessage(teachers.error)} onRetry={() => teachers.refetch()} />
          ) : teachers.data.length === 0 ? (
            <EmptyState icon={Users} title="No teachers yet" description="Add your first teacher with the form." />
          ) : (
            <Card className="overflow-hidden">
              <div className="overflow-x-auto">
                <table className="w-full text-sm">
                  <thead className="bg-subtle text-left text-xs uppercase tracking-wide text-muted">
                    <tr>
                      <th className="px-4 py-3 font-semibold">Name</th>
                      <th className="px-4 py-3 font-semibold">Status</th>
                      <th className="px-4 py-3 font-semibold">Last sign-in</th>
                      <th className="px-4 py-3" />
                    </tr>
                  </thead>
                  <tbody className="divide-y">
                    {teachers.data.map((t) => (
                      <tr key={t.id}>
                        <td className="px-4 py-3">
                          <p className="font-medium text-foreground">{t.fullName}</p>
                          <p className="text-xs text-muted">{t.email}</p>
                        </td>
                        <td className="px-4 py-3">
                          {t.status === 'DISABLED' ? (
                            <Badge tone="danger">Disabled</Badge>
                          ) : t.mustChangePassword ? (
                            <Badge tone="warning">Awaiting first sign-in</Badge>
                          ) : (
                            <Badge tone="success">Active</Badge>
                          )}
                        </td>
                        <td className="px-4 py-3 text-muted">{formatDate(t.lastLoginAt)}</td>
                        <td className="px-4 py-3">
                          <div className="flex justify-end gap-2">
                            <Button size="sm" variant="outline" onClick={() => onReset(t)} disabled={resetPassword.isPending}>
                              Reset password
                            </Button>
                            <Button size="sm" variant="ghost" onClick={() => onToggleStatus(t)} disabled={setStatus.isPending}>
                              {t.status === 'ACTIVE' ? 'Disable' : 'Enable'}
                            </Button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </Card>
          )}
        </div>

        <Card className="h-fit">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <UserPlus className="size-4 text-primary" aria-hidden="true" /> Add a teacher
            </CardTitle>
            <CardDescription>You'll get a one-time temporary password to share.</CardDescription>
          </CardHeader>
          <CardContent>
            <form className="space-y-4" onSubmit={handleSubmit(onCreate)} noValidate>
              <Field label="Full name" htmlFor="t-name" error={errors.fullName?.message}>
                <Input id="t-name" aria-invalid={!!errors.fullName} {...register('fullName')} />
              </Field>
              <Field label="Email" htmlFor="t-email" error={errors.email?.message}>
                <Input id="t-email" type="email" aria-invalid={!!errors.email} {...register('email')} />
              </Field>
              <Button type="submit" className="w-full" loading={createTeacher.isPending}>
                Create teacher
              </Button>
            </form>
          </CardContent>
        </Card>
      </div>
    </>
  )
}
