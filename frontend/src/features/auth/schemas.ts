import { z } from 'zod'

// Same rules as the backend's PasswordPolicy, so most mistakes are caught before sending.
export const passwordSchema = z
  .string()
  .min(8, 'At least 8 characters')
  .max(72, 'At most 72 characters')
  .regex(/[A-Za-z]/, 'Include at least one letter')
  .regex(/\d/, 'Include at least one number')

export const loginSchema = z.object({
  email: z.email('Enter a valid email'),
  password: z.string().min(1, 'Enter your password'),
})

export const signupSchema = z.object({
  fullName: z.string().trim().min(2, 'Enter your full name').max(100),
  email: z.email('Enter a valid email'),
  password: passwordSchema,
  joinCode: z
    .string()
    .trim()
    .min(6, 'Ask your teacher for the class code')
    .max(20),
})

export const changePasswordSchema = z
  .object({
    currentPassword: z.string().min(1, 'Enter your current password'),
    newPassword: passwordSchema,
    confirmPassword: z.string(),
  })
  .refine((v) => v.newPassword === v.confirmPassword, {
    path: ['confirmPassword'],
    message: "Passwords don't match",
  })

export type LoginForm = z.infer<typeof loginSchema>
export type SignupForm = z.infer<typeof signupSchema>
export type ChangePasswordForm = z.infer<typeof changePasswordSchema>
