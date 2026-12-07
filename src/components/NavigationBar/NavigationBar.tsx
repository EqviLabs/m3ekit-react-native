import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import { resolveIcon, useSplitOverrides, type M3EIcon, type M3EOverrideProps, type M3EViewProps } from '../shared';

export interface NavigationItem {
  label: string;
  icon: M3EIcon;
  /** e.g. a filled variant shown while selected. */
  selectedIcon?: M3EIcon;
  /** `''` for a dot, text (e.g. `'3'`) for a large badge. */
  badge?: string;
  disabled?: boolean;
}

export function navItemsForNative(items: NavigationItem[]) {
  return items.map((i) => ({ ...i, icon: resolveIcon(i.icon) ?? '', selectedIcon: resolveIcon(i.selectedIcon) }));
}

export interface NavigationBarProps extends M3EViewProps, Pick<M3EOverrideProps, 'containerColor' | 'contentColor' | 'checkedContainerColor' | 'checkedContentColor' | 'height' | 'iconSize'> {
  items: NavigationItem[];
  selected: number;
  onSelect?: (index: number) => void;
  /** `vertical` (icon over label, compact widths) or `horizontal` (icon beside label, medium widths). */
  itemLayout?: 'vertical' | 'horizontal';
  haptics?: boolean;
}

/**
 * M3 Expressive navigation bar (64dp). Put it at the bottom of the screen; it fills the bottom safe
 * area with its container color on iOS.
 */
export const NavigationBar = memo(function NavigationBar(props: NavigationBarProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onSelect, style, testID, items, ...native } = rest;
  return (
    <M3ENativeView
      component="NavigationBarView"
      props={{ ...native, overrides, items: navItemsForNative(items) }}
      events={{ onSelect: (e) => onSelect?.(e.index as number) }}
      autoSize="vertical"
      estimatedHeight={props.height ?? 64}
      style={[{ alignSelf: 'stretch' }, style]}
      testID={testID}
    />
  );
});
