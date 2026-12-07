// Adapters from React Native props (JSON) to the Swift package's SwiftUI components.
// Each adapter keeps uncontrolled state where the JS API is uncontrolled (e.g. a toggle without
// `checked` handling) and reports user actions as events.
import SwiftUI

/// Native component name (from JS) → adapter.
enum M3EComponents {
  static let registry: [String: (M3EHostController) -> Void] = [
    "ButtonView": { $0.attach(ButtonAdapter.self) },
    "IconButtonView": { $0.attach(IconButtonAdapter.self) },
    "FabView": { $0.attach(FabAdapter.self) },
    "FabMenuView": { $0.attach(FabMenuAdapter.self) },
    "SplitButtonView": { $0.attach(SplitButtonAdapter.self) },
    "ButtonGroupView": { $0.attach(ButtonGroupAdapter.self) },
    "MenuView": { $0.attach(MenuAdapter.self) },
    "LoadingIndicatorView": { $0.attach(LoadingIndicatorAdapter.self) },
    "WavyProgressView": { $0.attach(WavyProgressAdapter.self) },
    "MaterialShapeView": { $0.attach(MaterialShapeAdapter.self) },
    "SwitchView": { $0.attach(SwitchAdapter.self) },
    "CheckboxView": { $0.attach(CheckboxAdapter.self) },
    "RadioButtonView": { $0.attach(RadioButtonAdapter.self) },
    "SliderView": { $0.attach(SliderAdapter.self) },
    "ChipView": { $0.attach(ChipAdapter.self) },
    "TabsView": { $0.attach(TabsAdapter.self) },
    "NavigationBarView": { $0.attach(NavigationBarAdapter.self) },
    "NavigationRailView": { $0.attach(NavigationRailAdapter.self) },
    "FloatingToolbarView": { $0.attach(FloatingToolbarAdapter.self) },
    "DockedToolbarView": { $0.attach(DockedToolbarAdapter.self) },
    "TopAppBarView": { $0.attach(TopAppBarAdapter.self) },
    "CarouselView": { $0.attach(CarouselAdapter.self) },
    "IconView": { $0.attach(IconAdapter.self) },
  ]
}

// MARK: - Value mapping

private func buttonSize(_ s: String) -> M3EButtonSize {
  switch s {
  case "xs", "extraSmall": return .extraSmall
  case "m", "medium": return .medium
  case "l", "large": return .large
  case "xl", "extraLarge": return .extraLarge
  default: return .small
  }
}

private func buttonVariant(_ s: String) -> M3EButtonVariant { M3EButtonVariant(rawValue: s) ?? .filled }
private func buttonShape(_ s: String) -> M3EButtonShape { s == "square" ? .square : .round }

/// A local mirror of a controlled prop: follows the prop, but flips immediately on tap.
private struct Local<T: Equatable> {
  var local: T?
  func value(_ prop: T) -> T { local ?? prop }
}

// MARK: - Shared records

struct RNMenuItem: Record {
  @Field("label") var label: String = ""
  @Field("icon") var icon: String?
  @Field("trailingIcon") var trailingIcon: String?
  @Field("trailingText") var trailingText: String?
  @Field("supportingText") var supportingText: String?
  @Field("disabled") var disabled: Bool = false
  @Field("checked") var checked: Bool = false
  @Field("destructive") var destructive: Bool = false
  @Field("dividerBefore") var dividerBefore: Bool = false

  func item(_ action: @escaping () -> Void) -> M3EMenuItem {
    M3EMenuItem(label, icon: icon, trailingIcon: trailingIcon, trailingText: trailingText, supportingText: supportingText,
                checked: checked, destructive: destructive, dividerBefore: dividerBefore, disabled: disabled, action: action)
  }
}

struct RNIconItem: Record {
  @Field("icon") var icon: String = ""
  @Field("label") var label: String?
  @Field("checked") var checked: Bool?
  @Field("disabled") var disabled: Bool = false
}

// MARK: - Buttons

final class ButtonProps: M3EBaseProps {
  @Field("label") var label: String = ""
  @Field("icon") var icon: String?
  @Field("trailingIcon") var trailingIcon: String?
  @Field("size") var size: String = "s"
  @Field("variant") var variant: String = "filled"
  @Field("shape") var shape: String = "round"
  @Field("toggleable") var toggleable: Bool = false
  @Field("checked") var checked: Bool = false
  @Field("disabled") var disabled: Bool = false
  @Field("haptics") var haptics: Bool = true
}

struct ButtonAdapter: M3EComponentView {
  @ObservedObject var props: ButtonProps
  @State private var checked = Local<Bool>()

  var body: some View {
    let p = props
    let fill = p.autoSize != "both"
    Group {
      if p.toggleable {
        M3EToggleButton(p.label, icon: p.icon, trailingIcon: p.trailingIcon,
                        isOn: Binding(get: { checked.value(p.checked) }, set: { v in
                          checked.local = v
                          p.emit("onCheckedChange", ["checked": v])
                          p.emit("onM3EPress")
                        }),
                        size: buttonSize(p.size), variant: buttonVariant(p.variant), shape: buttonShape(p.shape),
                        fillWidth: fill, haptics: p.haptics, overrides: p.overrides)
      } else {
        M3EButton(p.label, icon: p.icon, trailingIcon: p.trailingIcon, size: buttonSize(p.size),
                  variant: buttonVariant(p.variant), shape: buttonShape(p.shape), fillWidth: fill,
                  haptics: p.haptics, overrides: p.overrides) { p.emit("onM3EPress") }
      }
    }
    .disabled(p.disabled)
    .m3eAutoSize(p, axis: p.autoSize)
    .m3eOnChange(of: p.checked) { _ in checked.local = nil }
  }
}

final class IconButtonProps: M3EBaseProps {
  @Field("icon") var icon: String = "add"
  @Field("checkedIcon") var checkedIcon: String?
  @Field("size") var size: String = "s"
  @Field("width") var width: String = "default"
  @Field("variant") var variant: String = "standard"
  @Field("shape") var shape: String = "round"
  @Field("toggleable") var toggleable: Bool = false
  @Field("checked") var checked: Bool = false
  @Field("disabled") var disabled: Bool = false
  @Field("haptics") var haptics: Bool = true
}

struct IconButtonAdapter: M3EComponentView {
  @ObservedObject var props: IconButtonProps
  @State private var checked = Local<Bool>()

  var body: some View {
    let p = props
    let width: M3EIconButtonWidth = p.width == "narrow" ? .narrow : p.width == "wide" ? .wide : .standard
    let variant = M3EIconButtonVariant(rawValue: p.variant) ?? .standard
    Group {
      if p.toggleable {
        M3EIconToggleButton(p.icon, checkedIcon: p.checkedIcon,
                            isOn: Binding(get: { checked.value(p.checked) }, set: { v in
                              checked.local = v
                              p.emit("onCheckedChange", ["checked": v])
                              p.emit("onM3EPress")
                            }),
                            size: buttonSize(p.size), width: width, variant: variant, shape: buttonShape(p.shape),
                            accessibilityLabel: p.accessibilityLabel, haptics: p.haptics, overrides: p.overrides)
      } else {
        M3EIconButton(p.icon, size: buttonSize(p.size), width: width, variant: variant, shape: buttonShape(p.shape),
                      accessibilityLabel: p.accessibilityLabel, haptics: p.haptics, overrides: p.overrides) { p.emit("onM3EPress") }
      }
    }
    .disabled(p.disabled)
    .m3eAutoSize(p, axis: p.autoSize)
    .m3eOnChange(of: p.checked) { _ in checked.local = nil }
  }
}

final class FabProps: M3EBaseProps {
  @Field("icon") var icon: String = "add"
  @Field("label") var label: String?
  @Field("expanded") var expanded: Bool = true
  @Field("size") var size: String = "baseline"
  @Field("color") var color: String = "primaryContainer"
  @Field("lowered") var lowered: Bool = false
  @Field("haptics") var haptics: Bool = true
}

struct FabAdapter: M3EComponentView {
  @ObservedObject var props: FabProps

  var body: some View {
    let p = props
    let size = M3EFabSize(rawValue: p.size) ?? .baseline
    let color = M3EFabColor(rawValue: p.color) ?? .primaryContainer
    Group {
      if let label = p.label, !label.isEmpty {
        M3EExtendedFab(p.icon, label: label, expanded: p.expanded, size: size, color: color, lowered: p.lowered,
                       accessibilityLabel: p.accessibilityLabel, haptics: p.haptics, overrides: p.overrides) { p.emit("onM3EPress") }
      } else {
        M3EFab(p.icon, size: size, color: color, lowered: p.lowered, accessibilityLabel: p.accessibilityLabel,
               haptics: p.haptics, overrides: p.overrides) { p.emit("onM3EPress") }
      }
    }
    .padding(8) // room for the elevation shadow inside the RN frame
    .m3eAutoSize(p, axis: p.autoSize)
  }
}

struct RNFabMenuItem: Record {
  @Field("label") var label: String = ""
  @Field("icon") var icon: String?
}

final class FabMenuProps: M3EBaseProps {
  @Field("items") var items: [RNFabMenuItem] = []
  @Field("expanded") var expanded: Bool = false
  @Field("icon") var icon: String = "add"
  @Field("checkedIcon") var checkedIcon: String = "close"
  @Field("size") var size: String = "baseline"
  @Field("color") var color: String = "primary"
  @Field("horizontalAlignment") var horizontalAlignment: String = "end"
  @Field("haptics") var haptics: Bool = true
}

struct FabMenuAdapter: M3EComponentView {
  @ObservedObject var props: FabMenuProps
  @State private var expanded = false

  var body: some View {
    let p = props
    let align: HorizontalAlignment = p.horizontalAlignment == "start" ? .leading : p.horizontalAlignment == "center" ? .center : .trailing
    M3EFabMenu(isExpanded: Binding(get: { expanded }, set: { v in
                 expanded = v
                 p.emit("onToggle", ["expanded": v])
               }),
               items: p.items.enumerated().map { i, item in
                 M3EFabMenuItem(item.label, icon: item.icon) { p.emit("onItemPress", ["index": i]) }
               },
               icon: p.icon, checkedIcon: p.checkedIcon, size: M3EFabSize(rawValue: p.size) ?? .baseline,
               color: M3EFabMenuColor(rawValue: p.color) ?? .primary, alignment: align, collapsesOnSelect: false,
               haptics: p.haptics, overrides: p.overrides)
      .padding(8)
      .m3eAutoSize(p, axis: p.autoSize == "both" ? "both" : p.autoSize)
      .onAppear { expanded = p.expanded }
      .m3eOnChange(of: p.expanded) { expanded = $0 }
      .onReceive(p.commands) { cmd in
        switch cmd.name {
        case "expand": expanded = true
        case "collapse": expanded = false
        case "toggle": expanded.toggle()
        default: break
        }
      }
  }
}

final class SplitButtonProps: M3EBaseProps {
  @Field("label") var label: String = ""
  @Field("icon") var icon: String?
  @Field("trailingIcon") var trailingIcon: String = "keyboard_arrow_down"
  @Field("size") var size: String = "s"
  @Field("variant") var variant: String = "filled"
  @Field("expanded") var expanded: Bool = false
  @Field("disabled") var disabled: Bool = false
  @Field("haptics") var haptics: Bool = true
  @Field("menuItems") var menuItems: [RNMenuItem]?
  @Field("menuOverrides") var menuOverrides: RNOverrides = RNOverrides()
}

struct SplitButtonAdapter: M3EComponentView {
  @ObservedObject var props: SplitButtonProps

  var body: some View {
    let p = props
    let items = (p.menuItems ?? []).enumerated().map { i, item in item.item { p.emit("onMenuItemPress", ["index": i]) } }
    M3ESplitButton(p.label, icon: p.icon, trailingIcon: p.trailingIcon, size: buttonSize(p.size),
                   variant: buttonVariant(p.variant), menuItems: items, haptics: p.haptics, overrides: p.overrides,
                   menuOverrides: p.menuOverrides.value, expanded: p.expanded,
                   trailingAction: { p.emit("onM3ETrailingPress", ["expanded": !p.expanded]) }) { p.emit("onM3EPress") }
      .disabled(p.disabled)
      .m3eAutoSize(p, axis: p.autoSize)
  }
}

struct RNGroupItem: Record {
  @Field("label") var label: String = ""
  @Field("icon") var icon: String?
  @Field("checkedIcon") var checkedIcon: String?
  @Field("disabled") var disabled: Bool = false
}

final class ButtonGroupProps: M3EBaseProps {
  @Field("items") var items: [RNGroupItem] = []
  @Field("selected") var selected: [Int] = []
  @Field("selectionMode") var selectionMode: String = "single"
  @Field("type") var type: String = "connected"
  @Field("size") var size: String = "s"
  @Field("variant") var variant: String = "filled"
  @Field("haptics") var haptics: Bool = true
}

struct ButtonGroupAdapter: M3EComponentView {
  @ObservedObject var props: ButtonGroupProps
  @State private var selection = Local<[Int]>()

  var body: some View {
    let p = props
    let mode = M3EButtonGroupSelectionMode(rawValue: p.selectionMode) ?? .single
    M3EButtonGroup(items: p.items.map { M3EButtonGroupItem($0.label, icon: $0.icon, checkedIcon: $0.checkedIcon, disabled: $0.disabled) },
                   selection: Binding(get: { Set(selection.value(p.selected)) }, set: { v in
                     let arr = v.sorted()
                     selection.local = arr
                     p.emit("onSelectionChange", ["selected": arr])
                   }),
                   selectionMode: mode, type: p.type == "standard" ? .standard : .connected, size: buttonSize(p.size),
                   variant: buttonVariant(p.variant), fillWidth: p.autoSize != "both", haptics: p.haptics,
                   overrides: p.overrides) { p.emit("onItemPress", ["index": $0]) }
      .m3eAutoSize(p, axis: p.autoSize)
      .m3eOnChange(of: p.selected) { _ in selection.local = nil }
  }
}

final class MenuProps: M3EBaseProps {
  @Field("items") var items: [RNMenuItem] = []
  @Field("icon") var icon: String = "more_vert"
  @Field("size") var size: String = "s"
  @Field("variant") var variant: String = "standard"
  @Field("expanded") var expanded: Bool = false
  @Field("haptics") var haptics: Bool = true
  @Field("menuOverrides") var menuOverrides: RNOverrides = RNOverrides()
}

struct MenuAdapter: M3EComponentView {
  @ObservedObject var props: MenuProps
  @State private var open = false

  var body: some View {
    let p = props
    let items = p.items.enumerated().map { i, item in item.item { p.emit("onItemPress", ["index": i]) } }
    M3EIconButton(p.icon, size: buttonSize(p.size), variant: M3EIconButtonVariant(rawValue: p.variant) ?? .standard,
                  accessibilityLabel: p.accessibilityLabel ?? "More options", haptics: p.haptics, overrides: p.overrides) {
      setOpen(true)
    }
    .m3eMenu(isPresented: Binding(get: { open }, set: { setOpen($0) }), items: items, overrides: p.menuOverrides.value)
    .m3eAutoSize(p, axis: p.autoSize)
    .m3eOnChange(of: p.expanded) { setOpen($0) }
    .onReceive(p.commands) { cmd in
      if cmd.name == "open" { setOpen(true) } else if cmd.name == "close" { setOpen(false) }
    }
  }

  private func setOpen(_ v: Bool) {
    guard v != open else { return }
    open = v
    props.emit(v ? "onOpen" : "onDismiss")
  }
}

// MARK: - Progress & shapes

final class LoadingIndicatorProps: M3EBaseProps {
  @Field("progress") var progress: Double = -1
  @Field("contained") var contained: Bool = false
  @Field("color") var color: Color?
  @Field("containerColor") var containerColor: Color?
  @Field("shapes") var shapes: [String]?
  @Field("respectReduceMotion") var respectReduceMotion: Bool = true
}

struct LoadingIndicatorAdapter: M3EComponentView {
  @ObservedObject var props: LoadingIndicatorProps

  var body: some View {
    let p = props
    let progress = p.drivenValue ?? p.progress
    GeometryReader { g in
      M3ELoadingIndicator(progress: progress >= 0 ? min(progress, 1) : nil, contained: p.contained, color: p.color,
                          containerColor: p.containerColor, shapes: p.shapes?.compactMap(M3EShape.init(rawValue:)),
                          size: min(g.size.width, g.size.height), respectReduceMotion: p.respectReduceMotion)
        .frame(width: g.size.width, height: g.size.height)
    }
  }
}

final class WavyProgressProps: M3EBaseProps {
  @Field("variant") var variant: String = "linear"
  @Field("progress") var progress: Double = -1
  @Field("color") var color: Color?
  @Field("trackColor") var trackColor: Color?
  @Field("amplitude") var amplitude: Double = -1
  @Field("wavelength") var wavelength: Double = 0
  @Field("waveSpeed") var waveSpeed: Double = -1
  @Field("thickness") var thickness: Double = 4
  @Field("trackThickness") var trackThickness: Double = 4
  @Field("gapSize") var gapSize: Double = 4
  @Field("showStopIndicator") var showStopIndicator: Bool = true
  @Field("flat") var flat: Bool = false
}

struct WavyProgressAdapter: M3EComponentView {
  @ObservedObject var props: WavyProgressProps

  var body: some View {
    let p = props
    let progress = p.drivenValue ?? p.progress
    M3EWavyProgress(config: M3EWavyConfig(
      circular: p.variant == "circular", progress: progress >= 0 ? min(progress, 1) : nil, color: p.color,
      trackColor: p.trackColor, amplitude: p.amplitude >= 0 ? p.amplitude : nil,
      wavelength: p.wavelength > 0 ? p.wavelength : nil, waveSpeed: p.waveSpeed >= 0 ? p.waveSpeed : nil,
      thickness: p.thickness, trackThickness: p.trackThickness, gapSize: p.gapSize,
      showStopIndicator: p.showStopIndicator, flat: p.flat))
  }
}

final class MaterialShapeProps: M3EBaseProps {
  @Field("shape") var shape: String = "circle"
  @Field("color") var color: Color?
  @Field("rotation") var rotation: Double = 0
  @Field("spinDuration") var spinDuration: Double = 0
  @Field("motion") var motion: String = "defaultSpatial"
}

struct MaterialShapeAdapter: M3EComponentView {
  @ObservedObject var props: MaterialShapeProps

  var body: some View {
    let p = props
    M3EMaterialShape(M3EShape(rawValue: p.shape) ?? .circle, color: p.color, rotation: p.drivenValue ?? p.rotation,
                     spinDuration: p.spinDuration, motion: M3ESpatialSpring(rawValue: p.motion) ?? .defaultSpatial)
      .frame(maxWidth: .infinity, maxHeight: .infinity)
  }
}

// MARK: - Selection controls

final class SwitchProps: M3EBaseProps {
  @Field("checked") var checked: Bool = false
  @Field("icons") var icons: Bool = false
  @Field("checkedIcon") var checkedIcon: String?
  @Field("uncheckedIcon") var uncheckedIcon: String?
  @Field("disabled") var disabled: Bool = false
  @Field("haptics") var haptics: Bool = true
}

struct SwitchAdapter: M3EComponentView {
  @ObservedObject var props: SwitchProps
  @State private var checked = Local<Bool>()

  var body: some View {
    let p = props
    M3ESwitch(isOn: Binding(get: { checked.value(p.checked) }, set: { v in
                checked.local = v
                p.emit("onCheckedChange", ["checked": v])
              }),
              icons: p.icons, checkedIcon: p.checkedIcon, uncheckedIcon: p.uncheckedIcon, haptics: p.haptics,
              accessibilityLabel: p.accessibilityLabel, overrides: p.overrides)
      .disabled(p.disabled)
      .m3eAutoSize(p, axis: p.autoSize)
      .m3eOnChange(of: p.checked) { _ in checked.local = nil }
  }
}

final class CheckboxProps: M3EBaseProps {
  @Field("state") var state: String = "unchecked"
  @Field("error") var error: Bool = false
  @Field("disabled") var disabled: Bool = false
  @Field("haptics") var haptics: Bool = true
}

struct CheckboxAdapter: M3EComponentView {
  @ObservedObject var props: CheckboxProps

  var body: some View {
    let p = props
    M3ECheckbox(state: M3ECheckboxState(rawValue: p.state) ?? .unchecked, error: p.error, haptics: p.haptics,
                accessibilityLabel: p.accessibilityLabel, overrides: p.overrides) { p.emit("onM3EPress") }
      .disabled(p.disabled)
      .m3eAutoSize(p, axis: p.autoSize)
  }
}

final class RadioButtonProps: M3EBaseProps {
  @Field("selected") var selected: Bool = false
  @Field("disabled") var disabled: Bool = false
  @Field("haptics") var haptics: Bool = true
}

struct RadioButtonAdapter: M3EComponentView {
  @ObservedObject var props: RadioButtonProps

  var body: some View {
    let p = props
    M3ERadioButton(selected: p.selected, haptics: p.haptics, accessibilityLabel: p.accessibilityLabel,
                   overrides: p.overrides) { p.emit("onM3EPress") }
      .disabled(p.disabled)
      .m3eAutoSize(p, axis: p.autoSize)
  }
}

final class SliderProps: M3EBaseProps {
  @Field("value") var value: Double = 0
  @Field("lowerValue") var lowerValue: Double = 0
  @Field("upperValue") var upperValue: Double = 1
  @Field("range") var range: Bool = false
  @Field("min") var min: Double = 0
  @Field("max") var max: Double = 1
  @Field("step") var step: Double = 0
  @Field("size") var size: String = "extraSmall"
  @Field("centered") var centered: Bool = false
  @Field("icon") var icon: String?
  @Field("showValueLabel") var showValueLabel: Bool = false
  @Field("valueLabelDecimals") var valueLabelDecimals: Int = 0
  @Field("valueLabelSuffix") var valueLabelSuffix: String = ""
  @Field("disabled") var disabled: Bool = false
  @Field("haptics") var haptics: Bool = true
}

struct SliderAdapter: M3EComponentView {
  @ObservedObject var props: SliderProps
  @State private var value = Local<Double>()
  @State private var lower = Local<Double>()
  @State private var upper = Local<Double>()

  var body: some View {
    let p = props
    let range = p.min...Swift.max(p.min, p.max)
    let step: Double? = p.step > 0 ? p.step : nil
    let size = M3ESliderSize(rawValue: p.size) ?? .extraSmall
    let format = "%.\(Swift.max(0, p.valueLabelDecimals))f"
    Group {
      if p.range {
        M3ERangeSlider(lower: Binding(get: { lower.value(p.lowerValue) }, set: { v in
                         lower.local = v
                         p.emit("onRangeChange", ["lower": v, "upper": upper.value(p.upperValue)])
                       }),
                       upper: Binding(get: { upper.value(p.upperValue) }, set: { v in
                         upper.local = v
                         p.emit("onRangeChange", ["lower": lower.value(p.lowerValue), "upper": v])
                       }),
                       in: range, step: step, size: size, haptics: p.haptics, overrides: p.overrides) { editing in
          p.emit(editing ? "onSlidingStart" : "onSlidingComplete",
                 ["lower": lower.value(p.lowerValue), "upper": upper.value(p.upperValue)])
        }
      } else {
        M3ESlider(value: Binding(get: { p.drivenValue ?? value.value(p.value) }, set: { v in
                    value.local = v
                    p.emit("onValueChange", ["value": v])
                  }),
                  in: range, step: step, size: size, centered: p.centered, icon: p.icon,
                  showValueLabel: p.showValueLabel, valueLabel: { String(format: format, $0) + p.valueLabelSuffix },
                  haptics: p.haptics, accessibilityLabel: p.accessibilityLabel, overrides: p.overrides) { editing in
          p.emit(editing ? "onSlidingStart" : "onSlidingComplete", ["value": value.value(p.value)])
        }
      }
    }
    .disabled(p.disabled)
    .m3eAutoSize(p, axis: p.autoSize == "both" ? "vertical" : p.autoSize)
    .m3eOnChange(of: p.value) { _ in value.local = nil }
    .m3eOnChange(of: p.lowerValue) { _ in lower.local = nil }
    .m3eOnChange(of: p.upperValue) { _ in upper.local = nil }
  }
}

final class ChipProps: M3EBaseProps {
  @Field("label") var label: String = ""
  @Field("kind") var kind: String = "assist"
  @Field("icon") var icon: String?
  @Field("trailingIcon") var trailingIcon: String?
  @Field("selected") var selected: Bool = false
  @Field("elevated") var elevated: Bool = false
  @Field("removable") var removable: Bool = false
  @Field("disabled") var disabled: Bool = false
  @Field("haptics") var haptics: Bool = true
}

struct ChipAdapter: M3EComponentView {
  @ObservedObject var props: ChipProps

  var body: some View {
    let p = props
    M3EChip(p.label, kind: M3EChipKind(rawValue: p.kind) ?? .assist, icon: p.icon, trailingIcon: p.trailingIcon,
            selected: p.selected, elevated: p.elevated, haptics: p.haptics, overrides: p.overrides,
            onRemove: p.removable ? { p.emit("onRemove") } : nil) { p.emit("onM3EPress") }
      .disabled(p.disabled)
      .m3eAutoSize(p, axis: p.autoSize)
  }
}

// MARK: - Navigation

struct RNTabItem: Record {
  @Field("label") var label: String = ""
  @Field("icon") var icon: String?
  @Field("badge") var badge: String?
}

final class TabsProps: M3EBaseProps {
  @Field("items") var items: [RNTabItem] = []
  @Field("selected") var selected: Int = 0
  @Field("variant") var variant: String = "primary"
  @Field("scrollable") var scrollable: Bool = false
  @Field("haptics") var haptics: Bool = true
}

struct TabsAdapter: M3EComponentView {
  @ObservedObject var props: TabsProps
  @State private var selected = Local<Int>()

  var body: some View {
    let p = props
    M3ETabs(items: p.items.map { M3ETabItem($0.label, icon: $0.icon, badge: $0.badge) },
            selection: Binding(get: { selected.value(p.selected) }, set: { v in
              selected.local = v
              p.emit("onSelect", ["index": v])
            }),
            variant: p.variant == "secondary" ? .secondary : .primary, scrollable: p.scrollable, haptics: p.haptics,
            overrides: p.overrides)
      .m3eAutoSize(p, axis: p.autoSize == "both" ? "vertical" : p.autoSize)
      .m3eOnChange(of: p.selected) { _ in selected.local = nil }
  }
}

struct RNNavItem: Record {
  @Field("label") var label: String = ""
  @Field("icon") var icon: String = ""
  @Field("selectedIcon") var selectedIcon: String?
  @Field("badge") var badge: String?
  @Field("disabled") var disabled: Bool = false

  var item: M3ENavigationItem { M3ENavigationItem(label, icon: icon, selectedIcon: selectedIcon, badge: badge, disabled: disabled) }
}

final class NavigationBarProps: M3EBaseProps {
  @Field("items") var items: [RNNavItem] = []
  @Field("selected") var selected: Int = 0
  @Field("itemLayout") var itemLayout: String = "vertical"
  @Field("haptics") var haptics: Bool = true
}

struct NavigationBarAdapter: M3EComponentView {
  @ObservedObject var props: NavigationBarProps
  @State private var selected = Local<Int>()

  var body: some View {
    let p = props
    M3ENavigationBar(items: p.items.map(\.item),
                     selection: Binding(get: { selected.value(p.selected) }, set: { v in
                       selected.local = v
                       p.emit("onSelect", ["index": v])
                     }),
                     itemLayout: p.itemLayout == "horizontal" ? .horizontal : .vertical, haptics: p.haptics,
                     overrides: p.overrides)
      .m3eAutoSize(p, axis: p.autoSize == "both" ? "vertical" : p.autoSize)
      .m3eOnChange(of: p.selected) { _ in selected.local = nil }
  }
}

final class NavigationRailProps: M3EBaseProps {
  @Field("items") var items: [RNNavItem] = []
  @Field("selected") var selected: Int = 0
  @Field("expanded") var expanded: Bool = false
  @Field("showMenuButton") var showMenuButton: Bool = true
  @Field("fab") var fab: RNIconItem?
  @Field("haptics") var haptics: Bool = true
}

struct NavigationRailAdapter: M3EComponentView {
  @ObservedObject var props: NavigationRailProps
  @State private var selected = Local<Int>()
  @State private var expanded = Local<Bool>()

  var body: some View {
    let p = props
    M3ENavigationRail(items: p.items.map(\.item),
                      selection: Binding(get: { selected.value(p.selected) }, set: { v in
                        selected.local = v
                        p.emit("onSelect", ["index": v])
                      }),
                      expanded: Binding(get: { expanded.value(p.expanded) }, set: { v in
                        expanded.local = v
                        p.emit("onExpandedChange", ["expanded": v])
                      }),
                      showMenuButton: p.showMenuButton,
                      fab: p.fab.map { f in M3ENavigationRailFab(f.icon, label: f.label) { p.emit("onFabPress") } },
                      haptics: p.haptics, overrides: p.overrides)
      .m3eAutoSize(p, axis: p.autoSize == "both" ? "horizontal" : p.autoSize)
      .m3eOnChange(of: p.selected) { _ in selected.local = nil }
      .m3eOnChange(of: p.expanded) { _ in expanded.local = nil }
  }
}

// MARK: - Toolbars & app bars

final class ToolbarProps: M3EBaseProps {
  @Field("items") var items: [RNIconItem] = []
  @Field("fab") var fab: RNIconItem?
  @Field("expanded") var expanded: Bool = true
  @Field("vertical") var vertical: Bool = false
  @Field("colors") var colors: String = "standard"
  @Field("haptics") var haptics: Bool = true

  func toolbarItems() -> [M3EToolbarItem] {
    items.enumerated().map { i, it in
      M3EToolbarItem(it.icon, label: it.label, checked: it.checked, disabled: it.disabled) { self.emit("onItemPress", ["index": i]) }
    }
  }

  var toolbarFab: M3EToolbarItem? {
    fab.map { f in M3EToolbarItem(f.icon, label: f.label) { self.emit("onFabPress") } }
  }
}

struct FloatingToolbarAdapter: M3EComponentView {
  @ObservedObject var props: ToolbarProps

  var body: some View {
    let p = props
    M3EFloatingToolbar(items: p.toolbarItems(), fab: p.toolbarFab, expanded: p.expanded, vertical: p.vertical,
                       colors: p.colors == "vibrant" ? .vibrant : .standard, haptics: p.haptics, overrides: p.overrides)
      .padding(8)
      .m3eAutoSize(p, axis: p.autoSize)
  }
}

struct DockedToolbarAdapter: M3EComponentView {
  @ObservedObject var props: ToolbarProps

  var body: some View {
    let p = props
    M3EDockedToolbar(items: p.toolbarItems(), fab: p.toolbarFab, colors: p.colors == "vibrant" ? .vibrant : .standard,
                     haptics: p.haptics, overrides: p.overrides)
      .m3eAutoSize(p, axis: p.autoSize == "both" ? "vertical" : p.autoSize)
  }
}

final class TopAppBarProps: M3EBaseProps {
  @Field("title") var title: String = ""
  @Field("subtitle") var subtitle: String?
  @Field("variant") var variant: String = "small"
  @Field("navigationIcon") var navigationIcon: RNIconItem?
  @Field("actions") var actions: [RNIconItem] = []
  @Field("collapsedFraction") var collapsedFraction: Double = 0
  @Field("haptics") var haptics: Bool = true
}

struct TopAppBarAdapter: M3EComponentView {
  @ObservedObject var props: TopAppBarProps

  var body: some View {
    let p = props
    M3ETopAppBar(p.title, subtitle: p.subtitle, variant: M3ETopAppBarVariant(rawValue: p.variant) ?? .small,
                 navigationIcon: p.navigationIcon.map { n in M3EToolbarItem(n.icon, label: n.label) { p.emit("onNavigationPress") } },
                 actions: p.actions.enumerated().map { i, a in
                   M3EToolbarItem(a.icon, label: a.label, disabled: a.disabled) { p.emit("onActionPress", ["index": i]) }
                 },
                 collapsedFraction: p.drivenValue ?? p.collapsedFraction, haptics: p.haptics, overrides: p.overrides)
      .m3eAutoSize(p, axis: p.autoSize == "both" ? "vertical" : p.autoSize)
  }
}

// MARK: - Carousel

struct RNCarouselItem: Record {
  @Field("image") var image: String = ""
  @Field("title") var title: String?
  @Field("accessibilityLabel") var accessibilityLabel: String?
}

final class CarouselProps: M3EBaseProps {
  @Field("items") var items: [RNCarouselItem] = []
  @Field("layout") var layout: String = "multiBrowse"
  @Field("preferredItemWidth") var preferredItemWidth: Double = 186
  @Field("itemSpacing") var itemSpacing: Double = 8
}

struct CarouselAdapter: M3EComponentView {
  @ObservedObject var props: CarouselProps

  var body: some View {
    let p = props
    GeometryReader { g in
      M3ECarousel(items: p.items.map { M3ECarouselItem(image: $0.image, title: $0.title, accessibilityLabel: $0.accessibilityLabel) },
                  layout: M3ECarouselLayout(rawValue: p.layout) ?? .multiBrowse,
                  preferredItemWidth: p.preferredItemWidth, itemSpacing: p.itemSpacing, height: g.size.height,
                  overrides: p.overrides) { p.emit("onItemPress", ["index": $0]) }
    }
  }
}

// MARK: - Icon

final class IconProps: M3EBaseProps {
  @Field("icon") var icon: String = ""
  @Field("size") var size: Double = 24
  @Field("color") var color: Color?
}

struct IconAdapter: M3EComponentView {
  @ObservedObject var props: IconProps
  @Environment(\.m3eTheme) private var theme

  var body: some View {
    let p = props
    M3EIcon(p.icon, size: CGFloat(p.size))
      .foregroundStyle(p.color ?? theme.colors.onSurfaceVariant)
      .frame(maxWidth: .infinity, maxHeight: .infinity)
      .accessibilityLabel(p.accessibilityLabel ?? "")
      .accessibilityHidden(p.accessibilityLabel == nil)
  }
}
