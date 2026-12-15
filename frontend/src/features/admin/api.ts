import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from '@/lib/api/client'
import type {
  ClassroomResponse,
  CreatedAccountResponse,
  TemporaryPasswordResponse,
  UserStatus,
  UserSummary,
} from '@/lib/api/types'

export const adminKeys = {
  teachers: ['admin', 'teachers'] as const,
  classrooms: ['admin', 'classrooms'] as const,
}

export function useTeachers() {
  return useQuery({ queryKey: adminKeys.teachers, queryFn: () => api<UserSummary[]>('/admin/teachers') })
}

export function useCreateTeacher() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (input: { fullName: string; email: string }) =>
      api<CreatedAccountResponse>('/admin/teachers', { method: 'POST', body: input }),
    onSuccess: () => qc.invalidateQueries({ queryKey: adminKeys.teachers }),
  })
}

export function useResetPassword() {
  return useMutation({
    mutationFn: (userId: string) =>
      api<TemporaryPasswordResponse>(`/admin/users/${userId}/reset-password`, { method: 'POST' }),
  })
}

export function useSetUserStatus() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ userId, status }: { userId: string; status: UserStatus }) =>
      api<UserSummary>(`/admin/users/${userId}`, { method: 'PATCH', body: { status } }),
    onSuccess: () => qc.invalidateQueries({ queryKey: adminKeys.teachers }),
  })
}

export function useAdminClassrooms() {
  return useQuery({ queryKey: adminKeys.classrooms, queryFn: () => api<ClassroomResponse[]>('/admin/classrooms') })
}

export interface CreateClassroomInput {
  name: string
  grade: number
  academicYear: string
  teacherIds: string[]
}

export function useCreateClassroom() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (input: CreateClassroomInput) =>
      api<ClassroomResponse>('/admin/classrooms', { method: 'POST', body: input }),
    onSuccess: () => qc.invalidateQueries({ queryKey: adminKeys.classrooms }),
  })
}
