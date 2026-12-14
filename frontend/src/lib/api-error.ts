import type { ApiFieldError } from "@/types/api"

export class ApiError extends Error {
  readonly code: string
  readonly status: number
  readonly details: ApiFieldError[]
  readonly traceId: string | null

  constructor(params: {
    code: string
    message: string
    status: number
    details?: ApiFieldError[]
    traceId?: string | null
  }) {
    super(params.message)
    this.name = "ApiError"
    this.code = params.code
    this.status = params.status
    this.details = params.details ?? []
    this.traceId = params.traceId ?? null
  }
}

export function isApiError(error: unknown): error is ApiError {
  return error instanceof ApiError
}
