import { createBrowserRouter, Navigate } from 'react-router'
import { AppShell } from '@/components/layout/app-shell'
import { TeachersPage } from '@/features/admin/teachers-page'
import { ClassesPage } from '@/features/admin/classes-page'
import { ChangePasswordPage } from '@/features/auth/change-password-page'
import { LoginPage } from '@/features/auth/login-page'
import { SignupPage } from '@/features/auth/signup-page'
import { StudentDashboard } from '@/features/dashboard/student-dashboard'
import { TeacherHome } from '@/features/dashboard/teacher-home'
import { PublicOnly, RequireAuth, RootRedirect } from '@/lib/auth/guards'
import { ComingSoon } from '@/pages/coming-soon'
import { NotFound } from '@/pages/not-found'

export const router = createBrowserRouter([
  { path: '/', element: <RootRedirect /> },

  {
    element: <PublicOnly />,
    children: [
      { path: '/login', element: <LoginPage /> },
      { path: '/signup', element: <SignupPage /> },
    ],
  },

  {
    element: <RequireAuth />,
    children: [{ path: '/account/password', element: <ChangePasswordPage /> }],
  },

  {
    element: <RequireAuth roles={['STUDENT']} />,
    children: [
      {
        path: '/s',
        element: <AppShell />,
        children: [
          { index: true, element: <StudentDashboard /> },
          { path: 'tutor', element: <ComingSoon title="AI Study Buddy" milestone="M4" /> },
          { path: 'tests', element: <ComingSoon title="Mock Tests" milestone="M3" /> },
          { path: 'homework', element: <ComingSoon title="Homework" milestone="M5" /> },
          { path: 'materials', element: <ComingSoon title="Study Materials" milestone="M5" /> },
          { path: 'progress', element: <ComingSoon title="My Progress" milestone="M6" /> },
        ],
      },
    ],
  },

  {
    element: <RequireAuth roles={['TEACHER']} />,
    children: [
      {
        path: '/t',
        element: <AppShell />,
        children: [
          { index: true, element: <TeacherHome /> },
          { path: 'homework', element: <ComingSoon title="Homework" milestone="M5" /> },
          { path: 'materials', element: <ComingSoon title="Study Materials" milestone="M5" /> },
          { path: 'questions', element: <ComingSoon title="Question Bank" milestone="M3" /> },
        ],
      },
    ],
  },

  {
    element: <RequireAuth roles={['ADMIN']} />,
    children: [
      {
        path: '/a',
        element: <AppShell />,
        children: [
          { index: true, element: <Navigate to="/a/teachers" replace /> },
          { path: 'teachers', element: <TeachersPage /> },
          { path: 'classes', element: <ClassesPage /> },
        ],
      },
    ],
  },

  { path: '*', element: <NotFound /> },
])
