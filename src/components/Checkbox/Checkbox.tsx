import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import { useSplitOverrides, type M3EOverrideProps, type M3EViewProps } from '../shared';

export interface CheckboxProps extends M3EViewProps, Pick<M3EOverrideProps, 'checkedContainerColor' | 'checkedContentColor' | 'borderColor' | 'cornerRadius'> {
  checked: boolean;
  /** Shows the dash of a partially selected parent checkbox (overrides `checked`). */
  indeterminate?: boolean;
  /** Called with `!checked` (an indeterminate box becomes checked). */
  onCheckedChange?: (checked: boolean) => void;
  error?: boolean;
  disabled?: boolean;
  haptics?: boolean;
  accessibilityLabel?: string;
}

/** M3 checkbox, including the indeterminate state. */
export const Checkbox = memo(function Checkbox(props: CheckboxProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onCheckedChange, style, testID, checked, indeterminate, ...native } = rest;
  const state = indeterminate ? 'indeterminate' : checked ? 'checked' : 'unchecked';
  return (
    <M3ENativeView
      component="CheckboxView"
      props={{ ...native, overrides, state }}
      events={{ onM3EPress: () => onCheckedChange?.(indeterminate ? true : !checked) }}
      autoSize="both"
      estimatedHeight={48}
      style={style}
      testID={testID}
    />
  );
});
