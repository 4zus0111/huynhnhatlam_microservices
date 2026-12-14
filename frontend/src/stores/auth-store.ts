import { create } from "zustand"

export type Role = "ADMIN" | "TENANT"

export interface SessionUser {
  id: string
  email: string
  fullName: string
  role: Role
  avatarUrl?: string | null
}

interface AuthState {
  /** Kept in memory only: never persisted to localStorage/sessionStorage. */
  accessToken: string | null
  user: SessionUser | null
  setSession: (accessToken: string, user: SessionUser) => void
  clear: () => void
}

export const useAuthStore = create<AuthState>()((set) => ({
  accessToken: null,
  user: null,
  setSession: (accessToken, user) => set({ accessToken, user }),
  clear: () => set({ accessToken: null, user: null }),
}))
