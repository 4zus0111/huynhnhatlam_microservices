import { useQuery } from "@tanstack/react-query"

import { fetchProperties, fetchRoomAvailability, fetchRooms } from "./api"

export const propertyKeys = {
  all: ["properties"] as const,
  list: () => [...propertyKeys.all, "list"] as const,
  rooms: (propertyId: string) => [...propertyKeys.all, "rooms", propertyId] as const,
  availability: (roomId: string) => [...propertyKeys.all, "availability", roomId] as const,
}

export function useProperties() {
  return useQuery({ queryKey: propertyKeys.list(), queryFn: fetchProperties })
}

export function useRooms(propertyId: string | null) {
  return useQuery({
    queryKey: propertyKeys.rooms(propertyId ?? ""),
    queryFn: () => fetchRooms(propertyId as string),
    enabled: propertyId !== null,
  })
}

/** Only runs after the admin asks for a room (`roomId` set), mirroring the Lab 01 "find" button. */
export function useRoomAvailability(roomId: string | null) {
  return useQuery({
    queryKey: propertyKeys.availability(roomId ?? ""),
    queryFn: () => fetchRoomAvailability(roomId as string),
    enabled: roomId !== null,
    retry: false,
  })
}
