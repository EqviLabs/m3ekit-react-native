import { memo, useMemo, useState } from 'react';
import { Animated, type NativeScrollEvent, type NativeSyntheticEvent } from 'react-native';

import { M3ENativeView, type DrivenValue } from '../../native/M3ENativeView';
import { resolveIcon, useSplitOverrides, type M3EIcon, type M3EOverrideProps, type M3EViewProps } from '../shared';

export type TopAppBarVariant = 'small' | 'centerAligned' | 'medium' | 'large';

export interface TopAppBarAction {
  icon: M3EIcon;
  /** Accessibility label. */
  label?: string;
  disabled?: boolean;
}

export interface TopAppBarProps extends M3EViewProps, Pick<M3EOverrideProps, 'containerColor' | 'contentColor' | 'fontSize' | 'fontWeight' | 'fontFamily'> {
  title: string;
  subtitle?: string;
  /** `small` / `centerAligned` (64dp), or flexible `medium` (112→64) / `large` (152→64). */
  variant?: TopAppBarVariant;
  navigationIcon?: { icon: M3EIcon; label?: string };
  onNavigationPress?: () => void;
  actions?: TopAppBarAction[];
  onActionPress?: (index: number, action: TopAppBarAction) => void;
  /**
   * 0 = expanded, 1 = collapsed. Pass the `collapsedFraction` from `useTopAppBarScroll` to collapse
   * with your scroll view, natively (no re-render per frame). Any value > 0 shows the scrolled color.
   */
  collapsedFraction?: DrivenValue;
  haptics?: boolean;
}

const EXPANDED: Record<TopAppBarVariant, number> = { small: 64, centerAligned: 64, medium: 112, large: 152 };

/** M3 Expressive top app bar. Place it above your scroll view. */
export const TopAppBar = memo(function TopAppBar(props: TopAppBarProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onNavigationPress, onActionPress, style, testID, navigationIcon, actions, collapsedFraction, ...native } = rest;
  const variant = props.variant ?? 'small';
  const expanded = EXPANDED[variant];
  const fraction = collapsedFraction ?? 0;
  // Flexible bars change height as they collapse; static fractions compute it here, animated
  // ones interpolate (so the bar and the content below move together).
  const height =
    typeof fraction === 'number'
      ? expanded - (expanded - 64) * Math.min(Math.max(fraction, 0), 1)
      : (fraction as Animated.Value).interpolate({ inputRange: [0, 1], outputRange: [expanded, 64], extrapolate: 'clamp' });
  return (
    <M3ENativeView
      component="TopAppBarView"
      props={{
        ...native,
        overrides,
        navigationIcon: navigationIcon && { icon: resolveIcon(navigationIcon.icon), label: navigationIcon.label },
        actions: (actions ?? []).map((a) => ({ ...a, icon: resolveIcon(a.icon) ?? '' })),
      }}
      value={fraction}
      events={{
        onNavigationPress: () => onNavigationPress?.(),
        onActionPress: (e) => actions && onActionPress?.(e.index as number, actions[e.index as number]),
      }}
      autoSize="none"
      style={[{ alignSelf: 'stretch', height: height as number }, style]}
      testID={testID}
    />
  );
});

/**
 * Wires a scroll view to a flexible top app bar: the bar collapses as content scrolls, without
 * re-rendering. Spread `scrollProps` on an `Animated.ScrollView` / `Animated.FlatList`.
 *
 *     const { collapsedFraction, scrollProps } = useTopAppBarScroll('large');
 *     <TopAppBar title="Inbox" variant="large" collapsedFraction={collapsedFraction} />
 *     <Animated.ScrollView {...scrollProps}>...</Animated.ScrollView>
 */
export function useTopAppBarScroll(variant: TopAppBarVariant = 'large') {
  const [scrollY] = useState(() => new Animated.Value(0));
  return useMemo(() => {
    const distance = Math.max(EXPANDED[variant] - 64, 1);
    const collapsedFraction = scrollY.interpolate({ inputRange: [0, distance], outputRange: [0, 1], extrapolate: 'clamp' });
    const onScroll = Animated.event<NativeSyntheticEvent<NativeScrollEvent>>(
      [{ nativeEvent: { contentOffset: { y: scrollY } } }],
      { useNativeDriver: false }
    );
    return { collapsedFraction, scrollY, scrollProps: { onScroll, scrollEventThrottle: 16 } };
  }, [scrollY, variant]);
}
