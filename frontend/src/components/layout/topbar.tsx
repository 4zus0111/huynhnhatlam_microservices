"use client"

import { LogOutIcon } from "lucide-react"
import type { ReactNode } from "react"

import { Button } from "@/components/ui/button"
import { SidebarTrigger } from "@/components/ui/sidebar"
import { useLogout } from "@/features/auth/queries"
import { messages } from "@/lib/messages.vi"
import { useAuthStore } from "@/stores/auth-store"

export function Topbar({
  showSidebarTrigger = false,
  children,
}: {
  showSidebarTrigger?: boolean
  children?: ReactNode
}) {
  const user = useAuthStore((state) => state.user)
  const logout = useLogout()

  return (
    <header className="sticky top-0 z-10 flex h-14 items-center gap-2 border-b bg-background px-4">
      {showSidebarTrigger ? <SidebarTrigger /> : null}
      <div className="flex-1 truncate font-medium">{messages.appName}</div>
      {children}
      <span className="hidden truncate text-sm text-muted-foreground sm:inline">
        {user?.fullName}
      </span>
      <Button
        variant="ghost"
        size="sm"
        onClick={() => logout.mutate()}
        disabled={logout.isPending}
      >
        <LogOutIcon />
        <span className="hidden sm:inline">{messages.common.logout}</span>
        <span className="sr-only sm:hidden">{messages.common.logout}</span>
      </Button>
    </header>
  )
}
