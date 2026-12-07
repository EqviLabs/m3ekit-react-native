// React Native specifics: auto-sizing to content, visibility tracking and the themed root.
import SwiftUI
import UIKit

extension View {
  /// Measures the content on the auto-sized axes and reports the size to JS, which sizes the
  /// React Native view to match. Axes not auto-sized stretch to the frame RN gives the view.
  @ViewBuilder
  func m3eAutoSize(_ props: M3EBaseProps, axis: String) -> some View {
    switch axis {
    case "none":
      self.frame(maxWidth: .infinity, maxHeight: .infinity)
    case "vertical":
      self.frame(maxWidth: .infinity)
        .fixedSize(horizontal: false, vertical: true)
        .m3eMeasure { props.reportSize(width: -1, height: $0.height) }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
    case "horizontal":
      self.frame(maxHeight: .infinity)
        .fixedSize(horizontal: true, vertical: false)
        .m3eMeasure { props.reportSize(width: $0.width, height: -1) }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
    default:
      self.fixedSize()
        .m3eMeasure { props.reportSize(width: $0.width, height: $0.height) }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
    }
  }

  /// Calls `report` with this view's size now and whenever it changes.
  func m3eMeasure(_ report: @escaping (CGSize) -> Void) -> some View {
    background(GeometryReader { g in
      Color.clear
        .onAppear { report(g.size) }
        .m3eOnChange(of: g.size) { report($0) }
    })
  }

  /// Pauses the view's continuous animations while its RN host is off-screen.
  func m3eTrackVisibility(_ props: M3EBaseProps) -> some View {
    self
      .onAppear { M3EVisibilityMonitor.shared.register(props) }
      .onDisappear { M3EVisibilityMonitor.shared.unregister(props) }
  }
}

/// Applies the provider theme, the visibility pause and safe-area handling around a component.
struct M3ERoot<Content: View>: View {
  @ObservedObject var props: M3EBaseProps
  let content: Content

  var body: some View {
    Group {
      if let theme = props.theme {
        content.m3eTheme(theme)
      } else {
        content
      }
    }
    .environment(\.m3eAnimationPaused, !props.isOnScreen)
    // UIKit-hosted SwiftUI has no Scene, so scenePhase would read as background and pause every
    // continuous animation. Visibility and app state are tracked by M3EVisibilityMonitor instead.
    .environment(\.scenePhase, .active)
    .m3eTrackVisibility(props)
    .ignoresSafeArea()
  }
}

/// Polls (4 Hz, cheap) whether registered views are on-screen so continuous animations
/// (loaders, wavy progress, spinning shapes) stop costing CPU when scrolled away.
final class M3EVisibilityMonitor {
  static let shared = M3EVisibilityMonitor()
  private final class WeakProps { weak var props: M3EBaseProps?; init(_ p: M3EBaseProps) { props = p } }
  private var entries: [ObjectIdentifier: WeakProps] = [:]
  private var timer: Timer?
  private var appActive = true

  private init() {
    NotificationCenter.default.addObserver(forName: UIApplication.didEnterBackgroundNotification, object: nil, queue: .main) { [weak self] _ in
      self?.appActive = false; self?.tick()
    }
    NotificationCenter.default.addObserver(forName: UIApplication.willEnterForegroundNotification, object: nil, queue: .main) { [weak self] _ in
      self?.appActive = true; self?.tick()
    }
  }

  func register(_ props: M3EBaseProps) {
    entries[ObjectIdentifier(props)] = WeakProps(props)
    if timer == nil {
      let t = Timer(timeInterval: 0.25, repeats: true) { [weak self] _ in self?.tick() }
      RunLoop.main.add(t, forMode: .common) // keep ticking while scrolling
      timer = t
    }
    DispatchQueue.main.async { self.tick() }
  }

  func unregister(_ props: M3EBaseProps) {
    entries.removeValue(forKey: ObjectIdentifier(props))
  }

  private func tick() {
    entries = entries.filter { $0.value.props != nil }
    if entries.isEmpty { timer?.invalidate(); timer = nil; return }
    for entry in entries.values {
      guard let props = entry.props else { continue }
      var visible = appActive
      if visible, let view = props.hostingView {
        if let window = view.window, !view.isHidden, view.alpha > 0.01 {
          let frame = view.convert(view.bounds, to: window)
          visible = frame.intersects(window.bounds.insetBy(dx: -40, dy: -40))
        } else {
          visible = false
        }
      }
      if props.isOnScreen != visible { props.isOnScreen = visible }
    }
  }
}

/// Parsed provider themes, one per distinct theme JSON.
enum M3EThemeCache {
  private static var cache: [String: M3ETheme] = [:]

  static func theme(json: String) -> M3ETheme? {
    guard !json.isEmpty else { return nil }
    if let hit = cache[json] { return hit }
    let raw = (try? JSONSerialization.jsonObject(with: Data(json.utf8))) as? [String: Any] ?? [:]
    let theme = M3ETheme.from(json: raw)
    if cache.count > 32 { cache.removeAll() }
    cache[json] = theme
    return theme
  }
}
