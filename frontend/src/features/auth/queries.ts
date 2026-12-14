import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"
import { useRouter } from "next/navigation"

import { login, loginWithGoogle, logout, refreshSession } from "@/features/auth/session"
import { homePathFor, LOGIN_PATH } from "@/lib/routes"

export const authKeys = {
  all: ["auth"] as const,
  session: () => [...authKeys.all, "session"] as const,
}

/** Silent login on app load: exchanges the httpOnly refresh cookie for an access token. */
export function useSession() {
  return useQuery({
    queryKey: authKeys.session(),
    queryFn: refreshSession,
    staleTime: Infinity,
    retry: false,
  })
}

export function useLogin() {
  const router = useRouter()
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (values: { email: string; password: string }) =>
      login(values.email, values.password),
    onSuccess: (session) => {
      queryClient.setQueryData(authKeys.session(), session)
      router.replace(homePathFor(session.user.role))
    },
  })
}

export function useGoogleLogin() {
  const router = useRouter()
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (idToken: string) => loginWithGoogle(idToken),
    onSuccess: (session) => {
      queryClient.setQueryData(authKeys.session(), session)
      router.replace(homePathFor(session.user.role))
    },
  })
}

export function useLogout() {
  const router = useRouter()
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: logout,
    onSettled: () => {
      queryClient.clear()
      router.replace(LOGIN_PATH)
    },
  })
}
