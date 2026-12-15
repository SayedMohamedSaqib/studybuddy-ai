import {
  BookOpen,
  Bot,
  ClipboardList,
  FileQuestion,
  GraduationCap,
  LayoutDashboard,
  LineChart,
  School,
  Timer,
  Users,
  type LucideIcon,
} from 'lucide-react'
import type { Role } from '@/lib/api/types'

export interface NavItem {
  to: string
  label: string
  icon: LucideIcon
  /** true = only highlight on an exact match (used for dashboards) */
  end?: boolean
}

export interface NavGroup {
  title: string
  items: NavItem[]
}

export const navByRole: Record<Role, NavGroup[]> = {
  STUDENT: [
    {
      title: 'Workspace',
      items: [
        { to: '/s', label: 'Dashboard', icon: LayoutDashboard, end: true },
        { to: '/s/tutor', label: 'AI Study Buddy', icon: Bot },
      ],
    },
    {
      title: 'Your learning',
      items: [
        { to: '/s/tests', label: 'Mock Tests', icon: Timer },
        { to: '/s/homework', label: 'Homework', icon: ClipboardList },
        { to: '/s/materials', label: 'Study Materials', icon: BookOpen },
        { to: '/s/progress', label: 'My Progress', icon: LineChart },
      ],
    },
  ],
  TEACHER: [
    {
      title: 'Workspace',
      items: [{ to: '/t', label: 'My Classes', icon: School, end: true }],
    },
    {
      title: 'Teaching',
      items: [
        { to: '/t/homework', label: 'Homework', icon: ClipboardList },
        { to: '/t/materials', label: 'Study Materials', icon: BookOpen },
        { to: '/t/questions', label: 'Question Bank', icon: FileQuestion },
      ],
    },
  ],
  ADMIN: [
    {
      title: 'School',
      items: [
        { to: '/a/teachers', label: 'Teachers', icon: Users },
        { to: '/a/classes', label: 'Classes', icon: GraduationCap },
      ],
    },
  ],
}
