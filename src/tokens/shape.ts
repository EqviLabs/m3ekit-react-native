/** M3 Expressive corner-radius scale (dp). `full` means half of the component's height. */
export const cornerRadius = {
  none: 0,
  extraSmall: 4,
  small: 8,
  medium: 12,
  large: 16,
  largeIncreased: 20,
  extraLarge: 28,
  extraLargeIncreased: 32,
  extraExtraLarge: 48,
  full: 9999,
} as const;

export type CornerRadiusToken = keyof typeof cornerRadius;
export type ShapeScale = Record<CornerRadiusToken, number>;

/** The 35 Material 3 Expressive shapes (rendered natively; see `<MaterialShape />`). */
export const materialShapeNames = [
  'circle',
  'square',
  'slanted',
  'arch',
  'fan',
  'arrow',
  'semiCircle',
  'oval',
  'pill',
  'triangle',
  'diamond',
  'clamShell',
  'pentagon',
  'gem',
  'sunny',
  'verySunny',
  'cookie4Sided',
  'cookie6Sided',
  'cookie7Sided',
  'cookie9Sided',
  'cookie12Sided',
  'ghostish',
  'clover4Leaf',
  'clover8Leaf',
  'burst',
  'softBurst',
  'boom',
  'softBoom',
  'flower',
  'puffy',
  'puffyDiamond',
  'pixelCircle',
  'pixelTriangle',
  'bun',
  'heart',
] as const;

export type MaterialShapeName = (typeof materialShapeNames)[number];
