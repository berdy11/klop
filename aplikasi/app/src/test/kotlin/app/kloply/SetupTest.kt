package app.kloply

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import app.kloply.layar.LayarSetup
import app.kloply.mesin.Rentang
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
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Persiapan pengguna baru, dengan basis data dan simpanan yang sebenarnya. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class SetupTest {
    @get:Rule val aturan = createComposeRule()

    private val konteks get() = RuntimeEnvironment.getApplication()
    private val zona = ZoneId.of("Asia/Makassar")
    // Jumat 18 Des 2026, 20.00 WITA.
    private val saat = Instant.parse("2026-12-18T12:00:00Z")
    private val minggu = Rentang(LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 18))

    private fun setelan() = Setelan(DrafHp(konteks, "setelan"))

    /** Dibuat lagi dari simpanan yang sama, seperti saat aplikasinya dibuka lagi. */
    private fun usaha(): Usaha {
        val basis = BasisData(konteks)
        val buku = BukuCatatan(basis) { saat }
        val jual = BukuPenjualan(basis, DrafHp(konteks), zona) { saat }
        val daftar = DaftarMenu(basis, buku, jual::pernah)
        val setup = SetupAwal(DrafHp(konteks, "setup"))
        val riwayat = BukuHitungan(basis, zona, { setup.jam }) { saat }
        return Usaha(HitunganStok(SimpananHp(konteks)) { bahanHitung(daftar, riwayat) }, buku, daftar, jual, riwayat, setup, setelan())
            .also(setup::sesuaikan)
    }

    /** Persiapan sampai langkah tertentu, tanpa mengetuk layarnya. */
    private fun sampai(langkah: LangkahSetup, jenis: JenisUsaha = JenisUsaha.KOPI, terjual: Map<String, Long> = emptyMap()) = usaha().apply {
        setup.kenal = true
        setup.jenis = jenis
        setup.nama = "Kedai Teduh"
        setup.jam = LocalTime.of(22, 0)
        setup.pasangContoh(daftar)
        if (terjual.isNotEmpty()) {
            val p = jual.baru(minggu, terjual.map { (n, q) -> daftar.cariMenu(n)!!.let { Terjual(it.id, it.nama, q, it.hargaJual) } })
            jual.simpan(p, emptyList())
            setup.jualId = p.id
            setup.tanpaPenjualan = false
        }
        setup.menuId = setup.menu(this)?.id
        setup.langkah = langkah
    }

    private fun Usaha.harga(vararg isi: Pair<String, Long>) = apply {
        isi.forEach { (n, rp) -> daftar.cariBahan(n)!!.let { daftar.ubahHarga(it, it.kemasan, it.isi, rp) } }
    }

    private val laku = mapOf("Kopi susu gula aren" to 312L, "Cafe latte" to 145L, "Matcha latte" to 20L)

    private fun buka(u: Usaha) = aturan.setContent { TemaKloply(false) { AlurUtama(u) } }

    private fun ketuk(teks: String) = aturan.onNodeWithText(teks).performClick()

    private fun gulirKetuk(teks: String) = aturan.onNodeWithText(teks).performScrollTo().performClick()

    private fun tampak(teks: String) = aturan.onNodeWithText(teks).performScrollTo().assertIsDisplayed()

    @Test fun dariPerkenalanSampaiHitunganPertama() {
        aturan.setContent { TemaKloply(false) { AplikasiKloply(setelan()) } }
        ketuk("Ketuk untuk lanjut")
        ketuk("Mulai")
        // Tombolnya menyebut satu hal yang kurang, dan ikut berganti.
        aturan.onNodeWithText("Pilih jenis usahamu dulu").assertIsDisplayed()
        ketuk("Lanjut")
        aturan.onNodeWithText("Usahamu jenis apa?").assertIsDisplayed()
        gulirKetuk("Kedai kopi")
        // Nama dan jam boleh kosong, jadi tidak ada lagi yang disebut kurang.
        aturan.onNodeWithText("Pilih jenis usahamu dulu").assertDoesNotExist()
        aturan.onNodeWithText("Nama dan jam di bawah ini boleh diisi nanti.").performScrollTo().assertIsDisplayed()
        aturan.onNodeWithContentDescription("Nama usaha").performScrollTo().performTextReplacement("Kedai Teduh")
        gulirKetuk("Pilih jam")
        aturan.onNodeWithContentDescription("Jam").performSemanticsAction(SemanticsActions.SetProgress) { it(21f) }
        aturan.onNodeWithContentDescription("Menit").performSemanticsAction(SemanticsActions.SetProgress) { it(6f) }
        aturan.waitForIdle()
        ketuk("Simpan")
        ketuk("Lanjut")

        aturan.onNodeWithText("Berapa yang terjual?").assertIsDisplayed()
        aturan.onNodeWithText("Pilih penjualan hari apa dulu").assertIsDisplayed()
        ketuk("Total seminggu")
        aturan.onNodeWithText("Isi jumlah satu menu dulu").assertIsDisplayed()
        aturan.onNodeWithContentDescription("Terjual Kopi susu gula aren").performScrollTo().performTextReplacement("312")
        ketuk("Lanjut")

        aturan.onNodeWithText("Resep Kopi susu gula aren").assertIsDisplayed()
        aturan.onNodeWithText("Ini takaran contoh, masih perkiraan. Sesuaikan dengan kebiasaanmu, ya.").assertIsDisplayed()
        ketuk("Simpan resep")
        // Harga contoh tidak ikut dihitung: yang belum diisi membuat modalnya belum lengkap.
        aturan.onNodeWithContentDescription("Espresso blend, Harga satu pak, isi 1.000\u00A0gram").performTextReplacement("200")
        ketuk("Maksudnya Rp200.000?")
        ketuk("Lihat hasil")

        aturan.onNodeWithText("Kopi susu gula aren seharusnya memakai 5,62\u00A0kg espresso blend dan 46,8\u00A0liter susu UHT full cream.").assertIsDisplayed()
        tampak("3 harga belum diisi")
        gulirKetuk("Ke Beranda")
        aturan.onNodeWithText("Kedai Teduh").assertIsDisplayed()
        aturan.onNodeWithText("Lanjutkan persiapan").assertDoesNotExist()
        ketuk("Hitung stok")
        aturan.onNodeWithContentDescription("Jumlah Espresso blend dalam pak").assertIsDisplayed()
    }

    /** Yang terburu-buru hanya memilih jenis usahanya (keputusan pemilik, 25 Des 2026). */
    @Test fun namaDanJamBolehDilewati() {
        aturan.setContent { TemaKloply(false) { AplikasiKloply(setelan()) } }
        ketuk("Ketuk untuk lanjut")
        ketuk("Mulai")
        gulirKetuk("Kedai kopi")
        ketuk("Lanjut")
        ketuk("Belum pernah dicatat")
        ketuk("Lanjut")
        aturan.onNodeWithText("Simpan resep").performClick()
        ketuk("Lihat hasil")
        gulirKetuk("Ke Beranda")
        aturan.onNodeWithText("Usahamu").assertIsDisplayed()
        aturan.onNodeWithText("Hitung stok pertamamu").assertIsDisplayed()
        val s = usaha().setup
        assertEquals("", s.nama)
        assertNull(s.jam)
        // Belum ditanyakan lagi sebelum ada laporan.
        aturan.onNodeWithText("Lengkapi usahamu").assertDoesNotExist()
    }

    @Test fun ditundaLaluDilanjutkanSetelahAplikasiDitutup() {
        val u = sampai(LangkahSetup.JUAL)
        buka(u)
        ketuk("Hari ini")
        aturan.onNodeWithContentDescription("Terjual Cafe latte").performScrollTo().performTextReplacement("18")
        ketuk("Nanti")
        aturan.onNodeWithText("Tersimpan. Lanjutkan kapan saja dari Beranda.").assertIsDisplayed()
        aturan.onNodeWithText("Langkah 2 dari 4").assertIsDisplayed()

        val lagi = usaha()
        assertEquals("Kedai Teduh", lagi.setup.nama)
        assertTrue(lagi.setup.ditunda)
        assertEquals("18", lagi.jual.mulai().teks("contoh-menu-2"))
        ketuk("Lanjutkan")
        ketuk("Lanjut")
        aturan.onNodeWithText("Resep Cafe latte").assertIsDisplayed()
        assertEquals(18L, u.jual.isi.single().porsi)
        assertEquals(0, u.jual.terisiDraf { true })
    }

    @Test fun kembaliMembetulkanTanpaMencatatDuaKali() {
        val u = sampai(LangkahSetup.RESEP, terjual = laku)
        buka(u)
        aturan.onNodeWithContentDescription("Kembali").performClick()
        aturan.onNodeWithText("Total seminggu").assertIsSelected()
        aturan.onNodeWithContentDescription("Terjual Cafe latte").performScrollTo().performTextReplacement("400")
        // Keluar sebelum menekan "Lanjut" tetap menyimpan pembetulannya.
        ketuk("Nanti")
        assertEquals(mapOf("Kopi susu gula aren" to 312L, "Cafe latte" to 400L, "Matcha latte" to 20L), u.jual.isi.single().isi.associate { it.nama to it.jumlah })
        // Angka yang sudah tersimpan tidak pernah berganti diam-diam.
        fun jejak() = u.tambahan.isi.filterIsInstance<Perubahan>()
        assertEquals(listOf(477.0 to 732.0), jejak().map { it.lama.jumlah to it.baru?.jumlah })
        ketuk("Lanjutkan")
        ketuk("Belum pernah dicatat")
        ketuk("Lanjut")
        assertEquals(1, jejak().count { it.baru == null })
        // Angkanya kembali menjadi isian yang bisa dilanjutkan dari tab Catat.
        assertEquals(0, u.jual.isi.size)
        assertEquals(3, u.jual.terisiDraf { true })
    }

    @Test fun warungTanpaCatatanDanTanpaTakaran() {
        val u = sampai(LangkahSetup.JUAL, JenisUsaha.RESTO)
        buka(u)
        ketuk("Belum pernah dicatat")
        ketuk("Lanjut")
        aturan.onNodeWithText("Resep Nasi ayam goreng").assertIsDisplayed()
        // Dihapus dari resep lalu diurungkan; menunya tidak berganti sendiri.
        aturan.onNodeWithContentDescription("Hapus Ayam dari resep").performScrollTo().performClick()
        assertEquals(2, u.daftar.cariMenu("Nasi ayam goreng")!!.resep.size)
        ketuk("Urungkan")
        assertEquals(3, u.daftar.cariMenu("Nasi ayam goreng")!!.resep.size)
        ketuk("Lewati dulu")
        aturan.onNodeWithText("Siap mulai menghitung").assertIsDisplayed()
        gulirKetuk("Ke Beranda")
        aturan.onNodeWithText("Hari ini jam 22.00\u00A0WITA").assertIsDisplayed()
        // Tab Menu langsung membuka kelompok yang ada isinya.
        aturan.onNodeWithContentDescription("Menu").performClick()
        aturan.onNodeWithText("Makanan").assertIsSelected()
    }

    @Test fun jenisLainMenambahMenunyaSendiri() {
        val u = sampai(LangkahSetup.JUAL, JenisUsaha.LAIN)
        buka(u)
        aturan.onNodeWithText("Belum ada menu").assertIsDisplayed()
        ketuk("Belum pernah dicatat")
        ketuk("Lanjut")
        aturan.onNodeWithText("Resep menu pertamamu").assertIsDisplayed()
        ketuk("Tambah menu")
        aturan.onNodeWithContentDescription("Nama menu").performTextReplacement("Jus alpukat")
        ketuk("Tambah")
        aturan.onNodeWithText("Resep Jus alpukat").assertIsDisplayed()
        assertEquals(u.daftar.cariMenu("Jus alpukat")!!.id, u.setup.menuId)
    }

    @Test fun gantiJenisTidakMenghilangkanYangSudahDiisi() {
        val u = sampai(LangkahSetup.RESEP, JenisUsaha.KOPI, mapOf("Cafe latte" to 9L))
        u.daftar.ubahMenu(u.daftar.cariMenu("Cappuccino")!!.copy(hargaJual = 24_000))
        assertTrue(u.daftar.menu.all { it.hargaJual == null || it.nama == "Cappuccino" } && u.daftar.bahan.all { it.harga == null })
        u.setup.jenis = JenisUsaha.BAKERI
        u.setup.pasangContoh(u.daftar)
        assertEquals(
            listOf("Bolu pandan", "Cafe latte", "Cappuccino", "Donat gula", "Roti cokelat", "Roti sobek", "Roti tawar"), u.daftar.menu.map { it.nama }.sorted(),
        )
        assertTrue(u.daftar.cariMenu("Roti cokelat")!!.resep.all { it.jumlah == null })
        // Kembali ke jenis semula tidak menggandakan menu atau bahannya.
        u.setup.jenis = JenisUsaha.KAFE
        u.setup.pasangContoh(u.daftar)
        assertEquals(u.daftar.menu.size, u.daftar.menu.map { it.nama }.toSet().size)
        assertEquals(u.daftar.bahan.size, u.daftar.bahan.map { it.nama }.toSet().size)
        assertEquals(setOf("Kopi susu gula aren", "Cafe latte", "Cappuccino", "Roti bakar cokelat", "Kentang goreng"), u.daftar.menu.map { it.nama }.toSet())
        assertEquals(u.daftar.menu.toList(), BasisData(konteks).bacaMenu().sortedBy { it.urutan })
    }

    @Test fun pemakaiLamaTidakDisuruhMengulang() {
        assertFalse(usaha().setup.selesai)
        BasisData(konteks).use { it.simpan(Catatan("a", saat, JenisCatatan.BASI, "Susu", 1.0, "kotak", null)) }
        val u = usaha()
        assertTrue(u.setup.selesai && u.setup.kenal)
        assertNull(u.riwayat.pertama)
    }

    @Test fun penjualanDariTabCatatIkutDipakai() {
        val u = sampai(LangkahSetup.JUAL).apply { setup.ditunda = true }
        buka(u)
        u.jual.simpan(u.jual.baru(minggu, listOf(Terjual("contoh-menu-4", "Americano", 90, null))), emptyList())
        ketuk("Lanjutkan")
        aturan.onNodeWithText("Total seminggu").assertIsSelected()
        ketuk("Lanjut")
        aturan.onNodeWithText("Resep Americano").assertIsDisplayed()
        assertEquals(1, u.jual.isi.size)
    }

    @Test fun jadwalMengikutiJamYangDipilih() {
        val u = sampai(LangkahSetup.HASIL)
        u.riwayat.kirim(u.hitungan, LocalDate.of(2026, 12, 18))
        assertEquals("2026-12-25T22:00+08:00[Asia/Makassar]", u.riwayat.berikut.toString())
        u.setup.jam = LocalTime.of(0, 30)
        assertEquals("2026-12-26T00:30+08:00[Asia/Makassar]", u.riwayat.berikut.toString())
    }

    @Test fun contohLaporanDibukaDanDitutup() {
        val u = sampai(LangkahSetup.HASIL).apply { setup.selesai = true }
        buka(u)
        aturan.onNodeWithText("Bahan hilang minggu ini").assertDoesNotExist()
        aturan.onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(1)
        gulirKetuk("Lihat contoh laporan")
        // Berulang, karena dulu kadang terbuka dari tengah: urutan ukurnya tidak tentu.
        repeat(8) {
            aturan.onNodeWithText("Bahan hilang minggu ini").assertIsDisplayed()
            gulirKetuk("Tutup contoh")
            aturan.onNodeWithText("Kedai Teduh").assertIsDisplayed()
            aturan.onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(1)
            gulirKetuk("Lihat contoh laporan")
        }
    }

    private fun potret(nama: String, u: Usaha, gelap: Boolean = false, siapkan: () -> Unit = {}) {
        aturan.setContent {
            TemaKloply(gelap) {
                Box(Modifier.fillMaxSize().latarCahaya()) {
                    if (u.setup.selesai || u.setup.ditunda) {
                        KerangkaTab(Tab.BERANDA, u, SnackbarHostState(), {}, {}, {}, {}, LocalTime.of(20, 0)) {}
                    } else {
                        LayarSetup(u, SnackbarHostState(), {}, {}, {})
                    }
                }
            }
        }
        siapkan()
        aturan.waitForIdle()
        aturan.terbaca("$nama")
        aturan.onRoot().captureRoboImage("build/tangkapan/$nama.png")
    }

    private fun baru(jenis: JenisUsaha? = null) = usaha().apply { setup.kenal = true; setup.jenis = jenis }

    @Test fun potretUsaha() = potret("setup-usaha", baru())

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretUsahaTerisi() = potret("setup-usaha-terisi", sampai(LangkahSetup.USAHA))

    @Test @Config(qualifiers = "w320dp-h1000dp-xhdpi")
    fun potretUsahaLainGelap() = potret("setup-usaha-lain-gelap", baru(JenisUsaha.LAIN), gelap = true)

    @Test @Config(qualifiers = "w320dp-h1500dp-xhdpi", fontScale = 2f)
    fun potretUsahaHurufBesar() = potret("setup-usaha-320-huruf-200", baru(JenisUsaha.KAFE))

    @Test @Config(qualifiers = "w800dp-h1200dp-xhdpi")
    fun potretUsahaTablet() = potret("setup-usaha-800", sampai(LangkahSetup.USAHA))

    private fun potretJam(nama: String, gelap: Boolean = false) {
        val u = baru(JenisUsaha.KOPI)
        aturan.setContent { TemaKloply(gelap) { LayarSetup(u, SnackbarHostState(), {}, {}, {}) } }
        aturan.onNodeWithContentDescription("Jam hitung stok, biasanya setelah tutup").performScrollTo().performClick()
        aturan.waitForIdle()
        aturan.terbaca("$nama")
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    @Test fun potretRodaJam() = potretJam("setup-jam")

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun potretRodaJamHurufBesar() = potretJam("setup-jam-320-huruf-200", gelap = true)

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretJual() = potret("setup-jual", sampai(LangkahSetup.JUAL)) { aturan.onNodeWithText("Lanjut").performClick() }

    @Test @Config(qualifiers = "w320dp-h1000dp-xhdpi")
    fun potretJualGelap() = potret("setup-jual-320-gelap", sampai(LangkahSetup.JUAL, terjual = laku), gelap = true)

    @Test @Config(qualifiers = "w320dp-h1600dp-xhdpi", fontScale = 2f)
    fun potretJualHurufBesar() = potret("setup-jual-320-huruf-200", sampai(LangkahSetup.JUAL, terjual = laku))

    @Test fun potretJualBelumDicatat() = potret("setup-jual-belum", sampai(LangkahSetup.JUAL)) { ketuk("Belum pernah dicatat") }

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretResep() = potret("setup-resep", sampai(LangkahSetup.RESEP, terjual = laku))

    @Test @Config(qualifiers = "w320dp-h900dp-xhdpi")
    fun potretResepWarungGelap() = potret("setup-resep-resto-gelap", sampai(LangkahSetup.RESEP, JenisUsaha.RESTO), gelap = true)

    @Test fun potretResepLain() = potret("setup-resep-lain", sampai(LangkahSetup.RESEP, JenisUsaha.LAIN))

    @Test @Config(qualifiers = "w320dp-h1700dp-xhdpi", fontScale = 2f)
    fun potretResepHurufBesar() = potret("setup-resep-320-huruf-200", sampai(LangkahSetup.RESEP, terjual = laku))

    @Test @Config(qualifiers = "w360dp-h1100dp-xhdpi")
    fun potretHarga() = potret("setup-harga", sampai(LangkahSetup.HARGA, terjual = laku).harga("Espresso blend" to 210_000, "Susu UHT full cream" to 19))

    @Test @Config(qualifiers = "w320dp-h2000dp-xhdpi", fontScale = 2f)
    fun potretHargaHurufBesar() = potret("setup-harga-320-huruf-200", sampai(LangkahSetup.HARGA, terjual = laku), gelap = true)

    private val lengkap get() = arrayOf("Espresso blend" to 210_000L, "Susu UHT full cream" to 18_500L, "Gula aren cair" to 58_000L, "Gelas, tutup, sedotan" to 1_400L)

    @Test @Config(qualifiers = "w360dp-h900dp-xhdpi")
    fun potretHasil() = potret("setup-hasil", sampai(LangkahSetup.HASIL, terjual = laku).harga(*lengkap))

    @Test @Config(qualifiers = "w320dp-h900dp-xhdpi")
    fun potretHasilKurangGelap() = potret("setup-hasil-kurang-gelap", sampai(LangkahSetup.HASIL, terjual = laku), gelap = true)

    @Test fun potretHasilWarung() = potret("setup-hasil-resto", sampai(LangkahSetup.HASIL, JenisUsaha.RESTO, mapOf("Nasi ayam goreng" to 210L, "Es teh manis" to 190L)))

    @Test @Config(qualifiers = "w320dp-h1900dp-xhdpi", fontScale = 2f)
    fun potretHasilHurufBesar() = potret("setup-hasil-320-huruf-200", sampai(LangkahSetup.HASIL, terjual = laku).harga(*lengkap))

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretBerandaBaru() = potret("beranda-baru", sampai(LangkahSetup.HASIL, terjual = laku).apply { setup.selesai = true })

    @Test @Config(qualifiers = "w360dp-h1200dp-xhdpi")
    fun potretBerandaTunda() = potret("beranda-tunda-gelap", sampai(LangkahSetup.RESEP, terjual = laku).apply { setup.ditunda = true }, gelap = true)

    @Test @Config(qualifiers = "w320dp-h1900dp-xhdpi", fontScale = 2f)
    fun potretBerandaTundaHurufBesar() = potret("beranda-tunda-320-huruf-200", sampai(LangkahSetup.JUAL, JenisUsaha.LAIN).apply { setup.ditunda = true })
}
