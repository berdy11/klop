package app.kloply

import android.Manifest
import android.app.NotificationManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import app.kloply.mesin.Rentang
import app.kloply.mesin.tulisExcel
import app.kloply.tema.TemaKloply
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.io.ByteArrayOutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Layar cabang, ganti cabang, dan pindah bahan. Susu Dago lebih 10 kotak dan Buah Batu kurang 6 kotak. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class LayarCabangTest {
    @get:Rule val aturan = aturanLayar()
    private val konteks get() = RuntimeEnvironment.getApplication()
    private val zona = ZoneId.systemDefault()
    private val kini = ZonedDateTime.now(zona)
    private val hariIni: LocalDate = kini.toLocalDate()
    private fun lalu(hari: Long): Instant = kini.minusDays(hari).toInstant().let { Instant.ofEpochMilli(it.toEpochMilli()) }
    private fun setelan() = Setelan(DrafHp(konteks, "setelan"))
    private val susu = Bahan("susu", "Susu UHT full cream", "ml", "kotak", 1000.0, 18_500, Instant.EPOCH)
    private val kopi = Bahan("kopi", "Espresso blend", "gram", "kg", 1000.0, 150_000, Instant.EPOCH)
    private val latte = Menu("latte", "Latte", Kelompok.KOPI, 25_000, listOf(IsiResep("susu", 200.0), IsiResep("kopi", 18.0)), 1)

    private fun usaha(cabang: String = Cabang.PERTAMA): Usaha {
        val basis = BasisData(konteks)
        val buku = BukuCatatan(basis, cabang)
        val jual = BukuPenjualan(basis, DrafHp(konteks, perCabang("draf_penjualan", cabang)), cabang = cabang)
        val daftar = DaftarMenu(basis, buku, jual::pernah)
        val setup = SetupAwal(DrafHp(konteks, "setup"))
        val riwayat = BukuHitungan(basis, jamHitung = { setup.jam }, cabang = cabang)
        return Usaha(
            HitunganStok(SimpananHp(konteks, cabang)) { bahanHitung(daftar, riwayat) }, buku, daftar, jual, riwayat, setup, setelan(), tambahan = BukuTambahan(basis, cabang),
        )
    }

    /** Usaha yang sudah jalan dengan satu tempat. */
    private fun satuTempat() {
        val basis = BasisData(konteks)
        listOf(susu, kopi).forEach(basis::simpanBahan)
        basis.simpanMenu(latte)
        usaha().setup.apply { kenal = true; jenis = JenisUsaha.KOPI; nama = "Kopi Rindang"; jam = LocalTime.of(22, 0); selesai = true }
    }

    private fun hitung(cabang: String, hari: Long, susuN: Double, kopiN: Double) = Hitungan(
        "$cabang$hari", hariIni.minusDays(hari), lalu(hari),
        listOf(susu to susuN, kopi to kopiN).map { (b, n) -> IsiHitungan(b.id, b.nama, n, b.kemasan, b.isi, b.takar, b.harga!!.toDouble(), lalu(hari)) }, cabang = cabang,
    )

    private fun terjual(cabang: String, porsi: Long) =
        Penjualan("j$cabang", Rentang(hariIni.minusDays(7), hariIni.minusDays(1)), lalu(1), listOf(Terjual("latte", "Latte", porsi, 25_000)), cabang = cabang)

    /** Dago lebih 10 kotak susu dan 150 gram kopi: Rp207.500. Buah Batu kurang 6 kotak susu dan lebih 80 gram kopi: Rp12.000. */
    private fun tigaCabang() {
        satuTempat()
        val basis = BasisData(konteks)
        listOf(Cabang(Cabang.PERTAMA, lalu(60), "Dago"), Cabang("batu", lalu(30), "Buah Batu"), Cabang("anta", lalu(3), "Antapani")).forEach(basis::simpanTambahan)
        listOf(hitung(Cabang.PERTAMA, 8, 30.0, 5.0), hitung(Cabang.PERTAMA, 1, 5.0, 3.5), hitung("batu", 8, 10.0, 3.0), hitung("batu", 1, 8.0, 2.2)).forEach(basis::simpanHitungan)
        basis.gantiPenjualan(emptyList(), listOf(terjual(Cabang.PERTAMA, 75), terjual("batu", 40)))
    }

    private fun dikirim(id: String = "p1", hari: Long = 0, sampai: Double? = null) {
        val basis = BasisData(konteks)
        basis.simpanTambahan(Pindah(id, lalu(hari), Cabang.PERTAMA, "batu", susu.nama, 6.0, "kotak", 111_000))
        if (sampai != null) basis.simpanTambahan(Terima(id, lalu(hari), Cabang.PERTAMA, "batu", susu.nama, sampai, "kotak"))
    }

    private fun buka(gelap: Boolean = false, titipan: TitipanImpor = TitipanImpor(), server: Sambungan? = null) {
        val s = setelan()
        aturan.setContent { TemaKloply(gelap) { AplikasiKloply(s, server, titipan) } }
        aturan.waitForIdle()
    }

    private fun ketuk(teks: String) { aturan.onNodeWithText(teks).performClick(); aturan.waitForIdle() }
    private fun ketukNama(nama: String) { aturan.onNodeWithContentDescription(nama).performClick(); aturan.waitForIdle() }
    private fun tampak(teks: String) = aturan.onNodeWithText(teks).assertIsDisplayed()
    private fun tidakAda(teks: String) = assertEquals(0, aturan.onAllNodesWithText(teks).fetchSemanticsNodes().size, teks)
    private fun ganti(dari: String, ke: String) { ketukNama("Ganti cabang, sekarang $dari"); ketuk(ke) }
    private fun tab(nama: String) = ketukNama(nama)
    private fun keCabang() { tab("Lainnya"); ketuk("Cabang") }
    private fun keSemua() { ketukNama("Ganti cabang, sekarang Dago"); ketuk("Lihat semua cabang") }

    @Test fun satuTempatTidakMelihatApaPunSelainSatuBaris() {
        satuTempat()
        buka()
        for (t in listOf("Beranda", "Hitung", "Catat")) {
            tab(t)
            assertEquals(0, aturan.onAllNodesWithText("Cabang", substring = true).fetchSemanticsNodes().size, t)
            tidakAda("Pindah bahan")
        }
        tab("Lainnya")
        tampak("1 cabang")
        ketuk("Cabang")
        tampak("Punya lebih dari satu tempat?")
    }

    @Test fun menambahCabangKeduaMenamaiYangPertama() {
        satuTempat()
        buka()
        keCabang()
        ketuk("Tambah cabang")
        ketuk("Simpan")
        tampak("Isi nama cabang yang sekarang")
        aturan.onNodeWithContentDescription("Nama cabang yang sekarang").performTextReplacement("Dago")
        ketuk("Simpan")
        tampak("Isi nama cabang barunya")
        aturan.onNodeWithContentDescription("Nama cabang baru").performTextReplacement("dago ")
        ketuk("Simpan")
        tampak("Nama itu sudah dipakai")
        aturan.onNodeWithContentDescription("Nama cabang baru").performTextReplacement("Buah Batu")
        ketuk("Simpan")
        tampak("Buah Batu ditambahkan. Mulai dari hitung stok awalnya.")
        assertEquals(listOf(Cabang.PERTAMA, "Dago"), usaha().semuaCabang.first().run { listOf(id, nama) })
        assertEquals(36, usaha().semuaCabang.last().id.length)
        ketuk("Buka")
        tampak("Sekarang di cabang Buah Batu")
        tampak("Cabang Buah Batu")
    }

    @Test fun gantiCabangTetapDiTabYangSamaDanIsiannyaKembali() {
        tigaCabang()
        buka()
        tab("Hitung")
        ketuk("Mulai hitung")
        tampak("Cabang Dago")
        ketuk("Stoknya habis")
        ketukNama("Simpan dan tutup")
        tampak("Lanjutkan hitungan")
        ganti("Dago", "Antapani")
        tampak("Cabang Antapani")
        // Masih di tab Hitung, dengan rak cabang ini yang belum diisi.
        tampak("Hitung stok")
        tampak("Mulai hitung")
        ganti("Antapani", "Dago")
        tampak("Lanjutkan hitungan")
        assertEquals(1, usaha().hitungan.terisi)
        assertEquals(0, usaha("anta").hitungan.terisi)
    }

    @Test fun pilihanCabangMenyebutKeadaannya() {
        tigaCabang()
        buka()
        ketukNama("Ganti cabang, sekarang Dago")
        tampak("Hilang Rp207.500\u00A0· 43,2%")
        tampak("Hilang Rp12.000\u00A0· 4,7%")
        tampak("Belum dihitung")
    }

    @Test fun tutupCabangLaluUrungkan() {
        tigaCabang()
        buka()
        keCabang()
        // Tiga sudah buka: tidak ada tombol yang tidak bisa ditekan, hanya penjelasannya.
        tidakAda("Tambah cabang")
        tampak("Paling banyak 3 cabang yang buka. Tutup salah satu dulu untuk menambah.")
        ketuk("Dago")
        ketuk("Tutup cabang ini")
        tampak("Tutup Dago?")
        tampak("Cabang ini tidak bisa dibuka lagi dan tidak bisa dicatat lagi. Laporannya tetap ada.")
        ketuk("Tutup cabang")
        // Yang sedang dibuka ditutup: cabang berikutnya langsung terbuka.
        tampak("Dago ditutup. Laporannya tetap ada.")
        assertEquals("batu", setelan().cabang)
        ketuk("Urungkan")
        assertTrue(usaha().semuaCabang.all { it.ditutup == null })
        ketuk("Cabang")
        ketuk("Antapani")
        ketuk("Tutup cabang ini")
        ketuk("Tutup cabang")
        tampak("Sudah ditutup")
        // Yang sudah ditutup hanya bisa dibaca; satu-satunya jalan kembali adalah Urungkan.
        assertEquals(0, aturan.onAllNodesWithText("Buka lagi", substring = true).fetchSemanticsNodes().size)
        ketuk("Urungkan")
        assertTrue(usaha().semuaCabang.all { it.ditutup == null })
    }

    @Test fun kirimLaluTerimaBahan() {
        tigaCabang()
        buka()
        tab("Catat")
        ketuk("Pindah bahan")
        tampak("Belum ada bahan yang dipindah")
        ketuk("Catat pindah bahan")
        ketuk("Simpan")
        tampak("Pilih cabang tujuannya")
        aturan.onAllNodesWithText("Buah Batu")[1].performClick()
        aturan.onNodeWithText("Susu UHT full cream").performScrollTo().performClick()
        aturan.onNodeWithContentDescription("Jumlah").performScrollTo().performTextReplacement("9")
        tampak("Di hitungan terakhir, sisa di Dago hanya 5 kotak.".replace("5 kotak", "5\u00A0kotak"))
        aturan.onNodeWithContentDescription("Jumlah").performTextReplacement("4")
        aturan.onNodeWithText("Nilainya Rp74.000, memakai harga di Dago.").performScrollTo().assertIsDisplayed()
        ketuk("Simpan")
        tampak("Tersimpan. Tandai lagi kalau sudah sampai di Buah Batu.")
        tampak("Di jalan")
        usaha().tambahan.semuaPindah.single().pindah!!.let { assertEquals(listOf(Cabang.PERTAMA, "batu", 4.0, 74_000L), listOf(it.dari, it.ke, it.jumlah, it.nilaiRp)) }
        ketukNama("Kembali")
        tampak("Pindah ke Buah Batu", sebagian = true)
        aturan.onNode(hasScrollToIndexAction()).performScrollToIndex(0)

        ganti("Dago", "Buah Batu")
        tampak("1 kiriman menunggu ditandai sampai")
        ketuk("Pindah bahan")
        ketuk("4\u00A0kotak Susu UHT full cream")
        tampak("Sudah sampai di Buah Batu?")
        aturan.onNodeWithContentDescription("Jumlah").performTextReplacement("3")
        aturan.onNodeWithText("Kurang 1\u00A0kotak di jalan. Ditulis terpisah, tidak masuk selisih cabang mana pun.").assertExists()
        ketuk("Tandai sudah sampai")
        tampak("Sampai 3 dari 4")
        assertEquals(1.0, usaha().tambahan.semuaPindah.single().kurang)
        ketuk("Urungkan")
        tampak("Di jalan")
        assertNull(usaha().tambahan.semuaPindah.single().terima)
    }

    @Test fun pindahDenganCabangTertutupHanyaDibaca() {
        tigaCabang()
        dikirim()
        BasisData(konteks).simpanTambahan(Cabang("batu", lalu(30), "Buah Batu", lalu(0)))
        buka()
        tab("Catat")
        ketuk("Pindah bahan")
        ketuk("6\u00A0kotak Susu UHT full cream")
        tampak("Buah Batu sudah ditutup, jadi catatan pindah ini tidak bisa diubah lagi.")
        tidakAda("Sudah sampai di Buah Batu?")
    }

    private fun tampak(teks: String, sebagian: Boolean) = aturan.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(teks, substring = sebagian))

    @Test fun membetulkanDanMenghapusKiriman() {
        tigaCabang()
        dikirim(sampai = 6.0)
        val u = usaha()
        val lama = u.tambahan.semuaPindah.single()
        val urungkan = u.ubahPindah(lama, 3.0, lama.saat)
        // Yang diterima ikut, karena dulu memang disalin dari yang dikirim.
        u.tambahan.semuaPindah.single().let { assertEquals(listOf(3.0, 3.0, 55_500L), listOf(it.jumlah, it.terima!!.jumlah, it.pindah!!.nilaiRp)) }
        assertEquals(listOf(Perubahan.PINDAH, Perubahan.TERIMA), u.tambahan.semua.filterIsInstance<Perubahan>().map { it.jenis }.sorted())
        urungkan()
        assertEquals(lama, u.tambahan.semuaPindah.single())
        val kembalikan = u.hapusPindah(lama)
        assertTrue(usaha().tambahan.semuaPindah.isEmpty())
        kembalikan()
        assertEquals(lama, usaha().tambahan.semuaPindah.single())
        assertTrue(u.tambahan.semua.none { it is Perubahan })
    }

    @Test fun semuaCabangDanPetunjuknya() {
        tigaCabang()
        buka()
        keSemua()
        tampak("Rp219.500")
        tampak("Baru 2 dari 3 cabang yang dihitung")
        tampak("Mungkin ada bahan yang pindah")
        ketuk("Bukan pindah bahan")
        tidakAda("Mungkin ada bahan yang pindah")
        ketuk("Urungkan")
        ketuk("Catat pindah bahan")
        // Sudah terisi; tinggal disimpan.
        ketuk("Simpan")
        tampak("Pindah Susu UHT full cream tersimpan")
        tampak("Rp108.500")
        tidakAda("Mungkin ada bahan yang pindah")
        aturan.onNodeWithText("Rp96.500").performScrollTo().performClick()
        aturan.waitForIdle()
        // Dibuka dari Semua cabang: langsung ke Berandanya.
        tampak("Cabang Dago")
    }

    @Test fun cabangYangDitutupTetapAdaLaporannya() {
        tigaCabang()
        val basis = BasisData(konteks)
        basis.simpanTambahan(Cabang("batu", lalu(30), "Buah Batu", lalu(0)))
        buka()
        keSemua()
        aturan.onNodeWithText("Baru 1 dari 2 cabang yang dihitung\nTermasuk 1 cabang yang sudah ditutup.").assertIsDisplayed()
        aturan.onNodeWithText("Buah Batu").performScrollTo().performClick()
        aturan.waitForIdle()
        aturan.onNodeWithText(", sudah ditutup", substring = true).assertExists()
        tampak("Laporan terakhir")
    }

    @Test fun ekspordanMasukkanMembawaSemuaCabang() {
        tigaCabang()
        dikirim(sampai = 5.0)
        val u = usaha()
        val tabel = Ekspor(u).tabel(konteks.resources)
        assertEquals("Cabang", tabel.first().kolom.first())
        assertEquals(8, tabel.first().baris.size)
        assertEquals(1, tabel.single { it.nama == "Pindah bahan" }.baris.size)
        val file = ByteArrayOutputStream().also { tulisExcel(tabel, it) }.toByteArray()
        val dibuka = (bukaEkspor(file.inputStream()) as HasilBuka.Siap).file.isi
        assertEquals(u.untukCadangan().butir().map { it.sidik }.toSet(), dibuka.butir().map { it.sidik }.toSet())
        assertEquals(3, dibuka.tambahan.count { it is Cabang })
    }

    @Test fun eksporSatuTempatTidakBerubah() {
        satuTempat()
        BasisData(konteks).simpanHitungan(hitung(Cabang.PERTAMA, 1, 5.0, 3.5))
        val tabel = Ekspor(usaha()).tabel(konteks.resources)
        assertEquals("Waktu hitung", tabel.first().kolom.first())
        assertTrue(tabel.none { it.nama == "Pindah bahan" })
    }

    private fun kabarTampil() = shadowOf(konteks.getSystemService(NotificationManager::class.java)).allNotifications
        .map { it.extras.getCharSequence("android.text").toString() }.toSet()

    @Test fun pengingatMenyebutCabangnya() {
        shadowOf(konteks).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        tigaCabang()
        val jadwal = usaha().jadwalIngat()!!
        assertTrue(jadwal.cabang.isNotEmpty())
        val p = Pengingat(konteks)
        p.atur(Instant.now(), 2, usaha().cabangBuka.take(2))
        p.tampilkan()
        assertEquals(setOf("Di Dago dan Buah Batu, ada 2 bahan yang perlu dihitung."), kabarTampil())
        val maksud = shadowOf(shadowOf(konteks.getSystemService(NotificationManager::class.java)).allNotifications.single().contentIntent).savedIntent
        assertEquals(Cabang.PERTAMA, maksud.getStringExtra(TUJUAN_CABANG))
    }

    @Test fun kabarLinkMemeriksaSemuaCabang() = runBlocking {
        shadowOf(konteks).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val relay = RelayTiruan(Instant.parse("2026-12-18T13:30:00Z"))
        val bahan = HitungUji.hitungan
        val link = listOf(Cabang.PERTAMA, "batu").associateWith { c ->
            LinkHitung(relay, "https://hitung.contoh.id", DrafHp(konteks, perCabang("link", c))) { relay.kini }.apply { assertNull(buat("Kopi Rindang", bahan)) }
        }
        val nama = mapOf(Cabang.PERTAMA to "Dago", "batu" to "Buah Batu")
        fun semua() = link.map { (c, l) -> LinkDiperiksa(c, nama[c], l.aktif, 0) }
        val k = KabarLink(konteks, relay) { relay.kini }
        k.atur(true, semua(), Cabang.PERTAMA)
        link.values.forEachIndexed { i, l -> relay.kirim(l.tautan(l.aktif!!), "x$i", "Dimas", bahan.map { 2.0 }) }
        k.periksa()
        assertEquals(setOf("Dari cabang Dago. Buka untuk memeriksa dan menyetujuinya.", "Dari cabang Buah Batu. Buka untuk memeriksa dan menyetujuinya."), kabarTampil())
        // Dago dibuka: kabarnya hilang, kabar Buah Batu tetap ada.
        k.atur(true, semua(), Cabang.PERTAMA)
        assertEquals(setOf("Dari cabang Buah Batu. Buka untuk memeriksa dan menyetujuinya."), kabarTampil())
        val maksud = shadowOf(shadowOf(konteks.getSystemService(NotificationManager::class.java)).allNotifications.single().contentIntent).savedIntent
        assertEquals("batu", maksud.getStringExtra(TUJUAN_CABANG))
        k.atur(false, semua(), Cabang.PERTAMA)
        assertTrue(kabarTampil().isEmpty())
    }

    @Test fun notifikasiMembukaCabangYangBenar() {
        tigaCabang()
        val titipan = TitipanImpor().apply { keCabang = "batu"; keHitung = true }
        buka(titipan = titipan)
        tampak("Hitung stok")
        tampak("Cabang Buah Batu")
        assertFalse(titipan.keHitung)
        assertNull(titipan.keCabang)
        assertEquals("batu", setelan().cabang)
    }

    private fun potret(nama: String) {
        aturan.waitForIdle()
        aturan.terbaca(nama)
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    @Test fun potretBeranda() { tigaCabang(); buka(); potret("cabang-beranda") }

    @Test @Config(qualifiers = "w320dp-h800dp-xhdpi", fontScale = 2f)
    fun potretBerandaBesar() { tigaCabang(); buka(); potret("cabang-beranda-320-huruf-200") }

    @Test fun potretPilih() { tigaCabang(); buka(); ketukNama("Ganti cabang, sekarang Dago"); potret("cabang-pilih") }

    @Test @Config(qualifiers = "w320dp-h800dp-xhdpi", fontScale = 2f)
    fun potretPilihBesar() { tigaCabang(); buka(gelap = true); ketukNama("Ganti cabang, sekarang Dago"); potret("cabang-pilih-320-huruf-200-gelap") }

    @Test fun potretKelola() { tigaCabang(); buka(); keCabang(); potret("cabang-kelola") }

    @Test fun potretKelolaKosong() { satuTempat(); buka(); keCabang(); potret("cabang-kosong") }

    @Test fun potretTambah() { satuTempat(); buka(); keCabang(); ketuk("Tambah cabang"); potret("cabang-tambah") }

    @Test @Config(qualifiers = "w360dp-h1400dp-xhdpi")
    fun potretSemua() { tigaCabang(); dikirim("p2", 20, 5.0); dikirim("p3"); buka(); keSemua(); potret("cabang-semua") }

    @Test @Config(qualifiers = "w320dp-h1400dp-xhdpi")
    fun potretSemuaGelap() { tigaCabang(); dikirim("p2", 20, 5.0); buka(gelap = true); keSemua(); potret("cabang-semua-320-gelap") }

    @Test @Config(qualifiers = "w320dp-h2600dp-xhdpi", fontScale = 2f)
    fun potretSemuaBesar() { tigaCabang(); dikirim("p2", 20, 5.0); buka(); keSemua(); potret("cabang-semua-320-huruf-200") }

    @Test fun potretCatat() { tigaCabang(); dikirim(); buka(); tab("Catat"); potret("cabang-catat") }

    @Test @Config(qualifiers = "w360dp-h1100dp-xhdpi")
    fun potretPindah() { tigaCabang(); buka(); keSemua(); ketuk("Catat pindah bahan"); potret("pindah-lembar") }

    @Test @Config(qualifiers = "w320dp-h1900dp-xhdpi", fontScale = 2f)
    fun potretPindahBesar() { tigaCabang(); buka(gelap = true); keSemua(); ketuk("Catat pindah bahan"); potret("pindah-lembar-320-huruf-200-gelap") }

    @Test fun potretTerima() {
        tigaCabang(); dikirim(); buka(); tab("Catat"); ketuk("Pindah bahan"); ketuk("6\u00A0kotak Susu UHT full cream")
        aturan.onNodeWithContentDescription("Jumlah").performTextReplacement("5")
        potret("pindah-terima")
    }

    @Test @Config(qualifiers = "w320dp-h800dp-xhdpi")
    fun potretDaftarPindah() {
        tigaCabang(); dikirim("p1", 9, 5.0); dikirim("p2", 5, 0.0); dikirim("p3", 3, 6.0); dikirim()
        dikirim("p4"); buka(); tab("Catat"); ketuk("Pindah bahan"); potret("pindah-daftar-320")
    }

    @Test fun potretTutup() { tigaCabang(); dikirim(); buka(); keCabang(); ketuk("Dago"); ketuk("Tutup cabang ini"); potret("cabang-tutup") }

    @Test fun satuCabangDenganKepalanya() {
        tigaCabang()
        buka(server = ServerTiruan())
        keCabang()
        ketuk("Buah Batu")
        tampak("Cabang Buah Batu")
        tampak("Kepala cabang")
        potret("cabang-satu")
        // Kembali ke daftarnya dulu, bukan keluar dari halaman cabang.
        ketukNama("Kembali")
        tampak("Antapani")
    }

    @Test fun potretUbahNama() { tigaCabang(); buka(); keCabang(); ketuk("Dago"); ketuk("Ganti nama cabang"); potret("cabang-nama") }

    @Test fun potretIsiHitung() { tigaCabang(); buka(); tab("Hitung"); ketuk("Mulai hitung"); potret("cabang-isi-hitung") }
}
