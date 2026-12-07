package com.m3e

import android.content.Context
import android.widget.FrameLayout
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.ReactContext
import com.facebook.react.bridge.WritableMap
import com.facebook.react.uimanager.UIManagerHelper
import com.facebook.react.uimanager.events.Event
import org.json.JSONObject

/**
 * The React Native view behind `<M3EView>`. Creates the Compose view named by the `component`
 * prop, feeds it the JSON props and theme, and forwards its events and measured size to JS.
 */
class M3EHostView(context: Context) : FrameLayout(context) {
  init {
    clipChildren = false
    clipToPadding = false
  }

  private var componentName: String? = null
  private var propsJson: String = "{}"
  private var themeJson: String = ""
  private var child: M3EBaseView<*>? = null
  private var lastSize: Pair<Double, Double>? = null

  private var driven: Double = NO_VALUE

  fun setComponent(name: String?) { componentName = name }
  fun setValue(value: Double) {
    driven = value
    child?.drivenValue?.value = if (value == NO_VALUE) null else value
  }

  /** Imperative command from a JS ref. */
  fun dispatchCommand(name: String, argsJson: String?) {
    val args = try {
      org.json.JSONArray(argsJson ?: "[]").let { a -> (0 until a.length()).map { a.get(it) } }
    } catch (_: Throwable) {
      emptyList()
    }
    child?.commands?.tryEmit(name to args)
  }
  fun setPropsJson(json: String?) { propsJson = json ?: "{}" }
  fun setThemeJson(json: String?) { themeJson = json ?: "" }

  /** Called once all props of an update are set. */
  fun commit() {
    val name = componentName ?: return
    val view = child ?: create(name)?.also { attach(it) } ?: return
    if (M3EThemeRegistry.assets == null) M3EThemeRegistry.assets = context.applicationContext.assets
    val themeId = M3EThemeRegistry.ensure(themeJson)
    bindTheme(view, themeId)
    view.drivenValue.value = if (driven == NO_VALUE) null else driven
    M3EPropBinder.apply(view.props, M3EJson.parse(propsJson), skip = setOf("themeId"))
  }

  private fun bindTheme(view: M3EBaseView<*>, id: Int) {
    val field = view.props.javaClass.declaredFields.firstOrNull { it.name == "themeId" } ?: return
    field.isAccessible = true
    @Suppress("UNCHECKED_CAST")
    val state = field.get(view.props) as androidx.compose.runtime.MutableState<Int>
    if (state.value != id) state.value = id
  }

  private fun create(name: String): M3EBaseView<*>? = when (name) {
    "ButtonView" -> ButtonView(context)
    "IconButtonView" -> IconButtonView(context)
    "FabView" -> FabView(context)
    "FabMenuView" -> FabMenuView(context)
    "SplitButtonView" -> SplitButtonView(context)
    "ButtonGroupView" -> ButtonGroupView(context)
    "MaterialShapeView" -> MaterialShapeView(context)
    "MenuView" -> MenuView(context)
    "LoadingIndicatorView" -> LoadingIndicatorView(context)
    "WavyProgressView" -> WavyProgressView(context)
    "IconView" -> IconView(context)
    "SwitchView" -> SwitchView(context)
    "CheckboxView" -> CheckboxView(context)
    "RadioButtonView" -> RadioButtonView(context)
    "SliderView" -> SliderView(context)
    "ChipView" -> ChipView(context)
    "TabsView" -> TabsView(context)
    "NavigationBarView" -> NavigationBarView(context)
    "NavigationRailView" -> NavigationRailView(context)
    "FloatingToolbarView" -> FloatingToolbarView(context)
    "DockedToolbarView" -> DockedToolbarView(context)
    "TopAppBarView" -> TopAppBarView(context)
    "CarouselView" -> CarouselView(context)
    else -> null
  }

  private fun attach(view: M3EBaseView<*>) {
    view.emitter = { name, payload -> dispatch("topM3EEvent", Arguments.createMap().apply {
      putString("name", name)
      putString("payload", JSONObject(payload).toString())
    }) }
    view.sizeReporter = { w, h ->
      val size = w to h
      if (size != lastSize) {
        lastSize = size
        dispatch("topM3ESize", Arguments.createMap().apply { putDouble("width", w); putDouble("height", h) })
      }
    }
    // Let shadows and press-scale animations draw outside the measured content bounds.
    view.clipChildren = false
    child = view
    addView(view, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
  }

  private fun dispatch(eventName: String, data: WritableMap) {
    val reactContext = context as? ReactContext ?: return
    val dispatcher = UIManagerHelper.getEventDispatcherForReactTag(reactContext, id) ?: return
    dispatcher.dispatchEvent(M3ENativeEvent(UIManagerHelper.getSurfaceId(reactContext), id, eventName, data))
  }

  // Fabric measures and lays out views before they are attached (e.g. a newly pushed screen), but a
  // Compose view cannot measure without a window recomposer. Skip the children until attached;
  // onAttachedToWindow runs the pass.
  override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
    if (isAttachedToWindow) return super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.getSize(heightMeasureSpec))
  }

  override fun onAttachedToWindow() {
    super.onAttachedToWindow()
    post(measureAndLayout)
  }

  // React Native lays this view out but never measures its children: do it here.
  override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
    if (!isAttachedToWindow) return
    val w = right - left
    val h = bottom - top
    child?.let {
      it.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY))
      it.layout(0, 0, w, h)
    }
  }

  private var layoutPending = false

  private val measureAndLayout = Runnable {
    layoutPending = false
    if (!isAttachedToWindow) return@Runnable
    measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY))
    layout(left, top, right, bottom)
  }

  // Compose requests layout when its content changes; RN would ignore that, so run a pass ourselves.
  override fun requestLayout() {
    super.requestLayout()
    @Suppress("SENSELESS_COMPARISON")
    // Coalesce: one pass per frame no matter how many times Compose asks.
    if (measureAndLayout != null && !layoutPending) {
      layoutPending = true
      post(measureAndLayout)
    }
  }
}

/** Sentinel for "no driven value" (codegen default of the `value` prop). */
const val NO_VALUE = -1000000.0

internal class M3ENativeEvent(
  surfaceId: Int,
  viewId: Int,
  private val name: String,
  private val data: WritableMap,
) : Event<M3ENativeEvent>(surfaceId, viewId) {
  override fun getEventName(): String = name

  // Every M3E event shares one name; coalescing would drop e.g. onItemPress when onDismiss follows.
  override fun canCoalesce(): Boolean = false
  override fun getEventData(): WritableMap = data
}
