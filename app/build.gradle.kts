plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Consistent signing for in-place updates: CI provides a stable keystore
// via environment variables (from GitHub Secrets), so every published APK
// has the same signature and Android installs it over the previous version
// without uninstalling. Without the env vars (local builds), the default
// debug signing is used as before.
val envKeystorePath: String? = System.getenv("KEYSTORE_PATH")
val envKeystorePassword: String? = System.getenv("KEYSTORE_PASSWORD")
val envKeyAlias: String? = System.getenv("KEY_ALIAS")
val envKeyPassword: String? = System.getenv("KEY_PASSWORD")
// Fall back to the keystore password when KEY_PASSWORD is missing/blank:
// keytool-generated keystores commonly use the same password for both, and
// a missing secret must not break packaging with a half-configured signer.
val effectiveKeyPassword: String? =
    envKeyPassword?.takeIf { it.isNotBlank() } ?: envKeystorePassword
val hasStableSigning = !envKeystorePath.isNullOrBlank() &&
    !envKeystorePassword.isNullOrBlank() && !envKeyAlias.isNullOrBlank() &&
    !effectiveKeyPassword.isNullOrBlank() && file(envKeystorePath).exists()

// Monotonic versionCode in CI: 1000 + GitHub run number, so every release
// is newer than the last and Android accepts it as an update. The in-app
// updater compares against this scheme (release tag v1.0.<run number>).
val ciRunNumber: Int? = (System.getenv("CI_VERSION_CODE")
    ?: System.getenv("GITHUB_RUN_NUMBER"))?.toIntOrNull()

android {
    namespace = "cyou.shanto.apraxcode"
    compileSdk = 35

    signingConfigs {
        if (hasStableSigning) {
            create("stable") {
                storeFile = file(envKeystorePath!!)
                storePassword = envKeystorePassword
                keyAlias = envKeyAlias
                this.keyPassword = effectiveKeyPassword
            }
        }
    }

    defaultConfig {
        applicationId = "cyou.shanto.apraxcode"
        // API 24 = Android 7.0. Pure Kotlin, no native libraries, no Play
        // Services: one universal APK for 32/64-bit ARM and x86 devices.
        minSdk = 24
        targetSdk = 35
        versionCode = if (ciRunNumber != null) 1000 + ciRunNumber else 11
        versionName = if (ciRunNumber != null) "1.10.$ciRunNumber" else "1.10"
    }

    buildTypes {
        debug {
            if (hasStableSigning) {
                signingConfig = signingConfigs.getByName("stable")
            }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Stable CI keystore when available (in-place updates);
            // otherwise the debug key so local APKs can be sideloaded.
            signingConfig = signingConfigs.getByName(
                if (hasStableSigning) "stable" else "debug")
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
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
