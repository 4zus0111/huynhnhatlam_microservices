import { api } from "@/lib/axios"

import type { PropertyPage, RoomAvailability, RoomPage } from "./types"

export async function fetchProperties(): Promise<PropertyPage> {
  const response = await api.get<PropertyPage>("/properties", { params: { size: 100 } })
  return response.data
}

export async function fetchRooms(propertyId: string): Promise<RoomPage> {
  const response = await api.get<RoomPage>(`/properties/${propertyId}/rooms`, {
    params: { size: 100 },
  })
  return response.data
}

/** Goes through rental-service (8083), which calls property-service internally. */
export async function fetchRoomAvailability(roomId: string): Promise<RoomAvailability> {
  const response = await api.get<RoomAvailability>(`/contracts/rooms/${roomId}/availability`)
  return response.data
}
