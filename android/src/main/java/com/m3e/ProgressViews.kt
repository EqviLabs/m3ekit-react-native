@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.m3e

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

data class LoadingIndicatorProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val progress: MutableState<Double> = mutableStateOf(-1.0),
  val contained: MutableState<Boolean> = mutableStateOf(false),
  val color: MutableState<String?> = mutableStateOf(null),
  val containerColor: MutableState<String?> = mutableStateOf(null),
  val shapes: MutableState<List<String>?> = mutableStateOf(null),
) : ComposeProps

class LoadingIndicatorView(context: Context) :
  M3EBaseView<LoadingIndicatorProps>(context) {
  override val props = LoadingIndicatorProps()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, "none") { modifier ->
      if (!isOnScreen.value) return@Themed
      val names = props.shapes.value
      val polygons = remember(names) { names?.takeIf { it.size >= 2 }?.map(::materialShape) }
      val p = drivenValue.value ?: props.progress.value
      val contained = props.contained.value
      val color = parseColor(props.color.value)
      val container = parseColor(props.containerColor.value)
      val determinate = p >= 0
      val animated by animateFloatAsState(p.toFloat().coerceIn(0f, 1f), MaterialTheme.motionScheme.defaultEffectsSpec())
      if (contained) {
        val c = color ?: LoadingIndicatorDefaults.containedIndicatorColor
        val bg = container ?: LoadingIndicatorDefaults.containedContainerColor
        if (determinate) {
          ContainedLoadingIndicator(progress = { animated }, modifier = modifier, containerColor = bg, indicatorColor = c,
            polygons = polygons ?: LoadingIndicatorDefaults.DeterminateIndicatorPolygons)
        } else {
          ContainedLoadingIndicator(modifier = modifier, containerColor = bg, indicatorColor = c,
            polygons = polygons ?: LoadingIndicatorDefaults.IndeterminateIndicatorPolygons)
        }
      } else {
        val c = color ?: LoadingIndicatorDefaults.indicatorColor
        if (determinate) {
          LoadingIndicator(progress = { animated }, modifier = modifier, color = c,
            polygons = polygons ?: LoadingIndicatorDefaults.DeterminateIndicatorPolygons)
        } else {
          LoadingIndicator(modifier = modifier, color = c, polygons = polygons ?: LoadingIndicatorDefaults.IndeterminateIndicatorPolygons)
        }
      }
    }
  }
}

data class WavyProgressProps(
  val themeId: MutableState<Int> = mutableStateOf(0),
  val variant: MutableState<String> = mutableStateOf("linear"),
  val progress: MutableState<Double> = mutableStateOf(-1.0),
  val color: MutableState<String?> = mutableStateOf(null),
  val trackColor: MutableState<String?> = mutableStateOf(null),
  val amplitude: MutableState<Double> = mutableStateOf(-1.0),
  val wavelength: MutableState<Double> = mutableStateOf(0.0),
  val waveSpeed: MutableState<Double> = mutableStateOf(-1.0),
  val thickness: MutableState<Double> = mutableStateOf(4.0),
  val trackThickness: MutableState<Double> = mutableStateOf(4.0),
  val gapSize: MutableState<Double> = mutableStateOf(4.0),
  val showStopIndicator: MutableState<Boolean> = mutableStateOf(true),
  val flat: MutableState<Boolean> = mutableStateOf(false),
) : ComposeProps

class WavyProgressView(context: Context) :
  M3EBaseView<WavyProgressProps>(context) {
  override val props = WavyProgressProps()

  @Composable
  override fun ComposableScope.Content() {
    Themed(props.themeId.value, "none") { _ ->
      if (!isOnScreen.value) return@Themed
      val density = LocalDensity.current
      val p = drivenValue.value ?: props.progress.value
      val determinate = p >= 0
      val color = parseColor(props.color.value) ?: WavyProgressIndicatorDefaults.indicatorColor
      val track = parseColor(props.trackColor.value) ?: WavyProgressIndicatorDefaults.trackColor
      val stroke = with(density) { Stroke(props.thickness.value.toFloat().dp.toPx(), cap = StrokeCap.Round) }
      val trackStroke = with(density) { Stroke(props.trackThickness.value.toFloat().dp.toPx(), cap = StrokeCap.Round) }
      val gap = props.gapSize.value.toFloat().dp
      val amp = props.amplitude.value
      val animated by animateFloatAsState(p.toFloat().coerceIn(0f, 1f), WavyProgressIndicatorDefaults.ProgressAnimationSpec)
      val circular = props.variant.value == "circular"
      val fill = if (circular) Modifier.fillMaxSize() else Modifier.fillMaxWidth()

      if (props.flat.value) {
        if (circular) {
          if (determinate) CircularProgressIndicator(progress = { animated }, modifier = fill, color = color, trackColor = track, gapSize = gap)
          else CircularProgressIndicator(modifier = fill, color = color, trackColor = track, gapSize = gap)
        } else {
          if (determinate && props.showStopIndicator.value) LinearProgressIndicator(progress = { animated }, modifier = fill, color = color, trackColor = track, gapSize = gap)
          else if (determinate) LinearProgressIndicator(progress = { animated }, modifier = fill, color = color, trackColor = track, gapSize = gap, drawStopIndicator = {})
          else LinearProgressIndicator(modifier = fill, color = color, trackColor = track, gapSize = gap)
        }
        return@Themed
      }

      if (circular) {
        val wl = if (props.wavelength.value > 0) props.wavelength.value.toFloat().dp else WavyProgressIndicatorDefaults.CircularWavelength
        val ws = if (props.waveSpeed.value >= 0) props.waveSpeed.value.toFloat().dp else wl
        if (determinate) {
          CircularWavyProgressIndicator(
            progress = { animated }, modifier = fill, color = color, trackColor = track, stroke = stroke,
            trackStroke = trackStroke, gapSize = gap,
            amplitude = if (amp >= 0) ({ amp.toFloat() }) else WavyProgressIndicatorDefaults.indicatorAmplitude,
            wavelength = wl, waveSpeed = ws,
          )
        } else {
          CircularWavyProgressIndicator(
            modifier = fill, color = color, trackColor = track, stroke = stroke, trackStroke = trackStroke,
            gapSize = gap, amplitude = if (amp >= 0) amp.toFloat() else 1f, wavelength = wl, waveSpeed = ws,
          )
        }
      } else {
        val wl = if (props.wavelength.value > 0) props.wavelength.value.toFloat().dp
        else if (determinate) WavyProgressIndicatorDefaults.LinearDeterminateWavelength
        else WavyProgressIndicatorDefaults.LinearIndeterminateWavelength
        val ws = if (props.waveSpeed.value >= 0) props.waveSpeed.value.toFloat().dp else wl
        if (determinate) {
          LinearWavyProgressIndicator(
            progress = { animated }, modifier = fill, color = color, trackColor = track, stroke = stroke,
            trackStroke = trackStroke, gapSize = gap,
            stopSize = if (props.showStopIndicator.value) WavyProgressIndicatorDefaults.LinearTrackStopIndicatorSize else 0.dp,
            amplitude = if (amp >= 0) ({ amp.toFloat() }) else WavyProgressIndicatorDefaults.indicatorAmplitude,
            wavelength = wl, waveSpeed = ws,
          )
        } else {
          LinearWavyProgressIndicator(
            modifier = fill, color = color, trackColor = track, stroke = stroke, trackStroke = trackStroke,
            gapSize = gap, amplitude = if (amp >= 0) amp.toFloat() else 1f, wavelength = wl, waveSpeed = ws,
          )
        }
      }
    }
  }
}
