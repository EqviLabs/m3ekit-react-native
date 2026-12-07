package com.m3e

import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.ViewManagerDelegate
import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.viewmanagers.M3EViewManagerDelegate
import com.facebook.react.viewmanagers.M3EViewManagerInterface

/** Fabric view manager for `<M3EView>` (codegen spec: src/specs/M3EViewNativeComponent.ts). */
@ReactModule(name = M3EViewManager.NAME)
class M3EViewManager : SimpleViewManager<M3EHostView>(), M3EViewManagerInterface<M3EHostView> {
  private val delegate = M3EViewManagerDelegate(this)

  override fun getDelegate(): ViewManagerDelegate<M3EHostView> = delegate

  override fun getName(): String = NAME

  override fun createViewInstance(context: ThemedReactContext): M3EHostView = M3EHostView(context)

  @ReactProp(name = "component")
  override fun setComponent(view: M3EHostView, value: String?) = view.setComponent(value)

  @ReactProp(name = "props")
  override fun setProps(view: M3EHostView, value: String?) = view.setPropsJson(value)

  @ReactProp(name = "theme")
  override fun setTheme(view: M3EHostView, value: String?) = view.setThemeJson(value)

  @ReactProp(name = "value", defaultDouble = NO_VALUE)
  override fun setValue(view: M3EHostView, value: Double) = view.setValue(value)

  override fun dispatch(view: M3EHostView, name: String, args: String) = view.dispatchCommand(name, args)

  override fun receiveCommand(view: M3EHostView, commandId: String, args: com.facebook.react.bridge.ReadableArray?) {
    delegate.receiveCommand(view, commandId, args)
  }

  override fun onAfterUpdateTransaction(view: M3EHostView) {
    super.onAfterUpdateTransaction(view)
    view.commit()
  }

  override fun getExportedCustomDirectEventTypeConstants(): Map<String, Any> = mapOf(
    "topM3EEvent" to mapOf("registrationName" to "onM3EEvent"),
    "topM3ESize" to mapOf("registrationName" to "onM3ESize"),
  )

  companion object {
    const val NAME = "M3EView"
  }
}
