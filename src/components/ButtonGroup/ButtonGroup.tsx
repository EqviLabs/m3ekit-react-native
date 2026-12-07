import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import type { ButtonSize, ButtonVariant } from '../Button/Button';
import {
  autoSizeFor,
  BUTTON_HEIGHTS,
  resolveIcon,
  useSplitOverrides,
  type M3EIcon,
  type M3EOverrideProps,
  type M3EViewProps,
} from '../shared';

export interface ButtonGroupItem {
  label?: string;
  icon?: M3EIcon;
  checkedIcon?: M3EIcon;
  disabled?: boolean;
}

export interface ButtonGroupProps extends M3EViewProps, M3EOverrideProps {
  items: ButtonGroupItem[];
  /** Selected indices. */
  selected?: number[];
  selectionMode?: 'single' | 'multi' | 'none';
  /** `'connected'` (segmented, replaces SegmentedButton) or `'standard'` (spaced, press-to-grow). */
  type?: 'connected' | 'standard';
  size?: ButtonSize;
  variant?: ButtonVariant;
  haptics?: boolean;
  onSelectionChange?: (selected: number[]) => void;
  onItemPress?: (index: number) => void;
}

/** M3 Expressive button group. Stretch it (`alignSelf: 'stretch'`) to make connected items share the width. */
export const ButtonGroup = memo(function ButtonGroup(props: ButtonGroupProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onSelectionChange, onItemPress, style, testID, items, ...native } = rest;
  return (
    <M3ENativeView
      component="ButtonGroupView"
      props={{
        ...native,
        overrides,
        items: items.map((i) => ({
          label: i.label ?? '',
          icon: resolveIcon(i.icon),
          checkedIcon: resolveIcon(i.checkedIcon),
          disabled: i.disabled,
        })),
      }}
      events={{
        onSelectionChange: (e) => onSelectionChange?.(e.selected as number[]),
        onItemPress: (e) => onItemPress?.(e.index as number),
      }}
      autoSize={autoSizeFor(style)}
      estimatedHeight={props.height ?? BUTTON_HEIGHTS[props.size ?? 's']}
      style={style}
      testID={testID}
    />
  );
});
