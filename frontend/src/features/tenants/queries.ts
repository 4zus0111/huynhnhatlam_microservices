import { useQuery } from "@tanstack/react-query"

import { fetchTenants } from "./api"

export const tenantKeys = {
  all: ["tenants"] as const,
  list: () => [...tenantKeys.all, "list"] as const,
}

export function useTenants() {
  return useQuery({ queryKey: tenantKeys.list(), queryFn: fetchTenants })
}
