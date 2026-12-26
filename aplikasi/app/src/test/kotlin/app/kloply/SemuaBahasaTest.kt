package app.kloply

import android.app.LocaleManager
import android.app.NotificationManager
import android.content.res.Configuration
import android.os.LocaleList
import android.telephony.TelephonyManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.LayoutDirection
import app.kloply.layar.LayarPerkenalan
import app.kloply.mesin.Bahasa
import app.kloply.mesin.bahasa
import app.kloply.tema.TemaKloply
import app.kloply.tema.latarCahaya
import com.github.takahirom.roborazzi.captureScreenRoboImage
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration
import java.time.ZoneId
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Resource asli tiap bahasa lewat kode yang sama dengan di HP, tanpa layar. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 36])
class BahasaAplikasiTest {
    private val konteks get() = RuntimeEnvironment.getApplication()

    @AfterTest fun kembali() { bahasa = Bahasa.ID }

    private fun hp(vararg tag: String) {
        val daftar = LocaleList(*tag.map(Locale::forLanguageTag).toTypedArray())
        // Yang dibaca aplikasi adalah bahasa sistem, bukan bahasa aplikasinya.
        val sistem = android.content.res.Resources.getSystem()
        @Suppress("DEPRECATION")
        sistem.updateConfiguration(Configuration(sistem.configuration).apply { setLocales(daftar) }, sistem.displayMetrics)
        RuntimeEnvironment.setQualifiers("+" + tag.first().replace("-", "-r"))
    }

    /** Teks Indonesia ada di values/ tanpa penanda, jadi tanpa pengaman ia muncul di HP berbahasa apa pun yang tidak dikenal. */
    @Test fun hpBerbahasaLainTidakPernahMelihatBahasaIndonesia() {
        listOf("ja-JP", "zh-CN", "de-DE", "fr-FR", "ko-KR", "hi-IN").forEach { tag ->
            hp(tag)
            assertEquals(Bahasa.EN, bahasaAplikasi(konteks), tag)
            val t = teksBerbahasa(konteks)
            assertEquals(Bahasa.EN, bahasa, tag)
            assertEquals("Stock count", t.getString(R.string.hitung_judul), tag)
            assertEquals(SumberBahasa.BAWAAN, bacaBahasa(konteks).sumber)
            // Nama saluran di pengaturan HP dan nama aplikasinya dibaca sistem, bukan oleh aplikasi.
            Pengingat(konteks).kanal.buat()
            val saluran = konteks.getSystemService(NotificationManager::class.java).notificationChannels.map { it.name.toString() }
            assertEquals(listOf(t.getString(R.string.lain_ingat)), saluran, tag)
            assertEquals("Kloply", konteks.packageManager.getApplicationLabel(konteks.applicationInfo).toString(), tag)
        }
    }

    /** Bahasa yang belum dipunyai mengikuti kartu SIM-nya (keputusan pemilik, 27 Des 2026); yang dipunyai tidak. */
    @Test fun kartuSimMenentukanBahasaYangBelumAda() {
        val telepon = shadowOf(konteks.getSystemService(TelephonyManager::class.java))
        telepon.setSimCountryIso("id")
        hp("fr-FR")
        assertEquals(Bahasa.ID to SumberBahasa.NEGARA, bacaBahasa(konteks).let { it.bahasa to it.sumber })
        telepon.setSimCountryIso("my")
        assertEquals(Bahasa.MS, bahasaAplikasi(konteks))
        telepon.setSimCountryIso("us")
        assertEquals(Bahasa.EN to SumberBahasa.BAWAAN, bacaBahasa(konteks).let { it.bahasa to it.sumber })
        hp("id-ID")
        assertEquals(Bahasa.ID to SumberBahasa.HP, bacaBahasa(konteks).let { it.bahasa to it.sumber })
    }

    @Test fun hpIndonesiaDanDaerahTetapIndonesia() = listOf("id-ID", "jv-ID", "su-ID").forEach { tag ->
        hp(tag, "en-US")
        assertEquals("Hitung stok", teksBerbahasa(konteks).getString(R.string.hitung_judul), tag)
        assertEquals(SumberBahasa.HP, bacaBahasa(konteks).sumber)
    }

    /** Setiap bahasa membaca foldernya sendiri, menulis angka 0–9, dan namanya sama dengan yang ada di folder itu. */
    @Test fun tiapBahasaMembacaFoldernya() {
        val judul = HashMap<String, Bahasa>()
        Bahasa.entries.forEach { b ->
            hp(b.tag)
            assertEquals(b, bahasaAplikasi(konteks))
            val t = teksBerbahasa(konteks)
            assertEquals(null, judul.put(t.getString(R.string.kenal_isi), b), "$b sama dengan bahasa lain")
            val angka = t.teksBanyak(R.plurals.hitung_opname, 1234)
            assertTrue(angka.none { it.isDigit() && it !in '0'..'9' }, "$b $angka")
            assertEquals(if (b.kananKeKiri) android.view.View.LAYOUT_DIRECTION_RTL else android.view.View.LAYOUT_DIRECTION_LTR, t.configuration.layoutDirection, "$b")
        }
    }

    /** Pilihan dari pengaturan HP, atau yang dipulihkan dari cadangan HP lama, bisa berupa bahasa yang tidak dipunyai aplikasi. */
    @Test @Config(sdk = [36])
    fun pilihanSistemYangTidakDikenalDilewati() {
        hp("tr-TR")
        val pengatur = konteks.getSystemService(LocaleManager::class.java)
        pengatur.applicationLocales = LocaleList(Locale.JAPANESE)
        assertEquals(Bahasa.TR, bahasaAplikasi(konteks))
        pengatur.applicationLocales = LocaleList(Locale.forLanguageTag("pt-PT"))
        assertEquals(Bahasa.PT, bahasaAplikasi(konteks))
        assertEquals(SumberBahasa.PILIHAN, bacaBahasa(konteks).sumber)
        pengatur.applicationLocales = LocaleList.getEmptyLocaleList()
        assertEquals(Bahasa.TR, bahasaAplikasi(konteks))
    }

    /** Setelah naik dari Android 12, pilihan lama dipindahkan sekali, lalu "bawaan sistem" di pengaturan HP berlaku. */
    @Test @Config(sdk = [36])
    fun pilihanLamaDipindahkan() {
        hp("en-US")
        val layar = Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup().get()
        val setelan = Setelan(DrafHp(layar, "setelan"))
        setelan.bahasa = Bahasa.ES
        assertEquals(Bahasa.ES, bahasaAplikasi(layar))
        layar.pindahkanPilihanLama(setelan)
        assertEquals(null, setelan.bahasa)
        assertEquals("es", layar.getSystemService(LocaleManager::class.java).applicationLocales.toLanguageTags())
        assertEquals(Bahasa.ES, bahasaAplikasi(layar))
    }

    @Test fun daftarDiPengaturanSamaDenganAplikasi() {
        val isi = File("src/main/res/xml/bahasa.xml").readText()
        assertEquals(Bahasa.entries.map { it.tag }, Regex("android:name=\"([^\"]+)\"").findAll(isi).map { it.groupValues[1] }.toList())
        val manifes = File("src/main/AndroidManifest.xml").readText()
        assertTrue("android:localeConfig=\"@xml/bahasa\"" in manifes && "android:supportsRtl=\"true\"" in manifes)
        // Yang dibaca sistem langsung dari resource tidak lewat BahasaHp.kt, jadi tidak boleh berupa kalimat berbahasa Indonesia.
        assertEquals(setOf("app_name"), Regex("@string/(\\w+)").findAll(manifes).map { it.groupValues[1] }.toSet())
    }
}

/**
 * Layar utama dalam tiap bahasa di HP sedang dan HP tersempit: semuanya bernama untuk TalkBack, bidang sentuhnya cukup, dan potretnya
 * disimpan. Tulisan yang terpotong dicatat di `<bahasa>-<ukuran>-terpotong.txt`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(sdk = [36])
class SemuaBahasaTest(private val b: Bahasa, private val lebar: Int) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}-{1}")
        fun isi() = Bahasa.entries.filter { File("src/main/res/values-${it.kode}/strings.xml").exists() }.flatMap { listOf(arrayOf<Any>(it, 360), arrayOf<Any>(it, 320)) }
    }

    @get:Rule(order = 0) val hp = TestRule { isi, _ ->
        object : Statement() {
            override fun evaluate() {
                RuntimeEnvironment.setQualifiers("+w${lebar}dp-h1500dp-xhdpi")
                isi.evaluate()
            }
        }
    }
    @get:Rule(order = 1) val aturan = aturanLayar(b)

    private fun kata(id: Int, vararg isi: Any): String = RuntimeEnvironment.getApplication().getString(id, *isi)

    private fun buka(isi: @Composable () -> Unit) = aturan.setContent { TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { isi() } } }

    private fun tab(id: Int) { aturan.onNodeWithContentDescription(kata(id)).performClick(); aturan.waitForIdle() }

    private fun ketuk(id: Int) { aturan.onAllNodes(hasText(kata(id))).onLast().performClick(); aturan.waitForIdle() }

    private fun gulir(id: Int) { aturan.onAllNodes(hasScrollToIndexAction()).onLast().performScrollToNode(hasText(kata(id))); aturan.waitForIdle() }

    /** hasVisualOverflow juga menyala karena pembulatan satu piksel, jadi yang dihitung hanya "…", baris yang hilang, dan huruf yang melewati tepinya. */
    private fun terpotong(r: TextLayoutResult): Boolean =
        r.multiParagraph.didExceedMaxLines || r.multiParagraph.height > r.size.height + 4 ||
            (0 until r.lineCount).any { r.isLineEllipsized(it) || r.getLineRight(it) - r.getLineLeft(it) > r.size.width + 2 }

    private fun potret(nama: String) {
        aturan.waitForIdle()
        val layar = "bahasa-${b.kode}-$nama-$lebar"
        captureScreenRoboImage("build/tangkapan/$layar.png")
        val terpotong = LinkedHashSet<String>()
        fun telusur(n: SemanticsNode) {
            val teks = n.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text }
            val hasil = ArrayList<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(hasil)
            hasil.forEach { r -> if (terpotong(r)) terpotong += "$nama: $teks" }
            n.children.forEach(::telusur)
        }
        aturan.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::telusur)
        if (terpotong.isNotEmpty()) File("build/tangkapan/${b.kode}-$lebar-terpotong.txt").appendText(terpotong.joinToString("\n", postfix = "\n"))
        aturan.terbaca(layar)
    }

    /** Pemeriksanya sendiri diuji: yang tidak pernah menandai apa pun sama saja dengan tidak ada. */
    @Test fun tulisanTerpotongDikenali() {
        val panjang = "Susu kental manis putih"
        buka { Text(panjang, Modifier.width(60.dp), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        val hasil = ArrayList<TextLayoutResult>()
        aturan.onNodeWithText(panjang).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!.invoke(hasil)
        assertTrue(terpotong(hasil.single()))
    }

    @Test fun tabUtama() {
        val u = usahaInggris()
        buka { AlurUtama(u) }
        potret("beranda")
        tab(R.string.tab_hitung)
        potret("hitung")
        tab(R.string.tab_catat)
        potret("catat")
        tab(R.string.tab_menu)
        potret("menu")
        ketuk(R.string.rapor_buka)
        potret("rapor")
    }

    @Test fun lainnya() {
        val u = usahaInggris()
        buka { AlurUtama(u) }
        tab(R.string.tab_lainnya)
        potret("lainnya")
        ketuk(R.string.lain_bahasa)
        // Semua nama bahasa tampil dalam hurufnya sendiri.
        Bahasa.entries.forEach { aturan.onAllNodes(hasText(it.nama)).onLast().assertIsDisplayed() }
        potret("pilih-bahasa")
    }

    @Test fun perkenalan() {
        lateinit var arah: LayoutDirection
        buka { arah = LocalLayoutDirection.current; LayarPerkenalan(onMasuk = {}, onUndangan = {}, onMulai = {}) }
        assertEquals(if (b.kananKeKiri) LayoutDirection.Rtl else LayoutDirection.Ltr, arah)
        potret("perkenalan")
        aturan.onNodeWithContentDescription(kata(R.string.bahasa_ganti, b.nama)).performClick()
        aturan.onNodeWithText(kata(R.string.lain_bahasa_ket)).assertIsDisplayed()
    }

    @Test fun isiHitungDanJual() {
        val u = usahaInggris(berjalan = false)
        buka { AlurUtama(u) }
        tab(R.string.tab_hitung)
        ketuk(R.string.hitung_mulai)
        potret("isi-hitung")
    }

    @Test fun paywall() {
        var kini = TokoTiruan.KINI
        val langganan = Langganan(SimpananDrafUji(), TokoTiruan(), null, ZoneId.of("Asia/Makassar")) { kini }
        langganan.mulaiCoba(); kini += Duration.ofDays(15); langganan.lihatJam()
        val u = usahaInggris(relay = RelayTiruan(kini), langganan = langganan)
        buka { AlurUtama(u) }
        tab(R.string.tab_hitung)
        gulir(R.string.link_bagikan)
        ketuk(R.string.link_bagikan)
        potret("paywall")
    }
}
