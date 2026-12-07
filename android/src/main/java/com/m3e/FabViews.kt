@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.m3e

import android.content.Context
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.LargeExtendedFloatingActionButton
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
private fun fabColor(name: String): Color {
  val c = MaterialTheme.colorScheme
  return when (name) {
    "secondaryContainer" -> c.secondaryContainer
    "tertiaryContainer" -> c.tertiaryContainer
    "primary" -> c.primary
    "secondary" -> c.secondary
    "tertiary" -> c.tertiary
    "surface" -> c.surfaceContainerHigh
    else -> c.primaryContainer
  }
}

data class FabProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("both"),
  val icon: MutableState<String> = mutableStateOf("add"),
  val label: MutableState<String?> = mutableStateOf(null),
  val expanded: MutableState<Boolean> = mutableStateOf(true),
  val size: MutableState<String> = mutableStateOf("baseline"),
  val color: MutableState<String> = mutableStateOf("primaryContainer"),
  val lowered: MutableState<Boolean> = mutableStateOf(false),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val containerColor: MutableState<String?> = mutableStateOf(null),
  val contentColor: MutableState<String?> = mutableStateOf(null),
  val accessibilityLabel: MutableState<String?> = mutableStateOf(null),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class FabView(context: Context) : M3EBaseView<FabProps>(context) {
  override val props = FabProps()
  private val onM3EPress by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    // Measured for real every frame, so the RN frame follows the expand/collapse animation.
    Themed(props.themeId.value, if (props.autoSize.value == "both") "measuredStart" else props.autoSize.value) { fill ->
      val o = props.overrides.value
      val modifier = fill.padding(8.dp).let { m -> o.height?.let { m.then(Modifier.heightIn(min = it.toFloat().dp)) } ?: m }
      val container = o.container ?: parseColor(props.containerColor.value) ?: fabColor(props.color.value)
      val content = o.content ?: parseColor(props.contentColor.value) ?: contentColorFor(container)
      val elevation = o.elevation?.let { FloatingActionButtonDefaults.elevation(it.toFloat().dp, it.toFloat().dp, it.toFloat().dp, it.toFloat().dp) }
        ?: if (props.lowered.value) FloatingActionButtonDefaults.loweredElevation() else FloatingActionButtonDefaults.elevation()
      val shapeOverride = o.cornerRadius?.let { androidx.compose.foundation.shape.RoundedCornerShape(it.toFloat().dp) }
      val onClick = {
        if (props.haptics.value) haptic()
        onM3EPress(mapOf())
      }
      val desc = props.accessibilityLabel.value ?: props.label.value ?: props.icon.value
      val label = props.label.value
      if (!label.isNullOrEmpty()) {
        val text: @Composable () -> Unit = { Text(label, style = o.text(androidx.compose.material3.LocalTextStyle.current)) }
        val icon: @Composable () -> Unit = { M3EIcon(props.icon.value, null, desc) }
        when (props.size.value) {
          "medium" -> MediumExtendedFloatingActionButton(text, icon, onClick, modifier, props.expanded.value, shape = shapeOverride ?: FloatingActionButtonDefaults.mediumExtendedFabShape, containerColor = container, contentColor = content, elevation = elevation)
          "large" -> LargeExtendedFloatingActionButton(text, icon, onClick, modifier, props.expanded.value, shape = shapeOverride ?: FloatingActionButtonDefaults.largeExtendedFabShape, containerColor = container, contentColor = content, elevation = elevation)
          else -> SmallExtendedFloatingActionButton(text, icon, onClick, modifier, props.expanded.value, shape = shapeOverride ?: FloatingActionButtonDefaults.smallExtendedFabShape, containerColor = container, contentColor = content, elevation = elevation)
        }
        return@Themed
      }
      when (props.size.value) {
        "medium" -> MediumFloatingActionButton(onClick, modifier, shape = shapeOverride ?: FloatingActionButtonDefaults.mediumShape, containerColor = container, contentColor = content, elevation = elevation) {
          M3EIcon(props.icon.value, o.iconSizeOr(FloatingActionButtonDefaults.MediumIconSize), desc)
        }
        "large" -> LargeFloatingActionButton(onClick, modifier, shape = shapeOverride ?: FloatingActionButtonDefaults.largeShape, containerColor = container, contentColor = content, elevation = elevation) {
          M3EIcon(props.icon.value, o.iconSizeOr(FloatingActionButtonDefaults.LargeIconSize), desc)
        }
        else -> FloatingActionButton(onClick, modifier, shape = shapeOverride ?: FloatingActionButtonDefaults.shape, containerColor = container, contentColor = content, elevation = elevation) {
          M3EIcon(props.icon.value, o.iconSizeOr(24.dp), desc)
        }
      }
    }
  }
}

class FabMenuItem : Record {
  @Field var label: String = ""
  @Field var icon: String? = null
}

data class FabMenuProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("both"),
  val items: MutableState<List<FabMenuItem>> = mutableStateOf(emptyList()),
  val expanded: MutableState<Boolean> = mutableStateOf(false),
  val icon: MutableState<String> = mutableStateOf("add"),
  val checkedIcon: MutableState<String> = mutableStateOf("close"),
  val size: MutableState<String> = mutableStateOf("baseline"),
  val color: MutableState<String> = mutableStateOf("primary"),
  val horizontalAlignment: MutableState<String> = mutableStateOf("end"),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class FabMenuView(context: Context) : M3EBaseView<FabMenuProps>(context) {
  override val props = FabMenuProps()
  private val onToggle by EventDispatcher<Map<String, Any?>>()
  private val onItemPress by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, if (props.autoSize.value == "both") "measured" else props.autoSize.value) { fill ->
      var expanded by remember(props.expanded.value) { mutableStateOf(props.expanded.value) }
      LaunchedEffect(Unit) {
        commands.collect { (name, _) ->
          val next = when (name) { "expand" -> true; "collapse" -> false; "toggle" -> !expanded; else -> expanded }
          if (next != expanded) { expanded = next; onToggle(mapOf("expanded" to next)) }
        }
      }
      val c = MaterialTheme.colorScheme
      val (container, solid) = when (props.color.value) {
        "secondary" -> c.secondaryContainer to c.secondary
        "tertiary" -> c.tertiaryContainer to c.tertiary
        else -> c.primaryContainer to c.primary
      }
      val align = when (props.horizontalAlignment.value) {
        "start" -> Alignment.Start
        "center" -> Alignment.CenterHorizontally
        else -> Alignment.End
      }
      FloatingActionButtonMenu(
        expanded = expanded,
        modifier = fill,
        horizontalAlignment = align,
        button = {
          ToggleFloatingActionButton(
            checked = expanded,
            onCheckedChange = {
              if (props.haptics.value) haptic()
              expanded = it
              onToggle(mapOf("expanded" to it))
            },
            containerColor = ToggleFloatingActionButtonDefaults.containerColor(container, solid),
            containerSize = when (props.size.value) {
              "medium" -> ToggleFloatingActionButtonDefaults.containerSizeMedium()
              "large" -> ToggleFloatingActionButtonDefaults.containerSizeLarge()
              else -> ToggleFloatingActionButtonDefaults.containerSize()
            },
            containerCornerRadius = when (props.size.value) {
              "medium" -> ToggleFloatingActionButtonDefaults.containerCornerRadiusMedium()
              "large" -> ToggleFloatingActionButtonDefaults.containerCornerRadiusLarge()
              else -> ToggleFloatingActionButtonDefaults.containerCornerRadius()
            },
          ) {
            val progress = checkedProgress
            androidx.compose.material3.Icon(
              M3EIcons.resolve(if (progress > 0.5f) props.checkedIcon.value else props.icon.value),
              contentDescription = if (expanded) "Close menu" else "Open menu",
              modifier = Modifier.animateIcon({ progress }),
              tint = if (progress > 0.5f) contentColorFor(solid) else contentColorFor(container),
            )
          }
        },
      ) {
        props.items.value.forEachIndexed { index, item ->
          FloatingActionButtonMenuItem(
            onClick = {
              if (props.haptics.value) haptic()
              onItemPress(mapOf("index" to index))
            },
            text = { Text(item.label, style = props.overrides.value.text(androidx.compose.material3.LocalTextStyle.current)) },
            icon = { item.icon?.let { M3EIcon(it, props.overrides.value.iconSize?.toFloat()?.dp) } },
            containerColor = props.overrides.value.container ?: container,
            contentColor = props.overrides.value.content ?: contentColorFor(container),
          )
        }
      }
    }
  }
}
