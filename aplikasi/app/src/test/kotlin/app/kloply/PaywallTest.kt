package app.kloply

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import app.kloply.mesin.BATAS_BAHAN
import app.kloply.mesin.Bahasa
import app.kloply.mesin.Paket
import app.kloply.mesin.Rentang
import app.kloply.mesin.StatusLangganan
import app.kloply.mesin.bahasa
import app.kloply.mesin.tanggalTahun
import app.kloply.tema.TemaKloply
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private const val KECIL = "w320dp-h640dp-xhdpi"

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class PaywallTest {
    @get:Rule(order = 0) val bahasaUji = BahasaUji()
    @get:Rule(order = 1) val aturan = createAndroidComposeRule<ComponentActivity>()
    private val konteks get() = RuntimeEnvironment.getApplication()
    private val zona = ZoneId.of("Asia/Makassar")
    private var kini = TokoTiruan.KINI
    private val toko = TokoTiruan()
    private val simpanan = SimpananDrafUji()
    private val langganan by lazy { Langganan(simpanan, toko, null, zona) { kini } }

    /** [bahan] jumlah semua bahan yang dihitung. [nyala] false: seperti rakitan yang saklarnya mati. */
    private fun usaha(bahan: Int = 0, nyala: Boolean = true): Usaha {
        val basis = BasisData(konteks)
        val buku = BukuCatatan(basis) { kini }
        val jual = BukuPenjualan(basis, DrafHp(konteks), zona) { kini }
        val daftar = DaftarMenu(basis, buku, jual::pernah)
        val setup = SetupAwal(DrafHp(konteks, "setup")).apply {
            kenal = true; jenis = JenisUsaha.KOPI; nama = "Kedai Teduh"; jam = LocalTime.of(21, 30); pasangContoh(daftar); selesai = true; tanpaAkun = true
        }
        val contoh = daftar.bahanDihitung.first()
        (daftar.bahanDihitung.size until bahan).forEach { i -> daftar.taruh(contoh.copy(id = "tambahan-$i", nama = "Bahan tambahan nomor $i", dihitung = true)) }
        val riwayat = BukuHitungan(basis, zona, { setup.jam }) { kini }
        val tambahan = BukuTambahan(basis)
        val pantauan = if (nyala) Pantauan(langganan, daftar, buku, tambahan) else null
        return Usaha(
            HitunganStok(SimpananHp(konteks)) { bahanHitung(daftar, riwayat, pantauan?.dipantau) }, buku, daftar, jual, riwayat, setup,
            Setelan(DrafHp(konteks, "setelan")), link = LinkHitung(RelayTiruan(kini), "https://hitung.contoh.id", DrafHp(konteks, "link")) { kini }, tambahan = tambahan, pantauan = pantauan,
        )
    }

    private fun buka(u: Usaha, gelap: Boolean = false) {
        aturan.setContent { TemaKloply(gelap) { AlurUtama(u) } }
        aturan.waitForIdle()
    }

    private fun keTab(nama: String) = aturan.onNodeWithContentDescription(nama).performClick()
    private fun ketuk(teks: String) { aturan.onNodeWithText(teks).performClick(); aturan.waitForIdle() }
    private fun ada(teks: String) = aturan.onNodeWithText(teks, substring = true).assertExists()
    private fun tidakAda(teks: String) = aturan.onAllNodesWithText(teks, substring = true).assertCountEquals(0)
    private fun gulir(teks: String) = aturan.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(teks))
    private fun potret(nama: String) {
        aturan.waitForIdle()
        aturan.terbaca(nama)
        captureScreenRoboImage("build/tangkapan/$nama.png")
    }

    /** Masa cobanya sudah habis. */
    private fun cobaHabis() { langganan.mulaiCoba(); kini += Duration.ofDays(15); langganan.lihatJam() }
    private fun beliDulu(status: StatusLangganan = StatusLangganan.AKTIF) = runBlocking {
        toko.punya = listOf(Pembelian("t", Paket.PRO, status, true, kini))
        langganan.selaraskan()
    }

    private fun bukaPaywallLink() { keTab("Hitung"); gulir("Bagikan link hitung"); ketuk("Bagikan link hitung") }

    @Test fun saklarMatiTidakAdaYangBerubah() {
        val u = usaha(bahan = 30, nyala = false)
        buka(u)
        assertNull(u.hak.batasBahan)
        assertEquals(30, u.hitungan.bahan.size)
        keTab("Lainnya")
        tidakAda("Langganan")
        keTab("Hitung")
        tidakAda("tidak dipantau")
        gulir("Bagikan link hitung")
        ketuk("Bagikan link hitung")
        tidakAda("ada di Pro")
    }

    @Test fun cobaDariLinkLaluLangsungTerbuka() {
        buka(usaha())
        bukaPaywallLink()
        ada("Bagikan hitungan ke karyawan")
        ada("Kalau mau lanjut, bulanan")
        ada("Rp39.000")
        ada("Tanpa kartu. Tanggal ${tanggalTahun(LocalDate.of(2027, 1, 1))} kembali ke Gratis, tidak ada tagihan.")
        ketuk("Coba Pro gratis 14 hari")
        aturan.mainClock.advanceTimeBy(1000)
        aturan.waitForIdle()
        assertTrue(langganan.hak.coba)
        tidakAda("Coba Pro gratis")
        assertNull(toko.dibeli)
    }

    @Test fun batasCabangMengikutiPaket() {
        val u = usaha()
        assertFalse(u.bolehTambahCabang(1))
        beliDulu()
        assertFalse(u.bolehTambahCabang(1))
        runBlocking {
            toko.punya = listOf(Pembelian("u", Paket.USAHA, StatusLangganan.AKTIF, true, kini))
            langganan.selaraskan()
        }
        assertTrue(u.bolehTambahCabang(2))
        assertFalse(u.bolehTambahCabang(3))
        assertTrue(usaha(nyala = false).bolehTambahCabang(2))
    }

    @Test fun cabangKeduaMengarahKeHalamanPaket() {
        buka(usaha())
        keTab("Lainnya")
        gulir("Cabang")
        ketuk("Cabang")
        tidakAda("Tambah cabang")
        ada("Paketmu untuk 1 cabang")
        potret("cabang-batas-paket")
        ketuk("Lihat paket")
        ada("Pilih paket")
    }

    @Test fun paketSatuCabangBertanyaSebelumBerpindah() {
        val basis = BasisData(konteks)
        basis.simpanTambahan(Cabang(Cabang.PERTAMA, kini, "Dago"))
        basis.simpanTambahan(Cabang("batu", kini, "Buah Batu"))
        val u = usaha()
        buka(u)
        aturan.onNodeWithContentDescription("Ganti cabang, sekarang Dago").performClick()
        ketuk("Buah Batu")
        ada("Setelah pindah, Dago tidak dicatat dulu.")
        assertEquals(Cabang.PERTAMA, u.setelan.cabang)
        potret("cabang-pakai")
        ketuk("Pakai Buah Batu")
        assertEquals("batu", u.setelan.cabang)
    }

    @Test fun ditutupTidakMengubahApaPun() {
        buka(usaha())
        bukaPaywallLink()
        ketuk("Tetap pakai Gratis")
        tidakAda("Kalau mau lanjut")
        assertEquals(Paket.GRATIS, langganan.hak.paket)
        assertTrue(langganan.catatan.bolehCoba)
    }

    @Test fun setelahMasaCobaMemilihHargaLaluMembeli() {
        cobaHabis()
        buka(usaha())
        bukaPaywallLink()
        ada("Masa cobamu selesai")
        // Bulanan terpilih sejak awal, dan nominal di tombolnya mengikuti pilihannya.
        aturan.onNode(hasText("Bulanan")).assertIsSelected()
        ada("Langganan Rp39.000/bulan")
        aturan.onNode(hasText("Tahunan")).performScrollTo().performClick()
        ada("Diperpanjang otomatis tiap tahun")
        ketuk("Langganan Rp349.000/tahun")
        aturan.mainClock.advanceTimeBy(1000)
        aturan.waitForIdle()
        assertEquals(true, toko.dibeli?.tahunan)
        assertEquals(Paket.PRO, langganan.hak.paket)
        tidakAda("Tetap pakai Gratis")
    }

    @Test fun galatPembelianDitulisDiLembarnya() {
        cobaHabis()
        toko.hasil = HasilBeli.SAMBUNGAN
        buka(usaha())
        bukaPaywallLink()
        ketuk("Langganan Rp39.000/bulan")
        ada("Belum ada tagihan")
        ketuk("Pulihkan pembelian")
        ada("Tidak ada langganan aktif")
        assertEquals(Paket.GRATIS, langganan.hak.paket)
    }

    @Test fun hargaGagalAtauBelumDijual() {
        cobaHabis()
        toko.putus = true
        buka(usaha())
        bukaPaywallLink()
        ada("Harganya belum bisa diambil")
        toko.putus = false
        toko.belumDijual = true
        ketuk("Coba lagi")
        ada("Langganan belum tersedia")
        // Tidak ada nominal, jadi tidak ada yang bisa dibeli.
        ketuk("Langganan")
        assertNull(toko.dibeli)
    }

    @Test fun lebihDariLimaBelasBahanTidakDihapus() {
        cobaHabis()
        val u = usaha(bahan = 100)
        buka(u)
        assertEquals(BATAS_BAHAN, u.hitungan.bahan.size)
        assertEquals(100, u.daftar.bahanDihitung.size)
        assertEquals(BATAS_BAHAN, assertNotNull(u.pantauan!!.pilihan).size)
        // Berlangganan: semuanya kembali.
        beliDulu()
        aturan.waitForIdle()
        assertEquals(100, u.hitungan.bahan.size)
    }

    @Test @Config(qualifiers = "w360dp-h1400dp-xhdpi")
    fun mengganti15Bahan() {
        cobaHabis()
        val u = usaha(bahan = 20)
        buka(u)
        ketuk("Pilih 15 bahan")
        ada("15 dari 15 dipilih")
        val nama = u.daftar.bahanDihitung.associate { it.id to it.nama }
        val awal = u.pantauan!!.pilihan!!
        val masuk = nama.keys.first { it !in awal }
        aturan.onNodeWithText(nama.getValue(masuk)).performScrollTo().performClick()
        ada("Sudah 15 bahan")
        aturan.onNodeWithText(nama.getValue(masuk)).assertIsOff()
        aturan.onNodeWithText(nama.getValue(awal.first())).performScrollTo().performClick()
        aturan.onNodeWithText(nama.getValue(masuk)).performScrollTo().performClick()
        aturan.onNodeWithText(nama.getValue(masuk)).assertIsOn()
        potret("paywall-pilih-bahan")
        ketuk("Simpan pilihan")
        assertTrue(masuk in u.pantauan!!.pilihan!!)
        assertTrue(u.hitungan.bahan.any { it.id == masuk })
        ketuk("Urungkan")
        assertEquals(awal, u.pantauan!!.pilihan)
    }

    @Test fun riwayatLamaTidakTampilTetapiTetapAda() {
        val u = usaha()
        val kopi = u.daftar.cariMenu("Kopi susu gula aren")!!
        fun jual(hari: LocalDate) = u.jual.simpan(u.jual.baru(Rentang(hari), listOf(Terjual(kopi.id, kopi.nama, 5, 18_000)), saat = hari.atTime(12, 0).atZone(zona).toInstant()), emptyList())
        jual(LocalDate.of(2026, 8, 1))
        jual(LocalDate.of(2026, 12, 17))
        buka(u)
        keTab("Catat")
        gulir("Paket Gratis menampilkan riwayat 3 bulan terakhir. Yang lebih lama tetap tersimpan.")
        assertEquals(2, u.jual.isi.size)
    }

    @Test fun barisLanggananDanPusatLangganan() {
        beliDulu()
        buka(usaha())
        keTab("Lainnya")
        ketuk("Langganan")
        ada("Diperpanjang otomatis")
        ketuk("Atur langganan di Google Play")
        val niat = shadowOf(aturan.activity).nextStartedActivity ?: shadowOf(konteks).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, niat.action)
        assertEquals("https://play.google.com/store/account/subscriptions?sku=kloply_pro&package=${konteks.packageName}", niat.dataString)
    }

    @Test fun usahaHanyaTampilBilaDijual() {
        toko.adaUsaha = false
        buka(usaha())
        keTab("Lainnya")
        ketuk("Langganan")
        ketuk("Lihat semua paket")
        ada("Cek selisih tetap gratis selamanya.")
        tidakAda("Usaha")
        aturan.onNodeWithContentDescription("Tutup").performClick()
        aturan.waitForIdle()
        aturan.onNodeWithText("Langganan").assertIsDisplayed()
    }

    private fun potretPaywall(nama: String, coba: Boolean, gelap: Boolean = false, banding: Boolean = false) {
        if (!coba) cobaHabis()
        buka(usaha(), gelap)
        bukaPaywallLink()
        if (banding) { aturan.onNodeWithText("Bandingkan Gratis dan Pro").performScrollTo().performClick() }
        potret(nama)
    }

    @Test fun potretCoba() = potretPaywall("paywall-coba", coba = true)
    @Test fun potretCobaGelap() = potretPaywall("paywall-coba-gelap", coba = true, gelap = true)
    @Test @Config(qualifiers = KECIL) fun potretCobaKecil() = potretPaywall("paywall-coba-320", coba = true)
    @Test @Config(qualifiers = KECIL, fontScale = 2f) fun potretCobaHurufBesar() = potretPaywall("paywall-coba-huruf-besar", coba = true)
    @Test fun potretCobaBanding() = potretPaywall("paywall-coba-banding", coba = true, banding = true)
    @Test fun potretBayar() = potretPaywall("paywall-bayar", coba = false)
    @Test fun potretBayarGelap() = potretPaywall("paywall-bayar-gelap", coba = false, gelap = true, banding = true)
    @Test @Config(qualifiers = KECIL) fun potretBayarKecil() = potretPaywall("paywall-bayar-320", coba = false)
    @Test @Config(qualifiers = KECIL, fontScale = 2f) fun potretBayarHurufBesar() = potretPaywall("paywall-bayar-huruf-besar", coba = false)

    /** Terjemahannya lebih panjang di beberapa tempat, jadi dilihat di layar tersempit. */
    @Test @Config(qualifiers = KECIL) fun potretBayarInggris() {
        RuntimeEnvironment.setQualifiers("+en")
        bahasa = Bahasa.EN
        aturan.activityRule.scenario.recreate()
        cobaHabis()
        buka(usaha())
        aturan.onNodeWithContentDescription(aturan.activity.getString(R.string.tab_hitung)).performClick()
        gulir(aturan.activity.getString(R.string.link_bagikan))
        ketuk(aturan.activity.getString(R.string.link_bagikan))
        potret("paywall-bayar-inggris-320")
    }

    private fun potretPaket(nama: String, pilih: String? = null, gelap: Boolean = false) {
        buka(usaha(), gelap)
        keTab("Lainnya")
        ketuk("Langganan")
        ketuk("Lihat semua paket")
        if (pilih != null) { aturan.onAllNodesWithText(pilih).onFirst().performClick(); aturan.waitForIdle() }
        potret(nama)
    }

    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi") fun potretPaketPro() = potretPaket("paket-pro")
    @Test @Config(qualifiers = "w360dp-h1000dp-xhdpi") fun potretPaketUsahaGelap() = potretPaket("paket-usaha-gelap", "Usaha", gelap = true)
    @Test @Config(qualifiers = KECIL) fun potretPaketGratis() = potretPaket("paket-gratis-320", "Gratis")
    @Test @Config(qualifiers = "w320dp-h1600dp-xhdpi", fontScale = 2f) fun potretPaketHurufBesar() = potretPaket("paket-pro-huruf-besar")

    @Test @Config(qualifiers = KECIL, fontScale = 2f) fun potretPaketUsahaHurufBesar() = potretPaket("paket-usaha-huruf-besar", "Usaha")

    @Test fun potretLembarLangganan() {
        cobaHabis()
        buka(usaha(bahan = 20))
        keTab("Lainnya")
        ketuk("Langganan")
        potret("langganan-gratis")
    }

    @Test fun potretLembarLanggananPro() {
        beliDulu(StatusLangganan.BERHENTI)
        buka(usaha(), gelap = true)
        keTab("Lainnya")
        ketuk("Langganan")
        potret("langganan-pro-gelap")
    }

    private fun potretKabar(nama: String, siapkan: () -> Unit, bahan: Int = 0) {
        siapkan()
        buka(usaha(bahan))
        gulir(aturan.activity.getString(R.string.kabar_tutup))
        potret(nama)
        aturan.onNodeWithText("Oke").performSemanticsAction(SemanticsActions.OnClick)
        aturan.waitForIdle()
        assertNull(langganan.kabar)
    }

    @Test fun potretKabarAkanHabis() = potretKabar("kabar-akan-habis", { langganan.mulaiCoba(); kini += Duration.ofDays(13); langganan.lihatJam() })
    @Test fun potretKabarHabis() = potretKabar("kabar-habis", ::cobaHabis, bahan = 20)
    @Test @Config(qualifiers = KECIL, fontScale = 2f) fun potretKabarBayar() = potretKabar("kabar-bayar-huruf-besar", { beliDulu(StatusLangganan.DITAHAN) })
}
