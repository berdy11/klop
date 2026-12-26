package app.kloply

import android.net.Uri
import android.telephony.TelephonyManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import app.kloply.layar.LayarImpor
import app.kloply.layar.LayarSetup
import app.kloply.layar.cariNegara
import app.kloply.layar.daftarNegara
import app.kloply.mesin.Bahasa
import app.kloply.mesin.Negara
import app.kloply.mesin.Sel
import app.kloply.mesin.bacaUang
import app.kloply.mesin.negara
import app.kloply.mesin.tulisExcel
import app.kloply.mesin.uang
import app.kloply.tema.IsianUang
import app.kloply.tema.TemaKloply
import app.kloply.tema.latarCahaya
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private fun g(kode: String) = Negara.dari(kode)!!

/** Negara usaha: tebakannya, penyimpanannya, kuncinya, dan uang bersen dari ketikan sampai file ekspor. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h900dp-xhdpi")
class NegaraUsahaTest {
    @get:Rule val aturan = aturanLayar(Bahasa.EN)
    private val konteks get() = RuntimeEnvironment.getApplication()

    @Test fun tebakanMemakaiKartuSimLaluJaringanLaluWilayahLaluZonaWaktu() {
        val telepon = shadowOf(konteks.getSystemService(TelephonyManager::class.java))
        val inggris = listOf(Locale.forLanguageTag("en-GB"))
        telepon.setSimCountryIso("us")
        telepon.setNetworkCountryIso("jp")
        assertEquals("US", tebakNegara(konteks, inggris, "Asia/Jakarta"))
        telepon.setSimCountryIso("")
        assertEquals("JP", tebakNegara(konteks, inggris, "Asia/Jakarta"))
        telepon.setNetworkCountryIso("")
        assertEquals("GB", tebakNegara(konteks, inggris, "Asia/Jakarta"))
        assertEquals("ID", tebakNegara(konteks, listOf(Locale.ENGLISH), "Asia/Jakarta"))
        assertEquals("US", tebakNegara(konteks, listOf(Locale.ENGLISH), "America/New_York"))
        assertNull(tebakNegara(konteks, listOf(Locale.ENGLISH), "Etc/UTC"))
    }

    @Test fun hanyaUsahaBaruYangDitebak() {
        val u = Hp(ServerTiruan()).usaha()
        fun buka() = SetupAwal(DrafHp(konteks, "setup")) { "US" }.also { it.sesuaikan(u) }
        assertEquals("US", buka().negara.kode)
        assertEquals("US", DrafHp(konteks, "setup").baca()[KUNCI_NEGARA])
        // Persiapan versi lama yang belum selesai, dan usaha lama yang sudah berjalan.
        listOf(mapOf("nama" to "Kedai Teduh"), mapOf("jenis" to "kopi", "nama" to "Kedai Teduh", "selesai" to "1")).forEach { lama ->
            DrafHp(konteks, "setup").tulis(lama)
            assertEquals("ID", buka().negara.kode)
            assertFalse(KUNCI_NEGARA in DrafHp(konteks, "setup").baca(), "yang lama tidak ditulis ulang")
        }
    }

    /** Aplikasi versi lama tidak menyimpan negaranya. Isinya dibaca sama persis, dan cadangannya tidak dikirim ulang. */
    @Test fun usahaLamaTetapRupiahTanpaPerubahan() {
        val u = usahaInggris()
        val butir = u.untukCadangan().butir().associate { it.kunci to it.data }
        assertFalse(butir.values.any { KUNCI_NEGARA in it.toString() })
        val lagi = IsiCadangan.dari(butir)
        assertEquals(butir.mapValues { it.value.toString() }, lagi.butir().associate { it.kunci to it.data.toString() })
        assertEquals("ID", negaraDari(lagi.setup).kode)
        assertEquals("Rp1.250.000", uang(1_250_000))
        assertEquals(25_000L, u.setelan.batasRp)
    }

    @Test fun mataUangTerkunciSetelahAdaUang() {
        val u = usahaInggris(berjalan = false, g = g("US"))
        u.daftar.hapusContoh()
        assertFalse(u.untukCadangan().adaUang)
        assertEquals(500L, u.setelan.batasRp)
        assertTrue(u.gantiNegara(g("JP")))
        assertEquals(500L to "¥", u.setelan.batasRp to negara.simbol)
        assertTrue(u.gantiNegara(g("DE")))
        assertEquals(250L, u.setelan.batasRp)
        u.buku.tambah(JenisCatatan.BELANJA, "Milk", 2.0, "liter", bacaUang("4,50"))
        assertEquals(450L, u.buku.isi.first().nilaiRp)
        assertFalse(u.gantiNegara(g("US")))
        assertEquals("DE", negara.kode)
        assertTrue(u.gantiNegara(g("ES")), "mata uangnya sama")
        assertEquals("ES", SetupAwal(DrafHp(konteks, "setup")).negara.kode)
    }

    @Test fun negaraDicariDenganNamaKodeDanMataUang() {
        val semua = daftarNegara(Negara.INDONESIA, Locale.forLanguageTag("id"), null)
        assertEquals("ID", semua.first().negara.kode)
        fun cari(t: String) = cariNegara(semua, t).map { it.negara.kode }
        assertEquals("US", cari("amerika").first())
        assertEquals("US", cari("united sta").first())
        assertEquals("DE", cari("jerman").first())
        assertEquals("TR", cari("turki").first())
        assertTrue("CI" in cari("cote"))
        assertTrue(cari("eur").containsAll(listOf("DE", "FR", "ES")))
        assertEquals(emptyList(), cari("zzz"))
        val euro = daftarNegara(g("DE"), Locale.ENGLISH, "EUR")
        assertTrue(euro.size > 15 && euro.all { it.negara.mataUang.kode == "EUR" })
    }

    /** Dulu 4.50 menjadi 450 dan "$1,200.00" menjadi 120000. */
    @Test fun uangBersenDiketikDanDitempel() {
        negara = g("US")
        var isi by mutableStateOf("")
        aturan.setContent { TemaKloply(false) { Column { IsianUang("Price", "Example", isi, { isi = it }, Modifier) } } }
        val kolom = aturan.onNode(hasSetTextAction())
        "4.50".forEach { kolom.performTextInput(it.toString()) }
        aturan.runOnIdle { assertEquals(450L, bacaUang(isi)) }
        kolom.performTextClearance()
        kolom.performTextInput("$1,200.00")
        aturan.runOnIdle { assertEquals(120_000L, bacaUang(isi)); assertEquals("$1,200", uang(bacaUang(isi)!!)) }
        kolom.performTextClearance()
        "1200".forEach { kolom.performTextInput(it.toString()) }
        aturan.runOnIdle { assertEquals(120_000L, bacaUang(isi)) }
        aturan.runOnIdle { isi = ""; negara = g("KW") }
        "1.250".forEach { kolom.performTextInput(it.toString()) }
        aturan.runOnIdle { assertEquals(1_250L, bacaUang(isi)) }
        aturan.runOnIdle { isi = ""; negara = Negara.INDONESIA }
        "20000".forEach { kolom.performTextInput(it.toString()) }
        aturan.runOnIdle { assertEquals(20_000L, bacaUang(isi)) }
    }

    @Test fun eksporMembawaMataUangDanSennya() {
        val u = usahaInggris(g = g("US"))
        u.buku.tambah(JenisCatatan.BELANJA, "Milk", 1.0, "liter", 1_234, u.buku.sekarang())
        val tabel = Ekspor(u).tabel(konteks.resources)
        val judul = tabel.flatMap { it.kolom }
        assertTrue(judul.any { "(USD)" in it }, "$judul")
        assertTrue(judul.none { "%1" in it || "(Rp)" in it || "(%%)" in it }, "$judul")
        assertTrue(tabel.flatMap { it.baris }.flatten().any { it == Sel.Uang(1_234, 2) })
        val file = ByteArrayOutputStream().also { tulisExcel(tabel, it) }.toByteArray()
        val isi = (bukaEkspor(ByteArrayInputStream(file)) as HasilBuka.Siap).file.isi
        assertEquals("US", negaraDari(isi.setup).kode)
        assertEquals(u.untukCadangan().butir().associate { it.kunci to it.data.toString() }, isi.butir().associate { it.kunci to it.data.toString() })
    }

    /** "03/12/2026" di Kanada bisa dua tanggal; jawabannya dipakai untuk semua baris. */
    @Test fun tanggalYangRaguDitanyakan() {
        val u = usahaInggris(berjalan = false, g = g("CA"))
        val alamat = Uri.parse("content://kasir/laporan.csv")
        shadowOf(konteks.contentResolver).registerInputStreamSupplier(alamat) {
            ByteArrayInputStream("Date,Item,Qty,Price\n03/12/2026,Americano,12,3.75\n04/12/2026,Affogato,9,6.50\n".toByteArray())
        }
        val isian = IsianImpor(AsalImpor.FILE, alamat)
        isian.nama = "laporan.csv"
        isian.tahap = runBlocking { bacaImpor(isian, konteks.contentResolver, u.daftar, u.jual) { null } }
        val t = isian.tahap as TahapImpor.PilihTanggal
        assertEquals(setOf(LocalDate.of(2026, 12, 3), LocalDate.of(2026, 3, 12)), setOf(t.dipakai, t.lain))
        aturan.setContent { TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { LayarImpor(isian, {}, {}, u, SnackbarHostState(), {}, {}) {} } } }
        aturan.waitForIdle()
        aturan.terbaca("impor-pilih-tanggal")
        captureScreenRoboImage("build/tangkapan/impor-pilih-tanggal.png")
        val desember = runBlocking { t.lanjut(t.dipakai == LocalDate.of(2026, 12, 3)) } as TahapImpor.Cek
        val maret = runBlocking { t.lanjut(t.dipakai != LocalDate.of(2026, 12, 3)) } as TahapImpor.Cek
        fun hari(c: TahapImpor.Cek) = c.isi.baris.flatMap { it.isi }.mapNotNull { it.tanggal }.toSet()
        assertEquals(setOf(LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 4)), hari(desember))
        assertEquals(setOf(LocalDate.of(2026, 3, 12), LocalDate.of(2026, 4, 12)), hari(maret))
    }
}

/** Layar utama di delapan negara dan tiga ukuran: tidak ada rupiah yang tersisa, tidak ada tulisan uang yang terpotong. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(sdk = [36])
class NegaraLayarTest(private val kode: String, b: Bahasa, private val ukuran: String, private val lebar: Int, private val tinggi: Int, private val huruf: Float) {
    companion object {
        private val daftar = listOf(
            "ID" to Bahasa.ID, "US" to Bahasa.EN, "JP" to Bahasa.EN, "KW" to Bahasa.EN, "IN" to Bahasa.EN, "DE" to Bahasa.EN, "BR" to Bahasa.PT, "SA" to Bahasa.AR,
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}-{2}")
        fun semua() = daftar.flatMap { (k, b) ->
            listOf(arrayOf<Any>(k, b, "360", 360, 1800, 1f), arrayOf<Any>(k, b, "320", 320, 1800, 1f), arrayOf<Any>(k, b, "320-huruf-200", 320, 2800, 2f))
        }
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
    @get:Rule(order = 1) val aturan = aturanLayar(b, g(kode))

    private fun kata(id: Int, vararg isi: Any): String = RuntimeEnvironment.getApplication().getString(id, *isi)

    private fun potret(nama: String) {
        aturan.waitForIdle()
        val layar = "negara-$kode-$nama-$ukuran"
        captureScreenRoboImage("build/tangkapan/$layar.png")
        aturan.terbaca(layar)
        val semua = ArrayList<String>()
        fun telusur(n: SemanticsNode) {
            val c = n.config
            semua += c.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + c.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
                listOfNotNull(c.getOrNull(SemanticsProperties.StateDescription))
            n.children.forEach(::telusur)
        }
        aturan.onAllNodes(isRoot()).fetchSemanticsNodes().forEach(::telusur)
        assertEquals(emptyList(), semua.filter { "%1" in it || "%2" in it || it.any { h -> h.isDigit() && h !in '0'..'9' } }, layar)
        if (kode != "ID") assertEquals(emptyList(), semua.filter { Regex("\\bRp|\\brupiah", RegexOption.IGNORE_CASE).containsMatchIn(it) }, layar)
    }

    private fun tab(id: Int) {
        aturan.onNodeWithContentDescription(kata(id)).performClick()
        aturan.waitForIdle()
    }

    private fun ketuk(teks: String) {
        aturan.onAllNodes(hasText(teks)).onLast().performScrollTo().performClick()
        aturan.waitForIdle()
    }

    @Test fun layarUtama() {
        val u = usahaInggris(g = g(kode))
        assertEquals(kode, negara.kode)
        val l = assertNotNull(u.laporan)
        assertTrue(l.hilangRp > 0)
        aturan.setContent { TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { AlurUtama(u) } } }
        potret("beranda")
        tab(R.string.tab_catat)
        potret("catat")
        tab(R.string.tab_menu)
        potret("menu")
        ketuk(kata(R.string.rapor_buka))
        potret("rapor")
    }

    @Test fun negaraDiLainnya() {
        val u = usahaInggris(g = g(kode))
        aturan.setContent { TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { AlurUtama(u) } } }
        tab(R.string.tab_lainnya)
        potret("lainnya")
        ketuk(kata(R.string.negara_judul))
        potret("terkunci")
    }

    @Test fun setupMenunjukkanNegaranya() {
        val u = usahaInggris(berjalan = false, g = g(kode))
        u.setup.selesai = false
        u.setup.langkah = LangkahSetup.USAHA
        aturan.setContent { TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { LayarSetup(u, SnackbarHostState(), {}, {}, {}) } } }
        potret("setup")
    }
}
