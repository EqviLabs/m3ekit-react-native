import { forwardRef, memo, useImperativeHandle, useRef } from 'react';

import { M3ENativeView, type M3ENativeHandle } from '../../native/M3ENativeView';
import {
  autoSizeFor,
  resolveIcon,
  useSplitOverrides,
  type M3EIcon,
  type M3EOverrideProps,
  type M3EViewProps,
} from '../shared';

export interface FabMenuItem {
  label: string;
  icon?: M3EIcon;
}

/** Override props apply to the menu items (container/content colors, height, radius, fonts, gap). */
export interface FabMenuProps extends M3EViewProps, M3EOverrideProps {
  items: FabMenuItem[];
  /** Controlled open state. The menu also toggles itself; listen with `onToggle`. */
  expanded?: boolean;
  onToggle?: (expanded: boolean) => void;
  onItemPress?: (index: number, item: FabMenuItem) => void;
  icon?: M3EIcon;
  checkedIcon?: M3EIcon;
  size?: 'baseline' | 'medium' | 'large';
  color?: 'primary' | 'secondary' | 'tertiary';
  horizontalAlignment?: 'start' | 'center' | 'end';
  haptics?: boolean;
}

/** `ref.current.expand()` / `.collapse()` / `.toggle()`. */
export interface FabMenuHandle {
  expand: () => void;
  collapse: () => void;
  toggle: () => void;
}

/**
 * M3 Expressive FAB menu. Place it absolutely (e.g. `position: 'absolute', right: 16, bottom: 16`)
 * so it grows upward when opened.
 */
export const FabMenu = memo(
  forwardRef<FabMenuHandle, FabMenuProps>(function FabMenu(props, ref) {
    const native = useRef<M3ENativeHandle>(null);
    useImperativeHandle(ref, () => ({
      expand: () => native.current?.dispatch('expand'),
      collapse: () => native.current?.dispatch('collapse'),
      toggle: () => native.current?.dispatch('toggle'),
    }));
    const { overrides, rest } = useSplitOverrides(props);
    const { onToggle, onItemPress, style, testID, items, icon, checkedIcon, ...nativeProps } = rest;
    return (
      <M3ENativeView
        ref={native}
        component="FabMenuView"
        props={{
          ...nativeProps,
          icon: resolveIcon(icon),
          checkedIcon: resolveIcon(checkedIcon),
          overrides,
          items: items.map((i) => ({ label: i.label, icon: resolveIcon(i.icon) })),
        }}
        events={{
          onToggle: (e) => onToggle?.(e.expanded as boolean),
          onItemPress: (e) => onItemPress?.(e.index as number, items[e.index as number]),
        }}
        autoSize={autoSizeFor(style)}
        style={style}
        testID={testID}
      />
    );
  })
);
