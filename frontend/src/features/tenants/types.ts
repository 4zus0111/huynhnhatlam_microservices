import type { PageResponse } from "@/types/api"

export interface Tenant {
  id: string
  fullName: string
  phone: string
  email: string | null
  idNumber: string
}

export type TenantPage = PageResponse<Tenant>
