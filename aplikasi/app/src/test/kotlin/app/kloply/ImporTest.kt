package app.kloply

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import app.kloply.layar.LayarImpor
import app.kloply.mesin.KataFoto
import app.kloply.mesin.Rentang
import app.kloply.mesin.bacaBerkas
import app.kloply.mesin.kenaliLaporan
import app.kloply.mesin.tulisExcel
import app.kloply.tema.TemaKloply
import app.kloply.tema.latarCahaya
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Memasukkan penjualan dari file kasir dan catatan, dengan basis data yang sebenarnya. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class ImporTest {
    @get:Rule val aturan = aturanLayar()

    private val konteks get() = RuntimeEnvironment.getApplication()
    private val zona = ZoneId.of("Asia/Makassar")
    // Jumat 18 Des 2026, 22.00 WITA.
    private val saat = Instant.parse("2026-12-18T14:00:00Z")
    private fun des(h: Int) = LocalDate.of(2026, 12, h)

    private fun usaha(setup: Boolean = false): Usaha {
        val basis = BasisData(konteks)
        val buku = BukuCatatan(basis) { saat }
        val jual = BukuPenjualan(basis, DrafHp(konteks), zona) { saat }
        val daftar = DaftarMenu(basis, buku, jual::pernah)
        val s = SetupAwal(DrafHp(konteks, "setup"))
        val riwayat = BukuHitungan(basis, zona, { s.jam }) { saat }
        s.kenal = true
        s.jenis = JenisUsaha.KOPI
        s.nama = "Kedai Teduh"
        s.jam = LocalTime.of(22, 0)
        s.pasangContoh(daftar)
        if (setup) s.langkah = LangkahSetup.JUAL else s.selesai = true
        val setelan = Setelan(DrafHp(konteks, "setelan"))
        return Usaha(HitunganStok(SimpananHp(konteks)) { bahanHitung(daftar, riwayat) }, buku, daftar, jual, riwayat, s, setelan,
            isiHp = IsiHp(basis, DrafHp(konteks, "setup"), setelan, { {} }, Dispatchers.Unconfined))
    }

    private val perTransaksi = """
        Date,Time,Items,Quantity,Event Type,Category
        17/12/2026,09:10,Kopi Susu Gula Aren,3,Payment,Coffee
        17/12/2026,23:50,Caffe Latte,2,Payment,Coffee
        18/12/2026,00:30,Caffe Latte,1,Payment,Coffee
        18/12/2026,10:00,Es Teh Leci,4,Payment,Tea
        18/12/2026,11:00,KOPI SUSU GULA AREN,5,Payment,Coffee
        18/12/2026,11:05,Kopi susu gula aren,2,Refund,Coffee
        18/12/2026,12:00,Biaya bungkus,6,Payment,
    """.trimIndent()

    private fun alamat(isi: String, nama: String = "laporan.csv"): Uri = Uri.parse("content://kasir/$nama").also {
        shadowOf(konteks.contentResolver).registerInputStreamSupplier(it) { ByteArrayInputStream(isi.toByteArray()) }
    }

    private fun cekFile(u: Usaha, isi: String) = runBlocking {
        (bacaImpor(IsianImpor(AsalImpor.FILE, alamat(isi)), konteks.contentResolver, u.daftar, u.jual) { null } as TahapImpor.Cek).isi
    }

    private fun CekImpor.baris(nama: String) = baris.single { it.nama.equals(nama, ignoreCase = true) }

    private fun Usaha.ringkas() = jual.isi.sortedBy { it.rentang.dari }.map { p -> p.rentang.dari.dayOfMonth to p.isi.associate { it.nama to it.jumlah } }

    @Test fun laporanPerTransaksiDisimpanPerTanggal() {
        val u = usaha()
        val cek = cekFile(u, perTransaksi)
        // Hanya nama yang memang sama yang langsung cocok; tebakan menunggu diiyakan (butir 87).
        assertEquals(Putusan.COCOK, cek.baris("Kopi Susu Gula Aren").putusan)
        val latte = cek.baris("Caffe Latte")
        assertEquals(Putusan.BELUM to "Cafe latte", latte.putusan to latte.tebakan?.nama)
        assertEquals(listOf(8L - 2L, 13L), listOf(cek.porsi(Putusan.COCOK), cek.porsi(Putusan.BELUM)))
        assertEquals(listOf(Rentang(des(17)), Rentang(des(18))), cek.semuaRentang())
        cek.baris("Es Teh Leci").baru()
        cek.baris("Biaya bungkus").abaikan()
        val menuAwal = u.daftar.menu.size
        val hasil = cek.simpan(u.daftar, u.jual)
        // Lewat tengah malam masih penjualan hari sebelumnya; yang dikembalikan mengurangi.
        assertEquals(listOf(17 to mapOf("Kopi susu gula aren" to 3L), 18 to mapOf("Kopi susu gula aren" to 3L, "Es Teh Leci" to 4L)), u.ringkas())
        assertEquals(3L, hasil.menunggu)
        assertEquals(Kelompok.NON_KOPI, u.daftar.cariMenu("Es Teh Leci")!!.kelompok)
        // Yang diabaikan tetap tersimpan, tetapi tidak ditanyakan lagi.
        assertEquals(listOf(PerluCocok("Caffe Latte", 3)), u.jual.perluCocok)
        assertTrue(u.jual.diabaikan("biaya BUNGKUS"))
        // Dibuka lagi dari HP: isinya sama, dan laporan berikutnya memakai jawaban yang sama.
        val lagi = usaha()
        assertEquals(u.ringkas(), lagi.ringkas())
        assertEquals(Putusan.ABAIKAN, cekFile(lagi, perTransaksi).baris("Biaya bungkus").putusan)
        assertEquals(1, lagi.jual.isi.map { it.saat }.distinct().size)
        hasil.urungkan()
        assertEquals(emptyList(), u.ringkas())
        assertEquals(menuAwal, u.daftar.menu.size)
        assertNull(u.jual.padanan("Biaya bungkus"))
        assertEquals(emptyList(), usaha().ringkas())
    }

    /** "Extra shot" disebut dulu, lalu ikut dihitung setelah dibuat sebagai menu. */
    @Test fun tambahanMenuDisebutLaluIkutDihitung() {
        val file = "Date,Items,Quantity,Modifier Applied\n17/12/2026,Kopi Susu Gula Aren,3,Extra shot\n18/12/2026,Kopi Susu Gula Aren,2,\"Extra shot, Less sugar\""
        val u = usaha()
        val hasil = cekFile(u, file).also { c -> assertEquals(listOf("Extra shot" to 5L), c.ekstra.map { it.nama to it.jumlah }) }.simpan(u.daftar, u.jual)
        assertEquals(listOf("Extra shot"), usaha().jual.isi.flatMap { it.ekstra }.distinct())
        val kembali = IsiCadangan.dari(u.untukCadangan().butir().associate { it.kunci to it.data })
        assertEquals(u.jual.isi.toSet(), kembali.penjualan.toSet())
        hasil.urungkan()
        u.daftar.tambahMenu("Extra Shot", Kelompok.KOPI, 6_000)
        val cek = cekFile(u, file)
        assertEquals(emptyList(), cek.ekstra)
        cek.simpan(u.daftar, u.jual)
        assertEquals(listOf(17 to mapOf("Kopi susu gula aren" to 3L, "Extra Shot" to 3L), 18 to mapOf("Kopi susu gula aren" to 2L, "Extra Shot" to 2L)), u.ringkas())
    }

    @Test fun potretTambahanMenu() = potret(
        "impor-ekstra", IsianImpor(AsalImpor.FILE, alamat("Items,Quantity,Modifier Applied\nKopi Susu Gula Aren,31,Extra shot\nCafe latte,12,Oat milk\nEs Teh Leci,9,\"Less sugar, Topping boba\"")),
    )

    @Test fun namaYangTertinggalIkutDihitungSetelahDicocokkan() {
        val u = usaha()
        cekFile(u, perTransaksi).simpan(u.daftar, u.jual)
        assertEquals(setOf("Caffe Latte", "Es Teh Leci", "Biaya bungkus"), u.jual.perluCocok.map { it.nama }.toSet())
        val urungkan = u.cocokkan("Caffe Latte", Putusan.COCOK, u.daftar.cariMenu("Cafe latte"))
        assertEquals(mapOf("Kopi susu gula aren" to 3L, "Cafe latte" to 3L), u.ringkas().first().second)
        assertEquals(2, u.jual.perluCocok.size)
        // Laporan minggu depan langsung mengenalinya.
        assertEquals(Putusan.COCOK, cekFile(u, perTransaksi).baris("Caffe Latte").putusan)
        urungkan()
        assertEquals(3, u.jual.perluCocok.size)
        u.cocokkan("Es Teh Leci", Putusan.BARU, null)
        assertEquals(4L, u.ringkas().last().second["Es Teh Leci"])
    }

    @Test fun yangSudahDibuatTetapDihitung() {
        val u = usaha()
        val cek = cekFile(u, perTransaksi)
        assertEquals(2L, cek.kembali)
        cek.kembaliDibuat = true
        assertEquals(8L, cek.porsi(Putusan.COCOK))
    }

    @Test fun tanggalYangSudahTercatatDigantiAtauDilewati() {
        val u = usaha()
        val lama = u.jual.baru(Rentang(des(18)), listOf(Terjual("x", "Lama", 9, null)))
        u.jual.simpan(lama, emptyList())
        val cek = cekFile(u, perTransaksi)
        val lewati = cek.simpan(u.daftar, u.jual, lewati = listOf(lama))
        assertEquals(listOf(17, 18), u.ringkas().map { it.first })
        assertEquals(mapOf("Lama" to 9L), u.ringkas().last().second)
        lewati.urungkan()
        cek.simpan(u.daftar, u.jual, ganti = listOf(lama)).also { assertEquals(3L, u.ringkas().last().second["Kopi susu gula aren"]) }.urungkan()
        assertEquals(listOf(18 to mapOf("Lama" to 9L)), u.ringkas())
    }

    @Test fun ikutDicadangkan() {
        val u = usaha()
        cekFile(u, perTransaksi).also { it.baris("Biaya bungkus").abaikan() }.simpan(u.daftar, u.jual)
        val kembali = IsiCadangan.dari(u.untukCadangan().butir().associate { it.kunci to it.data })
        assertEquals(u.jual.semuaPadanan, kembali.padanan)
        assertEquals(u.jual.isi.associate { it.rentang to it.belum }, kembali.penjualan.associate { it.rentang to it.belum })
        BasisData(konteks).use { it.gantiSemua(kembali, emptyMap()) }
        assertTrue(usaha().jual.diabaikan("Biaya bungkus"))
        assertEquals(2, usaha().jual.perluCocok.size)
    }

    /** Di HP baru, file ekspor biasanya dibuka langsung dari WhatsApp. Lembar catatannya mirip laporan penjualan. */
    @Test fun fileEksporKloplyBukanLaporanPenjualan() {
        val u = usaha()
        u.buku.tambah(JenisCatatan.BELANJA, "Susu UHT full cream", 1.0, "kotak", 85_000, saat)
        val file = ByteArrayOutputStream().also { tulisExcel(Ekspor(u).tabel(konteks.resources), it) }.toByteArray()
        val dari = Uri.parse("content://com.whatsapp.provider.media/item/7")
        shadowOf(konteks.contentResolver).registerInputStreamSupplier(dari) { ByteArrayInputStream(file) }
        val isian = IsianImpor(AsalImpor.FILE, dari)
        val tahap = runBlocking { bacaImpor(isian, konteks.contentResolver, u.daftar, u.jual) { null } }
        assertEquals("Kedai Teduh", ((tahap as TahapImpor.FileKloply).hasil as HasilBuka.Siap).file.isi.namaUsaha)
        isian.nama = "Kloply Kedai Teduh 2026-12-18.xlsx"
        isian.tahap = tahap
        aturan.setContent { TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { LayarImpor(isian, {}, {}, u, SnackbarHostState(), {}, {}) {} } } }
        aturan.onNodeWithText("Ini file ekspor Kloply").assertIsDisplayed()
        aturan.terbaca("impor-file-kloply")
        aturan.onRoot().captureRoboImage("build/tangkapan/impor-file-kloply.png")
        aturan.onNodeWithText("Lihat isinya").performClick()
        aturan.waitForIdle()
        aturan.onNodeWithText("Ganti isi HP ini").assertIsDisplayed()
        captureScreenRoboImage("build/tangkapan/impor-file-kloply-isi.png")
    }

    @Test fun sebabGagalDisebut() {
        val u = usaha()
        fun gagal(isi: String) = runBlocking { (bacaImpor(IsianImpor(AsalImpor.FILE, alamat(isi)), konteks.contentResolver, u.daftar, u.jual) { null } as TahapImpor.Gagal).sebab }
        assertEquals(GagalImpor.RUSAK, gagal("%PDF-1.4"))
        // Fotonya hanya bisa dibuka lagi dengan memilih yang lain, bukan dengan mengunduh ulang laporannya.
        assertEquals(GagalImpor.FOTO, GagalImpor.dari(app.kloply.mesin.SebabGagal.FOTO))
        assertEquals(GagalImpor.KOSONG, gagal(""))
        assertEquals(GagalImpor.TANPA_MENU, gagal("Halo apa kabar\nBesok libur ya"))
        assertEquals(app.kloply.mesin.SebabGagal.entries.size - 1, app.kloply.mesin.SebabGagal.entries.map(GagalImpor::dari).distinct().size)
    }

    @Test fun kirimanDariAplikasiLain() {
        val file = Uri.parse("content://com.whatsapp.provider.media/item/1")
        assertEquals(file, kirimanDari(Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, file), konteks.packageName)?.alamat)
        assertEquals(file, kirimanDari(Intent(Intent.ACTION_VIEW, file), konteks.packageName)?.alamat)
        assertEquals("latte 18", kirimanDari(Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, "latte 18"), konteks.packageName)?.teks)
        assertNull(kirimanDari(Intent(Intent.ACTION_MAIN), konteks.packageName))
        // Alamat ke dalam aplikasi sendiri dan file mentah ditolak.
        assertNull(kirimanDari(Intent(Intent.ACTION_VIEW, Uri.parse("file:///data/data/app.kloply/databases/kloply.db")), konteks.packageName))
        assertNull(kirimanDari(Intent(Intent.ACTION_VIEW, Uri.parse("content://${konteks.packageName}.berkas/a")), konteks.packageName))
    }

    // ---------- Layar ----------

    private val rekap = "Jumat 18/12\nkopsu gula aren 41\nlatte 18, matcha 12\nroti bakar 9 (1 buat anak2)\nkopi susu gula aren 2\nTotal 1.230.000"

    private fun tunggu(teks: String) = aturan.waitUntil(5_000) { aturan.onAllNodesWithText(teks, substring = true).fetchSemanticsNodes().isNotEmpty() }
    private fun ketuk(teks: String) = aturan.onNodeWithText(teks).performClick()
    private fun gulirKetuk(teks: String) = aturan.onNodeWithText(teks).performScrollTo().performClick()

    @Test fun tempelCatatanDariTabCatat() {
        val u = usaha()
        konteks.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("", rekap))
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        aturan.onNodeWithContentDescription("Catat").performClick()
        ketuk("Catat penjualan")
        ketuk("Tempel catatan WhatsApp")
        ketuk("Tempel dan baca")
        tunggu("Sudah benar?")
        aturan.onNodeWithText("Mungkin Cafe latte?").performScrollTo().assertIsDisplayed()
        aturan.onNodeWithText("Tertulis lebih dari sekali", substring = true).performScrollTo().assertIsDisplayed()
        aturan.onNodeWithText("Total 1.230.000").performScrollTo().assertIsDisplayed()
        repeat(2) { aturan.onAllNodesWithText("Ya, cocok").onFirst().performScrollTo().performClick(); aturan.waitForIdle() }
        ketuk("Simpan")
        tunggu("menunggu dicocokkan")
        val isi = u.jual.isi.single()
        assertEquals(Rentang(des(18)), isi.rentang)
        assertEquals(mapOf("Kopi susu gula aren" to 43L, "Cafe latte" to 18L, "Matcha latte" to 12L), isi.isi.associate { it.nama to it.jumlah })
        assertEquals("Roti bakar", isi.belum.single().nama)
        // Nama yang tertinggal menunggu di tab Catat.
        ketuk("Cocokkan nama menu")
        ketuk("Roti bakar")
        ketuk("Menu baru")
        aturan.onAllNodesWithText("Simpan").onFirst().performClick()
        aturan.waitForIdle()
        assertEquals(9L, u.jual.isi.single().isi.last().jumlah)
        assertEquals(Kelompok.CAMILAN, u.daftar.cariMenu("Roti bakar")!!.kelompok)
        tunggu("1 nama sudah dicocokkan")
    }

    @Test fun panduanMengambilLaporanKasir() {
        assertEquals(listOf("Moka", "Loyverse"), PanduanKasir.untuk("ID").map { it.nama }.let { listOf(it.first(), it.last()) })
        assertEquals(listOf("Square", "Toast", "Loyverse"), PanduanKasir.untuk("US").map { it.nama })
        assertEquals(listOf("Loyverse", "Square", "Toast"), PanduanKasir.untuk("MY").map { it.nama })
        shadowOf(konteks.getSystemService(android.telephony.TelephonyManager::class.java)).setSimCountryIso("id")
        val u = usaha()
        var file = 0
        fun buka() {
            aturan.onNodeWithText("Cara mengambil laporan kasir").performScrollTo().performClick()
            aturan.waitForIdle()
        }
        aturan.setContent { TemaKloply(false) { app.kloply.layar.CaraCepatJual({ file++ }, {}, {}) } }
        buka()
        aturan.onNodeWithText("Pilih filenya").assertDoesNotExist()
        ketuk("majoo")
        aturan.onNodeWithText("Pilih Penjualan > Laporan > Laporan Produk > Penjualan Produk").assertIsDisplayed()
        aturan.onNodeWithText("Tunggu kabar lewat email", substring = true).assertExists()
        captureScreenRoboImage("build/tangkapan/panduan-kasir.png")
        ketuk("Pilih filenya")
        aturan.waitForIdle()
        assertEquals(1, file)
        // Minggu depan langsung terbuka di kasir yang sama.
        buka()
        aturan.onNodeWithText("Atur tanggalnya, lalu ketuk Ekspor Laporan", substring = true).assertExists()
        ketuk("Kasir lain")
        aturan.onNodeWithText("Tidak ada tombolnya?", substring = true).assertExists()
    }

    @Test fun persiapanLangsungLanjutKeResep() {
        val u = usaha(setup = true)
        val titipan = TitipanImpor().apply { kiriman = KirimanMasuk(alamat(perTransaksi), null) }
        aturan.setContent { TemaKloply(false) { AlurUtama(u, titipan) } }
        tunggu("Sudah benar?")
        ketuk("Simpan")
        tunggu("menunggu dicocokkan")
        assertEquals(LangkahSetup.RESEP, u.setup.langkah)
        assertEquals("Kopi susu gula aren", u.setup.menu(u)?.nama)
        assertEquals(2, u.jual.isi.size)
    }

    @Test fun kembaliTidakMembuangHasilBaca() {
        val u = usaha()
        val titipan = TitipanImpor().apply { kiriman = KirimanMasuk(null, "latte 18\namericano 12") }
        aturan.setContent { TemaKloply(false) { AlurUtama(u, titipan) } }
        tunggu("Sudah benar?")
        // Tanpa tanggal tertulis, tanggalnya ditanyakan, bukan ditebak.
        ketuk("Simpan")
        aturan.onNodeWithText("Pilih tanggal penjualannya dulu").assertIsDisplayed()
        assertEquals(0, u.jual.isi.size)
        aturan.onNodeWithContentDescription("Kembali").performClick()
        tunggu("Hasil bacanya belum disimpan")
        ketuk("Buka lagi")
        tunggu("Sudah benar?")
        gulirKetuk("Kemarin")
        ketuk("Simpan")
        aturan.waitForIdle()
        assertEquals(Rentang(des(17)), u.jual.isi.single().rentang)
    }

    @Test fun kolomDitanyaSekali() {
        val u = usaha()
        val isi = "Menu;Jumlah;Dine In;Takeaway\nCafe latte;25000;7;3\nAmericano;18000;4;9\nMatcha latte;22000;2;1"
        val laporan = assertNotNull(kenaliLaporan(bacaBerkas(isi.toByteArray())))
        assertEquals(listOf(2, 3), laporan.ragu)
        val titipan = TitipanImpor().apply { kiriman = KirimanMasuk(alamat(isi), null) }
        aturan.setContent { TemaKloply(false) { AlurUtama(u, titipan) } }
        tunggu("Yang mana jumlah terjual?")
        aturan.terbaca("impor-kolom")
        aturan.onRoot().captureRoboImage("build/tangkapan/impor-kolom.png")
        ketuk("Takeaway")
        tunggu("Sudah benar?")
        assertEquals(3, KolomKasir(konteks)[laporan.sidik])
    }

    private fun potret(nama: String, isian: IsianImpor, u: Usaha = usaha(), gelap: Boolean = false, siapkan: () -> Unit = {}) {
        aturan.setContent {
            TemaKloply(gelap) {
                Box(Modifier.fillMaxSize().latarCahaya()) { LayarImpor(isian, {}, {}, u, SnackbarHostState(), {}, {}, pembaca = kataFoto) {} }
            }
        }
        aturan.waitUntil(5_000) { isian.tahap != TahapImpor.Membaca }
        siapkan()
        aturan.waitForIdle()
        aturan.terbaca("$nama")
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    private fun catatan(teks: String = rekap) = IsianImpor(AsalImpor.CATATAN, teks = teks).also { it.tahap = TahapImpor.Membaca }

    /** Laporan yang digambar di foto, beserta letak setiap katanya. Kata yang diawali "?" samar, "#" tidak terbaca sama sekali. */
    private fun fotoLaporan(): Uri {
        val b = Bitmap.createBitmap(1600, 1500, Bitmap.Config.ARGB_8888)
        val k = Canvas(b).apply { drawColor(Color.WHITE) }
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 56f; color = Color.rgb(40, 40, 40) }
        val kata = ArrayList<KataFoto>()
        listOf("Penjualan Produk", "17 Des 2026", "Kopi susu gula aren|41", "Caffe Latte|?18", "Americano|?12", "Matcha latte|#9", "Es teh leci|37", "Total 117").forEachIndexed { i, l ->
            val y = 140f + i * 170
            l.split('|').forEachIndexed { sisi, bagian ->
                var x = if (sisi == 0) 80f else 1400f
                bagian.split(' ').forEach { t ->
                    val asli = t.trimStart('?', '#')
                    p.alpha = if (t == asli) 255 else 70
                    k.drawText(asli, x, y, p)
                    if (!t.startsWith('#')) kata += KataFoto(asli, if (t == asli) 95f else 60f, x.toInt(), (y - 42).toInt(), (x + p.measureText(asli)).toInt(), y.toInt(), i)
                    x += p.measureText("$asli ")
                }
            }
        }
        kataFoto = PembacaFoto { g -> assertEquals(1600 to 1500, g.lebar to g.tinggi); kata }
        val isi = ByteArrayOutputStream().also { b.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        return Uri.parse("content://galeri/1").also { a -> shadowOf(konteks.contentResolver).registerInputStreamSupplier(a) { ByteArrayInputStream(isi) } }
    }

    private var kataFoto = PembacaFoto { emptyList() }

    /** File yang ternyata foto dibaca sebagai foto; angka yang samar menunggu dipastikan. */
    @Test fun fotoLaporanDicekDulu() {
        val u = usaha()
        val isian = IsianImpor(AsalImpor.FILE, fotoLaporan())
        val cek = runBlocking { (bacaImpor(isian, konteks.contentResolver, u.daftar, u.jual, kataFoto) { null } as TahapImpor.Cek).isi }
        assertEquals(AsalImpor.FOTO, isian.asal)
        assertEquals(Rentang(des(17)), cek.rentang)
        assertEquals(117L to 108L, cek.bedaTotal)
        assertEquals(listOf("Penjualan Produk"), cek.sisa.toList())
        assertTrue(cek.baris("Americano").angkaRagu && !cek.baris("Americano").tanpaAngka && !cek.baris("Kopi susu gula aren").angkaRagu)
        val matcha = cek.baris("Matcha latte")
        assertTrue(matcha.tanpaAngka)
        matcha.betul = 9
        assertTrue(!matcha.angkaRagu)
        val potongan = assertNotNull(cek.foto).potongan(assertNotNull(matcha.letak))
        assertTrue(potongan.width > potongan.height * 3, "${potongan.width} x ${potongan.height}")
        cek.simpan(u.daftar, u.jual)
        assertEquals(9L, u.ringkas().single().second["Matcha latte"])
    }

    @Test fun fotoYangTidakTerbaca() {
        val u = usaha()
        fun gagal(alamat: Uri, pembaca: PembacaFoto) =
            runBlocking { (bacaImpor(IsianImpor(AsalImpor.FOTO, alamat), konteks.contentResolver, u.daftar, u.jual, pembaca) { null } as TahapImpor.Gagal).sebab }
        val foto = fotoLaporan()
        assertEquals(GagalImpor.FOTO, gagal(foto) { emptyList() })
        assertEquals(GagalImpor.TANPA_MENU, gagal(foto) { listOf(KataFoto("Selamat", 95f, 0, 0, 90, 20, 0)) })
        assertEquals(GagalImpor.FOTO_RUSAK, gagal(foto) { throw IOException("penuh") })
        assertEquals(GagalImpor.FOTO_RUSAK, gagal(alamat("bukan foto", "a.jpg"), kataFoto))
    }

    /** Foto yang redup diregangkan supaya tulisannya hitam di atas putih. */
    @Test fun fotoRedupDiregangkan() {
        val b = Bitmap.createBitmap(100, 10, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.rgb(150, 150, 150)) }
        for (x in 0 until 20) for (y in 0 until 10) b.setPixel(x, y, Color.rgb(100, 100, 100))
        val g = abukan(b)
        assertEquals(listOf(0, 255), listOf(g.titik[0], g.titik[99]).map { it.toInt() and 255 })
    }

    @Test fun potretCekFoto() = potret("impor-cek-foto", IsianImpor(AsalImpor.FOTO, fotoLaporan()))

    @Test @Config(qualifiers = "w360dp-h2400dp-xhdpi")
    fun potretCekFotoPanjang() = potret("impor-cek-foto-panjang", IsianImpor(AsalImpor.FOTO, fotoLaporan()))

    @Test @Config(qualifiers = "w320dp-h2400dp-xhdpi", fontScale = 2f)
    fun potretCekFotoHurufBesar() = potret("impor-cek-foto-320-huruf-200", IsianImpor(AsalImpor.FOTO, fotoLaporan()), gelap = true)

    @Test fun potretIsiAngkaFoto() = potret("impor-foto-isi", IsianImpor(AsalImpor.FOTO, fotoLaporan())) { gulirKetuk("Isi angkanya") }

    @Test fun potretFotoGagal() = potret("impor-foto-gagal", IsianImpor(AsalImpor.FOTO, alamat("rusak", "b.jpg")))

    @Test fun potretPilihFoto() {
        val u = usaha()
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        aturan.onNodeWithContentDescription("Catat").performClick()
        ketuk("Catat penjualan")
        aturan.waitForIdle()
        aturan.terbaca("impor-pintu")
        captureScreenRoboImage("build/tangkapan/impor-pintu.png")
        ketuk("Dari foto")
        aturan.waitForIdle()
        aturan.terbaca("impor-foto-pilih")
        captureScreenRoboImage("build/tangkapan/impor-foto-pilih.png")
    }

    @Test fun potretTempel() = potret("impor-tempel", IsianImpor(AsalImpor.CATATAN))

    @Test @Config(qualifiers = "w360dp-h1500dp-xhdpi")
    fun potretCekCatatan() = potret("impor-cek-catatan", catatan())

    @Test @Config(qualifiers = "w320dp-h1500dp-xhdpi")
    fun potretCekFileGelap() = potret("impor-cek-file-320-gelap", IsianImpor(AsalImpor.FILE, alamat(perTransaksi)), gelap = true)

    @Test @Config(qualifiers = "w320dp-h2400dp-xhdpi", fontScale = 2f)
    fun potretCekHurufBesar() = potret("impor-cek-320-huruf-200", catatan("latte 18\nroti bakar 9\nes doger 4"))

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretLembarBaris() = potret("impor-lembar-baris", catatan()) { ketuk("Pilih menu") }

    @Test fun potretGagal() = potret("impor-gagal", IsianImpor(AsalImpor.FILE, alamat("\u0000bukan laporan", "laporan.dat")))

    @Test fun potretTanggal() = potret("impor-tanggal", catatan("latte 18")) { gulirKetuk("Pilih tanggal sendiri") }

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi")
    fun potretCatatSetelahImpor() {
        val u = usaha()
        cekFile(u, perTransaksi).simpan(u.daftar, u.jual)
        aturan.setContent { TemaKloply(false) { AlurUtama(u) } }
        aturan.onNodeWithContentDescription("Catat").performClick()
        aturan.waitForIdle()
        aturan.terbaca("impor-catat")
        aturan.onRoot().captureRoboImage("build/tangkapan/impor-catat.png")
        ketuk("Cocokkan nama menu")
        aturan.waitForIdle()
        aturan.terbaca("impor-tertinggal")
        captureScreenRoboImage("build/tangkapan/impor-tertinggal.png")
    }
}
