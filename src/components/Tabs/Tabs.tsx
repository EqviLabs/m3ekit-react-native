import { memo } from 'react';

import { M3ENativeView } from '../../native/M3ENativeView';
import { resolveIcon, useSplitOverrides, type M3EIcon, type M3EOverrideProps, type M3EViewProps } from '../shared';

export interface TabItem {
  label: string;
  icon?: M3EIcon;
  /** `''` for a dot, text (e.g. `'3'`) for a large badge. */
  badge?: string;
}

export interface TabsProps extends M3EViewProps, Pick<M3EOverrideProps, 'containerColor' | 'contentColor' | 'checkedContentColor' | 'checkedContainerColor' | 'height' | 'fontSize' | 'fontWeight' | 'fontFamily'> {
  items: TabItem[];
  selected: number;
  onSelect?: (index: number) => void;
  /** `primary` (top-level, short indicator) or `secondary` (sub-sections, full-width indicator). */
  variant?: 'primary' | 'secondary';
  /** Tabs keep their natural width and scroll horizontally. */
  scrollable?: boolean;
  haptics?: boolean;
}

/** M3 tab row; the indicator springs between tabs. Stretches to its container width. */
export const Tabs = memo(function Tabs(props: TabsProps) {
  const { overrides, rest } = useSplitOverrides(props);
  const { onSelect, style, testID, items, ...native } = rest;
  const stacked = props.variant !== 'secondary' && items.some((i) => i.icon && i.label);
  return (
    <M3ENativeView
      component="TabsView"
      props={{ ...native, overrides, items: items.map((i) => ({ ...i, icon: resolveIcon(i.icon) })) }}
      events={{ onSelect: (e) => onSelect?.(e.index as number) }}
      autoSize="vertical"
      estimatedHeight={(stacked ? 64 : 48) + 1}
      style={[{ alignSelf: 'stretch' }, style]}
      testID={testID}
    />
  );
});
