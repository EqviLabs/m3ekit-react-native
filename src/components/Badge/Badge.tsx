import { memo, type ReactNode } from 'react';
import { Text, View, type StyleProp, type ViewStyle } from 'react-native';

import { useM3ETheme } from '../../theme/M3EProvider';
import { useColorResolver, type M3EColor } from '../shared';
import { textStyle } from '../styles';

export interface BadgeProps {
  /** Omit (or `''`) for a 6dp dot; a number or text for a large badge. Numbers over `max` show `max+`. */
  value?: number | string;
  max?: number;
  containerColor?: M3EColor;
  contentColor?: M3EColor;
  style?: StyleProp<ViewStyle>;
}

/** M3 badge: a dot or a count. */
export const Badge = memo(function Badge({ value, max = 999, containerColor, contentColor, style }: BadgeProps) {
  const theme = useM3ETheme();
  const resolve = useColorResolver();
  const bg = resolve(containerColor) ?? theme.colors.error;
  if (value === undefined || value === '') {
    return <View accessibilityLabel="New" style={[{ width: 6, height: 6, borderRadius: 3, backgroundColor: bg }, style]} />;
  }
  const text = typeof value === 'number' && value > max ? `${max}+` : String(value);
  return (
    <View
      accessibilityLabel={typeof value === 'number' ? `${value} new` : text}
      style={[{ minWidth: 16, height: 16, borderRadius: 8, paddingHorizontal: 4, backgroundColor: bg, alignItems: 'center', justifyContent: 'center' }, style]}>
      <Text style={[textStyle(theme, 'labelSmall'), { color: resolve(contentColor) ?? theme.colors.onError, lineHeight: 16 }]}>{text}</Text>
    </View>
  );
});

export interface BadgedProps extends BadgeProps {
  /** Hides the badge without unmounting the content. */
  visible?: boolean;
  children: ReactNode;
}

/** Places a badge on the top-end corner of its child (e.g. an icon). */
export function Badged({ children, visible = true, style, ...badge }: BadgedProps) {
  const dot = badge.value === undefined || badge.value === '';
  return (
    <View style={[{ alignSelf: 'flex-start' }, style]}>
      {children}
      {visible && (
        <View pointerEvents="none" style={{ position: 'absolute', top: dot ? -3 : -4, end: dot ? -3 : -12 }}>
          <Badge {...badge} />
        </View>
      )}
    </View>
  );
}
