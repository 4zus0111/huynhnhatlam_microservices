import { formatVnd } from "@/lib/format"
import { cn } from "@/lib/utils"

export function MoneyText({
  amount,
  className,
}: {
  amount: number | string
  className?: string
}) {
  return <span className={cn("tabular-nums", className)}>{formatVnd(amount)}</span>
}
