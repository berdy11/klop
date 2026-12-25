package app.kloply

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import app.kloply.layar.IsianBahanHitung
import app.kloply.layar.IsianHarga
import app.kloply.layar.IsianSendok
import app.kloply.layar.LayarBuatan
import app.kloply.layar.LayarResep
import app.kloply.layar.LembarBahanHitung
import app.kloply.layar.LembarBuatan
import app.kloply.layar.LembarHarga
import app.kloply.layar.LembarSendok
import app.kloply.mesin.Modal
import app.kloply.mesin.PesanAntar
import app.kloply.mesin.Rentang
import app.kloply.tema.TemaKloply
import app.kloply.tema.latarCahaya
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.time.Instant
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Resep sekali buat, takaran sendok, hasil bersih, dan satuan buatan sendiri (01_mekanisme.md §4). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h1000dp-xhdpi")
class ResepTest {
    @get:Rule val aturan = createComposeRule()

    private val konteks get() = RuntimeEnvironment.getApplication()
    private val basis by lazy { konteks.deleteDatabase("kloply.db"); BasisData(konteks) }
    private val daftar by lazy {
        DaftarMenu(basis, BukuCatatan(basis) { Instant.parse("2026-12-18T12:00:00Z") }).apply {
            taruh(Bahan("tepung", "Tepung terigu", "gram", "kg", 1000.0, 12_000, Instant.EPOCH))
            taruh(Bahan("bawang", "Bawang merah", "gram", "kg", 1000.0, 40_000, Instant.EPOCH))
            taruh(Bahan("telur", "Telur", "butir", "kg", 16.0, 32_000, Instant.EPOCH))
            taruh(Menu("roti", "Roti sosis", Kelompok.CAMILAN, 9_000, listOf(IsiResep("tepung", 1000.0), IsiResep("telur", 4.0), IsiResep("bawang", 200.0)), 1))
            taruh(Menu("teh", "Es teh", Kelompok.NON_KOPI, 6_000, listOf(IsiResep("tepung", 5.0)), 2))
        }
    }

    private fun buka(isi: @Composable () -> Unit) = aturan.setContent { TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { isi() } } }
    private fun ketuk(teks: String) = aturan.onNodeWithText(teks).performClick()
    private fun gulirKetuk(teks: String) = aturan.onNodeWithText(teks).performScrollTo().performClick()
    /** Saat lembar terbuka, nama yang sama juga ada di layar di belakangnya; yang di lembar selalu terakhir. */
    private fun ketukDiLembar(teks: String) = aturan.onAllNodesWithText(teks).onLast().performScrollTo().performClick()
    private fun tulis(nama: String, isi: String) = aturan.onNodeWithContentDescription(nama).performScrollTo().performTextReplacement(isi)
    private fun tampak(teks: String) = aturan.onNodeWithText(teks).performScrollTo().assertIsDisplayed()

    @Test fun sekaliBuatDibagiPorsinya() {
        val pesan = SnackbarHostState()
        buka { LayarResep(daftar, "roti", pesan) {} }
        ketuk("Sekali buat")
        // Tanpa jumlah jadinya, modalnya tidak ditebak.
        aturan.onNodeWithText("Isi dulu, sekali buat jadi berapa porsi").assertIsDisplayed()
        assertEquals(Modal.BelumAda, daftar.modal(daftar.menu("roti")!!))
        tulis("Sekali buat jadi berapa porsi?", "40")
        tampak("25\u00A0gram per porsi")
        assertEquals(mapOf("tepung" to 25.0, "telur" to 0.1, "bawang" to 5.0), daftar.takaran(daftar.menu("roti")!!))
        // 25 g × Rp12 + 0,1 × Rp2.000 + 5 g × Rp40.
        assertEquals(700L, (daftar.modal(daftar.menu("roti")!!) as Modal.Ada).rp)
        assertEquals(40.0, BasisData(konteks).bacaMenu().single { it.id == "roti" }.hasil)
        // Kembali ke satu porsi, lalu berubah pikiran: angka 40 tidak perlu ditulis lagi.
        ketuk("Satu porsi")
        assertNull(daftar.menu("roti")!!.hasil)
        ketuk("Sekali buat")
        assertEquals(40.0, daftar.menu("roti")!!.hasil)
    }

    @Test fun minumanTidakDitanyaSekaliBuatSampaiDiminta() {
        buka { LayarResep(daftar, "teh", SnackbarHostState()) {} }
        aturan.onNodeWithText("Satu porsi").assertDoesNotExist()
        gulirKetuk("Sekali buat banyak")
        tulis("Sekali buat jadi berapa porsi?", "20")
        assertEquals(20.0, daftar.menu("teh")!!.hasil)
    }

    @Test fun takaranSendokDiingat() {
        buka { LayarResep(daftar, "roti", SnackbarHostState()) {} }
        gulirKetuk("Takaran sendok")
        ketuk("Pakai")
        aturan.onNodeWithText("Pilih bahannya dulu").assertIsDisplayed()
        ketukDiLembar("Tepung terigu")
        gulirKetuk("sendok makan")
        tulis("Berapa sendok makan", "5")
        tulis("Berat semua, gram", "62,5")
        tampak("Satu sendok makan = 12,5\u00A0gram")
        tulis("Satu porsi pakai berapa sendok makan?", "3")
        ketuk("Pakai 37,5\u00A0gram")
        aturan.waitForIdle()
        assertEquals(37.5, daftar.menu("roti")!!.resep.first().jumlah)
        assertEquals(mapOf("sendok makan" to 12.5), BasisData(konteks).bacaBahan().single { it.id == "tepung" }.ukuran)
        aturan.onNodeWithContentDescription("Takaran Tepung terigu dalam gram").assertExists()
        // Kali berikutnya cukup jumlah sendoknya.
        gulirKetuk("Takaran sendok")
        ketukDiLembar("Tepung terigu")
        gulirKetuk("sendok makan")
        aturan.onNodeWithContentDescription("Berapa sendok makan").assertDoesNotExist()
        tulis("Satu porsi pakai berapa sendok makan?", "2")
        ketuk("Pakai 25\u00A0gram")
        aturan.waitForIdle()
        assertEquals(25.0, daftar.menu("roti")!!.resep.first().jumlah)
        aturan.onNodeWithText("Urungkan").performClick()
        aturan.waitForIdle()
        assertEquals(37.5, daftar.menu("roti")!!.resep.first().jumlah)
    }

    @Test fun hasilBersihMenaikkanTakaranBeli() {
        buka { LayarResep(daftar, "roti", SnackbarHostState()) {} }
        aturan.onNodeWithText("Bawang merah").performScrollTo().performClick()
        gulirKetuk("Ada yang terbuang saat dikupas?")
        tulis("Sebelum, gram", "1.000")
        tulis("Sesudah, gram", "1.200")
        ketuk("Simpan")
        aturan.onNodeWithText("Cek beratnya: sesudah tidak bisa lebih besar dari sebelum").assertIsDisplayed()
        tulis("Sesudah, gram", "800")
        tampak("Hasil bersih 80%")
        ketuk("Simpan")
        aturan.waitForIdle()
        assertEquals(0.8, daftar.cariBahan("Bawang merah")!!.bersih)
        // 200 g bersih perlu 250 g dari stok; modalnya ikut, tetapi takaran yang tampil tetap 200 g.
        assertEquals(250.0, daftar.takaran(daftar.menu("roti")!!).getValue("bawang"))
        val rinci = (daftar.modal(daftar.menu("roti")!!) as Modal.Ada).rincian.single { it.nama == "Bawang merah" }
        assertEquals(200.0 to 10_000L, rinci.jumlah to rinci.nilaiRp)
        aturan.onNodeWithText("bersih 80%", substring = true).assertExists()
        // Telur dihitung per butir, jadi tidak ditanya.
        aturan.onNodeWithText("Telur").performScrollTo().performClick()
        aturan.onNodeWithText("Ada yang terbuang saat dikupas?").assertDoesNotExist()
    }

    @Test fun satuanBuatanSendiriCukupDitulisSekali() {
        buka { LayarResep(daftar, "roti", SnackbarHostState()) {} }
        aturan.onNodeWithText("Tepung terigu").performScrollTo().performClick()
        gulirKetuk("Satuan lain")
        ketuk("Simpan")
        aturan.onNodeWithText("Tulis nama satuannya dulu").assertIsDisplayed()
        tulis("Nama satuannya", "Karung")
        tulis("Isi satu karung, dalam gram", "25.000")
        tulis("Harga belanja", "270000")
        ketuk("Simpan")
        aturan.waitForIdle()
        val b = daftar.cariBahan("Tepung terigu")!!
        assertEquals("karung" to 25_000.0, b.kemasan to b.isi)
        // Bahan lain langsung bisa memilihnya.
        aturan.onNodeWithText("Bawang merah").performScrollTo().performClick()
        gulirKetuk("karung")
    }

    @Test fun kemasanLamaTetapBisaDihitung() {
        val b = daftar.bahan("tepung")!!
        daftar.ubahHarga(b, "karung", 25_000.0, 270_000)
        daftar.ubahHarga(daftar.bahan("tepung")!!, "pak", 500.0, 7_000)
        assertEquals(mapOf("karung" to 25_000.0), daftar.bahan("tepung")!!.ukuran)
        daftar.ubahHarga(daftar.bahan("tepung")!!, "karung", 20_000.0, 230_000)
        assertEquals(mapOf("pak" to 500.0), daftar.bahan("tepung")!!.ukuran)
    }

    @Test fun ikutDicadangkanDanDinaikkan() {
        daftar.ubahMenu(daftar.menu("roti")!!.copy(hasil = 40.0))
        daftar.taruh(daftar.bahan("bawang")!!.copy(bersih = 0.8, ukuran = mapOf("sendok makan" to 10.0), tempat = "Rak kering"))
        val uji = UjiTakar("u1", Instant.ofEpochMilli(1_798_000_000_000), "roti", "Roti sosis", "bawang", "Bawang merah", "gram", 5.0, listOf(5.5, 6.0, 5.0))
        BukuTambahan(basis).simpan(uji)
        assertEquals(listOf<Tambahan>(uji), BasisData(konteks).bacaTambahan())
        val hari = LocalDate.of(2026, 12, 14)
        val lain = listOf(
            CatatanTim("t", uji.saat, "bawang", "Iris tipis", "a.jpg"), CatatanTim("t2", uji.saat, "bawang", "Iris tipis"),
            Perubahan("p", uji.saat, JenisCatatan.BELANJA.kode, "Bawang merah", Keadaan(2.0, "kg", 70_000, hari), null),
            Perubahan("p2", uji.saat, Perubahan.HITUNG, "Bawang merah", Keadaan(2.0, "kg", null, hari), Keadaan(1.5, "kg", null, hari)),
            Promo("o", uji.saat, "roti", Rentang(hari, hari.plusDays(6)), 30.0, 8_000), SetelanAntar(uji.saat, PesanAntar(0.4, 0.2, 0.1)),
        )
        lain.forEach(BukuTambahan(basis)::simpan)
        assertEquals((lain + uji).toSet(), BasisData(konteks).bacaTambahan().toSet())
        lain.forEach(BukuTambahan(basis)::hapus)
        val isi = IsiCadangan(daftar.bahan.toList(), daftar.semuaMenu.toList(), emptyList(), emptyList(), emptyList(), emptyMap(), 50_000, tambahan = listOf(uji) + lain)
        val kembali = IsiCadangan.dari(isi.butir().associate { it.kunci to it.data })
        assertEquals(isi.bahan, kembali.bahan)
        assertEquals(isi.menu, kembali.menu)
        assertEquals(isi.tambahan.toSet(), kembali.tambahan.toSet())
        assertEquals(isi.butir().map { it.sidik }, kembali.butir().map { it.sidik })
        basis.writableDatabase.turunkan(7)
        basis.close()
        val naik = BasisData(konteks)
        assertNull(naik.bacaMenu().single { it.id == "roti" }.hasil)
        assertEquals(3, naik.bacaBahan().size)
    }

    private fun sirup() = daftar.tambahBahan("Bawang goreng", "gram")

    @Test fun bahanBuatanSendiriDiisiDariResepMenu() {
        val b = sirup()
        daftar.ubahMenu(daftar.menu("teh")!!.copy(resep = listOf(IsiResep(b.id, 30.0))))
        assertEquals(Modal.HargaKurang(listOf("Bawang goreng")), daftar.modal(daftar.menu("teh")!!))
        var dibuka by mutableStateOf<String?>(null)
        val pesan = SnackbarHostState()
        buka {
            val id = dibuka
            if (id == null) LayarResep(daftar, "teh", pesan, { dibuka = it }) {} else LayarBuatan(daftar, id, pesan, {}) { dibuka = null }
        }
        ketuk("Isi harga belanjanya")
        aturan.waitForIdle()
        ketuk("Dibuat sendiri? Isi resepnya")
        aturan.waitForIdle()
        aturan.onNodeWithText("Resep sekali masak").assertIsDisplayed()
        aturan.onNodeWithText("Belum ada takaran").assertIsDisplayed()
        // Belum menulis apa-apa: tetap bahan yang dibeli.
        assertNull(daftar.bahan(b.id)!!.buatan)
        aturan.onNodeWithContentDescription("Sekali masak jadi berapa gram?").performTextReplacement("400")
        ketuk("Tambah bahan")
        aturan.waitForIdle()
        // Bahan tidak bisa dibuat dari dirinya sendiri.
        assertEquals(1, aturan.onAllNodesWithText("Bawang goreng").fetchSemanticsNodes().size)
        aturan.onAllNodesWithText("Bawang merah").onLast().performClick()
        aturan.waitForIdle()
        aturan.onNodeWithContentDescription("Takaran Bawang merah dalam gram").performScrollTo().performTextReplacement("1000")
        aturan.waitForIdle()
        assertEquals(Buatan(listOf(IsiResep("bawang", 1000.0)), 400.0), daftar.bahan(b.id)!!.buatan)
        aturan.onNodeWithText("Modalnya Rp100.000 per kg").assertIsDisplayed()
        ketuk("Simpan resep")
        aturan.waitForIdle()
        // 30 gram bawang goreng = 75 gram bawang merah.
        aturan.onNodeWithText("Buatan sendiri, Rp100.000 per kg").assertIsDisplayed()
        assertEquals(mapOf("bawang" to 75.0), daftar.takaran(daftar.menu("teh")!!))
        assertEquals(3_000L, (daftar.modal(daftar.menu("teh")!!) as Modal.Ada).rp)
        ketuk("Buatan sendiri, Rp100.000 per kg")
        aturan.waitForIdle()
        ketuk("Ternyata dibeli")
        aturan.waitForIdle()
        assertNull(daftar.bahan(b.id)!!.buatan)
        aturan.onNodeWithText("Isi harga belanjanya").assertIsDisplayed()
    }

    @Test fun buatanTidakBerputarDanTidakIkutBelanja() {
        val b = sirup()
        val saus = daftar.tambahBahan("Saus", "gram")
        daftar.ubahBuatan(b, Buatan(listOf(IsiResep("bawang", 1000.0)), 400.0))
        daftar.ubahBuatan(saus, Buatan(listOf(IsiResep(b.id, 100.0), IsiResep("tepung", 100.0)), 500.0))
        // Bersarang: 1 gram saus = 0,2 gram bawang goreng = 0,5 gram bawang merah.
        assertEquals(mapOf("bawang" to 0.5, "tepung" to 0.2), daftar.mentah(daftar.bahan(saus.id)!!))
        assertEquals(setOf("tepung", "bawang", "telur"), daftar.bolehUntuk(daftar.bahan(b.id)!!).map { it.id }.toSet())
        assertEquals(setOf("Tepung terigu", "Bawang merah", "Telur"), daftar.pilihanCatat(true).map { it.nama }.toSet())
        assertEquals(5, daftar.pilihanCatat(false).count { it.satuan != "porsi" })
        // Tersimpan di HP dan di cadangan.
        assertEquals(daftar.bahan.toList(), BasisData(konteks).bacaBahan())
        val isi = IsiCadangan(daftar.bahan.toList(), daftar.semuaMenu.toList(), emptyList(), emptyList(), emptyList(), emptyMap(), 50_000)
        assertEquals(isi.bahan, IsiCadangan.dari(isi.butir().associate { it.kunci to it.data }).bahan)
    }

    private fun berisi(): String {
        val b = sirup()
        daftar.ubahBuatan(b, Buatan(listOf(IsiResep("bawang", 1000.0), IsiResep("tepung", 50.0)), 400.0))
        return b.id
    }

    @Test fun potretBuatan() { val id = berisi(); potret("resep-buatan") { LayarBuatan(daftar, id, SnackbarHostState(), {}) {} } }

    @Test @Config(qualifiers = "w320dp-h1600dp-xhdpi", fontScale = 2f)
    fun potretBuatanHurufBesar() { val id = berisi(); potret("resep-buatan-320-huruf-200") { LayarBuatan(daftar, id, SnackbarHostState(), {}) {} } }

    @Test fun potretLembarBuatan() { val b = daftar.bahan(berisi())!!; potret("resep-lembar-buatan") { LembarBuatan(b, daftar, {}, {}, {}, {}) } }

    @Test @Config(qualifiers = "w320dp-h1200dp-xhdpi", fontScale = 2f)
    fun potretLembarBuatanHurufBesar() { val b = daftar.bahan(berisi())!!; potret("resep-lembar-buatan-320-huruf-200") { LembarBuatan(b, daftar, {}, {}, {}, {}) } }

    @Test fun potretHargaDenganBuatan() = potret("resep-harga-buatan") {
        LembarHarga("Bawang goreng", IsianHarga("x", "gram", "", "kg", ""), {}, {}, {}, onBuatan = {})
    }

    private fun potret(nama: String, isi: @Composable () -> Unit) {
        buka(isi)
        aturan.waitForIdle()
        aturan.terbaca("$nama")
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    private val rotiBanyak get() = daftar.menu("roti")!!.copy(hasil = 40.0).also(daftar::ubahMenu)

    @Test fun potretSekaliBuat() { rotiBanyak; potret("resep-sekali-buat") { LayarResep(daftar, "roti", SnackbarHostState()) {} } }

    @Test @Config(qualifiers = "w320dp-h1800dp-xhdpi", fontScale = 2f)
    fun potretSekaliBuatHurufBesar() { rotiBanyak; potret("resep-sekali-buat-320-huruf-200") { LayarResep(daftar, "roti", SnackbarHostState()) {} } }

    @Test fun potretMinuman() = potret("resep-minuman") { LayarResep(daftar, "teh", SnackbarHostState()) {} }

    private fun sendok() = IsianSendok("tepung", "sendok makan", "5", "62,5", "3")

    @Test fun potretSendok() = potret("resep-sendok") { LembarSendok(sendok(), daftar.bahan.take(2), false, {}) { _, _, _ -> } }

    @Test @Config(qualifiers = "w320dp-h1400dp-xhdpi", fontScale = 2f)
    fun potretSendokHurufBesar() = potret("resep-sendok-320-huruf-200") { LembarSendok(sendok(), daftar.bahan.take(2), true, {}) { _, _, _ -> } }

    @Test fun potretBersih() = potret("resep-bersih") {
        LembarHarga("Bawang merah", IsianHarga("bawang", "gram", "Rp40.000", "kg", "", null, true, "1.000", "850"), {}, {}, {})
    }

    @Test @Config(qualifiers = "w360dp-h1200dp-xhdpi")
    fun potretSatuanSendiri() = potret("resep-satuan-sendiri") {
        LembarBahanHitung(IsianBahanHitung("Gula cair", "jeriken", "5.000", "ml"), emptyList(), false, {}, {}, {})
    }
}
