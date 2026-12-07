@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.m3e

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ElevatedToggleButton
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedToggleButton
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph

// MARK: - SplitButton

data class SplitButtonProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("both"),
  val label: MutableState<String> = mutableStateOf(""),
  val icon: MutableState<String?> = mutableStateOf(null),
  val trailingIcon: MutableState<String> = mutableStateOf("keyboard_arrow_down"),
  val size: MutableState<String> = mutableStateOf("s"),
  val variant: MutableState<String> = mutableStateOf("filled"),
  val expanded: MutableState<Boolean> = mutableStateOf(false),
  val disabled: MutableState<Boolean> = mutableStateOf(false),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
  val menuItems: MutableState<List<M3EMenuItem>?> = mutableStateOf(null),
  val menuOverrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class SplitButtonView(context: Context) : M3EBaseView<SplitButtonProps>(context) {
  override val props = SplitButtonProps()
  private val onM3EPress by EventDispatcher<Map<String, Any?>>()
  private val onM3ETrailingPress by EventDispatcher<Map<String, Any?>>()
  private val onMenuItemPress by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, if (props.autoSize.value == "both") "measured" else props.autoSize.value) { fill ->
      val o = props.overrides.value
      val tokenHeight = buttonHeight(props.size.value)
      val height = o.heightOr(tokenHeight)
      val enabled = !props.disabled.value
      var menuOpen by remember { mutableStateOf(false) }
      val expanded = props.expanded.value || menuOpen
      val onLead = {
        if (props.haptics.value) haptic()
        onM3EPress(mapOf())
      }
      val onTrail: (Boolean) -> Unit = {
        if (props.haptics.value) haptic()
        onM3ETrailingPress(mapOf("expanded" to it))
        if (!props.menuItems.value.isNullOrEmpty()) menuOpen = it
      }
      val rotation by animateFloatAsState(if (expanded) 180f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec())
      val leadShapes = SplitButtonDefaults.leadingButtonShapesFor(tokenHeight)
      val trailShapes = SplitButtonDefaults.trailingButtonShapesFor(tokenHeight)
      val leadPadding = o.padding(SplitButtonDefaults.leadingButtonContentPaddingFor(tokenHeight))
      val trailPadding = o.padding(SplitButtonDefaults.trailingButtonContentPaddingFor(tokenHeight))
      val iconSize = o.iconSizeOr(ButtonDefaults.iconSizeFor(tokenHeight))
      val leadContent: @Composable () -> Unit = {
        props.icon.value?.let { M3EIcon(it, iconSize); Spacer(Modifier.width(o.iconSpacingOr(ButtonDefaults.iconSpacingFor(tokenHeight)))) }
        Text(props.label.value, style = o.text(ButtonDefaults.textStyleFor(tokenHeight)))
      }
      fun bc(d: androidx.compose.material3.ButtonColors) = d.copy(containerColor = o.container ?: d.containerColor, contentColor = o.content ?: d.contentColor)
      val border = o.border(null, MaterialTheme.colorScheme.outline)
      val trailContent: @Composable () -> Unit = {
        androidx.compose.material3.Icon(
          M3EIcons.resolve(props.trailingIcon.value),
          contentDescription = "More options",
          modifier = Modifier.graphicsLayer { rotationZ = rotation },
        )
      }
      val m = Modifier.heightIn(min = height)
      Box(fill) {
      SplitButtonLayout(
        spacing = o.gapOr(SplitButtonDefaults.Spacing),
        leadingButton = {
          when (props.variant.value) {
            "tonal" -> SplitButtonDefaults.TonalLeadingButton(onClick = onLead, modifier = m, enabled = enabled, shapes = leadShapes, colors = bc(ButtonDefaults.filledTonalButtonColors()), border = border ?: null, contentPadding = leadPadding) { leadContent() }
            "outlined" -> SplitButtonDefaults.OutlinedLeadingButton(onClick = onLead, modifier = m, enabled = enabled, shapes = leadShapes, colors = bc(ButtonDefaults.outlinedButtonColors()), border = border ?: ButtonDefaults.outlinedButtonBorder(enabled), contentPadding = leadPadding) { leadContent() }
            "elevated" -> SplitButtonDefaults.ElevatedLeadingButton(onClick = onLead, modifier = m, enabled = enabled, shapes = leadShapes, colors = bc(ButtonDefaults.elevatedButtonColors()), border = border ?: null, contentPadding = leadPadding) { leadContent() }
            else -> SplitButtonDefaults.LeadingButton(onClick = onLead, modifier = m, enabled = enabled, shapes = leadShapes, colors = bc(ButtonDefaults.buttonColors()), border = border, contentPadding = leadPadding) { leadContent() }
          }
        },
        trailingButton = {
          when (props.variant.value) {
            "tonal" -> SplitButtonDefaults.TonalTrailingButton(checked = expanded, onCheckedChange = onTrail, modifier = m, enabled = enabled, shapes = trailShapes, colors = bc(ButtonDefaults.filledTonalButtonColors()), border = border ?: null, contentPadding = trailPadding) { trailContent() }
            "outlined" -> SplitButtonDefaults.OutlinedTrailingButton(checked = expanded, onCheckedChange = onTrail, modifier = m, enabled = enabled, shapes = trailShapes, colors = bc(ButtonDefaults.outlinedButtonColors()), border = border ?: ButtonDefaults.outlinedButtonBorder(enabled), contentPadding = trailPadding) { trailContent() }
            "elevated" -> SplitButtonDefaults.ElevatedTrailingButton(checked = expanded, onCheckedChange = onTrail, modifier = m, enabled = enabled, shapes = trailShapes, colors = bc(ButtonDefaults.elevatedButtonColors()), border = border ?: null, contentPadding = trailPadding) { trailContent() }
            else -> SplitButtonDefaults.TrailingButton(checked = expanded, onCheckedChange = onTrail, modifier = m, enabled = enabled, shapes = trailShapes, colors = bc(ButtonDefaults.buttonColors()), border = border, contentPadding = trailPadding) { trailContent() }
          }
        },
      )
      props.menuItems.value?.takeIf { it.isNotEmpty() }?.let { items ->
        M3EDropdownMenu(menuOpen, items, props.menuOverrides.value, onDismiss = { menuOpen = false }) { index ->
          menuOpen = false
          onMenuItemPress(mapOf("index" to index))
        }
      }
      }
    }
  }
}

// MARK: - ButtonGroup

class ButtonGroupItem : Record {
  @Field var label: String = ""
  @Field var icon: String? = null
  @Field var checkedIcon: String? = null
  @Field var disabled: Boolean = false
}

data class ButtonGroupProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("both"),
  val items: MutableState<List<ButtonGroupItem>> = mutableStateOf(emptyList()),
  val selected: MutableState<List<Int>> = mutableStateOf(emptyList()),
  val selectionMode: MutableState<String> = mutableStateOf("single"),
  val type: MutableState<String> = mutableStateOf("connected"),
  val size: MutableState<String> = mutableStateOf("s"),
  val variant: MutableState<String> = mutableStateOf("filled"),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class ButtonGroupView(context: Context) : M3EBaseView<ButtonGroupProps>(context) {
  override val props = ButtonGroupProps()
  private val onSelectionChange by EventDispatcher<Map<String, Any?>>()
  private val onItemPress by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      var selected by remember(props.selected.value) { mutableStateOf(props.selected.value.toSet()) }
      val items = props.items.value
      val connected = props.type.value == "connected"
      val o = props.overrides.value
      val tokenHeight = buttonHeight(props.size.value)
      val height = o.heightOr(tokenHeight)
      val stretch = props.autoSize.value != "both"
      fun tc(d: androidx.compose.material3.ToggleButtonColors) = d.copy(
        containerColor = o.container ?: androidx.compose.ui.graphics.Color.Unspecified, contentColor = o.content ?: androidx.compose.ui.graphics.Color.Unspecified,
        checkedContainerColor = o.checkedContainer ?: androidx.compose.ui.graphics.Color.Unspecified, checkedContentColor = o.checkedContent ?: androidx.compose.ui.graphics.Color.Unspecified,
      )
      Row(
        modifier = fill,
        horizontalArrangement = Arrangement.spacedBy(o.gapOr(if (connected) ButtonGroupDefaults.ConnectedSpaceBetween else 12.dp)),
      ) {
        items.forEachIndexed { index, item ->
          val checked = index in selected
          val onChange: (Boolean) -> Unit = {
            if (props.haptics.value) haptic()
            val next = when (props.selectionMode.value) {
              "multi" -> if (checked) selected - index else selected + index
              "single" -> setOf(index)
              else -> selected
            }
            if (props.selectionMode.value != "none") {
              selected = next
              onSelectionChange(mapOf("selected" to next.sorted()))
            }
            onItemPress(mapOf("index" to index))
          }
          val shapes0 = when {
            !connected -> ToggleButtonDefaults.shapesFor(tokenHeight)
            items.size == 1 -> ToggleButtonDefaults.shapesFor(tokenHeight)
            index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
            index == items.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
          }
          val shapes = if (o.hasShape) androidx.compose.material3.ToggleButtonShapes(o.shape(shapes0.shape), o.pressedShape(shapes0.pressedShape), o.checkedShape(shapes0.checkedShape)) else shapes0
          val m = (if (stretch && connected) Modifier.weight(1f) else Modifier).heightIn(min = height)
          val content: @Composable () -> Unit = {
            val icon = if (checked) item.checkedIcon ?: item.icon else item.icon
            icon?.let { M3EIcon(it, o.iconSizeOr(ButtonDefaults.iconSizeFor(tokenHeight))) }
            if (icon != null && item.label.isNotEmpty()) Spacer(Modifier.width(o.iconSpacingOr(ButtonDefaults.iconSpacingFor(tokenHeight))))
            if (item.label.isNotEmpty()) Text(item.label, style = o.text(ButtonDefaults.textStyleFor(tokenHeight)), maxLines = 1)
          }
          val padding = o.padding(ButtonDefaults.contentPaddingFor(tokenHeight))
          val border = o.border(null, MaterialTheme.colorScheme.outline)
          when (props.variant.value) {
            "tonal" -> FilledTonalToggleButton(checked = checked, onCheckedChange = onChange, modifier = m, enabled = !item.disabled, shapes = shapes, colors = tc(androidx.compose.material3.FilledTonalToggleButtonDefaults.colors()), border = border, contentPadding = padding) { content() }
            "elevated" -> ElevatedToggleButton(checked = checked, onCheckedChange = onChange, modifier = m, enabled = !item.disabled, shapes = shapes, colors = tc(androidx.compose.material3.ElevatedToggleButtonDefaults.colors()), border = border, contentPadding = padding) { content() }
            "outlined" -> OutlinedToggleButton(checked = checked, onCheckedChange = onChange, modifier = m, enabled = !item.disabled, shapes = shapes, colors = tc(androidx.compose.material3.OutlinedToggleButtonDefaults.colors()), border = border ?: if (checked) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), contentPadding = padding) { content() }
            else -> ToggleButton(checked = checked, onCheckedChange = onChange, modifier = m, enabled = !item.disabled, shapes = shapes, colors = tc(ToggleButtonDefaults.colors()), border = border, contentPadding = padding) { content() }
          }
        }
      }
    }
  }
}

// MARK: - MaterialShape

/** A Compose Shape that draws a Morph at a given progress, centered and scaled to the bounds. */
private class MorphShape(private val morph: Morph, private val progress: Float) : Shape {
  override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
    val path = morph.toPath(progress, Path())
    path.transform(Matrix().apply { scale(size.width, size.height) })
    val b = path.getBounds()
    path.translate(androidx.compose.ui.geometry.Offset(size.width / 2 - b.center.x, size.height / 2 - b.center.y))
    return Outline.Generic(path)
  }
}

data class MaterialShapeProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val shape: MutableState<String> = mutableStateOf("circle"),
  val color: MutableState<String?> = mutableStateOf(null),
  val rotation: MutableState<Double> = mutableStateOf(0.0),
  val spinDuration: MutableState<Double> = mutableStateOf(0.0),
  val motion: MutableState<String> = mutableStateOf("defaultSpatial"),
) : ComposeProps

class MaterialShapeView(context: Context) : M3EBaseView<MaterialShapeProps>(context) {
  override val props = MaterialShapeProps()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, "none") { _ ->
      val target = props.shape.value
      var from by remember { mutableStateOf(target) }
      var to by remember { mutableStateOf(target) }
      val progress = remember { Animatable(1f) }
      val motion = MaterialTheme.motionScheme
      val spec = when (props.motion.value) {
        "fastSpatial" -> motion.fastSpatialSpec<Float>()
        "slowSpatial" -> motion.slowSpatialSpec<Float>()
        else -> motion.defaultSpatialSpec<Float>()
      }
      LaunchedEffect(target) {
        if (target != to) {
          from = to
          to = target
          progress.snapTo(0f)
          progress.animateTo(1f, spec)
        }
      }
      val morph = remember(from, to) { Morph(materialShape(from).normalized(), materialShape(to).normalized()) }
      // The spin angle is read inside graphicsLayer (draw phase), so spinning only updates the layer's
      // rotation on the RenderThread: no recomposition, layout or path rebuild per frame.
      val spin = if (props.spinDuration.value > 0 && isOnScreen.value) {
        val t = rememberInfiniteTransition(label = "spin")
        t.animateFloat(0f, 360f, infiniteRepeatable(tween((props.spinDuration.value * 1000).toInt(), easing = LinearEasing), RepeatMode.Restart), label = "spin")
      } else null
      val color = parseColor(props.color.value) ?: MaterialTheme.colorScheme.primary
      val shape = remember(morph, progress.value) { MorphShape(morph, progress.value) }
      Box(
        Modifier
          .fillMaxSize()
          .graphicsLayer { rotationZ = (drivenValue.value ?: props.rotation.value).toFloat() + (spin?.value ?: 0f) }
          .background(color, shape)
      )
    }
  }
}
