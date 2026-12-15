"use client"

import { useState } from "react"

import { EmptyState } from "@/components/shared/empty-state"
import { MoneyText } from "@/components/shared/money-text"
import { StatusBadge, type StatusTone } from "@/components/shared/status-badge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Skeleton } from "@/components/ui/skeleton"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table"
import { getErrorMessage, messages } from "@/lib/messages.vi"

import { useProperties, useRoomAvailability, useRooms } from "../queries"
import type { RoomStatus } from "../types"

const statusView: Record<RoomStatus, { label: string; tone: StatusTone }> = {
  AVAILABLE: { label: messages.properties.status.available, tone: "green" },
  OCCUPIED: { label: messages.properties.status.occupied, tone: "blue" },
  MAINTENANCE: { label: messages.properties.status.maintenance, tone: "amber" },
}

function ErrorState({ error, onRetry }: { error: unknown; onRetry: () => void }) {
  return (
    <div className="flex flex-col items-start gap-2 rounded-lg border border-destructive/40 p-4">
      <p className="text-sm text-destructive">
        {messages.common.loadError}: {getErrorMessage(error)}
      </p>
      <Button variant="outline" size="sm" onClick={onRetry}>
        {messages.common.retry}
      </Button>
    </div>
  )
}

function AvailabilityResult({ roomId }: { roomId: string }) {
  const { data, error, isFetching } = useRoomAvailability(roomId)

  if (isFetching) return <p className="text-sm text-muted-foreground">{messages.common.loading}</p>
  if (error) return <p className="text-sm text-destructive">{getErrorMessage(error)}</p>
  if (!data) return null

  return (
    <p className="text-sm">
      {messages.properties.availability.result(data.roomCode, data.propertyName, data.available)}
    </p>
  )
}

export function PropertiesView() {
  const [propertyId, setPropertyId] = useState<string | null>(null)
  const [checkedRoomId, setCheckedRoomId] = useState<string | null>(null)

  const properties = useProperties()
  const rooms = useRooms(propertyId)

  return (
    <div className="grid gap-6 lg:grid-cols-[minmax(0,1fr)_minmax(0,2fr)]">
      <Card>
        <CardHeader>
          <CardTitle>{messages.properties.listTitle}</CardTitle>
        </CardHeader>
        <CardContent className="flex flex-col gap-2">
          {properties.isPending ? (
            <>
              <Skeleton className="h-14 w-full" />
              <Skeleton className="h-14 w-full" />
            </>
          ) : properties.isError ? (
            <ErrorState error={properties.error} onRetry={() => void properties.refetch()} />
          ) : properties.data.content.length === 0 ? (
            <EmptyState />
          ) : (
            properties.data.content.map((property) => (
              <Button
                key={property.id}
                variant={property.id === propertyId ? "secondary" : "outline"}
                className="h-auto flex-col items-start gap-0.5 py-2 text-left"
                onClick={() => {
                  setPropertyId(property.id)
                  setCheckedRoomId(null)
                }}
              >
                <span className="font-medium">
                  {property.code} - {property.name}
                </span>
                <span className="text-xs font-normal text-muted-foreground">
                  {property.address}
                </span>
              </Button>
            ))
          )}
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>{messages.properties.roomsTitle}</CardTitle>
        </CardHeader>
        <CardContent className="flex flex-col gap-4">
          {propertyId === null ? (
            <EmptyState title={messages.properties.selectProperty} />
          ) : rooms.isPending ? (
            <Skeleton className="h-32 w-full" />
          ) : rooms.isError ? (
            <ErrorState error={rooms.error} onRetry={() => void rooms.refetch()} />
          ) : rooms.data.content.length === 0 ? (
            <EmptyState />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{messages.properties.columns.code}</TableHead>
                  <TableHead>{messages.properties.columns.floor}</TableHead>
                  <TableHead>{messages.properties.columns.price}</TableHead>
                  <TableHead>{messages.properties.columns.status}</TableHead>
                  <TableHead />
                </TableRow>
              </TableHeader>
              <TableBody>
                {rooms.data.content.map((room) => (
                  <TableRow key={room.id}>
                    <TableCell className="font-medium">{room.code}</TableCell>
                    <TableCell>{room.floor}</TableCell>
                    <TableCell>
                      <MoneyText amount={room.basePrice} />
                    </TableCell>
                    <TableCell>
                      <StatusBadge {...statusView[room.status]} />
                    </TableCell>
                    <TableCell className="text-right">
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={() => setCheckedRoomId(room.id)}
                      >
                        {messages.properties.availability.button}
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}

          {checkedRoomId !== null ? <AvailabilityResult roomId={checkedRoomId} /> : null}
        </CardContent>
      </Card>
    </div>
  )
}
