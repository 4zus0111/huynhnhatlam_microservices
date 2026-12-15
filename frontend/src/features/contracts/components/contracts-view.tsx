"use client"

import { useState, type FormEvent } from "react"
import { toast } from "sonner"

import { ConfirmDialog } from "@/components/shared/confirm-dialog"
import { EmptyState } from "@/components/shared/empty-state"
import { MoneyText } from "@/components/shared/money-text"
import { StatusBadge, type StatusTone } from "@/components/shared/status-badge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Skeleton } from "@/components/ui/skeleton"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table"
import { useProperties, useRooms } from "@/features/properties/queries"
import { useTenants } from "@/features/tenants/queries"
import { formatDate } from "@/lib/format"
import { getErrorMessage, messages } from "@/lib/messages.vi"

import {
  useActivateContract,
  useContracts,
  useCreateContract,
  useTerminateContract,
} from "../queries"
import type { Contract, ContractStatus } from "../types"

const m = messages.contracts

const statusView: Record<ContractStatus, { label: string; tone: StatusTone }> = {
  DRAFT: { label: m.status.draft, tone: "gray" },
  ACTIVE: { label: m.status.active, tone: "green" },
  EXPIRED: { label: m.status.expired, tone: "amber" },
  TERMINATED: { label: m.status.terminated, tone: "red" },
}

const selectClass =
  "h-9 w-full rounded-md border border-input bg-transparent px-3 text-sm shadow-xs"

type Pending = { kind: "activate" | "terminate"; contract: Contract } | null

function CreateContractForm() {
  const [propertyId, setPropertyId] = useState("")
  const [roomId, setRoomId] = useState("")
  const [tenantId, setTenantId] = useState("")
  const properties = useProperties()
  const rooms = useRooms(propertyId === "" ? null : propertyId)
  const tenants = useTenants()
  const create = useCreateContract()

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const data = new FormData(form)
    create.mutate(
      {
        roomId,
        primaryTenantId: tenantId,
        startDate: String(data.get("startDate")),
        endDate: String(data.get("endDate")),
        monthlyRent: Number(data.get("monthlyRent")),
        depositAmount: Number(data.get("depositAmount")),
        initialElectricIndex: Number(data.get("electric")),
        initialWaterIndex: Number(data.get("water")),
      },
      {
        onSuccess: () => {
          toast.success(m.created)
          form.reset()
          setRoomId("")
          setTenantId("")
        },
      },
    )
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle>{m.createTitle}</CardTitle>
      </CardHeader>
      <CardContent>
        <form onSubmit={onSubmit} className="grid gap-3 md:grid-cols-2">
          <label className="grid gap-1 text-sm">
            {m.fields.property}
            <select
              className={selectClass}
              value={propertyId}
              onChange={(e) => {
                setPropertyId(e.target.value)
                setRoomId("")
              }}
              required
            >
              <option value="">{m.select}</option>
              {properties.data?.content.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.code} - {p.name}
                </option>
              ))}
            </select>
          </label>
          <label className="grid gap-1 text-sm">
            {m.fields.room}
            <select
              className={selectClass}
              value={roomId}
              onChange={(e) => setRoomId(e.target.value)}
              required
            >
              <option value="">{m.select}</option>
              {rooms.data?.content
                .filter((r) => r.status === "AVAILABLE")
                .map((r) => (
                  <option key={r.id} value={r.id}>
                    {r.code}
                  </option>
                ))}
            </select>
          </label>
          <label className="grid gap-1 text-sm">
            {m.fields.tenant}
            <select
              className={selectClass}
              value={tenantId}
              onChange={(e) => setTenantId(e.target.value)}
              required
            >
              <option value="">{m.select}</option>
              {tenants.data?.content.map((t) => (
                <option key={t.id} value={t.id}>
                  {t.fullName} ({t.idNumber})
                </option>
              ))}
            </select>
          </label>
          <label className="grid gap-1 text-sm">
            {m.fields.startDate}
            <Input name="startDate" type="date" required />
          </label>
          <label className="grid gap-1 text-sm">
            {m.fields.endDate}
            <Input name="endDate" type="date" required />
          </label>
          <label className="grid gap-1 text-sm">
            {m.fields.monthlyRent}
            <Input name="monthlyRent" type="number" min={0} required />
          </label>
          <label className="grid gap-1 text-sm">
            {m.fields.depositAmount}
            <Input name="depositAmount" type="number" min={0} required />
          </label>
          <label className="grid gap-1 text-sm">
            {m.fields.electric}
            <Input name="electric" type="number" min={0} defaultValue={0} required />
          </label>
          <label className="grid gap-1 text-sm">
            {m.fields.water}
            <Input name="water" type="number" min={0} defaultValue={0} required />
          </label>
          <div className="flex items-end">
            <Button type="submit" disabled={create.isPending}>
              {m.create}
            </Button>
          </div>
        </form>
      </CardContent>
    </Card>
  )
}

export function ContractsView() {
  const contracts = useContracts()
  const activate = useActivateContract()
  const terminate = useTerminateContract()
  const [pending, setPending] = useState<Pending>(null)

  function confirm() {
    if (pending === null) return
    const { kind, contract } = pending
    const mutation = kind === "activate" ? activate : terminate
    mutation.mutate(contract.id, {
      onSuccess: () => toast.success(kind === "activate" ? m.activated : m.terminated),
      onSettled: () => setPending(null),
    })
  }

  return (
    <div className="flex flex-col gap-6">
      <CreateContractForm />
      <Card>
        <CardHeader>
          <CardTitle>{m.listTitle}</CardTitle>
        </CardHeader>
        <CardContent>
          {contracts.isPending ? (
            <Skeleton className="h-32 w-full" />
          ) : contracts.isError ? (
            <div className="flex flex-col items-start gap-2">
              <p className="text-sm text-destructive">
                {messages.common.loadError}: {getErrorMessage(contracts.error)}
              </p>
              <Button variant="outline" size="sm" onClick={() => void contracts.refetch()}>
                {messages.common.retry}
              </Button>
            </div>
          ) : contracts.data.content.length === 0 ? (
            <EmptyState />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{m.columns.no}</TableHead>
                  <TableHead>{m.columns.room}</TableHead>
                  <TableHead>{m.columns.tenant}</TableHead>
                  <TableHead>{m.columns.period}</TableHead>
                  <TableHead>{m.columns.rent}</TableHead>
                  <TableHead>{m.columns.status}</TableHead>
                  <TableHead />
                </TableRow>
              </TableHeader>
              <TableBody>
                {contracts.data.content.map((c) => (
                  <TableRow key={c.id}>
                    <TableCell className="font-medium">{c.contractNo}</TableCell>
                    <TableCell>
                      {c.propertyName} / {c.roomCode}
                    </TableCell>
                    <TableCell>{c.primaryTenantName}</TableCell>
                    <TableCell>
                      {formatDate(c.startDate)} - {formatDate(c.endDate)}
                    </TableCell>
                    <TableCell>
                      <MoneyText amount={c.monthlyRent} />
                    </TableCell>
                    <TableCell>
                      <StatusBadge {...statusView[c.status]} />
                    </TableCell>
                    <TableCell className="space-x-2 text-right">
                      {c.status === "DRAFT" ? (
                        <Button
                          size="sm"
                          onClick={() => setPending({ kind: "activate", contract: c })}
                        >
                          {m.activate}
                        </Button>
                      ) : null}
                      {c.status === "ACTIVE" ? (
                        <Button
                          size="sm"
                          variant="destructive"
                          onClick={() => setPending({ kind: "terminate", contract: c })}
                        >
                          {m.terminate}
                        </Button>
                      ) : null}
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>

      <ConfirmDialog
        open={pending !== null}
        onOpenChange={(open) => {
          if (!open) setPending(null)
        }}
        title={pending?.kind === "activate" ? m.activate : m.terminate}
        description={pending?.kind === "activate" ? m.activateConfirm : m.terminateConfirm}
        destructive={pending?.kind === "terminate"}
        pending={activate.isPending || terminate.isPending}
        onConfirm={confirm}
      />
    </div>
  )
}
