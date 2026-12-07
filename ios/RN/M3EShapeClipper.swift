import QuartzCore
import SwiftUI
import UIKit

/// Masks a UIView (and its React Native children) to an M3E shape; morphs with a spring when the
/// shape changes.
@objc(M3EShapeClipper)
public final class M3EShapeClipper: NSObject {
  private weak var view: UIView?
  private let mask = CAShapeLayer()
  private var shape: M3EShape = .circle
  private var from: M3EShape = .circle
  private var rotation: Double = 0
  private var progress: Double = 1
  private var start: CFTimeInterval = 0
  private var link: CADisplayLink?
  private let spring = SpringCurve(dampingRatio: 0.8, stiffness: 380)
  private lazy var duration = spring.duration(visibilityThreshold: 0.01)

  @objc public init(view: UIView) {
    self.view = view
    super.init()
    mask.fillColor = UIColor.black.cgColor
    view.layer.mask = mask
  }

  @objc public func update(shape name: String, rotation: Double) {
    let next = M3EShape(rawValue: name) ?? .circle
    self.rotation = rotation
    if next != shape {
      // Start from wherever the current morph is.
      from = progress >= 1 ? shape : from
      shape = next
      progress = 0
      start = CACurrentMediaTime()
      if link == nil {
        let l = CADisplayLink(target: self, selector: #selector(tick))
        l.add(to: .main, forMode: .common)
        link = l
      }
    }
    redraw()
  }

  @objc public func layout() {
    redraw()
  }

  /// React Native resets `layer.mask` when it recomputes borders/clipping; put ours back.
  @objc public func reapplyMask() {
    guard let view, view.layer.mask !== mask else { return }
    view.layer.mask = mask
  }

  @objc private func tick() {
    let t = CACurrentMediaTime() - start
    if t >= duration {
      progress = 1
      link?.invalidate()
      link = nil
    } else {
      progress = spring.value(t)
    }
    redraw()
  }

  private func redraw() {
    guard let view else { return }
    if view.layer.mask !== mask { view.layer.mask = mask }
    let rect = view.bounds
    mask.frame = rect
    let path: Path = progress >= 1
      ? shape.path(in: rect)
      : MorphShape(morph: Morph(from.polygon, shape.polygon), progress: progress).path(in: rect)
    var t = CGAffineTransform(translationX: rect.midX, y: rect.midY)
      .rotated(by: rotation * .pi / 180)
      .translatedBy(x: -rect.midX, y: -rect.midY)
    CATransaction.begin()
    CATransaction.setDisableActions(true)
    mask.path = path.cgPath.copy(using: &t)
    CATransaction.commit()
  }

  deinit { link?.invalidate() }
}
