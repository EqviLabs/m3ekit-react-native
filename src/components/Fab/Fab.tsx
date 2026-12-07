import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import {
  autoSizeFor,
  resolveIcon,
  useSplitOverrides,
  type M3EIcon,
  type M3EOverrideProps,
  type M3EViewProps,
} from '../shared';

export type FabColor = 'primaryContainer' | 'secondaryContainer' | 'tertiaryContainer' | 'primary' | 'secondary' | 'tertiary' | 'surface';

export interface FabProps extends M3EViewProps, M3EOverrideProps {
  icon: M3EIcon;
  /** FAB size: 56 / 80 / 96 dp. Default `'baseline'`. Any size via `height`. */
  size?: 'baseline' | 'medium' | 'large';
  /** Preset palette. For any color use `containerColor` / `contentColor`. */
  color?: FabColor;
  /** Lower elevation (e.g. when placed in a bottom app bar). */
  lowered?: boolean;
  haptics?: boolean;
  accessibilityLabel?: string;
  onPress?: () => void;
}

export interface ExtendedFabProps extends FabProps {
  label: string;
  /** Collapse to an icon-only FAB with a spring (e.g. while scrolling). Default true. */
  expanded?: boolean;
}

const FAB_SIZES = { baseline: 56, medium: 80, large: 96 };

function NativeFab(props: FabProps & { label?: string; expanded?: boolean }) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onPress, style, testID, icon, ...native } = rest;
  return (
    <M3ENativeView
      component="FabView"
      props={{ ...native, icon: resolveIcon(icon), overrides }}
      events={{ onM3EPress: () => onPress?.() }}
      autoSize={autoSizeFor(style)}
      // + 16 for the shadow padding around the FAB.
      estimatedHeight={(props.height ?? FAB_SIZES[props.size ?? 'baseline']) + 16}
      style={style}
      testID={testID}
    />
  );
}

/** Floating action button (M3E sizes: baseline 56, medium 80, large 96). */
export const Fab = memo(function Fab(props: FabProps) {
  return <NativeFab {...props} />;
});

/** Extended FAB with a label that springs in/out via `expanded`. */
export const ExtendedFab = memo(function ExtendedFab(props: ExtendedFabProps) {
  return <NativeFab {...props} />;
});
