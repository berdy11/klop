package app.kloply

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import app.kloply.layar.LayarMasuk
import app.kloply.layar.LayarPerkenalan
import app.kloply.tema.TemaKloply
import app.kloply.tema.latarCahaya
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class MasukTest {
    @get:Rule val aturan = createComposeRule()
    private val server = ServerTiruan()

    private fun ketuk(teks: String) = aturan.onNodeWithText(teks).performClick()

    private fun tampak(teks: String) = aturan.onNodeWithText(teks).assertIsDisplayed()

    private fun tunggu(teks: String) {
        aturan.waitUntil(5_000) { aturan.onAllNodesWithText(teks).fetchSemanticsNodes().isNotEmpty() }
        aturan.waitForIdle()
    }

    private fun email(isi: String) = aturan.onNodeWithContentDescription("Email").performTextReplacement(isi)

    private fun kode(isi: String) = aturan.onNodeWithContentDescription("Kode masuk, 6 angka").performTextReplacement(isi)

    private fun jumlahKode() = server.panggilan.count { it == "otp" }

    /** Akun yang sudah punya cadangan dari HP lama. */
    private fun adaCadangan() = runBlocking {
        Hp(server).run {
            masuk()
            kirim(berisi())
            tinggalkan()
        }
        server.panggilan.clear()
    }

    private fun buka(hp: Hp, u: Usaha) {
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        aturan.onNodeWithContentDescription("Lainnya").performClick()
        aturan.waitForIdle()
        assertEquals(u.cadangan, hp.cadangan)
    }

    private fun gulir(teks: String) = aturan.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(teks))

    private fun gulirHabis() = aturan.onNode(hasScrollToIndexAction()).performScrollToIndex(8)

    @Test fun gantiHpDariPerkenalanMengembalikanCatatan() {
        adaCadangan()
        val setelan = Setelan(DrafHp(RuntimeEnvironment.getApplication(), "setelan"))
        aturan.setContent { TemaKloply(false) { AplikasiKloply(setelan, server) } }
        ketuk("Ketuk untuk lanjut")
        ketuk("Sudah punya akun? Masuk")
        tampak("Masuk ke Kloply")
        // Yang kurang disebut, dan isiannya langsung bisa diketik.
        ketuk("Kirim kode masuk")
        tampak("Isi emailmu dulu")
        aturan.onNodeWithContentDescription("Email").assertIsFocused()
        email("nama@contoh")
        ketuk("Kirim kode masuk")
        tampak("Emailnya belum lengkap")
        assertEquals(0, jumlahKode())
        email("nama@contoh.id ")
        ketuk("Kirim kode masuk")
        tampak("6 angka yang dikirim ke\nnama@contoh.id")
        ketuk("Masuk")
        tampak("Isi 6 angka dari emailmu")
        kode("000000")
        ketuk("Masuk")
        tampak("Kodenya salah atau sudah lewat 10 menit. Cek lagi, atau kirim ulang.")
        kode("123456")
        ketuk("Masuk")
        tunggu("Catatan Kedai Teduh sudah kembali")
        aturan.onNodeWithText("Masukkan kode").assertDoesNotExist()
        aturan.onNodeWithContentDescription("Lainnya").performClick()
        tampak("Kedai Teduh")
        tampak("nama@contoh.id")
        assertEquals(0, server.panggilan.count { it == "kejadian_kirim" })
    }

    /**
     * Di HP sungguhan membuka lembar ini mengirim email, jadi papan ketiknya ditirukan: layarnya setinggi sisa di atas papan ketik,
     * yaitu 640 dp dikurangi 24 dp bilah status dan 260 dp papan ketik.
     */
    @Test @Config(sdk = [36], qualifiers = "w360dp-h356dp-xhdpi")
    fun kotakKodeTerlihatDiAtasPapanKetik() {
        val setelan = Setelan(DrafHp(RuntimeEnvironment.getApplication(), "setelan"))
        aturan.setContent { TemaKloply(false) { AplikasiKloply(setelan, server) } }
        // Layar sependek ini hanya untuk lembarnya; layar di belakangnya dilewati tanpa menyentuh letaknya.
        aturan.onNodeWithText("Ketuk untuk lanjut").performSemanticsAction(SemanticsActions.OnClick)
        aturan.onNodeWithText("Sudah punya akun? Masuk").performSemanticsAction(SemanticsActions.OnClick)
        email("nama@contoh.id")
        aturan.onNodeWithText("Kirim kode masuk").performSemanticsAction(SemanticsActions.OnClick)
        aturan.waitForIdle()
        val kotak = aturan.onNodeWithContentDescription("Kode masuk, 6 angka")
        val layar = (kotak.fetchSemanticsNode().root as ViewRootForTest).view
        aturan.runOnUiThread {
            val jenis = WindowInsetsCompat.Type.ime()
            ViewCompat.dispatchApplyWindowInsets(layar, WindowInsetsCompat.Builder().setInsets(jenis, Insets.of(0, 0, 0, 1)).setVisible(jenis, true).build())
        }
        aturan.waitForIdle()
        captureScreenRoboImage("build/tangkapan/masuk_kode_papan_ketik.png")
        // Keterangannya menyingkir, tanda papan ketiknya benar-benar terbaca oleh lembarnya.
        aturan.onNodeWithText("6 angka yang dikirim ke\nnama@contoh.id").assertDoesNotExist()
        kotak.assertIsFocused().assertIsDisplayed()
        // boundsInWindow terpotong bila sebagian kotaknya tertutup; size tidak.
        val simpul = kotak.fetchSemanticsNode()
        assertEquals(simpul.size.height.toFloat(), simpul.boundsInWindow.height, "kotaknya terpotong")
        aturan.onNodeWithText("Masuk").assertIsDisplayed()
        aturan.onNodeWithText("Tempel kode").assertIsDisplayed()
    }

    @Test fun akunBaruDariPerkenalanLanjutKePersiapan() {
        val setelan = Setelan(DrafHp(RuntimeEnvironment.getApplication(), "setelan"))
        aturan.setContent { TemaKloply(false) { AplikasiKloply(setelan, server) } }
        ketuk("Ketuk untuk lanjut")
        ketuk("Sudah punya akun? Masuk")
        aturan.onNodeWithContentDescription("Kembali").performClick()
        tampak("Mulai")
        ketuk("Sudah punya akun? Masuk")
        email("nama@contoh.id")
        ketuk("Kirim kode masuk")
        kode("123456")
        ketuk("Masuk")
        tunggu("Usahamu jenis apa?")
        assertEquals(0, server.tempat.size)
    }

    @Test fun kodeYangSamaTidakDimintaDuaKali() {
        val hp = Hp(server)
        val u = hp.berisi()
        buka(hp, u)
        ketuk("Akun")
        email("nama@contoh.id")
        val tahan = CompletableDeferred<Unit>()
        server.tahan = tahan
        ketuk("Kirim kode masuk")
        // Ketukan kedua selama menunggu tidak mengirim apa pun.
        ketuk("Mengirim kode…")
        aturan.mainClock.advanceTimeBy(10_500)
        tampak("Sinyalnya lambat. Tunggu sebentar, tidak perlu ditekan lagi.")
        tahan.complete(Unit)
        server.tahan = null
        tampak("Masukkan kode")
        assertEquals(1, jumlahKode())
        aturan.onNodeWithText("Kirim ulang dalam 60 detik").assertIsNotEnabled()
        // Menutup untuk membuka email, lalu kembali: kodenya tidak dikirim lagi.
        aturan.onNodeWithContentDescription("Tutup").performClick()
        ketuk("Kirim kode masuk")
        tampak("Masukkan kode")
        assertEquals(1, jumlahKode())
        hp.kini = hp.kini.plusSeconds(61)
        aturan.mainClock.advanceTimeBy(1_100)
        ketuk("Kirim ulang")
        assertEquals(2, jumlahKode())
        aturan.onNodeWithText("Kirim ulang dalam 60 detik").assertIsNotEnabled()
    }

    @Test fun kodeDitempelHanyaSaatDiminta() {
        val hp = Hp(server)
        val u = hp.berisi()
        buka(hp, u)
        ketuk("Akun")
        email("nama@contoh.id")
        ketuk("Kirim kode masuk")
        ketuk("Tempel kode")
        tampak("Belum ada kode yang disalin. Salin dulu dari emailmu.")
        val papan = RuntimeEnvironment.getApplication().getSystemService(ClipboardManager::class.java)
        papan.setPrimaryClip(ClipData.newPlainText(null, "Kode masuk Kloply: 123 456"))
        ketuk("Tempel kode")
        aturan.onNodeWithText("Belum ada kode yang disalin. Salin dulu dari emailmu.").assertDoesNotExist()
        ketuk("Masuk")
        tampak("Kamu sudah masuk. Catatan di HP ini ikut dicadangkan.")
        tampak("nama@contoh.id")
        assertTrue(hp.cadangan.akun.masuk)
    }

    @Test fun tanpaInternetMenjelaskanDanTidakMenghilangkanKetikan() {
        val hp = Hp(server)
        buka(hp, hp.berisi())
        ketuk("Akun")
        email("nama@contoh.id")
        server.putus = true
        ketuk("Kirim kode masuk")
        tampak("Tidak tersambung. Cek internetmu, lalu coba lagi.")
        aturan.onNodeWithText("Masukkan kode").assertDoesNotExist()
        server.putus = false
        ketuk("Kirim kode masuk")
        aturan.onNodeWithContentDescription("Kode masuk, 6 angka").performTextInput("123456")
        server.putus = true
        ketuk("Masuk")
        tampak("Tidak tersambung. Cek internetmu, lalu coba lagi.")
        server.putus = false
        ketuk("Masuk")
        tampak("Kamu sudah masuk. Catatan di HP ini ikut dicadangkan.")
    }

    @Test fun cadanganLamaDipilihDulu() {
        adaCadangan()
        val hp = Hp(server)
        val u = hp.berisi()
        u.setup.nama = "Warung Baru"
        buka(hp, u)
        ketuk("Akun")
        email("nama@contoh.id")
        ketuk("Kirim kode masuk")
        kode("123456")
        ketuk("Masuk")
        tampak("Pilih catatan yang dipakai")
        ketuk("Pakai ini")
        tampak("Pilih salah satu dulu")
        // Menutupnya tidak mengganti apa pun; pilihannya menunggu di Lainnya.
        aturan.onNodeWithContentDescription("Tutup").performClick()
        tampak("Kamu sudah masuk. Cadangannya menunggu pilihanmu di Lainnya.")
        assertEquals("Warung Baru", u.setup.nama)
        gulir("Cadangan otomatis")
        ketuk("Pilih dulu catatan yang dipakai")
        ketuk("Kedai Teduh")
        tampak("Catatan yang sekarang ada di HP ini diganti dan tidak bisa dikembalikan.")
        ketuk("Catatan di HP ini")
        aturan.onNodeWithText("Catatan yang sekarang ada di HP ini diganti dan tidak bisa dikembalikan.").assertDoesNotExist()
        ketuk("Pakai ini")
        aturan.onNodeWithText("Pilih catatan yang dipakai").assertDoesNotExist()
        assertEquals(KeadaanCadangan.BERES, hp.cadangan.keadaan)
        assertEquals(2, server.tempat.size)
        assertEquals("Warung Baru", hp.usaha().setup.nama)
    }

    @Test fun keadaanCadanganSelaluMenurutServer() {
        val hp = Hp(server)
        val u = hp.berisi()
        runBlocking { hp.masuk(); hp.kirim(u) }
        buka(hp, u)
        gulirHabis()
        tampak("Semua sudah terkirim. Terakhir 18\u00A0Des, 21.30\u00A0WITA")
        server.putus = true
        u.buku.tambah(JenisCatatan.BASI, "Gula aren cair", 1.0, "botol", null)
        runBlocking { hp.kirim(u) }
        ketuk("1 perubahan menunggu internet")
        tampak("Catatanmu aman di HP ini. Kloply mencoba lagi sendiri selama aplikasinya terbuka.")
        server.putus = false
        ketuk("Coba lagi")
        aturan.onNodeWithText("Coba lagi").assertDoesNotExist()
        aturan.onNodeWithContentDescription("Tutup").performClick()
        tampak("Semua sudah terkirim. Terakhir 18\u00A0Des, 21.30\u00A0WITA")
        server.sesiMati = true
        hp.kini = hp.kini.plusSeconds(7200)
        u.buku.tambah(JenisCatatan.BASI, "Gula aren cair", 1.0, "botol", null)
        runBlocking { hp.kirim(u) }
        ketuk("Berhenti. Masuk lagi untuk melanjutkan.")
        ketuk("Masuk")
        tampak("Masuk ke Kloply")
    }

    @Test fun keluarDanHapusAkunTidakMenyentuhCatatanDiHp() {
        val hp = Hp(server)
        val u = hp.berisi()
        runBlocking { hp.masuk(); hp.kirim(u) }
        val semula = u.untukCadangan()
        buka(hp, u)
        gulirHabis()
        ketuk("Keluar")
        ketuk("Batal")
        assertTrue(hp.cadangan.akun.masuk)
        ketuk("Keluar")
        aturan.onAllNodesWithText("Keluar")[1].performClick()
        tampak("Kamu sudah keluar. Catatan di HP ini tetap ada.")
        assertFalse(hp.cadangan.akun.masuk)
        assertEquals(1, server.tempat.size)

        runBlocking { hp.masuk() }
        aturan.waitForIdle()
        gulirHabis()
        ketuk("Hapus akun")
        server.putus = true
        aturan.onAllNodesWithText("Hapus akun")[1].performClick()
        tampak("Tidak tersambung. Cek internetmu, lalu coba lagi.")
        assertTrue(hp.cadangan.akun.masuk)
        server.putus = false
        aturan.onAllNodesWithText("Hapus akun")[1].performClick()
        aturan.waitForIdle()
        assertFalse(hp.cadangan.akun.masuk)
        assertEquals(0, server.tempat.size)
        assertEquals(semula, hp.usaha().untukCadangan())
        aturan.onNodeWithText("Hapus akun?").assertDoesNotExist()
    }

    @Test fun gantiEmailMemintaKodeDariKeduaAlamat() {
        val hp = Hp(server)
        val u = hp.berisi()
        runBlocking { hp.masuk(); hp.kirim(u) }
        val lama = hp.cadangan.akun.email!!
        buka(hp, u)
        fun isi(teks: String) = aturan.onNodeWithContentDescription("Email baru").performTextReplacement(teks)
        ketuk(lama)
        aturan.waitForIdle()
        isi(lama)
        ketuk("Kirim kode")
        tampak("Itu emailmu yang sekarang")
        isi("dipakai@contoh.id")
        ketuk("Kirim kode")
        tampak("Email ini sudah dipakai akun Kloply lain.")
        isi("baru@contoh.id")
        potretJendela("ganti-email")
        ketuk("Kirim kode")
        tampak("Kode dari email baru")
        kode("999999")
        ketuk("Lanjut")
        tampak("Kodenya salah atau sudah lewat 10 menit. Cek lagi, atau kirim ulang.")
        kode("111111")
        ketuk("Lanjut")
        tampak("Kode dari email lama")
        assertEquals(lama, hp.cadangan.akun.email)
        potretJendela("ganti-email-kode")

        // Ditutup di tengah jalan: kodenya masih bisa dimasukkan.
        aturan.onNodeWithContentDescription("Tutup").performClick()
        aturan.waitForIdle()
        ketuk("Buka lagi")
        tampak("Kode dari email lama")
        kode("222222")
        ketuk("Lanjut")
        aturan.waitForIdle()
        assertEquals("baru@contoh.id", hp.cadangan.akun.email)
        assertTrue(hp.cadangan.akun.masuk)
        tampak("Email akunmu sekarang baru@contoh.id")
    }

    @Test fun akunDitawarkanSetelahLaporanPertama() {
        val hp = Hp(server)
        val u = hp.berisi()
        val h = u.riwayat.terakhir!!
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        aturan.waitForIdle()
        aturan.onNodeWithText("Simpan cadangan catatanmu").assertDoesNotExist()
        u.riwayat.taruh(h.copy(id = "lama", sampai = h.sampai.minusDays(7), saat = h.saat.minusSeconds(7 * 86_400)))
        aturan.waitForIdle()
        gulir("Simpan cadangan catatanmu")
        potret("beranda-ajakan-akun")
        ketuk("Tidak usah")
        aturan.waitForIdle()
        aturan.onNodeWithText("Simpan cadangan catatanmu").assertDoesNotExist()
        assertTrue(u.setup.tanpaAkun)
    }

    @Test fun tanpaKunciServerAkunTidakDitawarkan() {
        val setelan = Setelan(DrafHp(RuntimeEnvironment.getApplication(), "setelan"))
        aturan.setContent { TemaKloply(false) { AplikasiKloply(setelan, null) } }
        ketuk("Ketuk untuk lanjut")
        tampak("Mulai")
        aturan.onNodeWithText("Sudah punya akun? Masuk").assertDoesNotExist()
    }

    private fun layarMasuk(gelap: Boolean = false) {
        val hp = Hp(server)
        val u = hp.berisi()
        aturan.setContent { TemaKloply(gelap) { LayarMasuk(hp.cadangan, u::untukCadangan, {}, kebijakan = true) {} } }
    }

    private fun potret(nama: String) {
        aturan.waitForIdle()
        aturan.terbaca("$nama")
        aturan.onRoot().captureRoboImage("build/tangkapan/$nama.png")
    }

    private fun potretJendela(nama: String) {
        aturan.waitForIdle()
        aturan.terbaca("$nama")
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    private fun sampaiKode() {
        email("nama@contoh.id")
        ketuk("Kirim kode masuk")
        tampak("Masukkan kode")
    }

    @Test fun potretPerkenalan() {
        aturan.setContent { TemaKloply(false) { LayarPerkenalan({}, {}, {}) } }
        potret("masuk-perkenalan")
    }

    @Test fun potretMasuk() { layarMasuk(); potret("masuk") }

    @Test fun potretMasukGelap() {
        layarMasuk(gelap = true)
        email("nama@contoh")
        ketuk("Kirim kode masuk")
        potret("masuk-gelap")
    }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun potretMasukKecil() { layarMasuk(); potret("masuk-320") }

    @Test @Config(qualifiers = "w320dp-h1100dp-xhdpi", fontScale = 2f)
    fun potretMasukHurufBesar() { layarMasuk(); potret("masuk-320-huruf-200") }

    @Test fun potretKode() { layarMasuk(); sampaiKode(); kode("123"); potretJendela("masuk-kode") }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun potretKodeSalahGelap() {
        layarMasuk(gelap = true)
        sampaiKode()
        kode("000000")
        ketuk("Masuk")
        potretJendela("masuk-kode-salah-gelap-320")
    }

    @Test @Config(qualifiers = "w320dp-h1000dp-xhdpi", fontScale = 2f)
    fun potretKodeHurufBesar() { layarMasuk(); sampaiKode(); kode("123456"); potretJendela("masuk-kode-huruf-200") }

    @Test fun potretPilih() {
        adaCadangan()
        layarMasuk()
        sampaiKode()
        kode("123456")
        ketuk("Masuk")
        ketuk("Kedai Teduh")
        potretJendela("masuk-pilih")
    }

    private fun lainnya(masuk: Boolean): Hp {
        val hp = Hp(server)
        val u = hp.berisi()
        if (masuk) runBlocking { hp.masuk(); hp.kirim(u) }
        aturan.setContent {
            TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { KerangkaTab(Tab.LAINNYA, u, SnackbarHostState(), {}, {}, {}, {}) {} } }
        }
        return hp
    }

    @Test @Config(qualifiers = "w360dp-h1500dp-xhdpi")
    fun potretLainnyaMasuk() { lainnya(true); potret("masuk-lainnya") }

    @Test @Config(qualifiers = "w360dp-h1400dp-xhdpi")
    fun potretLainnyaBelumMasuk() { lainnya(false); potret("masuk-lainnya-belum") }

    @Test fun potretCadangan() {
        lainnya(false)
        gulir("Cadangan otomatis")
        ketuk("Cadangan otomatis")
        potretJendela("masuk-cadangan")
    }

    @Test fun potretHapusAkun() {
        lainnya(true)
        gulirHabis()
        ketuk("Hapus akun")
        potretJendela("masuk-hapus-akun")
    }
}
