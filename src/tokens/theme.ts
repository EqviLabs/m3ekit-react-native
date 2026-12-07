import {
  baselineDarkColors,
  baselineLightColors,
  colorSchemeFromSeed,
  type ColorScheme,
  type SchemeVariant,
} from './color';
import { expressiveMotion, standardMotion, type MotionScheme } from './motion';
import { cornerRadius, type ShapeScale } from './shape';
import { createTypography, type Typography, type TypographyOptions } from './typography';

/** A complete, resolved M3 Expressive theme. Plain data: serializable and safe to share. */
export interface M3ETheme {
  dark: boolean;
  colors: ColorScheme;
  typography: Typography;
  shapes: ShapeScale;
  motion: MotionScheme;
}

export interface CreateThemeOptions {
  /** Dark theme. Default `false`. */
  dark?: boolean;
  /** Generate colors from a seed color (dynamic color). Ignored roles can still be overridden by `colors`. */
  seedColor?: string;
  /** Dynamic color variant used with `seedColor`. Default `'tonalSpot'`. */
  variant?: SchemeVariant;
  /** Contrast level, -1..1. Default 0. */
  contrast?: number;
  /** Override individual color roles. */
  colors?: Partial<ColorScheme>;
  /** Fonts / per-style overrides. */
  typography?: TypographyOptions & Partial<Typography>;
  /** `'expressive'` (default), `'standard'`, or a custom spring set. */
  motion?: 'expressive' | 'standard' | MotionScheme;
  /** Override corner radii. */
  shapes?: Partial<ShapeScale>;
}

/** Creates a resolved theme. Everything is optional: `createTheme()` gives the M3 baseline (purple) theme. */
export function createTheme(options: CreateThemeOptions = {}): M3ETheme {
  const dark = options.dark ?? false;
  const base = options.seedColor
    ? colorSchemeFromSeed(options.seedColor, { dark, variant: options.variant, contrast: options.contrast })
    : dark
      ? baselineDarkColors
      : baselineLightColors;

  const { brandFontFamily, plainFontFamily, ...typeOverrides } = options.typography ?? {};
  const motion =
    options.motion === 'standard'
      ? standardMotion
      : typeof options.motion === 'object'
        ? options.motion
        : expressiveMotion;

  return {
    dark,
    colors: { ...base, ...options.colors },
    typography: { ...createTypography({ brandFontFamily, plainFontFamily }), ...typeOverrides },
    shapes: { ...cornerRadius, ...options.shapes },
    motion,
  };
}

export const baselineLightTheme: M3ETheme = createTheme();
export const baselineDarkTheme: M3ETheme = createTheme({ dark: true });
