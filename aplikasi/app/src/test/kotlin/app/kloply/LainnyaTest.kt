package app.kloply

import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Looper
import android.os.VibrationAttributes
import android.os.Vibrator
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.core.view.WindowCompat
import app.kloply.layar.LayarLainnya
import app.kloply.layar.LembarMasukkan
import app.kloply.layar.sambungBaris
import app.kloply.mesin.Rentang
import app.kloply.mesin.tulisExcel
import app.kloply.tema.Kloply
import app.kloply.tema.TemaKloply
import app.kloply.tema.latarCahaya
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private val konteks get() = RuntimeEnvironment.getApplication()
private val zona = ZoneId.of("Asia/Makassar")
// Jumat 18 Des 2026, 21.30 WITA.
private val saat = Instant.parse("2026-12-18T13:30:00Z")

private fun setelan() = Setelan(DrafHp(konteks, "setelan"))

/** Dibuat lagi dari simpanan yang sama, seperti saat aplikasinya dibuka lagi. */
private fun usaha(): Usaha {
    val basis = BasisData(konteks)
    val buku = BukuCatatan(basis) { saat }
    val jual = BukuPenjualan(basis, DrafHp(konteks), zona) { saat }
    val daftar = DaftarMenu(basis, buku, jual::pernah)
    val setup = SetupAwal(DrafHp(konteks, "setup"))
    val riwayat = BukuHitungan(basis, zona, { setup.jam }) { saat }
    return Usaha(HitunganStok(SimpananHp(konteks)) { bahanHitung(daftar, riwayat) }, buku, daftar, jual, riwayat, setup, setelan(), tambahan = BukuTambahan(basis),
        isiHp = IsiHp(basis, DrafHp(konteks, "setup"), setelan(), {
            val hitungan = SimpananHp(konteks)
            val lama = hitungan.baca()
            hitungan.kosongkan();
            { lama.forEach { (id, n) -> hitungan.tulis(id, n) } }
        }, Dispatchers.Unconfined))
}

private fun siap(nama: String = "Kedai Teduh") = usaha().apply {
    setup.kenal = true
    setup.jenis = JenisUsaha.KOPI
    setup.nama = nama
    setup.jam = LocalTime.of(21, 30)
    setup.pasangContoh(daftar)
    setup.selesai = true
}

/** Satu belanja, satu bahan terbuang, satu penjualan, dan satu hitungan. */
private fun Usaha.berisi() = apply {
    buku.tambah(JenisCatatan.BELANJA, "Susu UHT full cream", 6.0, "kotak", 111_000, saat.minusSeconds(7200))
    buku.tambah(JenisCatatan.BASI, "Susu UHT full cream", 0.5, "kotak", null, saat.minusSeconds(3600))
    val kopi = daftar.cariMenu("Kopi susu gula aren")!!
    jual.simpan(jual.baru(Rentang(LocalDate.of(2026, 12, 18)), listOf(Terjual(kopi.id, kopi.nama, 45, 18_000))), emptyList())
    hitungan[hitungan.bahan.first()] = 2.5
    riwayat.kirim(hitungan, LocalDate.of(2026, 12, 18))
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class LainnyaTest {
    @get:Rule val aturan = aturanLayar()

    private fun buka(u: Usaha) {
        aturan.setContent { TemaKloply(false, getar = { u.setelan.getar }) { AlurUtama(u) } }
        aturan.onNodeWithContentDescription("Lainnya").performClick()
    }

    private fun ketuk(teks: String) = aturan.onNodeWithText(teks).performClick()

    private fun gulir(teks: String) = aturan.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(teks))

    /** Sampai habis, supaya baris bawah tidak tertutup bilah menu saat diketuk. */
    private fun gulirHabis() = aturan.onNode(hasScrollToIndexAction()).performScrollToIndex(8)

    /** Judul bagian Data di atas, jadi barisnya terlihat walau bagian Tentang memanjang. */
    private fun gulirData() = aturan.onNode(hasScrollToIndexAction()).performScrollToIndex(4)

    private fun tampak(teks: String) {
        gulir(teks)
        aturan.onNodeWithText(teks).assertIsDisplayed()
    }

    private fun sakelar(nama: String) = aturan.onNode(hasText(nama) and isToggleable())

    @Test fun namaDigantiLaluDiurungkan() {
        val u = siap()
        buka(u)
        ketuk("Kedai Teduh")
        val isian = aturan.onNodeWithContentDescription("Nama usaha")
        isian.performTextReplacement(" ")
        ketuk("Simpan")
        // Kosong tidak tersimpan, dan yang kurang disebut.
        aturan.onNodeWithText("Isi nama usahamu dulu").assertIsDisplayed()
        isian.performTextReplacement("Kedai Senja ")
        ketuk("Simpan")
        assertEquals("Kedai Senja", usaha().setup.nama)
        aturan.onNodeWithText("Nama usaha jadi Kedai Senja").assertIsDisplayed()
        ketuk("Urungkan")
        aturan.waitForIdle()
        assertEquals("Kedai Teduh", usaha().setup.nama)
    }

    @Test fun lembarTertutupSebelumDisimpanBisaDibukaLagi() {
        val u = siap()
        buka(u)
        ketuk("Kedai Teduh")
        aturan.onNodeWithContentDescription("Nama usaha").performTextReplacement("Kedai Senja")
        aturan.onNodeWithContentDescription("Tutup").performClick()
        assertEquals("Kedai Teduh", u.setup.nama)
        ketuk("Buka lagi")
        aturan.onNodeWithText("Kedai Senja").assertIsDisplayed()
        ketuk("Simpan")
        assertEquals("Kedai Senja", u.setup.nama)
    }

    @Test fun jenisDigantiHanyaMengubahMenuContoh() {
        val u = siap()
        val sendiri = u.daftar.tambahMenu("Es jeruk", Kelompok.NON_KOPI, 10_000)
        val semula = u.daftar.menu
        val bahanSemula = u.daftar.bahan.toSet()
        buka(u)
        ketuk("Kedai kopi")
        aturan.onNodeWithText("Bakeri").performScrollTo().performClick()
        aturan.onNodeWithText("Menu contoh yang belum kamu ubah ikut diganti.").performScrollTo().assertIsDisplayed()
        ketuk("Simpan")
        aturan.onNodeWithText("Jenis usaha diganti: Bakeri").assertIsDisplayed()
        assertEquals(JenisUsaha.BAKERI, u.setup.jenis)
        assertNotNull(u.daftar.cariMenu("Donat gula"))
        assertNull(u.daftar.cariMenu("Cafe latte"))
        assertNotNull(u.daftar.menu(sendiri.id))

        ketuk("Urungkan")
        aturan.waitForIdle()
        val lagi = usaha()
        assertEquals(JenisUsaha.KOPI, lagi.setup.jenis)
        assertEquals("kopi", lagi.setup.terpasang)
        assertEquals(semula.toSet(), lagi.daftar.menu.toSet())
        assertEquals(bahanSemula, lagi.daftar.bahan.toSet())
    }

    @Test fun jenisSendiriHarusDitulisDanTidakMemasangContohLagi() {
        val u = siap()
        u.daftar.hapusContoh()
        u.daftar.tambahMenu("Teh tarik", Kelompok.NON_KOPI, 12_000)
        buka(u)
        ketuk("Kedai kopi")
        aturan.onNodeWithText("Jenis lain").performScrollTo().performClick()
        ketuk("Simpan")
        aturan.onNodeWithText("Tulis jenis usahamu dulu").assertIsDisplayed()
        aturan.onNodeWithContentDescription("Jenis usahamu").performScrollTo().performTextReplacement("Kedai teh")
        ketuk("Simpan")
        aturan.onNodeWithText("Kedai teh").assertIsDisplayed()
        assertEquals(listOf("Teh tarik"), u.daftar.menu.map { it.nama })
        // Contoh yang sudah dihapus pengguna tidak muncul lagi hanya karena jenisnya diganti.
        u.setup.gantiJenis(JenisUsaha.KAFE, "", u.daftar)
        assertEquals(listOf("Teh tarik"), u.daftar.menu.map { it.nama })
        assertEquals("", u.setup.jenisLain)
    }

    @Test fun jamHitungMengubahJadwalBerikutnya() {
        val u = siap().berisi()
        buka(u)
        aturan.onNodeWithText("Setiap Jumat, 21.30\u00A0WITA").performClick()
        aturan.onNodeWithContentDescription("Jam").performSemanticsAction(SemanticsActions.SetProgress) { it(8f) }
        aturan.onNodeWithContentDescription("Menit").performSemanticsAction(SemanticsActions.SetProgress) { it(0f) }
        aturan.waitForIdle()
        ketuk("Simpan")
        // Hitungan pagi mencakup penjualan sampai kemarin, jadi harinya bergeser satu.
        aturan.onNodeWithText("Setiap Sabtu, 08.00\u00A0WITA").assertIsDisplayed()
        assertEquals(LocalTime.of(8, 0), usaha().setup.jam)
        ketuk("Urungkan")
        aturan.waitForIdle()
        aturan.onNodeWithText("Setiap Jumat, 21.30\u00A0WITA").assertIsDisplayed()
    }

    @Test fun batasSelisihBerlakuDiLaporan() {
        val u = siap()
        buka(u)
        ketuk("Rp25.000, angka awal dari Kloply")
        val isian = aturan.onNodeWithContentDescription("Batas per laporan")
        // Tempelan yang bukan uang ditolak, dan isinya tetap.
        isian.performTextReplacement("banyak")
        isian.assertTextEquals("Rp25.000")
        isian.performTextReplacement("")
        ketuk("Simpan")
        aturan.onNodeWithText("Isi batasnya dulu").assertIsDisplayed()
        isian.performTextReplacement("0")
        aturan.onNodeWithText("Batasnya belum boleh 0").assertIsDisplayed()
        isian.performTextReplacement("50")
        ketuk("Maksudnya Rp50.000?")
        ketuk("Simpan")
        aturan.onNodeWithText("Rp50.000 per laporan").assertIsDisplayed()
        assertEquals(50_000, usaha().setelan.aturan.batasRp)
        ketuk("Rp50.000 per laporan")
        ketuk("Pakai angka awal, Rp25.000")
        ketuk("Simpan")
        assertEquals(Setelan.BATAS_AWAL, usaha().setelan.batasRp)
    }

    @Test fun modeDanSakelarTersimpan() {
        val u = siap()
        buka(u)
        // Judul bagiannya di atas, supaya sakelar terakhirnya tidak tertutup bilah menu.
        aturan.onNode(hasScrollToIndexAction()).performScrollToIndex(2)
        sakelar("Mode gelap").assertIsOff().performClick().assertIsOn()
        aturan.onNodeWithText("tampilan gelap", substring = true).assertIsDisplayed()
        sakelar("Suara").assertIsOn().performClick().assertIsOff()
        sakelar("Kurangi animasi").assertIsOff().performClick().assertIsOn()
        sakelar("Getaran").assertIsOn().performClick().assertIsOff()
        sakelar("Efek kaca").assertIsOn().performClick().assertIsOff()
        aturan.onNodeWithText("kartu berwarna polos", substring = true).assertIsDisplayed()
        setelan().run {
            assertEquals(ModeTampilan.GELAP, mode)
            assertFalse(suara)
            assertTrue(kurangiGerak)
            assertEquals(PilihanGetar.MATI, getar)
            assertFalse(kaca)
        }
    }

    @Test fun terangSampaiPenggunaMemilihGelap() {
        assertEquals(ModeTampilan.TERANG, setelan().mode)
        assertTrue(setelan().suara)
        // Pilihan dari versi yang masih punya "Ikuti HP".
        DrafHp(konteks, "setelan").tulis(mapOf("mode" to "ikut"))
        assertEquals(ModeTampilan.TERANG, setelan().mode)
        setelan().mode = ModeTampilan.GELAP
        assertEquals(ModeTampilan.GELAP, setelan().mode)
    }

    /** Gerakan yang dimatikan di HP tidak bisa dihidupkan dari sini. */
    @Test fun animasiYangDimatikanDiHpTetapMati() {
        Settings.Global.putFloat(konteks.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        buka(siap())
        gulir("Efek kaca")
        sakelar("Kurangi animasi").assertIsOn().assertIsNotEnabled()
        aturan.onNodeWithText("mengikuti pengaturan HP", substring = true).assertIsDisplayed()
        assertFalse(setelan().kurangiGerak)
    }

    /** Sakelarnya menyala, tetapi HP-nya sendiri yang diam: sebabnya ditulis. */
    @Test fun hpYangDiamMenyebutSebabnya() {
        konteks.getSystemService(AudioManager::class.java).ringerMode = AudioManager.RINGER_MODE_VIBRATE
        Settings.System.putInt(konteks.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 0)
        buka(siap())
        gulir("Efek kaca")
        aturan.onNodeWithText("HP-mu sedang mode getar", substring = true).assertIsDisplayed()
        sakelar("Getaran").assertIsOff()
        aturan.onNodeWithText("mengikuti pengaturan HP", substring = true).assertIsDisplayed()
        // Dinyalakan sendiri: berlaku walau getar sentuhan HP-nya mati, dan langsung terasa di sakelarnya.
        val motor = shadowOf(konteks.getSystemService(Vibrator::class.java))
        assertNull(motor.vibrationAttributesFromLastVibration)
        sakelar("Getaran").performClick().assertIsOn()
        assertEquals(VibrationAttributes.USAGE_MEDIA, (motor.vibrationAttributesFromLastVibration as VibrationAttributes).usage)
        aturan.onNodeWithText("getar halus saat ada aksi", substring = true).assertIsDisplayed()
        sakelar("Suara").performClick()
        aturan.onNodeWithText("aplikasi tanpa bunyi", substring = true).assertIsDisplayed()
    }

    @Test fun getaranTidakDitawarkanBilaHpTidakPunya() {
        shadowOf(konteks.getSystemService(Vibrator::class.java)).setHasVibrator(false)
        buka(siap())
        gulir("Efek kaca")
        aturan.onNodeWithText("Getaran").assertDoesNotExist()
        aturan.onNodeWithText("Kurangi animasi").assertExists()
    }

    @Test fun eksporDibagikanSebagaiFileExcel() {
        lupakanLetakBerkas()
        val u = siap("Kedai \"Teduh\" / Dago").berisi()
        buka(u)
        gulirData()
        ketuk("Ekspor data")
        ketuk("Bagikan file")
        var dibuka: Intent? = null
        aturan.waitUntil(10_000) { shadowOf(konteks).nextStartedActivity?.also { dibuka = it } != null }
        val kirim = dibuka!!.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        assertEquals(Intent.ACTION_SEND, kirim.action)
        assertEquals(JENIS_EXCEL, kirim.type)
        assertTrue(kirim.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertEquals("content://${konteks.packageName}.berkas/ekspor/Kloply%20Kedai%20Teduh%20Dago%202026-12-18.xlsx", kirim.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java).toString())
        aturan.waitForIdle()
        aturan.onNodeWithText("Bagikan file").assertDoesNotExist()

        val berkas = File(konteks.cacheDir, "ekspor").listFiles()!!.single()
        berkas.copyTo(File("build/tangkapan/ekspor.xlsx").apply { parentFile!!.mkdirs() }, overwrite = true)
        ZipFile(berkas).use { z ->
            fun lembar(n: Int) = z.getInputStream(z.getEntry("xl/worksheets/sheet$n.xml")).reader().readText()
            assertTrue(">Espresso blend<" in lembar(1) && "<v>2.5</v>" in lembar(1))
            assertTrue(">Belanja<" in lembar(2) && ">Basi<" in lembar(2) && "<v>111000</v>" in lembar(2))
            assertTrue(">Kopi susu gula aren<" in lembar(3) && "<v>45</v>" in lembar(3))
            assertTrue(">Contoh dari Kloply<" in lembar(4))
            // Harga susu dari belanja pengguna (Rp111.000 untuk 6 kotak), jadi bukan contoh lagi.
            val susu = lembar(5).split("<row ").single { ">Susu UHT full cream<" in it }
            assertTrue("<v>18500</v>" in susu && "Contoh dari Kloply" !in susu, susu)
        }
    }

    @Test fun eksporMengembalikanSemuaIsiHp() = runBlocking {
        val u = siap().berisi()
        val asal = u.untukCadangan()
        val file = ByteArrayOutputStream().also { tulisExcel(Ekspor(u).tabel(konteks.resources), it) }.toByteArray()
        // HP lain dengan catatan lain.
        u.buku.tambah(JenisCatatan.BELANJA, "Es krim", 1.0, "ember", 50_000, saat)
        u.setup.nama = "Warung lain"
        val lain = u.untukCadangan()
        val dibuka = (bukaEkspor(file.inputStream()) as HasilBuka.Siap).file
        // Hitungan yang baru sebagian.
        val rak = u.hitungan.bahan.first()
        u.hitungan[rak] = 2.5
        assertEquals(saat, dibuka.dibuat)
        assertEquals(asal.butir().map { it.sidik }.toSet(), dibuka.isi.butir().map { it.sidik }.toSet())
        u.isiHp!!.ganti(dibuka.isi, lain)
        assertEquals(1, u.isiHp!!.diganti)
        val kini = usaha()
        assertEquals("Kedai Teduh", kini.setup.nama)
        assertEquals(asal.butir().map { it.sidik }.toSet(), kini.untukCadangan().butir().map { it.sidik }.toSet())
        assertEquals(0, kini.hitungan.terisi)
        // Diurungkan: isi yang tadi kembali, termasuk hitungan yang belum selesai.
        u.isiHp!!.ganti(lain, null)
        assertEquals(2.5, SimpananHp(konteks).baca()[rak.id])
        assertEquals(lain.butir().map { it.sidik }.toSet(), usaha().untukCadangan().butir().map { it.sidik }.toSet())
        assertTrue(bukaEkspor("nama,harga".byteInputStream()) is HasilBuka.Gagal)
    }

    private fun potretMasukkan(nama: String, u: Usaha, hasil: (Usaha) -> HasilBuka?) {
        aturan.setContent { TemaKloply(false) { LembarMasukkan(u, hasil(u), {}) {} } }
        aturan.waitForIdle()
        aturan.terbaca("$nama")
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    @Test fun potretMasukkanFile() = potretMasukkan("lainnya-masukkan", siap().berisi()) { HasilBuka.Siap(IsiFile(saat.minusSeconds(400_000), it.untukCadangan())) }

    @Test @Config(qualifiers = "w320dp-h1200dp-xhdpi", fontScale = 2f)
    fun potretMasukkanFileHurufBesar() =
        potretMasukkan("lainnya-masukkan-320-huruf-200", siap().berisi()) { HasilBuka.Siap(IsiFile(saat.minusSeconds(400_000), it.untukCadangan())) }

    @Test fun potretMasukkanBukan() = potretMasukkan("lainnya-masukkan-gagal", siap().berisi()) { HasilBuka.Gagal(R.string.masukkan_bukan) }

    @Test @Config(qualifiers = "w360dp-h2200dp-xhdpi")
    fun masalahDikirimLewatWhatsAppTanpaCatatan() {
        val u = siap().berisi()
        aturan.setContent { TemaKloply(false) { LayarLainnya(u, SnackbarHostState(), PaddingValues(), {}, bantuan = "628000000000") } }
        ketuk("Kirim masalah")
        val alamat = shadowOf(konteks).nextStartedActivity.data!!
        assertEquals("wa.me/628000000000", alamat.host + alamat.path)
        assertTrue(alamat.getQueryParameter("text")!!.startsWith("Halo Kloply, saya mau lapor masalah:"))
        assertFalse("Kedai Teduh" in alamat.toString())
    }

    @Test @Config(qualifiers = "w360dp-h2200dp-xhdpi")
    fun kebijakanDanSyaratDibukaDiBrowser() {
        aturan.setContent { TemaKloply(false) { LayarLainnya(siap(), SnackbarHostState(), PaddingValues(), {}, bantuan = "628000000000", kebijakan = true) } }
        aturan.terbaca("lainnya-kebijakan")
        aturan.onRoot().captureRoboImage("build/tangkapan/lainnya-kebijakan.png")
        ketuk("Kebijakan privasi")
        assertEquals("https://go.kloply.cloud/privacy", shadowOf(konteks).nextStartedActivity.dataString)
        ketuk("Syarat pemakaian")
        assertEquals("https://go.kloply.cloud/terms", shadowOf(konteks).nextStartedActivity.dataString)
    }

    @Test @Config(qualifiers = "w360dp-h2200dp-xhdpi")
    fun kebijakanTidakTampilSebelumHalamannyaTerbit() {
        aturan.setContent { TemaKloply(false) { LayarLainnya(siap(), SnackbarHostState(), PaddingValues(), {}, kebijakan = false) } }
        aturan.onNodeWithText("Kebijakan privasi").assertDoesNotExist()
        aturan.onNodeWithText("Syarat pemakaian").assertDoesNotExist()
    }

    @Test fun lisensiBisaDibaca() {
        buka(siap())
        gulirHabis()
        ketuk("Tentang Kloply")
        ketuk("Phosphor Icons")
        aturan.onNodeWithText("Copyright (c) 2023 Phosphor Icons", substring = true).assertIsDisplayed()
        ketuk("Kembali")
        aturan.onNodeWithText("Inter").assertIsDisplayed()
    }

    @Test fun barisLisensiDisambungTanpaMengubahKata() {
        val teks = sequenceOf(
            "-----------", "LISENSI", "-----------", "PEMBUKA", "Kalimat ini dipotong di tengah karena lebarnya hanya", "tujuh puluh huruf.", "",
            "Baris terakhir paragraf ini lebih panjang dari lima puluh huruf.", "", "", "Akhir",
        )
        assertEquals(
            "LISENSI\n\nPEMBUKA\nKalimat ini dipotong di tengah karena lebarnya hanya tujuh puluh huruf.\n\n" +
                "Baris terakhir paragraf ini lebih panjang dari lima puluh huruf.\n\nAkhir",
            sambungBaris(teks),
        )
    }

    @Test fun penggunaLamaTanpaPersiapanTetapBisaMengisi() {
        val u = usaha().apply { setup.selesai = true }
        buka(u)
        tampak("Belum dipilih")
        aturan.onNodeWithText("Nama usaha").performClick()
        aturan.onNodeWithContentDescription("Nama usaha").performTextReplacement("Kedai Teduh")
        ketuk("Simpan")
        aturan.onNodeWithText("Kedai Teduh").assertIsDisplayed()
    }

    private fun potret(nama: String, u: Usaha, gelap: Boolean = false, kaca: Boolean = true) {
        aturan.setContent {
            TemaKloply(gelap, kaca) {
                Box(Modifier.fillMaxSize().latarCahaya()) { KerangkaTab(Tab.LAINNYA, u, SnackbarHostState(), {}, {}, {}, {}) {} }
            }
        }
        aturan.terbaca("$nama")
        aturan.onRoot().captureRoboImage("build/tangkapan/$nama.png")
    }

    private fun potretLembar(nama: String, u: Usaha, baris: String, lanjut: () -> Unit = {}) {
        buka(u)
        if (baris == "Ekspor data") gulirData() else if (baris == "Tentang Kloply") gulirHabis()
        ketuk(baris)
        lanjut()
        aturan.onNodeWithContentDescription("Tutup").assertExists()
        aturan.terbaca("$nama")
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    @Test @Config(qualifiers = "w360dp-h1250dp-xhdpi")
    fun potretLainnya() = potret("lainnya", siap().berisi())

    @Test @Config(qualifiers = "w360dp-h1250dp-xhdpi")
    fun potretLainnyaGelap() = potret("lainnya-gelap", siap().berisi().apply { setelan.mode = ModeTampilan.GELAP; setelan.kurangiGerak = true }, gelap = true)

    @Test @Config(qualifiers = "w320dp-h1250dp-xhdpi")
    fun potretLainnyaPolos() = potret("lainnya-polos-320", siap("Warung Nasi Rendang Bu Hajah Rosmiati Pasar Raya").apply { setelan.kaca = false }, kaca = false)

    @Test @Config(qualifiers = "w320dp-h2300dp-xhdpi", fontScale = 2f)
    fun potretLainnyaHurufBesar() = potret("lainnya-320-huruf-200", siap())

    @Test @Config(qualifiers = "w800dp-h1100dp-xhdpi")
    fun potretLainnyaLebar() = potret("lainnya-lebar", siap())

    @Test fun potretJenis() = potretLembar("lainnya-jenis", siap(), "Jenis usaha") { aturan.onNodeWithText("Bakeri").performScrollTo().performClick() }

    @Test fun potretBatas() = potretLembar("lainnya-batas", siap(), "Batas selisih besar") {
        aturan.onNodeWithContentDescription("Batas per laporan").performTextReplacement("50")
    }

    @Test fun potretEkspor() = potretLembar("lainnya-ekspor", siap().berisi(), "Ekspor data")

    @Test @Config(qualifiers = "w320dp-h800dp-xhdpi", fontScale = 2f)
    fun potretEksporHurufBesar() = potretLembar("lainnya-ekspor-huruf-200", siap().berisi(), "Ekspor data")

    @Test fun potretTentang() = potretLembar("lainnya-tentang", siap(), "Tentang Kloply")

    @Test fun potretLisensi() = potretLembar("lainnya-lisensi", siap(), "Tentang Kloply") { ketuk("Inter") }

    @Test fun potretBerandaPolos() {
        val u = siap()
        aturan.setContent {
            TemaKloply(false, kaca = false) {
                Box(Modifier.fillMaxSize().latarCahaya()) { KerangkaTab(Tab.BERANDA, u, SnackbarHostState(), {}, {}, {}, {}, LocalTime.of(20, 0)) {} }
            }
        }
        aturan.terbaca("beranda-polos")
        aturan.onRoot().captureRoboImage("build/tangkapan/beranda-polos.png")
    }
}

/**
 * Setelan yang bekerja di luar isi layar: tema, skala gerak, dan ikon bilah sistem. Tanpa aturan uji Compose, seperti di HP.
 * instrumentedPackages memberinya ruang uji sendiri: antrean gambar Compose disimpan statis, dan yang tertinggal dari uji lain
 * di ruang yang sama membuat layarnya tidak pernah digambar ulang.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi", instrumentedPackages = ["app.kloply.ruang_sendiri"])
class TampilanTest {
    @get:Rule val bahasa = BahasaUji()

    private fun tunggu() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(300))

    @Test fun modeDanGerakLangsungBerlakuDiLayarSungguhan() {
        val s = setelan().apply { mode = ModeTampilan.GELAP }
        var gelap: Boolean? = null
        var gerak: MotionDurationScale? = null
        Robolectric.buildActivity(ComponentActivity::class.java).use { pengendali ->
            pengendali.create()
            pengendali.get().tampilkan(s) {
                val kini = Kloply.warna.gelap
                val lingkup = rememberCoroutineScope()
                SideEffect {
                    gelap = kini
                    gerak = lingkup.coroutineContext[MotionDurationScale]
                }
            }
            pengendali.start().resume().visible()
            tunggu()
            val jendela = pengendali.get().window
            val bilah = WindowCompat.getInsetsController(jendela, jendela.decorView)
            assertEquals(true, gelap)
            assertFalse(bilah.isAppearanceLightStatusBars)
            assertEquals(1f, gerak!!.scaleFactor)
            s.kurangiGerak = true
            assertEquals(0f, gerak!!.scaleFactor)
            s.mode = ModeTampilan.TERANG
            tunggu()
            assertEquals(false, gelap)
            // Latar terang memakai ikon bilah sistem yang gelap.
            assertTrue(bilah.isAppearanceLightStatusBars)
        }
        // Di uji yang sama, supaya tidak mewarisi antrean uji lain.
        Robolectric.buildActivity(MainActivity::class.java).use {
            it.setup()
            tunggu()
            assertFalse(it.get().isFinishing)
        }
    }
}
