import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import { navItemsForNative, type NavigationItem } from '../NavigationBar/NavigationBar';
import { resolveIcon, useSplitOverrides, type M3EIcon, type M3EOverrideProps, type M3EViewProps } from '../shared';

export interface NavigationRailProps extends M3EViewProps, Pick<M3EOverrideProps, 'containerColor' | 'contentColor' | 'checkedContainerColor' | 'checkedContentColor' | 'iconSize'> {
  items: NavigationItem[];
  selected: number;
  onSelect?: (index: number) => void;
  /** Expanded (wide, labels beside icons) or collapsed (96dp). The menu button toggles it. */
  expanded?: boolean;
  onExpandedChange?: (expanded: boolean) => void;
  /** Show the menu button that expands / collapses the rail. Default true. */
  showMenuButton?: boolean;
  /** A FAB at the top of the rail (extended when the rail is expanded and a label is given). */
  fab?: { icon: M3EIcon; label?: string };
  onFabPress?: () => void;
  haptics?: boolean;
}

/** M3 Expressive navigation rail for medium and larger screens. Give it the full height. */
export const NavigationRail = memo(function NavigationRail(props: NavigationRailProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onSelect, onExpandedChange, onFabPress, style, testID, items, fab, ...native } = rest;
  return (
    <M3ENativeView
      component="NavigationRailView"
      props={{ ...native, overrides, items: navItemsForNative(items), fab: fab && { icon: resolveIcon(fab.icon), label: fab.label } }}
      events={{
        onSelect: (e) => onSelect?.(e.index as number),
        onExpandedChange: (e) => onExpandedChange?.(e.expanded as boolean),
        onFabPress: () => onFabPress?.(),
      }}
      autoSize="horizontal"
      style={[{ alignSelf: 'stretch' }, style]}
      testID={testID}
    />
  );
});
