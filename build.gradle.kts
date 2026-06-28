// Top-level build file. Plugin versions are declared here once (apply false) and
// applied in the module build files. Versions chosen to be mutually compatible
// (Kotlin 2.0 + the dedicated Compose compiler plugin + AGP 8.7).
plugins {
    id("com.android.application") version "8.7.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.25" apply false
    id("com.google.dagger.hilt.android") version "2.52" apply false
}
