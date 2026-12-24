import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Mesin hitung murni Kotlin: tanpa Android, supaya rumusnya mudah diuji.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    testImplementation(kotlin("test-junit"))
    // Hanya di tes: menulis berkas .xls dan .xlsx dengan pustaka lain (Apache 2.0), supaya pembacanya diuji sungguhan.
    testImplementation(libs.poi)
}
