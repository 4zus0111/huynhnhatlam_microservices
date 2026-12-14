import { QueryClient } from "@tanstack/react-query"
import { toast } from "sonner"

import { isApiError } from "@/lib/api-error"
import { getErrorMessage } from "@/lib/messages.vi"

export function makeQueryClient(): QueryClient {
  return new QueryClient({
    defaultOptions: {
      queries: {
        staleTime: 30_000,
        refetchOnWindowFocus: false,
        retry: (failureCount, error) => {
          if (isApiError(error) && error.status >= 400 && error.status < 500) return false
          return failureCount < 2
        },
      },
      mutations: {
        onError: (error) => {
          toast.error(getErrorMessage(error))
        },
      },
    },
  })
}
