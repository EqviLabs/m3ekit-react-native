import { memo } from 'react';

import { M3ENativeView, type DrivenValue } from '../../native/M3ENativeView';
import { useColorResolver, type M3EColor, type M3EViewProps } from '../shared';

interface BaseProgressProps extends M3EViewProps {
  /** 0–1. Omit for indeterminate. Accepts an `Animated.Value` (native driver) to animate without re-rendering. */
  progress?: DrivenValue;
  color?: M3EColor;
  /** Default `secondaryContainer`. */
  trackColor?: M3EColor;
  /** Wave amplitude 0–1. Default: M3 behaviour (flat near 0% and 100%). */
  amplitude?: number;
  /** Wavelength in dp. */
  wavelength?: number;
  /** Wave speed in dp/s. Default = one wavelength per second. 0 stops the wave. */
  waveSpeed?: number;
  thickness?: number;
  trackThickness?: number;
  /** Gap between indicator and track (dp). Default 4. */
  gapSize?: number;
  /** Render the flat (non-wavy) M3 indicator. */
  flat?: boolean;
}

export interface LinearWavyProgressProps extends BaseProgressProps {
  /** Show the stop dot at the end of the track (determinate). Default true. */
  showStopIndicator?: boolean;
}

export type CircularWavyProgressProps = BaseProgressProps & {
  /** Diameter in dp. Default 48. */
  size?: number;
};

function useProgressProps(p: BaseProgressProps) {
  const resolve = useColorResolver();
  return {
    color: resolve(p.color),
    trackColor: resolve(p.trackColor),
    amplitude: p.amplitude ?? -1,
    wavelength: p.wavelength ?? 0,
    waveSpeed: p.waveSpeed ?? -1,
    thickness: p.thickness ?? 4,
    trackThickness: p.trackThickness ?? 4,
    gapSize: p.gapSize ?? 4,
    flat: p.flat ?? false,
  };
}

/** M3 Expressive linear progress indicator with a travelling wave. Stretches to its container width. */
export const LinearWavyProgressIndicator = memo(function LinearWavyProgressIndicator(props: LinearWavyProgressProps) {
  const native = useProgressProps(props);
  return (
    <M3ENativeView
      component="WavyProgressView"
      props={{ ...native, variant: 'linear', showStopIndicator: props.showStopIndicator ?? true }}
      value={props.progress ?? -1}
      style={[{ height: props.flat ? 4 : 10, alignSelf: 'stretch' }, props.style]}
      testID={props.testID}
    />
  );
});

/** M3 Expressive circular progress indicator with a wavy active arc. */
export const CircularWavyProgressIndicator = memo(function CircularWavyProgressIndicator({ size = 48, ...props }: CircularWavyProgressProps) {
  const native = useProgressProps(props);
  return (
    <M3ENativeView
      component="WavyProgressView"
      props={{ ...native, variant: 'circular' }}
      value={props.progress ?? -1}
      style={[{ width: size, height: size }, props.style]}
      testID={props.testID}
    />
  );
});
