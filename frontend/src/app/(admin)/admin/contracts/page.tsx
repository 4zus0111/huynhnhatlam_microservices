import { PageHeader } from "@/components/shared/page-header"
import { ContractsView } from "@/features/contracts/components/contracts-view"
import { messages } from "@/lib/messages.vi"

export default function AdminContractsPage() {
  return (
    <>
      <PageHeader title={messages.nav.contracts} description={messages.contracts.description} />
      <ContractsView />
    </>
  )
}
