import { api } from "@/lib/axios"

import type { Contract, ContractPage, CreateContractInput } from "./types"

export async function fetchContracts(): Promise<ContractPage> {
  const response = await api.get<ContractPage>("/contracts", { params: { size: 100 } })
  return response.data
}

export async function createContract(input: CreateContractInput): Promise<Contract> {
  const response = await api.post<Contract>("/contracts", input)
  return response.data
}

/** rental-service flips the room to OCCUPIED in property-service, then activates. */
export async function activateContract(id: string): Promise<Contract> {
  const response = await api.post<Contract>(`/contracts/${id}/activate`)
  return response.data
}

/** rental-service terminates, then releases the room in property-service. */
export async function terminateContract(id: string): Promise<Contract> {
  const response = await api.post<Contract>(`/contracts/${id}/terminate`)
  return response.data
}
