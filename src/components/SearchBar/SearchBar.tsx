import { type ComponentRef, forwardRef, useImperativeHandle, useRef } from 'react';
import { TextInput, View, type StyleProp, type TextInputProps, type ViewStyle } from 'react-native';

import { useM3ETheme } from '../../theme/M3EProvider';
import { IconButton } from '../IconButton/IconButton';
import { useColorResolver, type M3EColor, type M3EIcon } from '../shared';
import { textStyle } from '../styles';

export interface SearchBarAction {
  icon: M3EIcon;
  label: string;
  onPress: () => void;
}

export interface SearchBarProps extends Omit<TextInputProps, 'style' | 'value' | 'onChangeText'> {
  value: string;
  onChangeText: (text: string) => void;
  /** Leading icon. Default `"search"`. Pass `onLeadingPress` to make it a button (e.g. back / menu). */
  leadingIcon?: M3EIcon;
  onLeadingPress?: () => void;
  leadingLabel?: string;
  /** Up to two trailing actions (e.g. voice search, avatar). */
  actions?: SearchBarAction[];
  containerColor?: M3EColor;
  style?: StyleProp<ViewStyle>;
}

export interface SearchBarHandle {
  focus: () => void;
  blur: () => void;
}

/** M3 search bar: a 56dp full-round field with a leading icon, clear button and trailing actions. */
export const SearchBar = forwardRef<SearchBarHandle, SearchBarProps>(function SearchBar(
  { value, onChangeText, leadingIcon = 'search', onLeadingPress, leadingLabel, actions = [], containerColor, style, placeholder = 'Search', ...input },
  ref
) {
  const theme = useM3ETheme();
  const { colors } = theme;
  const resolve = useColorResolver();
  const inputRef = useRef<ComponentRef<typeof TextInput>>(null);
  useImperativeHandle(ref, () => ({ focus: () => inputRef.current?.focus(), blur: () => inputRef.current?.blur() }));
  const iconColor = { contentColor: 'onSurfaceVariant' } as const;
  return (
    <View
      style={[
        { flexDirection: 'row', alignItems: 'center', height: 56, borderRadius: 28, paddingHorizontal: 4, gap: 4, backgroundColor: resolve(containerColor) ?? colors.surfaceContainerHigh },
        style,
      ]}>
      <IconButton
        icon={leadingIcon}
        onPress={onLeadingPress ?? (() => inputRef.current?.focus())}
        accessibilityLabel={leadingLabel ?? (onLeadingPress ? 'Back' : 'Search')}
        haptics={!!onLeadingPress}
        contentColor="onSurface"
      />
      <TextInput
        ref={inputRef}
        {...input}
        value={value}
        onChangeText={onChangeText}
        placeholder={placeholder}
        placeholderTextColor={colors.onSurfaceVariant}
        selectionColor={colors.primary}
        cursorColor={colors.primary}
        returnKeyType={input.returnKeyType ?? 'search'}
        accessibilityRole="search"
        style={[textStyle(theme, 'bodyLarge'), { flex: 1, color: colors.onSurface, paddingVertical: 0 }]}
      />
      {value.length > 0 && <IconButton icon="close" onPress={() => onChangeText('')} accessibilityLabel="Clear" {...iconColor} />}
      {actions.slice(0, 2).map((a) => (
        <IconButton key={a.label} icon={a.icon} onPress={a.onPress} accessibilityLabel={a.label} {...iconColor} />
      ))}
    </View>
  );
});
