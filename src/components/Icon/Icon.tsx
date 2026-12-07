import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import { resolveIcon, useColorResolver, type M3EColor, type M3EIcon, type M3EViewProps } from '../shared';

export interface IconProps extends M3EViewProps {
  /** Material Symbols name (`"favorite"`), SF Symbol on iOS (`"heart.fill"`) or an image. */
  icon: M3EIcon;
  /** Size in dp. Default 24. */
  size?: number;
  /** Color or theme role. Default `onSurfaceVariant`. */
  color?: M3EColor;
  /** Screen reader label. Without one the icon is decorative and hidden from screen readers. */
  accessibilityLabel?: string;
}

/** A Material icon, rendered natively (SF Symbols on iOS, Material Icons on Android). */
export const Icon = memo(function Icon({ icon, size = 24, color, style, testID, accessibilityLabel }: IconProps) {
  const resolve = useColorResolver();
  return (
    <M3ENativeView
      component="IconView"
      props={{ icon: resolveIcon(icon), size, color: resolve(color ?? 'onSurfaceVariant'), accessibilityLabel }}
      style={[{ width: size, height: size }, style]}
      testID={testID}
    />
  );
});
