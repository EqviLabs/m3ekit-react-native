package com.m3e

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

/** An image sent from JS: `image:{"uri":...,"tint":true}`, `asset:name`, or a plain URL. */
data class M3EImageSource(val uri: String, val tint: Boolean) {
  companion object {
    fun parse(raw: String): M3EImageSource = when {
      raw.startsWith("image:") -> try {
        val o = JSONObject(raw.removePrefix("image:"))
        M3EImageSource(o.optString("uri"), o.optBoolean("tint", true))
      } catch (_: Throwable) {
        M3EImageSource("", false)
      }
      raw.startsWith("asset:") -> M3EImageSource(raw.removePrefix("asset:"), true)
      else -> M3EImageSource(raw, false)
    }
  }
}

/** Decodes and caches images from http(s) URLs (dev server), files, and drawable resources (release builds). */
object M3EImageLoader {
  private val cache = object : LruCache<String, Bitmap>(16 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap) = value.byteCount
  }

  fun cached(uri: String): Bitmap? = cache.get(uri)

  suspend fun load(context: android.content.Context, uri: String): Bitmap? {
    if (uri.isEmpty()) return null
    cache.get(uri)?.let { return it }
    val bitmap = withContext(Dispatchers.IO) {
      try {
        when {
          uri.startsWith("http://") || uri.startsWith("https://") -> URL(uri).openStream().use { BitmapFactory.decodeStream(it) }
          uri.startsWith("file://") -> BitmapFactory.decodeFile(uri.removePrefix("file://"))
          uri.startsWith("/") -> BitmapFactory.decodeFile(uri)
          else -> {
            // Release builds: RN bundles `require()`d images as drawable resources named by the uri.
            val res = context.resources
            val id = res.getIdentifier(uri, "drawable", context.packageName)
            if (id != 0) BitmapFactory.decodeResource(res, id) else null
          }
        }
      } catch (_: Throwable) {
        null
      }
    }
    if (bitmap != null) cache.put(uri, bitmap)
    return bitmap
  }
}

@Composable
fun rememberM3EImage(source: M3EImageSource): ImageBitmap? {
  val context = LocalContext.current
  val image by produceState<ImageBitmap?>(M3EImageLoader.cached(source.uri)?.asImageBitmap(), source.uri) {
    value = M3EImageLoader.load(context, source.uri)?.asImageBitmap()
  }
  return image
}
