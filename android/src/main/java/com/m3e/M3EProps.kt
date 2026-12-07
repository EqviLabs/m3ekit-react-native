package com.m3e

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.snapshots.Snapshot
import org.json.JSONArray
import org.json.JSONObject
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import java.lang.reflect.WildcardType
import kotlin.reflect.KProperty

/** Marker for a view's props: a data class of `MutableState` fields named like the JS props. */
interface ComposeProps

/** Receiver for a view's composable content. */
object ComposableScope

/** Marker for a nested prop object (menu items, overrides, ...). Fields are filled by name. */
interface Record

/** Documents which properties of a [Record] are read from JS. */
@Target(AnnotationTarget.PROPERTY, AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class Field

/** `private val onPress by EventDispatcher<Map<String, Any?>>()`, then `onPress(mapOf(...))`. */
class EventDispatcher<T : Map<String, Any?>> {
  operator fun getValue(thisRef: M3EBaseView<*>, property: KProperty<*>): (T) -> Unit =
    { payload -> thisRef.emitter(property.name, payload) }
}

/**
 * Copies a JS props object into a [ComposeProps] instance by field name, converting values to each
 * field's declared type. Props missing from [values] go back to their defaults.
 */
internal object M3EPropBinder {
  private val defaultsCache = HashMap<Class<*>, Any>()

  fun apply(target: ComposeProps, values: Map<String, Any?>, skip: Set<String>) {
    val cls = target.javaClass
    val defaults = defaultsCache.getOrPut(cls) { cls.getDeclaredConstructor().newInstance() }
    Snapshot.withMutableSnapshot {
      for (field in cls.declaredFields) {
        if (field.name in skip || !MutableState::class.java.isAssignableFrom(field.type)) continue
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val state = field.get(target) as MutableState<Any?>
        val type = (field.genericType as? ParameterizedType)?.actualTypeArguments?.firstOrNull() ?: continue
        val next = if (values.containsKey(field.name)) convert(values[field.name], type)
          else (field.get(defaults) as MutableState<*>).value
        if (state.value != next) state.value = next
      }
    }
  }

  private fun convert(value: Any?, type: Type): Any? {
    if (value == null || value == JSONObject.NULL) return null
    return when (type) {
      is WildcardType -> convert(value, type.upperBounds.first())
      is ParameterizedType -> {
        val raw = type.rawType as Class<*>
        if (List::class.java.isAssignableFrom(raw)) {
          val item = type.actualTypeArguments.first()
          (value as? List<*>)?.map { convert(it, item) }
        } else value
      }
      is Class<*> -> when {
        type == String::class.java -> value.toString()
        type == java.lang.Integer::class.java || type == Int::class.javaPrimitiveType -> (value as? Number)?.toInt()
        type == java.lang.Double::class.java || type == Double::class.javaPrimitiveType -> (value as? Number)?.toDouble()
        type == java.lang.Float::class.java || type == Float::class.javaPrimitiveType -> (value as? Number)?.toFloat()
        type == java.lang.Boolean::class.java || type == Boolean::class.javaPrimitiveType -> value as? Boolean
        Record::class.java.isAssignableFrom(type) -> record(type, value as? Map<*, *> ?: return null)
        else -> value
      }
      else -> value
    }
  }

  private fun record(type: Class<*>, values: Map<*, *>): Any {
    val instance = type.getDeclaredConstructor().newInstance()
    for (field in type.declaredFields) {
      if (!values.containsKey(field.name) || java.lang.reflect.Modifier.isStatic(field.modifiers)) continue
      field.isAccessible = true
      field.set(instance, convert(values[field.name], field.genericType))
    }
    return instance
  }
}

/** org.json → plain Kotlin maps and lists. */
internal object M3EJson {
  fun parse(json: String?): Map<String, Any?> =
    if (json.isNullOrEmpty()) emptyMap() else toMap(JSONObject(json))

  private fun toMap(o: JSONObject): Map<String, Any?> =
    o.keys().asSequence().associateWith { unwrap(o.get(it)) }

  private fun unwrap(v: Any?): Any? = when (v) {
    is JSONObject -> toMap(v)
    is JSONArray -> (0 until v.length()).map { unwrap(v.get(it)) }
    JSONObject.NULL -> null
    else -> v
  }
}
