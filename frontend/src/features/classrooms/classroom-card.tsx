import { useState } from 'react'
import { ChevronDown, RefreshCw, UserMinus, Users } from 'lucide-react'
import { toast } from 'sonner'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import { CopyButton } from '@/components/ui/copy-button'
import { Spinner } from '@/components/ui/spinner'
import { errorMessage } from '@/lib/api/errors'
import type { ClassroomResponse } from '@/lib/api/types'
import { cn, formatDate } from '@/lib/utils'
import { useClassStudents, useRegenerateJoinCode, useRemoveStudent } from './api'

/** A class with its join code and (expandable) student list. Used by admins and teachers. */
export function ClassroomCard({ classroom }: { classroom: ClassroomResponse }) {
  const [open, setOpen] = useState(false)
  const students = useClassStudents(classroom.id, open)
  const regenerate = useRegenerateJoinCode()
  const removeStudent = useRemoveStudent(classroom.id)

  function onRegenerate() {
    if (!window.confirm('Create a new code? The old code will stop working for new sign-ups.')) return
    regenerate.mutate(classroom.id, {
      onSuccess: (c) => toast.success(`New code: ${c.joinCode}`),
      onError: (e) => toast.error(errorMessage(e)),
    })
  }

  function onRemove(studentId: string, name: string) {
    if (!window.confirm(`Remove ${name} from ${classroom.name}?`)) return
    removeStudent.mutate(studentId, {
      onSuccess: () => toast.success(`${name} removed`),
      onError: (e) => toast.error(errorMessage(e)),
    })
  }

  return (
    <Card>
      <div className="flex flex-wrap items-start justify-between gap-4 p-5">
        <div>
          <div className="flex items-center gap-2">
            <h3 className="text-lg font-semibold text-foreground">{classroom.name}</h3>
            <Badge tone="primary">Grade {classroom.grade}</Badge>
            <Badge>{classroom.academicYear}</Badge>
          </div>
          <p className="mt-1 text-sm text-muted">
            {classroom.teachers.length > 0
              ? `Teacher${classroom.teachers.length > 1 ? 's' : ''}: ${classroom.teachers.map((t) => t.fullName).join(', ')}`
              : 'No teacher assigned yet'}
          </p>
        </div>

        {classroom.joinCode && (
          <div className="flex flex-wrap items-center gap-2">
            <div className="rounded-[var(--radius-control)] bg-primary-soft px-3 py-1.5">
              <p className="text-[10px] font-semibold uppercase tracking-wide text-primary">Join code</p>
              <p className="font-mono text-lg font-bold tracking-[0.2em] text-primary">{classroom.joinCode}</p>
            </div>
            <CopyButton value={classroom.joinCode} />
            <Button size="sm" variant="ghost" onClick={onRegenerate} loading={regenerate.isPending} aria-label="New join code">
              {!regenerate.isPending && <RefreshCw className="size-4" />}
            </Button>
          </div>
        )}
      </div>

      <button
        className="flex w-full items-center justify-between border-t px-5 py-3 text-sm font-medium text-foreground hover:bg-subtle"
        onClick={() => setOpen((v) => !v)}
        aria-expanded={open}
      >
        <span className="flex items-center gap-2">
          <Users className="size-4 text-muted" aria-hidden="true" />
          {classroom.studentCount} student{classroom.studentCount === 1 ? '' : 's'}
        </span>
        <ChevronDown className={cn('size-4 text-muted transition-transform', open && 'rotate-180')} aria-hidden="true" />
      </button>

      {open && (
        <div className="border-t px-5 py-3">
          {students.isPending ? (
            <div className="flex justify-center py-4 text-primary">
              <Spinner />
            </div>
          ) : students.isError ? (
            <p className="text-sm text-danger">{errorMessage(students.error)}</p>
          ) : students.data.length === 0 ? (
            <p className="py-2 text-sm text-muted">No students yet. Share the join code so they can sign up.</p>
          ) : (
            <ul className="divide-y">
              {students.data.map((s) => (
                <li key={s.id} className="flex items-center justify-between gap-3 py-2.5">
                  <div className="min-w-0">
                    <p className="truncate text-sm font-medium text-foreground">{s.fullName}</p>
                    <p className="truncate text-xs text-muted">
                      {s.email} · joined {formatDate(s.joinedAt)}
                    </p>
                  </div>
                  <Button
                    size="sm"
                    variant="ghost"
                    onClick={() => onRemove(s.id, s.fullName)}
                    aria-label={`Remove ${s.fullName}`}
                  >
                    <UserMinus className="size-4 text-muted" />
                  </Button>
                </li>
              ))}
            </ul>
          )}
        </div>
      )}
    </Card>
  )
}
