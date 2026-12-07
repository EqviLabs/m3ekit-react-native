package com.m3e

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Escape hatch from the M3 tokens; any field set here wins. Mirrors `M3EOverrides.swift`. */
class M3EOverrides : Record {
  @Field var containerColor: String? = null
  @Field var contentColor: String? = null
  @Field var checkedContainerColor: String? = null
  @Field var checkedContentColor: String? = null
  @Field var borderColor: String? = null
  @Field var borderWidth: Double? = null
  @Field var cornerRadius: Double? = null
  @Field var pressedCornerRadius: Double? = null
  @Field var checkedCornerRadius: Double? = null
  @Field var height: Double? = null
  @Field var paddingHorizontal: Double? = null
  @Field var iconSize: Double? = null
  @Field var iconSpacing: Double? = null
  @Field var fontSize: Double? = null
  @Field var fontWeight: String? = null
  @Field var fontFamily: String? = null
  @Field var letterSpacing: Double? = null
  @Field var elevation: Double? = null
  @Field var gap: Double? = null

  val container: Color? get() = parseColor(containerColor)
  val content: Color? get() = parseColor(contentColor)
  val checkedContainer: Color? get() = parseColor(checkedContainerColor)
  val checkedContent: Color? get() = parseColor(checkedContentColor)

  fun heightOr(d: Dp): Dp = height?.toFloat()?.dp ?: d
  fun iconSizeOr(d: Dp): Dp = iconSize?.toFloat()?.dp ?: d
  fun iconSpacingOr(d: Dp): Dp = iconSpacing?.toFloat()?.dp ?: d
  fun gapOr(d: Dp): Dp = gap?.toFloat()?.dp ?: d

  fun padding(d: PaddingValues): PaddingValues =
    paddingHorizontal?.let { PaddingValues(horizontal = it.toFloat().dp) } ?: d

  fun text(t: TextStyle): TextStyle {
    val weight = fontWeight?.toIntOrNull()?.let { FontWeight(it) } ?: t.fontWeight
    return t.copy(
      fontSize = fontSize?.toFloat()?.sp ?: t.fontSize,
      fontWeight = weight,
      letterSpacing = letterSpacing?.toFloat()?.sp ?: t.letterSpacing,
      fontFamily = fontFamily?.let { M3EFonts.family(it, weight?.weight ?: 400) } ?: t.fontFamily,
    )
  }

  fun border(default: BorderStroke?, fallbackColor: Color): BorderStroke? {
    if (borderColor == null && borderWidth == null) return default
    val w = borderWidth?.toFloat()?.dp ?: default?.width ?: 1.dp
    val c = parseColor(borderColor) ?: fallbackColor
    return BorderStroke(w, c)
  }

  fun shape(default: Shape): Shape = cornerRadius?.let { RoundedCornerShape(it.toFloat().dp) } ?: default
  fun pressedShape(default: Shape): Shape = pressedCornerRadius?.let { RoundedCornerShape(it.toFloat().dp) } ?: default
  fun checkedShape(default: Shape): Shape = checkedCornerRadius?.let { RoundedCornerShape(it.toFloat().dp) } ?: default
  val hasShape: Boolean get() = cornerRadius != null || pressedCornerRadius != null || checkedCornerRadius != null
}
