package com.m3e

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.size

/**
 * Resolves Material icon names ("add", "favorite_border", "arrow_back") to `Icons.Filled.*`
 * by reflection, so apps that add `material-icons-extended` get every icon with no code change.
 * SF Symbol names (containing ".") are mapped through a small table.
 */
object M3EIcons {
  private val cache = HashMap<String, ImageVector?>()

  private val sfToMaterial = mapOf(
    "plus" to "add", "xmark" to "close", "checkmark" to "check", "pencil" to "edit", "trash" to "delete",
    "heart" to "favorite_border", "heart.fill" to "favorite", "star.fill" to "star", "magnifyingglass" to "search",
    "gearshape" to "settings", "house" to "home", "person" to "person", "envelope" to "email",
    "paperplane" to "send", "phone" to "call", "bell" to "notifications", "chevron.down" to "keyboard_arrow_down",
    "chevron.up" to "keyboard_arrow_up", "arrow.left" to "arrow_back", "arrow.right" to "arrow_forward",
    "square.and.arrow.up" to "share", "ellipsis" to "more_vert", "line.3.horizontal" to "menu",
  )

  private fun pascal(name: String) =
    name.split('_', '-', ' ').filter { it.isNotEmpty() }.joinToString("") { it.replaceFirstChar(Char::uppercase) }

  fun resolve(raw: String): ImageVector = resolveOrNull(raw) ?: Icons.Filled.Add

  fun resolveOrNull(raw: String): ImageVector? {
    val name = sfToMaterial[raw] ?: raw
    return cache.getOrPut(name) {
      val p = pascal(name)
      val candidates = listOf(
        "androidx.compose.material.icons.filled.${p}Kt" to "get$p",
        "androidx.compose.material.icons.automirrored.filled.${p}Kt" to "get$p",
      )
      candidates.firstNotNullOfOrNull { (cls, getter) ->
        try {
          val c = Class.forName(cls)
          val owner = if (cls.contains("automirrored")) Icons.AutoMirrored.Filled else Icons.Filled
          c.getMethod(getter, owner::class.java).invoke(null, owner) as? ImageVector
        } catch (_: Throwable) {
          null
        }
      }
    }
  }
}

/**
 * An icon: a Material icon name, `"image:{json}"` (an image from JS: `{uri, scale, tint}`) or
 * `"asset:name"` (a drawable resource). Images are tinted with the content color unless `tint` is false.
 */
@Composable
fun M3EIcon(name: String, size: Dp? = null, contentDescription: String? = null) {
  val sizeModifier = if (size != null) Modifier.size(size) else Modifier
  if (name.startsWith("image:") || name.startsWith("asset:")) {
    val source = M3EImageSource.parse(name)
    val bitmap = rememberM3EImage(source) ?: return
    if (source.tint) {
      Icon(bitmap = bitmap, contentDescription = contentDescription, modifier = sizeModifier)
    } else {
      androidx.compose.foundation.Image(bitmap = bitmap, contentDescription = contentDescription, modifier = sizeModifier)
    }
    return
  }
  // Unknown icon: render nothing rather than a misleading placeholder.
  val vector = M3EIcons.resolveOrNull(name) ?: return
  Icon(
    imageVector = vector,
    contentDescription = contentDescription,
    modifier = if (size != null) Modifier.size(size) else Modifier,
  )
}
