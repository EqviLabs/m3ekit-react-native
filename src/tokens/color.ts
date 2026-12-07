import {
  argbFromHex,
  DynamicScheme,
  Hct,
  hexFromArgb,
  MaterialDynamicColors,
  SchemeContent,
  SchemeExpressive,
  SchemeFidelity,
  SchemeFruitSalad,
  SchemeMonochrome,
  SchemeNeutral,
  SchemeRainbow,
  SchemeTonalSpot,
  SchemeVibrant,
} from '@material/material-color-utilities';

import { baselineDarkColors, baselineLightColors } from './baseline';

/** All Material 3 color roles. Values are `#RRGGBB` (or any RN color string). */
export interface ColorScheme {
  primary: string;
  onPrimary: string;
  primaryContainer: string;
  onPrimaryContainer: string;
  inversePrimary: string;
  primaryFixed: string;
  primaryFixedDim: string;
  onPrimaryFixed: string;
  onPrimaryFixedVariant: string;
  secondary: string;
  onSecondary: string;
  secondaryContainer: string;
  onSecondaryContainer: string;
  secondaryFixed: string;
  secondaryFixedDim: string;
  onSecondaryFixed: string;
  onSecondaryFixedVariant: string;
  tertiary: string;
  onTertiary: string;
  tertiaryContainer: string;
  onTertiaryContainer: string;
  tertiaryFixed: string;
  tertiaryFixedDim: string;
  onTertiaryFixed: string;
  onTertiaryFixedVariant: string;
  error: string;
  onError: string;
  errorContainer: string;
  onErrorContainer: string;
  background: string;
  onBackground: string;
  surface: string;
  onSurface: string;
  surfaceVariant: string;
  onSurfaceVariant: string;
  surfaceTint: string;
  inverseSurface: string;
  inverseOnSurface: string;
  surfaceBright: string;
  surfaceDim: string;
  surfaceContainerLowest: string;
  surfaceContainerLow: string;
  surfaceContainer: string;
  surfaceContainerHigh: string;
  surfaceContainerHighest: string;
  outline: string;
  outlineVariant: string;
  scrim: string;
  shadow: string;
}

export type ColorRole = keyof ColorScheme;

/** Dynamic-color scheme variants from Material Color Utilities. */
export type SchemeVariant =
  | 'tonalSpot'
  | 'expressive'
  | 'vibrant'
  | 'fidelity'
  | 'content'
  | 'neutral'
  | 'monochrome'
  | 'rainbow'
  | 'fruitSalad';

export interface SeedSchemeOptions {
  /** Generate the dark variant. */
  dark?: boolean;
  /** Scheme variant. M3 Expressive apps typically use `'expressive'` or `'vibrant'`. Default `'tonalSpot'`. */
  variant?: SchemeVariant;
  /** Contrast level from -1 (reduced) to 1 (high). Default 0. */
  contrast?: number;
  /** Color spec version. `'2025'` produces the Material 3 Expressive color spec. Default `'2025'`. */
  specVersion?: '2021' | '2025';
}

const SCHEMES: Record<SchemeVariant, any> = {
  tonalSpot: SchemeTonalSpot,
  expressive: SchemeExpressive,
  vibrant: SchemeVibrant,
  fidelity: SchemeFidelity,
  content: SchemeContent,
  neutral: SchemeNeutral,
  monochrome: SchemeMonochrome,
  rainbow: SchemeRainbow,
  fruitSalad: SchemeFruitSalad,
};

const ROLES = Object.keys(baselineLightColors) as ColorRole[];

/** Builds a full color scheme from a single seed color using Material Color Utilities. */
export function colorSchemeFromSeed(seed: string, options: SeedSchemeOptions = {}): ColorScheme {
  const { dark = false, variant = 'tonalSpot', contrast = 0, specVersion = '2025' } = options;
  const Scheme = SCHEMES[variant];
  const scheme: DynamicScheme = new Scheme(
    Hct.fromInt(argbFromHex(seed)),
    dark,
    contrast,
    specVersion,
    'phone'
  );
  const out = {} as ColorScheme;
  for (const role of ROLES) {
    const dyn = (MaterialDynamicColors as any)[role];
    out[role] = dyn ? hexFromArgb(dyn.getArgb(scheme)).toUpperCase() : baselineLightColors[role];
  }
  out.shadow = '#000000';
  return out;
}

export const lightColorScheme = (overrides: Partial<ColorScheme> = {}): ColorScheme => ({
  ...baselineLightColors,
  ...overrides,
});

export const darkColorScheme = (overrides: Partial<ColorScheme> = {}): ColorScheme => ({
  ...baselineDarkColors,
  ...overrides,
});

export { baselineDarkColors, baselineLightColors };
