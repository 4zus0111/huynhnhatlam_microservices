import { format, parseISO } from "date-fns"
import { vi } from "date-fns/locale"

const vnd = new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" })

export function formatVnd(amount: number | string): string {
  return vnd.format(Number(amount))
}

function toDate(value: string | Date): Date {
  return typeof value === "string" ? parseISO(value) : value
}

export function formatDate(value: string | Date): string {
  return format(toDate(value), "dd/MM/yyyy", { locale: vi })
}

export function formatDateTime(value: string | Date): string {
  return format(toDate(value), "dd/MM/yyyy HH:mm", { locale: vi })
}
