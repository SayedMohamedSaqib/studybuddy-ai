import { School } from 'lucide-react'
import { EmptyState, ErrorState, PageHeader } from '@/components/layout/page'
import { Spinner } from '@/components/ui/spinner'
import { ClassroomCard } from '@/features/classrooms/classroom-card'
import { useMyClassrooms } from '@/features/classrooms/api'
import { errorMessage } from '@/lib/api/errors'
import { useAuthStore } from '@/lib/auth/auth-store'
import { firstName } from '@/lib/utils'

export function TeacherHome() {
  const user = useAuthStore((s) => s.user)
  const classes = useMyClassrooms()

  return (
    <>
      <PageHeader
        title={`Hello, ${firstName(user?.fullName)}`}
        description="Your classes. Share a class's join code so students can sign up."
      />
      {classes.isPending ? (
        <div className="flex justify-center py-12 text-primary">
          <Spinner />
        </div>
      ) : classes.isError ? (
        <ErrorState message={errorMessage(classes.error)} onRetry={() => classes.refetch()} />
      ) : classes.data.length === 0 ? (
        <EmptyState
          icon={School}
          title="You're not assigned to a class yet"
          description="Ask your school admin to add you to a class."
        />
      ) : (
        <div className="space-y-4">
          {classes.data.map((c) => (
            <ClassroomCard key={c.id} classroom={c} />
          ))}
        </div>
      )}
    </>
  )
}
