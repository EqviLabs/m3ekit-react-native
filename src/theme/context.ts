import { createContext, useContext } from 'react';

import type { M3ETheme } from '../tokens/theme';

export interface M3EThemeContextValue {
  theme: M3ETheme;
  /** The theme serialized for native views. */
  json: string;
}

export const M3EThemeContext = createContext<M3EThemeContextValue | null>(null);

/** Current resolved M3E theme (or `null` outside an `<M3EProvider>`). */
export function useM3EThemeContext(): M3EThemeContextValue | null {
  return useContext(M3EThemeContext);
}
