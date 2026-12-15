import type { PageResponse } from "@/types/api"

export type ContractStatus = "DRAFT" | "ACTIVE" | "EXPIRED" | "TERMINATED"

export interface Contract {
  id: string
  contractNo: string
  roomId: string
  propertyId: string
  roomCode: string
  propertyName: string
  propertyAddress: string
  primaryTenantId: string
  primaryTenantName: string
  startDate: string
  endDate: string
  monthlyRent: number
  depositAmount: number
  initialElectricIndex: number
  initialWaterIndex: number
  status: ContractStatus
  terms: string | null
}

export type ContractPage = PageResponse<Contract>

export interface CreateContractInput {
  roomId: string
  primaryTenantId: string
  startDate: string
  endDate: string
  monthlyRent: number
  depositAmount: number
  initialElectricIndex: number
  initialWaterIndex: number
}
