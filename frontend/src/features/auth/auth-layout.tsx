import type { ReactNode } from 'react'
import { Bot, GraduationCap, Sparkles, Timer } from 'lucide-react'
import { ThemeToggle } from '@/components/layout/theme-toggle'

/** Two-column layout for sign-in pages: brand panel on the left, form on the right. */
export function AuthLayout({ title, subtitle, children }: { title: string; subtitle: string; children: ReactNode }) {
  return (
    <div className="grid min-h-full lg:grid-cols-2">
      <aside className="relative hidden overflow-hidden bg-gradient-to-br from-[#6d5df6] via-[#7c6cf8] to-[#a78bfa] p-12 text-white lg:flex lg:flex-col lg:justify-between">
        <div className="flex items-center gap-3">
          <div className="flex size-10 items-center justify-center rounded-xl bg-white/20">
            <GraduationCap className="size-6" aria-hidden="true" />
          </div>
          <span className="text-lg font-bold">StudyBuddy AI</span>
        </div>
        <div className="max-w-md space-y-6">
          <h2 className="text-4xl font-extrabold leading-tight">Understand it. Don't just copy it.</h2>
          <p className="text-white/85">
            An AI study companion that explains step by step, plus mock tests, homework and notes in one place.
          </p>
          <ul className="space-y-3 text-sm">
            <li className="flex items-center gap-3">
              <Bot className="size-5" aria-hidden="true" /> AI tutor that guides you to the answer
            </li>
            <li className="flex items-center gap-3">
              <Timer className="size-5" aria-hidden="true" /> Timed mock tests with instant feedback
            </li>
            <li className="flex items-center gap-3">
              <Sparkles className="size-5" aria-hidden="true" /> Progress tracking and study streaks
            </li>
          </ul>
        </div>
        <p className="text-xs text-white/70">Advaith International Academy</p>
        <div className="pointer-events-none absolute -right-24 -top-24 size-72 rounded-full bg-white/10" />
        <div className="pointer-events-none absolute -bottom-32 -left-16 size-80 rounded-full bg-white/10" />
      </aside>

      <main className="flex flex-col">
        <div className="flex justify-end p-4">
          <ThemeToggle />
        </div>
        <div className="flex flex-1 items-center justify-center px-6 pb-12">
          <div className="w-full max-w-sm">
            <div className="mb-8 lg:hidden">
              <div className="flex size-11 items-center justify-center rounded-xl bg-primary text-primary-foreground">
                <GraduationCap className="size-6" aria-hidden="true" />
              </div>
            </div>
            <h1 className="text-2xl font-bold tracking-tight text-foreground">{title}</h1>
            <p className="mt-1.5 text-sm text-muted">{subtitle}</p>
            <div className="mt-8">{children}</div>
          </div>
        </div>
      </main>
    </div>
  )
}
