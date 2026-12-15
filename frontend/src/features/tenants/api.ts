import { api } from "@/lib/axios"

import type { TenantPage } from "./types"

export async function fetchTenants(): Promise<TenantPage> {
  const response = await api.get<TenantPage>("/tenants", { params: { size: 100 } })
  return response.data
}
