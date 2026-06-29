plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.vulmo.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vulmo.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"

        // Base URL for the Vulmo backend. Trailing slash required by Retrofit.
        // Override per build type below if you want to point at a local server.
        buildConfigField("String", "API_BASE_URL", "\"https://api.vulmo.org/\"")

        // The backend's *web* OAuth client id, reused as the Credential Manager serverClientId so
        // the Google ID token's `aud` matches what the backend already verifies. Native sign-in
        // additionally needs an Android OAuth client (package + debug/release SHA-1) registered in
        // the same Google Cloud project — see README / plan §2d.
        buildConfigField(
            "String",
            "GOOGLE_SERVER_CLIENT_ID",
            "\"314723781686-vo0i9vnevu9iv8keih06cibmjimnd25p.apps.googleusercontent.com\"",
        )
    }

    buildTypes {
        debug {
            // Point an emulator at a locally-running backend with: 10.0.2.2 == host machine.
            // buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:8080/\"")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    // Compose (versions managed by the BOM)
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Material Components (Views) — provides the XML window theme
    // (Theme.Material3.DayNight.NoActionBar) used by themes.xml for the splash/first frame.
    implementation("com.google.android.material:material:1.12.0")

    // AndroidX core + lifecycle + activity + navigation
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.navigation:navigation-compose:2.8.3")

    // Hilt (DI)
    implementation("com.google.dagger:hilt-android:2.52")
    ksp("com.google.dagger:hilt-compiler:2.52")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // Networking
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Encrypted token storage
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // Native Google sign-in (Credential Manager + Google ID token)
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
}
