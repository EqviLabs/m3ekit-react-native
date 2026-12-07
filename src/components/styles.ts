// Style helpers for the components built in JS on top of the M3E tokens.
import { Platform, type TextStyle, type ViewStyle } from 'react-native';

import type { SpringToken } from '../tokens/motion';
import type { M3ETheme } from '../tokens/theme';
import type { TypeRole } from '../tokens/typography';

/** An M3 type role as an RN text style. */
export function textStyle(theme: M3ETheme, role: TypeRole): TextStyle {
  const t = theme.typography[role];
  return {
    fontSize: t.fontSize,
    lineHeight: t.lineHeight,
    letterSpacing: t.letterSpacing,
    fontWeight: t.fontWeight,
    ...(t.fontFamily ? { fontFamily: t.fontFamily } : null),
  };
}

/** M3 elevation (dp) as a platform shadow. */
export function shadow(level: number): ViewStyle {
  if (level <= 0) return {};
  return Platform.select<ViewStyle>({
    android: { elevation: level },
    default: {
      shadowColor: '#000',
      shadowOpacity: 0.12 + Math.min(level, 12) * 0.01,
      shadowRadius: level,
      shadowOffset: { width: 0, height: Math.ceil(level / 2) },
    },
  })!;
}

/** `#RRGGBB` + alpha → `#RRGGBBAA`. */
export function withAlpha(hex: string, alpha: number): string {
  const a = Math.round(Math.min(Math.max(alpha, 0), 1) * 255).toString(16).padStart(2, '0');
  return hex.length === 7 ? hex + a : hex;
}

/** An M3 spring token as `Animated.spring` config. */
export function springConfig(token: SpringToken) {
  return {
    stiffness: token.stiffness,
    damping: 2 * token.dampingRatio * Math.sqrt(token.stiffness),
    mass: 1,
    useNativeDriver: true,
  };
}
