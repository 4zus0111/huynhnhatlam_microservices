import { badRequest, isRecord, postToGateway, respondWithTokens } from "@/lib/server/gateway"

export async function POST(request: Request) {
  const body: unknown = await request.json().catch(() => null)
  if (!isRecord(body) || typeof body.idToken !== "string") {
    return badRequest()
  }
  const result = await postToGateway("/auth/google", { idToken: body.idToken })
  return respondWithTokens(result)
}
