import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState, type ReactNode } from 'react';
import { AccessibilityInfo, Animated, Text, View, type StyleProp, type ViewStyle } from 'react-native';

import { useM3ETheme } from '../../theme/M3EProvider';
import { Button } from '../Button/Button';
import { IconButton } from '../IconButton/IconButton';
import { shadow, springConfig, textStyle } from '../styles';

export interface SnackbarOptions {
  message: string;
  actionLabel?: string;
  onAction?: () => void;
  /** Show a close button. */
  showClose?: boolean;
  /** Milliseconds; 0 keeps it until dismissed. Default 4000 (10000 with an action). */
  duration?: number;
}

export interface SnackbarProps extends SnackbarOptions {
  visible: boolean;
  onDismiss: () => void;
  style?: StyleProp<ViewStyle>;
}

/** M3 snackbar, controlled. For an app-wide one use `<SnackbarHost>` + `useSnackbar()`. */
export function Snackbar({ visible, onDismiss, message, actionLabel, onAction, showClose, duration, style }: SnackbarProps) {
  const theme = useM3ETheme();
  const { colors, shapes, motion } = theme;
  const [mounted, setMounted] = useState(visible);
  // Mount as soon as it becomes visible; unmount after the exit animation.
  if (visible && !mounted) setMounted(true);
  const [anim] = useState(() => new Animated.Value(0));
  const timeout = duration ?? (actionLabel ? 10000 : 4000);

  useEffect(() => {
    if (visible) {
      AccessibilityInfo.announceForAccessibility(message);
      Animated.spring(anim, { ...springConfig(motion.defaultSpatial), toValue: 1 }).start();
      if (timeout > 0) {
        const t = setTimeout(onDismiss, timeout);
        return () => clearTimeout(t);
      }
    } else {
      Animated.timing(anim, { toValue: 0, duration: 150, useNativeDriver: true }).start(({ finished }) => finished && setMounted(false));
    }
    return undefined;
  }, [anim, visible, message, timeout, onDismiss, motion.defaultSpatial]);

  if (!mounted) return null;
  return (
    <Animated.View
      accessibilityLiveRegion="polite"
      style={[
        {
          position: 'absolute',
          left: 16,
          right: 16,
          bottom: 16,
          minHeight: 48,
          flexDirection: 'row',
          alignItems: 'center',
          paddingLeft: 16,
          paddingRight: actionLabel || showClose ? 4 : 16,
          borderRadius: shapes.extraSmall,
          backgroundColor: colors.inverseSurface,
          opacity: anim,
          transform: [{ translateY: anim.interpolate({ inputRange: [0, 1], outputRange: [24, 0] }) }],
          ...shadow(3),
        },
        style,
      ]}>
      <Text style={[textStyle(theme, 'bodyMedium'), { flex: 1, color: colors.inverseOnSurface, paddingVertical: 14 }]}>{message}</Text>
      {actionLabel ? (
        <Button
          label={actionLabel}
          variant="text"
          contentColor="inversePrimary"
          onPress={() => {
            onAction?.();
            onDismiss();
          }}
        />
      ) : null}
      {showClose ? <IconButton icon="close" accessibilityLabel="Dismiss" contentColor="inverseOnSurface" onPress={onDismiss} /> : null}
    </Animated.View>
  );
}

const SnackbarContext = createContext<((options: SnackbarOptions) => void) | null>(null);

/** Shows app-wide snackbars from `useSnackbar()`. Put it near the root, around your screens. */
export function SnackbarHost({ children, style }: { children?: ReactNode; style?: StyleProp<ViewStyle> }) {
  const [current, setCurrent] = useState<(SnackbarOptions & { id: number }) | null>(null);
  const [visible, setVisible] = useState(false);
  const queue = useRef<SnackbarOptions[]>([]);
  const active = useRef(false);
  const counter = useRef(0);
  const dismissTimer = useRef<ReturnType<typeof setTimeout> | null>(null);

  const next = useCallback(() => {
    const item = queue.current.shift();
    active.current = item !== undefined;
    if (item) {
      counter.current += 1;
      setCurrent({ ...item, id: counter.current });
      setVisible(true);
    } else {
      setCurrent(null);
    }
  }, []);

  const show = useCallback(
    (options: SnackbarOptions) => {
      queue.current.push(options);
      if (!active.current) next();
    },
    [next]
  );

  const dismiss = useCallback(() => {
    if (!active.current || dismissTimer.current !== null) return;
    setVisible(false);
    dismissTimer.current = setTimeout(() => {
      dismissTimer.current = null;
      next();
    }, 200);
  }, [next]);

  useEffect(() => () => {
    if (dismissTimer.current !== null) clearTimeout(dismissTimer.current);
  }, []);

  const value = useMemo(() => show, [show]);
  return (
    <SnackbarContext.Provider value={value}>
      <View style={{ flex: 1 }}>
        {children}
        {current && <Snackbar {...current} key={current.id} visible={visible} onDismiss={dismiss} style={style} />}
      </View>
    </SnackbarContext.Provider>
  );
}

/** `const showSnackbar = useSnackbar(); showSnackbar({ message: 'Archived', actionLabel: 'Undo', onAction })`. */
export function useSnackbar(): (options: SnackbarOptions) => void {
  const show = useContext(SnackbarContext);
  if (!show) throw new Error('useSnackbar must be used inside <SnackbarHost>.');
  return show;
}
