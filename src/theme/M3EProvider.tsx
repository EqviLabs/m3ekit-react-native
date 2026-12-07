import { useMemo, type ReactNode } from 'react';
import { useColorScheme } from 'react-native';

import { M3EThemeContext, useM3EThemeContext } from './context';
import { createTheme, type CreateThemeOptions, type M3ETheme } from '../tokens/theme';

export type M3EProviderProps = {
  children?: ReactNode;
  /**
   * A full theme from `createTheme()`. If omitted, one is built from the remaining props,
   * following the system light/dark setting unless `dark` is given.
   */
  theme?: M3ETheme;
} & CreateThemeOptions;

/**
 * Provides an M3 Expressive theme to every `react-native-m3ekit` component below it.
 * Optional: components fall back to the M3 baseline theme without a provider.
 * Providers can be nested to re-theme a subtree.
 */
export function M3EProvider({ children, theme: themeProp, ...options }: M3EProviderProps) {
  const system = useColorScheme();
  const dark = options.dark ?? system === 'dark';
  const optionsKey = JSON.stringify(options);

  const theme = useMemo<M3ETheme>(
    () => themeProp ?? createTheme({ ...(JSON.parse(optionsKey) as CreateThemeOptions), dark }),
    [themeProp, optionsKey, dark]
  );

  // Native views receive the theme as a string and parse each distinct theme once.
  const value = useMemo(() => ({ theme, json: JSON.stringify(theme) }), [theme]);
  return <M3EThemeContext.Provider value={value}>{children}</M3EThemeContext.Provider>;
}

/** The active theme. Outside a provider, returns the baseline theme for the system color scheme. */
export function useM3ETheme(): M3ETheme {
  const ctx = useM3EThemeContext();
  const system = useColorScheme();
  const fallback = useMemo(() => createTheme({ dark: system === 'dark' }), [system]);
  return ctx?.theme ?? fallback;
}

/** Theme JSON for native views (`""` = native baseline following system light/dark). */
export function useM3ENativeTheme(): string {
  return useM3EThemeContext()?.json ?? '';
}
