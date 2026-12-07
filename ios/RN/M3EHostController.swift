import SwiftUI
import UIKit

/// Owns the SwiftUI view behind one `<M3EView>`: creates it for the `component` prop, loads the
/// JSON props and theme into it, and forwards its events and measured size to the component view.
@objc(M3EHostController)
public final class M3EHostController: NSObject {
  /// Sentinel for "no driven value" (codegen default of the `value` prop).
  @objc public static let noValue: Double = -1_000_000

  private weak var view: UIView?
  private var component: String?
  private var props: M3EBaseProps?
  private var host: UIHostingController<AnyView>?
  private var lastProps: String?
  private var lastTheme: String?

  /// (event name, JSON payload)
  @objc public var onEvent: ((String, String) -> Void)?
  /// (width, height) in points; -1 for an axis that is not auto-sized.
  @objc public var onSize: ((Double, Double) -> Void)?

  @objc public init(view: UIView) {
    self.view = view
    super.init()
  }

  @objc public func update(component: String, props json: String, theme: String, value: Double) {
    if component != self.component {
      mount(component)
      lastProps = nil
      lastTheme = nil
    }
    guard let props else { return }
    props.drivenValue = value == Self.noValue ? nil : value
    guard json != lastProps || theme != lastTheme else { return }
    lastProps = json
    lastTheme = theme
    let raw = (try? JSONSerialization.jsonObject(with: Data(json.utf8))) as? [String: Any] ?? [:]
    props.load(raw, theme: M3EThemeCache.theme(json: theme))
  }

  /// Imperative command from a JS ref (`dispatch(name, argsJSON)`).
  @objc public func command(_ name: String, args json: String) {
    let args = (try? JSONSerialization.jsonObject(with: Data(json.utf8))) as? [Any] ?? []
    props?.commands.send((name: name, args: args))
  }

  @objc public func layout() {
    guard let view, let host else { return }
    host.view.frame = view.bounds
  }

  private func mount(_ name: String) {
    host?.view.removeFromSuperview()
    host = nil
    props = nil
    component = name
    guard let make = M3EComponents.registry[name] else { return }
    make(self)
  }

  func attach<V: M3EComponentView>(_: V.Type) {
    guard let view else { return }
    let props = V.Props()
    props.hostingView = view
    props.onEvent = { [weak self] name, payload in
      let data = (try? JSONSerialization.data(withJSONObject: payload)) ?? Data("{}".utf8)
      self?.onEvent?(name, String(decoding: data, as: UTF8.self))
    }
    props.onSize = { [weak self] w, h in self?.onSize?(w, h) }
    let host = UIHostingController(rootView: AnyView(M3ERoot(props: props, content: V(props: props))))
    host.view.backgroundColor = .clear
    host.safeAreaRegions = []
    host.view.frame = view.bounds
    host.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
    view.addSubview(host.view)
    self.props = props
    self.host = host
  }
}
