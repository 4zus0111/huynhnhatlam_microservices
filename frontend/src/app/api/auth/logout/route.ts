import { NextResponse } from "next/server"

import { clearRefreshCookie, postToGateway, readRefreshToken } from "@/lib/server/gateway"

export async function POST(request: Request) {
  const refreshToken = await readRefreshToken()
  if (refreshToken) {
    await postToGateway("/auth/logout", { refreshToken }, request.headers.get("authorization"))
  }
  await clearRefreshCookie()
  return NextResponse.json({ success: true, data: null, error: null, traceId: null })
}
