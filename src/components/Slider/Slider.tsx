import { memo } from 'react';

import { M3ENativeView, type DrivenValue } from '../../native/M3ENativeView';
import { resolveIcon, useSplitOverrides, type M3EIcon, type M3EOverrideProps, type M3EViewProps } from '../shared';

/** M3E slider sizes: track heights 16 / 24 / 40 / 56 / 96 dp. */
export type SliderSize = 'extraSmall' | 'small' | 'medium' | 'large' | 'extraLarge';

const HANDLE_HEIGHTS: Record<SliderSize, number> = { extraSmall: 44, small: 44, medium: 52, large: 68, extraLarge: 108 };

interface BaseSliderProps extends M3EViewProps, Pick<M3EOverrideProps, 'containerColor' | 'checkedContainerColor' | 'cornerRadius' | 'height'> {
  min?: number;
  max?: number;
  /** Snap to multiples of `step` and show stop indicators. Omit for a continuous slider. */
  step?: number;
  size?: SliderSize;
  disabled?: boolean;
  /** Haptic tick per step (stepped sliders). Default true. */
  haptics?: boolean;
  accessibilityLabel?: string;
}

export interface SliderProps extends BaseSliderProps {
  /** Current value. May be an `Animated.Value` to move the handle natively (display only). */
  value: DrivenValue;
  onValueChange?: (value: number) => void;
  onSlidingStart?: (value: number) => void;
  onSlidingComplete?: (value: number) => void;
  /** The active track grows from the middle (0 of a -x…+x range). */
  centered?: boolean;
  /** Icon inside the active track (medium size and up). */
  icon?: M3EIcon;
  /** Show a value bubble while dragging. */
  showValueLabel?: boolean;
  /** Decimals in the value bubble. Default 0. */
  valueLabelDecimals?: number;
  /** Text after the value in the bubble, e.g. `"%"`. */
  valueLabelSuffix?: string;
}

/** M3 Expressive slider: bar handle, gaps around it, XS…XL track sizes. */
export const Slider = memo(function Slider(props: SliderProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onValueChange, onSlidingStart, onSlidingComplete, style, testID, icon, value, step, ...native } = rest;
  const size = props.size ?? 'extraSmall';
  return (
    <M3ENativeView
      component="SliderView"
      props={{ ...native, overrides, icon: resolveIcon(icon), step: step ?? 0, value: typeof value === 'number' ? value : 0 }}
      value={typeof value === 'number' ? undefined : value}
      events={{
        onValueChange: (e) => onValueChange?.(e.value as number),
        onSlidingStart: (e) => onSlidingStart?.(e.value as number),
        onSlidingComplete: (e) => onSlidingComplete?.(e.value as number),
      }}
      autoSize="vertical"
      estimatedHeight={HANDLE_HEIGHTS[size]}
      style={[{ alignSelf: 'stretch' }, style]}
      testID={testID}
    />
  );
});

export interface RangeSliderProps extends BaseSliderProps {
  lowerValue: number;
  upperValue: number;
  onValueChange?: (lower: number, upper: number) => void;
  onSlidingStart?: (lower: number, upper: number) => void;
  onSlidingComplete?: (lower: number, upper: number) => void;
}

/** M3 Expressive range slider: two handles. */
export const RangeSlider = memo(function RangeSlider(props: RangeSliderProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onValueChange, onSlidingStart, onSlidingComplete, style, testID, step, ...native } = rest;
  const size = props.size ?? 'extraSmall';
  return (
    <M3ENativeView
      component="SliderView"
      props={{ ...native, overrides, range: true, step: step ?? 0 }}
      events={{
        onRangeChange: (e) => onValueChange?.(e.lower as number, e.upper as number),
        onSlidingStart: (e) => onSlidingStart?.(e.lower as number, e.upper as number),
        onSlidingComplete: (e) => onSlidingComplete?.(e.lower as number, e.upper as number),
      }}
      autoSize="vertical"
      estimatedHeight={HANDLE_HEIGHTS[size]}
      style={[{ alignSelf: 'stretch' }, style]}
      testID={testID}
    />
  );
});
