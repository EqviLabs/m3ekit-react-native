@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.m3e

import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.graphics.shapes.RoundedPolygon

/** Parsed theme coming from `createTheme()` in JS. */
data class M3EThemeData(
  val dark: Boolean,
  val colors: ColorScheme,
  val typography: Typography,
  val shapes: Shapes,
  val motion: MotionScheme,
)

/** Every theme registered by `<M3EProvider>`. Snapshot state, so views recompose on change. */
object M3EThemeRegistry {
  val themes = mutableStateMapOf<Int, M3EThemeData>()

  fun register(id: Int, raw: Map<String, Any?>) {
    val data = parse(raw)
    Snapshot.withMutableSnapshot { themes[id] = data }
  }

  private val registered = HashMap<Int, String>()

  /**
   * Registers the theme JSON sent with a view (once per distinct theme) and returns its id.
   * An empty string means "no provider": id 0, the baseline theme following system dark mode.
   */
  /** App assets, used to resolve custom font families (set on first use). */
  internal var assets: android.content.res.AssetManager? = null

  fun ensure(json: String): Int {
    if (json.isEmpty()) return 0
    val id = json.hashCode().let { if (it == 0) 1 else it }
    if (registered[id] != json) {
      registered[id] = json
      register(id, M3EJson.parse(json))
    }
    return id
  }

  fun unregister(id: Int) {
    Snapshot.withMutableSnapshot { themes.remove(id) }
  }

  @Suppress("UNCHECKED_CAST")
  private fun parse(raw: Map<String, Any?>): M3EThemeData {
    val dark = raw["dark"] as? Boolean ?: false
    val c = (raw["colors"] as? Map<String, Any?>).orEmpty().mapValues { parseColor(it.value as? String) }
    val base = if (dark) darkColorScheme() else lightColorScheme()
    fun col(k: String, d: Color) = c[k] ?: d
    val colors = base.copy(
      primary = col("primary", base.primary), onPrimary = col("onPrimary", base.onPrimary),
      primaryContainer = col("primaryContainer", base.primaryContainer), onPrimaryContainer = col("onPrimaryContainer", base.onPrimaryContainer),
      inversePrimary = col("inversePrimary", base.inversePrimary),
      secondary = col("secondary", base.secondary), onSecondary = col("onSecondary", base.onSecondary),
      secondaryContainer = col("secondaryContainer", base.secondaryContainer), onSecondaryContainer = col("onSecondaryContainer", base.onSecondaryContainer),
      tertiary = col("tertiary", base.tertiary), onTertiary = col("onTertiary", base.onTertiary),
      tertiaryContainer = col("tertiaryContainer", base.tertiaryContainer), onTertiaryContainer = col("onTertiaryContainer", base.onTertiaryContainer),
      background = col("background", base.background), onBackground = col("onBackground", base.onBackground),
      surface = col("surface", base.surface), onSurface = col("onSurface", base.onSurface),
      surfaceVariant = col("surfaceVariant", base.surfaceVariant), onSurfaceVariant = col("onSurfaceVariant", base.onSurfaceVariant),
      surfaceTint = col("surfaceTint", base.surfaceTint), inverseSurface = col("inverseSurface", base.inverseSurface),
      inverseOnSurface = col("inverseOnSurface", base.inverseOnSurface),
      error = col("error", base.error), onError = col("onError", base.onError),
      errorContainer = col("errorContainer", base.errorContainer), onErrorContainer = col("onErrorContainer", base.onErrorContainer),
      outline = col("outline", base.outline), outlineVariant = col("outlineVariant", base.outlineVariant), scrim = col("scrim", base.scrim),
      surfaceBright = col("surfaceBright", base.surfaceBright), surfaceDim = col("surfaceDim", base.surfaceDim),
      surfaceContainer = col("surfaceContainer", base.surfaceContainer), surfaceContainerHigh = col("surfaceContainerHigh", base.surfaceContainerHigh),
      surfaceContainerHighest = col("surfaceContainerHighest", base.surfaceContainerHighest),
      surfaceContainerLow = col("surfaceContainerLow", base.surfaceContainerLow), surfaceContainerLowest = col("surfaceContainerLowest", base.surfaceContainerLowest),
      primaryFixed = col("primaryFixed", base.primaryFixed), primaryFixedDim = col("primaryFixedDim", base.primaryFixedDim),
      onPrimaryFixed = col("onPrimaryFixed", base.onPrimaryFixed), onPrimaryFixedVariant = col("onPrimaryFixedVariant", base.onPrimaryFixedVariant),
      secondaryFixed = col("secondaryFixed", base.secondaryFixed), secondaryFixedDim = col("secondaryFixedDim", base.secondaryFixedDim),
      onSecondaryFixed = col("onSecondaryFixed", base.onSecondaryFixed), onSecondaryFixedVariant = col("onSecondaryFixedVariant", base.onSecondaryFixedVariant),
      tertiaryFixed = col("tertiaryFixed", base.tertiaryFixed), tertiaryFixedDim = col("tertiaryFixedDim", base.tertiaryFixedDim),
      onTertiaryFixed = col("onTertiaryFixed", base.onTertiaryFixed), onTertiaryFixedVariant = col("onTertiaryFixedVariant", base.onTertiaryFixedVariant),
    )

    val type = (raw["typography"] as? Map<String, Any?>).orEmpty()
    fun style(k: String, d: TextStyle): TextStyle {
      val m = type[k] as? Map<String, Any?> ?: return d
      return d.copy(
        fontSize = (m["fontSize"] as? Number)?.toFloat()?.sp ?: d.fontSize,
        lineHeight = (m["lineHeight"] as? Number)?.toFloat()?.sp ?: d.lineHeight,
        letterSpacing = (m["letterSpacing"] as? Number)?.toFloat()?.sp ?: d.letterSpacing,
        fontWeight = (m["fontWeight"] as? String)?.toIntOrNull()?.let { FontWeight(it) } ?: d.fontWeight,
        fontFamily = (m["fontFamily"] as? String)?.let { M3EFonts.family(it, (m["fontWeight"] as? String)?.toIntOrNull() ?: d.fontWeight?.weight ?: 400) } ?: d.fontFamily,
      )
    }
    val t = Typography()
    val typography = Typography(
      displayLarge = style("displayLarge", t.displayLarge), displayMedium = style("displayMedium", t.displayMedium),
      displaySmall = style("displaySmall", t.displaySmall), headlineLarge = style("headlineLarge", t.headlineLarge),
      headlineMedium = style("headlineMedium", t.headlineMedium), headlineSmall = style("headlineSmall", t.headlineSmall),
      titleLarge = style("titleLarge", t.titleLarge), titleMedium = style("titleMedium", t.titleMedium),
      titleSmall = style("titleSmall", t.titleSmall), bodyLarge = style("bodyLarge", t.bodyLarge),
      bodyMedium = style("bodyMedium", t.bodyMedium), bodySmall = style("bodySmall", t.bodySmall),
      labelLarge = style("labelLarge", t.labelLarge), labelMedium = style("labelMedium", t.labelMedium),
      labelSmall = style("labelSmall", t.labelSmall),
    )

    val s = (raw["shapes"] as? Map<String, Any?>).orEmpty()
    fun r(k: String, d: Float) = RoundedCornerShape(((s[k] as? Number)?.toFloat() ?: d).dp)
    // `none` and `full` are fixed by definition; the other 8 tokens are all configurable.
    val shapes = Shapes(
      extraSmall = r("extraSmall", 4f), small = r("small", 8f), medium = r("medium", 12f),
      large = r("large", 16f), extraLarge = r("extraLarge", 28f),
      largeIncreased = r("largeIncreased", 20f), extraLargeIncreased = r("extraLargeIncreased", 32f),
      extraExtraLarge = r("extraExtraLarge", 48f),
    )

    val m = (raw["motion"] as? Map<String, Any?>).orEmpty()
    val motion = if ((m["defaultSpatial"] as? Map<String, Any?>)?.get("stiffness") == 700.0) {
      MotionScheme.standard()
    } else {
      CustomMotionScheme(m)
    }
    return M3EThemeData(dark, colors, typography, shapes, motion)
  }
}

/** A MotionScheme built from the JS spring tokens. */
@Suppress("UNCHECKED_CAST")
private class CustomMotionScheme(private val raw: Map<String, Any?>) : MotionScheme {
  private fun read(key: String, damping: Float, stiffness: Float): Pair<Float, Float> {
    val m = raw[key] as? Map<String, Any?> ?: return damping to stiffness
    return ((m["dampingRatio"] as? Number)?.toFloat() ?: damping) to ((m["stiffness"] as? Number)?.toFloat() ?: stiffness)
  }
  private val ds = read("defaultSpatial", 0.8f, 380f)
  private val fs = read("fastSpatial", 0.6f, 800f)
  private val ss = read("slowSpatial", 0.8f, 200f)
  private val de = read("defaultEffects", 1f, 1600f)
  private val fe = read("fastEffects", 1f, 3800f)
  private val se = read("slowEffects", 1f, 800f)

  override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = spring(ds.first, ds.second)
  override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = spring(fs.first, fs.second)
  override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = spring(ss.first, ss.second)
  override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = spring(de.first, de.second)
  override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = spring(fe.first, fe.second)
  override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = spring(se.first, se.second)
}

/** Wraps content in the registered theme (or the M3E baseline following system dark mode). */
@Composable
fun M3EThemed(themeId: Int, content: @Composable () -> Unit) {
  val theme = M3EThemeRegistry.themes[themeId]
  if (theme != null) {
    MaterialExpressiveTheme(
      colorScheme = theme.colors,
      typography = theme.typography,
      shapes = theme.shapes,
      motionScheme = theme.motion,
      content = content,
    )
  } else {
    val dark = isSystemInDarkTheme()
    MaterialExpressiveTheme(
      colorScheme = if (dark) darkColorScheme() else lightColorScheme(),
      motionScheme = MotionScheme.expressive(),
      content = content,
    )
  }
}

fun parseColor(s: String?): Color? {
  if (s.isNullOrBlank()) return null
  return try {
    var str = s.trim()
    if (str.startsWith("#") && str.length == 9) {
      // #RRGGBBAA (web) -> #AARRGGBB (Android)
      str = "#" + str.substring(7, 9) + str.substring(1, 7)
    }
    Color(android.graphics.Color.parseColor(str))
  } catch (_: Throwable) {
    null
  }
}

/** Maps the JS shape names to the official `MaterialShapes` polygons. */
fun materialShape(name: String): RoundedPolygon = when (name.lowercase()) {
  "circle" -> MaterialShapes.Circle
  "square" -> MaterialShapes.Square
  "slanted" -> MaterialShapes.Slanted
  "arch" -> MaterialShapes.Arch
  "fan" -> MaterialShapes.Fan
  "arrow" -> MaterialShapes.Arrow
  "semicircle" -> MaterialShapes.SemiCircle
  "oval" -> MaterialShapes.Oval
  "pill" -> MaterialShapes.Pill
  "triangle" -> MaterialShapes.Triangle
  "diamond" -> MaterialShapes.Diamond
  "clamshell" -> MaterialShapes.ClamShell
  "pentagon" -> MaterialShapes.Pentagon
  "gem" -> MaterialShapes.Gem
  "sunny" -> MaterialShapes.Sunny
  "verysunny" -> MaterialShapes.VerySunny
  "cookie4sided" -> MaterialShapes.Cookie4Sided
  "cookie6sided" -> MaterialShapes.Cookie6Sided
  "cookie7sided" -> MaterialShapes.Cookie7Sided
  "cookie9sided" -> MaterialShapes.Cookie9Sided
  "cookie12sided" -> MaterialShapes.Cookie12Sided
  "ghostish" -> MaterialShapes.Ghostish
  "clover4leaf" -> MaterialShapes.Clover4Leaf
  "clover8leaf" -> MaterialShapes.Clover8Leaf
  "burst" -> MaterialShapes.Burst
  "softburst" -> MaterialShapes.SoftBurst
  "boom" -> MaterialShapes.Boom
  "softboom" -> MaterialShapes.SoftBoom
  "flower" -> MaterialShapes.Flower
  "puffy" -> MaterialShapes.Puffy
  "puffydiamond" -> MaterialShapes.PuffyDiamond
  "pixelcircle" -> MaterialShapes.PixelCircle
  "pixeltriangle" -> MaterialShapes.PixelTriangle
  "bun" -> MaterialShapes.Bun
  "heart" -> MaterialShapes.Heart
  else -> MaterialShapes.Circle
}

/** Resolves React Native font family names (assets/fonts, linked or registered fonts) for Compose. */
object M3EFonts {
  private val cache = HashMap<String, FontFamily>()

  fun family(name: String, weight: Int): FontFamily {
    if (name.isBlank()) return FontFamily.Default
    val key = "$name:$weight"
    return cache.getOrPut(key) {
      try {
        val tf = com.facebook.react.common.assets.ReactFontManager.getInstance()
          .getTypeface(name, weight, false, M3EThemeRegistry.assets)
        FontFamily(androidx.compose.ui.text.font.Typeface(tf))
      } catch (_: Throwable) {
        FontFamily.Default
      }
    }
  }
}
