// React Native glue: JSON props → typed fields, events back to JS. The views themselves come
// from the Swift package (ios/M3EKit, synced from swift/Sources/M3EKit).
import Combine
import SwiftUI
import UIKit

// MARK: - Decoding JS values

/// A type that can be read from a JSON value sent by JS. `nil` means "use the default".
protocol M3EDecodable {
  static func m3eDecode(_ value: Any) -> Self?
}

extension String: M3EDecodable {
  static func m3eDecode(_ value: Any) -> String? { value as? String }
}

extension Bool: M3EDecodable {
  static func m3eDecode(_ value: Any) -> Bool? { (value as? NSNumber)?.boolValue }
}

extension Double: M3EDecodable {
  static func m3eDecode(_ value: Any) -> Double? { (value as? NSNumber)?.doubleValue }
}

extension Int: M3EDecodable {
  static func m3eDecode(_ value: Any) -> Int? { (value as? NSNumber)?.intValue }
}

extension Color: M3EDecodable {
  /// JS sends colors as `#RRGGBBAA` (see `useColorResolver`).
  static func m3eDecode(_ value: Any) -> Color? { (value as? String).flatMap { Color(m3eString: $0) } }
}

extension Optional: M3EDecodable where Wrapped: M3EDecodable {
  static func m3eDecode(_ value: Any) -> Wrapped?? {
    if value is NSNull { return .some(nil) }
    return Wrapped.m3eDecode(value).map { .some($0) }
  }
}

extension Array: M3EDecodable where Element: M3EDecodable {
  static func m3eDecode(_ value: Any) -> [Element]? {
    (value as? [Any]).map { $0.compactMap { Element.m3eDecode($0) } }
  }
}

/// A nested prop object (menu items, overrides, ...) whose `@Field`s are read from a JS object.
protocol Record: M3EDecodable {
  init()
}

extension Record {
  static func m3eDecode(_ value: Any) -> Self? {
    guard let raw = value as? [String: Any] else { return nil }
    let record = Self()
    M3EFields.load(record, raw)
    return record
  }
}

// MARK: - @Field

private final class M3EBox<T> {
  var value: T
  init(_ value: T) { self.value = value }
}

protocol M3EFieldLoadable {
  func load(_ raw: [String: Any])
}

/// A prop read from the JS props object by `key`. Missing keys fall back to the declared default.
@propertyWrapper
struct Field<T: M3EDecodable>: M3EFieldLoadable {
  let key: String
  private let defaultValue: T
  private let box: M3EBox<T>

  init(wrappedValue: T, _ key: String) {
    self.key = key
    defaultValue = wrappedValue
    box = M3EBox(wrappedValue)
  }

  /// `@Field("color") var color: Color?` — optional props default to nil.
  init<W>(_ key: String) where T == W? {
    self.init(wrappedValue: nil, key)
  }

  var wrappedValue: T { box.value }

  func load(_ raw: [String: Any]) {
    box.value = raw[key].flatMap { T.m3eDecode($0) } ?? defaultValue
  }
}

enum M3EFields {
  /// Loads every `@Field` of `subject` (including superclass fields) from `raw`.
  static func load(_ subject: Any, _ raw: [String: Any]) {
    var mirror: Mirror? = Mirror(reflecting: subject)
    while let m = mirror {
      for child in m.children {
        (child.value as? M3EFieldLoadable)?.load(raw)
      }
      mirror = m.superclassMirror
    }
  }
}

// MARK: - Events

/// `lazy var onPress = EventDispatcher(self, "onPress")`, then `props.onPress(["index": 1])`.
struct EventDispatcher {
  private weak var owner: M3EBaseProps?
  private let name: String

  init(_ owner: M3EBaseProps, _ name: String) {
    self.owner = owner
    self.name = name
  }

  func callAsFunction(_ payload: [String: Any] = [:]) {
    owner?.emit(name, payload)
  }
}

// MARK: - Overrides

/// JSON form of `M3EOverrides` (the per-instance escape hatch from tokens).
struct RNOverrides: Record {
  @Field("containerColor") var containerColor: Color?
  @Field("contentColor") var contentColor: Color?
  @Field("checkedContainerColor") var checkedContainerColor: Color?
  @Field("checkedContentColor") var checkedContentColor: Color?
  @Field("borderColor") var borderColor: Color?
  @Field("borderWidth") var borderWidth: Double?
  @Field("cornerRadius") var cornerRadius: Double?
  @Field("pressedCornerRadius") var pressedCornerRadius: Double?
  @Field("checkedCornerRadius") var checkedCornerRadius: Double?
  @Field("height") var height: Double?
  @Field("paddingHorizontal") var paddingHorizontal: Double?
  @Field("iconSize") var iconSize: Double?
  @Field("iconSpacing") var iconSpacing: Double?
  @Field("fontSize") var fontSize: Double?
  @Field("fontWeight") var fontWeight: String?
  @Field("fontFamily") var fontFamily: String?
  @Field("letterSpacing") var letterSpacing: Double?
  @Field("elevation") var elevation: Double?
  @Field("gap") var gap: Double?

  var value: M3EOverrides {
    func f(_ d: Double?) -> CGFloat? { d.map { CGFloat($0) } }
    return M3EOverrides(
      containerColor: containerColor, contentColor: contentColor,
      checkedContainerColor: checkedContainerColor, checkedContentColor: checkedContentColor,
      borderColor: borderColor, borderWidth: f(borderWidth),
      cornerRadius: f(cornerRadius), pressedCornerRadius: f(pressedCornerRadius), checkedCornerRadius: f(checkedCornerRadius),
      height: f(height), paddingHorizontal: f(paddingHorizontal), iconSize: f(iconSize), iconSpacing: f(iconSpacing),
      fontSize: f(fontSize), fontWeight: fontWeight.map(M3ETextStyle.weight), fontFamily: fontFamily,
      letterSpacing: f(letterSpacing), elevation: f(elevation), gap: f(gap)
    )
  }
}

// MARK: - Base props

/// Base props shared by every M3E view. The host fills them from the JSON props sent by JS.
class M3EBaseProps: ObservableObject {
  /// The React Native view hosting this SwiftUI view. Used for visibility and menu anchoring.
  weak var hostingView: UIView?
  /// False while the view is off-screen or the app is backgrounded; continuous animations pause.
  var isOnScreen: Bool = true { willSet { if newValue != isOnScreen { objectWillChange.send() } } }
  /// Theme from the nearest `<M3EProvider>`; nil = baseline following system light/dark.
  var theme: M3ETheme?
  /// A continuously driven value (`Animated.Value` / Reanimated) for components that support one,
  /// e.g. progress. Nil when the component's JSON prop applies.
  var drivenValue: Double? { willSet { if newValue != drivenValue { objectWillChange.send() } } }
  /// Imperative commands from JS refs (`open`, `scrollTo`, ...).
  let commands = PassthroughSubject<(name: String, args: [Any]), Never>()

  /// "both" | "vertical" | "horizontal" | "none". Which axes report their size to JS.
  @Field("autoSize") var autoSize: String = "both"
  @Field("testID") var testID: String?
  @Field("accessibilityLabel") var accessibilityLabel: String?
  /// Per-instance escape hatch from tokens (colors, sizing, radius, typography).
  @Field("overrides") var rawOverrides: RNOverrides = RNOverrides()

  var overrides: M3EOverrides { rawOverrides.value }

  var onEvent: ((String, [String: Any]) -> Void)?
  var onSize: ((Double, Double) -> Void)?
  private var lastSize: CGSize?

  required init() {}

  func load(_ raw: [String: Any], theme: M3ETheme?) {
    objectWillChange.send()
    self.theme = theme
    M3EFields.load(self, raw)
  }

  func emit(_ name: String, _ payload: [String: Any] = [:]) {
    onEvent?(name, payload)
  }

  func reportSize(width: CGFloat, height: CGFloat) {
    let size = CGSize(width: width, height: height)
    guard size != lastSize else { return }
    lastSize = size
    onSize?(Double(width), Double(height))
  }
}

/// A SwiftUI view the host can create from its props.
protocol M3EComponentView: View {
  associatedtype Props: M3EBaseProps
  init(props: Props)
}
