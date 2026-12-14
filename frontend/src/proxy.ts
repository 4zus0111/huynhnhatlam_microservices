import { NextResponse, type NextRequest } from "next/server"

import { REFRESH_COOKIE } from "@/lib/auth-cookie"

/**
 * Route guard: only checks that a refresh cookie exists. Real authorization is the backend's job
 * and role-based redirects happen in the layouts.
 */
export function proxy(request: NextRequest) {
  if (!request.cookies.has(REFRESH_COOKIE)) {
    const url = request.nextUrl.clone()
    url.pathname = "/login"
    url.search = ""
    return NextResponse.redirect(url)
  }
  return NextResponse.next()
}

export const config = {
  matcher: ["/admin/:path*", "/tenant/:path*"],
}
