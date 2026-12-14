import type { ReactNode } from "react"

import { AdminSidebar } from "@/components/layout/admin-sidebar"
import { RoleGuard } from "@/components/layout/role-guard"
import { Topbar } from "@/components/layout/topbar"
import { SidebarInset, SidebarProvider } from "@/components/ui/sidebar"

export default function AdminLayout({ children }: { children: ReactNode }) {
  return (
    <RoleGuard role="ADMIN">
      <SidebarProvider>
        <AdminSidebar />
        <SidebarInset>
          <Topbar showSidebarTrigger />
          <div className="flex-1 p-4 md:p-6">{children}</div>
        </SidebarInset>
      </SidebarProvider>
    </RoleGuard>
  )
}
