@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.m3e

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class M3EMenuItem : Record {
  @Field var label: String = ""
  @Field var icon: String? = null
  @Field var trailingIcon: String? = null
  @Field var trailingText: String? = null
  @Field var supportingText: String? = null
  @Field var disabled: Boolean = false
  @Field var checked: Boolean = false
  @Field var destructive: Boolean = false
  @Field var dividerBefore: Boolean = false
}

/** The M3 menu popup (Compose `DropdownMenu`), styled with M3E tokens + overrides. */
@Composable
fun M3EDropdownMenu(
  expanded: Boolean,
  items: List<M3EMenuItem>,
  o: M3EOverrides,
  onDismiss: () -> Unit,
  onSelect: (Int) -> Unit,
) {
  val c = MaterialTheme.colorScheme
  DropdownMenu(
    expanded = expanded,
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape((o.cornerRadius ?: 16.0).toFloat().dp),
    containerColor = o.container ?: c.surfaceContainer,
    shadowElevation = (o.elevation ?: 3.0).toFloat().dp,
  ) {
    items.forEachIndexed { index, item ->
      if (item.dividerBefore && index > 0) HorizontalDivider(Modifier.padding(vertical = 4.dp, horizontal = 12.dp), color = c.outlineVariant)
      val tint = when {
        item.destructive -> c.error
        item.checked -> c.onTertiaryContainer
        else -> o.content ?: c.onSurface
      }
      DropdownMenuItem(
        text = {
          Column {
            Text(item.label, style = o.text(MaterialTheme.typography.bodyLarge))
            item.supportingText?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant) }
          }
        },
        onClick = { onSelect(index) },
        enabled = !item.disabled,
        leadingIcon = item.icon?.let { { M3EIcon(it, o.iconSizeOr(24.dp)) } },
        trailingIcon = when {
          item.checked -> ({ M3EIcon("check", 20.dp) })
          item.trailingText != null -> ({ Text(item.trailingText!!, style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant) })
          item.trailingIcon != null -> ({ M3EIcon(item.trailingIcon!!, 20.dp) })
          else -> null
        },
        colors = MenuDefaults.itemColors(
          textColor = tint,
          leadingIconColor = if (item.destructive) c.error else if (item.checked) c.onTertiaryContainer else c.onSurfaceVariant,
          trailingIconColor = if (item.checked) c.onTertiaryContainer else c.onSurfaceVariant,
        ),
        contentPadding = PaddingValues(horizontal = (o.paddingHorizontal ?: 12.0).toFloat().dp),
        modifier = Modifier
          .heightIn(min = o.heightOr(48.dp))
          .padding(horizontal = 4.dp)
          .then(
            if (item.checked) Modifier.background(o.checkedContainer ?: c.tertiaryContainer, RoundedCornerShape(12.dp))
            else Modifier
          ),
      )
    }
  }
}

data class MenuProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("both"),
  val items: MutableState<List<M3EMenuItem>> = mutableStateOf(emptyList()),
  val icon: MutableState<String> = mutableStateOf("more_vert"),
  val size: MutableState<String> = mutableStateOf("s"),
  val variant: MutableState<String> = mutableStateOf("standard"),
  val expanded: MutableState<Boolean> = mutableStateOf(false),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val accessibilityLabel: MutableState<String?> = mutableStateOf(null),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
  val menuOverrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class MenuView(context: Context) : M3EBaseView<MenuProps>(context) {
  override val props = MenuProps()
  private val onItemPress by EventDispatcher<Map<String, Any?>>()
  private val onDismiss by EventDispatcher<Map<String, Any?>>()
  private val onOpen by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      val o = props.overrides.value
      var open by remember { mutableStateOf(props.expanded.value) }
      LaunchedEffect(props.expanded.value) { open = props.expanded.value }
      LaunchedEffect(Unit) {
        commands.collect { (name, _) ->
          if (name == "open" && !open) { open = true; onOpen(mapOf()) }
          if (name == "close" && open) { open = false; onDismiss(mapOf()) }
        }
      }
      val h = o.heightOr(
        when (props.size.value) { "xs" -> 32.dp; "m" -> 56.dp; "l" -> 96.dp; else -> 40.dp }
      )
      val description = props.accessibilityLabel.value ?: "More options"
      val onClick = {
        if (props.haptics.value) haptic()
        open = true
        onOpen(mapOf())
      }
      val shapes = o.cornerRadius?.let { IconButtonDefaults.shapes(shape = RoundedCornerShape(it.toFloat().dp)) } ?: IconButtonDefaults.shapes()
      fun bc(d: androidx.compose.material3.IconButtonColors) = d.copy(containerColor = o.container ?: d.containerColor, contentColor = o.content ?: d.contentColor)
      Box(fill) {
        val m = Modifier.size(h)
        val icon: @Composable () -> Unit = { M3EIcon(props.icon.value, o.iconSizeOr(24.dp), description) }
        when (props.variant.value) {
          "filled" -> FilledIconButton(onClick = onClick, shapes = shapes, modifier = m, colors = bc(IconButtonDefaults.filledIconButtonColors())) { icon() }
          "tonal" -> FilledTonalIconButton(onClick = onClick, shapes = shapes, modifier = m, colors = bc(IconButtonDefaults.filledTonalIconButtonColors())) { icon() }
          else -> IconButton(onClick = onClick, shapes = shapes, modifier = m, colors = bc(IconButtonDefaults.iconButtonColors())) { icon() }
        }
        M3EDropdownMenu(open, props.items.value, props.menuOverrides.value,
          onDismiss = { open = false; onDismiss(mapOf()) }) { index ->
          open = false
          onItemPress(mapOf("index" to index))
          onDismiss(mapOf())
        }
      }
    }
  }
}
