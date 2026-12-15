import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { GraduationCap, Plus } from 'lucide-react'
import { toast } from 'sonner'
import { z } from 'zod'
import { EmptyState, ErrorState, PageHeader } from '@/components/layout/page'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Field, Input, Label } from '@/components/ui/input'
import { Spinner } from '@/components/ui/spinner'
import { ClassroomCard } from '@/features/classrooms/classroom-card'
import { errorMessage } from '@/lib/api/errors'
import { useAdminClassrooms, useCreateClassroom, useTeachers } from './api'

function defaultAcademicYear() {
  const now = new Date()
  // Indian academic years start in April.
  const start = now.getMonth() >= 3 ? now.getFullYear() : now.getFullYear() - 1
  return `${start}-${String((start + 1) % 100).padStart(2, '0')}`
}

const schema = z.object({
  name: z.string().trim().min(1, 'Enter a class name').max(50),
  grade: z.coerce.number<string>().int().min(1, '1 to 12').max(12, '1 to 12'),
  academicYear: z.string().regex(/^\d{4}-\d{2}$/, 'Format: 2026-27'),
  teacherIds: z.array(z.string()),
})
type FormInput = z.input<typeof schema>
type FormOutput = z.output<typeof schema>

export function ClassesPage() {
  const classrooms = useAdminClassrooms()
  const teachers = useTeachers()
  const createClassroom = useCreateClassroom()
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<FormInput, unknown, FormOutput>({
    resolver: zodResolver(schema),
    defaultValues: { name: '', grade: '8', academicYear: defaultAcademicYear(), teacherIds: [] },
  })

  function onCreate(values: FormOutput) {
    createClassroom.mutate(values, {
      onSuccess: (c) => {
        toast.success(`${c.name} created. Join code: ${c.joinCode}`)
        reset({ name: '', grade: String(values.grade), academicYear: values.academicYear, teacherIds: [] })
      },
      onError: (e) => toast.error(errorMessage(e)),
    })
  }

  const activeTeachers = (teachers.data ?? []).filter((t) => t.status === 'ACTIVE')

  return (
    <>
      <PageHeader title="Classes" description="Create classes and assign teachers. Students join with the class code." />

      <div className="grid gap-6 lg:grid-cols-[minmax(0,1fr)_340px]">
        <div className="space-y-4">
          {classrooms.isPending ? (
            <div className="flex justify-center py-12 text-primary">
              <Spinner />
            </div>
          ) : classrooms.isError ? (
            <ErrorState message={errorMessage(classrooms.error)} onRetry={() => classrooms.refetch()} />
          ) : classrooms.data.length === 0 ? (
            <EmptyState icon={GraduationCap} title="No classes yet" description="Create a class, then share its code with students." />
          ) : (
            classrooms.data.map((c) => <ClassroomCard key={c.id} classroom={c} />)
          )}
        </div>

        <Card className="h-fit">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Plus className="size-4 text-primary" aria-hidden="true" /> New class
            </CardTitle>
            <CardDescription>A unique join code is generated automatically.</CardDescription>
          </CardHeader>
          <CardContent>
            <form className="space-y-4" onSubmit={handleSubmit(onCreate)} noValidate>
              <Field label="Class name" htmlFor="c-name" error={errors.name?.message} hint='e.g. "Class 8A"'>
                <Input id="c-name" aria-invalid={!!errors.name} {...register('name')} />
              </Field>
              <div className="grid grid-cols-2 gap-3">
                <Field label="Grade" htmlFor="c-grade" error={errors.grade?.message}>
                  <Input id="c-grade" type="number" min={1} max={12} aria-invalid={!!errors.grade} {...register('grade')} />
                </Field>
                <Field label="Year" htmlFor="c-year" error={errors.academicYear?.message}>
                  <Input id="c-year" aria-invalid={!!errors.academicYear} {...register('academicYear')} />
                </Field>
              </div>
              <fieldset className="space-y-2">
                <Label>Teachers</Label>
                {activeTeachers.length === 0 ? (
                  <p className="text-xs text-muted">No active teachers yet. You can assign them later.</p>
                ) : (
                  <div className="max-h-40 space-y-1 overflow-y-auto rounded-[var(--radius-control)] border p-2">
                    {activeTeachers.map((t) => (
                      <label key={t.id} className="flex cursor-pointer items-center gap-2 rounded-md px-2 py-1.5 text-sm hover:bg-subtle">
                        <input type="checkbox" value={t.id} className="accent-[var(--primary)]" {...register('teacherIds')} />
                        {t.fullName}
                      </label>
                    ))}
                  </div>
                )}
              </fieldset>
              <Button type="submit" className="w-full" loading={createClassroom.isPending}>
                Create class
              </Button>
            </form>
          </CardContent>
        </Card>
      </div>
    </>
  )
}
