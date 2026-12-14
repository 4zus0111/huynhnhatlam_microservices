import { badRequest, isRecord, postToGateway, respondWithTokens } from "@/lib/server/gateway"

export async function POST(request: Request) {
  const body: unknown = await request.json().catch(() => null)
  if (!isRecord(body) || typeof body.email !== "string" || typeof body.password !== "string") {
    return badRequest()
  }
  const result = await postToGateway("/auth/login", {
    email: body.email,
    password: body.password,
  })
  return respondWithTokens(result)
}
