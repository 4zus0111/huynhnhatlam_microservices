import type { Role } from "@/stores/auth-store"

export const LOGIN_PATH = "/login"

export function homePathFor(role: Role): string {
  return role === "ADMIN" ? "/admin/dashboard" : "/tenant/home"
}
