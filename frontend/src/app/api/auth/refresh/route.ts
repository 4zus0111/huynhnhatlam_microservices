import {
  clearRefreshCookie,
  postToGateway,
  readRefreshToken,
  respondWithTokens,
  unauthenticated,
} from "@/lib/server/gateway"

export async function POST() {
  const refreshToken = await readRefreshToken()
  if (!refreshToken) {
    return unauthenticated()
  }
  const result = await postToGateway("/auth/refresh", { refreshToken })
  if (result.status === 401) {
    await clearRefreshCookie()
  }
  return respondWithTokens(result)
}
