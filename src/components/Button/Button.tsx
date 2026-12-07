import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import {
  autoSizeFor,
  BUTTON_HEIGHTS,
  resolveIcon,
  useSplitOverrides,
  type M3EIcon,
  type M3EOverrideProps,
  type M3EViewProps,
} from '../shared';

export type ButtonSize = 'xs' | 's' | 'm' | 'l' | 'xl';
export type ButtonVariant = 'filled' | 'tonal' | 'elevated' | 'outlined' | 'text';

export interface ButtonProps extends M3EViewProps, M3EOverrideProps {
  label: string;
  /** Leading icon: a Material Symbols name (`"add"`), an SF Symbol (`"heart.fill"`) or an image. */
  icon?: M3EIcon;
  trailingIcon?: M3EIcon;
  /** M3E sizes: 32 / 40 / 56 / 96 / 136 dp. Default `'s'`. Fine-tune with `height`, `paddingHorizontal`, ... */
  size?: ButtonSize;
  variant?: ButtonVariant;
  /** Resting shape. Both morph to a tighter corner while pressed. Default `'round'`. */
  shape?: 'round' | 'square';
  disabled?: boolean;
  /** Light haptic on press. Default true. */
  haptics?: boolean;
  /** Screen reader label. Defaults to `label`. */
  accessibilityLabel?: string;
  onPress?: () => void;
}

export interface ToggleButtonProps extends ButtonProps {
  checked: boolean;
  onCheckedChange?: (checked: boolean) => void;
}

function NativeButton(props: ButtonProps & Partial<ToggleButtonProps> & { toggleable?: boolean }) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onPress, onCheckedChange, style, testID, icon, trailingIcon, ...native } = rest;
  return (
    <M3ENativeView
      component="ButtonView"
      props={{ ...native, icon: resolveIcon(icon), trailingIcon: resolveIcon(trailingIcon), overrides }}
      events={{
        onM3EPress: () => onPress?.(),
        onCheckedChange: (e) => onCheckedChange?.(e.checked as boolean),
      }}
      autoSize={autoSizeFor(style)}
      estimatedHeight={props.height ?? BUTTON_HEIGHTS[props.size ?? 's']}
      style={style}
      testID={testID}
    />
  );
}

/** M3 Expressive button: 5 sizes, 5 variants, round/square shapes that morph on press. */
export const Button = memo(function Button(props: ButtonProps) {
  return <NativeButton {...props} />;
});

/** M3 Expressive toggle button: shape morphs round ↔ square and colors swap when checked. */
export const ToggleButton = memo(function ToggleButton(props: ToggleButtonProps) {
  return <NativeButton {...props} toggleable />;
});
