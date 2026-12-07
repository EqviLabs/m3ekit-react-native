import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import type { ButtonSize } from '../Button/Button';
import { menuItemsForNative, type MenuItem } from '../Menu/Menu';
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

export interface SplitButtonProps extends M3EViewProps, M3EOverrideProps {
  label: string;
  icon?: M3EIcon;
  /** Trailing button icon. Default chevron. */
  trailingIcon?: M3EIcon;
  size?: ButtonSize;
  variant?: 'filled' | 'tonal' | 'elevated' | 'outlined';
  /** Trailing button checked (e.g. its menu is open): chevron flips, trailing button becomes round. */
  expanded?: boolean;
  disabled?: boolean;
  haptics?: boolean;
  onPress?: () => void;
  /** Called with the requested next `expanded` value. */
  onTrailingPress?: (nextExpanded: boolean) => void;
  /** If set, the trailing button opens this M3E menu natively. */
  menuItems?: MenuItem[];
  onMenuItemPress?: (index: number, item: MenuItem) => void;
  menuStyle?: M3EOverrideProps;
}

/** M3 Expressive split button: a primary action plus a menu/options trigger. */
export const SplitButton = memo(function SplitButton(props: SplitButtonProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onPress, onTrailingPress, onMenuItemPress, menuItems, menuStyle, style, testID, icon, trailingIcon, ...native } = rest;
  const menuOverrides = useResolvedOverrides(menuStyle);
  return (
    <M3ENativeView
      component="SplitButtonView"
      props={{
        ...native,
        icon: resolveIcon(icon),
        trailingIcon: resolveIcon(trailingIcon),
        overrides,
        menuItems: menuItems && menuItemsForNative(menuItems),
        menuOverrides: menuOverrides ?? {},
      }}
      events={{
        onM3EPress: () => onPress?.(),
        onM3ETrailingPress: (e) => onTrailingPress?.(e.expanded as boolean),
        onMenuItemPress: (e) => menuItems && onMenuItemPress?.(e.index as number, menuItems[e.index as number]),
      }}
      autoSize={autoSizeFor(style)}
      estimatedHeight={props.height ?? BUTTON_HEIGHTS[props.size ?? 's']}
      style={style}
      testID={testID}
    />
  );
});
