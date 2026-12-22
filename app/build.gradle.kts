plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Set when a release is built from a tag such as v1.2.0.
val releaseVersion = Regex("""v(\d+)\.(\d+)\.(\d+)""").matchEntire(System.getenv("RELEASE_TAG").orEmpty())
val releaseKeystore: String? = System.getenv("ANDROID_KEYSTORE_FILE")

android {
    namespace = "com.binbi.flipclock"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.binbi.flipclock"
        minSdk = 26
        targetSdk = 34
        // v1.2.3 becomes 10203, so every release counts as newer than the last.
        versionCode = releaseVersion?.destructured?.let { (major, minor, patch) ->
            major.toInt() * 10_000 + minor.toInt() * 100 + patch.toInt()
        } ?: 1
        versionName = releaseVersion?.value?.removePrefix("v") ?: "1.0"
        // Without this, libraries bring their texts in some 80 languages.
        resourceConfigurations += listOf("en", "zh", "ja", "ko", "fr", "de", "es", "pt", "ru", "ar")
    }

    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = file(releaseKeystore)
                storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = "flipclock"
                keyPassword = storePassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Published apps share one key, so they install over each other. Without
            // it, the debug key still gives everyone an app that installs.
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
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
    packaging {
        // Only read by Kotlin reflection and debuggers.
        resources.excludes += listOf("kotlin/**", "DebugProbesKt.bin", "META-INF/*.version")
    }
    testOptions {
        unitTests {
            isReturnDefaultValues = true
        }
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.foundation)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    implementation(libs.androidx.datastore.preferences)

    debugImplementation(libs.androidx.ui.tooling)

    testImplementation(libs.junit)
}
