export interface FieldError {
  field: string
  message: string
}

/** An error response from our API, in its Problem Details shape. */
export class ApiError extends Error {
  status: number
  code: string
  fieldErrors: FieldError[]

  constructor(status: number, code: string, message: string, fieldErrors: FieldError[] = []) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.code = code
    this.fieldErrors = fieldErrors
  }

  static async from(res: Response): Promise<ApiError> {
    try {
      const body = (await res.json()) as { code?: string; detail?: string; errors?: FieldError[] }
      return new ApiError(res.status, body.code ?? 'ERROR', body.detail ?? res.statusText, body.errors ?? [])
    } catch {
      return new ApiError(res.status, 'ERROR', res.statusText || 'Request failed')
    }
  }
}

/** A friendly message for any error thrown by an API call. */
export function errorMessage(error: unknown): string {
  if (error instanceof ApiError) {
    if (error.fieldErrors.length > 0) {
      return error.fieldErrors.map((e) => `${e.field}: ${e.message}`).join(', ')
    }
    return error.message
  }
  if (error instanceof TypeError) {
    return "Can't reach the server. Check that the API is running."
  }
  return 'Something went wrong. Please try again.'
}
