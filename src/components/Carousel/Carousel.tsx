import { memo } from 'react';
import type { ImageSourcePropType } from 'react-native';

import { M3ENativeView } from '../../native/M3ENativeView';
import { resolveImage, useSplitOverrides, type M3EOverrideProps, type M3EViewProps } from '../shared';

export interface CarouselItem {
  /** `require('./photo.jpg')`, `{ uri }` or a URL string. */
  image: ImageSourcePropType | string;
  title?: string;
  accessibilityLabel?: string;
}

export interface CarouselProps extends M3EViewProps, Pick<M3EOverrideProps, 'cornerRadius' | 'height'> {
  items: CarouselItem[];
  /** `multiBrowse` (large / medium / small items), `hero` (one large + a peek) or `uncontained`. */
  layout?: 'multiBrowse' | 'hero' | 'uncontained';
  /** Width of large items in dp. Default 186. */
  preferredItemWidth?: number;
  /** Space between items in dp. Default 8. */
  itemSpacing?: number;
  onItemPress?: (index: number, item: CarouselItem) => void;
}

/** M3 carousel: items shrink and grow through keylines as they scroll. Stretches to its container width. */
export const Carousel = memo(function Carousel(props: CarouselProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onItemPress, style, testID, items, ...native } = rest;
  const height = props.height ?? 221;
  return (
    <M3ENativeView
      component="CarouselView"
      props={{
        ...native,
        overrides,
        items: items.map((i) => ({ image: resolveImage(i.image) ?? '', title: i.title, accessibilityLabel: i.accessibilityLabel })),
      }}
      events={{ onItemPress: (e) => onItemPress?.(e.index as number, items[e.index as number]) }}
      style={[{ alignSelf: 'stretch', height }, style]}
      testID={testID}
    />
  );
});
