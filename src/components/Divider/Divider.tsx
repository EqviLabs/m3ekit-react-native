import { memo } from 'react';
import { View, type StyleProp, type ViewStyle } from 'react-native';

import { useM3ETheme } from '../../theme/M3EProvider';

export interface DividerProps {
  vertical?: boolean;
  /** Leading inset in dp (e.g. 16, or 56 to align with list text). */
  inset?: number;
  style?: StyleProp<ViewStyle>;
}

/** M3 divider: 1dp, outlineVariant. */
export const Divider = memo(function Divider({ vertical, inset = 0, style }: DividerProps) {
  const { colors } = useM3ETheme();
  return (
    <View
      accessibilityElementsHidden
      importantForAccessibility="no"
      style={[
        vertical
          ? { width: 1, alignSelf: 'stretch', marginTop: inset, backgroundColor: colors.outlineVariant }
          : { height: 1, alignSelf: 'stretch', marginLeft: inset, backgroundColor: colors.outlineVariant },
        style,
      ]}
    />
  );
});
