"use client"

import {
  BellIcon,
  FileTextIcon,
  HouseIcon,
  ReceiptIcon,
  WrenchIcon,
} from "lucide-react"
import Link from "next/link"
import { usePathname } from "next/navigation"

import { cn } from "@/lib/utils"
import { messages } from "@/lib/messages.vi"

const items = [
  { href: "/tenant/home", label: messages.nav.home, icon: HouseIcon },
  { href: "/tenant/contract", label: messages.nav.contracts, icon: FileTextIcon },
  { href: "/tenant/invoices", label: messages.nav.invoices, icon: ReceiptIcon },
  { href: "/tenant/incidents", label: messages.nav.incidents, icon: WrenchIcon },
  { href: "/tenant/notifications", label: messages.nav.notifications, icon: BellIcon },
] as const

/** Mobile-first navigation for the tenant area. */
export function TenantBottomNav() {
  const pathname = usePathname()

  return (
    <nav className="fixed inset-x-0 bottom-0 z-20 border-t bg-background pb-[env(safe-area-inset-bottom)]">
      <ul className="mx-auto flex max-w-xl">
        {items.map(({ href, label, icon: Icon }) => {
          const active = pathname === href || pathname.startsWith(`${href}/`)
          return (
            <li key={href} className="flex-1">
              <Link
                href={href}
                aria-current={active ? "page" : undefined}
                className={cn(
                  "flex flex-col items-center gap-1 py-2 text-xs",
                  active ? "text-primary" : "text-muted-foreground"
                )}
              >
                <Icon className="size-5" />
                <span>{label}</span>
              </Link>
            </li>
          )
        })}
      </ul>
    </nav>
  )
}
