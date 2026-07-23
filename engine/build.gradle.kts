plugins {
    alias(libs.plugins.jetbrains.kotlin.jvm)
}

// Pure Kotlin/JVM module. No Android, Karoo, Compose, or I/O dependencies
// may be added here (docs/spec/05-architecture.md).
java {
    // Match the app module's 1.8 bytecode target so :app can consume :engine.
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_1_8)
    }
}

dependencies {
    testImplementation(kotlin("test"))
}
