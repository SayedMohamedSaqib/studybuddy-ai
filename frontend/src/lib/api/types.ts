// Shapes returned by the backend (see LLD section 5 and Swagger UI).
// Later these can be generated from /v3/api-docs with openapi-typescript.

export type Role = 'ADMIN' | 'TEACHER' | 'STUDENT'
export type UserStatus = 'ACTIVE' | 'DISABLED'

export interface ClassroomSummary {
  id: string
  name: string
  grade: number
  academicYear: string
}

export interface Me {
  id: string
  email: string
  fullName: string
  role: Role
  mustChangePassword: boolean
  classrooms: ClassroomSummary[]
}

export interface AuthResponse {
  accessToken: string
  expiresIn: number
  user: Me
}

export interface UserSummary {
  id: string
  email: string
  fullName: string
  role: Role
  status: UserStatus
  mustChangePassword: boolean
  lastLoginAt: string | null
  createdAt: string
}

export interface PersonSummary {
  id: string
  fullName: string
  email: string
}

export interface ClassroomResponse {
  id: string
  name: string
  grade: number
  academicYear: string
  joinCode: string | null
  joinCodeExpiresAt: string | null
  teachers: PersonSummary[]
  studentCount: number
}

export interface StudentResponse {
  id: string
  fullName: string
  email: string
  joinedAt: string
  lastLoginAt: string | null
}

export interface CreatedAccountResponse {
  user: UserSummary
  temporaryPassword: string
}

export interface TemporaryPasswordResponse {
  temporaryPassword: string
}
