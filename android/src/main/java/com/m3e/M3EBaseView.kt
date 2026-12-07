package com.m3e

import android.content.Context
import android.graphics.Rect
import android.view.HapticFeedbackConstants
import android.view.ViewTreeObserver
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.AbstractComposeView
import androidx.compose.ui.platform.LocalDensity

/**
 * Base for every M3E Android view: a Compose view wrapped in the active theme that reports its
 * content size to JS, which sizes the React Native view to match (see `M3ENativeView.tsx`).
 */
abstract class M3EBaseView<P : ComposeProps>(context: Context) : AbstractComposeView(context) {
  abstract val props: P

  /** Set by [M3EHostView]: sends a named event with a payload to JS. */
  internal var emitter: (String, Map<String, Any?>) -> Unit = { _, _ -> }

  /** Set by [M3EHostView]: content size in dp; a negative axis means "not measured". */
  internal var sizeReporter: (Double, Double) -> Unit = { _, _ -> }

  /** Continuously driven value from the `value` prop (Animated / Reanimated); null when not driven. */
  val drivenValue = mutableStateOf<Double?>(null)

  /** Imperative commands from JS refs (`open`, `expand`, ...). */
  val commands = kotlinx.coroutines.flow.MutableSharedFlow<Pair<String, List<Any?>>>(extraBufferCapacity = 8)

  /** False while scrolled off-screen / detached; continuous animations stop composing. */
  val isOnScreen = mutableStateOf(true)
  private val visibleRect = Rect()
  private val scrollListener = ViewTreeObserver.OnScrollChangedListener { updateVisibility() }
  private val layoutListener = ViewTreeObserver.OnGlobalLayoutListener { updateVisibility() }

  private fun updateVisibility() {
    val visible = isAttachedToWindow && isShown && getGlobalVisibleRect(visibleRect)
    if (isOnScreen.value != visible) isOnScreen.value = visible
  }

  override fun onAttachedToWindow() {
    super.onAttachedToWindow()
    viewTreeObserver.addOnScrollChangedListener(scrollListener)
    viewTreeObserver.addOnGlobalLayoutListener(layoutListener)
    post { updateVisibility() }
  }

  override fun onDetachedFromWindow() {
    viewTreeObserver.removeOnScrollChangedListener(scrollListener)
    viewTreeObserver.removeOnGlobalLayoutListener(layoutListener)
    isOnScreen.value = false
    super.onDetachedFromWindow()
  }

  fun haptic() {
    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
  }

  @Composable
  abstract fun ComposableScope.Content()

  @Composable
  override fun Content() {
    with(ComposableScope) { Content() }
  }

  /**
   * Wraps content in the theme and measures it. `autoSize` is "both" | "vertical" | "horizontal" |
   * "none" (or "measured" / "measuredStart" for layouts anchored bottom-end / top-start).
   * The content is measured unbounded on the auto-sized axes and the size is sent to JS.
   */
  @Composable
  fun Themed(themeId: Int, autoSize: String, content: @Composable (Modifier) -> Unit) {
    M3EThemed(themeId) {
      val density = LocalDensity.current.density.toDouble()
      when (autoSize) {
        "none" -> content(Modifier.fillMaxSize())
        "vertical" -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) {
          Box(
            Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true)
              .onSizeChanged { sizeReporter(-1.0, it.height / density) }
          ) { content(Modifier.fillMaxWidth()) }
        }
        "horizontal" -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) {
          Box(
            Modifier.fillMaxHeight().wrapContentWidth(Alignment.Start, unbounded = true)
              .onSizeChanged { sizeReporter(it.width / density, -1.0) }
          ) { content(Modifier.fillMaxHeight()) }
        }
        else -> {
          val align = if (autoSize == "measured") Alignment.BottomEnd else Alignment.TopStart
          Box(Modifier.fillMaxSize(), contentAlignment = align) {
            Box(
              Modifier
                .wrapContentSize(align, unbounded = true)
                .onSizeChanged { sizeReporter(it.width / density, it.height / density) }
            ) { content(Modifier) }
          }
        }
      }
    }
  }
}
