import { useEffect, useMemo, useState, type ReactNode } from 'react';
import { Animated, Dimensions, Modal, PanResponder, Pressable, View, type StyleProp, type ViewStyle } from 'react-native';

import { useM3ETheme } from '../../theme/M3EProvider';
import { springConfig, withAlpha } from '../styles';

export interface BottomSheetProps {
  visible: boolean;
  /** Called when the sheet should close (scrim tap, drag down, back button). */
  onDismiss: () => void;
  children?: ReactNode;
  /** Show the drag handle. Default true. */
  dragHandle?: boolean;
  /** Close by dragging down or tapping the scrim. Default true. */
  dismissable?: boolean;
  /** Max height as a fraction of the screen. Default 0.9. */
  maxHeight?: number;
  style?: StyleProp<ViewStyle>;
  accessibilityLabel?: string;
}

/** M3 modal bottom sheet: slides up with a spring, drag down or tap the scrim to close. */
export function BottomSheet({ visible, onDismiss, children, dragHandle = true, dismissable = true, maxHeight = 0.9, style, accessibilityLabel }: BottomSheetProps) {
  const { colors, motion } = useM3ETheme();
  const screen = Dimensions.get('window').height;
  const [mounted, setMounted] = useState(visible);
  // Mount as soon as it becomes visible; unmount after the exit animation.
  if (visible && !mounted) setMounted(true);
  const [offset] = useState(() => new Animated.Value(screen));
  const [height, setHeight] = useState(screen);

  useEffect(() => {
    if (visible) {
      Animated.spring(offset, { ...springConfig(motion.defaultSpatial), toValue: 0 }).start();
    } else {
      Animated.spring(offset, { ...springConfig(motion.fastEffects), toValue: height }).start(({ finished }) => finished && setMounted(false));
    }
  }, [offset, visible, height, motion.defaultSpatial, motion.fastEffects]);

  const pan = useMemo(
    () =>
      PanResponder.create({
        onMoveShouldSetPanResponder: (_, g) => dismissable && g.dy > 6 && Math.abs(g.dy) > Math.abs(g.dx),
        onPanResponderMove: (_, g) => offset.setValue(Math.max(0, g.dy)),
        onPanResponderRelease: (_, g) => {
          if (g.dy > height * 0.3 || g.vy > 1) onDismiss();
          else Animated.spring(offset, { ...springConfig(motion.fastSpatial), toValue: 0 }).start();
        },
      }),
    [dismissable, offset, height, onDismiss, motion.fastSpatial]
  );

  const scrim = offset.interpolate({ inputRange: [0, Math.max(height, 1)], outputRange: [0.32, 0], extrapolate: 'clamp' });

  return (
    <Modal transparent visible={mounted} onRequestClose={() => { if (dismissable) onDismiss(); }} statusBarTranslucent animationType="none">
      <View style={{ flex: 1, justifyContent: 'flex-end' }}>
        <Animated.View style={{ position: 'absolute', inset: 0, backgroundColor: colors.scrim, opacity: scrim }}>
          <Pressable style={{ flex: 1 }} onPress={() => dismissable && onDismiss()} accessibilityLabel="Close sheet" />
        </Animated.View>
        <Animated.View
          accessibilityViewIsModal
          accessibilityLabel={accessibilityLabel}
          onLayout={(e) => setHeight(e.nativeEvent.layout.height)}
          {...pan.panHandlers}
          style={[
            {
              maxHeight: screen * maxHeight,
              borderTopLeftRadius: 28,
              borderTopRightRadius: 28,
              backgroundColor: colors.surfaceContainerLow,
              paddingBottom: 24,
              transform: [{ translateY: offset }],
            },
            style,
          ]}>
          {dragHandle && (
            <View style={{ alignItems: 'center', paddingVertical: 22 }} accessibilityRole="adjustable" accessibilityLabel="Drag handle">
              <View style={{ width: 32, height: 4, borderRadius: 2, backgroundColor: withAlpha(colors.onSurfaceVariant, 0.4) }} />
            </View>
          )}
          {children}
        </Animated.View>
      </View>
    </Modal>
  );
}
