import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import { resolveIcon, useSplitOverrides, type M3EIcon, type M3EOverrideProps, type M3EViewProps } from '../shared';

export interface ChipProps extends M3EViewProps, M3EOverrideProps {
  label: string;
  /**
   * `assist` (smart action), `filter` (toggles; shows a check when selected), `input` (user input,
   * removable) or `suggestion`. Default `assist`.
   */
  kind?: 'assist' | 'filter' | 'input' | 'suggestion';
  icon?: M3EIcon;
  trailingIcon?: M3EIcon;
  /** Filter / input chips: selected style. */
  selected?: boolean;
  /** Elevated instead of outlined. */
  elevated?: boolean;
  onPress?: () => void;
  /** Input chips: shows a remove button. */
  onRemove?: () => void;
  disabled?: boolean;
  haptics?: boolean;
}

/** M3 chip: assist, filter, input or suggestion. */
export const Chip = memo(function Chip(props: ChipProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onPress, onRemove, style, testID, icon, trailingIcon, ...native } = rest;
  return (
    <M3ENativeView
      component="ChipView"
      props={{ ...native, overrides, icon: resolveIcon(icon), trailingIcon: resolveIcon(trailingIcon), removable: onRemove != null }}
      events={{ onM3EPress: () => onPress?.(), onRemove: () => onRemove?.() }}
      autoSize="both"
      estimatedHeight={48}
      style={style}
      testID={testID}
    />
  );
});
