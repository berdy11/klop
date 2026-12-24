package app.kloply

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import app.kloply.layar.Borang
import app.kloply.layar.LayarIsiHitung
import app.kloply.layar.LayarKirimHitung
import app.kloply.layar.LayarPerkenalan
import app.kloply.layar.LayarTerkirim
import app.kloply.layar.LembarCatat
import app.kloply.mesin.Status
import app.kloply.tema.TemaKloply
import app.kloply.tema.latarCahaya
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private class SimpananUji(awal: Map<String, Double> = emptyMap()) : SimpananHitungan {
    val isi = awal.toMutableMap()
    override fun baca() = isi.toMap()
    override fun tulis(nama: String, jumlah: Double?) {
        if (jumlah == null) isi.remove(nama) else isi[nama] = jumlah
    }
    override fun kosongkan() = isi.clear()
}

private class CatatanUji(awal: List<Catatan>) : SimpananCatatan {
    val isi = awal.associateBy { it.id }.toMutableMap()
    override fun baca() = isi.values.toList()
    override fun simpan(c: Catatan) { isi[c.id] = c }
    override fun hapus(id: String) { isi.remove(id) }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class LayarTest {
    @get:Rule val aturan = createComposeRule()

    private val sebagian = mapOf("Susu UHT full cream" to 7.25, "Krimer cair" to 0.0, "Gula aren cair" to 30.0)

    private fun hitungan(awal: Map<String, Double> = emptyMap()) = HitunganStok(Contoh.hitungan, SimpananUji(awal))

    private val saat = Instant.parse("2026-12-18T14:00:00Z")

    private fun buku(isi: List<Catatan> = emptyList()) = BukuCatatan(CatatanUji(isi)) { saat }

    private val catatan = listOf(
        Catatan("a", saat.minusSeconds(600), JenisCatatan.BASI, "Susu UHT full cream", 1.0, "kotak", 18_500),
        Catatan("b", saat.minusSeconds(9000), JenisCatatan.MAKAN, "Kopi susu gula aren", 2.0, "gelas", 18_810),
        Catatan("c", saat.minusSeconds(20000), JenisCatatan.BELANJA, "Gula aren cair", 6.0, "botol", 348_000),
        Catatan("d", saat.minusSeconds(21000), JenisCatatan.GAGAL, "Teh celup", 0.5, "pak", null),
    )

    private fun potret(nama: String, gelap: Boolean = false, isi: @Composable () -> Unit) {
        aturan.setContent { TemaKloply(gelap) { Box(Modifier.fillMaxSize().latarCahaya()) { isi() } } }
        aturan.onRoot().captureRoboImage("build/tangkapan/$nama.png")
    }

    @Composable
    private fun IsiTab(tab: Tab, awal: Map<String, Double> = emptyMap(), catatan: List<Catatan> = emptyList()) =
        KerangkaTab(tab, hitungan(awal), buku(catatan), SnackbarHostState(), {}, {}, LocalTime.of(13, 0)) {}

    @Composable
    private fun Isi(posisi: Int, awal: Map<String, Double> = emptyMap()) =
        LayarIsiHitung(hitungan(awal), posisi, false, SnackbarHostState(), {}, {}, {})

    @Test fun mulaiMembukaBeranda() {
        aturan.setContent { TemaKloply(false) { AplikasiKloply() } }
        aturan.onNodeWithText("Mulai").performClick()
        aturan.onNodeWithText("Bahan hilang minggu ini").assertIsDisplayed()
        aturan.onNodeWithContentDescription("Hitung").performClick()
        aturan.onNodeWithContentDescription("Hitung").assertIsSelected()
        aturan.onNodeWithText("Mulai hitung").assertIsDisplayed()
    }

    @Test fun contohDihitungOlehMesin() {
        val susu = Contoh.laporan.terbesar.first()
        assertEquals("Susu UHT full cream", susu.nama)
        assertEquals(194_250, susu.hasil.hilangRp)
        assertEquals(Status.BESAR, susu.status)
        assertEquals(Contoh.laporan.hilangRp, Contoh.laporan.bahan.sumOf { it.hasil.hilangRp ?: 0 })
    }

    @Test fun hitungDariBerandaSampaiTerkirim() {
        val simpanan = SimpananUji()
        val h = HitunganStok(Contoh.hitungan, simpanan)
        aturan.setContent { TemaKloply(false) { AlurUtama(h, buku()) } }
        aturan.onNodeWithText("Hitung stok").performClick()

        // Mengetik memakai koma, lalu "berikutnya" pindah ke bahan kedua dan angkanya sudah tersimpan.
        val susu = aturan.onNodeWithContentDescription("Jumlah Susu UHT full cream dalam kotak")
        susu.performTextReplacement("1,5")
        susu.performImeAction()
        aturan.onNodeWithText("2 dari 15").assertIsDisplayed()
        assertEquals(1.5, simpanan.isi["Susu UHT full cream"])

        // Bahan kedua: tambah satu dan seperempat, lalu nyatakan habis.
        val kedua = Contoh.hitungan[1].nama
        aturan.onNodeWithContentDescription("Tambah seperempat").performClick()
        assertEquals(0.25, simpanan.isi[kedua])
        aturan.onNodeWithText("Stoknya habis").performClick()
        assertEquals(0.0, simpanan.isi[kedua])

        // Sisanya dilewati: belum dihitung tidak pernah menjadi 0.
        repeat(14) { i -> aturan.onNodeWithText(if (i == 0) "Lanjut" else if (i == 13) "Selesai" else "Lewati dulu").performClick() }
        aturan.onNodeWithText("2 dari 15 bahan sudah dihitung").assertIsDisplayed()
        assertEquals(2, simpanan.isi.size)

        aturan.onNodeWithText("Kirim hitungan").performClick()
        aturan.onNodeWithText("Hitungan selesai").assertIsDisplayed()
        aturan.onNodeWithText("Selesai").performClick()
        aturan.onNodeWithText("Mulai hitung").assertIsDisplayed()
    }

    @Test fun bukanAngkaTidakMelanjutkan() {
        val simpanan = SimpananUji(mapOf("Susu UHT full cream" to 4.0))
        val h = HitunganStok(Contoh.hitungan, simpanan)
        aturan.setContent { TemaKloply(false) { LayarIsiHitung(h, 0, false, SnackbarHostState(), { error("tidak boleh pindah") }, {}, {}) } }
        aturan.onNodeWithContentDescription("Jumlah Susu UHT full cream dalam kotak").performTextReplacement("1,2,3")
        aturan.onNodeWithText("Lanjut").performClick()
        aturan.onNodeWithText("Isi dengan angka, contoh: 1,5").assertIsDisplayed()
        assertNull(simpanan.isi["Susu UHT full cream"])
    }

    @Test fun hitunganDilanjutkanSetelahDitutup() {
        val simpanan = SimpananUji()
        HitunganStok(Contoh.hitungan, simpanan)[Contoh.hitungan[0]] = 3.0
        val lagi = HitunganStok(Contoh.hitungan, simpanan)
        assertEquals(3.0, lagi[Contoh.hitungan[0]])
        assertEquals(1, lagi.lanjutDari())
    }

    @Test fun potretPerkenalan() = potret("perkenalan") { LayarPerkenalan {} }

    @Test fun potretBeranda() = potret("beranda") { IsiTab(Tab.BERANDA) }

    @Test fun potretBerandaGelap() = potret("beranda-gelap", gelap = true) { IsiTab(Tab.BERANDA) }

    @Test fun potretBerandaDigulir() {
        aturan.setContent { TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { IsiTab(Tab.BERANDA) } } }
        // Digulir dari kepala, bukan dari daftar, supaya jarinya di mana pun tetap jalan.
        aturan.onNodeWithText("Bahan hilang minggu ini").performTouchInput { swipeUp(startY = 0f, endY = -900f, durationMillis = 600) }
        aturan.waitForIdle()
        aturan.onRoot().captureRoboImage("build/tangkapan/beranda-digulir.png")
    }

    @Test @Config(qualifiers = "w360dp-h1400dp-xhdpi")
    fun potretBerandaPanjang() = potret("beranda-panjang") { IsiTab(Tab.BERANDA) }

    @Test @Config(qualifiers = "w320dp-h1600dp-xhdpi", fontScale = 2f)
    fun potretBerandaHurufBesar() = potret("beranda-320-huruf-200") { IsiTab(Tab.BERANDA) }

    @Test @Config(qualifiers = "w360dp-h1100dp-xhdpi")
    fun potretHitung() = potret("hitung") { IsiTab(Tab.HITUNG) }

    @Test @Config(qualifiers = "w360dp-h1100dp-xhdpi")
    fun potretHitungGelap() = potret("hitung-gelap", gelap = true) { IsiTab(Tab.HITUNG, sebagian) }

    @Test fun potretIsi() = potret("isi") { Isi(0) }

    @Test fun potretIsiPecahanGelap() = potret("isi-pecahan-gelap", gelap = true) { Isi(0, sebagian) }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun potretIsiSempit() = potret("isi-320") { Isi(4, sebagian) }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun potretIsiHurufBesar() = potret("isi-320-huruf-200") { Isi(1) }

    @Test @Config(qualifiers = "w800dp-h1200dp-xhdpi")
    fun potretIsiTablet() = potret("isi-800") { Isi(0, sebagian) }

    @Test fun potretKirim() = potret("kirim") { LayarKirimHitung(hitungan(sebagian), {}, {}, {}) }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 1.3f)
    fun potretKirimKosong() = potret("kirim-320-kosong") { LayarKirimHitung(hitungan(), {}, {}, {}) }

    @Test fun potretTerkirim() = potret("terkirim") { LayarTerkirim(12) {} }

    private fun bukaAlur(b: BukuCatatan) = aturan.setContent { TemaKloply(false) { AlurUtama(hitungan(), b) } }

    @Test fun belanjaDariBerandaMemakaiHargaTerakhir() {
        val b = buku()
        bukaAlur(b)
        aturan.onNodeWithText("Catat belanja").performClick()
        aturan.onNodeWithText("Pilih bahannya dulu").assertIsDisplayed()
        aturan.onNodeWithText("Gula aren cair").performClick()
        aturan.onNodeWithContentDescription("Jumlah").performTextReplacement("6")
        aturan.onNodeWithText("Simpan, Rp348.000").performClick()
        val c = b.isi.single()
        assertEquals(348_000L, c.nilaiRp)
        assertEquals(6.0, c.jumlah)
        aturan.onNodeWithText("Belanja Gula aren cair dicatat: Rp348.000").assertIsDisplayed()
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertEquals(0, b.isi.size) }
    }

    @Test fun totalKurangNolDitawarkanPembetulan() {
        val b = buku()
        bukaAlur(b)
        aturan.onNodeWithText("Catat belanja").performClick()
        aturan.onNodeWithText("Espresso blend").performClick()
        aturan.onNodeWithContentDescription("Total di nota").performTextReplacement("215")
        aturan.onNodeWithText("Maksudnya Rp215.000?").performScrollTo().performClick()
        aturan.onNodeWithText("Simpan, Rp215.000").performClick()
        assertEquals(215_000L, b.isi.single().nilaiRp)
    }

    @Test fun terbuangBeruntunDanIsianYangTertutup() {
        val b = buku()
        bukaAlur(b)
        aturan.onNodeWithContentDescription("Catat").performClick()
        aturan.onNodeWithText("Basi").performClick()
        aturan.onNodeWithText("Roti tawar").performClick()
        aturan.onNodeWithText("Simpan, lalu catat lagi").performClick()
        aturan.onNodeWithText("Tercatat 1: Roti tawar 1\u00A0bungkus").assertIsDisplayed()
        aturan.onNodeWithText("Es krim vanila").performClick()
        // Tertutup sebelum disimpan: isinya bisa dibuka lagi, dan yang sudah tersimpan tidak hilang.
        aturan.onNodeWithContentDescription("Tutup").performClick()
        aturan.onNodeWithText("Buka lagi").performClick()
        aturan.onNodeWithText("Simpan").performClick()
        assertEquals(listOf("Es krim vanila", "Roti tawar"), b.isi.map { it.nama }.sorted())
        aturan.onNodeWithText("2 catatan tersimpan").assertIsDisplayed()
    }

    @Test fun catatanDihapusLaluDiurungkan() {
        val b = buku(catatan)
        val pesan = SnackbarHostState()
        val h = hitungan()
        aturan.setContent { TemaKloply(false) { KerangkaTab(Tab.CATAT, h, b, pesan, {}, {}) {} } }
        aturan.onNode(hasScrollAction()).performScrollToIndex(5)
        aturan.onNodeWithContentDescription("Hapus catatan Susu UHT full cream").performScrollTo().performClick()
        assertEquals(3, b.isi.size)
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertEquals(listOf("a", "b", "c", "d"), b.isi.map { it.id }) }
    }

    @Test fun basisDataMenyimpanApaAdanya() {
        val konteks = RuntimeEnvironment.getApplication()
        val satu = CatatanHp(konteks)
        catatan.forEach(satu::simpan)
        satu.simpan(catatan[0].copy(jumlah = 2.0))
        satu.hapus("b")
        satu.close()
        val dua = CatatanHp(konteks)
        assertEquals(setOf(catatan[0].copy(jumlah = 2.0), catatan[2], catatan[3]), dua.baca().toSet())
        dua.close()
    }

    @Test fun hargaTerakhirMengikutiSatuannya() {
        val b = buku(catatan)
        b.tambah(JenisCatatan.BELANJA, "gula aren cair", 2.0, "botol", 120_000)
        assertEquals(60_000.0, b.hargaTerakhir("Gula aren cair", "botol"))
        assertNull(b.hargaTerakhir("Gula aren cair", "liter"))
        assertEquals("gula aren cair", b.pilihan(true, Contoh.belanja).first().nama)
    }

    @Test @Config(qualifiers = "w360dp-h1300dp-xhdpi")
    fun potretCatat() = potret("catat") { IsiTab(Tab.CATAT, catatan = catatan) }

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretCatatKosongGelap() = potret("catat-kosong-gelap", gelap = true) { IsiTab(Tab.CATAT) }

    @Test @Config(qualifiers = "w320dp-h1900dp-xhdpi", fontScale = 2f)
    fun potretCatatHurufBesar() = potret("catat-320-huruf-200") { IsiTab(Tab.CATAT, catatan = catatan) }

    private fun potretLembar(nama: String, gelap: Boolean = false, jenis: JenisCatatan = JenisCatatan.BELANJA, isi: Borang.() -> Unit = {}) {
        val pilihan = if (jenis == JenisCatatan.BELANJA) Contoh.belanja else Contoh.terbuang
        val borang = Borang(jenis).apply(isi)
        aturan.setContent { TemaKloply(gelap) { LembarCatat(borang, pilihan, emptyList(), {}, {}, {}) } }
        aturan.waitForIdle()
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    @Test fun potretBelanja() = potretLembar("lembar-belanja") { pilih(Contoh.belanja[0]); ubahJumlah("24") }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun potretBelanjaSempit() = potretLembar("lembar-belanja-320") { pilih(Contoh.belanja[2]); ubahTotal("215") }

    @Test fun potretTerbuangLainnyaGelap() = potretLembar("lembar-terbuang-gelap", true, JenisCatatan.BASI) { pilih(null) }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun potretTerbuangHurufBesar() = potretLembar("lembar-terbuang-320-huruf-200", jenis = JenisCatatan.TUMPAH)
}
