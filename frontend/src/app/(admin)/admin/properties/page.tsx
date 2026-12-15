import { PageHeader } from "@/components/shared/page-header"
import { PropertiesView } from "@/features/properties/components/properties-view"
import { messages } from "@/lib/messages.vi"

export default function AdminPropertiesPage() {
  return (
    <>
      <PageHeader
        title={messages.nav.properties}
        description={messages.properties.description}
      />
      <PropertiesView />
    </>
  )
}
