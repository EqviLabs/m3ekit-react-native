# M3EKit for React Native

**Material 3 Expressive for React Native: bare apps and Expo.** Native on both platforms:

- **iOS** — a SwiftUI re-implementation of Jetpack Compose's M3 Expressive components, including a line-by-line Swift port of `androidx.graphics.shapes` (RoundedPolygon, Morph) and all 35 `MaterialShapes`.
- **Android** — thin wrappers over the **official** `androidx.compose.material3:1.5.0` expressive composables.

The JS API is the same on both platforms. Use one component, use the tokens only, or go all in.

[React Native documentation](https://m3ekit.eqvilabs.com/docs/react-native) · [Component library](https://m3ekit.eqvilabs.com/components) · [SwiftUI package](https://github.com/EqviLabs/m3ekit-swift) · [Flutter package](https://github.com/EqviLabs/m3ekit-flutter)

![M3EKit React Native gallery](https://raw.githubusercontent.com/EqviLabs/m3ekit-react-native/main/.github/assets/hero.png)

## Install

Bare React Native:

```bash
npm install react-native-m3ekit
cd ios && pod install
```

Expo (development build or prebuild; it does not run in Expo Go):

```bash
npx expo install react-native-m3ekit
npx expo prebuild
```

Requirements:
- React Native 0.80+ with the New Architecture (Fabric), which is on by default. Tested with 0.88.
- iOS 16.4+. Set your app's iOS deployment target to at least 16.4.
- Android: Jetpack Compose is pulled in by the library. Your app does not need to enable it.

Expo is not a dependency. The library is a standard Fabric component with codegen and autolinking.

## Pick what you need

Each entry point loads only what it imports.

```tsx
// Only the loader, nothing else
import { LoadingIndicator } from 'react-native-m3ekit/loading-indicator';

<LoadingIndicator />                     // indeterminate morphing loader
<LoadingIndicator contained />           // in a primaryContainer circle
<LoadingIndicator progress={0.4} />      // determinate
```

| Import path                          | Exports |
| ---------------------------- | ------- |
| `react-native-m3ekit/tokens`            | Colors (baseline + seed-color dynamic schemes), type scale (30 styles), shape scale, motion springs, elevation. **Pure JS, no native code.** |
| `react-native-m3ekit/theme`             | `M3EProvider`, `useM3ETheme`, `createTheme` |
| `react-native-m3ekit/loading-indicator` | `LoadingIndicator`, `ContainedLoadingIndicator` |
| `react-native-m3ekit/progress`          | `LinearWavyProgressIndicator`, `CircularWavyProgressIndicator` |
| `react-native-m3ekit/button`            | `Button`, `ToggleButton` |
| `react-native-m3ekit/icon-button`       | `IconButton` |
| `react-native-m3ekit/fab`               | `Fab`, `ExtendedFab` |
| `react-native-m3ekit/fab-menu`          | `FabMenu` |
| `react-native-m3ekit/split-button`      | `SplitButton` |
| `react-native-m3ekit/button-group`      | `ButtonGroup` (connected / standard) |
| `react-native-m3ekit/material-shape`    | `MaterialShape` (35 shapes, spring morphing) |
| `react-native-m3ekit/menu`              | `Menu` (three-dot / any icon trigger, M3E popup menu) |
| `react-native-m3ekit/switch`            | `Switch` (with optional thumb icons) |
| `react-native-m3ekit/checkbox`          | `Checkbox` (incl. indeterminate, error) |
| `react-native-m3ekit/radio-button`      | `RadioButton` |
| `react-native-m3ekit/slider`            | `Slider`, `RangeSlider` (M3E XS–XL, centered, stops, inset icon, value label) |
| `react-native-m3ekit/chip`              | `Chip` (assist, filter, input, suggestion) |
| `react-native-m3ekit/tabs`              | `Tabs` (primary / secondary, scrollable, badges) |
| `react-native-m3ekit/navigation-bar`    | `NavigationBar` (M3E short bar, badges) |
| `react-native-m3ekit/navigation-rail`   | `NavigationRail` (collapsed / expanded, FAB) |
| `react-native-m3ekit/toolbar`           | `FloatingToolbar`, `DockedToolbar` |
| `react-native-m3ekit/top-app-bar`       | `TopAppBar` (small, center, medium & large flexible), `useTopAppBarScroll` |
| `react-native-m3ekit/carousel`          | `Carousel` (multi-browse, hero, uncontained) |
| `react-native-m3ekit/icon`              | `Icon` (Material / SF Symbols names or images) |
| `react-native-m3ekit/card`              | `Card` (elevated, filled, outlined) |
| `react-native-m3ekit/list-item`         | `ListItem` (one to three lines) |
| `react-native-m3ekit/divider`           | `Divider` |
| `react-native-m3ekit/badge`             | `Badge`, `Badged` |
| `react-native-m3ekit/text-field`        | `TextField` (filled / outlined, floating label, counter) |
| `react-native-m3ekit/search-bar`        | `SearchBar` |
| `react-native-m3ekit/dialog`            | `Dialog` |
| `react-native-m3ekit/bottom-sheet`      | `BottomSheet` |
| `react-native-m3ekit/snackbar`          | `Snackbar`, `SnackbarHost`, `useSnackbar` |
| `react-native-m3ekit/tooltip`           | `Tooltip` |
| `react-native-m3ekit`                   | Everything |

Don't like M3E buttons? Don't import them. Want M3E colors on your own components? Use `react-native-m3ekit/tokens`.

## Go all in

```tsx
import { M3EProvider, Button, Fab, useM3ETheme } from 'react-native-m3ekit';

export default function App() {
  return (
    <M3EProvider seedColor="#006A6A" variant="expressive">
      <Screen />
    </M3EProvider>
  );
}

function Screen() {
  const { colors, typography } = useM3ETheme(); // tokens for your own views
  return (
    <View style={{ flex: 1, backgroundColor: colors.surface }}>
      <Button label="Continue" size="m" icon="arrow_forward" />
      <Fab icon="edit" size="large" style={{ position: 'absolute', right: 16, bottom: 16 }} />
    </View>
  );
}
```

`M3EProvider` is optional. Without it, components use the M3 baseline theme and follow system light/dark.
Providers nest, so you can re-theme a subtree. Theme changes animate live in every native view.

### Theme options

```ts
createTheme({
  dark?: boolean,
  seedColor?: string,              // dynamic color via @material/material-color-utilities
  variant?: 'tonalSpot' | 'expressive' | 'vibrant' | 'fidelity' | 'content' | 'neutral' | 'monochrome' | 'rainbow' | 'fruitSalad',
  contrast?: number,               // -1..1
  colors?: Partial<ColorScheme>,   // override any of the 49 roles
  typography?: { brandFontFamily?, plainFontFamily?, ...per-style overrides },
  motion?: 'expressive' | 'standard' | MotionScheme,
  shapes?: Partial<ShapeScale>,
})
```

Any color prop accepts a color **or a role name**: `color="tertiary"`, `containerColor="secondaryContainer"`.

### Beyond the M3 tokens

Every interactive component accepts the same override props. Anything you set wins over the theme and size tokens:

```tsx
<Button label="Brand" containerColor="#FF5A1F" contentColor="#fff" cornerRadius={6} pressedCornerRadius={18} />
<Button label="Tall" height={64} paddingHorizontal={36} fontSize={20} fontWeight="700" />
<Button label="Bordered" variant="text" borderColor="#0061A4" borderWidth={2} />
<IconButton icon="star" containerColor="#FFD54F" cornerRadius={8} height={48} iconSize={28} />
<ButtonGroup items={items} checkedContainerColor="#00897B" checkedContentColor="#fff" gap={6} height={36} />
<Menu items={items} menuStyle={{ containerColor: '#1E1E1E', contentColor: '#fff', cornerRadius: 8 }} />
```

`containerColor`, `contentColor`, `checkedContainerColor`, `checkedContentColor`, `borderColor`, `borderWidth`,
`cornerRadius`, `pressedCornerRadius`, `checkedCornerRadius`, `height`, `paddingHorizontal`, `iconSize`, `iconSpacing`,
`fontSize`, `fontWeight`, `fontFamily`, `letterSpacing`, `elevation`, `gap`. Colors accept any color or a theme role name.

### Menus

```tsx
<Menu
  items={[
    { label: 'Edit', icon: 'edit', trailingText: '⌘E' },
    { label: 'Pinned', icon: 'bookmark', checked: true },
    { label: 'Delete', icon: 'delete', destructive: true, dividerBefore: true },
  ]}
  onItemPress={(index, item) => {}}
/>
<SplitButton label="Send" menuItems={[{ label: 'Schedule send', icon: 'schedule' }]} onMenuItemPress={...} />
```

The popup renders above everything (iOS window overlay, Android Compose popup), so it is never clipped by its parent.

### Icons

Pass Material Symbols names (`"add"`, `"favorite"`, `"arrow_back"`). iOS maps them to SF Symbols; names containing `.` are used as SF Symbols directly (`"heart.fill"`). Android resolves `Icons.Filled.*`. Only the core icon set ships by default; enable every Material icon by adding this to `android/gradle.properties`:

```properties
m3eExtendedIcons=true
```

In Expo, the bundled config plugin sets the same property:

```json
{ "expo": { "plugins": [["react-native-m3ekit", { "extendedIcons": true }]] } }
```

Unknown names render no icon.

Any `icon` prop also takes an image: `icon={require('./logo.png')}` or `{ uri }`. Images are tinted with the
content color like Material icons; pass `{ source, tint: false }` to keep their own colors.

### Images clipped to shapes

Give `MaterialShape` children and it clips them to the shape (and still spring-morphs when `shape` changes):

```tsx
<MaterialShape shape="cookie9Sided" size={72}>
  <Image source={{ uri: avatarUrl }} style={{ width: '100%', height: '100%' }} />
</MaterialShape>
```

### Animation without re-renders

`progress` (loaders, wavy progress), `rotation` (shapes), `collapsedFraction` (top app bars) and `value` (sliders,
display only) accept an `Animated.Value` or interpolation. With `useNativeDriver: true` the native view updates
every frame without re-rendering React:

```tsx
const [progress] = useState(() => new Animated.Value(0));
Animated.timing(progress, { toValue: 1, duration: 2000, useNativeDriver: true }).start();
<LinearWavyProgressIndicator progress={progress} />

// A large top app bar that collapses with the scroll view
const { collapsedFraction, scrollProps } = useTopAppBarScroll('large');
<TopAppBar title="Inbox" variant="large" collapsedFraction={collapsedFraction} />
<Animated.ScrollView {...scrollProps}>{...}</Animated.ScrollView>
```

### Imperative control

```tsx
const menu = useRef<MenuHandle>(null);       menu.current?.open() / .close()
const fabMenu = useRef<FabMenuHandle>(null); fabMenu.current?.expand() / .collapse() / .toggle()
const field = useRef<TextFieldHandle>(null); field.current?.focus() / .blur() / .clear()
const showSnackbar = useSnackbar();          showSnackbar({ message: 'Archived', actionLabel: 'Undo', onAction })
```

### Accessibility

- Every control takes `accessibilityLabel`; icon-only controls (icon buttons, FABs, toolbar items) should always get one.
- Checked, selected and disabled states are exposed by the native controls (VoiceOver / TalkBack).
- Text scales with the system text size (Dynamic Type on iOS, font scale on Android).
- Snackbars announce themselves; dialogs and sheets are modal for screen readers.

### Performance

M3EKit is built so adding it never makes an app slower. Measured on release builds:

- **Idle costs nothing.** Settled components schedule no frames. A static screen full of M3E components uses 0% CPU.
- **Spinning shapes run off the JS and UI threads.** On iOS the spin (and a morph while spinning) is a Core Animation
  animation on the render server. On Android the angle is read in Compose's draw phase, so only the GPU layer
  rotates. There is no recomposition, layout or JS work per frame. In the example app on Android this took the Home
  screen from 33% to 13% CPU on an emulator, and from 4.7% to 0% janky frames.
- **Wavy progress stops when it stops moving.** A flat bar, zero amplitude or a finished transition pauses its timeline
  until the progress changes.
- Continuous animations pause when scrolled off-screen or when the app is backgrounded, and iOS caps them at 60 fps.
- Native code parses each distinct theme once and shares it across views. Layout requests from Compose are coalesced
  into one pass per frame.
- Pass a React Native `Animated.Value` or numeric interpolation to `progress`, `rotation`, or slider `value` to animate
  without re-rendering React. Use `useTopAppBarScroll()` to animate `collapsedFraction` and the app bar height together.
- Auto-sized views are hidden until measured, start at their known token height, and cache their measured size, so a
  remounted view (lists, navigating back) has its final size on the first frame.

## Architecture

```
src/
  tokens/        pure-JS design tokens (single source of truth; native baselines are generated from it)
  theme/         M3EProvider → serializes the theme once; native code parses each distinct theme once
  components/    one folder per component, each a tiny wrapper around its native view
  native/        M3ENativeView: renders any component through the shared `M3EView` Fabric view
  specs/         codegen spec for `M3EView`
ios/
  M3EKit/                   generated copy of the Swift package (../swift/Sources/M3EKit); do not edit
  RN/                       adapters: JSON props → the Swift package's SwiftUI views, events, sizing
  M3EViewComponentView.mm   Fabric component view (Objective-C++)
  M3EShapeClipComponentView.mm  Fabric container that clips children to a shape
android/
  M3EViewManager.kt  Fabric view manager (codegen interface), M3EPackage.kt registers it
  M3EHostView.kt     creates the Compose view for a component, forwards events and size
  M3ETheme.kt        theme registry (snapshot state) → MaterialExpressiveTheme
  *Views.kt          Compose views around the official composables
```

- **One SwiftUI implementation.** The iOS module is built from the Swift package's views (`npm run sync:swift` copies them into `ios/M3EKit`), so both packages ship the same components.
- **Native or JS.** Controls with rich motion are native (SwiftUI / official Compose components). Components that hold your own RN content or text input (card, list item, dialog, bottom sheet, snackbar, tooltip, text field, search bar) are built in JS on the M3E tokens.
- **One native component.** Every M3E component renders through `M3EView`. JS sends the component name, its props as JSON and the theme JSON. Native events come back through one `onM3EEvent` callback.
- **Themes are parsed once.** Each view receives the theme string, and native code parses each distinct theme once.
- **Native views size themselves.** Buttons, groups and FABs measure their content natively and report the size, which becomes the view's style. Set `width`, `flex` or `alignSelf: 'stretch'` to make a view follow RN layout instead.
- **Motion** uses the M3E spring tokens (`expressive`: damping 0.8 / stiffness 380 default spatial, etc.). On iOS springs are converted 1:1 to SwiftUI `interpolatingSpring`.

## Fidelity notes (iOS)

| Component | Source of truth |
| --- | --- |
| MaterialShapes, Morph | Ported from `graphics-shapes` / `MaterialShapes.kt`; output verified shape-by-shape |
| LoadingIndicator | Same morph sequence, 650 ms cadence, spring (ζ 0.6, k 200, threshold 0.1), +90° per morph, 4666 ms global rotation, scale factor 38/48 |
| Wavy progress | Token values (4 dp stroke, 3/1.6 dp amplitude, 40/20/15 dp wavelength), the M3 indeterminate keyframes, amplitude ramp at 10% / 95% |
| Buttons / Toggle / Icon / FAB / Split / Group | Size, padding, shape and color tokens from `*Tokens.kt`; pressed-shape morph on the fast spatial spring |

## Development

```bash
npm install
npm run build                   # compile TS → build/
npm run typecheck
npm run gen:tokens              # regenerate BaselineColors.swift (Swift package + ios/M3EKit) from src/tokens/baseline.ts
npm run sync:swift              # copy ../swift/Sources/M3EKit into ios/M3EKit (also runs on prepare)
npm run gen:seed-fixtures       # regenerate the Swift seed-color test fixtures from the JS color library
```

Native SwiftUI apps (no React Native): use [M3EKit for SwiftUI](https://github.com/EqviLabs/m3ekit-swift). This package's `ios/M3EKit` is a synced copy of it (`npm run sync:swift` with both repos checked out side by side).

## License

MIT © 2026 [EqviLabs](https://eqvilabs.com). Code ported from AndroidX and Material Color Utilities keeps its
Apache 2.0 license headers; see [NOTICE](NOTICE).

Material Design is a trademark of Google LLC. This project is not affiliated with or endorsed by Google.

"M3EKit" and the M3EKit logo are trademarks of EqviLabs. The MIT License covers the code, not the name: forks are
welcome, but please publish them under a different name and don't imply they are official.
