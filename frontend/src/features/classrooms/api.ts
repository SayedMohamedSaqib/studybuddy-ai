import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from '@/lib/api/client'
import type { ClassroomResponse, StudentResponse } from '@/lib/api/types'

export const classroomKeys = {
  mine: ['classrooms', 'mine'] as const,
  students: (id: string) => ['classrooms', id, 'students'] as const,
}

export function useMyClassrooms() {
  return useQuery({ queryKey: classroomKeys.mine, queryFn: () => api<ClassroomResponse[]>('/classrooms') })
}

export function useClassStudents(classroomId: string, enabled: boolean) {
  return useQuery({
    queryKey: classroomKeys.students(classroomId),
    queryFn: () => api<StudentResponse[]>(`/classrooms/${classroomId}/students`),
    enabled,
  })
}

export function useRegenerateJoinCode() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (classroomId: string) =>
      api<ClassroomResponse>(`/classrooms/${classroomId}/join-code`, { method: 'POST' }),
    onSuccess: () => {
      // Both the admin and teacher views list classrooms.
      qc.invalidateQueries({ queryKey: ['classrooms'] })
      qc.invalidateQueries({ queryKey: ['admin', 'classrooms'] })
    },
  })
}

export function useRemoveStudent(classroomId: string) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (studentId: string) =>
      api<void>(`/classrooms/${classroomId}/students/${studentId}`, { method: 'DELETE' }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['classrooms'] })
      qc.invalidateQueries({ queryKey: ['admin', 'classrooms'] })
    },
  })
}
