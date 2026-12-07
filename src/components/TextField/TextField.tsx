import { type ComponentRef, forwardRef, useEffect, useImperativeHandle, useRef, useState } from 'react';
import {
  Animated,
  Pressable,
  Text,
  TextInput,
  View,
  type StyleProp,
  type TextInputProps,
  type ViewStyle,
} from 'react-native';

import { useM3ETheme } from '../../theme/M3EProvider';
import { Icon } from '../Icon/Icon';
import { IconButton } from '../IconButton/IconButton';
import { useColorResolver, type M3EColor, type M3EIcon } from '../shared';
import { springConfig, textStyle } from '../styles';

export interface TextFieldProps extends Omit<TextInputProps, 'style' | 'placeholderTextColor'> {
  label: string;
  /** `filled` (default) or `outlined`. */
  variant?: 'filled' | 'outlined';
  supportingText?: string;
  /** Error message: shows the error style and replaces the supporting text. */
  error?: string;
  leadingIcon?: M3EIcon;
  trailingIcon?: M3EIcon;
  onTrailingIconPress?: () => void;
  /** Accessibility label for the trailing icon button. */
  trailingIconLabel?: string;
  /** Shows a `count/maxLength` counter. */
  showCounter?: boolean;
  disabled?: boolean;
  containerColor?: M3EColor;
  /** Accent color (cursor, focused outline and label). Default `primary`. */
  accentColor?: M3EColor;
  style?: StyleProp<ViewStyle>;
}

/** `ref.current.focus()` / `.blur()` / `.clear()` / `.isFocused()`. */
export interface TextFieldHandle {
  focus: () => void;
  blur: () => void;
  clear: () => void;
  isFocused: () => boolean;
}

/** M3 text field with a floating label, supporting / error text, icons and a counter. */
export const TextField = forwardRef<TextFieldHandle, TextFieldProps>(function TextField(
  {
    label,
    variant = 'filled',
    supportingText,
    error,
    leadingIcon,
    trailingIcon,
    onTrailingIconPress,
    trailingIconLabel,
    showCounter,
    disabled,
    containerColor,
    accentColor,
    style,
    value,
    defaultValue,
    onFocus,
    onBlur,
    onChangeText,
    maxLength,
    ...input
  },
  ref
) {
  const theme = useM3ETheme();
  const { colors, shapes } = theme;
  const resolve = useColorResolver();
  const inputRef = useRef<ComponentRef<typeof TextInput>>(null);
  const [focused, setFocused] = useState(false);
  const [text, setText] = useState(value ?? defaultValue ?? '');
  const current = value ?? text;
  const floated = focused || current.length > 0;
  const [anim] = useState(() => new Animated.Value(floated ? 1 : 0));

  useImperativeHandle(ref, () => ({
    focus: () => inputRef.current?.focus(),
    blur: () => inputRef.current?.blur(),
    clear: () => {
      inputRef.current?.clear();
      setText('');
      onChangeText?.('');
    },
    isFocused: () => inputRef.current?.isFocused() ?? false,
  }));

  useEffect(() => {
    Animated.spring(anim, { ...springConfig(theme.motion.fastEffects), toValue: floated ? 1 : 0, useNativeDriver: false }).start();
  }, [anim, floated, theme.motion.fastEffects]);

  const filled = variant === 'filled';
  const accent = error ? colors.error : (resolve(accentColor) ?? colors.primary);
  const labelColor = error ? colors.error : focused ? accent : colors.onSurfaceVariant;
  const bg = resolve(containerColor) ?? (filled ? colors.surfaceContainerHighest : colors.surface);
  const body = textStyle(theme, 'bodyLarge');
  const small = textStyle(theme, 'bodySmall');
  const labelTop = anim.interpolate({ inputRange: [0, 1], outputRange: [16, filled ? 8 : -8] });
  const labelSize = anim.interpolate({ inputRange: [0, 1], outputRange: [body.fontSize!, small.fontSize!] });
  const message = error ?? supportingText;

  return (
    <View style={[{ opacity: disabled ? 0.38 : 1 }, style]}>
      <Pressable
        onPress={() => inputRef.current?.focus()}
        disabled={disabled}
        accessible={false}
        style={{
          flexDirection: 'row',
          alignItems: 'center',
          minHeight: 56,
          paddingHorizontal: leadingIcon ? 12 : 16,
          gap: 12,
          backgroundColor: bg,
          borderTopLeftRadius: shapes.extraSmall,
          borderTopRightRadius: shapes.extraSmall,
          borderBottomLeftRadius: filled ? 0 : shapes.extraSmall,
          borderBottomRightRadius: filled ? 0 : shapes.extraSmall,
          ...(filled
            ? { borderBottomWidth: focused ? 2 : 1, borderBottomColor: focused || error ? accent : colors.onSurfaceVariant }
            : { borderWidth: focused ? 2 : 1, borderColor: focused || error ? accent : colors.outline }),
        }}>
        {leadingIcon != null && <Icon icon={leadingIcon} color={colors.onSurfaceVariant} />}
        <View style={{ flex: 1, alignSelf: 'stretch', justifyContent: 'center' }}>
          <Animated.Text
            numberOfLines={1}
            style={[
              body,
              {
                position: 'absolute',
                top: labelTop,
                fontSize: labelSize,
                lineHeight: undefined,
                color: labelColor,
                ...(filled ? null : { backgroundColor: bg, paddingHorizontal: 4, marginLeft: -4 }),
              },
            ]}>
            {label}
          </Animated.Text>
          <TextInput
            ref={inputRef}
            {...input}
            value={value}
            defaultValue={defaultValue}
            maxLength={maxLength}
            editable={!disabled && input.editable !== false}
            accessibilityLabel={label}
            accessibilityHint={message}
            onFocus={(e) => {
              setFocused(true);
              onFocus?.(e);
            }}
            onBlur={(e) => {
              setFocused(false);
              onBlur?.(e);
            }}
            onChangeText={(t) => {
              setText(t);
              onChangeText?.(t);
            }}
            placeholder={floated ? input.placeholder : undefined}
            placeholderTextColor={colors.onSurfaceVariant}
            selectionColor={accent}
            cursorColor={accent}
            style={[body, { color: colors.onSurface, paddingTop: filled ? 20 : 12, paddingBottom: filled ? 6 : 12, paddingHorizontal: 0 }]}
          />
        </View>
        {error && trailingIcon == null ? <Icon icon="error" color={colors.error} /> : null}
        {trailingIcon != null &&
          (onTrailingIconPress ? (
            <IconButton icon={trailingIcon} onPress={onTrailingIconPress} accessibilityLabel={trailingIconLabel} contentColor={error ? 'error' : 'onSurfaceVariant'} />
          ) : (
            <Icon icon={trailingIcon} color={error ? colors.error : colors.onSurfaceVariant} />
          ))}
      </Pressable>
      {(message || (showCounter && maxLength)) && (
        <View style={{ flexDirection: 'row', paddingHorizontal: 16, paddingTop: 4, gap: 16 }}>
          <Text style={[small, { flex: 1, color: error ? colors.error : colors.onSurfaceVariant }]} accessibilityLiveRegion={error ? 'polite' : 'none'}>
            {message}
          </Text>
          {showCounter && maxLength ? (
            <Text style={[small, { color: colors.onSurfaceVariant }]}>
              {current.length}/{maxLength}
            </Text>
          ) : null}
        </View>
      )}
    </View>
  );
});
