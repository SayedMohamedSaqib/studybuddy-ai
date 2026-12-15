import { Link } from 'react-router'
import { BookOpen, Bot, CheckCircle2, Flame, Sparkles, Target } from 'lucide-react'
import { PageHeader, StatCard } from '@/components/layout/page'
import { buttonVariants } from '@/components/ui/button-variants'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { useAuthStore } from '@/lib/auth/auth-store'
import { cn, firstName } from '@/lib/utils'

const quickPrompts = ['Explain photosynthesis simply', 'Help me with fractions', 'Make me a study plan']

/** Stats are placeholders until the homework, tests and progress modules land (M3–M6). */
export function StudentDashboard() {
  const user = useAuthStore((s) => s.user)
  const className = user?.classrooms[0]?.name

  return (
    <>
      <PageHeader title="Dashboard" description={className ? `${className} · Let's keep learning.` : "Let's keep learning."} />

      <section className="relative mb-6 overflow-hidden rounded-[var(--radius-card)] bg-gradient-to-br from-[#6d5df6] via-[#7c6cf8] to-[#a78bfa] p-6 text-white md:p-8">
        <div className="relative z-10 max-w-xl">
          <p className="flex items-center gap-2 text-sm font-medium text-white/85">
            <Sparkles className="size-4" aria-hidden="true" /> Welcome back
          </p>
          <h2 className="mt-2 text-2xl font-extrabold md:text-3xl">Hi {firstName(user?.fullName)}, ready to learn?</h2>
          <p className="mt-2 text-white/85">
            Stuck on something? Your AI Study Buddy explains step by step, so you understand it, not just copy it.
          </p>
          <Link
            to="/s/tutor"
            className={cn(buttonVariants({ size: 'lg' }), 'mt-5 bg-white text-[#5b4be6] hover:bg-white/90')}
          >
            <Bot className="size-5" aria-hidden="true" /> Ask your AI Study Buddy
          </Link>
        </div>
        <div className="pointer-events-none absolute -right-16 -top-16 size-64 rounded-full bg-white/10" />
        <div className="pointer-events-none absolute -bottom-24 right-24 size-48 rounded-full bg-white/10" />
      </section>

      <div className="mb-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard label="Homework done" value="0 / 0" hint="No homework yet" icon={CheckCircle2} tone="success" />
        <StatCard label="Study materials" value="0" hint="Shared by your teachers" icon={BookOpen} />
        <StatCard label="Quiz accuracy" value="—" hint="Take a mock test" icon={Target} tone="warning" />
        <StatCard label="Study streak" value="0 days" hint="Learn something today" icon={Flame} tone="danger" />
      </div>

      <div className="grid gap-4 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle>Today's homework</CardTitle>
          </CardHeader>
          <CardContent>
            <p className="text-sm text-muted">Nothing due. Homework from your teachers will appear here.</p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader>
            <CardTitle>Quick questions</CardTitle>
          </CardHeader>
          <CardContent className="flex flex-wrap gap-2">
            {quickPrompts.map((p) => (
              <Link key={p} to="/s/tutor" className={buttonVariants({ variant: 'secondary', size: 'sm' })}>
                {p}
              </Link>
            ))}
          </CardContent>
        </Card>
      </div>
    </>
  )
}
