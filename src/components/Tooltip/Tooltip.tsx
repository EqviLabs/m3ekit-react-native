import { cloneElement, isValidElement, useEffect, useState, type ReactElement } from 'react';
import { Animated, Text, View, type GestureResponderEvent, type StyleProp, type ViewStyle } from 'react-native';

import { useM3ETheme } from '../../theme/M3EProvider';
import { textStyle } from '../styles';

export interface TooltipProps {
  /** Tooltip text (also used as the accessibility hint). */
  text: string;
  /** One element that accepts `onLongPress` (e.g. `Pressable` or another RN touchable). */
  children: ReactElement<{ onLongPress?: (e: GestureResponderEvent) => void; accessibilityHint?: string }>;
  /** Milliseconds the tooltip stays up. Default 1500. */
  duration?: number;
  style?: StyleProp<ViewStyle>;
}

/** M3 plain tooltip: shown above its child on long press. */
export function Tooltip({ text, children, duration = 1500, style }: TooltipProps) {
  const theme = useM3ETheme();
  const { colors, shapes } = theme;
  // Show counter (0 = hidden); each long press bumps it, restarting the timer.
  const [shownAt, setShownAt] = useState(0);
  const shown = shownAt > 0;
  const [anim] = useState(() => new Animated.Value(0));

  useEffect(() => {
    Animated.timing(anim, { toValue: shown ? 1 : 0, duration: 150, useNativeDriver: true }).start();
  }, [anim, shown]);
  useEffect(() => {
    if (!shownAt) return undefined;
    const t = setTimeout(() => setShownAt(0), duration);
    return () => clearTimeout(t);
  }, [shownAt, duration]);

  if (!isValidElement(children)) return children;
  const child = cloneElement(children, {
    accessibilityHint: children.props.accessibilityHint ?? text,
    onLongPress: (e: GestureResponderEvent) => {
      children.props.onLongPress?.(e);
      setShownAt((n) => n + 1);
    },
  });

  return (
    <View style={[{ alignSelf: 'flex-start' }, style]}>
      {child}
      <Animated.View
        pointerEvents="none"
        importantForAccessibility="no-hide-descendants"
        style={{
          position: 'absolute',
          bottom: '100%',
          alignSelf: 'center',
          marginBottom: 4,
          opacity: anim,
          transform: [{ scale: anim.interpolate({ inputRange: [0, 1], outputRange: [0.8, 1] }) }],
        }}>
        <View style={{ minHeight: 24, paddingHorizontal: 8, justifyContent: 'center', borderRadius: shapes.extraSmall, backgroundColor: colors.inverseSurface }}>
          <Text numberOfLines={1} style={[textStyle(theme, 'bodySmall'), { color: colors.inverseOnSurface }]}>
            {text}
          </Text>
        </View>
      </Animated.View>
    </View>
  );
}
