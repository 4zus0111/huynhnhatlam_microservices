import { ApiError } from "@/lib/api-error"
import { useAuthStore, type SessionUser } from "@/stores/auth-store"
import type { ApiEnvelope } from "@/types/api"

/** Payload returned by the Next route handlers; the refresh token never reaches the browser. */
export interface SessionPayload {
  accessToken: string
  expiresIn: number
  user: SessionUser
}

async function postJson(
  path: string,
  body?: unknown,
  headers?: Record<string, string>
): Promise<ApiEnvelope<SessionPayload>> {
  let response: Response
  try {
    response = await fetch(path, {
      method: "POST",
      credentials: "same-origin",
      headers: { "Content-Type": "application/json", ...headers },
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError({
      code: "NETWORK_ERROR",
      message: "Network error",
      status: 0,
    })
  }

  const envelope = (await response.json().catch(() => null)) as ApiEnvelope<SessionPayload> | null
  if (!envelope || !envelope.success || !envelope.data) {
    throw new ApiError({
      code: envelope?.error?.code ?? "INTERNAL_ERROR",
      message: envelope?.error?.message ?? "Request failed",
      status: response.status,
      details: envelope?.error?.details,
      traceId: envelope?.traceId,
    })
  }
  return envelope
}

function storeSession(payload: SessionPayload): SessionPayload {
  useAuthStore.getState().setSession(payload.accessToken, payload.user)
  return payload
}

export async function login(email: string, password: string): Promise<SessionPayload> {
  const envelope = await postJson("/api/auth/login", { email, password })
  return storeSession(envelope.data as SessionPayload)
}

export async function loginWithGoogle(idToken: string): Promise<SessionPayload> {
  const envelope = await postJson("/api/auth/google", { idToken })
  return storeSession(envelope.data as SessionPayload)
}

let inflightRefresh: Promise<SessionPayload> | null = null

/** Single-flight: concurrent callers share one refresh request (the refresh token rotates). */
export function refreshSession(): Promise<SessionPayload> {
  if (!inflightRefresh) {
    inflightRefresh = postJson("/api/auth/refresh")
      .then((envelope) => storeSession(envelope.data as SessionPayload))
      .finally(() => {
        inflightRefresh = null
      })
  }
  return inflightRefresh
}

export async function logout(): Promise<void> {
  const token = useAuthStore.getState().accessToken
  try {
    await fetch("/api/auth/logout", {
      method: "POST",
      credentials: "same-origin",
      headers: token ? { Authorization: `Bearer ${token}` } : undefined,
    })
  } finally {
    useAuthStore.getState().clear()
  }
}
