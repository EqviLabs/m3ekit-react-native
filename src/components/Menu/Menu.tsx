import { forwardRef, memo, useImperativeHandle, useRef } from 'react';

import { M3ENativeView, type M3ENativeHandle } from '../../native/M3ENativeView';
import type { ButtonSize } from '../Button/Button';
import {
  autoSizeFor,
  BUTTON_HEIGHTS,
  resolveIcon,
  useResolvedOverrides,
  useSplitOverrides,
  type M3EIcon,
  type M3EOverrideProps,
  type M3EViewProps,
} from '../shared';

export interface MenuItem {
  label: string;
  icon?: M3EIcon;
  trailingIcon?: M3EIcon;
  /** e.g. a keyboard shortcut "⌘C". */
  trailingText?: string;
  supportingText?: string;
  disabled?: boolean;
  /** Selected item (tertiary-container highlight + check). */
  checked?: boolean;
  /** Error-colored item (e.g. Delete). */
  destructive?: boolean;
  /** Draws a divider above this item. */
  dividerBefore?: boolean;
}

/** Menu items with icons encoded for native code. */
export function menuItemsForNative(items: MenuItem[]) {
  return items.map((i) => ({ ...i, icon: resolveIcon(i.icon), trailingIcon: resolveIcon(i.trailingIcon) }));
}

/** Override props style the trigger button; `menuStyle` styles the popup. */
export interface MenuProps extends M3EViewProps, M3EOverrideProps {
  items: MenuItem[];
  onItemPress?: (index: number, item: MenuItem) => void;
  onOpen?: () => void;
  onDismiss?: () => void;
  /** Trigger icon. Default `"more_vert"` (the three-dot menu). */
  icon?: M3EIcon;
  size?: ButtonSize;
  variant?: 'standard' | 'filled' | 'tonal';
  /** Programmatically open/close. The menu also opens on tap. */
  expanded?: boolean;
  haptics?: boolean;
  /** Screen reader label for the trigger. Default "More options". */
  accessibilityLabel?: string;
  /** Popup overrides: `containerColor`, `contentColor`, `checkedContainerColor`, `cornerRadius`, `height` (row), `fontSize`, ... */
  menuStyle?: M3EOverrideProps;
}

/** `ref.current.open()` / `.close()`. */
export interface MenuHandle {
  open: () => void;
  close: () => void;
}

/**
 * M3 Expressive menu with its own trigger (the three-dot icon button by default).
 * The popup renders above all content natively (iOS window overlay / Android Compose popup).
 */
export const Menu = memo(
  forwardRef<MenuHandle, MenuProps>(function Menu(props, ref) {
    const native = useRef<M3ENativeHandle>(null);
    useImperativeHandle(ref, () => ({
      open: () => native.current?.dispatch('open'),
      close: () => native.current?.dispatch('close'),
    }));
    const { overrides, rest } = useSplitOverrides(props);
    const { onItemPress, onOpen, onDismiss, style, testID, items, menuStyle, icon, ...nativeProps } = rest;
    const menuOverrides = useResolvedOverrides(menuStyle);
    return (
      <M3ENativeView
        ref={native}
        component="MenuView"
        props={{
          ...nativeProps,
          icon: resolveIcon(icon),
          items: menuItemsForNative(items),
          overrides,
          menuOverrides: menuOverrides ?? {},
        }}
        events={{
          onItemPress: (e) => onItemPress?.(e.index as number, items[e.index as number]),
          onOpen: () => onOpen?.(),
          onDismiss: () => onDismiss?.(),
        }}
        autoSize={autoSizeFor(style)}
        estimatedHeight={props.height ?? BUTTON_HEIGHTS[props.size ?? 's']}
        style={style}
        testID={testID}
      />
    );
  })
);
