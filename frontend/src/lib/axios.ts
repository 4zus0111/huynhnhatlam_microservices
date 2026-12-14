import axios, { type AxiosError, type InternalAxiosRequestConfig } from "axios"

import { refreshSession } from "@/features/auth/session"
import { ApiError } from "@/lib/api-error"
import { env } from "@/lib/env"
import { LOGIN_PATH } from "@/lib/routes"
import { useAuthStore } from "@/stores/auth-store"
import type { ApiEnvelope } from "@/types/api"

type RetriableConfig = InternalAxiosRequestConfig & { _retried?: boolean }

export const api = axios.create({
  baseURL: env.apiBaseUrl,
  timeout: 30_000,
})

api.interceptors.request.use((config) => {
  const token = useAuthStore.getState().accessToken
  if (token) {
    config.headers.set("Authorization", `Bearer ${token}`)
  }
  return config
})

function isEnvelope(body: unknown): body is ApiEnvelope<unknown> {
  return typeof body === "object" && body !== null && "success" in body && "traceId" in body
}

function toApiError(error: AxiosError): ApiError {
  const body: unknown = error.response?.data
  if (isEnvelope(body) && body.error) {
    return new ApiError({
      code: body.error.code,
      message: body.error.message,
      status: error.response?.status ?? 0,
      details: body.error.details,
      traceId: body.traceId,
    })
  }
  if (!error.response) {
    return new ApiError({ code: "NETWORK_ERROR", message: error.message, status: 0 })
  }
  return new ApiError({
    code: "INTERNAL_ERROR",
    message: error.message,
    status: error.response.status,
  })
}

/** Unwrap the envelope in one place: callers receive `response.data` as the payload `T`. */
api.interceptors.response.use(
  (response) => {
    const body: unknown = response.data
    if (response.config.responseType === "blob" || !isEnvelope(body)) {
      return response
    }
    if (!body.success) {
      throw new ApiError({
        code: body.error?.code ?? "INTERNAL_ERROR",
        message: body.error?.message ?? "Request failed",
        status: response.status,
        details: body.error?.details,
        traceId: body.traceId,
      })
    }
    response.data = body.data
    return response
  },
  async (error: unknown) => {
    if (error instanceof ApiError) throw error
    if (!axios.isAxiosError(error)) throw error

    const config = error.config as RetriableConfig | undefined
    if (error.response?.status === 401 && config && !config._retried) {
      config._retried = true
      try {
        const session = await refreshSession()
        config.headers.set("Authorization", `Bearer ${session.accessToken}`)
        return await api.request(config)
      } catch {
        useAuthStore.getState().clear()
        if (typeof window !== "undefined") {
          window.location.assign(LOGIN_PATH)
        }
      }
    }
    throw toApiError(error)
  }
)
