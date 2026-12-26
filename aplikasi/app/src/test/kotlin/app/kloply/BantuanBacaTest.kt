package app.kloply

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import app.kloply.layar.LayarImpor
import app.kloply.layar.LayarLainnya
import app.kloply.mesin.KataFoto
import app.kloply.mesin.Ragu
import app.kloply.mesin.Rentang
import app.kloply.mesin.bacaBerkas
import app.kloply.mesin.bacaMenurut
import app.kloply.tema.TemaKloply
import app.kloply.tema.latarCahaya
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.io.ByteArrayInputStream
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Laporan yang tidak dikenal HP, dibaca lewat server/baca. Jawaban AI-nya ditiru. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class BantuanBacaTest {
    @get:Rule val aturan = aturanLayar()

    private val konteks get() = RuntimeEnvironment.getApplication()
    private val zona = ZoneId.of("Asia/Makassar")
    private val saat = Instant.parse("2026-12-18T14:00:00Z")
    private fun des(h: Int) = LocalDate.of(2026, 12, h)
    private val server = ServerTiruan()

    private fun usaha(masuk: Boolean = true): Usaha {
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
        s.selesai = true
        val setelan = Setelan(DrafHp(konteks, "setelan"))
        val akun = Akun(server, DrafHp(konteks, "akun")) { saat }
        if (masuk) runBlocking { assertNull(akun.periksaKode("nama@contoh.id", "123456")) }
        return Usaha(
            HitunganStok(SimpananHp(konteks)) { bahanHitung(daftar, riwayat) }, buku, daftar, jual, riwayat, s, setelan,
            Cadangan(akun, DrafHp(konteks, "cadangan"), basis, DrafHp(konteks, "setup"), setelan) { saat },
        )
    }

    private val silang = "Rekap Desember 2026;;;\nMenu;16;17;18\nCaffe Latte;1;2;3\nAmericano;4;;5"

    private fun file(isi: String = silang, nama: String = "rekap.csv") = IsianImpor(
        AsalImpor.FILE, Uri.parse("content://kasir/$nama").also { shadowOf(konteks.contentResolver).registerInputStreamSupplier(it) { ByteArrayInputStream(isi.toByteArray()) } },
    )

    private fun catatan(teks: String) = IsianImpor(AsalImpor.CATATAN, teks = teks).also { it.tahap = TahapImpor.Membaca }

    private fun jawaban(daftar: String = "", silang: String = "", tulis: String = "") = Jawaban(200, """{"daftar":[$daftar],"silang":[$silang],"tulis":[$tulis]}""")
    private val letakSilang = """{"lembar":1,"baris_awal":3,"baris_akhir":null,"kolom_awal":"B","kolom_akhir":null,"menu":"A","tanggal":"2","bulan":"2026-12","tanggal_semua":null}"""
    private fun tulis(baris: Int, nama: String, jumlah: Int) = """{"baris":$baris,"nama":"$nama","jumlah":$jumlah,"tanggal":null,"harga":null}"""

    private val letakDaftar = """{"lembar":1,"baris_awal":2,"baris_akhir":null,"menu":"A","menu_sekali":false,"varian":null,"jumlah":["B"],"kembali":null,"harga":null,"nilai":null,"tanggal":null,"jam":null,"status":null,"kelompok":null,"tanggal_semua":null}"""

    private val pesan = SnackbarHostState()

    /** Layarnya baru bergerak bila keadaannya dibaca lewat Compose, jadi setiap kali dicek ditunggu diam dulu. */
    private fun menungguBantuan(isian: IsianImpor) = aturan.waitUntil(5_000) { aturan.waitForIdle(); isian.dibantu }

    private fun buka(isian: IsianImpor, u: Usaha, gelap: Boolean = false, onMasuk: () -> Unit = {}, pembaca: PembacaFoto = PembacaFoto { emptyList() }, pdf: PembacaPdf? = null) {
        aturan.setContent {
            TemaKloply(gelap) { Box(Modifier.fillMaxSize().latarCahaya()) { LayarImpor(isian, {}, {}, u, pesan, {}, {}, pembaca = pembaca, pdf = pdf, onMasuk = onMasuk) {} } }
        }
        aturan.waitUntil(5_000) { isian.tahap != TahapImpor.Membaca }
        aturan.waitForIdle()
    }

    private fun tunggu(teks: String) = aturan.waitUntil(5_000) { aturan.onAllNodesWithText(teks, substring = true).fetchSemanticsNodes().isNotEmpty() }
    private fun ketuk(teks: String) = aturan.onNodeWithText(teks).let { runCatching { it.performScrollTo() }; it.performClick() }

    private fun potret(nama: String) {
        aturan.waitForIdle()
        aturan.terbaca(nama)
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    private fun Usaha.ringkas() = jual.isi.sortedBy { it.rentang.dari }.map { p -> p.rentang.dari.dayOfMonth to p.isi.associate { it.nama to it.jumlah } }
    private val dikirim get() = server.panggilan.count { it == "baca-penjualan" }

    /** Tidak ada yang dikirim sebelum disetujui; setelah itu angkanya berasal dari filenya, bukan dari jawaban AI. */
    @Test fun dikirimSetelahDisetujui() {
        val u = usaha()
        val isian = file("Rekap Desember 2026;;;\nPemilik: 0812 3456 7890;;;\n" + silang.substringAfter('\n'))
        lateinit var kiriman: JSONObject
        server.bacaPenjualan = { kiriman = it; jawaban(silang = letakSilang.replace(":3,", ":4,").replace("\"tanggal\":\"2\"", "\"tanggal\":\"3\"")) }
        buka(isian, u)
        assertEquals(0, dikirim)
        ketuk("Baca lewat internet")
        tunggu("OpenAI")
        assertEquals(0, dikirim)
        potret("impor-bantu-setuju")
        ketuk("Setuju dan baca")
        tunggu("Dibaca lewat internet")
        assertTrue(u.setelan.bacaInternet && isian.dibantu)
        assertEquals("tabel", kiriman.getString("jenis"))
        assertEquals("2026-12-18", kiriman.getString("hari"))
        assertTrue("A=Caffe Latte | B=1" in kiriman.getString("isi") && "0812" !in kiriman.getString("isi"), kiriman.getString("isi"))
        potret("impor-bantu-cek")
        (isian.tahap as TahapImpor.Cek).isi.also { c -> c.baris.filter { it.putusan == Putusan.BELUM }.forEach { it.baru() } }.simpan(u.daftar, u.jual)
        assertEquals(listOf(16 to mapOf("Caffe Latte" to 1L, "Americano" to 4L), 17 to mapOf("Caffe Latte" to 2L), 18 to mapOf("Caffe Latte" to 3L, "Americano" to 5L)), u.ringkas())
    }

    /** Setelah disetujui, laporan yang tidak dikenal langsung dikirim; yang dikenal tetap dibaca di HP. */
    @Test fun yangDikenalTidakDikirim() {
        val u = usaha()
        u.setelan.bacaInternet = true
        val isian = file("Menu;Terjual\nCaffe Latte;4\nAmericano;9")
        buka(isian, u)
        assertTrue(isian.tahap is TahapImpor.Cek && !isian.dibantu)
        assertEquals(0, dikirim)
        server.bacaPenjualan = { jawaban(daftar = letakDaftar) }
        ketuk("Baca lewat internet")
        menungguBantuan(isian)
        assertEquals(listOf("Caffe Latte" to 4L, "Americano" to 9L), (isian.tahap as TahapImpor.Cek).isi.baris.map { it.nama to it.porsi(false) })
    }

    @Test fun angkaYangBerbedaDitandai() {
        val u = usaha()
        u.setelan.bacaInternet = true
        server.bacaPenjualan = { jawaban(tulis = tulis(1, "Caffe Latte", 41) + "," + tulis(2, "Americano", 81) + "," + tulis(3, "Es teh leci", 7)) }
        val isian = catatan("tadi rame bgt caffe latte sampe 41 loh\nterus yg americano cuma 18 aja sih kak\nes teh leci dapet 7 kalo ga salah\nyg lain 3 dua 5 apa ya lupa 9")
        buka(isian, u)
        menungguBantuan(isian)
        val cek = (isian.tahap as TahapImpor.Cek).isi
        assertEquals(mapOf("Caffe Latte" to null, "Americano" to Ragu.TakCocok, "Es teh leci" to null), cek.baris.associate { it.nama to it.ragu })
        tunggu("Tertulis: terus yg americano cuma 18")
        val atas = aturan.onNodeWithText("Tertulis: terus yg americano cuma 18", substring = true).fetchSemanticsNode().positionInRoot.y
        assertTrue(atas < aturan.onNodeWithText("Perlu dicocokkan").fetchSemanticsNode().positionInRoot.y)
        potret("impor-bantu-beda")
    }

    @Test fun gagalTidakMembuangBacaanHp() {
        val u = usaha()
        u.setelan.bacaInternet = true
        server.putus = true
        val isian = file("Tanggal;Tunai;Setoran\n16/12/2026;450000;1270000\n17/12/2026;390000;1300000")
        buka(isian, u)
        tunggu("Laporannya belum sempat dibaca")
        potret("impor-bantu-putus")
        server.putus = false
        server.bacaPenjualan = { Jawaban(429, "") }
        ketuk("Coba lagi")
        tunggu("Jatah baca hari ini sudah habis")
        aturan.onAllNodesWithText("Coba lagi").fetchSemanticsNodes().let { assertEquals(0, it.size) }
        potret("impor-bantu-jatah")
    }

    @Test fun bisaDibatalkanSelamaMenunggu() {
        val u = usaha()
        u.setelan.bacaInternet = true
        val isian = file("Tanggal;Tunai;Setoran\n16/12/2026;450000;1270000\n17/12/2026;390000;1300000")
        server.tahan = CompletableDeferred()
        buka(isian, u)
        tunggu("Membaca laporanmu lewat internet")
        potret("impor-bantu-menunggu")
        ketuk("Batal")
        aturan.waitForIdle()
        assertTrue(isian.tahap is TahapImpor.Gagal)
        potret("impor-bantu-gagal")
    }

    @Test fun yangBelumMasukDimintaMasukDulu() {
        var masuk = 0
        buka(file(), usaha(masuk = false), onMasuk = { masuk++ })
        ketuk("Baca lewat internet")
        tunggu("Masuk dengan akun dulu")
        ketuk("Masuk")
        aturan.waitForIdle()
        assertEquals(1 to 0, masuk to dikirim)
    }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun potretSetujuHurufBesar() {
        buka(file(), usaha(), gelap = true)
        ketuk("Baca lewat internet")
        tunggu("OpenAI")
        potret("impor-bantu-setuju-320-huruf-200")
    }

    /** Laporan berikutnya dari kasir yang sama tidak perlu dikirim lagi. */
    @Test fun letakKolomDiingat() {
        val peta = PetaKasir(DrafHp(konteks, "peta_kasir"))
        fun lembar(isi: String) = bacaBerkas(isi.toByteArray(), "")
        val o = JSONObject(
            jawaban("""{"lembar":1,"baris_awal":3,"baris_akhir":4,"menu":"A","menu_sekali":false,"varian":null,"jumlah":["B"],"kembali":null,"harga":null,"nilai":null,"tanggal":null,"jam":null,"status":null,"kelompok":null,"tanggal_semua":"2026-12-17"}""").isi,
        )
        val satu = lembar("Kedai 17/12/2026;\nSajian;Keluar\nLatte;4\nTeh;2")
        assertNull(peta.cari(satu))
        peta.ingat(satu, bacaJawaban(o), o)
        val dua = lembar("Kedai;\nCabang satu;\nSajian;Keluar\nLatte;7\nTeh;2\nRoti;5")
        val h = assertNotNull(bacaMenurut(dua, assertNotNull(PetaKasir(DrafHp(konteks, "peta_kasir")).cari(dua)), des(18)))
        assertEquals(mapOf("Latte" to 7L, "Teh" to 2L, "Roti" to 5L), h.baris.associate { it.nama to it.jumlah })
        assertTrue(h.baris.all { it.tanggal == null })
    }

    // ---------- PDF ----------

    private var halaman = 0
    private val isiPdf = listOf(listOf("Laporan 17 Des 2026", "Caffe Latte|18", "Americano|12"), listOf("Es teh leci|37", "Matcha latte|?9"))
    private val kata = ArrayList<List<KataFoto>>()
    private val pdf = PembacaPdf { _, terima ->
        isiPdf.forEach { baris ->
            val b = Bitmap.createBitmap(1600, 700, Bitmap.Config.ARGB_8888)
            val k = Canvas(b).apply { drawColor(Color.WHITE) }
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 56f; color = Color.rgb(40, 40, 40) }
            val isi = ArrayList<KataFoto>()
            baris.forEachIndexed { i, l ->
                val y = 140f + i * 170
                l.split('|').forEachIndexed { sisi, bagian ->
                    var x = if (sisi == 0) 80f else 1400f
                    bagian.split(' ').forEach { t ->
                        val asli = t.trimStart('?')
                        k.drawText(asli, x, y, p)
                        isi += KataFoto(asli, if (t == asli) 95f else 60f, x.toInt(), (y - 42).toInt(), (x + p.measureText(asli)).toInt(), y.toInt(), i)
                        x += p.measureText("$asli ")
                    }
                }
            }
            kata += isi
            terima(b)
        }
    }

    @Test fun pdfDibacaPerHalaman() {
        val u = usaha()
        val isian = file("%PDF-1.4", "laporan.pdf")
        buka(isian, u, pembaca = { kata[halaman++] }, pdf = pdf)
        val cek = (isian.tahap as TahapImpor.Cek).isi
        assertEquals(AsalImpor.FILE, cek.asal)
        assertEquals(Rentang(des(17)), cek.rentang)
        assertEquals(mapOf("Caffe Latte" to 18L, "Americano" to 12L, "Es teh leci" to 37L, "Matcha latte" to 9L), cek.baris.associate { it.nama to it.porsi(false) })
        assertTrue(cek.baris.single { it.nama == "Matcha latte" }.angkaRagu)
        val foto = assertNotNull(cek.foto)
        assertEquals(800 to 700, foto.gambar.width to foto.gambar.height)
        // Halaman kedua ada di bawah halaman pertama.
        assertTrue(assertNotNull(cek.baris.single { it.nama == "Es teh leci" }.letak).atas > 700)
        potret("impor-cek-pdf")
    }

    // ---------- Tab Lainnya ----------

    @Test fun bisaDimatikanDiLainnya() {
        val u = usaha()
        aturan.setContent { TemaKloply(false) { Box(Modifier.fillMaxSize().latarCahaya()) { LayarLainnya(u, SnackbarHostState(), PaddingValues(), {}) } } }
        fun gulir() = aturan.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Baca laporan lewat internet"))
        gulir()
        ketuk("Baca laporan lewat internet")
        tunggu("Setuju")
        assertTrue(!u.setelan.bacaInternet)
        ketuk("Setuju")
        aturan.waitForIdle()
        assertTrue(u.setelan.bacaInternet)
        gulir()
        potret("lainnya-baca-internet")
        ketuk("Baca laporan lewat internet")
        aturan.waitForIdle()
        assertTrue(!u.setelan.bacaInternet)
    }
}
