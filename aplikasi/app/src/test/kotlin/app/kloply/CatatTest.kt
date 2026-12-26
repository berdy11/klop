package app.kloply

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import app.kloply.layar.Borang
import app.kloply.layar.IsianRutin
import app.kloply.layar.IsianTempat
import app.kloply.layar.LayarCatat
import app.kloply.layar.LayarHitung
import app.kloply.layar.LembarCatat
import app.kloply.layar.LembarRutin
import app.kloply.layar.LembarTempat
import app.kloply.layar.saatCatatan
import app.kloply.layar.siapkanRutin
import app.kloply.tema.TemaKloply
import app.kloply.tema.latarCahaya
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.TimeZone

/** Belanja rutin, tanggal belanja, dan tempat simpan bahan. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h1100dp-xhdpi")
class CatatTest {
    @get:Rule val aturan = aturanLayar()

    private val zona = ZoneId.of("Asia/Makassar")
    private val kini = LocalDate.of(2026, 12, 18).atTime(20, 0).atZone(zona)
    private val konteks get() = RuntimeEnvironment.getApplication()
    private val basis by lazy { konteks.deleteDatabase("kloply.db"); BasisData(konteks) }
    private val buku by lazy { BukuCatatan(basis) { kini.toInstant() } }
    private val tambahan by lazy { BukuTambahan(basis) { kini.toInstant() } }
    private val daftar by lazy {
        DaftarMenu(basis, buku).apply {
            Contoh.bahan.forEach(::taruh)
            Contoh.menu.forEach(::taruh)
        }
    }

    private val zonaAsli = TimeZone.getDefault()
    @Before fun zonaTetap() = TimeZone.setDefault(TimeZone.getTimeZone(zona))
    @After fun zonaKembali() = TimeZone.setDefault(zonaAsli)

    private fun buka(gelap: Boolean = false, isi: @Composable () -> Unit) = aturan.setContent {
        TemaKloply(gelap) { Box(Modifier.fillMaxSize().latarCahaya()) { isi() } }
    }

    private fun bukaCatat() {
        val pesan = SnackbarHostState()
        val jual = BukuPenjualan(basis, object : SimpananDraf { override fun baca() = emptyMap<String, String>(); override fun tulis(isi: Map<String, String>) = Unit }) { kini.toInstant() }
        buka { Scaffold(containerColor = Color.Transparent, snackbarHost = { SnackbarHost(pesan) }) { r -> LayarCatat(buku, daftar, jual, pesan, r, tambahan = tambahan) } }
    }

    private fun rutin(nama: String, jumlah: Double, satuan: String, nilai: Long, id: String = nama) = BelanjaRutin(id, kini.toInstant(), nama, jumlah, satuan, nilai)
    private fun ketukDiLembar(teks: String) = aturan.onAllNodesWithText(teks).onLast().performScrollTo().performClick()
    private fun centang(nama: String) = aturan.onNode(hasText(nama) and isToggleable())

    @Test fun waktuCatatanMengikutiTanggalnya() {
        val lalu = LocalDate.of(2026, 12, 15)
        assertEquals(kini.toInstant(), saatCatatan(null, null, kini))
        assertEquals(kini.toInstant(), saatCatatan(kini.toLocalDate(), null, kini))
        assertEquals(lalu.atTime(12, 0).atZone(zona).toInstant(), saatCatatan(lalu, null, kini))
        // Yang dibetulkan tanggalnya tetap memakai jam aslinya.
        val lama = LocalDate.of(2026, 12, 14).atTime(9, 5).atZone(zona).toInstant()
        assertEquals(lalu.atTime(9, 5).atZone(zona).toInstant(), saatCatatan(lalu, lama, kini))
        assertEquals(lama, saatCatatan(LocalDate.of(2026, 12, 14), lama, kini))
        // Tidak pernah di masa depan.
        val malam = LocalDate.of(2026, 12, 14).atTime(23, 0).atZone(zona).toInstant()
        assertEquals(kini.toInstant(), saatCatatan(kini.toLocalDate(), malam, kini))
    }

    @Test fun yangDikembalikanKePemasok() {
        bukaCatat()
        aturan.onNodeWithText("Dikembalikan ke pemasok").performClick()
        // Yang ditawarkan hanya bahan yang dibeli, dengan satuan belanjanya.
        assertTrue(daftar.pilihanCatat(true).none { it.satuan == "porsi" })
        ketukDiLembar("Gula aren cair")
        aturan.onNodeWithContentDescription("Jumlah").performTextReplacement("2")
        aturan.onNodeWithText("Simpan").performClick()
        aturan.waitForIdle()
        val c = buku.isi.single()
        assertEquals(listOf(JenisCatatan.RETUR, "Gula aren cair", 2.0, "botol"), listOf(c.jenis, c.nama, c.jumlah, c.satuan))
        // Dibuka lagi dari HP, dan tidak muncul sebagai pilihan cepat bahan terbuang.
        assertEquals(c, BukuCatatan(basis).isi.single())
        assertEquals(emptyList(), buku.pilihan(false, emptyList()))
        val butir = IsiCadangan(emptyList(), emptyList(), listOf(c), emptyList(), emptyList(), emptyMap(), 25_000).butir().single { it.kunci.endsWith(c.id) }
        assertEquals("retur", butir.jenis)
        assertEquals(listOf(c), IsiCadangan.dari(mapOf(butir.kunci to butir.data)).catatan)
    }

    @Test fun potretRetur() {
        bukaCatat()
        aturan.onNodeWithText("Dikembalikan ke pemasok").performClick()
        ketukDiLembar("Gula aren cair")
        aturan.potretLembar("catat-retur")
    }

    @Test fun belanjaKemarinDanDijadikanRutin() {
        bukaCatat()
        aturan.onNodeWithText("Belanja rutin").assertDoesNotExist()
        aturan.onNodeWithText("Belanja cepat").performClick()
        ketukDiLembar("Susu UHT full cream")
        ketukDiLembar("Kemarin")
        centang("Tambahkan ke belanja rutin").performScrollTo().assertIsOff().performClick().assertIsOn()
        aturan.onNodeWithText("Simpan", substring = true).performClick()
        aturan.waitForIdle()
        val c = buku.isi.single()
        assertEquals(LocalDate.of(2026, 12, 17).atTime(12, 0).atZone(zona).toInstant(), c.saat)
        val r = tambahan.rutin.single()
        assertEquals(listOf(c.nama, c.jumlah, c.satuan, c.nilaiRp), listOf(r.nama, r.jumlah, r.satuan, r.nilaiRp))
        // Tersimpan di basis data, bukan hanya di layar.
        assertEquals(r, BukuTambahan(BasisData(konteks)).rutin.single())
        aturan.onNodeWithText("1 bahan yang sering dibeli").assertIsDisplayed()
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.waitForIdle()
        assertTrue(buku.isi.isEmpty())
        assertTrue(tambahan.rutin.isEmpty())
    }

    @Test fun belanjaRutinSekaliSimpan() {
        tambahan.simpan(rutin("Susu UHT full cream", 12.0, "kotak", 222_000))
        tambahan.simpan(rutin("Espresso blend", 2.0, "pak", 420_000))
        tambahan.simpan(rutin("Gula aren cair", 4.0, "botol", 232_000))
        // Jumlah dan harganya mengikuti belanja terakhir, bukan saat pertama dijadikan rutin.
        buku.tambah(JenisCatatan.BELANJA, "Susu UHT full cream", 10.0, "kotak", 190_000, kini.minusDays(3).toInstant())
        bukaCatat()
        aturan.onNodeWithText("Belanja rutin").performClick()
        aturan.onNodeWithText("Simpan, Rp842.000").assertIsDisplayed()
        centang("Gula aren cair").assertIsOn().performClick().assertIsOff()
        aturan.onNodeWithContentDescription("Takaran Susu UHT full cream dalam kotak").performScrollTo().performTextReplacement("0")
        aturan.onNodeWithText("Simpan").performClick()
        assertEquals(1, buku.isi.size)
        aturan.onNodeWithContentDescription("Takaran Susu UHT full cream dalam kotak").performTextReplacement("6")
        aturan.onNodeWithText("Simpan, Rp534.000").performClick()
        aturan.waitForIdle()
        assertEquals(setOf("Susu UHT full cream" to 114_000L, "Espresso blend" to 420_000L), buku.isi.filter { it.saat == kini.toInstant() }.map { it.nama to it.nilaiRp!! }.toSet())
        aturan.onNodeWithText("2 catatan tersimpan").assertIsDisplayed()
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.waitForIdle()
        assertEquals(1, buku.isi.size)
        assertEquals(3, tambahan.rutin.size)
    }

    @Test fun dikeluarkanDariRutinLaluDiurungkan() {
        tambahan.simpan(rutin("Espresso blend", 2.0, "pak", 420_000))
        bukaCatat()
        aturan.onNodeWithText("Belanja rutin").performClick()
        aturan.onNodeWithContentDescription("Keluarkan Espresso blend dari belanja rutin").performScrollTo().performClick()
        aturan.waitForIdle()
        assertTrue(tambahan.rutin.isEmpty())
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.waitForIdle()
        assertEquals("Espresso blend", tambahan.rutin.single().nama)
    }

    @Test fun tempatSimpanMengurutkanHitungan() {
        val pesan = SnackbarHostState()
        val riwayat = BukuHitungan(basis, zona) { kini.toInstant() }
        val hitungan = HitunganStok(object : SimpananHitungan { override fun baca() = emptyMap<String, Double>(); override fun tulis(id: String, jumlah: Double?) = Unit; override fun kosongkan() = Unit }) { bahanHitung(daftar, riwayat) }
        val awal = hitungan.bahan.map { it.nama }
        val terakhir = awal.last()
        buka { Scaffold(containerColor = Color.Transparent, snackbarHost = { SnackbarHost(pesan) }) { r -> LayarHitung(hitungan, riwayat, daftar, pesan, r, {}, {}, {}) } }
        fun gulir(teks: String) = aturan.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(teks))
        gulir("Atur tempat simpan")
        aturan.onNodeWithText("Atur tempat simpan").performClick()
        aturan.onNodeWithText("Simpan").performClick()
        aturan.onNodeWithText("Pilih tempatnya dulu").assertIsDisplayed()
        aturan.onNodeWithText("Di tempat lain").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("Nama tempatnya").performTextReplacement("gudang")
        centang(terakhir).performScrollTo().performClick().assertIsOn()
        // Nama yang masih diketik ikut memindahkan yang sudah dicentang.
        aturan.onNodeWithContentDescription("Nama tempatnya").performScrollTo().performTextReplacement("gudang  belakang")
        centang(terakhir).performScrollTo().assertIsOn()
        aturan.onNodeWithText("Simpan").performClick()
        aturan.waitForIdle()
        assertEquals("Gudang belakang", daftar.cariBahan(terakhir)!!.tempat)
        assertEquals(listOf(terakhir) + awal.dropLast(1), hitungan.bahan.map { it.nama })
        gulir("Gudang belakang")
        aturan.onNodeWithText("Gudang belakang").assertIsDisplayed()
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.waitForIdle()
        assertNull(daftar.cariBahan(terakhir)!!.tempat)
        assertEquals(awal, hitungan.bahan.map { it.nama })
    }

    private fun potret(nama: String, gelap: Boolean = false, isi: @Composable () -> Unit) {
        buka(gelap, isi)
        aturan.waitForIdle()
        aturan.terbaca("$nama")
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    private val tigaRutin = listOf(rutin("Susu UHT full cream", 12.0, "kotak", 222_000), rutin("Espresso blend", 2.0, "pak", 420_000), rutin("Gula aren cair", 4.0, "botol", 232_000))

    @Composable
    private fun Rutin() = LembarRutin(IsianRutin(lepas = listOf("Gula aren cair")), siapkanRutin(tigaRutin, buku), kini.toLocalDate(), {}, {}) {}

    @Composable
    private fun Tempat() = LembarTempat(
        IsianTempat(mapOf("susu" to "Kulkas bar", daftar.bahanDihitung[1].id to "Rak kering", daftar.bahanDihitung[0].id to "Kulkas bar"), "Kulkas bar"),
        daftar.bahanDihitung, listOf("Kulkas bar", "Rak kering"), {}) {}

    @Test fun potretRetur() {
        bukaCatat()
        aturan.onNodeWithText("Dikembalikan ke pemasok").performClick()
        ketukDiLembar("Gula aren cair")
        aturan.waitForIdle()
        captureScreenRoboImage("build/tangkapan/catat-retur.png")
    }

    @Test fun potretRutin() = potret("rutin") { Rutin() }

    @Test @Config(qualifiers = "w320dp-h1900dp-xhdpi", fontScale = 2f)
    fun potretRutinHurufBesar() = potret("rutin-320-huruf-200", gelap = true) { Rutin() }

    @Test fun potretTempat() = potret("tempat") { Tempat() }

    @Test @Config(qualifiers = "w320dp-h1900dp-xhdpi", fontScale = 2f)
    fun potretTempatHurufBesar() = potret("tempat-320-huruf-200", gelap = true) { Tempat() }

    @Test fun potretBelanjaTanggal() = potret("belanja-tanggal") {
        val b = Borang(JenisCatatan.BELANJA).apply { pilih(daftar.pilihanCatat(true).first()); tanggal = LocalDate.of(2026, 12, 12); rutin = true }
        LembarCatat(b, daftar.pilihanCatat(true), emptyList(), {}, {}, {}, tanggal = kini.toLocalDate() to kini.toLocalDate(), sudahRutin = { _, _ -> false })
    }
}
