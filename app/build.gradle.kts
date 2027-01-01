import com.android.build.api.variant.FilterConfiguration
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// The release key lives outside the project, so version snapshots never copy it.
// Without it, release builds still work but come out unsigned.
val signingDir = rootProject.file("../mongolian-weather-signing")
val signingProps = Properties().apply {
    val file = File(signingDir, "keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

// Splitting by processor only when building a release keeps debug builds a single APK.
val buildingRelease = gradle.startParameter.taskNames.any { it.contains("Release", ignoreCase = true) }

android {
    namespace = "org.mnweather"
    compileSdk = 37

    defaultConfig {
        applicationId = "org.mnweather"
        minSdk = 26 // java.time without desugaring
        targetSdk = 37
        versionCode = 83
        versionName = "0.33.0.3"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    signingConfigs {
        if (signingProps.isNotEmpty()) {
            create("release") {
                storeFile = File(signingDir, signingProps.getProperty("storeFile"))
                storePassword = signingProps.getProperty("storePassword")
                keyAlias = signingProps.getProperty("keyAlias")
                keyPassword = signingProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("release")
        }
    }

    // One APK per phone processor, plus a universal one that runs anywhere (including emulators).
    splits {
        abi {
            isEnable = buildingRelease
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86")
            isUniversalApk = true
        }
    }
}

// Each split needs its own version code: arm32 ends in 1, arm64 in 2, x86 in 3, universal in 0.
androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            val abi = output.filters.find { it.filterType == FilterConfiguration.FilterType.ABI }?.identifier
            val suffix = when (abi) {
                "armeabi-v7a" -> 1
                "arm64-v8a" -> 2
                "x86" -> 3
                else -> 0
            }
            output.versionCode.set((output.versionCode.orNull ?: 0) * 10 + suffix)
        }
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.icons)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.runtime)
    implementation(libs.coroutines.android)
    implementation(libs.serialization.json)
    implementation(libs.okhttp)
    debugImplementation(libs.compose.ui.tooling)
    testImplementation(libs.junit)
}
