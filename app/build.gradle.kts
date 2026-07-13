plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "io.github.initor.karoo.enduranceguard"
    compileSdk = 34

    defaultConfig {
        applicationId = "io.github.initor.karoo.enduranceguard"
        minSdk = 23
        targetSdk = 34
        // versionCode = major * 1_000_000 + minor * 1_000 + patch (docs/spec/11).
        versionCode = 1
        versionName = "0.0.1"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
        // BuildConfig.VERSION_NAME feeds the KarooExtension version so the
        // extension version is never a second, unrelated literal.
        buildConfig = true
    }
}

dependencies {
    implementation(project(":engine"))
    implementation(libs.hammerhead.karoo.ext)
    implementation(libs.androidx.core.ktx)
    implementation(libs.bundles.androidx.lifeycle)
    implementation(libs.androidx.activity.compose)
    implementation(libs.bundles.compose.ui)

    testImplementation(kotlin("test"))
}
