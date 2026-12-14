import { cookies } from "next/headers"
import { NextResponse } from "next/server"

import { REFRESH_COOKIE, REFRESH_COOKIE_MAX_AGE_SECONDS } from "@/lib/auth-cookie"
import type { ApiEnvelope } from "@/types/api"

interface GatewayResult {
  status: number
  envelope: ApiEnvelope<unknown> | null
}

interface TokenPair {
  accessToken: string
  refreshToken: string
  expiresIn: number
  user: unknown
}

function gatewayUrl(path: string): string {
  const base = process.env.GATEWAY_URL ?? "http://localhost:8080"
  return `${base}/api/v1${path}`
}

export function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === "object" && value !== null
}

function isTokenPair(value: unknown): value is TokenPair {
  return (
    isRecord(value) &&
    typeof value.accessToken === "string" &&
    typeof value.refreshToken === "string"
  )
}

function errorEnvelope(code: string, message: string): ApiEnvelope<null> {
  return { success: false, data: null, error: { code, message, details: [] }, traceId: null }
}

export function badRequest(): NextResponse {
  return NextResponse.json(errorEnvelope("VALIDATION_ERROR", "Invalid request body."), {
    status: 400,
  })
}

export function unauthenticated(): NextResponse {
  return NextResponse.json(errorEnvelope("UNAUTHENTICATED", "Authentication is required."), {
    status: 401,
  })
}

export async function postToGateway(
  path: string,
  body: unknown,
  authorization?: string | null
): Promise<GatewayResult> {
  try {
    const response = await fetch(gatewayUrl(path), {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        ...(authorization ? { Authorization: authorization } : {}),
      },
      body: JSON.stringify(body),
      cache: "no-store",
    })
    const envelope = (await response.json().catch(() => null)) as ApiEnvelope<unknown> | null
    return { status: response.status, envelope }
  } catch {
    return { status: 503, envelope: null }
  }
}

/** Moves the refresh token into an httpOnly cookie and returns the rest of the payload. */
export async function respondWithTokens(result: GatewayResult): Promise<NextResponse> {
  const { status, envelope } = result
  if (!envelope) {
    return NextResponse.json(
      errorEnvelope("DOWNSTREAM_UNAVAILABLE", "Gateway is unavailable."),
      { status: 503 }
    )
  }
  if (!envelope.success || !isTokenPair(envelope.data)) {
    return NextResponse.json(envelope, { status })
  }

  const { refreshToken, ...payload } = envelope.data
  const cookieStore = await cookies()
  cookieStore.set(REFRESH_COOKIE, refreshToken, {
    httpOnly: true,
    secure: process.env.NODE_ENV === "production",
    sameSite: "lax",
    path: "/",
    maxAge: REFRESH_COOKIE_MAX_AGE_SECONDS,
  })
  return NextResponse.json({ ...envelope, data: payload }, { status })
}

export async function readRefreshToken(): Promise<string | null> {
  const cookieStore = await cookies()
  return cookieStore.get(REFRESH_COOKIE)?.value ?? null
}

export async function clearRefreshCookie(): Promise<void> {
  const cookieStore = await cookies()
  cookieStore.delete(REFRESH_COOKIE)
}
