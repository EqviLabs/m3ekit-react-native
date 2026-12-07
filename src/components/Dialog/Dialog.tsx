import { useEffect, useState, type ReactNode } from 'react';
import { Animated, Modal, Pressable, ScrollView, Text, View, type StyleProp, type ViewStyle } from 'react-native';

import { useM3ETheme } from '../../theme/M3EProvider';
import { Button } from '../Button/Button';
import { Icon } from '../Icon/Icon';
import type { M3EIcon } from '../shared';
import { springConfig, textStyle, withAlpha } from '../styles';

export interface DialogAction {
  label: string;
  onPress?: () => void;
  /** Error-colored (e.g. "Delete"). */
  destructive?: boolean;
  /** Keeps the dialog open after the press. */
  keepOpen?: boolean;
}

export interface DialogProps {
  visible: boolean;
  /** Called when the dialog should close (scrim tap, back button, an action). */
  onDismiss: () => void;
  title: string;
  /** Supporting text. */
  text?: string;
  /** Hero icon: centers the title. */
  icon?: M3EIcon;
  /** Custom content below the text (e.g. a list of radio buttons). */
  children?: ReactNode;
  /** Text buttons, end-aligned; the last one is the confirming action. */
  actions?: DialogAction[];
  /** Close on scrim tap / back. Default true. */
  dismissable?: boolean;
  style?: StyleProp<ViewStyle>;
}

/** M3 basic dialog. */
export function Dialog({ visible, onDismiss, title, text, icon, children, actions = [], dismissable = true, style }: DialogProps) {
  const theme = useM3ETheme();
  const { colors, shapes, motion } = theme;
  const [mounted, setMounted] = useState(visible);
  // Mount as soon as it becomes visible; unmount after the exit animation.
  if (visible && !mounted) setMounted(true);
  const [anim] = useState(() => new Animated.Value(0));

  useEffect(() => {
    if (visible) {
      Animated.spring(anim, { ...springConfig(motion.defaultSpatial), toValue: 1 }).start();
    } else {
      Animated.timing(anim, { toValue: 0, duration: 150, useNativeDriver: true }).start(({ finished }) => finished && setMounted(false));
    }
  }, [anim, visible, motion.defaultSpatial]);

  return (
    <Modal transparent visible={mounted} onRequestClose={() => { if (dismissable) onDismiss(); }} statusBarTranslucent animationType="none">
      <Animated.View style={{ flex: 1, backgroundColor: withAlpha(colors.scrim, 0.32), opacity: anim, alignItems: 'center', justifyContent: 'center', padding: 48 }}>
        <Pressable style={{ position: 'absolute', inset: 0 }} onPress={() => dismissable && onDismiss()} accessibilityLabel="Close dialog" />
        <Animated.View
          accessibilityViewIsModal
          accessibilityRole="alert"
          style={[
            {
              minWidth: 280,
              maxWidth: 560,
              maxHeight: '100%',
              padding: 24,
              gap: 16,
              borderRadius: shapes.extraLarge,
              backgroundColor: colors.surfaceContainerHigh,
              transform: [{ scale: anim.interpolate({ inputRange: [0, 1], outputRange: [0.9, 1] }) }],
            },
            style,
          ]}>
          {icon != null && (
            <View style={{ alignItems: 'center' }}>
              <Icon icon={icon} color={colors.secondary} />
            </View>
          )}
          <Text style={[textStyle(theme, 'headlineSmall'), { color: colors.onSurface, textAlign: icon != null ? 'center' : 'left' }]}>{title}</Text>
          {(text || children) && (
            <ScrollView style={{ flexGrow: 0 }}>
              {text ? <Text style={[textStyle(theme, 'bodyMedium'), { color: colors.onSurfaceVariant }]}>{text}</Text> : null}
              {children}
            </ScrollView>
          )}
          {actions.length > 0 && (
            <View style={{ flexDirection: 'row', justifyContent: 'flex-end', flexWrap: 'wrap', gap: 8, marginTop: 8 }}>
              {actions.map((a) => (
                <Button
                  key={a.label}
                  label={a.label}
                  variant="text"
                  contentColor={a.destructive ? 'error' : undefined}
                  onPress={() => {
                    a.onPress?.();
                    if (!a.keepOpen) onDismiss();
                  }}
                />
              ))}
            </View>
          )}
        </Animated.View>
      </Animated.View>
    </Modal>
  );
}
