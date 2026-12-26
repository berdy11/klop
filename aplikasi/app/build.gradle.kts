import java.io.IOException
import java.net.URI
import java.net.URL
import java.security.MessageDigest

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val langganan = providers.environmentVariable("KLOPLY_LANGGANAN").getOrElse("").trim().let {
    require(it in setOf("", "0", "1")) { "KLOPLY_LANGGANAN harus 1 atau 0" }
    it == "1"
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
        // Pembaca foto berisi kode native. APK untuk pemilik cukup untuk HP (arm); emulator dan App Bundle memakai semuanya.
        providers.environmentVariable("KLOPLY_ABI").getOrElse("").split(',').filter { it.isNotBlank() }.let { ndk.abiFilters += it }
        // Langganan dan paywall. Mati sampai produknya ada di Play Console: tidak ada batas paket, dan pustaka pembayaran beserta
        // izinnya tidak ikut dirakit. Dinyalakan dengan KLOPLY_LANGGANAN=1.
        buildConfigField("boolean", "LANGGANAN", "$langganan")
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

    sourceSets.getByName("main").kotlin.directories += if (langganan) "src/langganan/kotlin" else "src/tanpaLangganan/kotlin"

    buildTypes {
        debug { applicationIdSuffix = ".uji" }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "baca-foto.pro")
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

    // Play Store membagi teks menurut bahasa HP. Kloply bisa berganti bahasa sendiri, jadi semua bahasa ikut terpasang.
    bundle { language { enableSplit = false } }

    lint {
        abortOnError = true
        // Versi pustaka dinaikkan dengan sengaja, bukan karena lint.
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion", "OldTargetApi")
        // Dijaga TerjemahanTest, yang tahu teks mana yang sedang menunggu diterjemahkan.
        informational += "MissingTranslation"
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

fun File.sidik(): String = MessageDigest.getInstance("SHA-256").digest(readBytes()).joinToString("") { "%02x".format(it) }

/** Mengambil data bahasa untuk pembaca foto. Tidak disimpan di repo karena besar; sidiknya yang menjamin isinya. */
@CacheableTask
abstract class AmbilDataBaca : DefaultTask() {
    @get:Input abstract val alamat: Property<String>
    @get:Input abstract val sidik: MapProperty<String, String>
    @get:OutputDirectory abstract val folder: DirectoryProperty

    @TaskAction
    fun ambil() = sidik.get().forEach { (nama, benar) ->
        val isi = unduh(URI("${alamat.get()}/$nama").toURL())
        val terbaca = MessageDigest.getInstance("SHA-256").digest(isi).joinToString("") { "%02x".format(it) }
        check(terbaca == benar) { "$nama berubah: $terbaca" }
        folder.file("tessdata/$nama").get().asFile.apply { parentFile.mkdirs() }.writeBytes(isi)
    }

    /** Server GitHub kadang menjawab 503 sebentar. */
    private fun unduh(dari: URL): ByteArray {
        repeat(4) { n ->
            try {
                return dari.openStream().use { it.readBytes() }
            } catch (e: IOException) {
                logger.lifecycle("${dari.path} belum bisa diunduh: ${e.message}")
                Thread.sleep(5_000L * (n + 1))
            }
        }
        return dari.openStream().use { it.readBytes() }
    }
}

/** JitPack merakit sendiri dari kode sumbernya, jadi berkas yang diterima dicocokkan dengan yang pernah diperiksa. */
abstract class PeriksaPustaka : DefaultTask() {
    @get:InputFiles @get:PathSensitive(PathSensitivity.NONE) abstract val berkas: ConfigurableFileCollection
    @get:Input abstract val sidik: Property<String>
    @get:OutputFile abstract val tanda: RegularFileProperty

    @TaskAction
    fun periksa() {
        val terbaca = MessageDigest.getInstance("SHA-256").digest(berkas.singleFile.readBytes()).joinToString("") { "%02x".format(it) }
        check(terbaca == sidik.get()) { "${berkas.singleFile.name} berubah: $terbaca" }
        tanda.get().asFile.writeText(terbaca)
    }
}

// Data bahasa versi cepat dari proyek Tesseract, Apache-2.0: https://github.com/tesseract-ocr/tessdata_fast
val dataBaca = tasks.register<AmbilDataBaca>("ambilDataBaca") {
    alamat = "https://github.com/tesseract-ocr/tessdata_fast/raw/4.1.0"
    sidik = mapOf(
        "ind.traineddata" to "69786901da87ab8766c1ea7fbb10b28f2110c14da3f6c8f2735df131fba95d88",
        "eng.traineddata" to "7d4322bd2a7749724879683fc3912cb542f19906c83bcc1a52132556427170b2",
    )
    folder = layout.buildDirectory.dir("data-baca")
}
val pustakaBaca = tasks.register<PeriksaPustaka>("periksaPustakaBaca") {
    berkas.from(configurations.detachedConfiguration(dependencies.create("${libs.tesseract.get()}@aar")))
    sidik = "bce5d6413a1a5ae3d7240033fbbc851ba3217d0a08d9769400e17a077f42cb2a"
    tanda = layout.buildDirectory.file("pustaka-baca.txt")
}
tasks.named("preBuild") { dependsOn(pustakaBaca) }
androidComponents { onVariants { v -> v.sources.assets?.addGeneratedSourceDirectory(dataBaca, AmbilDataBaca::folder) } }

dependencies {
    implementation(project(":mesin"))
    // Membaca laporan penjualan dari foto, seluruhnya di HP. Apache-2.0. Alasannya di aplikasi/catatan_pustaka.md.
    implementation(libs.tesseract)
    implementation(libs.androidx.core)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    // Android Software Development Kit License. Alasannya di aplikasi/catatan_pustaka.md.
    if (langganan) implementation(libs.play.billing)

    testImplementation(platform(libs.compose.bom))
    testImplementation(kotlin("test-junit"))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    debugImplementation(libs.compose.ui.test.manifest)
}
