import { Image, processColor, StyleSheet, type ImageSourcePropType, type StyleProp, type ViewStyle } from 'react-native';

import type { AutoSize } from '../native/M3ENativeView';
import { useM3ETheme } from '../theme/M3EProvider';
import type { ColorRole } from '../tokens/color';

/** A color value or the name of an M3 color role (e.g. `"tertiaryContainer"`). */
export type M3EColor = ColorRole | (string & {});

/** Props every native M3E view accepts. */
export interface M3EViewProps {
  style?: StyleProp<ViewStyle>;
  testID?: string;
}

/** Any RN color (`"red"`, `"#0af"`, `"rgba(...)"`) → `#RRGGBBAA`, the format native code parses. */
function toHex(color: string): string | undefined {
  const n = processColor(color);
  if (typeof n !== 'number') return undefined;
  const hex = (v: number) => v.toString(16).padStart(2, '0');
  // processColor gives 0xAARRGGBB.
  return `#${hex((n >>> 16) & 255)}${hex((n >>> 8) & 255)}${hex(n & 255)}${hex((n >>> 24) & 255)}`;
}

/** Resolves role names and RN color strings to `#RRGGBBAA` using the active theme. */
export function useColorResolver() {
  const theme = useM3ETheme();
  return (c?: M3EColor): string | undefined => {
    if (c == null) return undefined;
    return toHex((theme.colors as unknown as Record<string, string>)[c] ?? c);
  };
}

/**
 * Decides which axes the native view reports to Yoga. If the style pins a dimension
 * (width/flex/stretch), that axis follows RN layout instead of the content.
 */
export function autoSizeFor(style: StyleProp<ViewStyle>): AutoSize {
  const s = (StyleSheet.flatten(style) ?? {}) as ViewStyle;
  const fixedW = s.width != null || s.flex != null || s.flexGrow != null || s.alignSelf === 'stretch' || s.minWidth != null;
  const fixedH = s.height != null;
  if (fixedW && fixedH) return 'none';
  if (fixedW) return 'vertical';
  if (fixedH) return 'horizontal';
  return 'both';
}

/**
 * Escape hatches from the M3 tokens. Every interactive component accepts these;
 * anything you set wins over the theme and the size tokens.
 */
export interface M3EOverrideProps {
  /** Container (background) color — any color or a theme role name. */
  containerColor?: M3EColor;
  contentColor?: M3EColor;
  checkedContainerColor?: M3EColor;
  checkedContentColor?: M3EColor;
  borderColor?: M3EColor;
  borderWidth?: number;
  /** Resting corner radius (dp). */
  cornerRadius?: number;
  /** Corner radius while pressed (shape morph target). */
  pressedCornerRadius?: number;
  /** Corner radius while checked/selected. */
  checkedCornerRadius?: number;
  /** Container height (dp). */
  height?: number;
  paddingHorizontal?: number;
  iconSize?: number;
  iconSpacing?: number;
  fontSize?: number;
  fontWeight?: '100' | '200' | '300' | '400' | '500' | '600' | '700' | '800' | '900';
  fontFamily?: string;
  letterSpacing?: number;
  /** Shadow elevation (dp). */
  elevation?: number;
  /** Space between grouped elements (button groups, split buttons, FAB menu items). */
  gap?: number;
}

const COLOR_KEYS = ['containerColor', 'contentColor', 'checkedContainerColor', 'checkedContentColor', 'borderColor'] as const;
const OVERRIDE_KEYS = [
  ...COLOR_KEYS,
  'borderWidth', 'cornerRadius', 'pressedCornerRadius', 'checkedCornerRadius', 'height', 'paddingHorizontal',
  'iconSize', 'iconSpacing', 'fontSize', 'fontWeight', 'fontFamily', 'letterSpacing', 'elevation', 'gap',
] as const;

/** Splits override props from the rest and resolves role-name colors. */
export function useSplitOverrides<P extends object>(props: P): { overrides: Record<string, unknown>; rest: Omit<P, keyof M3EOverrideProps> } {
  const resolve = useColorResolver();
  const overrides: Record<string, unknown> = {};
  const rest: Record<string, unknown> = {};
  for (const [k, v] of Object.entries(props)) {
    if ((OVERRIDE_KEYS as readonly string[]).includes(k)) {
      if (v === undefined) continue;
      overrides[k] = (COLOR_KEYS as readonly string[]).includes(k) ? resolve(v as M3EColor) : v;
    } else {
      rest[k] = v;
    }
  }
  return { overrides, rest: rest as Omit<P, keyof M3EOverrideProps> };
}

/** Resolves an override object passed as a plain prop (e.g. `menuStyle`). */
export function useResolvedOverrides(o?: M3EOverrideProps): Record<string, unknown> | undefined {
  const { overrides } = useSplitOverrides(o ?? {});
  return o ? overrides : undefined;
}

/**
 * An icon: a Material Symbols name (`"favorite"`), an SF Symbol name on iOS (`"heart.fill"`), an
 * image (`require('./icon.png')` or `{ uri }`), or `{ source, tint: false }` to keep the image's colors.
 * Images are tinted with the content color by default, like Material icons.
 */
export type M3EIcon = string | ImageSourcePropType | { source: ImageSourcePropType; tint?: boolean };

/** Encodes an icon for native code: names pass through, images become `image:{json}`. */
export function resolveIcon(icon: M3EIcon | null | undefined): string | undefined {
  if (icon == null) return undefined;
  if (typeof icon === 'string') return icon;
  const withTint = typeof icon === 'object' && 'source' in icon ? icon : { source: icon as ImageSourcePropType, tint: true };
  const resolved = Image.resolveAssetSource(withTint.source as never);
  if (!resolved?.uri) return undefined;
  return 'image:' + JSON.stringify({ uri: resolved.uri, scale: resolved.scale ?? 1, tint: withTint.tint !== false });
}

/** Encodes an image (carousel items etc.): like an icon, but never tinted. */
export function resolveImage(image: ImageSourcePropType | string | undefined): string | undefined {
  if (image == null) return undefined;
  if (typeof image === 'string') return image;
  return resolveIcon({ source: image, tint: false });
}

/** M3E container heights per button size token, used before native measurement arrives. */
export const BUTTON_HEIGHTS: Record<string, number> = { xs: 32, s: 40, m: 56, l: 96, xl: 136 };
