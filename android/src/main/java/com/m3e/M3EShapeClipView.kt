package com.m3e

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.view.animation.OvershootInterpolator
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.ViewGroupManager
import com.facebook.react.uimanager.ViewManagerDelegate
import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.viewmanagers.M3EShapeClipViewManagerDelegate
import com.facebook.react.viewmanagers.M3EShapeClipViewManagerInterface
import com.facebook.react.views.view.ReactViewGroup

/** An RN container whose content (background and children) is clipped to an M3E shape. */
class M3EShapeClipView(context: Context) : ReactViewGroup(context) {
  private var shape: RoundedPolygon = materialShape("circle").normalized()
  private var from: RoundedPolygon? = null
  private var progress = 1f
  private var rotation = 0f
  private var shapeName = "circle"
  private val path = Path()
  private val matrix = Matrix()
  private val eraser = Paint(Paint.ANTI_ALIAS_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT) }
  private var animator: ValueAnimator? = null

  init {
    setWillNotDraw(false)
  }

  fun setShape(name: String) {
    if (name == shapeName) return
    shapeName = name
    val next = materialShape(name).normalized()
    from = currentPolygonForMorph()
    shape = next
    animator?.cancel()
    animator = ValueAnimator.ofFloat(0f, 1f).apply {
      duration = 450
      interpolator = OvershootInterpolator(1.1f)
      addUpdateListener {
        progress = it.animatedValue as Float
        invalidate()
      }
      start()
    }
  }

  private fun currentPolygonForMorph(): RoundedPolygon = shape

  fun setShapeRotation(degrees: Float) {
    rotation = degrees
    invalidate()
  }

  private fun buildPath() {
    path.rewind()
    val start = from
    if (progress < 1f && start != null) Morph(start, shape).toPath(progress, path) else shape.toPath(path)
    matrix.reset()
    matrix.setScale(width.toFloat(), height.toFloat())
    matrix.postRotate(rotation, width / 2f, height / 2f)
    path.transform(matrix)
    path.fillType = Path.FillType.INVERSE_WINDING
  }

  override fun draw(canvas: Canvas) {
    if (width == 0 || height == 0) return super.draw(canvas)
    buildPath()
    // Draw everything into a layer, then erase outside the shape with an anti-aliased edge.
    val save = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
    super.draw(canvas)
    canvas.drawPath(path, eraser)
    canvas.restoreToCount(save)
  }
}

@ReactModule(name = M3EShapeClipViewManager.NAME)
class M3EShapeClipViewManager : ViewGroupManager<M3EShapeClipView>(), M3EShapeClipViewManagerInterface<M3EShapeClipView> {
  private val delegate = M3EShapeClipViewManagerDelegate(this)

  override fun getDelegate(): ViewManagerDelegate<M3EShapeClipView> = delegate

  override fun getName(): String = NAME

  override fun createViewInstance(context: ThemedReactContext): M3EShapeClipView = M3EShapeClipView(context)

  @ReactProp(name = "shape")
  override fun setShape(view: M3EShapeClipView, value: String?) = view.setShape(value ?: "circle")

  @ReactProp(name = "shapeRotation", defaultDouble = 0.0)
  override fun setShapeRotation(view: M3EShapeClipView, value: Double) = view.setShapeRotation(value.toFloat())

  companion object {
    const val NAME = "M3EShapeClipView"
  }
}
