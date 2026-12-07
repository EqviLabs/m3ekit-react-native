# Material icons are resolved by name via reflection.
-keep class androidx.compose.material.icons.filled.** { *; }
-keep class androidx.compose.material.icons.automirrored.filled.** { *; }
# Props are bound to JS by field name via reflection; the binder reads each field's generic type
# (MutableState<T>), so the Signature attribute must survive R8 too.
-keepattributes Signature,InnerClasses,EnclosingMethod
# R8 full mode drops type arguments of generic classes that are not kept.
-keep,allowobfuscation,allowshrinking interface androidx.compose.runtime.MutableState
-keep,allowobfuscation,allowshrinking interface androidx.compose.runtime.State
-keep class com.m3e.** { *; }
