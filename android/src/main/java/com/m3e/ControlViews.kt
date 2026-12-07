@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.m3e

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.ElevatedSuggestionChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp

// MARK: - Icon

data class IconProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val icon: MutableState<String> = mutableStateOf(""),
  val size: MutableState<Double> = mutableStateOf(24.0),
  val color: MutableState<String?> = mutableStateOf(null),
  val accessibilityLabel: MutableState<String?> = mutableStateOf(null),
) : ComposeProps

class IconView(context: Context) : M3EBaseView<IconProps>(context) {
  override val props = IconProps()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, "none") { _ ->
      val tint = parseColor(props.color.value) ?: MaterialTheme.colorScheme.onSurfaceVariant
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides tint) {
          M3EIcon(props.icon.value, props.size.value.toFloat().dp, props.accessibilityLabel.value)
        }
      }
    }
  }
}

// MARK: - Switch / Checkbox / Radio

data class SwitchProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("both"),
  val checked: MutableState<Boolean> = mutableStateOf(false),
  val icons: MutableState<Boolean> = mutableStateOf(false),
  val checkedIcon: MutableState<String?> = mutableStateOf(null),
  val uncheckedIcon: MutableState<String?> = mutableStateOf(null),
  val disabled: MutableState<Boolean> = mutableStateOf(false),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val accessibilityLabel: MutableState<String?> = mutableStateOf(null),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class SwitchView(context: Context) : M3EBaseView<SwitchProps>(context) {
  override val props = SwitchProps()
  private val onCheckedChange by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      var checked by remember(props.checked.value) { mutableStateOf(props.checked.value) }
      val o = props.overrides.value
      val icon = if (checked) props.checkedIcon.value ?: (if (props.icons.value) "check" else null)
        else props.uncheckedIcon.value ?: (if (props.icons.value) "close" else null)
      val d = SwitchDefaults.colors()
      Switch(
        checked = checked,
        onCheckedChange = {
          if (props.haptics.value) haptic()
          checked = it
          onCheckedChange(mapOf("checked" to it))
        },
        modifier = fill.semantics { props.accessibilityLabel.value?.let { contentDescription = it } },
        enabled = !props.disabled.value,
        thumbContent = icon?.let { { M3EIcon(it, SwitchDefaults.IconSize) } },
        colors = SwitchDefaults.colors(
          checkedTrackColor = o.checkedContainer ?: d.checkedTrackColor,
          checkedThumbColor = o.checkedContent ?: d.checkedThumbColor,
          uncheckedTrackColor = o.container ?: d.uncheckedTrackColor,
          uncheckedThumbColor = o.content ?: d.uncheckedThumbColor,
        ),
      )
    }
  }
}

data class CheckboxProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("both"),
  val state: MutableState<String> = mutableStateOf("unchecked"),
  val error: MutableState<Boolean> = mutableStateOf(false),
  val disabled: MutableState<Boolean> = mutableStateOf(false),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val accessibilityLabel: MutableState<String?> = mutableStateOf(null),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class CheckboxView(context: Context) : M3EBaseView<CheckboxProps>(context) {
  override val props = CheckboxProps()
  private val onM3EPress by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      val o = props.overrides.value
      val c = MaterialTheme.colorScheme
      val state = when (props.state.value) {
        "checked" -> ToggleableState.On
        "indeterminate" -> ToggleableState.Indeterminate
        else -> ToggleableState.Off
      }
      val accent = if (props.error.value) c.error else (o.checkedContainer ?: c.primary)
      TriStateCheckbox(
        state = state,
        onClick = {
          if (props.haptics.value) haptic()
          onM3EPress(mapOf())
        },
        modifier = fill.semantics { props.accessibilityLabel.value?.let { contentDescription = it } },
        enabled = !props.disabled.value,
        colors = CheckboxDefaults.colors(
          checkedColor = accent,
          uncheckedColor = if (props.error.value) c.error else (parseColor(o.borderColor) ?: c.onSurfaceVariant),
          checkmarkColor = if (props.error.value) c.onError else (o.checkedContent ?: c.onPrimary),
        ),
      )
    }
  }
}

data class RadioButtonProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("both"),
  val selected: MutableState<Boolean> = mutableStateOf(false),
  val disabled: MutableState<Boolean> = mutableStateOf(false),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val accessibilityLabel: MutableState<String?> = mutableStateOf(null),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class RadioButtonView(context: Context) : M3EBaseView<RadioButtonProps>(context) {
  override val props = RadioButtonProps()
  private val onM3EPress by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      val o = props.overrides.value
      val d = RadioButtonDefaults.colors()
      RadioButton(
        selected = props.selected.value,
        onClick = {
          if (props.haptics.value) haptic()
          onM3EPress(mapOf())
        },
        modifier = fill.semantics { props.accessibilityLabel.value?.let { contentDescription = it } },
        enabled = !props.disabled.value,
        colors = RadioButtonDefaults.colors(
          selectedColor = o.checkedContainer ?: d.selectedColor,
          unselectedColor = parseColor(o.borderColor) ?: d.unselectedColor,
        ),
      )
    }
  }
}

// MARK: - Slider

data class SliderProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("vertical"),
  val value: MutableState<Double> = mutableStateOf(0.0),
  val lowerValue: MutableState<Double> = mutableStateOf(0.0),
  val upperValue: MutableState<Double> = mutableStateOf(1.0),
  val range: MutableState<Boolean> = mutableStateOf(false),
  val min: MutableState<Double> = mutableStateOf(0.0),
  val max: MutableState<Double> = mutableStateOf(1.0),
  val step: MutableState<Double> = mutableStateOf(0.0),
  val size: MutableState<String> = mutableStateOf("extraSmall"),
  val centered: MutableState<Boolean> = mutableStateOf(false),
  val icon: MutableState<String?> = mutableStateOf(null),
  val showValueLabel: MutableState<Boolean> = mutableStateOf(false),
  val valueLabelDecimals: MutableState<Int> = mutableStateOf(0),
  val valueLabelSuffix: MutableState<String> = mutableStateOf(""),
  val disabled: MutableState<Boolean> = mutableStateOf(false),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val accessibilityLabel: MutableState<String?> = mutableStateOf(null),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class SliderView(context: Context) : M3EBaseView<SliderProps>(context) {
  override val props = SliderProps()
  private val onValueChange by EventDispatcher<Map<String, Any?>>()
  private val onRangeChange by EventDispatcher<Map<String, Any?>>()
  private val onSlidingStart by EventDispatcher<Map<String, Any?>>()
  private val onSlidingComplete by EventDispatcher<Map<String, Any?>>()

  /** (track height, handle height, track corner radius) per M3E size. */
  private fun metrics(size: String) = when (size) {
    "small" -> Triple(24, 44, 8)
    "medium" -> Triple(40, 52, 12)
    "large" -> Triple(56, 68, 16)
    "extraLarge" -> Triple(96, 108, 28)
    else -> Triple(16, 44, 8)
  }

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      val o = props.overrides.value
      val (trackH, handleH, radius) = metrics(props.size.value)
      val lo = props.min.value.toFloat()
      val hi = maxOf(props.max.value, props.min.value).toFloat()
      val step = props.step.value
      val steps = if (step > 0) (((hi - lo) / step).toInt() - 1).coerceAtLeast(0) else 0
      val d = SliderDefaults.colors()
      val colors = SliderDefaults.colors(
        activeTrackColor = o.checkedContainer ?: d.activeTrackColor,
        thumbColor = o.checkedContainer ?: d.thumbColor,
        inactiveTrackColor = o.container ?: d.inactiveTrackColor,
      )
      val trackModifier = Modifier.height((o.height ?: trackH.toDouble()).toFloat().dp)
      val corner = (o.cornerRadius ?: radius.toDouble()).toFloat().dp
      val tick = { if (props.haptics.value && step > 0) haptic() }
      var dragging by remember { mutableStateOf(false) }

      if (props.range.value) {
        var range by remember(props.lowerValue.value, props.upperValue.value) {
          mutableStateOf(props.lowerValue.value.toFloat()..props.upperValue.value.toFloat())
        }
        RangeSlider(
          value = range,
          onValueChange = {
            if (!dragging) { dragging = true; onSlidingStart(mapOf("lower" to range.start, "upper" to range.endInclusive)) }
            if (it != range) tick()
            range = it
            onRangeChange(mapOf("lower" to it.start.toDouble(), "upper" to it.endInclusive.toDouble()))
          },
          onValueChangeFinished = {
            dragging = false
            onSlidingComplete(mapOf("lower" to range.start.toDouble(), "upper" to range.endInclusive.toDouble()))
          },
          valueRange = lo..hi,
          steps = steps,
          enabled = !props.disabled.value,
          colors = colors,
          modifier = fill.fillMaxWidth().height(handleH.dp),
        )
        return@Themed
      }

      val driven = drivenValue.value?.toFloat()
      val state = remember(steps, lo, hi) { SliderState(props.value.value.toFloat(), steps, lo..hi) }
      // Follow the JS value (and any driven value) when not dragging.
      val target = driven ?: props.value.value.toFloat()
      if (!dragging && state.value != target) state.value = target
      val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
      Slider(
        state = state,
        onValueChange = { v: Float ->
          if (!dragging) { dragging = true; onSlidingStart(mapOf("value" to state.value.toDouble())) }
          if (v != state.value) tick()
          state.value = v
          onValueChange(mapOf("value" to v.toDouble()))
        },
        onValueChangeFinished = {
          dragging = false
          onSlidingComplete(mapOf("value" to state.value.toDouble()))
        },
        enabled = !props.disabled.value,
        colors = colors,
        interactionSource = interaction,
        modifier = fill.fillMaxWidth().height(handleH.dp)
          .semantics { props.accessibilityLabel.value?.let { contentDescription = it } },
        track = { s ->
          if (props.centered.value) {
            SliderDefaults.CenteredTrack(sliderState = s, modifier = trackModifier, colors = colors, trackCornerSize = corner)
          } else {
            Box(contentAlignment = Alignment.CenterStart) {
              SliderDefaults.Track(sliderState = s, modifier = trackModifier, colors = colors, trackCornerSize = corner,
                trackInsideCornerSize = 2.dp)
              // M3E inset icon (medium size and up): inside the active track, or just after it when it is short.
              val icon = props.icon.value
              if (icon != null && trackH >= 40) {
                val fraction = (s.value - lo) / (hi - lo).coerceAtLeast(0.0001f)
                val inside = fraction > 0.15f
                val c = MaterialTheme.colorScheme
                CompositionLocalProvider(LocalContentColor provides if (inside) c.onPrimary else c.onSecondaryContainer) {
                  Box(Modifier.fillMaxWidth().padding(start = if (inside) 12.dp else 0.dp)) {
                    if (inside) {
                      M3EIcon(icon, 24.dp)
                    } else {
                      Box(Modifier.fillMaxWidth(fraction + 0.08f), contentAlignment = Alignment.CenterEnd) { M3EIcon(icon, 24.dp) }
                    }
                  }
                }
              }
            }
          }
        },
        thumb = {
          SliderDefaults.Thumb(interactionSource = interaction, colors = colors,
            thumbSize = androidx.compose.ui.unit.DpSize(4.dp, handleH.dp))
        },
      )
    }
  }
}

// MARK: - Chip

data class ChipProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("both"),
  val label: MutableState<String> = mutableStateOf(""),
  val kind: MutableState<String> = mutableStateOf("assist"),
  val icon: MutableState<String?> = mutableStateOf(null),
  val trailingIcon: MutableState<String?> = mutableStateOf(null),
  val selected: MutableState<Boolean> = mutableStateOf(false),
  val elevated: MutableState<Boolean> = mutableStateOf(false),
  val removable: MutableState<Boolean> = mutableStateOf(false),
  val disabled: MutableState<Boolean> = mutableStateOf(false),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class ChipView(context: Context) : M3EBaseView<ChipProps>(context) {
  override val props = ChipProps()
  private val onM3EPress by EventDispatcher<Map<String, Any?>>()
  private val onRemove by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      val o = props.overrides.value
      val enabled = !props.disabled.value
      val click = {
        if (props.haptics.value) haptic()
        onM3EPress(mapOf())
      }
      val label: @Composable () -> Unit = { Text(props.label.value, style = o.text(MaterialTheme.typography.labelLarge)) }
      val iconSize = o.iconSizeOr(AssistChipDefaults.IconSize)
      val leading: (@Composable () -> Unit)? = props.icon.value?.let { { M3EIcon(it, iconSize) } }
      val trailing: (@Composable () -> Unit)? = props.trailingIcon.value?.let { { M3EIcon(it, iconSize) } }
      val shape = o.cornerRadius?.let { RoundedCornerShape(it.toFloat().dp) }
      when (props.kind.value) {
        "filter" -> {
          val d = FilterChipDefaults.filterChipColors()
          val colors = FilterChipDefaults.filterChipColors(
            containerColor = o.container ?: d.containerColor,
            selectedContainerColor = o.checkedContainer ?: d.selectedContainerColor,
            labelColor = o.content ?: d.labelColor,
            selectedLabelColor = o.checkedContent ?: d.selectedLabelColor,
          )
          val lead: (@Composable () -> Unit)? = if (props.selected.value) ({ M3EIcon("check", FilterChipDefaults.IconSize) }) else leading
          if (props.elevated.value) {
            ElevatedFilterChip(props.selected.value, click, label, fill, enabled, lead, trailing, shape ?: FilterChipDefaults.shape, colors)
          } else {
            FilterChip(props.selected.value, click, label, fill, enabled, lead, trailing, shape ?: FilterChipDefaults.shape, colors)
          }
        }
        "input" -> InputChip(
          selected = props.selected.value,
          onClick = click,
          label = label,
          modifier = fill,
          enabled = enabled,
          leadingIcon = leading,
          trailingIcon = if (props.removable.value) ({
            Box(Modifier.size(InputChipDefaults.IconSize).semantics { contentDescription = "Remove" }) {
              androidx.compose.material3.IconButton(onClick = {
                if (props.haptics.value) haptic()
                onRemove(mapOf())
              }, modifier = Modifier.size(InputChipDefaults.IconSize)) { M3EIcon("close", InputChipDefaults.IconSize) }
            }
          }) else trailing,
          shape = shape ?: InputChipDefaults.shape,
        )
        "suggestion" -> if (props.elevated.value) {
          ElevatedSuggestionChip(click, label, fill, enabled, leading)
        } else {
          SuggestionChip(click, label, fill, enabled, leading)
        }
        else -> if (props.elevated.value) {
          ElevatedAssistChip(click, label, fill, enabled, leading, trailing)
        } else {
          AssistChip(click, label, fill, enabled, leading, trailing)
        }
      }
    }
  }
}

@Suppress("unused")
private val unusedColor = Color.Unspecified
