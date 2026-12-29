plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.minsang.halmoniphonics"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.minsang.halmoniphonics"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Pure Android framework (android.app.Activity + WebView + TextToSpeech).
    // No third-party libraries are needed, which keeps the APK small and fully offline-capable.
}
