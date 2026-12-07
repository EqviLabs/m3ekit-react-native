import { isValidElement, memo, type ReactNode } from 'react';
import { Pressable, Text, View, type StyleProp, type ViewStyle } from 'react-native';

import { useM3ETheme } from '../../theme/M3EProvider';
import { Icon } from '../Icon/Icon';
import { useColorResolver, type M3EColor, type M3EIcon } from '../shared';
import { textStyle, withAlpha } from '../styles';

export interface ListItemProps {
  headline: string;
  supportingText?: string;
  overline?: string;
  /** Max lines of supporting text. Default 1 (2 makes it a three-line item). */
  supportingLines?: number;
  /** An icon (name / image) or any element (avatar, checkbox, image). */
  leading?: M3EIcon | ReactNode;
  /** An icon, any element (switch, checkbox, ...) or use `trailingText`. */
  trailing?: M3EIcon | ReactNode;
  trailingText?: string;
  onPress?: () => void;
  onLongPress?: () => void;
  disabled?: boolean;
  /** Highlighted (e.g. the current destination). */
  selected?: boolean;
  containerColor?: M3EColor;
  style?: StyleProp<ViewStyle>;
  accessibilityLabel?: string;
  testID?: string;
}

function slot(content: ListItemProps['leading'], color: string) {
  if (content == null || content === false) return null;
  if (isValidElement(content)) return content;
  return <Icon icon={content as M3EIcon} size={24} color={color} />;
}

/** M3 list item (one, two or three lines). */
export const ListItem = memo(function ListItem({
  headline,
  supportingText,
  overline,
  supportingLines = 1,
  leading,
  trailing,
  trailingText,
  onPress,
  onLongPress,
  disabled,
  selected,
  containerColor,
  style,
  accessibilityLabel,
  testID,
}: ListItemProps) {
  const theme = useM3ETheme();
  const { colors } = theme;
  const resolve = useColorResolver();
  const lines = 1 + (supportingText ? supportingLines : 0) + (overline ? 1 : 0);
  const minHeight = lines >= 3 ? 88 : lines === 2 ? 72 : 56;
  const bg = selected ? colors.secondaryContainer : (resolve(containerColor) ?? 'transparent');
  const content = (pressed: boolean) => (
    <View
      style={[
        {
          flexDirection: 'row',
          alignItems: lines >= 3 ? 'flex-start' : 'center',
          gap: 16,
          paddingHorizontal: 16,
          paddingVertical: lines >= 3 ? 12 : 8,
          minHeight,
          backgroundColor: pressed ? withAlpha(colors.onSurface, 0.1) : bg,
          opacity: disabled ? 0.38 : 1,
        },
        style,
      ]}>
      {slot(leading, colors.onSurfaceVariant)}
      <View style={{ flex: 1 }}>
        {overline ? <Text style={[textStyle(theme, 'labelSmall'), { color: colors.onSurfaceVariant }]}>{overline}</Text> : null}
        <Text style={[textStyle(theme, 'bodyLarge'), { color: selected ? colors.onSecondaryContainer : colors.onSurface }]}>{headline}</Text>
        {supportingText ? (
          <Text numberOfLines={supportingLines} style={[textStyle(theme, 'bodyMedium'), { color: colors.onSurfaceVariant }]}>
            {supportingText}
          </Text>
        ) : null}
      </View>
      {trailingText ? <Text style={[textStyle(theme, 'labelSmall'), { color: colors.onSurfaceVariant }]}>{trailingText}</Text> : null}
      {slot(trailing, colors.onSurfaceVariant)}
    </View>
  );
  if (!onPress && !onLongPress) return <View testID={testID} accessibilityLabel={accessibilityLabel}>{content(false)}</View>;
  return (
    <Pressable
      onPress={onPress}
      onLongPress={onLongPress}
      disabled={disabled}
      accessibilityRole="button"
      accessibilityLabel={accessibilityLabel ?? [overline, headline, supportingText].filter(Boolean).join(', ')}
      accessibilityState={{ disabled: !!disabled, selected: !!selected }}
      testID={testID}>
      {({ pressed }) => content(pressed)}
    </Pressable>
  );
});
