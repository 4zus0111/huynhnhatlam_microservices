import type { PageResponse } from "@/types/api"

export type RoomStatus = "AVAILABLE" | "OCCUPIED" | "MAINTENANCE"

export interface Property {
  id: string
  code: string
  name: string
  address: string
  electricityUnitPrice: number
  waterUnitPrice: number
}

export interface Room {
  id: string
  propertyId: string
  code: string
  floor: number
  areaM2: number
  basePrice: number
  maxOccupants: number
  status: RoomStatus
}

/** Answer of rental-service, which asks property-service for the room status. */
export interface RoomAvailability {
  roomId: string
  roomCode: string
  propertyName: string
  roomStatus: RoomStatus
  available: boolean
}

export type PropertyPage = PageResponse<Property>
export type RoomPage = PageResponse<Room>
