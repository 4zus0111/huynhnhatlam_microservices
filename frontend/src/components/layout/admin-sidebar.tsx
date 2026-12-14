"use client"

import {
  BellIcon,
  Building2Icon,
  ChartColumnIcon,
  DoorOpenIcon,
  FileTextIcon,
  GaugeIcon,
  LayoutDashboardIcon,
  ReceiptIcon,
  SettingsIcon,
  UsersIcon,
  WrenchIcon,
} from "lucide-react"
import Link from "next/link"
import { usePathname } from "next/navigation"

import {
  Sidebar,
  SidebarContent,
  SidebarGroup,
  SidebarGroupContent,
  SidebarHeader,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
} from "@/components/ui/sidebar"
import { messages } from "@/lib/messages.vi"

const items = [
  { href: "/admin/dashboard", label: messages.nav.dashboard, icon: LayoutDashboardIcon },
  { href: "/admin/properties", label: messages.nav.properties, icon: Building2Icon },
  { href: "/admin/rooms", label: messages.nav.rooms, icon: DoorOpenIcon },
  { href: "/admin/tenants", label: messages.nav.tenants, icon: UsersIcon },
  { href: "/admin/contracts", label: messages.nav.contracts, icon: FileTextIcon },
  { href: "/admin/meter-readings", label: messages.nav.meterReadings, icon: GaugeIcon },
  { href: "/admin/invoices", label: messages.nav.invoices, icon: ReceiptIcon },
  { href: "/admin/incidents", label: messages.nav.incidents, icon: WrenchIcon },
  { href: "/admin/reports", label: messages.nav.reports, icon: ChartColumnIcon },
  { href: "/admin/notifications", label: messages.nav.notifications, icon: BellIcon },
  { href: "/admin/settings", label: messages.nav.settings, icon: SettingsIcon },
] as const

export function AdminSidebar() {
  const pathname = usePathname()

  return (
    <Sidebar>
      <SidebarHeader className="px-4 py-3 font-semibold">{messages.appName}</SidebarHeader>
      <SidebarContent>
        <SidebarGroup>
          <SidebarGroupContent>
            <SidebarMenu>
              {items.map(({ href, label, icon: Icon }) => (
                <SidebarMenuItem key={href}>
                  <SidebarMenuButton
                    isActive={pathname === href || pathname.startsWith(`${href}/`)}
                    render={<Link href={href} />}
                  >
                    <Icon />
                    <span>{label}</span>
                  </SidebarMenuButton>
                </SidebarMenuItem>
              ))}
            </SidebarMenu>
          </SidebarGroupContent>
        </SidebarGroup>
      </SidebarContent>
    </Sidebar>
  )
}
