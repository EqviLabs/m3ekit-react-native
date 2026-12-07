@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.m3e

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FlexibleBottomAppBar
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalFloatingToolbar
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

class NavItem : Record {
  @Field var label: String = ""
  @Field var icon: String = ""
  @Field var selectedIcon: String? = null
  @Field var badge: String? = null
  @Field var disabled: Boolean = false
}

class IconItem : Record {
  @Field var icon: String = ""
  @Field var label: String? = null
  @Field var checked: Boolean? = null
  @Field var disabled: Boolean = false
}

/** An icon with an optional M3 badge (`""` = dot, text = large badge). */
@Composable
private fun BadgedIcon(icon: String, badge: String?, description: String? = null) {
  if (badge == null) {
    M3EIcon(icon, contentDescription = description)
    return
  }
  BadgedBox(badge = { if (badge.isEmpty()) Badge() else Badge { Text(badge) } }) {
    M3EIcon(icon, contentDescription = description)
  }
}

// MARK: - Tabs

class TabItem : Record {
  @Field var label: String = ""
  @Field var icon: String? = null
  @Field var badge: String? = null
}

data class TabsProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("vertical"),
  val items: MutableState<List<TabItem>> = mutableStateOf(emptyList()),
  val selected: MutableState<Int> = mutableStateOf(0),
  val variant: MutableState<String> = mutableStateOf("primary"),
  val scrollable: MutableState<Boolean> = mutableStateOf(false),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class TabsView(context: Context) : M3EBaseView<TabsProps>(context) {
  override val props = TabsProps()
  private val onSelect by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      var selected by remember(props.selected.value) { mutableStateOf(props.selected.value) }
      val o = props.overrides.value
      val container = o.container ?: MaterialTheme.colorScheme.surface
      val tabs: @Composable () -> Unit = {
        props.items.value.forEachIndexed { index, item ->
          Tab(
            selected = index == selected,
            onClick = {
              if (props.haptics.value && index != selected) haptic()
              selected = index
              onSelect(mapOf("index" to index))
            },
            text = if (item.label.isNotEmpty()) ({ Text(item.label, style = o.text(MaterialTheme.typography.titleSmall), maxLines = 1, overflow = TextOverflow.Ellipsis) }) else null,
            icon = item.icon?.let { { BadgedIcon(it, item.badge) } },
            selectedContentColor = o.checkedContent ?: if (props.variant.value == "secondary") MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
            unselectedContentColor = o.content ?: MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      val index = selected.coerceIn(0, (props.items.value.size - 1).coerceAtLeast(0))
      when {
        props.variant.value == "secondary" && props.scrollable.value ->
          SecondaryScrollableTabRow(selectedTabIndex = index, modifier = fill, containerColor = container, tabs = tabs)
        props.variant.value == "secondary" ->
          SecondaryTabRow(selectedTabIndex = index, modifier = fill, containerColor = container, tabs = tabs)
        props.scrollable.value ->
          PrimaryScrollableTabRow(selectedTabIndex = index, modifier = fill, containerColor = container, tabs = tabs)
        else -> PrimaryTabRow(selectedTabIndex = index, modifier = fill, containerColor = container, tabs = tabs)
      }
    }
  }
}

// MARK: - Navigation bar

data class NavigationBarProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("vertical"),
  val items: MutableState<List<NavItem>> = mutableStateOf(emptyList()),
  val selected: MutableState<Int> = mutableStateOf(0),
  val itemLayout: MutableState<String> = mutableStateOf("vertical"),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class NavigationBarView(context: Context) : M3EBaseView<NavigationBarProps>(context) {
  override val props = NavigationBarProps()
  private val onSelect by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      var selected by remember(props.selected.value) { mutableStateOf(props.selected.value) }
      val o = props.overrides.value
      val select = { index: Int ->
        if (props.haptics.value && index != selected) haptic()
        selected = index
        onSelect(mapOf("index" to index))
      }
      val container = o.container ?: MaterialTheme.colorScheme.surfaceContainer
      if (props.itemLayout.value == "horizontal") {
        ShortNavigationBar(
          modifier = fill,
          containerColor = container,
          windowInsets = WindowInsets(0, 0, 0, 0),
        ) {
          props.items.value.forEachIndexed { index, item ->
            val isSelected = index == selected
            ShortNavigationBarItem(
              selected = isSelected,
              onClick = { select(index) },
              icon = { BadgedIcon(if (isSelected) item.selectedIcon ?: item.icon else item.icon, item.badge) },
              label = { Text(item.label, maxLines = 1) },
              enabled = !item.disabled,
              iconPosition = NavigationItemIconPosition.Start,
            )
          }
        }
      } else {
        // M3E short (64dp) bar with the stable NavigationBar items.
        NavigationBar(modifier = fill.height(64.dp), containerColor = container, windowInsets = WindowInsets(0, 0, 0, 0)) {
          props.items.value.forEachIndexed { index, item ->
            val isSelected = index == selected
            NavigationBarItem(
              selected = isSelected,
              onClick = { select(index) },
              icon = { BadgedIcon(if (isSelected) item.selectedIcon ?: item.icon else item.icon, item.badge) },
              label = { Text(item.label, maxLines = 1, style = MaterialTheme.typography.labelMedium) },
              enabled = !item.disabled,
            )
          }
        }
      }
    }
  }
}

// MARK: - Navigation rail

data class NavigationRailProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("horizontal"),
  val items: MutableState<List<NavItem>> = mutableStateOf(emptyList()),
  val selected: MutableState<Int> = mutableStateOf(0),
  val expanded: MutableState<Boolean> = mutableStateOf(false),
  val showMenuButton: MutableState<Boolean> = mutableStateOf(true),
  val fab: MutableState<IconItem?> = mutableStateOf(null),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class NavigationRailView(context: Context) : M3EBaseView<NavigationRailProps>(context) {
  override val props = NavigationRailProps()
  private val onSelect by EventDispatcher<Map<String, Any?>>()
  private val onExpandedChange by EventDispatcher<Map<String, Any?>>()
  private val onFabPress by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      var selected by remember(props.selected.value) { mutableStateOf(props.selected.value) }
      val state = rememberWideNavigationRailState(
        if (props.expanded.value) WideNavigationRailValue.Expanded else WideNavigationRailValue.Collapsed,
      )
      LaunchedEffect(props.expanded.value) { if (props.expanded.value) state.expand() else state.collapse() }
      val expanded = state.targetValue == WideNavigationRailValue.Expanded
      val scope = rememberCoroutineScope()
      WideNavigationRail(
        modifier = fill.fillMaxHeight(),
        state = state,
        windowInsets = WindowInsets(0, 0, 0, 0),
        header = {
          androidx.compose.foundation.layout.Column(Modifier.padding(start = if (expanded) 20.dp else 0.dp)) {
            if (props.showMenuButton.value) {
              IconButton(onClick = {
                if (props.haptics.value) haptic()
                val next = !expanded
                onExpandedChange(mapOf("expanded" to next))
                scope.launch { if (next) state.expand() else state.collapse() }
              }, modifier = Modifier.semantics { contentDescription = if (expanded) "Collapse" else "Expand" }) {
                M3EIcon(if (expanded) "menu_open" else "menu")
              }
            }
            props.fab.value?.let { fab ->
              val click = {
                if (props.haptics.value) haptic()
                onFabPress(mapOf())
              }
              if (expanded && fab.label != null) {
                ExtendedFloatingActionButton(onClick = click, icon = { M3EIcon(fab.icon) }, text = { Text(fab.label!!) })
              } else {
                FloatingActionButton(onClick = click, modifier = Modifier.semantics { fab.label?.let { contentDescription = it } }) { M3EIcon(fab.icon) }
              }
            }
          }
        },
      ) {
        props.items.value.forEachIndexed { index, item ->
          val isSelected = index == selected
          WideNavigationRailItem(
            selected = isSelected,
            onClick = {
              if (props.haptics.value && !isSelected) haptic()
              selected = index
              onSelect(mapOf("index" to index))
            },
            icon = { BadgedIcon(if (isSelected) item.selectedIcon ?: item.icon else item.icon, item.badge) },
            label = { Text(item.label, maxLines = 1) },
            railExpanded = expanded,
            enabled = !item.disabled,
          )
        }
      }
    }
  }
}

// MARK: - Toolbars

data class ToolbarProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("both"),
  val items: MutableState<List<IconItem>> = mutableStateOf(emptyList()),
  val fab: MutableState<IconItem?> = mutableStateOf(null),
  val expanded: MutableState<Boolean> = mutableStateOf(true),
  val vertical: MutableState<Boolean> = mutableStateOf(false),
  val colors: MutableState<String> = mutableStateOf("standard"),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

abstract class ToolbarBaseView(context: Context) : M3EBaseView<ToolbarProps>(context) {
  override val props = ToolbarProps()
  protected val onItemPress by EventDispatcher<Map<String, Any?>>()
  protected val onFabPress by EventDispatcher<Map<String, Any?>>()

  @Composable
  protected fun Items() {
    props.items.value.forEachIndexed { index, item ->
      val press = {
        if (props.haptics.value) haptic()
        onItemPress(mapOf("index" to index))
      }
      val description = Modifier.semantics { item.label?.let { contentDescription = it } }
      if (item.checked != null) {
        IconToggleButton(checked = item.checked == true, onCheckedChange = { press() }, enabled = !item.disabled, modifier = description) {
          M3EIcon(item.icon)
        }
      } else {
        IconButton(onClick = press, enabled = !item.disabled, modifier = description) { M3EIcon(item.icon) }
      }
    }
  }

  @Composable
  protected fun Fab(vibrant: Boolean) {
    val fab = props.fab.value ?: return
    val click = {
      if (props.haptics.value) haptic()
      onFabPress(mapOf())
    }
    val description = Modifier.semantics { fab.label?.let { contentDescription = it } }
    if (vibrant) {
      FloatingToolbarDefaults.VibrantFloatingActionButton(onClick = click, modifier = description) { M3EIcon(fab.icon) }
    } else {
      FloatingToolbarDefaults.StandardFloatingActionButton(onClick = click, modifier = description) { M3EIcon(fab.icon) }
    }
  }
}

class FloatingToolbarView(context: Context) : ToolbarBaseView(context) {
  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      val vibrant = props.colors.value == "vibrant"
      val colors = if (vibrant) FloatingToolbarDefaults.vibrantFloatingToolbarColors() else FloatingToolbarDefaults.standardFloatingToolbarColors()
      val modifier = fill.padding(8.dp)
      if (props.vertical.value) {
        if (props.fab.value != null) {
          VerticalFloatingToolbar(expanded = props.expanded.value, floatingActionButton = { Fab(vibrant) }, modifier = modifier, colors = colors) { Items() }
        } else {
          VerticalFloatingToolbar(expanded = props.expanded.value, modifier = modifier, colors = colors) { Items() }
        }
      } else {
        if (props.fab.value != null) {
          HorizontalFloatingToolbar(expanded = props.expanded.value, floatingActionButton = { Fab(vibrant) }, modifier = modifier, colors = colors) { Items() }
        } else {
          HorizontalFloatingToolbar(expanded = props.expanded.value, modifier = modifier, colors = colors) { Items() }
        }
      }
    }
  }
}

class DockedToolbarView(context: Context) : ToolbarBaseView(context) {
  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, props.autoSize.value) { fill ->
      val vibrant = props.colors.value == "vibrant"
      val o = props.overrides.value
      val c = MaterialTheme.colorScheme
      FlexibleBottomAppBar(
        modifier = fill,
        containerColor = o.container ?: if (vibrant) c.primaryContainer else c.surfaceContainer,
        contentColor = o.content ?: if (vibrant) c.onPrimaryContainer else c.onSurfaceVariant,
        horizontalArrangement = Arrangement.SpaceAround,
        windowInsets = WindowInsets(0, 0, 0, 0),
      ) {
        Items()
        props.fab.value?.let { fab ->
          FloatingActionButton(
            onClick = {
              if (props.haptics.value) haptic()
              onFabPress(mapOf())
            },
            containerColor = if (vibrant) c.primary else c.primaryContainer,
            contentColor = if (vibrant) c.onPrimary else c.onPrimaryContainer,
            elevation = androidx.compose.material3.FloatingActionButtonDefaults.loweredElevation(),
            modifier = Modifier.semantics { fab.label?.let { contentDescription = it } },
          ) { M3EIcon(fab.icon) }
        }
      }
    }
  }
}

// MARK: - Top app bar

data class TopAppBarProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("none"),
  val title: MutableState<String> = mutableStateOf(""),
  val subtitle: MutableState<String?> = mutableStateOf(null),
  val variant: MutableState<String> = mutableStateOf("small"),
  val navigationIcon: MutableState<IconItem?> = mutableStateOf(null),
  val actions: MutableState<List<IconItem>> = mutableStateOf(emptyList()),
  val collapsedFraction: MutableState<Double> = mutableStateOf(0.0),
  val haptics: MutableState<Boolean> = mutableStateOf(true),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class TopAppBarView(context: Context) : M3EBaseView<TopAppBarProps>(context) {
  override val props = TopAppBarProps()
  private val onNavigationPress by EventDispatcher<Map<String, Any?>>()
  private val onActionPress by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, "none") { fill ->
      val fraction = (drivenValue.value ?: props.collapsedFraction.value).toFloat().coerceIn(0f, 1f)
      val state = rememberTopAppBarState()
      val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(state)
      // Drive the bar's own collapse state from JS (scroll position or an Animated value).
      SideEffect {
        state.heightOffset = state.heightOffsetLimit * fraction
        state.contentOffset = if (fraction > 0f) -1f else 0f
      }
      val o = props.overrides.value
      val title: @Composable () -> Unit = { Text(props.title.value, maxLines = 1, overflow = TextOverflow.Ellipsis) }
      val subtitle: (@Composable () -> Unit)? = props.subtitle.value?.let { { Text(it, maxLines = 1) } }
      val nav: @Composable () -> Unit = {
        props.navigationIcon.value?.let { n ->
          IconButton(onClick = {
            if (props.haptics.value) haptic()
            onNavigationPress(mapOf())
          }, modifier = Modifier.semantics { contentDescription = n.label ?: "Back" }) { M3EIcon(n.icon) }
        }
      }
      val actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
        props.actions.value.forEachIndexed { i, a ->
          IconButton(onClick = {
            if (props.haptics.value) haptic()
            onActionPress(mapOf("index" to i))
          }, enabled = !a.disabled, modifier = Modifier.semantics { a.label?.let { contentDescription = it } }) { M3EIcon(a.icon) }
        }
      }
      val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = o.container ?: MaterialTheme.colorScheme.surface,
        titleContentColor = o.content ?: MaterialTheme.colorScheme.onSurface,
      )
      val insets = WindowInsets(0, 0, 0, 0)
      val modifier = fill.fillMaxWidth()
      when (props.variant.value) {
        "medium" -> MediumFlexibleTopAppBar(title = title, modifier = modifier, subtitle = subtitle, navigationIcon = nav,
          actions = actions, windowInsets = insets, colors = colors, scrollBehavior = behavior)
        "large" -> LargeFlexibleTopAppBar(title = title, modifier = modifier, subtitle = subtitle, navigationIcon = nav,
          actions = actions, windowInsets = insets, colors = colors, scrollBehavior = behavior)
        "centerAligned" -> CenterAlignedTopAppBar(title = title, modifier = modifier, navigationIcon = nav, actions = actions,
          windowInsets = insets, colors = colors, scrollBehavior = behavior)
        else -> TopAppBar(title = title, modifier = modifier, navigationIcon = nav, actions = actions, windowInsets = insets,
          colors = colors, scrollBehavior = behavior)
      }
    }
  }
}

// MARK: - Carousel

class CarouselItemRecord : Record {
  @Field var image: String = ""
  @Field var title: String? = null
  @Field var accessibilityLabel: String? = null
}

data class CarouselProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val autoSize: MutableState<String> = mutableStateOf("none"),
  val items: MutableState<List<CarouselItemRecord>> = mutableStateOf(emptyList()),
  val layout: MutableState<String> = mutableStateOf("multiBrowse"),
  val preferredItemWidth: MutableState<Double> = mutableStateOf(186.0),
  val itemSpacing: MutableState<Double> = mutableStateOf(8.0),
  val overrides: MutableState<M3EOverrides> = mutableStateOf(M3EOverrides()),
) : ComposeProps

class CarouselView(context: Context) : M3EBaseView<CarouselProps>(context) {
  override val props = CarouselProps()
  private val onItemPress by EventDispatcher<Map<String, Any?>>()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, "none") { fill ->
      val items = props.items.value
      val state = rememberCarouselState { items.size }
      val spacing = props.itemSpacing.value.toFloat().dp
      val radius = props.overrides.value.cornerRadius?.toFloat()?.dp
      val content: @Composable androidx.compose.material3.carousel.CarouselItemScope.(Int) -> Unit = { i ->
        val item = items[i]
        val shape = radius?.let { androidx.compose.foundation.shape.RoundedCornerShape(it) } ?: MaterialTheme.shapes.extraLarge
        Box(
          Modifier
            .fillMaxSize()
            .maskClip(shape)
            .clickable { onItemPress(mapOf("index" to i)) }
            .semantics { contentDescription = item.accessibilityLabel ?: item.title ?: "Item ${i + 1}" },
        ) {
          val bitmap = rememberM3EImage(M3EImageSource.parse(item.image))
          Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerHighest))
          if (bitmap != null) {
            Image(bitmap = bitmap, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
          }
          item.title?.let {
            // Fade titles out as the item narrows toward its smallest keyline size.
            val info = carouselItemDrawInfo
            Text(it, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1,
              modifier = Modifier.align(Alignment.BottomStart).padding(16.dp).graphicsLayer {
                val range = (info.maxSize - info.minSize).coerceAtLeast(1f)
                alpha = ((info.size - info.minSize) / range * 2f - 0.6f).coerceIn(0f, 1f)
              })
          }
        }
      }
      val modifier = fill.fillMaxSize()
      when (props.layout.value) {
        "uncontained" -> HorizontalUncontainedCarousel(state = state, itemWidth = props.preferredItemWidth.value.toFloat().dp,
          modifier = modifier, itemSpacing = spacing, content = content)
        "hero" -> HorizontalCenteredHeroCarousel(state = state, modifier = modifier, itemSpacing = spacing, content = content)
        else -> HorizontalMultiBrowseCarousel(state = state, preferredItemWidth = props.preferredItemWidth.value.toFloat().dp,
          modifier = modifier, itemSpacing = spacing, content = content)
      }
    }
  }
}
