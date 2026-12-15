import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"

import { propertyKeys } from "@/features/properties/queries"

import { activateContract, createContract, fetchContracts, terminateContract } from "./api"

export const contractKeys = {
  all: ["contracts"] as const,
  list: () => [...contractKeys.all, "list"] as const,
}

export function useContracts() {
  return useQuery({ queryKey: contractKeys.list(), queryFn: fetchContracts })
}

/** Room status lives in property-service, so refresh both caches after a state change. */
function useRefreshAfterChange() {
  const queryClient = useQueryClient()
  return () => {
    void queryClient.invalidateQueries({ queryKey: contractKeys.all })
    void queryClient.invalidateQueries({ queryKey: propertyKeys.all })
  }
}

export function useCreateContract() {
  const refresh = useRefreshAfterChange()
  return useMutation({ mutationFn: createContract, onSuccess: refresh })
}

export function useActivateContract() {
  const refresh = useRefreshAfterChange()
  return useMutation({ mutationFn: activateContract, onSuccess: refresh, onError: refresh })
}

export function useTerminateContract() {
  const refresh = useRefreshAfterChange()
  return useMutation({ mutationFn: terminateContract, onSuccess: refresh, onError: refresh })
}
