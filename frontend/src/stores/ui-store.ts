import { create } from "zustand"

interface UiState {
  /** Property filter shared by admin list pages. */
  selectedPropertyId: string | null
  setSelectedPropertyId: (id: string | null) => void
}

export const useUiStore = create<UiState>()((set) => ({
  selectedPropertyId: null,
  setSelectedPropertyId: (id) => set({ selectedPropertyId: id }),
}))
