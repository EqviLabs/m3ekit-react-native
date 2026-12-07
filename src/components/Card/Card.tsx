import { memo, type ReactNode } from 'react';
import { Pressable, View, type StyleProp, type ViewStyle } from 'react-native';

import { useM3ETheme } from '../../theme/M3EProvider';
import { useColorResolver, type M3EColor } from '../shared';
import { shadow, withAlpha } from '../styles';

export interface CardProps {
  /** `elevated` (surfaceContainerLow + shadow), `filled` (surfaceContainerHighest) or `outlined`. */
  variant?: 'elevated' | 'filled' | 'outlined';
  children?: ReactNode;
  /** Makes the card pressable, with an M3 pressed state layer. */
  onPress?: () => void;
  onLongPress?: () => void;
  disabled?: boolean;
  containerColor?: M3EColor;
  contentColor?: M3EColor;
  /** Corner radius in dp. Default the theme's `medium` (12). */
  cornerRadius?: number;
  /** Shadow elevation in dp. Default 1 for elevated cards. */
  elevation?: number;
  style?: StyleProp<ViewStyle>;
  accessibilityLabel?: string;
  testID?: string;
}

/** M3 card: a container for your own content. */
export const Card = memo(function Card({
  variant = 'elevated',
  children,
  onPress,
  onLongPress,
  disabled,
  containerColor,
  contentColor,
  cornerRadius,
  elevation,
  style,
  accessibilityLabel,
  testID,
}: CardProps) {
  const { colors, shapes } = useM3ETheme();
  const resolve = useColorResolver();
  const bg =
    resolve(containerColor) ??
    (variant === 'elevated' ? colors.surfaceContainerLow : variant === 'filled' ? colors.surfaceContainerHighest : colors.surface);
  const radius = cornerRadius ?? shapes.medium;
  const base: ViewStyle = {
    backgroundColor: bg,
    borderRadius: radius,
    ...(variant === 'outlined' ? { borderWidth: 1, borderColor: colors.outlineVariant } : null),
    ...shadow(elevation ?? (variant === 'elevated' ? 1 : 0)),
    opacity: disabled ? 0.38 : 1,
  };
  const overlay = resolve(contentColor) ?? colors.onSurface;
  if (!onPress && !onLongPress) {
    return (
      <View style={[base, style]} testID={testID} accessibilityLabel={accessibilityLabel}>
        {children}
      </View>
    );
  }
  return (
    <Pressable
      onPress={onPress}
      onLongPress={onLongPress}
      disabled={disabled}
      accessibilityRole="button"
      accessibilityLabel={accessibilityLabel}
      accessibilityState={{ disabled: !!disabled }}
      testID={testID}
      style={[base, style]}>
      {({ pressed }) => (
        <>
          {children}
          <View
            pointerEvents="none"
            style={{ position: 'absolute', inset: 0, borderRadius: radius, backgroundColor: pressed ? withAlpha(overlay, 0.1) : 'transparent' }}
          />
        </>
      )}
    </Pressable>
  );
});
