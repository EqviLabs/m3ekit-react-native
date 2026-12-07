import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import { resolveIcon, useSplitOverrides, type M3EIcon, type M3EOverrideProps, type M3EViewProps } from '../shared';

export interface ToolbarItem {
  icon: M3EIcon;
  /** Accessibility label. */
  label?: string;
  /** Makes it a toggle item; filled while checked. */
  checked?: boolean;
  disabled?: boolean;
}

function itemsForNative(items: ToolbarItem[]) {
  return items.map((i) => ({ ...i, icon: resolveIcon(i.icon) ?? '' }));
}

interface ToolbarBaseProps extends M3EViewProps, Pick<M3EOverrideProps, 'containerColor' | 'contentColor' | 'elevation' | 'gap' | 'height'> {
  items: ToolbarItem[];
  onItemPress?: (index: number, item: ToolbarItem) => void;
  /** A FAB next to the toolbar. */
  fab?: { icon: M3EIcon; label?: string };
  onFabPress?: () => void;
  /** `standard` (surfaceContainer) or `vibrant` (primaryContainer). */
  colors?: 'standard' | 'vibrant';
  haptics?: boolean;
}

export interface FloatingToolbarProps extends ToolbarBaseProps {
  /** Collapse (e.g. while scrolling down) to show only the FAB. Default true. */
  expanded?: boolean;
  vertical?: boolean;
}

/**
 * M3 Expressive floating toolbar. Position it absolutely (e.g. bottom-center or bottom-end) over
 * your content.
 */
export const FloatingToolbar = memo(function FloatingToolbar(props: FloatingToolbarProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onItemPress, onFabPress, style, testID, items, fab, ...native } = rest;
  return (
    <M3ENativeView
      component="FloatingToolbarView"
      props={{ ...native, overrides, items: itemsForNative(items), fab: fab && { icon: resolveIcon(fab.icon), label: fab.label } }}
      events={{
        onItemPress: (e) => onItemPress?.(e.index as number, items[e.index as number]),
        onFabPress: () => onFabPress?.(),
      }}
      autoSize="both"
      estimatedHeight={props.vertical ? undefined : 72 + 16}
      style={style}
      testID={testID}
    />
  );
});

/** M3 Expressive docked toolbar: full width at the bottom of the screen. */
export const DockedToolbar = memo(function DockedToolbar(props: ToolbarBaseProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onItemPress, onFabPress, style, testID, items, fab, ...native } = rest;
  return (
    <M3ENativeView
      component="DockedToolbarView"
      props={{ ...native, overrides, items: itemsForNative(items), fab: fab && { icon: resolveIcon(fab.icon), label: fab.label } }}
      events={{
        onItemPress: (e) => onItemPress?.(e.index as number, items[e.index as number]),
        onFabPress: () => onFabPress?.(),
      }}
      autoSize="vertical"
      estimatedHeight={props.height ?? 64}
      style={[{ alignSelf: 'stretch' }, style]}
      testID={testID}
    />
  );
});
