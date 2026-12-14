import { PageHeader } from "@/components/shared/page-header"
import { messages } from "@/lib/messages.vi"

export default function AdminDashboardPage() {
  return <PageHeader title={messages.nav.dashboard} />
}
