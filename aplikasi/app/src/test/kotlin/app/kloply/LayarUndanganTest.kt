package app.kloply

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import app.kloply.layar.BagianKepalaCabang
import app.kloply.tema.PesanBawah
import app.kloply.tema.TemaKloply
import app.kloply.tema.latarCahaya
import com.github.takahirom.roborazzi.captureScreenRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class LayarUndanganTest {
    @get:Rule val aturan = aturanLayar()
    private val server = ServerTiruan()
    private val konteks get() = RuntimeEnvironment.getApplication()
    private val titipan = TitipanImpor()
    private lateinit var setelan: Setelan

    private fun ketuk(teks: String) = aturan.onNodeWithText(teks).performClick()

    private fun tampak(teks: String) = aturan.onNodeWithText(teks).assertIsDisplayed()

    private fun tidakAda(teks: String) = aturan.onNodeWithText(teks).assertDoesNotExist()

    private fun tunggu(teks: String) {
        aturan.waitUntil(15_000) { aturan.onAllNodesWithText(teks).fetchSemanticsNodes().isNotEmpty() }
        aturan.waitForIdle()
    }

    private fun potret(nama: String) {
        aturan.waitForIdle()
        aturan.terbaca(nama)
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    private fun aplikasi(gelap: Boolean = false) {
        setelan = Setelan(DrafHp(konteks, "setelan"))
        aturan.setContent { TemaKloply(gelap) { AplikasiKloply(setelan, server, titipan) } }
    }

    private fun masuk() {
        aturan.onNodeWithContentDescription("Email").performTextReplacement("rina@contoh.id")
        ketuk("Kirim kode masuk")
        aturan.onNodeWithContentDescription("Kode masuk, 6 angka").performTextReplacement("123456")
        ketuk("Masuk")
    }

    private fun tab(nama: String) {
        aturan.onNodeWithContentDescription(nama).performClick()
        aturan.waitForIdle()
    }

    private fun gulir(teks: String) = aturan.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(teks))

    @Test fun dariPerkenalanSampaiMemegangCabang() {
        usahaDuaCabang(server)
        aplikasi()
        ketuk("Ketuk untuk lanjut")
        potret("undangan-perkenalan")
        ketuk("Punya undangan cabang?")
        ketuk("Lanjut")
        tampak("Tempel pesan undangannya dulu")
        potret("undangan-tempel")
        val papan = konteks.getSystemService(ClipboardManager::class.java)
        papan.setPrimaryClip(ClipData.newPlainText(null, "Buka https://go.kloply.cloud/join#0123456"))
        ketuk("Tempel")
        tampak("Kode undangannya tidak ada atau terpotong. Salin lagi seluruh pesannya.")
        papan.setPrimaryClip(ClipData.newPlainText(null, "Halo Rina, buka https://go.kloply.cloud/join#$KODE_UNDANGAN hari ini"))
        ketuk("Tempel")
        tunggu("Masuk untuk membuka undangan")
        potret("undangan-masuk")
        masuk()
        tunggu("Kedai Teduh mengajakmu")
        tampak("Jadi kepala cabang Buah Batu")
        potret("undangan-terima")
        ketuk("Terima undangan")
        tunggu("Kamu sekarang memegang cabang Buah Batu")
        assertEquals("Rina", server.tempat.single().sapaan.getValue(RINA).first)

        // Hanya cabangnya, tanpa menu dan pengaturan usaha.
        aturan.onAllNodesWithContentDescription("Menu").assertCountEquals(0)
        tidakAda("Resep menu")
        potret("kepala-beranda")
        tab("Hitung")
        tidakAda("Tambah bahan")
        potret("kepala-hitung")
        tab("Catat")
        potret("kepala-catat")
        tab("Lainnya")
        tampak("Cabang yang kamu pegang")
        listOf("Nama usaha", "Jenis usaha", "Batas selisih besar", "Ekspor data", "Punya undangan cabang?").forEach(::tidakAda)
        potret("kepala-lainnya")
        gulir("Keluar")
        ketuk("Keluar")
        potret("kepala-keluar")
        aturan.onAllNodesWithText("Keluar")[1].performClick()
        tunggu("Punya undangan cabang?")
        assertFalse(BasisData(konteks).use { it.bacaBahan().isNotEmpty() })
    }

    @Test fun catatanDiHpTidakDigantiTanpaPersetujuan() {
        usahaDuaCabang(server)
        val u = Hp(server).run { berisi().also { basis.close() } }
        val semula = u.untukCadangan()
        aplikasi()
        tab("Catat")
        titipan.undangan = KODE_UNDANGAN
        tunggu("Masuk untuk membuka undangan")
        masuk()
        tunggu("HP ini sudah berisi catatan lain. Kalau undangannya diterima, catatan itu diganti catatan cabang Buah Batu.")
        ketuk("Terima undangan")
        tampak("Ganti catatan di HP ini?")
        potret("undangan-ganti")
        ketuk("Simpan ke file dulu")
        tunggu("Ekspor data")
        aturan.onNodeWithContentDescription("Tutup").performClick()
        aturan.waitForIdle()
        ketuk("Batal")
        assertEquals(0, server.tempat.first().anggota.size)
        ketuk("Nanti saja")
        aturan.waitForIdle()
        // Kembali ke tab yang tadi, dan tidak ada yang berubah.
        tampak("Catat")
        assertEquals(semula.catatan.toSet(), BasisData(konteks).use { it.baca().toSet() })

        titipan.undangan = KODE_UNDANGAN
        tunggu("Kedai Teduh mengajakmu")
        ketuk("Terima undangan")
        ketuk("Terima dan ganti")
        tunggu("Kamu sekarang memegang cabang Buah Batu")
        assertEquals(listOf(BUAH_BATU), BasisData(konteks).use { it.baca().map { c -> c.cabang } })
    }

    @Test fun undanganLamaTidakBerlakuDanBisaDigantiYangLain() {
        usahaDuaCabang(server)
        runBlocking { Hp(server).run { masuk(); basis.close() } }
        titipan.undangan = "f".repeat(32)
        aplikasi()
        tunggu("Undangan ini tidak berlaku. Mungkin sudah lewat 3 hari, sudah dipakai, atau diganti dengan yang baru. Minta undangan baru ke pemilik usaha.")
        potret("undangan-lewat")
        ketuk("Pakai undangan lain")
        tampak("Buka undangan cabang")
        // Diterima, tetapi internetnya putus sebelum catatannya terambil.
        titipan.undangan = KODE_UNDANGAN
        tunggu("Kedai Teduh mengajakmu")
        server.sebelum["kejadian"] = { server.putus = true }
        ketuk("Terima undangan")
        tunggu("Undangannya sudah diterima, tetapi catatan cabangnya belum terambil. Cek internetmu, lalu coba lagi.")
        potret("undangan-belum-terambil")
        server.putus = false
        ketuk("Coba lagi")
        tunggu("Kamu sekarang memegang cabang Buah Batu")
    }

    @Test fun kepalaYangDikeluarkanDiberiTahu() {
        val t = usahaDuaCabang(server)
        aplikasi()
        titipan.undangan = KODE_UNDANGAN
        tunggu("Masuk untuk membuka undangan")
        masuk()
        tunggu("Kedai Teduh mengajakmu")
        ketuk("Terima undangan")
        tunggu("Kamu sekarang memegang cabang Buah Batu")
        t.anggota.clear()
        tab("Lainnya")
        // Layar yang terlihat memeriksa server tiap menit. Jamnya dimajukan berulang, karena pemeriksaan sebelumnya bisa masih berjalan di utas lain.
        aturan.waitUntil(15_000) {
            aturan.mainClock.advanceTimeBy(61_000)
            aturan.onAllNodesWithText("Cabangmu sudah tidak terhubung").fetchSemanticsNodes().isNotEmpty()
        }
        aturan.waitForIdle()
        potret("kepala-dilepas")
        ketuk("Tutup")
        aturan.waitForIdle()
        tidakAda("Cabangmu sudah tidak terhubung")
        tampak("Punya undangan cabang?")
    }

    @Test fun keluarMenyebutCatatanCabangYangBelumTerkirim() {
        usahaDuaCabang(server)
        val hp = Hp(server)
        runBlocking { hp.masuk(); assertNull(hp.cadangan.sambungAnggota(server.tempat.single().id.also { server.tempat.single().anggota[RINA] = BUAH_BATU })) }
        val u = hp.usaha(hp.setelan.cabang)
        server.putus = true
        u.buku.tambah(JenisCatatan.BASI, "Gula aren cair", 1.0, "botol", null)
        u.buku.tambah(JenisCatatan.BASI, "Gula aren cair", 2.0, "botol", null)
        runBlocking { hp.kirim(u) }
        assertEquals(2, hp.cadangan.tertunda)
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        tab("Lainnya")
        gulir("Keluar")
        ketuk("Keluar")
        tampak("2 catatan belum terkirim dan akan ikut terhapus. Sambungkan internet dulu supaya terkirim.")
        potret("kepala-keluar-tertunda")
        ketuk("Batal")
        assertTrue(hp.cadangan.akun.masuk)
        assertEquals(2, hp.usaha(BUAH_BATU).buku.semua.count { it.jenis == JenisCatatan.BASI })
    }

    private fun bagian(hp: Hp, gelap: Boolean = false, onMasuk: () -> Unit = {}): Undangan {
        val u = Undangan(hp.cadangan, DrafHp(konteks, "undangan"))
        aturan.setContent {
            TemaKloply(gelap) {
                val pesan = remember { SnackbarHostState() }
                Box(Modifier.fillMaxSize().latarCahaya()) {
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp)) {
                        BagianKepalaCabang(u, Cabang.PERTAMA, "Dago", "Kedai Teduh", ZoneId.of("Asia/Makassar"), pesan, onMasuk = onMasuk)
                    }
                    PesanBawah(pesan, Modifier.align(Alignment.BottomCenter).padding(24.dp))
                }
            }
        }
        aturan.waitForIdle()
        return u
    }

    @Test fun pemilikMengundangLewatWhatsApp() {
        val hp = Hp(server)
        runBlocking { hp.masuk(); hp.kirim(hp.berisi()) }
        val u = bagian(hp)
        tampak("Belum ada. Cabang ini kamu urus sendiri.")
        ketuk("Undang kepala cabang")
        aturan.waitForIdle()
        ketuk("Kirim ke WA")
        tampak("Isi nama panggilannya dulu")
        assertEquals(0, server.panggilan.count { it == "undangan_buat" })
        aturan.onNodeWithContentDescription("Nama panggilan").performTextReplacement("  Rina  ")
        potret("kepala-undang")
        server.putus = true
        ketuk("Kirim ke WA")
        tampak("Tidak tersambung. Cek internetmu, lalu coba lagi.")
        server.putus = false
        ketuk("Kirim ke WA")
        aturan.waitForIdle()
        val kirim = Shadows.shadowOf(konteks).nextStartedActivity.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        val isi = kirim.getStringExtra(Intent.EXTRA_TEXT)!!
        val kode = assertNotNull(u.menunggu(Cabang.PERTAMA)).kode
        assertEquals(
            "Halo Rina, kamu diajak memegang cabang Dago di Kedai Teduh di Kloply. Buka undangannya dari HP Android-mu:\n" +
                "https://go.kloply.cloud/join#$kode\n\nBerlaku sampai Sen 21\u00A0Des, 21.30\u00A0WITA, hanya untukmu.",
            isi,
        )
        assertEquals(kode, ambilUndangan(isi))
        tampak("Undangan belum diterima. Berlaku sampai Sen 21\u00A0Des, 21.30\u00A0WITA")
        potret("kepala-menunggu")
        // Undangan yang sama dikirim lagi.
        ketuk("Kirim lagi")
        aturan.waitForIdle()
        ketuk("Salin link")
        aturan.waitForIdle()
        assertEquals(kode, u.menunggu(Cabang.PERTAMA)?.kode)
        assertEquals(2, server.panggilan.count { it == "undangan_buat" })
        ketuk("Batalkan undangan")
        aturan.waitForIdle()
        tampak("Undangan untuk Rina dibatalkan")
        assertNull(u.menunggu(Cabang.PERTAMA))
        assertTrue(server.tempat.single().undangan.isEmpty())
    }

    private fun adaKepala(): Hp {
        val hp = Hp(server)
        runBlocking { hp.masuk(); hp.kirim(hp.berisi()) }
        server.tempat.single().run {
            anggota[RINA] = cabang
            sapaan[RINA] = "Rina" to "2026-12-12T03:00:00+00:00"
        }
        return hp
    }

    @Test fun pemilikMengeluarkanKepalaCabang() {
        bagian(adaKepala())
        tampak("Bergabung 12\u00A0Des")
        potret("kepala-daftar")
        ketuk("Keluarkan Rina")
        tampak("Keluarkan Rina dari cabang Dago?")
        potret("kepala-keluarkan")
        ketuk("Keluarkan")
        aturan.waitForIdle()
        tampak("Rina sudah dikeluarkan dari cabang Dago")
        tampak("Belum ada. Cabang ini kamu urus sendiri.")
        assertEquals(0, server.tempat.single().anggota.size)
    }

    @Test fun belumMasukAtauTanpaInternetAdaJalannya() {
        val hp = Hp(server)
        hp.berisi()
        var diminta = 0
        bagian(hp) { diminta++ }
        ketuk("Masuk")
        assertEquals(1, diminta)
        server.putus = false
        runBlocking { hp.masuk() }
        aturan.waitForIdle()
        tampak("Cabang ini belum sampai di server. Tunggu cadanganmu selesai terkirim, lalu coba lagi.")
        runBlocking { hp.kirim(hp.usaha()) }
        ketuk("Coba lagi")
        aturan.waitForIdle()
        tampak("Undang kepala cabang")
    }

    // ---------- Layar kecil, gelap, dan huruf besar ----------

    private fun potretTerima(nama: String, gelap: Boolean) {
        usahaDuaCabang(server)
        runBlocking { Hp(server).run { masuk(); berisi(); basis.close() } }
        titipan.undangan = KODE_UNDANGAN
        aplikasi(gelap)
        tunggu("Kedai Teduh mengajakmu")
        potret("undangan-terima-$nama")
        ketuk("Terima undangan")
        potret("undangan-ganti-$nama")
    }

    @Test @Config(sdk = [36], qualifiers = "w320dp-h640dp-night-xhdpi")
    fun terimaDiLayarKecilGelap() = potretTerima("320-gelap", true)

    @Test @Config(sdk = [36], qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun terimaHurufBesar() = potretTerima("320-huruf-200", false)

    private fun potretKepala(nama: String, gelap: Boolean) {
        bagian(adaKepala(), gelap)
        potret("kepala-daftar-$nama")
        aturan.onNodeWithText("Undang kepala cabang").performScrollTo().performClick()
        aturan.waitForIdle()
        aturan.onNodeWithContentDescription("Nama panggilan").performTextReplacement("Rina Kusumawardhani")
        potret("kepala-undang-$nama")
    }

    @Test @Config(sdk = [36], qualifiers = "w320dp-h640dp-night-xhdpi")
    fun mengundangDiLayarKecilGelap() = potretKepala("320-gelap", true)

    @Test @Config(sdk = [36], qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun mengundangHurufBesar() = potretKepala("320-huruf-200", false)
}
