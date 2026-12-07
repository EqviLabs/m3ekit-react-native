@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.m3e

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ElevatedToggleButton
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedIconToggleButton
import androidx.compose.material3.OutlinedToggleButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.FilledTonalToggleButtonDefaults
import androidx.compose.material3.ElevatedToggleButtonDefaults
import androidx.compose.material3.OutlinedToggleButtonDefaults
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** "xs" | "s" | "m" | "l" | "xl" → M3E container heights. */
fun buttonHeight(size: String): Dp = when (size) {
  "xs", "extraSmall" -> ButtonDefaults.ExtraSmallContainerHeight
  "m", "medium" -> ButtonDefaults.MediumContainerHeight
  "l", "large" -> ButtonDefaults.LargeContainerHeight
  "xl", "extraLarge" -> ButtonDefaults.ExtraLargeContainerHeight
  else -> ButtonDefaults.MinHeight
}

data class ButtonProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("both"),
  val label: MutableState<String> = mutableStateOf(""),
  val icon: MutableState<String?> = mutableStateOf(null),
  val trailingIcon: MutableState<String?> = mutableStateOf(null),
  val size: MutableState<String> = mutableStateOf("s"),
  val variant: MutableState<String> = mutableStateOf("filled"),
  val shape: MutableState<String> = mutableStateOf("round"),
  val toggleable: MutableState<Boolean> = mutableStateOf(false),
  val checked: MutableState<Boolean> = mutableStateOf(false),
  val disabled: MutableState<Boolean> = mutableStateOf(false),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class ButtonView(context: Context) : M3EBaseView<ButtonProps>(context) {
  override val props = ButtonProps()
  private val onM3EPress by EventDispatcher<Map<String, Any?>>()
  private val onCheckedChange by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      val o = props.overrides.value
      val tokenHeight = buttonHeight(props.size.value)
      val height = o.heightOr(tokenHeight)
      val modifier = fill.heightIn(min = height)
      val padding = o.padding(ButtonDefaults.contentPaddingFor(tokenHeight, props.icon.value != null, props.trailingIcon.value != null))
      val enabled = !props.disabled.value
      val textStyle = o.text(ButtonDefaults.textStyleFor(tokenHeight))
      val label: @Composable () -> Unit = {
        val iconSize = o.iconSizeOr(ButtonDefaults.iconSizeFor(tokenHeight))
        val spacing = o.iconSpacingOr(ButtonDefaults.iconSpacingFor(tokenHeight))
        props.icon.value?.let { M3EIcon(it, iconSize); Spacer(Modifier.width(spacing)) }
        Text(props.label.value, style = textStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
        props.trailingIcon.value?.let { Spacer(Modifier.width(spacing)); M3EIcon(it, iconSize) }
      }
      val square = props.shape.value == "square"
      val elevationOverride = o.elevation?.toFloat()?.dp

      if (props.toggleable.value) {
        var checked by remember(props.checked.value) { mutableStateOf(props.checked.value) }
        val onChange: (Boolean) -> Unit = {
          if (props.haptics.value) haptic()
          checked = it
          onCheckedChange(mapOf("checked" to it))
          onM3EPress(mapOf())
        }
        val base0 = ToggleButtonDefaults.shapesFor(tokenHeight)
        val base = if (square) ToggleButtonShapes(base0.checkedShape, base0.pressedShape, base0.shape) else base0
        val shapes = if (o.hasShape) ToggleButtonShapes(o.shape(base.shape), o.pressedShape(base.pressedShape), o.checkedShape(base.checkedShape)) else base
        fun tc(d: ToggleButtonColors) = d.copy(
          containerColor = o.container ?: Color.Unspecified, contentColor = o.content ?: Color.Unspecified,
          checkedContainerColor = o.checkedContainer ?: Color.Unspecified, checkedContentColor = o.checkedContent ?: Color.Unspecified,
        )
        val outlineDefault = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        when (props.variant.value) {
          "tonal" -> FilledTonalToggleButton(checked = checked, onCheckedChange = onChange, modifier = modifier, enabled = enabled, shapes = shapes,
            colors = tc(FilledTonalToggleButtonDefaults.colors()), border = o.border(null, MaterialTheme.colorScheme.outline), contentPadding = padding) { label() }
          "elevated" -> ElevatedToggleButton(checked = checked, onCheckedChange = onChange, modifier = modifier, enabled = enabled, shapes = shapes,
            colors = tc(ElevatedToggleButtonDefaults.colors()), border = o.border(null, MaterialTheme.colorScheme.outline), contentPadding = padding) { label() }
          "outlined" -> OutlinedToggleButton(checked = checked, onCheckedChange = onChange, modifier = modifier, enabled = enabled, shapes = shapes,
            colors = tc(OutlinedToggleButtonDefaults.colors()), border = if (checked) o.border(null, MaterialTheme.colorScheme.outline) else o.border(outlineDefault, MaterialTheme.colorScheme.outline), contentPadding = padding) { label() }
          else -> ToggleButton(checked = checked, onCheckedChange = onChange, modifier = modifier, enabled = enabled, shapes = shapes,
            colors = tc(ToggleButtonDefaults.colors()), border = o.border(null, MaterialTheme.colorScheme.outline), contentPadding = padding) { label() }
        }
        return@Themed
      }

      val onClick = {
        if (props.haptics.value) haptic()
        onM3EPress(mapOf())
      }
      val baseShapes = ButtonDefaults.shapesFor(tokenHeight)
      val restShape = if (square) {
        val r = when (props.size.value) { "m", "medium" -> 16.dp; "l", "large", "xl", "extraLarge" -> 28.dp; else -> 12.dp }
        RoundedCornerShape(r)
      } else baseShapes.shape
      val shapes = ButtonDefaults.shapes(shape = o.shape(restShape), pressedShape = o.pressedShape(baseShapes.pressedShape))
      fun colors(d: ButtonColors) = d.copy(
        containerColor = o.container ?: d.containerColor,
        contentColor = o.content ?: d.contentColor,
      )
      val outlineWidth = when (props.size.value) { "l", "large" -> 2.dp; "xl", "extraLarge" -> 3.dp; else -> 1.dp }
      val elevation = elevationOverride?.let { ButtonDefaults.buttonElevation(defaultElevation = it, pressedElevation = it, focusedElevation = it, hoveredElevation = it) }
      val outline = MaterialTheme.colorScheme.outline
      when (props.variant.value) {
        "tonal" -> FilledTonalButton(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, colors = colors(ButtonDefaults.filledTonalButtonColors()),
          elevation = elevation ?: ButtonDefaults.filledTonalButtonElevation(), border = o.border(null, outline), contentPadding = padding) { label() }
        "elevated" -> ElevatedButton(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, colors = colors(ButtonDefaults.elevatedButtonColors()),
          elevation = elevation ?: ButtonDefaults.elevatedButtonElevation(), border = o.border(null, outline), contentPadding = padding) { label() }
        "outlined" -> OutlinedButton(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, colors = colors(ButtonDefaults.outlinedButtonColors()),
          elevation = elevation, border = o.border(BorderStroke(outlineWidth, MaterialTheme.colorScheme.outlineVariant), outline), contentPadding = padding) { label() }
        "text" -> TextButton(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, colors = colors(ButtonDefaults.textButtonColors()),
          elevation = elevation, border = o.border(null, outline), contentPadding = padding) { label() }
        else -> Button(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, colors = colors(ButtonDefaults.buttonColors()),
          elevation = elevation ?: ButtonDefaults.buttonElevation(), border = o.border(null, outline), contentPadding = padding) { label() }
      }
    }
  }
}

data class IconButtonProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("both"),
  val icon: MutableState<String> = mutableStateOf("add"),
  val checkedIcon: MutableState<String?> = mutableStateOf(null),
  val size: MutableState<String> = mutableStateOf("s"),
  val width: MutableState<String> = mutableStateOf("default"),
  val variant: MutableState<String> = mutableStateOf("standard"),
  val shape: MutableState<String> = mutableStateOf("round"),
  val toggleable: MutableState<Boolean> = mutableStateOf(false),
  val checked: MutableState<Boolean> = mutableStateOf(false),
  val disabled: MutableState<Boolean> = mutableStateOf(false),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val accessibilityLabel: MutableState<String?> = mutableStateOf(null),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class IconButtonView(context: Context) : M3EBaseView<IconButtonProps>(context) {
  override val props = IconButtonProps()
  private val onM3EPress by EventDispatcher<Map<String, Any?>>()
  private val onCheckedChange by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      val widthOption = when (props.width.value) {
        "narrow" -> IconButtonDefaults.IconButtonWidthOption.Narrow
        "wide" -> IconButtonDefaults.IconButtonWidthOption.Wide
        else -> IconButtonDefaults.IconButtonWidthOption.Uniform
      }
      val (containerSize, iconSize) = when (props.size.value) {
        "xs", "extraSmall" -> IconButtonDefaults.extraSmallContainerSize(widthOption) to IconButtonDefaults.extraSmallIconSize
        "m", "medium" -> IconButtonDefaults.mediumContainerSize(widthOption) to IconButtonDefaults.mediumIconSize
        "l", "large" -> IconButtonDefaults.largeContainerSize(widthOption) to IconButtonDefaults.largeIconSize
        "xl", "extraLarge" -> IconButtonDefaults.extraLargeContainerSize(widthOption) to IconButtonDefaults.extraLargeIconSize
        else -> IconButtonDefaults.smallContainerSize(widthOption) to IconButtonDefaults.smallIconSize
      }
      val o = props.overrides.value
      val h = o.heightOr(containerSize.height)
      val w = o.paddingHorizontal?.let { (it * 2).toFloat().dp + o.iconSizeOr(iconSize) } ?: maxOf(containerSize.width, h)
      val modifier = fill.then(Modifier.size(w, h))
      val iconPx = o.iconSizeOr(iconSize)
      val enabled = !props.disabled.value
      val square = props.shape.value == "square"
      val description = props.accessibilityLabel.value ?: props.icon.value
      fun tc(d: IconToggleButtonColors) = d.copy(
        containerColor = o.container ?: Color.Unspecified, contentColor = o.content ?: Color.Unspecified,
        checkedContainerColor = o.checkedContainer ?: Color.Unspecified, checkedContentColor = o.checkedContent ?: Color.Unspecified,
      )
      fun bc(d: IconButtonColors) = d.copy(containerColor = o.container ?: d.containerColor, contentColor = o.content ?: d.contentColor)

      if (props.toggleable.value) {
        var checked by remember(props.checked.value) { mutableStateOf(props.checked.value) }
        val onChange: (Boolean) -> Unit = {
          if (props.haptics.value) haptic()
          checked = it
          onCheckedChange(mapOf("checked" to it))
          onM3EPress(mapOf())
        }
        val base0 = IconButtonDefaults.toggleableShapes()
        val base = if (square) base0.copy(shape = base0.checkedShape, checkedShape = base0.shape) else base0
        val shapes = if (o.hasShape) base.copy(shape = o.shape(base.shape), pressedShape = o.pressedShape(base.pressedShape), checkedShape = o.checkedShape(base.checkedShape)) else base
        val icon: @Composable () -> Unit = {
          M3EIcon(if (checked) props.checkedIcon.value ?: props.icon.value else props.icon.value, iconPx, description)
        }
        when (props.variant.value) {
          "filled" -> FilledIconToggleButton(checked = checked, onCheckedChange = onChange, shapes = shapes, modifier = modifier, enabled = enabled, colors = tc(IconButtonDefaults.filledIconToggleButtonColors())) { icon() }
          "tonal" -> FilledTonalIconToggleButton(checked = checked, onCheckedChange = onChange, shapes = shapes, modifier = modifier, enabled = enabled, colors = tc(IconButtonDefaults.filledTonalIconToggleButtonColors())) { icon() }
          "outlined" -> OutlinedIconToggleButton(checked = checked, onCheckedChange = onChange, shapes = shapes, modifier = modifier, enabled = enabled, colors = tc(IconButtonDefaults.outlinedIconToggleButtonColors()),
            border = o.border(null, MaterialTheme.colorScheme.outlineVariant)) { icon() }
          else -> IconToggleButton(checked = checked, onCheckedChange = onChange, shapes = shapes, modifier = modifier, enabled = enabled, colors = tc(IconButtonDefaults.iconToggleButtonVibrantColors())) { icon() }
        }
        return@Themed
      }

      val onClick = {
        if (props.haptics.value) haptic()
        onM3EPress(mapOf())
      }
      val base = if (square) IconButtonDefaults.shapes(shape = IconButtonDefaults.mediumSquareShape) else IconButtonDefaults.shapes()
      val shapes = if (o.hasShape) IconButtonDefaults.shapes(shape = o.shape(base.shape), pressedShape = o.pressedShape(base.pressedShape)) else base
      val icon: @Composable () -> Unit = { M3EIcon(props.icon.value, iconPx, description) }
      when (props.variant.value) {
        "filled" -> FilledIconButton(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, colors = bc(IconButtonDefaults.filledIconButtonColors())) { icon() }
        "tonal" -> FilledTonalIconButton(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, colors = bc(IconButtonDefaults.filledTonalIconButtonColors())) { icon() }
        "outlined" -> OutlinedIconButton(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, colors = bc(IconButtonDefaults.outlinedIconButtonColors()),
          border = o.border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), MaterialTheme.colorScheme.outlineVariant)) { icon() }
        else -> IconButton(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, colors = bc(IconButtonDefaults.iconButtonColors())) { icon() }
      }
    }
  }
}

