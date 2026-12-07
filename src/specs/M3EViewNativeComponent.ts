// Codegen spec for the single native view that hosts every M3E component.
import type * as React from 'react';
import {
  codegenNativeCommands,
  codegenNativeComponent,
  type CodegenTypes,
  type HostComponent,
  type ViewProps,
} from 'react-native';

type M3EEvent = Readonly<{
  name: string;
  /** JSON-encoded event payload. */
  payload: string;
}>;

type M3ESizeEvent = Readonly<{
  /** Content width in dp, or -1 when the width is not auto-sized. */
  width: CodegenTypes.Double;
  height: CodegenTypes.Double;
}>;

export interface NativeProps extends ViewProps {
  /** Which native component to host, e.g. `"ButtonView"`. */
  component: string;
  /** JSON-encoded component props. */
  props: string;
  /** JSON-encoded theme from `<M3EProvider>`, or `""` for the baseline theme. */
  theme: string;
  /**
   * A continuously driven value (progress, slider value, app bar collapse, shape rotation). Kept out
   * of `props` so React Native Animated can update it without re-rendering.
   * -1000000 = not driven.
   */
  value?: CodegenTypes.WithDefault<CodegenTypes.Double, -1000000>;
  onM3EEvent?: CodegenTypes.DirectEventHandler<M3EEvent>;
  onM3ESize?: CodegenTypes.DirectEventHandler<M3ESizeEvent>;
}

type ComponentType = HostComponent<NativeProps>;

interface NativeCommands {
  /** Imperative command, e.g. `dispatch(ref, 'open', '[]')`. */
  dispatch: (viewRef: React.ElementRef<ComponentType>, name: string, args: string) => void;
}

export const Commands: NativeCommands = codegenNativeCommands<NativeCommands>({ supportedCommands: ['dispatch'] });

export default codegenNativeComponent<NativeProps>('M3EView') as ComponentType;
