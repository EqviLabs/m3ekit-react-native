import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import { resolveIcon, useSplitOverrides, type M3EIcon, type M3EOverrideProps, type M3EViewProps } from '../shared';

export interface SwitchProps extends M3EViewProps, Pick<M3EOverrideProps, 'containerColor' | 'contentColor' | 'checkedContainerColor' | 'checkedContentColor'> {
  checked: boolean;
  onCheckedChange?: (checked: boolean) => void;
  /** Show the M3 default thumb icons (check when on, close when off). */
  icons?: boolean;
  checkedIcon?: M3EIcon;
  uncheckedIcon?: M3EIcon;
  disabled?: boolean;
  haptics?: boolean;
  accessibilityLabel?: string;
}

/** M3 switch: the thumb grows when on (and while pressed) and can carry icons. */
export const Switch = memo(function Switch(props: SwitchProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onCheckedChange, style, testID, checkedIcon, uncheckedIcon, ...native } = rest;
  return (
    <M3ENativeView
      component="SwitchView"
      props={{ ...native, overrides, checkedIcon: resolveIcon(checkedIcon), uncheckedIcon: resolveIcon(uncheckedIcon) }}
      events={{ onCheckedChange: (e) => onCheckedChange?.(e.checked as boolean) }}
      autoSize="both"
      estimatedHeight={48}
      style={style}
      testID={testID}
    />
  );
});
