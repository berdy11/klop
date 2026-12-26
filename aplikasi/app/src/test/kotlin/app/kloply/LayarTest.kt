package app.kloply

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import app.kloply.layar.AksiRapor
import app.kloply.layar.AksiRincian
import app.kloply.layar.Borang
import app.kloply.layar.IsianBahanHitung
import app.kloply.layar.IsianHarga
import app.kloply.layar.IsianHitungan
import app.kloply.layar.IsianMenu
import app.kloply.layar.LayarIsiHitung
import app.kloply.layar.LayarKirimHitung
import app.kloply.layar.LayarPembuka
import app.kloply.layar.LayarPerkenalan
import app.kloply.layar.LayarRapor
import app.kloply.layar.LayarResep
import app.kloply.layar.LayarRincian
import app.kloply.layar.LayarTerkirim
import app.kloply.layar.PilihanCepatHasil
import app.kloply.layar.IsianUji
import app.kloply.layar.LembarUji
import app.kloply.layar.IsianAntar
import app.kloply.layar.IsianPromo
import app.kloply.layar.IsianTim
import app.kloply.layar.LembarAntar
import app.kloply.layar.LembarPerubahan
import app.kloply.layar.LembarPromo
import app.kloply.layar.LembarTim
import app.kloply.layar.menuUntukUji
import app.kloply.layar.LembarBahanHitung
import app.kloply.layar.LembarCara
import app.kloply.layar.LembarCaraRapor
import app.kloply.layar.LembarCatat
import app.kloply.layar.LembarHarga
import app.kloply.layar.LembarHitungan
import app.kloply.layar.LayarPenjualan
import app.kloply.layar.LembarKartu
import app.kloply.layar.LembarMenu
import app.kloply.layar.LembarNamaMenu
import app.kloply.layar.LembarPenjualan
import app.kloply.layar.LembarPeriode
import app.kloply.layar.LembarRentang
import app.kloply.layar.LembarSimulasi
import app.kloply.layar.LembarTambahBahan
import app.kloply.mesin.Modal
import app.kloply.mesin.PesanAntar
import app.kloply.mesin.Rentang
import app.kloply.mesin.Status
import app.kloply.tema.TemaKloply
import app.kloply.tema.latarCahaya
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.io.File
import kotlin.test.assertFalse
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.math.roundToLong

private class SimpananUji(awal: Map<String, Double> = emptyMap()) : SimpananHitungan {
    val isi = awal.toMutableMap()
    override fun baca() = isi.toMap()
    override fun tulis(id: String, jumlah: Double?) {
        if (jumlah == null) isi.remove(id) else isi[id] = jumlah
    }
    override fun kosongkan() = isi.clear()
}

private class RiwayatUji(awal: List<Hitungan> = emptyList()) : SimpananRiwayat {
    val isi = awal.associateBy { it.id }.toMutableMap()
    override fun bacaHitungan() = isi.values.toList()
    override fun simpanHitungan(h: Hitungan) { isi[h.id] = h }
    override fun hapusHitungan(id: String) { isi.remove(id) }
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
    @get:Rule val aturan = aturanLayar()

    private val sebagian = mapOf("Susu UHT full cream" to 7.25, "Krimer cair" to 0.0, "Gula aren cair" to 30.0)

    private fun hitungan(awal: Map<String, Double> = emptyMap()) = HitunganStok(SimpananUji(awal)) { HitungUji.hitungan }

    private fun riwayat(isi: List<Hitungan> = emptyList(), jam: () -> Instant = { saat }) =
        BukuHitungan(RiwayatUji(isi), ZoneId.of("Asia/Makassar"), jam = jam)

    private fun usaha(
        b: BukuCatatan = buku(),
        d: DaftarMenu = daftar(b),
        j: BukuPenjualan = jual(),
        r: BukuHitungan = riwayat(),
        h: HitunganStok = HitunganStok(SimpananUji()) { bahanHitung(d, r) },
        setup: Map<String, String> = mapOf("tanpa_lengkap" to "1"),
    ) = Usaha(h, b, d, j, r, SetupAwal(DrafUji(setup + ("selesai" to "1"))), Setelan(DrafUji()))

    private val saat = Instant.parse("2026-12-18T14:00:00Z")

    private fun buku(isi: List<Catatan> = emptyList()) = BukuCatatan(CatatanUji(isi)) { saat }

    private val pilihanBelanja get() = daftar().pilihanCatat(true)

    private val catatan = listOf(
        Catatan("a", saat.minusSeconds(600), JenisCatatan.BASI, "Susu UHT full cream", 1.0, "kotak", 18_500),
        Catatan("b", saat.minusSeconds(9000), JenisCatatan.MAKAN, "Kopi susu gula aren", 2.0, "gelas", 18_810),
        Catatan("c", saat.minusSeconds(20000), JenisCatatan.BELANJA, "Gula aren cair", 6.0, "botol", 348_000),
        Catatan("d", saat.minusSeconds(21000), JenisCatatan.GAGAL, "Teh celup", 0.5, "pak", null),
    )

    private fun potret(nama: String, gelap: Boolean = false, kaca: Boolean = true, isi: @Composable () -> Unit) {
        aturan.setContent { TemaKloply(gelap, kaca) { Box(Modifier.fillMaxSize().latarCahaya()) { isi() } } }
        aturan.terbaca("$nama")
        aturan.onRoot().captureRoboImage("build/tangkapan/$nama.png")
    }

    @Composable
    private fun IsiTab(tab: Tab, awal: Map<String, Double> = emptyMap(), catatan: List<Catatan> = emptyList(), jual: BukuPenjualan = jual()) =
        IsiTab(tab, usaha(buku(catatan), j = jual, h = hitungan(awal)))

    @Composable
    private fun IsiTab(tab: Tab, u: Usaha) =
        KerangkaTab(tab, u, SnackbarHostState(), {}, {}, {}, {}, LocalTime.of(13, 0), lihatContoh = u.riwayat.isi.isEmpty()) {}

    @Composable
    private fun Isi(posisi: Int, awal: Map<String, Double> = emptyMap()) =
        LayarIsiHitung(hitungan(awal), posisi, false, SnackbarHostState(), {}, {}, {})

    @Test fun pindahTabDariBeranda() {
        aturan.setContent { TemaKloply(false) { AlurUtama(usaha()) } }
        aturan.onNodeWithText("Hitung stok pertamamu").assertIsDisplayed()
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
        val h = HitunganStok(simpanan) { HitungUji.hitungan }
        aturan.setContent { TemaKloply(false) { AlurUtama(usaha(h = h)) } }
        aturan.onNodeWithText("Hitung stok").performClick()

        // Mengetik memakai koma, lalu "berikutnya" pindah ke bahan kedua dan angkanya sudah tersimpan.
        val susu = aturan.onNodeWithContentDescription("Jumlah Susu UHT full cream dalam kotak")
        susu.performTextReplacement("1,5")
        susu.performImeAction()
        aturan.onNodeWithText("2 dari 15").assertIsDisplayed()
        assertEquals(1.5, simpanan.isi["Susu UHT full cream"])

        // Bahan kedua: tambah satu dan seperempat, lalu nyatakan habis.
        val kedua = HitungUji.hitungan[1].nama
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
        val h = HitunganStok(simpanan) { HitungUji.hitungan }
        aturan.setContent { TemaKloply(false) { LayarIsiHitung(h, 0, false, SnackbarHostState(), { error("tidak boleh pindah") }, {}, {}) } }
        aturan.onNodeWithContentDescription("Jumlah Susu UHT full cream dalam kotak").performTextReplacement("1,2,3")
        aturan.onNodeWithText("Lanjut").performClick()
        aturan.onNodeWithText("Isi dengan angka, contoh: 1,5").assertIsDisplayed()
        assertNull(simpanan.isi["Susu UHT full cream"])
    }

    @Test fun nolDanTerlaluSedikitDitanyaLagi() {
        val simpanan = SimpananUji()
        val h = HitunganStok(simpanan) { HitungUji.hitungan }
        aturan.setContent { TemaKloply(false) { LayarIsiHitung(h, 0, false, SnackbarHostState(), {}, {}, {}) } }
        // Menambah satu per satu tidak ditegur di tengah jalan.
        val tambah = aturan.onAllNodes(hasContentDescription("Tambah satu"))[0]
        aturan.mainClock.autoAdvance = false
        // Perubahan dari ketukan baru tersusun setelah jamnya maju sekali.
        fun berhenti() { aturan.waitForIdle(); aturan.mainClock.advanceTimeBy(200); aturan.waitForIdle(); aturan.mainClock.advanceTimeBy(1_000) }
        tambah.performClick()
        aturan.mainClock.advanceTimeBy(200)
        aturan.onNodeWithText("Hitungan lalu", substring = true).assertDoesNotExist()
        aturan.mainClock.advanceTimeBy(1_000)
        aturan.onNodeWithText("Yakin 1", substring = true).assertIsDisplayed()
        tambah.performClick()
        berhenti()
        assertEquals(2.0, simpanan.isi["Susu UHT full cream"])
        aturan.onNodeWithText("Hitungan lalu", substring = true).assertDoesNotExist()
        aturan.onNodeWithText("Stoknya habis").performClick()
        berhenti()
        aturan.onNodeWithText("Yakin habis? Hitungan lalu 7,5", substring = true).assertIsDisplayed()
        // Hanya ditanya: angkanya tetap tersimpan.
        assertEquals(0.0, simpanan.isi["Susu UHT full cream"])
    }

    @Test fun hitunganDilanjutkanSetelahDitutup() {
        val simpanan = SimpananUji()
        HitunganStok(simpanan) { HitungUji.hitungan }[HitungUji.hitungan[0]] = 3.0
        val lagi = HitunganStok(simpanan) { HitungUji.hitungan }
        assertEquals(3.0, lagi[HitungUji.hitungan[0]])
        assertEquals(1, lagi.lanjutDari())
    }

    @Test fun potretPerkenalan() = potret("perkenalan") { LayarPerkenalan {} }

    /** Mulai dari bentuk logonya saja, seperti layar pembuka sistem, lalu lanjut sendiri. */
    @Test fun pembukaTerbukaLaluLanjutSendiri() {
        aturan.mainClock.autoAdvance = false
        var selesai = 0
        aturan.setContent { TemaKloply(false) { LayarPembuka { selesai++ } } }
        aturan.mainClock.advanceTimeBy(100)
        aturan.onRoot().captureRoboImage("build/tangkapan/pembuka-0.png")
        aturan.mainClock.advanceTimeBy(250)
        aturan.onRoot().captureRoboImage("build/tangkapan/pembuka-1.png")
        aturan.mainClock.advanceTimeBy(1_250)
        aturan.onRoot().captureRoboImage("build/tangkapan/pembuka-2.png")
        assertEquals(0, selesai)
        aturan.mainClock.advanceTimeBy(1_000)
        assertEquals(1, selesai)
    }

    @Test fun potretPembukaGelap() = potret("pembuka-gelap", gelap = true) { LayarPembuka {} }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun potretPembukaHurufBesar() = potret("pembuka-320-huruf-200") { LayarPembuka {} }

    /** Nama dan jam yang dilewati saat persiapan ditanyakan sekali, di bawah laporan pertama. */
    @Test @Config(qualifiers = "w360dp-h1500dp-xhdpi")
    fun namaDanJamDitanyakanSetelahLaporanPertama() {
        val u = usaha(j = jual(listOf(terjual("x", Rentang(des(12), des(18)), 0 to 100, 1 to 40))), r = riwayat(duaHitungan), setup = emptyMap())
        aturan.setContent { TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { IsiTab(Tab.BERANDA, u) } } }
        aturan.onNodeWithText("Lengkapi usahamu").performScrollTo().assertIsDisplayed()
        aturan.onRoot().captureRoboImage("build/tangkapan/lapor-lengkapi.png")
        aturan.onNodeWithText("Nama usaha").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("Nama usaha").performTextReplacement("Kedai Teduh")
        aturan.onNodeWithText("Simpan").performClick()
        aturan.waitForIdle()
        assertEquals("Kedai Teduh", u.setup.nama)
        aturan.onNodeWithText("Dipakai untuk jadwal hitung berikutnya.").performScrollTo().assertIsDisplayed()
        aturan.onNodeWithText("Tidak usah").performScrollTo().performClick()
        aturan.onNodeWithText("Lengkapi usahamu").assertDoesNotExist()
        assertTrue(u.setup.tanpaLengkap)
        assertNull(u.setup.jam)
    }

    /** Satu arti di Hitung stok dan di Catat: pecahan selalu menambah. */
    @Test fun pecahanDiCatatMenambah() {
        val b = buku()
        bukaAlur(b)
        aturan.onNodeWithText("Catat belanja").performClick()
        aturan.onNodeWithText("Gula aren cair").performClick()
        aturan.onNodeWithText("½").performScrollTo().performClick()
        aturan.onNodeWithText("½").performClick()
        aturan.onNodeWithText("¼").performClick()
        aturan.onNodeWithText("Utuh").performClick()
        aturan.onNodeWithText("Simpan, Rp188.500").performClick()
        aturan.runOnIdle { assertEquals(3.25, b.isi.single().jumlah) }
    }

    @Test fun potretBeranda() = potret("beranda") { IsiTab(Tab.BERANDA) }

    @Test fun potretBerandaGelap() = potret("beranda-gelap", gelap = true) { IsiTab(Tab.BERANDA) }

    @Test fun potretBerandaDigulir() {
        aturan.setContent { TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { IsiTab(Tab.BERANDA) } } }
        // Digulir dari kepala, bukan dari daftar, supaya jarinya di mana pun tetap jalan.
        aturan.onNodeWithText("Bahan hilang minggu ini").performTouchInput { swipeUp(startY = 0f, endY = -900f, durationMillis = 600) }
        aturan.waitForIdle()
        aturan.terbaca("beranda-digulir")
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

    @Test fun potretKirim() = potret("kirim") { LayarKirimHitung(hitungan(sebagian), listOf(des(18), des(17)), des(18), null, {}, {}, {}) }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 1.3f)
    fun potretKirimKosong() = potret("kirim-320-kosong") { LayarKirimHitung(hitungan(), listOf(des(18), des(17)), des(18), des(18), {}, {}, {}) }

    @Test fun potretTerkirim() = potret("terkirim") { LayarTerkirim(12, false, "Kamis, 24\u00A0Des\u00A0· 22.00\u00A0WITA", false, {}) {} }

    private fun bukaAlur(b: BukuCatatan) = aturan.setContent { TemaKloply(false) { AlurUtama(usaha(b)) } }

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
        aturan.onNodeWithText("Sirup pandan").performClick()
        aturan.onNodeWithText("Simpan, lalu catat lagi").performClick()
        aturan.onNodeWithText("Tercatat 1: Sirup pandan 1\u00A0botol").assertIsDisplayed()
        aturan.onNodeWithText("Es krim vanila").performClick()
        // Tertutup sebelum disimpan: isinya bisa dibuka lagi, dan yang sudah tersimpan tidak hilang.
        aturan.onNodeWithContentDescription("Tutup").performClick()
        aturan.onNodeWithText("Buka lagi").performClick()
        aturan.onNodeWithText("Simpan").performClick()
        assertEquals(listOf("Es krim vanila", "Sirup pandan"), b.isi.map { it.nama }.sorted())
        aturan.onNodeWithText("2 catatan tersimpan").assertIsDisplayed()
    }

    @Test fun catatanDihapusLaluDiurungkan() {
        val b = buku(catatan)
        val pesan = SnackbarHostState()
        val u = usaha(b)
        aturan.setContent { TemaKloply(false) { KerangkaTab(Tab.CATAT, u, pesan, {}, {}, {}, {}) {} } }
        aturan.onNode(hasScrollAction()).performScrollToIndex(5)
        aturan.onNodeWithContentDescription("Hapus catatan Susu UHT full cream").performScrollTo().performClick()
        assertEquals(3, b.isi.size)
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertEquals(listOf("a", "b", "c", "d"), b.isi.map { it.id }) }
    }

    @Test fun basisDataMenyimpanApaAdanya() {
        val konteks = RuntimeEnvironment.getApplication()
        val satu = BasisData(konteks)
        catatan.forEach(satu::simpan)
        satu.simpan(catatan[0].copy(jumlah = 2.0))
        satu.hapus("b")
        satu.close()
        val dua = BasisData(konteks)
        assertEquals(setOf(catatan[0].copy(jumlah = 2.0), catatan[2], catatan[3]), dua.baca().toSet())
        dua.close()
    }

    @Test fun hargaTerakhirMengikutiSatuannya() {
        val b = buku(catatan)
        b.tambah(JenisCatatan.BELANJA, "gula aren cair", 2.0, "botol", 120_000)
        assertEquals(60_000.0, b.hargaTerakhir("Gula aren cair", "botol"))
        assertNull(b.hargaTerakhir("Gula aren cair", "liter"))
        assertEquals("Gula aren cair", b.pilihan(true, pilihanBelanja).first().nama)
    }

    @Test @Config(qualifiers = "w360dp-h1300dp-xhdpi")
    fun potretCatat() = potret("catat") { IsiTab(Tab.CATAT, catatan = catatan) }

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretCatatKosongGelap() = potret("catat-kosong-gelap", gelap = true) { IsiTab(Tab.CATAT) }

    @Test @Config(qualifiers = "w320dp-h1900dp-xhdpi", fontScale = 2f)
    fun potretCatatHurufBesar() = potret("catat-320-huruf-200") { IsiTab(Tab.CATAT, catatan = catatan) }

    private fun potretLembar(nama: String, gelap: Boolean = false, jenis: JenisCatatan = JenisCatatan.BELANJA, isi: Borang.() -> Unit = {}) {
        val pilihan = daftar().pilihanCatat(jenis == JenisCatatan.BELANJA)
        val borang = Borang(jenis).apply(isi)
        aturan.setContent { TemaKloply(gelap) { LembarCatat(borang, pilihan, emptyList(), {}, {}, {}) } }
        aturan.waitForIdle()
        aturan.terbaca("$nama")
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    @Test fun potretBelanja() = potretLembar("lembar-belanja") { pilih(pilihanBelanja[1]); ubahJumlah("24") }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun potretBelanjaSempit() = potretLembar("lembar-belanja-320") { pilih(pilihanBelanja[0]); ubahTotal("215") }

    @Test fun potretTerbuangLainnyaGelap() = potretLembar("lembar-terbuang-gelap", true, JenisCatatan.BASI) { pilih(null) }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun potretTerbuangHurufBesar() = potretLembar("lembar-terbuang-320-huruf-200", jenis = JenisCatatan.TUMPAH)

    private class MenuUji(var bahan: List<Bahan>, var menu: List<Menu>) : SimpananMenu {
        override fun bacaBahan() = bahan
        override fun bacaMenu() = menu
        override fun simpanBahan(b: Bahan) { bahan = bahan.filter { it.id != b.id } + b }
        override fun hapusBahan(id: String) { bahan = bahan.filter { it.id != id } }
        override fun simpanMenu(m: Menu) { menu = menu.filter { it.id != m.id } + m }
        override fun hapusMenu(id: String) { menu = menu.filter { it.id != id } }
    }

    private fun daftar(b: BukuCatatan = buku(), menu: List<Menu> = Contoh.menu) = DaftarMenu(MenuUji(Contoh.bahan, menu), b)

    private fun bukaMenu(d: DaftarMenu, b: BukuCatatan = buku(), j: BukuPenjualan = jual()) {
        val u = usaha(b, d, j)
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        aturan.onNodeWithContentDescription("Menu").performClick()
    }

    @Test fun menuBaruSampaiModalnyaMuncul() {
        val d = daftar()
        bukaMenu(d)
        aturan.onNode(hasScrollAction() and hasScrollToIndexAction()).performScrollToIndex(5)
        aturan.onNodeWithText("Tambah menu").performClick()
        aturan.onNodeWithContentDescription("Nama menu").performTextReplacement("cafe  LATTE")
        aturan.onNodeWithText("Menu itu sudah ada").assertIsDisplayed()
        aturan.onNodeWithContentDescription("Nama menu").performTextReplacement("Kopi susu boba")
        aturan.onNodeWithContentDescription("Harga jual, tanpa pajak").performTextReplacement("22rb")
        aturan.onNodeWithText("Tambah").performClick()

        // Bahan yang sudah ada cukup diketuk; bahan baru perlu satuan takar.
        aturan.onNodeWithText("Tambah bahan").performClick()
        aturan.onNodeWithText("Espresso blend").performClick()
        aturan.onNodeWithContentDescription("Takaran Espresso blend dalam gram").performTextReplacement("18")
        aturan.onNodeWithText("Modal per porsi Rp3.780").assertIsDisplayed()
        aturan.onNodeWithText("Tambah bahan").performClick()
        aturan.onNodeWithContentDescription("Nama bahan").performTextReplacement("Boba")
        aturan.onNodeWithText("gram").performScrollTo().performClick()
        aturan.onNodeWithText("Tambah").performClick()
        aturan.onNodeWithContentDescription("Takaran Boba dalam gram").performScrollTo().performTextReplacement("30")
        aturan.onNodeWithText("Harga 1 bahan belum diisi").assertIsDisplayed()

        // Harga nota untuk satu pak; isi 1 dianggap 1 kg setelah usulnya diketuk.
        aturan.onNodeWithText("Isi harga belanjanya").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("Harga belanja").performTextReplacement("45.000")
        aturan.onNodeWithText("pak").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("Isi satu pak, dalam gram").performScrollTo().performTextReplacement("1")
        aturan.onNodeWithText("Maksudnya 1.000\u00A0gram?").performScrollTo().performClick()
        aturan.onNodeWithText("Simpan").performClick()
        aturan.onNodeWithText("Modal per porsi Rp5.130").assertIsDisplayed()
        aturan.onNodeWithText("Simpan resep").performClick()

        val m = d.cariMenu("kopi susu boba")!!
        assertEquals(22_000L, m.hargaJual)
        assertEquals(listOf<Double?>(18.0, 30.0), m.resep.map { it.jumlah })
        aturan.onNodeWithText("Resep Kopi susu boba tersimpan").assertIsDisplayed()
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertEquals(0, d.menu(m.id)!!.resep.size) }
    }

    @Test fun hargaJualDiubahDanMenuDihapusBisaDiurungkan() {
        val d = daftar()
        bukaMenu(d)
        aturan.onNodeWithText("Cafe latte").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("Harga jual, tanpa pajak").performTextReplacement("8")
        aturan.onNodeWithText("Maksudnya Rp8.000?").performClick()
        aturan.onNodeWithText("Rugi Rp880 per porsi. Modal 111% dari harga jual.").assertIsDisplayed()
        aturan.onNodeWithText("Simpan").performClick()
        assertEquals(8_000L, d.cariMenu("Cafe latte")!!.hargaJual)
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertEquals(25_000L, d.cariMenu("Cafe latte")!!.hargaJual) }
        aturan.onNodeWithText("Cafe latte").performClick()
        aturan.onNodeWithText("Hapus menu").performScrollTo().performClick()
        aturan.runOnIdle { assertNull(d.cariMenu("Cafe latte")) }
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertEquals(Contoh.menu.map { it.id }, d.menu.map { it.id }) }
    }

    @Test fun belanjaMemperbaruiModal() {
        val b = buku()
        val d = daftar(b)
        val kopi = d.cariMenu("Kopi susu gula aren")!!
        assertEquals(9_405, (d.modal(kopi) as Modal.Ada).rp)
        b.tambah(JenisCatatan.BELANJA, "susu uht full cream", 2.0, "kotak", 40_000)
        assertEquals(9_630, (d.modal(kopi) as Modal.Ada).rp)
        assertEquals(20_000.0, b.pilihan(true, d.pilihanCatat(true)).first().harga)
    }

    @Test fun hapusContohMenyisakanYangSudahDiubah() {
        val d = daftar()
        d.ubahMenu(d.menu.first().copy(hargaJual = 21_000))
        val kembalikan = d.hapusContoh()
        assertEquals(listOf("Kopi susu gula aren"), d.menu.map { it.nama })
        assertEquals(4, d.bahan.size)
        kembalikan()
        assertEquals(Contoh.menu.map { it.nama }, d.menu.map { it.nama })
        assertEquals(Contoh.bahan.size, d.bahan.size)
    }

    @Test fun basisDataLamaDinaikkanTanpaKehilanganCatatan() {
        val konteks = RuntimeEnvironment.getApplication()
        konteks.deleteDatabase("kloply.db")
        konteks.openOrCreateDatabase("kloply.db", 0, null).use {
            it.execSQL("CREATE TABLE catatan(id TEXT PRIMARY KEY, saat INTEGER NOT NULL, jenis TEXT NOT NULL, nama TEXT NOT NULL, jumlah REAL NOT NULL, satuan TEXT NOT NULL, nilai_rp INTEGER)")
            it.execSQL("INSERT INTO catatan VALUES('a', 0, 'belanja', 'Gula', 1, 'pak', 15000)")
            it.version = 1
        }
        val satu = BasisData(konteks)
        assertEquals("Gula", satu.baca().single().nama)
        assertEquals(Contoh.menu, satu.bacaMenu().sortedBy { it.urutan })
        assertEquals(Contoh.bahan, satu.bacaBahan())
        val d = DaftarMenu(satu, BukuCatatan(satu))
        d.ubahMenu(d.menu.first().copy(nama = "Kopi aren", resep = d.menu.first().resep.take(2)))
        d.ubahHarga(d.bahan.first(), "pak", 500.0, 110_000)
        d.hapusContoh()
        satu.close()
        val dua = BasisData(konteks)
        assertEquals(d.menu.toList(), dua.bacaMenu())
        assertEquals(d.bahan.toList(), dua.bacaBahan())
        assertEquals(2, dua.bacaMenu().single().resep.size)
        // Versi 4 belum mengenal tanda cadangan.
        dua.writableDatabase.run {
            turunkan(4)
        }
        dua.close()
        val tiga = BasisData(konteks)
        assertEquals(0, tiga.bacaTanda().size)
        assertEquals(d.menu.toList(), tiga.bacaMenu())
        assertEquals(d.bahan.toList(), tiga.bacaBahan())
        // Versi 5 belum mengenal bahan yang dipilih sendiri untuk dihitung.
        tiga.writableDatabase.run {
            turunkan(5)
        }
        tiga.close()
        val empat = BasisData(konteks)
        assertEquals(d.bahan.toList(), empat.bacaBahan())
        val e = DaftarMenu(empat, BukuCatatan(empat))
        e.hitungBahan(e.bahan.first(), false)
        e.tambahBahanHitung("Tisu", "lembar", "pak", 250.0)
        empat.close()
        BasisData(konteks).use { assertEquals(e.bahan.toList(), it.bacaBahan()) }
        assertEquals(listOf(false, true), listOf(e.bahan.first(), e.bahan.last()).map { it.dihitung })
    }

    private val seratus = List(100) { i -> Menu("m$i", "Menu nomor ${i + 1}", Kelompok.KOPI, 15_000, emptyList(), i) }

    @Test fun resepYangSudahTerjualDitandaiSaatDiganti() {
        val b = buku()
        val milik = Contoh.menu.map { it.copy(contoh = false) }
        val d = daftar(b, milik)
        val j = jual(listOf(terjual("a", Rentang(des(17)), 0 to 10)))
        val u = Usaha(hitungan(), b, d, j, riwayat(), SetupAwal(DrafUji()), Setelan(DrafUji()))
        val laku = d.menu("contoh-menu-1")!!
        val lain = d.menu("contoh-menu-2")!!
        val urungkan = u.tandaiResep(listOf(laku, lain, laku.copy(contoh = true)))
        assertEquals(listOf(laku.id), u.tambahan.gantiResep.map { it.id })
        u.tandaiResep(listOf(laku))
        assertEquals(1, u.tambahan.gantiResep.size)
        urungkan()
        assertTrue(u.tambahan.gantiResep.isEmpty())
    }

    @Test fun seratusMenuBisaDicari() {
        val d = daftar(menu = seratus)
        bukaMenu(d)
        aturan.onNodeWithContentDescription("Cari menu").performTextReplacement("nomor 87")
        aturan.onNodeWithText("Menu nomor 87").performScrollTo().assertIsDisplayed()
        aturan.onNodeWithText("Menu nomor 1").assertDoesNotExist()
    }

    @Test fun potretSeratusMenu() = potret("menu-100") {
        IsiTab(Tab.MENU, usaha(d = daftar(menu = seratus)))
    }

    @Test @Config(qualifiers = "w360dp-h1300dp-xhdpi")
    fun potretMenu() = potret("menu") { IsiTab(Tab.MENU) }

    @Test @Config(qualifiers = "w360dp-h900dp-xhdpi")
    fun potretMenuKosongGelap() = potret("menu-kosong-gelap", gelap = true) {
        IsiTab(Tab.MENU, usaha(d = daftar(menu = emptyList())))
    }

    @Test @Config(qualifiers = "w320dp-h1900dp-xhdpi", fontScale = 2f)
    fun potretMenuHurufBesar() = potret("menu-320-huruf-200") { IsiTab(Tab.MENU) }

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretResep() = potret("resep") { LayarResep(daftar(), "contoh-menu-1", SnackbarHostState()) {} }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun potretResepKosongGelap() = potret("resep-kosong-gelap", gelap = true) { LayarResep(daftar(), "contoh-menu-9", SnackbarHostState()) {} }

    @Test @Config(qualifiers = "w320dp-h1300dp-xhdpi", fontScale = 2f)
    fun potretResepHurufBesar() = potret("resep-320-huruf-200") { LayarResep(daftar(), "contoh-menu-1", SnackbarHostState()) {} }

    private fun potretJendela(nama: String, gelap: Boolean = false, isi: @Composable () -> Unit) {
        aturan.setContent { TemaKloply(gelap) { isi() } }
        aturan.waitForIdle()
        aturan.terbaca("$nama")
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    @Test fun potretLembarMenu() {
        val d = daftar()
        potretJendela("lembar-menu") { LembarMenu(IsianMenu.dari(d.menu[0], false), d.modal(d.menu[0]), {}, {}, {}, {}, {}) }
    }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun potretLembarMenuHurufBesar() {
        val d = daftar()
        potretJendela("lembar-menu-320-huruf-200") { LembarMenu(IsianMenu.dari(d.menu[0], false), d.modal(d.menu[0]), {}, {}, {}, {}, {}) }
    }

    @Test fun potretMenuBaru() = potretJendela("lembar-menu-baru") { LembarNamaMenu(IsianMenu(null, true, "", Kelompok.KOPI, ""), false, {}, {}) }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun potretTambahBahan() = potretJendela("lembar-bahan-gelap", gelap = true) {
        LembarTambahBahan("Bub", null, Contoh.bahan.map { it.nama }, false, {}, {}, {}, {}, {})
    }

    @Test fun potretHarga() = potretJendela("lembar-harga") {
        LembarHarga("Bubuk cokelat", IsianHarga("x", "gram", "Rp90.000", "pak", "25"), {}, {}, {})
    }

    private class JualUji(var isi: List<Penjualan> = emptyList()) : SimpananPenjualan {
        override fun bacaPenjualan() = isi
        override fun gantiPenjualan(buang: List<Penjualan>, baru: List<Penjualan>) { isi = isi - buang.toSet() + baru }
    }

    private class DrafUji(var isi: Map<String, String> = emptyMap()) : SimpananDraf {
        override fun baca() = isi
        override fun tulis(isi: Map<String, String>) { this.isi = isi }
    }

    // Jumat 18 Des 2026, 22.00 WITA.
    private fun jual(isi: List<Penjualan> = emptyList(), draf: DrafUji = DrafUji()) =
        BukuPenjualan(JualUji(isi), draf, ZoneId.of("Asia/Makassar")) { saat }

    private fun des(h: Int) = LocalDate.of(2026, 12, h)

    private fun terjual(id: String, r: Rentang, vararg isi: Pair<Int, Long>) = Penjualan(
        id, r, saat.minusSeconds(3600), isi.map { (n, q) -> Contoh.menu[n].let { Terjual(it.id, it.nama, q, it.hargaJual) } },
    )

    private fun isiJual(menu: String, teks: String) =
        aturan.onNodeWithContentDescription("Terjual $menu").performScrollTo().performTextReplacement(teks)

    @Test fun penjualanDicatatDitundaLaluDisimpan() {
        val draf = DrafUji()
        val j = jual(draf = draf)
        bukaMenu(daftar(), j = j)
        aturan.onNodeWithContentDescription("Catat").performClick()
        aturan.onNodeWithText("Catat penjualan").performClick()
        aturan.onNodeWithText("Untuk Jum 18\u00A0Des").assertIsDisplayed()
        aturan.onNodeWithText("Kemarin").performClick()
        isiJual("Kopi susu gula aren", "41")
        isiJual("Cafe latte", "2,5")
        aturan.onNodeWithText("Betulkan jumlah Cafe latte dulu").assertIsDisplayed()
        isiJual("Cafe latte", "9")
        aturan.onNodeWithContentDescription("Tambah Cafe latte").performClick()
        aturan.onNodeWithText("51 porsi, sekitar Rp1.070.000 tanpa pajak").assertIsDisplayed()

        // Terputus: isiannya tetap ada, juga setelah aplikasi dibuka ulang, dengan tanggal yang sama.
        aturan.onNodeWithContentDescription("Kembali").performClick()
        aturan.onNodeWithText("Lanjutkan, 2 menu sudah terisi").assertIsDisplayed()
        assertEquals(Rentang(des(17)), jual(draf = DrafUji(draf.isi)).mulai().rentang)
        aturan.onNodeWithText("Catat penjualan").performClick()
        aturan.onNodeWithText("Simpan").performClick()
        aturan.onNodeWithText("Penjualan Kam 17\u00A0Des tersimpan, 51 porsi").assertIsDisplayed()
        assertEquals(listOf(41L, 10L), j.isi.single().isi.map { it.jumlah })
        assertEquals(0, draf.isi.size)

        // Urungkan mengembalikan angkanya sebagai isian.
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle {
            assertEquals(0, j.isi.size)
            assertEquals("41", j.mulai().teks("contoh-menu-1"))
        }
    }

    @Test fun tanggalYangSamaDigantiAtauDitambahkan() {
        val lama = terjual("x", Rentang(des(18)), 0 to 20, 3 to 5)
        val j = jual(listOf(lama))
        bukaMenu(daftar(), j = j)
        aturan.onNodeWithContentDescription("Catat").performClick()
        aturan.onNodeWithText("Catat penjualan").performClick()
        isiJual("Kopi susu gula aren", "7")
        aturan.onNodeWithText("Simpan").performClick()
        aturan.onNodeWithText("Yang tersimpan 25 porsi. Yang baru 7 porsi.").assertIsDisplayed()
        aturan.onNodeWithText("Tambahkan ke yang lama").performClick()
        aturan.runOnIdle { assertEquals(mapOf("Kopi susu gula aren" to 27L, "Americano" to 5L), j.isi.single().isi.associate { it.nama to it.jumlah }) }
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertEquals(listOf(lama), j.isi) }

        // Total seminggu mencakup hari itu, jadi hanya boleh mengganti.
        aturan.onNodeWithText("Catat penjualan").performClick()
        aturan.onNodeWithText("Total seminggu").performScrollTo().performClick()
        aturan.onNodeWithText("Simpan").performClick()
        aturan.onNodeWithText("Sebagian tanggalnya sudah tercatat").assertIsDisplayed()
        aturan.onNodeWithText("Tambahkan ke yang lama").assertDoesNotExist()
        aturan.onNodeWithText("Ganti yang lama").performClick()
        aturan.runOnIdle {
            assertEquals(Rentang(des(12), des(18)), j.isi.single().rentang)
            assertEquals(7L, j.isi.single().porsi)
        }
    }

    @Test fun penjualanLamaDiubahDanDihapus() {
        val lama = terjual("x", Rentang(des(18)), 0 to 20)
        val j = jual(listOf(lama))
        val d = daftar()
        d.hapusMenu(d.menu.first())
        bukaMenu(d, j = j)
        aturan.onNodeWithContentDescription("Catat").performClick()
        aturan.onNode(hasScrollAction() and hasScrollToIndexAction()).performScrollToIndex(4)
        aturan.onNodeWithText("20 porsi", useUnmergedTree = true).performClick()
        aturan.onNodeWithText("Ubah jumlahnya").performClick()
        // Menunya sudah dihapus dari daftar, tetapi penjualannya masih bisa dibetulkan.
        isiJual("Kopi susu gula aren", "21")
        aturan.onNodeWithText("Simpan").performClick()
        aturan.runOnIdle { assertEquals(lama.copy(isi = lama.isi.map { it.copy(jumlah = 21) }), j.isi.single()) }
        aturan.onNode(hasScrollAction() and hasScrollToIndexAction()).performScrollToIndex(4)
        aturan.onNodeWithContentDescription("Hapus catatan Penjualan Jum 18\u00A0Des").performClick()
        aturan.runOnIdle { assertEquals(0, j.isi.size) }
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertEquals(21L, j.isi.single().porsi) }
    }

    @Test fun penjualanTersimpanDiBasisData() {
        val konteks = RuntimeEnvironment.getApplication()
        konteks.deleteDatabase("kloply.db")
        // Versi 2: sudah ada menu, belum ada penjualan.
        BasisData(konteks).use { it.writableDatabase.apply { 
            turunkan(2)
        } }
        val satu = BasisData(konteks)
        isiContoh(satu)
        val j = BukuPenjualan(satu, DrafHp(konteks), ZoneId.of("Asia/Makassar")) { saat }
        val a = j.baru(Rentang(des(17)), terjual("", Rentang(des(17)), 0 to 20, 7 to 0).isi)
        val b = j.baru(Rentang(des(12), des(18)), a.isi.take(1))
        j.simpan(a, emptyList())
        val urungkan = j.simpan(b, listOf(a))
        assertEquals(listOf(b), satu.bacaPenjualan())
        urungkan()
        DaftarMenu(satu, BukuCatatan(satu)).hapusContoh()
        j.simpanDraf(IsianJual(null, Rentang(des(18)), mapOf("m" to "3")))
        satu.close()
        BasisData(konteks).use { assertEquals(listOf(a), it.bacaPenjualan()) }
        assertEquals("3", DrafHp(konteks).baca()["menu:m"])
    }

    private fun isiContoh(b: BasisData) {
        Contoh.bahan.forEach(b::simpanBahan)
        Contoh.menu.forEach(b::simpanMenu)
    }

    @Test fun nilaiPenjualanJujur() {
        val p = terjual("x", Rentang(des(18)), 0 to 20, 7 to 3)
        assertNull(p.rupiah)
        assertEquals(400_000L, p.copy(isi = p.isi.take(1) + p.isi[1].copy(jumlah = 0)).rupiah)
        val i = IsianJual(null, Rentang(des(18)))
        i.geser("a", 1); assertEquals(1L, i.jumlah("a"))
        i.geser("a", -1); assertEquals(0L, i.jumlah("a"))
        i.geser("a", -1); assertNull(i.jumlah("a"))
        i.tulis("a", "1.500"); assertEquals(1500L, i.jumlah("a"))
        i.tulis("a", "-2"); assertTrue(i.salah("a"))
    }

    private val isianContoh get() = IsianJual(null, Rentang(des(18)), mapOf("contoh-menu-1" to "41", "contoh-menu-2" to "18", "contoh-menu-4" to "1.200"))

    @Composable
    private fun Jual(i: IsianJual = isianContoh, d: DaftarMenu = daftar(), j: BukuPenjualan = jual()) =
        LayarPenjualan(j, d, i, SnackbarHostState(), {}) { _, _ -> }

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretPenjualan() = potret("jual") { Jual() }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun potretPenjualanSempitGelap() = potret("jual-320-gelap", gelap = true) {
        Jual(j = jual(listOf(terjual("x", Rentang(des(18)), 0 to 87))))
    }

    @Test @Config(qualifiers = "w320dp-h1300dp-xhdpi", fontScale = 2f)
    fun potretPenjualanHurufBesar() = potret("jual-320-huruf-200") { Jual() }

    @Test fun potretPenjualanSeratusMenu() = potret("jual-100") { Jual(IsianJual(null, Rentang(des(18))), daftar(menu = seratus)) }

    @Test @Config(qualifiers = "w360dp-h1100dp-xhdpi")
    fun potretCatatPenjualan() = potret("catat-jual") {
        IsiTab(Tab.CATAT, catatan = catatan, jual = jual(listOf(terjual("x", Rentang(des(18)), 0 to 41, 1 to 18, 3 to 12))))
    }

    @Test @Config(qualifiers = "w320dp-h1100dp-xhdpi")
    fun potretCatatPenjualanSempit() = potret("catat-jual-320") {
        IsiTab(Tab.CATAT, catatan = catatan, jual = jual(listOf(terjual("x", Rentang(des(12), des(18)), 0 to 41))))
    }

    @Test fun potretLihatPenjualan() = potretJendela("lembar-jual") {
        LembarPenjualan(terjual("x", Rentang(des(18)), 0 to 41, 1 to 18, 3 to 12), {}, {})
    }

    @Test fun potretBentrok() {
        val j = jual(listOf(terjual("x", Rentang(des(17)), 0 to 41), terjual("y", Rentang(des(18)), 0 to 30)))
        aturan.setContent { TemaKloply(false) { Jual(IsianJual(null, Rentang(des(12), des(18)), mapOf("contoh-menu-1" to "90")), j = j) } }
        aturan.onNodeWithText("Simpan").performClick()
        aturan.waitForIdle()
        aturan.terbaca("lembar-bentrok")
        captureScreenRoboImage("build/tangkapan/lembar-bentrok.png")
    }

    // ---- Laporan dari data sendiri ----

    private fun hitunganPada(h: Int, vararg stok: Double) = Hitungan(
        "h$h", des(h), des(h).atTime(21, 30).atZone(ZoneId.of("Asia/Makassar")).toInstant(),
        stok.mapIndexed { i, n -> Contoh.bahan[i].let { IsiHitungan(it.id, it.nama, n, it.kemasan, it.isi, it.takar, it.harga?.toDouble(), des(h).atTime(21, 30).atZone(ZoneId.of("Asia/Makassar")).toInstant()) } },
    )

    private val minggu2 = Rentang(des(12), des(18))
    private val duaHitungan get() = listOf(hitunganPada(11, 4.0, 20.0, 6.0, 3.0), hitunganPada(18, 1.0, 5.0, 4.5, 2.5))

    /** Empat hitungan: tren, laporan sebelumnya, dan semua jenis keterangan. */
    private fun usahaBerjalan(): Usaha {
        val h = listOf(hitunganPada(4, 9.0, 60.0, 14.0, 5.0), hitunganPada(8, 7.0, 45.0, 11.0, 4.0), hitunganPada(12, 5.0, 28.0, 8.0, 3.0), hitunganPada(16, 2.5, 10.0, 5.5, 3.2))
        val p = listOf(5, 9, 13).map { terjual("p$it", Rentang(des(it), des(it + 3)), 0 to 90, 1 to 20) }
        return usaha(j = jual(p), r = riwayat(h))
    }

    @Test fun duaKaliHitungMenjadiLaporan() {
        var kini = Instant.parse("2026-12-11T14:00:00Z")
        val b = buku()
        val d = daftar(b)
        val r = riwayat { kini }
        val j = BukuPenjualan(JualUji(), DrafUji(), ZoneId.of("Asia/Makassar")) { kini }
        val u = usaha(b, d, j, r)
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        fun hitungSemua(jumlah: String) {
            aturan.onNodeWithText("Hitung stok").performClick()
            val n = u.hitungan.total
            u.hitungan.bahan.forEachIndexed { i, x ->
                aturan.onNodeWithContentDescription("Jumlah ${x.nama} dalam ${x.kemasan}").performTextReplacement(jumlah)
                aturan.onNodeWithText(if (i == n - 1) "Selesai" else "Lanjut").performClick()
            }
            aturan.onNodeWithText("Kirim hitungan").performClick()
        }
        hitungSemua("9")
        aturan.onNodeWithText("Ini menjadi stok awalmu.", substring = true).assertIsDisplayed()
        aturan.onNodeWithText("Selesai").performClick()
        aturan.onNodeWithContentDescription("Beranda").performClick()
        aturan.onNodeWithText("Laporan pertamamu menunggu hitungan kedua").assertIsDisplayed()
        assertNull(u.laporan)

        kini = Instant.parse("2026-12-18T14:00:00Z")
        j.simpan(j.baru(minggu2, terjual("", minggu2, 0 to 20).isi), emptyList())
        aturan.waitForIdle()
        hitungSemua("5")
        aturan.onNodeWithText("Lihat laporan").performClick()
        aturan.onNodeWithText("Bahan hilang 12–18\u00A0Des").assertIsDisplayed()
        aturan.runOnIdle {
            val l = u.laporan!!
            assertTrue(l.hilangRp > 0)
            assertTrue(l.bahan.none { it.status == Status.BESAR })
        }
    }

    @Test fun hitunganLamaDibetulkanDihapusDanDiurungkan() {
        val r = riwayat(duaHitungan)
        val u = usaha(j = jual(listOf(terjual("x", minggu2, 0 to 100))), r = r)
        val nama = Contoh.bahan[0]
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        aturan.onNodeWithContentDescription("Hitung").performClick()
        val daftarnya = aturan.onNode(hasScrollAction() and hasScrollToIndexAction())
        fun buka() {
            daftarnya.performScrollToIndex(6)
            aturan.onNodeWithText("penjualan sampai 18\u00A0Des", substring = true).performScrollTo().performClick()
        }
        buka()
        aturan.onNodeWithContentDescription("Jumlah ${nama.nama} dalam ${nama.kemasan}").performTextReplacement("2,5")
        aturan.onNodeWithText("Simpan").performClick()
        aturan.runOnIdle { assertEquals(2.5, r.terakhir!!.isi.first { it.bahanId == nama.id }.jumlah) }
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertEquals(1.0, r.terakhir!!.isi.first { it.bahanId == nama.id }.jumlah) }
        buka()
        aturan.onNodeWithText("Hapus hitungan ini").performScrollTo().performClick()
        aturan.runOnIdle { assertEquals(1, r.isi.size); assertNull(u.laporan) }
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertEquals(duaHitungan, r.isi.toList()) }
    }

    @Test fun hitunganTersimpanDiBasisDataLama() {
        val konteks = RuntimeEnvironment.getApplication()
        konteks.deleteDatabase("kloply.db")
        // Versi 3: sudah ada penjualan, belum ada hitungan.
        BasisData(konteks).use { it.writableDatabase.apply {
            turunkan(3)
        } }
        val satu = BasisData(konteks)
        isiContoh(satu)
        assertEquals(Contoh.menu, satu.bacaMenu().sortedBy { it.urutan })
        val r = BukuHitungan(satu, ZoneId.of("Asia/Makassar")) { saat }
        duaHitungan.forEach(r::taruh)
        r.taruh(duaHitungan[1].copy(isi = duaHitungan[1].isi.take(2)))
        DaftarMenu(satu, BukuCatatan(satu)) { true }.let { it.hapusMenu(it.menu.first()) }
        satu.close()
        BasisData(konteks).use {
            assertEquals(listOf(duaHitungan[0], duaHitungan[1].copy(isi = duaHitungan[1].isi.take(2))), it.bacaHitungan().sortedBy { h -> h.sampai })
            assertEquals(1, it.bacaMenu().count { m -> m.arsip })
            it.hapusHitungan("h11")
            assertEquals("h18", it.bacaHitungan().single().id)
        }
    }

    @Test @Config(qualifiers = "w360dp-h1700dp-xhdpi")
    fun potretLaporanSendiri() = potret("lapor") { IsiTab(Tab.BERANDA, usahaBerjalan()) }

    @Test @Config(qualifiers = "w320dp-h2600dp-xhdpi", fontScale = 2f)
    fun potretLaporanHurufBesar() = potret("lapor-320-huruf-200") { IsiTab(Tab.BERANDA, usahaBerjalan()) }

    @Test @Config(qualifiers = "w360dp-h1500dp-xhdpi")
    fun potretLaporanPertamaGelap() = potret("lapor-pertama-gelap", gelap = true) {
        IsiTab(Tab.BERANDA, usaha(j = jual(listOf(terjual("x", Rentang(des(12), des(16)), 0 to 60, 8 to 12))), r = riwayat(duaHitungan)))
    }

    @Test @Config(qualifiers = "w320dp-h1300dp-xhdpi")
    fun potretLaporanBelumBisa() = potret("lapor-belum-320") { IsiTab(Tab.BERANDA, usaha(r = riwayat(duaHitungan))) }

    @Test @Config(qualifiers = "w360dp-h900dp-xhdpi")
    fun potretStokAwal() = potret("lapor-stok-awal") { IsiTab(Tab.BERANDA, usaha(r = riwayat(duaHitungan.take(1)))) }

    @Test @Config(qualifiers = "w320dp-h1500dp-xhdpi", fontScale = 2f)
    fun potretStokAwalHurufBesar() = potret("lapor-stok-awal-320-huruf-200") { IsiTab(Tab.BERANDA, usaha(r = riwayat(duaHitungan.take(1)))) }

    @Test @Config(qualifiers = "w360dp-h1300dp-xhdpi")
    fun potretHitungRiwayat() = potret("hitung-riwayat") { IsiTab(Tab.HITUNG, usaha(r = riwayat(duaHitungan))) }

    @Test @Config(qualifiers = "w320dp-h1700dp-xhdpi", fontScale = 2f)
    fun potretHitungRiwayatHurufBesar() = potret("hitung-riwayat-320-huruf-200") { IsiTab(Tab.HITUNG, usaha(r = riwayat(duaHitungan))) }

    @Test @Config(qualifiers = "w360dp-h700dp-xhdpi")
    fun potretHitungTanpaBahan() = potret("hitung-tanpa-bahan-gelap", gelap = true) { IsiTab(Tab.HITUNG, usaha(d = daftar(menu = emptyList()))) }

    @Test fun potretLembarHitungan() = potretJendela("lembar-hitungan") {
        val h = duaHitungan[1]
        LembarHitungan(h, IsianHitungan.dari(h), "Jumat 18 Des, 21.30", {}, {}, {})
    }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun potretLembarHitunganHurufBesar() = potretJendela("lembar-hitungan-320-huruf-200", gelap = true) {
        val h = duaHitungan[1]
        LembarHitungan(h, IsianHitungan.dari(h), "Jumat 18 Des, 21.30", {}, {}, {})
    }

    @Test fun potretTerkirimCepat() = potret("terkirim-cepat") {
        LayarTerkirim(0, false, "Kamis, 24\u00A0Des\u00A0· 22.00\u00A0WITA", false, {}, PilihanCepatHasil(listOf("Espresso blend", "Susu UHT full cream", "Bubuk matcha", "Sirup pandan", "Gula aren cair"), false) {}) {}
    }

    @Test @Config(qualifiers = "w320dp-h1200dp-xhdpi", fontScale = 2f)
    fun potretTerkirimCepatDipilih() = potret("terkirim-cepat-320-huruf-200") {
        LayarTerkirim(0, false, "Jumat, 18\u00A0Des\u00A0· 22.00\u00A0WITA", false, {}, PilihanCepatHasil(listOf("Espresso blend", "Susu UHT full cream", "Bubuk matcha", "Sirup pandan", "Gula aren cair"), true) {}) {}
    }

    @Test fun potretTerkirimLaporan() = potret("terkirim-laporan") { LayarTerkirim(0, true, "Kamis, 31\u00A0Des\u00A0· 22.00\u00A0WITA", true, {}) {} }

    // ---- Periode laporan ----

    /** Sembilan hitungan, jadi delapan laporan. Laporan 10–11 Des sengaja paling banyak hilangnya. */
    private fun usahaBanyak(): Usaha {
        val stok = listOf(
            listOf(9.0, 60.0, 14.0, 6.0), listOf(8.2, 54.0, 12.9, 5.9), listOf(7.3, 48.5, 11.9, 5.7), listOf(6.5, 42.0, 10.8, 5.6),
            listOf(5.7, 36.5, 9.7, 5.4), listOf(4.6, 28.0, 8.6, 5.3), listOf(3.8, 22.0, 7.5, 5.1), listOf(3.0, 16.5, 6.5, 5.0), listOf(2.1, 10.0, 5.4, 4.8),
        )
        val h = stok.mapIndexed { i, s -> hitunganPada(2 + 2 * i, *s.toDoubleArray()) }
        val p = List(8) { i -> terjual("p$i", Rentang(des(3 + 2 * i), des(4 + 2 * i)), 0 to 32, 1 to 4, 4 to 4) }
        return usaha(j = jual(p), r = riwayat(h))
    }

    private fun pilihPeriode(nama: String) {
        aturan.onNodeWithContentDescription("Periode laporan", substring = true).performClick()
        aturan.onNodeWithText(nama).performScrollTo().performClick()
        aturan.waitForIdle()
    }

    @Test fun periodeLamaDipilihLaluRinciannyaDibuka() {
        val u = usahaBerjalan()
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        pilihPeriode("Laporan sebelumnya")
        aturan.onNodeWithContentDescription("Periode laporan 9–12\u00A0Des").assertExists()
        aturan.onNodeWithText("Bahan hilang 9–12\u00A0Des").assertExists()
        // Kepalanya tetap laporan terbaru.
        aturan.onNodeWithText("Bahan hilang 13–16\u00A0Des").assertIsDisplayed()
        val lama = u.laporanUntuk(Rentang(des(9), des(12)))!!
        val nama = lama.bahan.maxBy { it.hasil.hilangRp ?: 0 }.nama
        aturan.onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(6)
        aturan.onAllNodes(hasText(nama))[0].performScrollTo().performClick()
        aturan.onNodeWithText("9–12\u00A0Des").assertIsDisplayed()
        aturan.onNodeWithContentDescription("Kembali").performClick()
        aturan.onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(0)
        aturan.onNodeWithContentDescription("Periode laporan 9–12\u00A0Des").assertExists()
        pilihPeriode("Laporan terbaru")
        aturan.onNodeWithContentDescription("Periode laporan 13–16\u00A0Des").assertExists()
        aturan.onNodeWithText("Bahan hilang 9–12\u00A0Des").assertDoesNotExist()
    }

    @Test fun kalenderMemilihSatuPeriodePenuh() {
        var hasil: Rentang? = null
        val periode = usahaBerjalan().periode
        aturan.setContent { TemaKloply(false) { LembarPeriode(periode.last(), periode, {}) { hasil = it } } }
        aturan.onNodeWithText("Semua, 3 laporan").assertExists()
        aturan.onNodeWithText("4 laporan terakhir").assertDoesNotExist()
        aturan.onNodeWithText("Pilih tanggal sendiri").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("4 Desember").assertIsNotEnabled()
        aturan.onNodeWithContentDescription("6 Desember").performClick()
        aturan.onNodeWithText("5–8\u00A0Des, 1 laporan").assertExists()
        aturan.onNodeWithText("Ketuk tanggal lain untuk memperpanjang.").assertExists()
        aturan.onNodeWithContentDescription("10 Desember").performClick()
        aturan.onNodeWithText("5–12\u00A0Des, 2 laporan").assertExists()
        aturan.onNodeWithText("Tampilkan").performClick()
        assertEquals(Rentang(des(5), des(12)), hasil)
    }

    private fun potretPeriode(nama: String, gelap: Boolean = false, u: Usaha = usahaBanyak(), pilih: () -> Unit) {
        aturan.setContent { TemaKloply(gelap) { Box(Modifier.fillMaxSize().latarCahaya()) { IsiTab(Tab.BERANDA, u) } } }
        pilih()
        aturan.mainClock.advanceTimeBy(1_000)
        aturan.waitForIdle()
        aturan.terbaca("$nama")
        aturan.onAllNodes(isRoot())[0].captureRoboImage("build/tangkapan/$nama.png")
    }

    @Test @Config(qualifiers = "w360dp-h1700dp-xhdpi")
    fun potretPeriodeTerbaru() = potret("periode-terbaru") { IsiTab(Tab.BERANDA, usahaBanyak()) }

    @Test @Config(qualifiers = "w360dp-h1700dp-xhdpi")
    fun potretPeriodeLama() = potretPeriode("periode-lama") {
        aturan.onNodeWithContentDescription("Periode laporan", substring = true).performClick()
        aturan.onNodeWithText("Pilih tanggal sendiri").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("11 Desember").performClick()
        aturan.onNodeWithText("Tampilkan").performClick()
    }

    @Test @Config(qualifiers = "w360dp-h1700dp-xhdpi")
    fun potretPeriodeGabunganGelap() = potretPeriode("periode-gabungan-gelap", gelap = true) { pilihPeriode("4 laporan terakhir") }

    @Test @Config(qualifiers = "w320dp-h2800dp-xhdpi", fontScale = 2f)
    fun potretPeriodeHurufBesar() = potretPeriode("periode-320-huruf-200") { pilihPeriode("2 laporan terakhir") }

    @Test fun potretLembarPeriode() {
        val periode = usahaBanyak().periode
        potretJendela("lembar-periode") { LembarPeriode(periode[4], periode, {}) {} }
    }

    @Test fun potretLembarPeriodeKalender() {
        val periode = usahaBanyak().periode
        aturan.setContent { TemaKloply(true) { LembarPeriode(periode.last(), periode, {}) {} } }
        aturan.onNodeWithText("Pilih tanggal sendiri").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("6 Desember").performClick()
        aturan.waitForIdle()
        aturan.terbaca("lembar-periode-kalender-gelap")
        captureScreenRoboImage("build/tangkapan/lembar-periode-kalender-gelap.png")
    }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun potretLembarPeriodeHurufBesar() {
        val periode = usahaBanyak().periode
        potretJendela("lembar-periode-320-huruf-200") { LembarPeriode(periode.last(), periode, {}) {} }
    }

    // ---- Kartu WA ----

    private fun tungguKartu(isi: String) = aturan.waitUntil(20_000) {
        aturan.onAllNodes(hasContentDescription("Isi kartu: ", substring = true).and(hasContentDescription(isi, substring = true)))
            .fetchSemanticsNodes().isNotEmpty()
    }

    private fun isiKartuTampil() = aturan.onNode(hasContentDescription("Isi kartu: ", substring = true))
        .fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()

    @Test fun kartuDikirimLewatLembarBagikan() {
        val konteks = RuntimeEnvironment.getApplication()
        lupakanLetakBerkas()
        val u = usahaBanyak()
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        pilihPeriode("Laporan sebelumnya")
        // Digulir sampai habis: berhenti tepat di tombolnya bisa menaruhnya di balik bilah menu.
        aturan.onAllNodes(hasScrollToIndexAction())[0].performScrollToNode(hasText("Selisih adalah petunjuk", substring = true))
        aturan.onNodeWithText("Kirim ke WA").performClick()
        tungguKartu("Bahan hilang")
        // Kartunya mengikuti periode yang sedang dilihat, bukan laporan terbaru.
        assertTrue("15–16\u00A0Des\u00A02026" in isiKartuTampil(), isiKartuTampil())
        aturan.onNodeWithText("Versi Tim").performClick()
        tungguKartu("Yang perlu kita cek bareng")
        aturan.waitForIdle()
        assertFalse("Rp" in isiKartuTampil(), isiKartuTampil())

        aturan.onAllNodes(hasText("Kirim ke WA")).onLast().performClick()
        var dibuka: Intent? = null
        aturan.waitUntil(10_000) { shadowOf(konteks).nextStartedActivity?.also { dibuka = it } != null }
        assertEquals(Intent.ACTION_CHOOSER, dibuka!!.action)
        val kirim = dibuka!!.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        assertEquals(Intent.ACTION_SEND, kirim.action)
        assertEquals("image/jpeg", kirim.type)
        // Penerimanya dipilih pengguna: tidak ada aplikasi atau nomor yang ditentukan.
        assertNull(kirim.`package`)
        assertTrue(kirim.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertEquals("content://${konteks.packageName}.berkas/ekspor/Kloply%202026-12-16.jpg", kirim.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java).toString())
        assertEquals(1080, BitmapFactory.decodeFile(File(konteks.cacheDir, "ekspor").listFiles()!!.single().path).width)
        // Lembarnya tetap terbuka, supaya versi satunya bisa langsung dikirim.
        aturan.onNodeWithText("Versi Pemilik").assertIsDisplayed()
    }

    @Test fun laporanContohTidakBisaDikirim() {
        aturan.setContent { TemaKloply(false) { IsiTab(Tab.BERANDA) } }
        aturan.onAllNodes(hasScrollToIndexAction())[0].performScrollToNode(hasText("Selisih adalah petunjuk", substring = true))
        aturan.onNodeWithText("Kirim ke WA").assertDoesNotExist()
    }

    private fun potretKartu(nama: String, gelap: Boolean = false, tim: Boolean = false) {
        val l = usahaBanyak().laporan!!
        aturan.setContent { TemaKloply(gelap) { LembarKartu("Kedai Teduh", l, l.sendiri!!) {} } }
        tungguKartu("Bahan hilang")
        if (tim) {
            aturan.onNodeWithText("Versi Tim").performScrollTo().performClick()
            tungguKartu("Yang perlu kita cek bareng")
        }
        aturan.waitForIdle()
        aturan.terbaca("$nama")
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    @Test fun potretLembarKartu() = potretKartu("lembar-kartu")

    @Test fun potretLembarKartuTimGelap() = potretKartu("lembar-kartu-tim-gelap", gelap = true, tim = true)

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun potretLembarKartuHurufBesar() = potretKartu("lembar-kartu-320-huruf-200", tim = true)

    // ---- Bahan yang dihitung ----

    /** Seratus bahan di satu resep. */
    private fun usahaSeratusBahan(): Usaha {
        val b = buku()
        val bahan = List(100) { i -> Contoh.bahan[1].copy(id = "b$i", nama = "Bahan nomor ${i + 1}", contoh = false) }
        val menu = Contoh.menu[0].copy(resep = bahan.map { IsiResep(it.id, 1.0) }, contoh = false)
        return usaha(b, DaftarMenu(MenuUji(bahan, listOf(menu)), b))
    }

    private fun bukaHitung(u: Usaha) {
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        aturan.onNodeWithContentDescription("Hitung").performClick()
    }

    private fun bukaTambahBahan() {
        aturan.onNode(hasScrollAction() and hasScrollToIndexAction()).performScrollToNode(hasText("Tambah bahan"))
        // Digulir secukupnya bisa berhenti di belakang menu bawah, jadi tidak lewat sentuhan di letaknya.
        aturan.onNodeWithText("Tambah bahan").performSemanticsAction(SemanticsActions.OnClick)
    }

    @Test fun bahanBaruIkutDihitungLaluDiurungkan() {
        val u = usaha()
        bukaHitung(u)
        bukaTambahBahan()
        aturan.onNodeWithContentDescription("Nama bahan").performTextReplacement("susu uht full cream")
        aturan.onNodeWithText("Bahan itu sudah ada di daftar").assertIsDisplayed()
        aturan.onNodeWithContentDescription("Nama bahan").performTextReplacement("Tisu")
        aturan.onNodeWithText("pak").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("Isi satu pak").performTextReplacement("250")
        aturan.onNodeWithText("Pilih satuan isinya dulu").assertIsDisplayed()
        aturan.onNodeWithText("lembar").performScrollTo().performClick()
        // Tertutup sebelum disimpan: isinya bisa dibuka lagi.
        aturan.onNodeWithContentDescription("Tutup").performClick()
        aturan.onNodeWithText("Buka lagi").performClick()
        aturan.onNodeWithText("Tambah").performClick()
        aturan.runOnIdle {
            assertEquals(listOf<Any?>("lembar", "pak", 250.0, true), u.daftar.cariBahan("Tisu")!!.let { listOf(it.takar, it.kemasan, it.isi, it.dihitung) })
            assertEquals("Tisu", u.hitungan.bahan.last().nama)
        }
        aturan.onNodeWithText("Tisu ikut dihitung").assertIsDisplayed()
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertNull(u.daftar.cariBahan("Tisu")) }
    }

    @Test fun bahanTidakDihitungLagiLaluDikembalikan() {
        val u = usaha()
        val susu = "Susu UHT full cream"
        fun dihitung() = u.hitungan.bahan.any { it.nama == susu }
        bukaHitung(u)
        val hapus = "Jangan hitung $susu lagi"
        fun buang() {
            aturan.onNode(hasScrollAction() and hasScrollToIndexAction()).performScrollToIndex(3)
            aturan.onNodeWithContentDescription(hapus).performScrollTo().performClick()
        }
        buang()
        aturan.runOnIdle { assertTrue(!dihitung()) }
        aturan.onNodeWithText("$susu tidak dihitung lagi").assertIsDisplayed()
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertTrue(dihitung()) }
        buang()
        // Resepnya tidak berubah, dan bahannya bisa dipilih lagi dari daftar yang pernah dipakai.
        aturan.runOnIdle { assertEquals(Contoh.menu.map { it.resep }, u.daftar.menu.map { it.resep }) }
        bukaTambahBahan()
        aturan.onNodeWithText(susu).performScrollTo().performClick()
        aturan.runOnIdle { assertTrue(dihitung()); assertNull(u.daftar.cariBahan(susu)!!.dihitung) }
    }

    @Test fun seratusBahanBisaDicari() {
        bukaHitung(usahaSeratusBahan())
        aturan.onNode(hasScrollAction() and hasScrollToIndexAction()).performScrollToIndex(3)
        aturan.onNodeWithContentDescription("Cari bahan").performTextReplacement("nomor 87")
        aturan.onNodeWithText("Bahan nomor 87").assertExists()
        aturan.onNodeWithText("Bahan nomor 1").assertDoesNotExist()
        aturan.onNodeWithContentDescription("Cari bahan").performTextReplacement("tidak ada")
        aturan.onNodeWithText("Tidak ada nama itu di daftar").assertExists()
        aturan.onNodeWithContentDescription("Cari bahan").performTextReplacement("")
        aturan.onNodeWithText("Bahan nomor 20").assertExists()
        aturan.onNodeWithText("Bahan nomor 21").assertDoesNotExist()
        aturan.onNode(hasScrollAction() and hasScrollToIndexAction()).performScrollToNode(hasText("Tambah bahan"))
        aturan.onNodeWithText("Lihat 20 lagi").performScrollTo().performClick()
        aturan.onNodeWithText("Bahan nomor 40").assertExists()

        // Yang dicari tetapi tidak ada langsung menjadi nama bahan barunya.
        aturan.onNode(hasScrollAction() and hasScrollToIndexAction()).performScrollToIndex(3)
        aturan.onNodeWithContentDescription("Cari bahan").performTextReplacement("Kayu manis")
        aturan.onNodeWithText("Tambah bahan").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("Nama bahan").assertTextEquals("Kayu manis")
    }

    @Test fun pilihBahanSaatMenghitungBisaDicari() {
        var tuju = -1
        val u = usahaSeratusBahan()
        aturan.setContent { TemaKloply(false) { LayarIsiHitung(u.hitungan, 0, false, SnackbarHostState(), { tuju = it }, {}, {}) } }
        aturan.onNodeWithText("1 dari 100").performClick()
        aturan.onNodeWithContentDescription("Cari bahan").performTextReplacement("nomor 87")
        aturan.onNodeWithText("Bahan nomor 87").performClick()
        aturan.runOnIdle { assertEquals(86, tuju) }
    }

    @Test fun tombolTambahDitahanMakinCepat() {
        val u = usaha()
        val b = u.hitungan.bahan.first()
        aturan.setContent { TemaKloply(false) { LayarIsiHitung(u.hitungan, 0, false, SnackbarHostState(), {}, {}, {}) } }
        // Pil "1 utuh" memakai nama yang sama; yang pertama tombol bulatnya.
        val tambah = aturan.onAllNodes(hasContentDescription("Tambah satu"))[0]
        repeat(5) { tambah.performClick() }
        aturan.runOnIdle { assertEquals(5.0, u.hitungan[b]) }
        aturan.onNodeWithText("Tahan tombolnya supaya lebih cepat").assertExists()
        tambah.performTouchInput { down(center) }
        aturan.mainClock.advanceTimeBy(3_000)
        aturan.runOnIdle { assertTrue(u.hitungan[b]!! > 18) }
        val ditahan = u.hitungan[b]!!
        tambah.performTouchInput { up() }
        aturan.mainClock.advanceTimeBy(1_000)
        // Mengangkat jari tidak menambah satu lagi, dan ketukan berikutnya normal.
        aturan.runOnIdle { assertEquals(ditahan, u.hitungan[b]) }
        tambah.performClick()
        aturan.runOnIdle { assertEquals(ditahan + 1, u.hitungan[b]) }

        // − berhenti sendiri di 0, bukan di bawahnya.
        val kurang = aturan.onNodeWithContentDescription("Kurangi satu")
        kurang.performTouchInput { down(center) }
        aturan.mainClock.advanceTimeBy(10_000)
        aturan.runOnIdle { assertEquals(0.0, u.hitungan[b]) }
        kurang.performTouchInput { up() }
        tambah.performClick()
        aturan.runOnIdle { assertEquals(1.0, u.hitungan[b]) }
    }

    @Test @Config(qualifiers = "w360dp-h1300dp-xhdpi")
    fun potretHitungSeratusBahan() = potret("hitung-100") { IsiTab(Tab.HITUNG, usahaSeratusBahan()) }

    @Test fun potretTambahBahanHitung() = potretJendela("lembar-bahan-hitung") {
        LembarBahanHitung(IsianBahanHitung("Tisu", "pak", "250", "lembar"), listOf("Es krim vanila", "Sirup pandan"), false, {}, {}, {})
    }

    @Test fun potretTambahBahanHitungKosongGelap() = potretJendela("lembar-bahan-hitung-gelap", gelap = true) {
        LembarBahanHitung(IsianBahanHitung(), listOf("Es krim vanila", "Sirup pandan"), false, {}, {}, {})
    }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun potretTambahBahanHitungHurufBesar() = potretJendela("lembar-bahan-hitung-320-huruf-200") {
        LembarBahanHitung(IsianBahanHitung("Telur", "kg"), emptyList(), false, {}, {}, {})
    }

    // ---- Rincian satu bahan ----

    private val catatanMinggu get() = listOf(
        Catatan("b1", des(13).atTime(9, 0).atZone(ZoneId.of("Asia/Makassar")).toInstant(), JenisCatatan.BELANJA, "Susu UHT full cream", 12.0, "kotak", 222_000),
        Catatan("b2", des(13).atTime(9, 5).atZone(ZoneId.of("Asia/Makassar")).toInstant(), JenisCatatan.BELANJA, "Susu UHT full cream", 12.0, "kotak", 222_000),
        Catatan("t1", des(14).atTime(20, 0).atZone(ZoneId.of("Asia/Makassar")).toInstant(), JenisCatatan.BASI, "Susu UHT full cream", 1.0, "kotak", 18_500),
        Catatan("m1", des(15).atTime(13, 0).atZone(ZoneId.of("Asia/Makassar")).toInstant(), JenisCatatan.MAKAN, "Cafe latte", 3.0, "porsi", 26_000),
    )

    /** Susu: 20 + 24 − 5 = 39 liter; seharusnya 100 × 150 ml + 40 × 200 ml = 23 liter. */
    private fun usahaRincian(b: BukuCatatan = buku(catatanMinggu)) =
        usaha(b, j = jual(listOf(terjual("x", minggu2, 0 to 100, 1 to 40))), r = riwayat(duaHitungan))

    private val aksiUji = AksiRincian({}, {}, {}, {}, {})

    @Composable
    private fun Rincian(nama: String, u: Usaha = usahaRincian()) =
        LayarRincian(nama, u.laporan ?: Contoh.laporan, u.buku, u.daftar, u.riwayat.zona, remember { SnackbarHostState() }, aksiUji, u.tambahan)

    @Test fun rincianDibukaLaluCatatanDibetulkan() {
        val b = buku(catatanMinggu)
        val u = usahaRincian(b)
        fun susu() = u.laporan!!.bahan.first { it.nama == "Susu UHT full cream" }.hasil
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        val awal = susu().belumJelas
        aturan.onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(4)
        aturan.onNodeWithText("Susu UHT full cream").performScrollTo().performClick()
        aturan.onNodeWithText("Belanja tercatat dua kali").performScrollTo().assertIsDisplayed()

        // Belanja yang dobel dihapus dari sini, dan angkanya langsung ikut berubah.
        aturan.onNodeWithText("Min 13\u00A0Des, 09.05", substring = true).performScrollTo().performClick()
        aturan.onNodeWithText("Hapus catatan ini").performScrollTo().performClick()
        aturan.runOnIdle { assertEquals(awal - 12.0, susu().belumJelas, 1e-6) }
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.runOnIdle { assertEquals(awal, susu().belumJelas, 1e-6) }

        // Gestur atau tombol kembali: ke Beranda lagi.
        aturan.onNodeWithContentDescription("Kembali").performClick()
        aturan.onNodeWithContentDescription("Beranda").assertIsSelected()
    }

    @Test fun terbuangYangTerlupaMasukLaporanYangSama() {
        val b = buku()
        val u = usahaRincian(b)
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        aturan.onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(4)
        aturan.onNodeWithText("Espresso blend").performScrollTo().performClick()
        val lama = u.laporan!!.bahan.first { it.nama == "Espresso blend" }.hasil
        assertEquals(0L, lama.sudahJelasRp)
        aturan.onNodeWithText("Tumpah").performScrollTo().performClick()
        aturan.onNodeWithText("Tumpah. Masuk ke laporan 12–18\u00A0Des").assertIsDisplayed()
        // Kurang dari selisihnya (0,48 kg): totalnya tetap, hanya pindah menjadi sudah jelas sebabnya.
        aturan.onNodeWithContentDescription("Jumlah").performTextReplacement("0,2")
        aturan.onNodeWithText("Simpan").performClick()
        aturan.runOnIdle {
            val baru = u.laporan!!.bahan.first { it.nama == "Espresso blend" }.hasil
            assertTrue(baru.sudahJelasRp!! > 0)
            assertEquals(lama.hilangRp, baru.hilangRp)
            assertEquals(duaHitungan[1].saat, b.isi.single().saat)
        }

        // Resep yang dibuka dari rincian kembali ke rincian.
        aturan.onNodeWithText("Buka resep Kopi susu gula aren").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("Kembali").performClick()
        aturan.onNodeWithText("Kemungkinan sebabnya").performScrollTo().assertIsDisplayed()
    }

    @Test fun rincianContohHanyaDibaca() {
        aturan.setContent { TemaKloply(false) { AlurUtama(usaha()) } }
        aturan.onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(1)
        aturan.onNodeWithText("Lihat contoh laporan").performScrollTo().performClick()
        // Kartunya bisa berhenti di balik bilah tab, jadi aksinya dipanggil langsung.
        aturan.onNodeWithText("Susu UHT full cream").performSemanticsAction(SemanticsActions.OnClick)
        aturan.onNodeWithText("Data contoh, bukan data usahamu.", substring = true).assertIsDisplayed()
        aturan.onNodeWithText("Buka resep", substring = true).assertDoesNotExist()
        aturan.onNodeWithText("Lihat cara menghitungnya").performScrollTo().performClick()
        aturan.onNodeWithText("Cara menghitungnya").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w360dp-h1700dp-xhdpi")
    fun ujiTakarMembandingkanTanpaMengubahResepSendiri() {
        val u = usahaRincian()
        val susu = u.daftar.cariBahan("Susu UHT full cream")!!
        fun resep() = u.daftar.menu(u.tambahan.uji(susu.id).single().menuId)!!.resep.single { it.bahanId == susu.id }.jumlah
        aturan.setContent { TemaKloply(false) { Rincian("Susu UHT full cream", u) } }
        aturan.onAllNodesWithText("Mulai Uji takar").onLast().performScrollTo().performClick()
        aturan.onNodeWithText("Simpan").performClick()
        aturan.onNodeWithText("Isi hasil timbang minimal 3 porsi").assertIsDisplayed()
        listOf("170", "1700", "165").forEachIndexed { i, n -> aturan.onNodeWithContentDescription("Porsi ${i + 1}, dalam ml").performScrollTo().performTextReplacement(n) }
        aturan.onNodeWithText("Porsi 2 jauh berbeda dari yang lain. Sudah benar 1.700\u00A0ml?").assertExists()
        aturan.onNodeWithContentDescription("Porsi 2, dalam ml").performScrollTo().performTextReplacement("169")
        aturan.onNodeWithText("Rata-rata 168\u00A0ml. Di resep tertulis 150\u00A0ml.").assertIsDisplayed()
        aturan.onNodeWithText("Simpan").performClick()
        aturan.waitForIdle()
        val h = u.tambahan.uji(susu.id).single()
        assertEquals(listOf(170.0, 169.0, 165.0), h.isi)
        assertEquals(150.0, h.resep)
        assertEquals(150.0, resep())
        // Resepnya baru berubah saat diminta, dan bisa diurungkan.
        aturan.onNodeWithText("Pakai 168\u00A0ml di resep").performScrollTo().performClick()
        assertEquals(168.0, resep())
        aturan.waitForIdle()
        aturan.onNodeWithText("Sama dengan resep").assertExists()
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.waitForIdle()
        assertEquals(150.0, resep())
    }

    private fun usahaTeruji() = usahaRincian().apply {
        val susu = daftar.cariBahan("Susu UHT full cream")!!
        daftar.menu.filter { m -> m.resep.any { it.bahanId == susu.id } }.take(2).forEachIndexed { i, m ->
            tambahan.simpan(UjiTakar("u$i", tambahan.sekarang(), m.id, m.nama, susu.id, susu.nama, "ml", 150.0, if (i == 0) listOf(150.0, 151.0, 149.0) else listOf(210.0, 215.0, 208.0)))
        }
    }

    @Test @Config(qualifiers = "w360dp-h2100dp-xhdpi")
    fun potretRincianTeruji() = potret("rincian-teruji") { Rincian("Susu UHT full cream", usahaTeruji()) }

    @Test @Config(qualifiers = "w360dp-h1700dp-xhdpi")
    fun catatanTimDanJejakPerubahan() {
        val b = buku(catatanMinggu)
        val u = usahaRincian(b)
        val susu = u.daftar.cariBahan("Susu UHT full cream")!!
        aturan.setContent { TemaKloply(false) { Rincian("Susu UHT full cream", u) } }
        aturan.onNodeWithText("Tambah catatan").performScrollTo().performClick()
        aturan.onNodeWithText("Simpan").performClick()
        aturan.onNodeWithText("Tulis catatan atau tambah foto dulu").assertIsDisplayed()
        aturan.onNodeWithContentDescription("Catatan").performTextReplacement("Kotak baru dibuka kalau yang lama habis")
        aturan.onNodeWithText("Simpan").performClick()
        aturan.waitForIdle()
        assertEquals("Kotak baru dibuka kalau yang lama habis", u.tambahan.tim(susu.id).single().isi)
        aturan.onNodeWithText("Kotak baru dibuka kalau yang lama habis").assertExists()

        // Catatan yang dihapus meninggalkan jejak; bila diurungkan, jejaknya ikut hilang.
        aturan.onNodeWithText("Pernah diubah").assertDoesNotExist()
        aturan.onNodeWithText("Min 13\u00A0Des, 09.05", substring = true).performScrollTo().performClick()
        aturan.onNodeWithText("Hapus catatan ini").performScrollTo().performClick()
        aturan.waitForIdle()
        aturan.onNodeWithText("Belanja dihapus: 12\u00A0kotak, Rp222.000", substring = true).assertExists()
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.waitForIdle()
        aturan.onNodeWithText("Pernah diubah").assertDoesNotExist()
        assertTrue(u.tambahan.perubahan.isEmpty())
    }

    @Test fun jejakHanyaMencatatYangBerubah() {
        val t = BukuTambahan()
        val zona = ZoneId.of("Asia/Makassar")
        val c = catatanMinggu.first()
        t.diubah(c, c, zona)
        assertTrue(t.perubahan.isEmpty())
        val lepas = t.diubah(c, c.copy(jumlah = 10.0, nilaiRp = 185_000), zona)
        assertEquals(12.0 to 10.0, t.perubahan.single().let { it.lama.jumlah to it.baru!!.jumlah })
        lepas()
        assertTrue(t.perubahan.isEmpty())
        val h = duaHitungan.last()
        val susu = h.isi.first()
        t.diubah(h, h.copy(isi = h.isi.map { if (it.bahanId == susu.bahanId) it.copy(jumlah = it.jumlah + 1) else it }))
        assertEquals(listOf(susu.nama), t.perubahan.map { it.nama })
    }

    private fun usahaBercatatan() = usahaRincian().apply {
        val susu = daftar.cariBahan("Susu UHT full cream")!!
        tambahan.simpan(CatatanTim("c1", saat, susu.id, "Kotak baru dibuka kalau yang lama habis. Yang sudah dibuka lebih dari 3 hari jangan dipakai."))
        tambahan.simpan(CatatanTim("c2", saat.minusSeconds(90_000), susu.id, "Takar pakai gelas ukur, bukan perkiraan."))
        val b = buku.isi.first { it.id == "b1" }
        tambahan.diubah(b.copy(jumlah = 10.0, nilaiRp = 185_000), b, riwayat.zona)
        tambahan.diubah(b.copy(id = "b9"), null, riwayat.zona)
    }

    @Composable
    private fun RincianMelonjak() {
        val u = remember { usahaBercatatan() }
        val l = u.laporan!!.let { l -> l.copy(bahan = l.bahan.map { if (it.nama == "Susu UHT full cream") it.copy(terbuangBiasa = 6_000) else it }) }
        LayarRincian("Susu UHT full cream", l, u.buku, u.daftar, u.riwayat.zona, remember { SnackbarHostState() }, aksiUji, u.tambahan)
    }

    @Test @Config(qualifiers = "w360dp-h2600dp-xhdpi")
    fun potretRincianBercatatan() = potret("rincian-catatan-tim") { RincianMelonjak() }

    @Test @Config(qualifiers = "w320dp-h5200dp-xhdpi", fontScale = 2f)
    fun potretRincianBercatatanHurufBesar() = potret("rincian-catatan-tim-320-huruf-200", gelap = true) { RincianMelonjak() }

    @Test fun potretLembarTim() = potretJendela("lembar-tim") { LembarTim(IsianTim("c", "Takar pakai gelas ukur, bukan perkiraan."), "Susu UHT full cream", {}, {}, {}) {} }

    @Test @Config(qualifiers = "w320dp-h1300dp-xhdpi", fontScale = 2f)
    fun potretLembarTimHurufBesar() = potretJendela("lembar-tim-320-huruf-200", gelap = true) { LembarTim(IsianTim(null), "Susu UHT full cream", {}, {}, null) {} }

    @Test fun potretRiwayatPerubahan() = potretJendela("lembar-perubahan") { val u = remember { usahaBercatatan() }; LembarPerubahan(u.tambahan.perubahan, u.riwayat.zona) {} }

    private fun isianUji(d: DaftarMenu) = d.cariBahan("Susu UHT full cream")!!.let { b ->
        b to IsianUji(b.id, menuUntukUji(d, b.id, emptyList()).first().id, listOf("170", "1700", "165"))
    }

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretUji() = usahaRincian().daftar.let { d ->
        val (b, i) = isianUji(d)
        potretJendela("lembar-uji") { LembarUji(i, b, menuUntukUji(d, b.id, emptyList()), {}) { _, _ -> } }
    }

    @Test @Config(qualifiers = "w320dp-h1600dp-xhdpi", fontScale = 2f)
    fun potretUjiHurufBesarGelap() = usahaRincian().daftar.let { d ->
        val (b, i) = isianUji(d)
        potretJendela("lembar-uji-320-huruf-200", gelap = true) { LembarUji(i, b, menuUntukUji(d, b.id, emptyList()), {}) { _, _ -> } }
    }

    @Test @Config(qualifiers = "w360dp-h1700dp-xhdpi")
    fun potretRincian() = potret("rincian") { Rincian("Susu UHT full cream") }

    @Test @Config(qualifiers = "w320dp-h1500dp-xhdpi")
    fun potretRincianSempitGelap() = potret("rincian-320-gelap", gelap = true) { Rincian("Espresso blend") }

    @Test @Config(qualifiers = "w320dp-h3200dp-xhdpi", fontScale = 2f)
    fun potretRincianHurufBesar() = potret("rincian-320-huruf-200") { Rincian("Susu UHT full cream") }

    @Test @Config(qualifiers = "w360dp-h1200dp-xhdpi")
    fun potretRincianKurang() = potret("rincian-kurang") {
        Rincian("Gula aren cair", usaha(j = jual(listOf(terjual("x", minggu2, 0 to 90))), r = riwayat(duaHitungan)))
    }

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretRincianBelumBisa() = potret("rincian-belum") { Rincian("Sirup pandan") }

    @Test @Config(qualifiers = "w360dp-h1100dp-xhdpi")
    fun potretRincianContoh() = potret("rincian-contoh") { Rincian("Susu UHT full cream", usaha()) }

    @Test @Config(qualifiers = "w360dp-h1400dp-xhdpi")
    fun potretCara() {
        val l = usahaRincian().laporan!!
        potretJendela("lembar-cara") { LembarCara(l.bahan.first { it.nama == "Susu UHT full cream" }, l.rentang, ZoneId.of("Asia/Makassar")) {} }
    }

    @Test @Config(qualifiers = "w320dp-h1900dp-xhdpi", fontScale = 2f)
    fun potretCaraHurufBesar() {
        val l = usahaRincian().laporan!!
        potretJendela("lembar-cara-320-huruf-200", gelap = true) { LembarCara(l.bahan.first { it.nama == "Susu UHT full cream" }, l.rentang, ZoneId.of("Asia/Makassar")) {} }
    }

    // ---- Rapor Menu ----

    private val milikku get() = Contoh.menu.map { it.copy(contoh = false) }
    private val duaMinggu = Rentang(des(5), des(18))
    private val larisKopi = arrayOf(0 to 620L, 1 to 290L, 2 to 210L, 3 to 180L, 4 to 70L, 5 to 90L, 6 to 40L)

    private fun usahaRapor(vararg isi: Penjualan = arrayOf(terjual("x", duaMinggu, *larisKopi)), menu: List<Menu> = milikku): Usaha {
        val b = buku()
        return usaha(b, daftar(b, menu), jual(isi.toList()))
    }

    @Composable
    private fun Rapor(u: Usaha = usahaRapor(), kelompok: Kelompok = Kelompok.KOPI) =
        LayarRapor(u.daftar, u.jual, kelompok, {}, AksiRapor({}, {}, {}), u.tambahan)

    private fun bukaRapor(u: Usaha) {
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        aturan.onNodeWithContentDescription("Menu").performClick()
        aturan.onNodeWithText("Buka Rapor Menu").performScrollTo().performClick()
        aturan.onNodeWithText("Rapor Menu").assertIsDisplayed()
    }

    private fun gulirKe(teks: String) =
        aturan.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(teks, substring = true)).let { aturan.onNodeWithText(teks, substring = true) }

    @Test fun raporDibukaLaluHargaDisimulasikan() {
        bukaRapor(usahaRapor())
        aturan.onNodeWithText("14 hari jualan", useUnmergedTree = true).assertExists()
        // Gelembung membuka menu yang sama dengan barisnya.
        aturan.onNodeWithContentDescription("Cafe latte, Andalan, 290 terjual").performClick()
        // Latte: untung 16.120. Naik Rp1.000: 290 × 16.120 ÷ 17.120 = 273,06, dibulatkan ke atas.
        aturan.onNodeWithText("274 porsi").assertExists()
        aturan.onNodeWithContentDescription("Atau ketik harga jual barunya").performScrollTo().performTextReplacement("24000")
        aturan.onNodeWithText("−Rp1.000").assertExists()
        aturan.onNodeWithText("310 porsi").assertExists()
        // Harga di bawah modal: disebut rugi, tanpa batas aman.
        aturan.onNodeWithContentDescription("Atau ketik harga jual barunya").performTextReplacement("5000")
        aturan.onNodeWithText("Setiap porsi masih rugi", substring = true).assertExists()
        aturan.onNodeWithText("Minimal terjual supaya untung tetap").assertDoesNotExist()
        aturan.onNodeWithText("Tutup").performClick()
        aturan.onNodeWithContentDescription("Kembali").performClick()
        aturan.onNodeWithContentDescription("Menu").assertIsSelected()
    }

    @Test fun promoDanPesanAntarMengubahHargaBersih() {
        val u = usahaRapor()
        val polos = susunRapor(Kelompok.KOPI, duaMinggu, u.jual.isi, u.daftar).hasil.menu.first { it.menu.nama == "Cafe latte" }.menu
        val promo = Promo("p", saat, polos.id, duaMinggu, 145.0, polos.harga - 4_000)
        fun latte(antar: PesanAntar?, l: List<Promo>) = susunRapor(Kelompok.KOPI, duaMinggu, u.jual.isi, u.daftar, antar, l).hasil.menu.first { it.menu.id == polos.id }.menu
        // Separuh porsinya promo Rp4.000 lebih murah: rata-ratanya turun Rp2.000.
        assertEquals(polos.harga - 2_000, latte(null, listOf(promo)).harga)
        // Separuh pesanan lewat aplikasi yang memotong 20%: yang diterima 90%.
        assertEquals((polos.harga * 0.9).roundToLong(), latte(PesanAntar(0.5, 0.2), emptyList()).harga)
        assertEquals(polos.modal, latte(PesanAntar(0.5, 0.2), listOf(promo)).modal)

        bukaRapor(u)
        aturan.onNodeWithContentDescription("Cafe latte, Andalan, 290 terjual").performClick()
        aturan.onNodeWithText("Catat promo").performScrollTo().performClick()
        aturan.waitForIdle()
        aturan.onNodeWithContentDescription("Berapa porsi terjual dengan harga promo?").performTextReplacement("400")
        aturan.onNodeWithText("Simpan").performClick()
        aturan.onNodeWithText("Yang terjual hanya 290 porsi").assertIsDisplayed()
        aturan.onNodeWithContentDescription("Berapa porsi terjual dengan harga promo?").performTextReplacement("145")
        aturan.onNodeWithContentDescription("Harga promo per porsi").performTextReplacement("${polos.harga - 4_000}")
        aturan.onNodeWithText("Simpan").performClick()
        aturan.waitForIdle()
        assertEquals(145.0, u.tambahan.promo.single().porsi)
        aturan.onNodeWithText("Promo tersimpan").assertIsDisplayed()

        gulirKe("Aplikasi pesan antar").performClick()
        aturan.onNodeWithText("Simpan").performClick()
        aturan.onNodeWithText("Isi berapa pesanan yang lewat aplikasi").assertIsDisplayed()
        aturan.onNodeWithContentDescription("Dari 100 pesanan, berapa yang lewat aplikasi?").performTextReplacement("50")
        aturan.onNodeWithContentDescription("Potongan aplikasi, dalam persen").performTextReplacement("20")
        aturan.onNodeWithText("rata-rata yang kamu terima Rp9.000", substring = true).assertIsDisplayed()
        aturan.onNodeWithText("Simpan").performClick()
        aturan.waitForIdle()
        assertEquals(PesanAntar(0.5, 0.2), u.tambahan.antar)
        gulirKe("50% pesanan, dipotong 20%").assertExists()
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.waitForIdle()
        assertNull(u.tambahan.antar)
    }

    @Test fun potretAntar() = potretJendela("lembar-antar") { LembarAntar(IsianAntar("40", "20", "15"), {}, {}) {} }

    @Test @Config(qualifiers = "w320dp-h1500dp-xhdpi", fontScale = 2f)
    fun potretAntarHurufBesar() = potretJendela("lembar-antar-320-huruf-200", gelap = true) { LembarAntar(IsianAntar(), {}, null) {} }

    @Test fun potretPromo() = potretJendela("lembar-promo") { LembarPromo(IsianPromo("m", "p", "100", "15.000"), "Kopi susu gula aren", "7–20 Des", 620.0, 18_000, {}, {}) { _, _ -> } }

    @Test @Config(qualifiers = "w320dp-h1300dp-xhdpi", fontScale = 2f)
    fun potretPromoHurufBesar() = potretJendela("lembar-promo-320-huruf-200", gelap = true) { LembarPromo(IsianPromo("m", null, "700", ""), "Kopi susu gula aren", "7–20 Des", 620.0, 18_000, {}, null) { _, _ -> } }

    @Test @Config(qualifiers = "w360dp-h1100dp-xhdpi")
    fun potretSimulasiBersih() {
        val u = usahaRapor()
        val r = susunRapor(Kelompok.KOPI, duaMinggu, u.jual.isi, u.daftar, PesanAntar(0.4, 0.2, 0.1))
        val n = r.hasil.menu.first { it.menu.nama == "Kopi susu gula aren" }
        potretJendela("lembar-simulasi-bersih") { LembarSimulasi(n, r, r.hargaTercatat.getValue(n.menu.id), onPromo = {}) {} }
    }

    @Test fun potretPindahKelompok() = potretJendela("lembar-menu-pindah") { LembarNamaMenu(IsianMenu("m", true, "Matcha latte", Kelompok.NON_KOPI, "22.000"), false, {}, {}, Kelompok.KOPI) }

    @Test fun raporMengikutiKelompokDanMembukaYangKurang() {
        val u = usahaRapor(terjual("x", duaMinggu, *larisKopi, 7 to 30L))
        bukaRapor(u)
        aturan.onNodeWithText("Non-kopi").performClick()
        aturan.onNodeWithText("Lengkapi 1 menu dulu").assertIsDisplayed()
        aturan.onNodeWithText("Cokelat susu").performClick()
        // Lembar menunya langsung terbuka di tab Menu, di kelompok yang sama.
        aturan.onNodeWithContentDescription("Harga jual, tanpa pajak").assertExists()
        aturan.onNodeWithContentDescription("Tutup").performClick()
        aturan.onNodeWithText("Non-kopi").assertIsSelected()
    }

    @Test fun raporTanpaPenjualanMengajakMencatat() {
        val u = usahaRapor(menu = Contoh.menu, isi = emptyArray())
        bukaRapor(u)
        aturan.onNodeWithText("Belum ada penjualan").assertIsDisplayed()
        aturan.onNodeWithText("Catat penjualan").performClick()
        aturan.onNodeWithText("Berapa yang terjual?").assertIsDisplayed()
        aturan.onNodeWithContentDescription("Kembali").performClick()
        aturan.onNodeWithText("Belum ada penjualan").assertIsDisplayed()
    }

    @Test fun rentangRaporBisaDiganti() {
        val awal = terjual("a", Rentang(des(5).minusDays(14), des(4)), *larisKopi)
        aturan.setContent { TemaKloply(false) { Rapor(usahaRapor(awal, terjual("b", duaMinggu, *larisKopi))) } }
        aturan.onNodeWithContentDescription("Rentang berikutnya").assertIsNotEnabled()
        aturan.onNodeWithContentDescription("Rentang sebelumnya").performClick()
        aturan.onNodeWithContentDescription("Rentang waktu 21\u00A0Nov–4\u00A0Des, 14 hari jualan").performClick()
        aturan.onNodeWithText("7 hari jualan terakhir").performClick()
        aturan.onNodeWithText("Baru 7 hari jualan").assertIsDisplayed()

        // Kalender: awal dulu, lalu akhir. Tombolnya baru berlaku setelah keduanya dipilih.
        aturan.onNodeWithContentDescription("Rentang waktu", substring = true).performClick()
        aturan.onNodeWithText("Pilih tanggal sendiri").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("19 Desember").assertIsNotEnabled()
        aturan.onNodeWithContentDescription("2 Desember").performClick()
        aturan.onNodeWithText("Tampilkan").performClick()
        aturan.onNodeWithText("Sekarang ketuk tanggal akhirnya.").assertExists()
        aturan.onNodeWithContentDescription("17 Desember").performClick()
        aturan.onNodeWithText("Tampilkan").performClick()
        aturan.onNodeWithContentDescription("Rentang waktu 2–17\u00A0Des, 16 hari jualan").assertExists()
        // Sebagian total 14 harinya terpotong rentang, jadi ditulis sebagai perkiraan.
        gulirKe("dibagi rata per hari (perkiraan)").assertExists()
    }

    /** Kolomnya baru muncul di atas 20 menu yang resep dan harganya lengkap, jadi tidak terjangkau uji emulator. */
    @Test @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun cariDiRaporNaikSaatPapanKetikTerbuka() {
        val racikan = (1..22).map { milikku[0].copy(id = "racikan$it", nama = "Kopi racikan $it") }
        val laku = terjual("x", duaMinggu, *larisKopi).let { p -> p.copy(isi = p.isi + racikan.map { Terjual(it.id, it.nama, 50, it.hargaJual) }) }
        val u = usahaRapor(laku, menu = milikku + racikan)
        lateinit var layar: View
        aturan.setContent {
            layar = LocalView.current
            TemaKloply(false) { Rapor(u) }
        }
        val gulir = aturan.onNode(hasScrollToIndexAction()).performScrollToNode(hasContentDescription("Cari menu"))
        // Diturunkan ke dekat tepi bawah, tempat papan ketiknya nanti muncul.
        gulir.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, -800f) }
        aturan.waitForIdle()
        val isian = aturan.onNodeWithContentDescription("Cari menu").performClick()
        val sisa = 640.dp - 260.dp
        assertTrue(isian.getUnclippedBoundsInRoot().bottom > sisa, "tempatnya sudah aman sebelum papan ketiknya terbuka, jadi tidak menguji apa-apa")
        aturan.runOnUiThread {
            val jenis = WindowInsetsCompat.Type.ime()
            val papan = WindowInsetsCompat.Builder().setInsets(jenis, Insets.of(0, 0, 0, 520)).setVisible(jenis, true).build()
            ViewCompat.dispatchApplyWindowInsets(layar, papan)
        }
        aturan.waitForIdle()
        val letak = isian.getUnclippedBoundsInRoot()
        assertTrue(letak.bottom <= sisa && letak.top >= 56.dp, "isian $letak, sisa layar $sisa")
        isian.performTextReplacement("racikan 17")
        aturan.onNodeWithText("Kopi racikan 17").assertExists()
        aturan.onNodeWithText("Kopi racikan 16").assertDoesNotExist()
    }

    @Test @Config(qualifiers = "w360dp-h1900dp-xhdpi")
    fun potretRapor() = potret("rapor") { Rapor() }

    @Test @Config(qualifiers = "w360dp-h1900dp-xhdpi")
    fun potretRaporPolos() = potret("rapor-polos", kaca = false) { Rapor() }

    @Test @Config(qualifiers = "w320dp-h1200dp-xhdpi")
    fun potretRaporSempitGelap() = potret("rapor-320-gelap", gelap = true) { Rapor(usahaRapor(menu = Contoh.menu)) }

    @Test @Config(qualifiers = "w320dp-h2600dp-xhdpi", fontScale = 2f)
    fun potretRaporHurufBesar() = potret("rapor-320-huruf-200") { Rapor() }

    @Test @Config(qualifiers = "w800dp-h1100dp-xhdpi")
    fun potretRaporTablet() = potret("rapor-800") { Rapor() }

    @Test @Config(qualifiers = "w360dp-h1300dp-xhdpi")
    fun potretRaporSeratusMenu() = potret("rapor-100") {
        val menu = seratus.mapIndexed { i, m -> m.copy(nama = "Es ${listOf("kopi", "latte", "teh")[i % 3]} nomor $i", resep = listOf(IsiResep("contoh-espresso", 10.0 + i % 9))) }
        Rapor(usahaRapor(Penjualan("s", duaMinggu, saat, menu.mapIndexed { i, m -> Terjual(m.id, m.nama, (i * 37L) % 101, 15_000) }), menu = menu))
    }

    @Test @Config(qualifiers = "w360dp-h1200dp-xhdpi")
    fun potretRaporPendek() = potret("rapor-pendek") { Rapor(usahaRapor(terjual("x", Rentang(des(14), des(18)), *larisKopi))) }

    @Test fun potretRaporBelumLengkapGelap() = potret("rapor-kurang-gelap", gelap = true) {
        Rapor(usahaRapor(terjual("x", duaMinggu, 7 to 40L, 8 to 60L)), Kelompok.NON_KOPI)
    }

    @Test fun potretRaporKosong() = potret("rapor-kosong") { Rapor(usahaRapor(isi = emptyArray())) }

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretMenuDenganRapor() = potret("menu-rapor") { IsiTab(Tab.MENU, usahaRapor()) }

    @Test @Config(qualifiers = "w320dp-h1500dp-xhdpi", fontScale = 2f)
    fun potretMenuDenganRaporHurufBesar() = potret("menu-rapor-320-huruf-200") { IsiTab(Tab.MENU, usahaRapor()) }

    private fun simulasi(u: Usaha, nama: String): @Composable () -> Unit {
        val r = susunRapor(Kelompok.KOPI, duaMinggu, u.jual.isi, u.daftar)
        val n = r.hasil.menu.first { it.menu.nama == nama }
        return { LembarSimulasi(n, r, n.menu.harga) {} }
    }

    @Test fun untungYangTerlaluJauhTidakDisuruhNaikHarga() {
        val teh = milikku.map { if (it.nama == "Cafe latte") it.copy(hargaJual = 13_000) else it }
        val p = Penjualan("x", duaMinggu, saat, larisKopi.map { (i, n) -> Terjual(teh[i].id, teh[i].nama, n, teh[i].hargaJual) })
        aturan.setContent { TemaKloply(false) { simulasi(usahaRapor(p, menu = teh), "Cafe latte")() } }
        aturan.onNodeWithText("sulit dikejar lewat harga saja", substring = true).assertExists()
    }

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretSimulasi() = potretJendela("lembar-simulasi", isi = simulasi(usahaRapor(), "Kopi susu gula aren"))

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretSimulasiRugiGelap() {
        val rugi = milikku.map { if (it.nama == "Cafe latte") it.copy(hargaJual = 8_000) else it }
        val p = Penjualan("x", duaMinggu, saat, larisKopi.map { (i, n) -> Terjual(rugi[i].id, rugi[i].nama, n, rugi[i].hargaJual) })
        potretJendela("lembar-simulasi-rugi-gelap", gelap = true, isi = simulasi(usahaRapor(p, menu = rugi), "Cafe latte"))
    }

    @Test @Config(qualifiers = "w320dp-h1900dp-xhdpi", fontScale = 2f)
    fun potretSimulasiHurufBesar() = potretJendela("lembar-simulasi-320-huruf-200", isi = simulasi(usahaRapor(), "Americano"))

    @Test fun potretRentang() = potretJendela("lembar-rentang") { LembarRentang(duaMinggu, Rentang(des(5).minusDays(33), des(18)).hari, des(18), {}) {} }

    @Test fun potretKalender() {
        aturan.setContent { TemaKloply(true) { LembarRentang(duaMinggu, Rentang(des(5).minusDays(33), des(18)).hari, des(18), {}) {} } }
        aturan.onNodeWithText("Pilih tanggal sendiri").performScrollTo().performClick()
        aturan.waitForIdle()
        aturan.terbaca("lembar-kalender-gelap")
        captureScreenRoboImage("build/tangkapan/lembar-kalender-gelap.png")
    }

    @Test @Config(qualifiers = "w320dp-h1100dp-xhdpi", fontScale = 2f)
    fun potretCaraMembacaHurufBesar() {
        val u = usahaRapor()
        potretJendela("lembar-cara-rapor-320-huruf-200") { LembarCaraRapor(susunRapor(Kelompok.KOPI, duaMinggu, u.jual.isi, u.daftar)) {} }
    }

    // ---- Gambar toko (desain/toko): layar asli dengan satu usaha contoh yang angkanya cocok antar layar ----

    /** Lima minggu di satu kedai rekaan. Selisihnya tidak ditulis: keluar dari stok, belanja, dan penjualan di bawah. */
    private fun usahaToko(): Usaha {
        val zona = ZoneId.of("Asia/Makassar")
        val hari = List(6) { des(18).minusWeeks(5L - it) }
        // Urutannya mengikuti Contoh.bahan: espresso, susu, gula aren, pandan, es krim, gelas.
        val stok = listOf(
            listOf(4.0, 14.0, 3.0, 2.0, 1.5, 120.0), listOf(4.0, 4.5, 2.75, 2.0, 1.0, 114.0), listOf(3.25, 8.5, 3.25, 2.0, 1.5, 114.0),
            listOf(3.45, 12.0, 3.25, 2.0, 1.0, 109.0), listOf(3.8, 2.5, 3.0, 2.0, 1.5, 107.0), listOf(3.25, 7.25, 3.0, 2.0, 1.0, 104.0),
        )
        val beli = listOf(
            listOf(14, 96, 9, 1, 0, 750), listOf(13, 108, 10, 1, 1, 750), listOf(14, 108, 9, 1, 0, 750), listOf(14, 96, 9, 1, 1, 750), listOf(13, 108, 10, 1, 0, 750),
        )
        val h = hari.mapIndexed { i, t ->
            val saat = t.atTime(21, 30).atZone(zona).toInstant()
            Hitungan("t$i", t, saat, stok[i].mapIndexed { n, s -> Contoh.bahan[n].let { IsiHitungan(it.id, it.nama, s, it.kemasan, it.isi, it.takar, it.harga?.toDouble(), saat) } })
        }
        val c = beli.flatMapIndexed { i, b ->
            b.mapIndexedNotNull { n, banyak ->
                Contoh.bahan[n].takeIf { banyak > 0 }?.let {
                    Catatan("t$i-$n", hari[i].plusDays(3).atTime(9, 0).atZone(zona).toInstant(), JenisCatatan.BELANJA, it.nama, banyak.toDouble(), it.kemasan, banyak * it.harga!!)
                }
            }
        } + Catatan("basi", des(16).atTime(20, 15).atZone(zona).toInstant(), JenisCatatan.BASI, "Susu UHT full cream", 1.0, "kotak", 18_500)
        val p = List(5) { i -> terjual("t$i", Rentang(hari[i].plusDays(1), hari[i + 1]), *larisKopi.map { (m, n) -> m to n / 2 }.toTypedArray()) }
        val b = buku(c)
        val d = daftar(b, milikku)
        val j = jual(p)
        val r = riwayat(h)
        return Usaha(HitunganStok(SimpananUji()) { bahanHitung(d, r) }, b, d, j, r, SetupAwal(DrafUji(mapOf("selesai" to "1", "nama" to "Kedai Teduh"))), Setelan(DrafUji()))
    }

    @Test @Config(qualifiers = "w360dp-h605dp-xxhdpi")
    fun tokoBeranda() = potret("toko-beranda") { IsiTab(Tab.BERANDA, usahaToko()) }

    @Test @Config(qualifiers = "w360dp-h1500dp-xxhdpi")
    fun tokoBerandaPanjang() = potret("toko-beranda-panjang") { IsiTab(Tab.BERANDA, usahaToko()) }

    @Test @Config(qualifiers = "w360dp-h2000dp-xxhdpi")
    fun tokoRincian() = potret("toko-rincian") { Rincian("Gula aren cair", usahaToko()) }

    @Test @Config(qualifiers = "w360dp-h605dp-xxhdpi")
    fun tokoHitung() = potret("toko-hitung") { Isi(0, sebagian) }

    @Test @Config(qualifiers = "w360dp-h605dp-xxhdpi")
    fun tokoPenjualan() = potret("toko-penjualan") {
        Jual(IsianJual(null, minggu2, larisKopi.associate { (m, n) -> "contoh-menu-${m + 1}" to "${n / 2}" }))
    }

    @Test @Config(qualifiers = "w360dp-h605dp-xxhdpi")
    fun tokoKartu() {
        val l = usahaToko().laporan!!
        aturan.setContent { TemaKloply(false) { LembarKartu("Kedai Teduh", l, l.sendiri!!) {} } }
        tungguKartu("Bahan hilang")
        captureScreenRoboImage("build/tangkapan/toko-kartu.png")
    }

    @Test @Config(qualifiers = "w360dp-h605dp-xxhdpi")
    fun tokoCara() {
        val l = usahaToko().laporan!!
        potretJendela("toko-cara") { LembarCara(l.bahan.first { it.nama == "Gula aren cair" }, l.rentang, ZoneId.of("Asia/Makassar")) {} }
    }

    @Test @Config(qualifiers = "w360dp-h1000dp-xxhdpi")
    fun tokoRapor() = potret("toko-rapor") { val u = remember { usahaToko() }; Rapor(u) }
}
