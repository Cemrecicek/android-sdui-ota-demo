plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    jvm()

    js(IR) {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation("app.cash.zipline:zipline:1.21.0")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-core:1.7.3")
        }
    }
}