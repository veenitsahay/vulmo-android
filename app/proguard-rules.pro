# Retrofit / OkHttp / Gson keep rules. Release builds aren't minified yet
# (isMinifyEnabled = false), so these are a safety net for when you enable R8.

# Retrofit
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions

# Gson: keep DTO field names (we rely on them matching the JSON)
-keep class com.vulmo.app.data.remote.dto.** { *; }
-keepattributes *Annotation*
