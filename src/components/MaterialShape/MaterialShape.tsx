import { memo, type ReactNode } from 'react';

import { M3ENativeView, type DrivenValue } from '../../native/M3ENativeView';
import M3EShapeClipView from '../../specs/M3EShapeClipViewNativeComponent';
import type { MaterialShapeName } from '../../tokens/shape';
import { useColorResolver, type M3EColor, type M3EViewProps } from '../shared';

export interface MaterialShapeProps extends M3EViewProps {
  /** One of the 35 M3E shapes. Changing it morphs with a spring. */
  shape: MaterialShapeName;
  /** Fill color (color or theme role). With children it is the background behind them. */
  color?: M3EColor;
  /** Size in dp (square). Default 48. */
  size?: number;
  /** Degrees. Accepts an `Animated.Value` (native driver) to rotate without re-rendering (no children). */
  rotation?: DrivenValue;
  /** Seconds per full turn; 0 disables spinning (no children). */
  spinDuration?: number;
  motion?: 'defaultSpatial' | 'fastSpatial' | 'slowSpatial';
  /**
   * Content clipped to the shape, e.g. an `<Image>` for a shaped avatar. Fill the shape with it
   * (`style={{ width: '100%', height: '100%' }}`).
   */
  children?: ReactNode;
  accessibilityLabel?: string;
}

/**
 * Renders an M3 Expressive shape natively and morphs between shapes. With children, clips them to
 * the shape instead (shaped avatars, image masks).
 */
export const MaterialShape = memo(function MaterialShape({
  size = 48,
  color,
  style,
  testID,
  rotation,
  children,
  accessibilityLabel,
  ...rest
}: MaterialShapeProps) {
  const resolve = useColorResolver();
  if (children != null) {
    return (
      <M3EShapeClipView
        shape={rest.shape}
        shapeRotation={typeof rotation === 'number' ? rotation : 0}
        accessibilityLabel={accessibilityLabel}
        testID={testID}
        style={[{ width: size, height: size, backgroundColor: resolve(color) }, style]}>
        {children}
      </M3EShapeClipView>
    );
  }
  return (
    <M3ENativeView
      component="MaterialShapeView"
      props={{ ...rest, color: resolve(color), accessibilityLabel }}
      value={rotation ?? 0}
      style={[{ width: size, height: size }, style]}
      testID={testID}
    />
  );
});
