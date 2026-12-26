package app.kloply

import android.app.Activity
import android.app.LocaleManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import app.kloply.layar.LayarPerkenalan
import app.kloply.layar.LayarSetup
import app.kloply.mesin.Bahasa
import app.kloply.mesin.Rentang
import app.kloply.tema.TemaKloply
import app.kloply.tema.latarCahaya
import com.github.takahirom.roborazzi.captureScreenRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.w3c.dom.Element
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Setiap teks punya versi Inggris dengan isian yang sama, jadi teks baru yang belum diterjemahkan langsung ketahuan. */
class TerjemahanTest {
    /** Nama teks → bentuknya: satu untuk teks biasa, beberapa untuk jamak dan daftar. */
    private fun teks(folder: String): Map<String, List<String>> {
        val akar = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/res/$folder/strings.xml")).documentElement
        fun Element.anak() = (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }
        return akar.anak().filter { it.getAttribute("translatable") != "false" }
            .associate { e -> "${e.tagName} ${e.getAttribute("name")}" to if (e.tagName == "string") listOf(e.textContent) else e.anak().map { it.textContent } }
    }

    private fun isian(teks: String) = Regex("%(\\d+\\$)?[-,.0-9]*[a-z%]").findAll(teks).map { it.value }.sorted().toList()

    @Test fun setiapTeksPunyaVersiInggrisDenganIsianYangSama() {
        val id = teks("values")
        val en = teks("values-en")
        assertTrue(id.size > 1000, "${id.size}")
        assertEquals(emptySet(), id.keys - en.keys, "Belum ada di values-en")
        assertEquals(emptySet(), en.keys - id.keys, "Tidak ada di values")
        val beda = id.filter { (nama, isi) ->
            val inggris = en.getValue(nama)
            if (nama.startsWith("plurals")) {
                // Bentuk tunggal boleh menulis angkanya sebagai kata.
                isian(isi.last()) != isian(inggris.last()) || inggris.any { x -> !isian(isi.last()).containsAll(isian(x)) }
            } else {
                isi.map(::isian) != inggris.map(::isian)
            }
        }
        assertEquals(emptySet(), beda.keys, "Isiannya berbeda")
    }

    @Test fun kataYangTidakDipakaiDiInggris() {
        val dilarang = Regex("\\b(theft|thie(f|ves)|steal\\w*|stolen|fraud|culprit|variance|yield|cogs)\\b", RegexOption.IGNORE_CASE)
        assertEquals(emptyMap(), teks("values-en").filterValues { v -> v.any { dilarang.containsMatchIn(it) } })
    }
}

/** Bahasa untuk yang belum memilih, dan pilihan di Lainnya. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class PilihBahasaTest {
    @get:Rule val aturan = aturanLayar()

    private fun dari(vararg kode: String) = bahasaDari(kode.map(Locale::forLanguageTag))

    @Test fun bawaannyaMengikutiHp() {
        assertEquals(Bahasa.ID, dari("id-ID"))
        assertEquals(Bahasa.ID, dari("in"))
        assertEquals(Bahasa.EN, dari("en-US", "id-ID"))
        // Bahasa daerah dan bahasa yang belum ada: dilihat dari negaranya, lalu bahasa HP berikutnya.
        assertEquals(Bahasa.ID, dari("jv-ID", "en-US"))
        assertEquals(Bahasa.ID, dari("fr-FR", "id-ID"))
        assertEquals(Bahasa.EN, dari("th-TH"))
        assertEquals(Bahasa.EN, dari())
    }

    @Test @Config(qualifiers = "w360dp-h1800dp-xhdpi")
    fun bahasaDipilihDariLainnya() {
        val u = usahaInggris()
        // LocaleManager tiruan mengingat pilihannya per layar, bukan per aplikasi seperti di HP.
        lateinit var layar: Activity
        aturan.setContent {
            layar = LocalActivity.current!!
            TemaKloply(false) { AlurUtama(u) }
        }
        aturan.onNodeWithContentDescription("Lainnya").performClick()
        aturan.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Bahasa"))
        aturan.onNodeWithText("Bahasa").performScrollTo().performClick()
        aturan.waitForIdle()
        aturan.terbaca("lembar-bahasa")
        captureScreenRoboImage("build/tangkapan/lembar-bahasa.png")
        aturan.onNodeWithText("English").performClick()
        aturan.waitForIdle()
        assertEquals("en", layar.getSystemService(LocaleManager::class.java).applicationLocales.toLanguageTags())
        assertEquals(Bahasa.EN, bahasaAplikasi(layar))
        assertNull(u.setelan.bahasa)
    }

    /** Sebelum Android 13 pilihannya disimpan sendiri dan menang atas bahasa HP. */
    @Test @Config(sdk = [28])
    fun pilihanSendiriDiAndroidLama() {
        val konteks = RuntimeEnvironment.getApplication()
        assertEquals("Hitung stok", teksBerbahasa(konteks).getString(R.string.hitung_judul))
        Setelan(DrafHp(konteks, "setelan")).bahasa = Bahasa.EN
        assertEquals(Bahasa.EN, bahasaAplikasi(konteks))
        assertEquals("Stock count", teksBerbahasa(konteks).getString(R.string.hitung_judul))
    }
}

private val zona = ZoneId.of("Asia/Makassar")

// Jumat 18 Des 2026, 22.00 WITA.
private val saat = Instant.parse("2026-12-18T14:00:00Z")
private fun des(h: Int) = LocalDate.of(2026, 12, h)

/** Usaha yang bahan dan menunya dari contoh. Dengan [berjalan], sudah ada belanja, penjualan, dan tiga hitungan. */
private fun usahaInggris(berjalan: Boolean = true, relay: RelayTiruan? = null): Usaha {
    val konteks = RuntimeEnvironment.getApplication()
    val basis = BasisData(konteks)
    val buku = BukuCatatan(basis) { saat }
    val jual = BukuPenjualan(basis, DrafHp(konteks), zona) { saat }
    val daftar = DaftarMenu(basis, buku, jual::pernah)
    val setup = SetupAwal(DrafHp(konteks, "setup"))
    val riwayat = BukuHitungan(basis, zona, { setup.jam }) { saat }
    setup.kenal = true
    setup.jenis = JenisUsaha.KOPI
    setup.nama = "Shade Coffee"
    setup.jam = LocalTime.of(21, 30)
    setup.pasangContoh(daftar)
    setup.selesai = true
    if (berjalan) {
        val stok = listOf(4 to listOf(4.0, 14.0, 3.0, 2.0, 1.5, 120.0), 11 to listOf(3.0, 4.5, 2.75, 2.0, 1.0, 114.0), 18 to listOf(2.25, 8.5, 1.25, 2.0, 1.5, 84.0))
        stok.forEach { (h, isi) ->
            val pada = des(h).atTime(21, 30).atZone(zona).toInstant()
            riwayat.taruh(Hitungan("h$h", des(h), pada, Contoh.bahan.zip(isi) { b, n -> IsiHitungan(b.id, b.nama, n, b.kemasan, b.isi, b.takar, b.harga?.toDouble(), pada) }))
        }
        listOf(7, 14).forEach { h ->
            val pagi = des(h).atTime(9, 0).atZone(zona).toInstant()
            listOf(0 to 14, 1 to 96, 2 to 9, 3 to 1, 5 to 700).forEach { (n, banyak) ->
                val b = Contoh.bahan[n]
                buku.tambah(JenisCatatan.BELANJA, b.nama, banyak.toDouble(), b.kemasan, banyak * b.harga!!, pagi)
            }
        }
        buku.tambah(JenisCatatan.BASI, Contoh.bahan[1].nama, 1.0, "kotak", null, saat.minusSeconds(3600))
        listOf(11, 18).forEach { h ->
            val laku = listOf(310L, 145L, 105L, 90L, 35L).mapIndexed { i, n -> Contoh.menu[i].let { Terjual(it.id, it.nama, n, it.hargaJual) } }
            jual.simpan(jual.baru(Rentang(des(h - 6), des(h)), laku), emptyList())
        }
    }
    return Usaha(
        HitunganStok(SimpananHp(konteks)) { bahanHitung(daftar, riwayat) }, buku, daftar, jual, riwayat, setup, Setelan(DrafHp(konteks, "setelan")),
        link = relay?.let { LinkHitung(it, "https://hitung.contoh.id", DrafHp(konteks, "link")) { it.kini } }, tambahan = BukuTambahan(basis),
    )
}

/**
 * Layar-layar utama dalam bahasa Inggris di tiga ukuran: tidak ada kata Indonesia yang tersisa, semuanya bernama untuk TalkBack,
 * dan potretnya disimpan. Jendelanya tinggi supaya isi yang digulir ikut terpotret.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(sdk = [36])
class InggrisTest(private val ukuran: String, private val lebar: Int, private val tinggi: Int, private val huruf: Float) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun ukuran() = listOf(arrayOf<Any>("360", 360, 1800, 1f), arrayOf<Any>("320", 320, 1800, 1f), arrayOf<Any>("320-huruf-200", 320, 2800, 2f))
    }

    @get:Rule(order = 0) val hp = TestRule { isi, _ ->
        object : Statement() {
            override fun evaluate() {
                RuntimeEnvironment.setQualifiers("+w${lebar}dp-h${tinggi}dp-xhdpi")
                RuntimeEnvironment.setFontScale(huruf)
                isi.evaluate()
            }
        }
    }
    @get:Rule(order = 1) val aturan = aturanLayar(Bahasa.EN)

    private fun kata(id: Int, vararg isi: Any): String = RuntimeEnvironment.getApplication().getString(id, *isi)

    private fun buka(isi: @Composable () -> Unit) = aturan.setContent { TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { isi() } } }

    private fun tab(id: Int) {
        aturan.onNodeWithContentDescription(kata(id)).performClick()
        aturan.waitForIdle()
    }

    /** Yang sama bisa ada di layar di belakang lembarnya; yang terakhir yang paling depan. */
    private fun ketuk(teks: String) {
        aturan.onAllNodes(hasText(teks)).onLast().performClick()
        aturan.waitForIdle()
    }

    private fun potret(nama: String) {
        aturan.waitForIdle()
        val layar = "en-$nama-$ukuran"
        captureScreenRoboImage("build/tangkapan/$layar.png")
        aturan.terbaca(layar)
        val sisa = ArrayList<String>()
        fun telusur(n: SemanticsNode) {
            val c = n.config
            val teks = c.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + c.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
                listOfNotNull(c.getOrNull(SemanticsProperties.StateDescription), c.getOrNull(SemanticsActions.OnClick)?.label)
            teks.filterTo(sisa) { INDONESIA.containsMatchIn(it) }
            n.children.forEach(::telusur)
        }
        aturan.onAllNodes(isRoot()).fetchSemanticsNodes().forEach(::telusur)
        assertEquals(emptyList(), sisa.distinct(), layar)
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
        ketuk(kata(R.string.rapor_buka))
        potret("rapor")
    }

    @Test fun lainnya() {
        val u = usahaInggris()
        buka { AlurUtama(u) }
        tab(R.string.tab_lainnya)
        potret("lainnya")
        ketuk(kata(R.string.lain_bahasa))
        captureScreenRoboImage("build/tangkapan/en-bahasa-$ukuran.png")
        aturan.onNodeWithText("Bahasa Indonesia").assertIsDisplayed()
    }

    @Test fun belumAdaHitungan() {
        val u = usahaInggris(berjalan = false)
        buka { AlurUtama(u) }
        potret("contoh")
        tab(R.string.tab_hitung)
        ketuk(kata(R.string.hitung_mulai))
        aturan.onNode(hasSetTextAction()).performTextReplacement("1,250.5")
        potret("isi-hitung")
    }

    @Test fun rincianBahan() {
        val u = usahaInggris()
        val nama = u.laporan!!.terbesar.first().nama
        buka { AlurUtama(u) }
        aturan.onAllNodes(hasText(nama)).onLast().performScrollTo()
        ketuk(nama)
        potret("rincian")
    }

    @Test fun catatPenjualan() {
        val u = usahaInggris()
        buka { AlurUtama(u) }
        tab(R.string.tab_catat)
        ketuk(kata(R.string.jual_judul))
        potret("jual")
    }

    @Test fun catatanWhatsAppDibaca() {
        val u = usahaInggris(berjalan = false)
        val titipan = TitipanImpor().apply { kiriman = KirimanMasuk(null, "17 December\nlatte 18\namericano 12\nginger tea 4") }
        buka { AlurUtama(u, titipan) }
        aturan.waitUntil(5_000) { aturan.onAllNodes(hasText(kata(R.string.impor_cek_judul))).fetchSemanticsNodes().isNotEmpty() }
        aturan.onAllNodes(hasText("December")).assertCountEquals(0)
        potret("impor")
    }

    @Test fun hitunganKaryawan() {
        val relay = RelayTiruan(saat)
        val u = usahaInggris(relay = relay)
        val l = u.link!!
        val bahan = u.hitungan.bahan
        runBlocking { assertNull(l.buat("Shade Coffee", bahan)) }
        relay.kirim(l.bagikan(l.aktif!!), "a", "Dimas", bahan.mapIndexed { i, b -> if (i == 0) 30.0 else b.hitunganLalu })
        assertTrue(l.tautan(l.aktif!!).startsWith("https://hitung.contoh.id/4#"))
        runBlocking { l.ambil() }
        buka { AlurUtama(u) }
        tab(R.string.tab_hitung)
        potret("link")
        ketuk(kata(R.string.setuju_judul, "Dimas"))
        potret("setuju")
        aturan.onAllNodes(hasText(bahan[0].nama)).onLast().performScrollTo()
        ketuk(bahan[0].nama)
        aturan.onNode(hasSetTextAction()).performTextReplacement("5.5")
        potret("setuju-betulkan")
    }

    @Test fun perkenalan() {
        buka { LayarPerkenalan({}, {}, {}) }
        potret("perkenalan")
    }

    @Test fun setupUsaha() = setup(LangkahSetup.USAHA)
    @Test fun setupJual() = setup(LangkahSetup.JUAL)
    @Test fun setupResep() = setup(LangkahSetup.RESEP)

    private fun setup(langkah: LangkahSetup) {
        val u = usahaInggris(berjalan = false)
        u.setup.selesai = false
        u.setup.menuId = u.setup.menu(u)?.id
        u.setup.langkah = langkah
        buka { LayarSetup(u, SnackbarHostState(), {}, {}, {}) }
        potret("setup-${langkah.name.lowercase()}")
    }
}

/** Kata yang tidak mungkin muncul di kalimat Inggris atau nama contoh. */
private val INDONESIA = Regex(
    "\\b(dan|yang|dari|untuk|bahan|hitung\\w*|belum|sudah|kamu|tidak|ini|itu|dengan|stok|catat\\w*|jual|terjual|harga|resep|porsi|kotak|botol|pak|" +
        "hari|minggu|kemarin|simpan|tutup|buka|selisih|gelas|kopi|susu|gula|ketuk|isi|jumlah|atau|bisa|akan|lagi|lalu|satu|semua|tanpa|pilih|" +
        "Des|Agu|Mei|Okt|Sab|Jum|Kam|Rab|Sel|Sen|liter)\\b",
    RegexOption.IGNORE_CASE,
)
