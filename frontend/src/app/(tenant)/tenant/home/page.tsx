import { PageHeader } from "@/components/shared/page-header"
import { messages } from "@/lib/messages.vi"

export default function TenantHomePage() {
  return <PageHeader title={messages.nav.home} />
}
