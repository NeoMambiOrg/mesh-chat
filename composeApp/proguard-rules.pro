# Neo Mambi offline chat — R8 / ProGuard rules (release build).
#
# Reglas mínimas para preservar:
#  - Tipos serializables con kotlinx-serialization
#  - Clases invocadas por reflexión por el SDK Android (BluetoothGattCallback,
#    MediaRecorder/MediaPlayer listeners, EncryptedSharedPreferences)
#  - Las reglas de la SDK Freedom Mesh llegan como consumer rules de su AAR.

###############################################################################
# Kotlin metadata + coroutines
###############################################################################
-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Signature, Exceptions
-keep class kotlin.Metadata { *; }
-keep class kotlin.coroutines.Continuation { *; }
-dontwarn kotlinx.coroutines.**

###############################################################################
# kotlinx.serialization — los serializers se buscan por reflexión sobre los
# `@Serializable` data classes. La regla canónica recomendada por JetBrains.
###############################################################################
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class ** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class **$$serializer { *; }

###############################################################################
# Android Bluetooth / Media — callbacks invocados por el SDK por reflexión.
# Sin estas reglas R8 puede inlinear/renombrar métodos que el framework espera.
###############################################################################
-keep class * extends android.bluetooth.BluetoothGattCallback { *; }
-keep class * extends android.bluetooth.le.ScanCallback { *; }
-keep class * extends android.bluetooth.BluetoothGattServerCallback { *; }
-keep class * extends android.bluetooth.le.AdvertiseCallback { *; }
-keep class android.media.MediaPlayer$OnCompletionListener { *; }
-keep class android.media.MediaPlayer$OnErrorListener { *; }
-keep class android.media.MediaRecorder$OnInfoListener { *; }

###############################################################################
# AndroidX Security (EncryptedSharedPreferences) — usa Tink, que carga clases
# por reflexión. Las reglas oficiales viven en el AAR pero blindamos por si
# alguna actualización las rompe.
###############################################################################
-keep class androidx.security.crypto.** { *; }
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**

###############################################################################
# Ktor + OkHttp — el HttpClient está presente como dependencia transitiva por
# la rama "online". En la app offline no se invoca, pero R8 puede quejarse de
# referencias missing si no silenciamos.
###############################################################################
-dontwarn io.ktor.**
-dontwarn okhttp3.**
-dontwarn okio.**

###############################################################################
# Coil 3 (AsyncImage) — usa SVG decoder y reflection sobre fetchers.
###############################################################################
-keep class coil3.** { *; }
-dontwarn coil3.**
