plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    // ID paket tidak bisa diganti setelah unggahan pertama ke Play Console. Nama dikunci pemilik 23 Des 2026.
    namespace = "app.kloply"
    // Compose 1.13 butuh minimal 37.1.
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "app.kloply"
        minSdk = 26 // [D] Android 8: java.time dan font variabel tersedia tanpa pustaka tambahan.
        targetSdk = 36 // kebijakan/google_play.md TEK-1
        // Nomornya naik di setiap rakitan, supaya APK uji yang baru selalu diterima HP sebagai pembaruan.
        versionCode = providers.environmentVariable("KLOPLY_NOMOR").getOrElse("").toIntOrNull() ?: 1
        versionName = "0.1"

        // Kunci publik server tidak ditulis di repo: diisi dari rahasia GitHub Actions. Tanpa itu, akun tidak ditampilkan.
        val kunci = providers.environmentVariable("KLOPLY_SERVER_KUNCI").getOrElse("").trim()
        require(kunci.isEmpty() || kunci.startsWith("sb_publishable_")) { "KLOPLY_SERVER_KUNCI harus kunci publik (publishable)" }
        buildConfigField("String", "SERVER_ALAMAT", "\"https://ytzikkbojejdflclkdvk.supabase.co\"")
        buildConfigField("String", "SERVER_KUNCI", "\"$kunci\"")
        // Halaman hitung untuk karyawan (web/hitung). Bila kosong, link hitung tidak ditampilkan.
        // Nomor WhatsApp bantuan dengan kode negara, angka saja. Kosong: baris "Kirim masalah" tidak tampil.
        val bantuan = providers.environmentVariable("KLOPLY_BANTUAN_WA").getOrElse("").trim()
        require(bantuan.isEmpty() || bantuan.matches(Regex("[1-9][0-9]{7,14}"))) { "KLOPLY_BANTUAN_WA harus angka saja, diawali kode negara" }
        buildConfigField("String", "BANTUAN_WA", "\"$bantuan\"")
        buildConfigField("String", "HITUNG_ALAMAT", "\"https://go.kloply.cloud\"")
        // Kebijakan privasi dan syarat baru ditautkan setelah halamannya bisa terbit (web/rakit.sh memakai syarat yang sama).
        val naskah = providers.fileContents(rootProject.layout.projectDirectory.file("../web/identitas.properties")).asText.getOrElse("")
            .lines().count { it.matches(Regex("(pengembang|kontak|berlaku)=\\s*\\S.*")) } == 3
        buildConfigField("boolean", "KEBIJAKAN", "$naskah")
    }

    // Kunci APK uji yang tetap, supaya APK baru bisa dipasang di atas yang lama tanpa menghapus catatan. Kuncinya di rahasia
    // GitHub Actions, bukan di repo. Tanpa itu dipakai kunci debug, yang berganti di setiap mesin.
    val kunciUji = providers.environmentVariable("KLOPLY_UJI_BERKAS").getOrElse("").trim()
    if (kunciUji.isNotEmpty()) signingConfigs.create("uji") {
        storeFile = file(kunciUji)
        storeType = "pkcs12"
        storePassword = providers.environmentVariable("KLOPLY_UJI_SANDI").get()
        keyAlias = "uji"
        keyPassword = storePassword
    }

    // Kunci unggah untuk Google Play, berbeda dari kunci uji. Belum dibuat: menunggu akun pengembang. Tanpa itu, rakitan
    // rilisnya tidak bertanda tangan dan tidak bisa diunggah.
    val kunciRilis = providers.environmentVariable("KLOPLY_RILIS_BERKAS").getOrElse("").trim()
    if (kunciRilis.isNotEmpty()) signingConfigs.create("rilis") {
        storeFile = file(kunciRilis)
        storeType = "pkcs12"
        storePassword = providers.environmentVariable("KLOPLY_RILIS_SANDI").get()
        keyAlias = "unggah"
        keyPassword = storePassword
    }

    buildTypes {
        debug { applicationIdSuffix = ".uji" }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("rilis")
        }
        // Untuk dicoba pemilik: seringan rilis. Versi debug memang lambat
        // (https://developer.android.com/develop/ui/compose/performance), jadi tidak dipakai menilai kelancaran.
        create("uji") {
            initWith(getByName("release"))
            // Nama kode tetap terbaca di laporan galat dan profil.
            proguardFile("uji.pro")
            applicationIdSuffix = ".uji"
            signingConfig = signingConfigs.findByName("uji") ?: signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        abortOnError = true
        // Versi pustaka dinaikkan dengan sengaja, bukan karena lint.
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion", "OldTargetApi")
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.systemProperty("roborazzi.test.record", "true")
                it.systemProperty("robolectric.graphicsMode", "NATIVE")
                it.maxHeapSize = "2g"
            }
        }
    }
}

dependencies {
    implementation(project(":mesin"))
    implementation(libs.androidx.core)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)

    testImplementation(platform(libs.compose.bom))
    testImplementation(kotlin("test-junit"))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    debugImplementation(libs.compose.ui.test.manifest)
}
