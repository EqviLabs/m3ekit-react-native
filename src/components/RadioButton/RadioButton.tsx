import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import { useSplitOverrides, type M3EOverrideProps, type M3EViewProps } from '../shared';

export interface RadioButtonProps extends M3EViewProps, Pick<M3EOverrideProps, 'checkedContainerColor' | 'borderColor'> {
  selected: boolean;
  onPress?: () => void;
  disabled?: boolean;
  haptics?: boolean;
  accessibilityLabel?: string;
}

/** M3 radio button. Group several and select one in `onPress`. */
export const RadioButton = memo(function RadioButton(props: RadioButtonProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onPress, style, testID, ...native } = rest;
  return (
    <M3ENativeView
      component="RadioButtonView"
      props={{ ...native, overrides }}
      events={{ onM3EPress: () => onPress?.() }}
      autoSize="both"
      estimatedHeight={48}
      style={style}
      testID={testID}
    />
  );
});
