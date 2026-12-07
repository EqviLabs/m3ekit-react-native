/** A single M3 type style. Sizes are in dp/pt. */
export interface TextStyleToken {
  fontFamily?: string;
  fontSize: number;
  lineHeight: number;
  letterSpacing: number;
  fontWeight: '400' | '500' | '700';
}

export type TypeRole =
  | 'displayLarge'
  | 'displayMedium'
  | 'displaySmall'
  | 'headlineLarge'
  | 'headlineMedium'
  | 'headlineSmall'
  | 'titleLarge'
  | 'titleMedium'
  | 'titleSmall'
  | 'bodyLarge'
  | 'bodyMedium'
  | 'bodySmall'
  | 'labelLarge'
  | 'labelMedium'
  | 'labelSmall';

export type EmphasizedTypeRole = `${TypeRole}Emphasized`;

export type Typography = Record<TypeRole | EmphasizedTypeRole, TextStyleToken>;

const R = '400' as const;
const M = '500' as const;
const B = '700' as const;

// [size, lineHeight, tracking, weight, emphasizedWeight, brand?]
const SCALE: Record<TypeRole, [number, number, number, TextStyleToken['fontWeight'], TextStyleToken['fontWeight'], boolean]> = {
  displayLarge: [57, 64, -0.25, R, M, true],
  displayMedium: [45, 52, 0, R, M, true],
  displaySmall: [36, 44, 0, R, M, true],
  headlineLarge: [32, 40, 0, R, M, true],
  headlineMedium: [28, 36, 0, R, M, true],
  headlineSmall: [24, 32, 0, R, M, true],
  titleLarge: [22, 28, 0, R, M, true],
  titleMedium: [16, 24, 0.15, M, B, false],
  titleSmall: [14, 20, 0.1, M, B, false],
  bodyLarge: [16, 24, 0.5, R, M, false],
  bodyMedium: [14, 20, 0.25, R, M, false],
  bodySmall: [12, 16, 0.4, R, M, false],
  labelLarge: [14, 20, 0.1, M, B, false],
  labelMedium: [12, 16, 0.5, M, B, false],
  labelSmall: [11, 16, 0.5, M, B, false],
};

export interface TypographyOptions {
  /** Font family for display/headline/titleLarge ("brand" typeface). Defaults to the platform font. */
  brandFontFamily?: string;
  /** Font family for everything else ("plain" typeface). Defaults to the platform font. */
  plainFontFamily?: string;
}

/** Builds the 30-style M3 Expressive type scale (15 baseline + 15 emphasized). */
export function createTypography(options: TypographyOptions = {}): Typography {
  const out = {} as Typography;
  for (const [role, [size, lh, tracking, w, ew, brand]] of Object.entries(SCALE) as [
    TypeRole,
    (typeof SCALE)[TypeRole],
  ][]) {
    const fontFamily = brand ? options.brandFontFamily : options.plainFontFamily;
    out[role] = { fontFamily, fontSize: size, lineHeight: lh, letterSpacing: tracking, fontWeight: w };
    out[`${role}Emphasized`] = { fontFamily, fontSize: size, lineHeight: lh, letterSpacing: tracking, fontWeight: ew };
  }
  return out;
}

export const baselineTypography: Typography = createTypography();
