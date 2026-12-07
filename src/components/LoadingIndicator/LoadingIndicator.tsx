import { memo } from 'react';

import { M3ENativeView, type DrivenValue } from '../../native/M3ENativeView';
import type { MaterialShapeName } from '../../tokens/shape';
import { useColorResolver, type M3EColor, type M3EViewProps } from '../shared';

export interface LoadingIndicatorProps extends M3EViewProps {
  /**
   * 0–1 for a determinate indicator. Omit for the indeterminate morphing loader. Accepts an
   * `Animated.Value` (native driver) to animate without re-rendering.
   */
  progress?: DrivenValue;
  /** Draw the indicator inside a filled circular container. */
  contained?: boolean;
  /** Indicator color (color or theme role). Default `primary` / `onPrimaryContainer` when contained. */
  color?: M3EColor;
  /** Container color when `contained`. Default `primaryContainer`. */
  containerColor?: M3EColor;
  /** Shapes to morph through (at least 2). Defaults to the M3E sequence. */
  shapes?: MaterialShapeName[];
  /** Container size in dp. Default 48. */
  size?: number;
  /** Follow iOS "Reduce Motion". Default true. */
  respectReduceMotion?: boolean;
  /** Screen reader label. Default "Loading". */
  accessibilityLabel?: string;
}

/** M3 Expressive loading indicator: a shape that morphs through the M3E shape library while rotating. */
export const LoadingIndicator = memo(function LoadingIndicator({
  size = 48,
  style,
  testID,
  progress,
  color,
  containerColor,
  ...rest
}: LoadingIndicatorProps) {
  const resolve = useColorResolver();
  return (
    <M3ENativeView
      component="LoadingIndicatorView"
      props={{ ...rest, color: resolve(color), containerColor: resolve(containerColor) }}
      value={progress ?? -1}
      style={[{ width: size, height: size }, style]}
      testID={testID}
    />
  );
});

/** Convenience: `<LoadingIndicator contained />`. */
export const ContainedLoadingIndicator = memo(function ContainedLoadingIndicator(props: Omit<LoadingIndicatorProps, 'contained'>) {
  return <LoadingIndicator {...props} contained />;
});
