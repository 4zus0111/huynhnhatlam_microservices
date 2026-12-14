"use client"

import { useRouter } from "next/navigation"
import { useEffect, type ReactNode } from "react"

import { Skeleton } from "@/components/ui/skeleton"
import { useSession } from "@/features/auth/queries"
import { homePathFor, LOGIN_PATH } from "@/lib/routes"
import { useAuthStore, type Role } from "@/stores/auth-store"

/** Client-side role gate. Wrong role -> redirect to the user's own home; no session -> /login. */
export function RoleGuard({ role, children }: { role: Role; children: ReactNode }) {
  const router = useRouter()
  const session = useSession()
  const user = useAuthStore((state) => state.user)

  useEffect(() => {
    if (session.isPending) return
    if (!user) {
      router.replace(LOGIN_PATH)
    } else if (user.role !== role) {
      router.replace(homePathFor(user.role))
    }
  }, [session.isPending, user, role, router])

  if (!user || user.role !== role) {
    return (
      <div className="flex min-h-svh flex-col gap-4 p-6" aria-busy="true">
        <Skeleton className="h-10 w-48" />
        <Skeleton className="h-64 w-full" />
      </div>
    )
  }
  return <>{children}</>
}
