import { forwardRef, useImperativeHandle, useRef, useState, type Ref } from 'react';
import { Animated, PixelRatio, type StyleProp, type ViewStyle } from 'react-native';

import M3EView, { Commands } from '../specs/M3EViewNativeComponent';
import { useM3ENativeTheme } from '../theme/M3EProvider';

export type AutoSize = 'both' | 'vertical' | 'horizontal' | 'none';

/** A number, or an `Animated.Value` / animated node to drive it natively without re-rendering. */
export type DrivenValue = number | Animated.Value | Animated.AnimatedInterpolation<number>;

type EventHandlers = Record<string, ((payload: Record<string, unknown>) => void) | undefined>;

/** Imperative handle shared by components that support commands. */
export interface M3ENativeHandle {
  /** Sends a command to the native view, e.g. `dispatch('open')`. */
  dispatch: (name: string, ...args: unknown[]) => void;
}

interface Props {
  /** Native component name, e.g. `"ButtonView"`. */
  component: string;
  /** Props for the native component (JSON-serializable; `undefined` fields are dropped). */
  props: Record<string, unknown>;
  /** Native event name → handler. */
  events?: EventHandlers;
  /** Axes sized by the native content. Default `'none'` (sized by `style`). */
  autoSize?: AutoSize;
  /** Expected content height before measuring, so the first frame already has the right height. */
  estimatedHeight?: number;
  /** Continuously driven value (progress, slider value, ...); animated values update natively. */
  value?: DrivenValue;
  style?: StyleProp<ViewStyle>;
  testID?: string;
}

type Size = { width?: number; height?: number };

const AnimatedM3EView = Animated.createAnimatedComponent(M3EView);

/**
 * Measured sizes by (component, props): a remounted view (lists, navigating back) gets its final
 * size on the first frame instead of after a native measuring round trip.
 */
const sizeCache = new Map<string, Size>();
const MAX_CACHE = 500;

function remember(key: string, size: Size) {
  if (sizeCache.size >= MAX_CACHE) sizeCache.delete(sizeCache.keys().next().value!);
  sizeCache.set(key, size);
}

function isAnimated(v: DrivenValue | undefined): v is Exclude<DrivenValue, number> {
  return typeof v === 'object' && v !== null;
}

/**
 * Renders one M3E native component through the shared `M3EView` Fabric component. Native code
 * measures auto-sized content and reports it back; the measured size becomes the view's style.
 * Until then the view is invisible, so it never flashes at the wrong size.
 */
export const M3ENativeView = forwardRef(function M3ENativeView(
  { component, props, events, autoSize = 'none', estimatedHeight, value, style, testID }: Props,
  ref: Ref<M3ENativeHandle>
) {
  const theme = useM3ENativeTheme();
  const json = JSON.stringify({ ...props, autoSize });
  // Font scale is part of the key: the same props measure differently at another text size.
  const cacheKey = autoSize === 'none' ? '' : `${component}|${PixelRatio.getFontScale()}|${theme.length}|${json}`;
  const [size, setSize] = useState<Size | undefined>(() => (cacheKey ? sizeCache.get(cacheKey) : undefined));
  const native = useRef<React.ElementRef<typeof M3EView>>(null);

  useImperativeHandle(ref, () => ({
    dispatch: (name, ...args) => {
      if (native.current) Commands.dispatch(native.current, name, JSON.stringify(args));
    },
  }));

  const measured: ViewStyle | undefined =
    autoSize === 'none'
      ? undefined
      : {
          width: autoSize === 'both' || autoSize === 'horizontal' ? size?.width : undefined,
          height:
            autoSize === 'both' || autoSize === 'vertical' ? (size?.height ?? estimatedHeight) : undefined,
          // Hidden until the first measurement so it never shows at a guessed size.
          opacity: size ? undefined : 0,
        };

  const common = {
    component,
    props: json,
    theme,
    testID,
    style: [measured, style],
    onM3EEvent: (e: { nativeEvent: { name: string; payload: string } }) => {
      const handler = events?.[e.nativeEvent.name];
      if (!handler) return;
      let payload: Record<string, unknown> = {};
      try {
        if (e.nativeEvent.payload) payload = JSON.parse(e.nativeEvent.payload);
      } catch {
        // Malformed payload from native: deliver an empty one rather than throwing inside the event.
      }
      handler(payload);
    },
    onM3ESize: (e: { nativeEvent: { width: number; height: number } }) => {
      const { width, height } = e.nativeEvent;
      const next = { width: width >= 0 ? width : undefined, height: height >= 0 ? height : undefined };
      if (cacheKey) remember(cacheKey, next);
      setSize((prev) => (prev && prev.width === next.width && prev.height === next.height ? prev : next));
    },
  };

  if (isAnimated(value)) {
    return <AnimatedM3EView ref={native as never} {...common} value={value as never} />;
  }
  return <M3EView ref={native} {...common} value={value as number | undefined} />;
});
