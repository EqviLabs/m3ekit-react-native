import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import type { ButtonSize } from '../Button/Button';
import {
  autoSizeFor,
  BUTTON_HEIGHTS,
  resolveIcon,
  useSplitOverrides,
  type M3EIcon,
  type M3EOverrideProps,
  type M3EViewProps,
} from '../shared';

export interface IconButtonProps extends M3EViewProps, M3EOverrideProps {
  icon: M3EIcon;
  /** Icon shown while checked (toggle). */
  checkedIcon?: M3EIcon;
  size?: ButtonSize;
  /** Horizontal padding preset. Default `'default'`. */
  width?: 'narrow' | 'default' | 'wide';
  variant?: 'standard' | 'filled' | 'tonal' | 'outlined';
  shape?: 'round' | 'square';
  /** Make it a toggle icon button. */
  checked?: boolean;
  onCheckedChange?: (checked: boolean) => void;
  disabled?: boolean;
  haptics?: boolean;
  /** Screen reader label. Strongly recommended: icon buttons have no visible text. */
  accessibilityLabel?: string;
  onPress?: () => void;
}

export const IconButton = memo(function IconButton(props: IconButtonProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onPress, onCheckedChange, checked, style, testID, icon, checkedIcon, ...native } = rest;
  return (
    <M3ENativeView
      component="IconButtonView"
      props={{
        ...native,
        icon: resolveIcon(icon),
        checkedIcon: resolveIcon(checkedIcon),
        overrides,
        toggleable: checked != null,
        checked: checked ?? false,
      }}
      events={{
        onM3EPress: () => onPress?.(),
        onCheckedChange: (e) => onCheckedChange?.(e.checked as boolean),
      }}
      autoSize={autoSizeFor(style)}
      estimatedHeight={props.height ?? BUTTON_HEIGHTS[props.size ?? 's']}
      style={style}
      testID={testID}
    />
  );
});
