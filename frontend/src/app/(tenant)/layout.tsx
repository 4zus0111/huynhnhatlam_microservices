import type { ReactNode } from "react"

import { RoleGuard } from "@/components/layout/role-guard"
import { TenantBottomNav } from "@/components/layout/tenant-bottom-nav"
import { Topbar } from "@/components/layout/topbar"

export default function TenantLayout({ children }: { children: ReactNode }) {
  return (
    <RoleGuard role="TENANT">
      <div className="flex min-h-svh flex-col">
        <Topbar />
        <main className="flex-1 p-4 pb-24">{children}</main>
        <TenantBottomNav />
      </div>
    </RoleGuard>
  )
}
