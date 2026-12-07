// Codegen spec for the view that clips its children to an M3E shape.
import { codegenNativeComponent, type CodegenTypes, type HostComponent, type ViewProps } from 'react-native';

export interface NativeProps extends ViewProps {
  /** MaterialShapes name, e.g. `"cookie9Sided"`. Changing it morphs with a spring. */
  shape: string;
  /** Degrees. */
  shapeRotation?: CodegenTypes.WithDefault<CodegenTypes.Double, 0>;
}

export default codegenNativeComponent<NativeProps>('M3EShapeClipView') as HostComponent<NativeProps>;
