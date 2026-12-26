package app.kloply

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import app.kloply.layar.LokalKepala
import app.kloply.mesin.Bahasa
import app.kloply.tema.TemaKloply
import com.github.takahirom.roborazzi.captureScreenRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** HP kepala cabang Buah Batu. [catat]: yang dicatat pemilik lebih dulu di HP-nya sendiri. */
private fun hpKepala(catat: Usaha.() -> Unit): Usaha = runBlocking {
    val server = ServerTiruan()
    val a = Hp(server, "pemilik")
    a.berisi().tambahan.run {
        simpan(Cabang(Cabang.PERTAMA, a.kini, "Dago"))
        simpan(Cabang(BUAH_BATU, a.kini, "Buah Batu"))
    }
    a.usaha().catat()
    a.masuk()
    a.kirim(a.usaha())
    val t = server.tempat.single()
    t.anggota[RINA] = BUAH_BATU
    server.orang = RINA
    val k = Hp(server, "kepala")
    k.masuk()
    assertNull(k.cadangan.sambungAnggota(t.id))
    k.usaha(k.setelan.cabang).also { assertTrue(it.kepalaCabang) }
}

private fun Usaha.pindah(keluar: Boolean, bahan: Int, n: Double, sampai: Boolean = false, hari: Long = 0) = Contoh.bahan[bahan].let { b ->
    catatPindah(
        if (keluar) BUAH_BATU else Cabang.PERTAMA, if (keluar) Cabang.PERTAMA else BUAH_BATU, b.nama, n, b.kemasan,
        buku.sekarang().minusSeconds(3600 + hari * 86_400), sampai,
    )
}

/** Dua dari Dago, satu masih di jalan; satu ke Dago dan sudah sampai. */
private fun Usaha.tigaKiriman() {
    pindah(false, 1, 4.0)
    pindah(false, 1, 2.0, sampai = true, hari = 3)
    pindah(true, 2, 3.0, sampai = true, hari = 5)
}

private fun ComposeContentTestRule.buka(u: Usaha, gelap: Boolean = false) {
    setContent { CompositionLocalProvider(LokalKepala provides true) { TemaKloply(gelap) { AlurUtama(u) } } }
    waitForIdle()
}

private fun ComposeContentTestRule.ketuk(teks: String) { onNodeWithText(teks).performClick(); waitForIdle() }
private fun ComposeContentTestRule.tab(nama: String) { onNodeWithContentDescription(nama).performClick(); waitForIdle() }
private fun ComposeContentTestRule.tampak(teks: String) = onNodeWithText(teks).assertIsDisplayed()
private fun ComposeContentTestRule.tidakAda(teks: String) = assertEquals(0, onAllNodesWithText(teks).fetchSemanticsNodes().size, teks)
private fun ComposeContentTestRule.potret(nama: String) {
    waitForIdle()
    terbaca(nama)
    captureScreenRoboImage("build/tangkapan/$nama.png")
}

/** Pindah bahan dari HP kepala cabang: hanya yang keluar dari cabangnya dan yang sampai di sana. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class KepalaPindahTest {
    @get:Rule val aturan = aturanLayar()

    @Test fun kirimanMasukDitandaiSampaiDariCatat() {
        val u = hpKepala { pindah(false, 1, 4.0) }
        aturan.buka(u)
        aturan.tab("Catat")
        aturan.tampak("1 kiriman menunggu ditandai sampai")
        aturan.ketuk("Pindah bahan")
        aturan.tampak("Menuju cabangmu")
        aturan.tidakAda("Catatan lainnya")
        aturan.ketuk("4\u00A0kotak Susu UHT full cream")
        aturan.tampak("Sudah sampai di Buah Batu?")
        // Catatan kirimnya milik cabang asal.
        aturan.tidakAda("Ubah catatan kirimnya")
        aturan.onNodeWithContentDescription("Jumlah").performTextReplacement("3")
        aturan.potret("kepala-pindah-terima")
        aturan.ketuk("Tandai sudah sampai")
        aturan.tampak("Sampai 3 dari 4")
        aturan.tidakAda("Menuju cabangmu")
        assertEquals(1.0, u.tambahan.semuaPindah.single().kurang)
        aturan.ketuk("Urungkan")
        aturan.tampak("Menuju cabangmu")
        assertTrue(u.tambahan.semuaPindah.single().diJalan)
    }

    @Test fun mengirimHanyaDariCabangnya() {
        val u = hpKepala {}
        aturan.buka(u)
        aturan.tab("Catat")
        aturan.ketuk("Pindah bahan")
        aturan.tampak("Kirim bahan ke cabang lain? Catat di sini. Kiriman ke cabangmu juga muncul di sini.")
        aturan.ketuk("Catat pindah bahan")
        aturan.tampak("Stok cabangmu langsung berkurang. Cabang tujuan yang menandai kalau bahannya sudah sampai.")
        // Cabang asalnya hanya tulisan, dan tidak ada yang menanyakan sampainya.
        aturan.tidakAda("Sudah sampai")
        aturan.onNodeWithText("Susu UHT full cream").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("Jumlah").performScrollTo().performTextReplacement("2")
        aturan.ketuk("Simpan")
        aturan.tampak("Tersimpan. Dago yang menandai kalau bahannya sudah sampai.")
        u.tambahan.semuaPindah.single().let { assertEquals(listOf<Any?>(BUAH_BATU, Cabang.PERTAMA, 2.0, null), listOf(it.dari, it.ke, it.jumlah, it.terima)) }
        // Membukanya berarti membetulkan catatan kirimnya.
        aturan.ketuk("2\u00A0kotak Susu UHT full cream")
        aturan.tidakAda("Sudah sampai di Dago?")
        aturan.onNodeWithText("Hapus catatan pindah ini").performScrollTo().performClick()
        aturan.tampak("Catatan pindah Susu UHT full cream dihapus")
        assertTrue(u.tambahan.semuaPindah.isEmpty())
    }

    @Test fun yangSudahDiterimaCabangLainTidakBisaDihapus() {
        val u = hpKepala { pindah(true, 1, 6.0, sampai = true) }
        aturan.buka(u)
        aturan.tab("Catat")
        aturan.ketuk("Pindah bahan")
        aturan.ketuk("6\u00A0kotak Susu UHT full cream")
        aturan.onNodeWithText("Dago sudah menandainya sampai, jadi catatan ini tidak bisa dihapus. Jumlah dan tanggalnya masih bisa dibetulkan.")
            .performScrollTo().assertIsDisplayed()
        aturan.tidakAda("Hapus catatan pindah ini")
        aturan.potret("kepala-pindah-diterima")
        aturan.onNodeWithContentDescription("Jumlah").performScrollTo().performTextReplacement("7")
        aturan.ketuk("Simpan")
        aturan.tampak("Catatan pindah diperbarui")
        u.tambahan.semuaPindah.single().let { assertEquals(listOf(7.0, 6.0), listOf(it.jumlah, it.terima!!.jumlah)) }
    }

    @Test fun catatanYangHanyaAdaDiCabangTujuanHanyaDibaca() {
        val u = hpKepala {}
        u.tambahan.simpan(Terima("t", u.buku.sekarang(), BUAH_BATU, Cabang.PERTAMA, "Susu UHT full cream", 1.0, "kotak"))
        aturan.buka(u)
        aturan.tab("Catat")
        aturan.ketuk("Pindah bahan")
        aturan.ketuk("1\u00A0kotak Susu UHT full cream")
        aturan.tampak("Catatan ini ditulis di Dago, jadi hanya bisa diubah dari sana.")
    }

    @Test @Config(qualifiers = "w360dp-h1400dp-xhdpi")
    fun potretCatat() {
        val u = hpKepala { tigaKiriman(); pindah(true, 1, 2.0, sampai = true); pindah(false, 2, 1.0, sampai = true) }
        aturan.buka(u)
        aturan.tab("Catat")
        potret("kepala-pindah-catat")
    }

    @Test @Config(qualifiers = "w320dp-h900dp-xhdpi")
    fun potretDaftarGelap() { daftar(gelap = true); potret("kepala-pindah-320-gelap") }

    @Test @Config(qualifiers = "w320dp-h1900dp-xhdpi", fontScale = 2f)
    fun potretDaftarBesar() { daftar(gelap = false); potret("kepala-pindah-320-huruf-200") }

    @Test @Config(qualifiers = "w320dp-h2200dp-xhdpi", fontScale = 2f)
    fun potretLembarBesar() { daftar(gelap = true); aturan.ketuk("Catat pindah bahan"); potret("kepala-pindah-lembar-320-huruf-200-gelap") }

    @Test @Config(qualifiers = "w360dp-h1100dp-xhdpi")
    fun potretLembar() { daftar(gelap = false); aturan.ketuk("Catat pindah bahan"); potret("kepala-pindah-lembar") }

    private fun daftar(gelap: Boolean) {
        aturan.buka(hpKepala { tigaKiriman() }, gelap)
        aturan.tab("Catat")
        aturan.ketuk("Pindah bahan")
    }

    private fun potret(nama: String) = aturan.potret(nama)
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w320dp-h1100dp-xhdpi")
class KepalaPindahInggrisTest {
    @get:Rule val aturan = aturanLayar(Bahasa.EN)

    @Test fun semuanyaBerbahasaInggris() {
        val u = hpKepala { tigaKiriman() }
        aturan.buka(u)
        aturan.tab("Log")
        aturan.ketuk("Move stock")
        aturan.tampak("On the way to you")
        aturan.tampak("Other moves")
        aturan.potret("kepala-pindah-320-en")
        aturan.ketuk("Record a stock move")
        aturan.tampak("Your branch’s stock goes down right away. The other branch marks it when it arrives.")
        aturan.potret("kepala-pindah-lembar-320-en")
    }
}
