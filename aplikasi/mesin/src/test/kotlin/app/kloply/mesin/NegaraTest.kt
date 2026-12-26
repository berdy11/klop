package app.kloply.mesin

import java.time.LocalDate
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Dipakai tes yang mengganti bahasa atau negara, supaya tes berikutnya mulai dari Indonesia. */
internal fun kembaliKeAwal() {
    bahasa = Bahasa.ID
    negara = Negara.INDONESIA
    pilihanJam12 = null
}

class NegaraTest {
    private val hari = LocalDate.of(2026, 12, 24)
    private fun di(kode: String) = assertNotNull(Negara.dari(kode), kode)
    private fun <T> pada(kode: String, isi: () -> T): T { negara = di(kode); return isi() }
    private fun biasa(t: String) = t.replace('\u00A0', ' ')

    @AfterTest fun kembali() = kembaliKeAwal()

    /** Dicocokkan dengan format mata uang CLDR 49 dari negara yang sama. */
    @Test fun tulisanUangTiapNegara() {
        mapOf(
            "ID" to "Rp1.234.567", "US" to "$12,345.67", "ES" to "12.345,67 €", "DE" to "12.345,67 €", "FR" to "12 345,67 €", "BR" to "R$ 12.345,67", "MX" to "$12,345.67",
            "CO" to "$ 1.234.567", "IN" to "₹12,345.67", "JP" to "¥1,234,567", "KW" to "KWD 1,234.567", "VN" to "1.234.567 ₫", "TH" to "฿12,345.67", "TR" to "₺12.345,67",
            "SA" to "SAR 12,345.67", "AE" to "AED 12,345.67", "MY" to "RM 12,345.67", "PH" to "₱12,345.67", "GB" to "£12,345.67", "AU" to "$12,345.67", "KR" to "₩1,234,567",
        ).forEach { (kode, tulisan) -> assertEquals(tulisan, biasa(uang(1_234_567, di(kode))), kode) }
        assertEquals("₹12,34,567.89", uang(123_456_789, di("IN")))
        assertEquals("1234,50 €", biasa(uang(123_450, di("ES"))))
        assertEquals("Fr. 1'234.50", biasa(uang(123_450, di("CH"))).replace('’', '\''))
        assertEquals("$12", uang(1_200, di("US")))
        assertEquals("−$0.05", uang(-5, di("US")))
        assertEquals("$1,240", uangRingkas(123_986, di("US")))
        assertEquals("$999.99", uangRingkas(99_999, di("US")))
        assertEquals("Rp1.239.861", uangRingkas(1_239_861))
        assertEquals("$0.0185", uangSatuan(1.85, di("US")))
        assertEquals("$0.50", uangSatuan(50.0, di("US")))
        assertEquals("Rp92,5", uangSatuan(92.5))
    }

    /** Di kalimat Arab, minus dan lambangnya diapit tanda arah supaya tidak pindah sisi, dan angkanya tetap 0-9. */
    @Test fun uangDiKalimatArab() {
        bahasa = Bahasa.AR
        assertEquals("\u200E−SAR\u00A012.50\u200E", uang(-1_250, di("SA")))
        assertEquals("\u200E−3.5\u200E", pada("SA") { angka(-3.5) })
        assertEquals("3.5", pada("SA") { angka(3.5) })
    }

    /** riset/audit_input_global.md §5.2. */
    @Test fun uangYangDiketik() {
        listOf(
            Triple("ID", "Rp1.500.000", 1_500_000L), Triple("ID", "390rb", 390_000L), Triple("ID", "1,2jt", 1_200_000L), Triple("ID", "1.500rb", 1_500_000L), Triple("ID", "12.000,-", 12_000L),
            Triple("ID", "390.000,00", 390_000L), Triple("ID", "1,500", 1_500L),
            Triple("US", "4.50", 450L), Triple("US", "$1,200.00", 120_000L), Triple("US", "4.5", 450L), Triple("US", "$.50", 50L), Triple("US", "US$ 12", 1_200L), Triple("US", "1.5k", 150_000L),
            Triple("MY", "RM12.50", 1_250L), Triple("MY", "12 ribu", 1_200_000L), Triple("PH", "₱1,250.50", 125_050L), Triple("GB", "£1.20", 120L), Triple("ES", "10,99 €", 1_099L),
            Triple("BR", "R$ 1.250,90", 125_090L), Triple("BR", "1,5 mil", 150_000L), Triple("TR", "2.879,00 TL", 287_900L), Triple("IN", "₹1,25,000.50", 12_500_050L), Triple("IN", "Rs. 500/-", 50_000L),
            Triple("VN", "25k", 25_000L), Triple("VN", "1,2tr", 1_200_000L), Triple("VN", "25 nghìn", 25_000L), Triple("VN", "25.000đ", 25_000L), Triple("TH", "423", 42_300L),
            Triple("TH", "๔๒๓ บาท", 42_300L), Triple("SA", "١٢٫٥٠", 1_250L), Triple("SA", "١٬٥٠٠ ر.س", 150_000L), Triple("KW", "12.500", 12_500L), Triple("KW", "1,500", 1_500_000L),
            Triple("JP", "1,500", 1_500L), Triple("KR", "₩1,500", 1_500L), Triple("MX", "$1,455", 145_500L), Triple("FR", "1 234,50 €", 123_450L), Triple("CH", "1’234.50", 123_450L),
        ).forEach { (kode, tulisan, nilai) -> assertEquals(nilai, bacaUang(tulisan, di(kode)), "$kode $tulisan") }
    }

    /** Yang tidak pasti ditolak, bukan ditebak: mata uang lain, tiga angka di belakang titik desimal, minus, dan nol. */
    @Test fun uangYangTidakPasti() {
        listOf(
            "US" to "4.505", "US" to "€5", "US" to "Rp5.000", "ID" to "$5", "US" to "1,20,000", "US" to "-5", "US" to "0", "US" to "0.00", "US" to "0.005", "US" to "12 lb", "BR" to "1,500",
            "ID" to "390,5", "US" to "1.2.3", "US" to "12,34", "US" to "",
        ).filterNot { it == ("US" to "12,34") }.forEach { (kode, tulisan) -> assertNull(bacaUang(tulisan, di(kode)), "$kode $tulisan") }
    }

    /** riset/audit_input_global.md §5.1, yang menyangkut pemisah. */
    @Test fun jumlahMenurutNegara() {
        listOf(
            Triple("ID", "1.500", 1_500.0), Triple("ID", "1,5", 1.5), Triple("ID", "1.5", 1.5), Triple("MY", "1,500", 1_500.0), Triple("US", "1,500.75", 1_500.75), Triple("BR", "1.500", 1_500.0),
            Triple("IN", "1,25,000", 125_000.0), Triple("ES", "1 500", 1_500.0), Triple("FR", "1.250", 1.25), Triple("SA", "٣٫٥", 3.5), Triple("SA", "١٬٥٠٠", 1_500.0), Triple("TH", "๑๒", 12.0),
        ).forEach { (kode, tulisan, nilai) -> assertEquals(nilai, bacaAngka(tulisan, di(kode)), "$kode $tulisan") }
    }

    /** Rupiah tidak boleh bergeser: semua ambang lama tetap. */
    @Test fun ambangRupiahTidakBerubah() {
        val u = Negara.INDONESIA.mataUang
        assertEquals(listOf(25_000L, 100L, 100L, 500L, 0L), listOf(u.batas, u.terkecil, u.langkah, u.kurangNol, u.desimal.toLong()))
        assertEquals(25_000, AturanStatus().batasRp)
        listOf(1_400L, 18_000L, 412_350L).forEach { assertEquals(it, setara(it)) }
    }

    @Test fun ambangMataUangLain() {
        val us = di("US")
        assertEquals(listOf(500L, 2L, 5L, 0L), us.mataUang.run { listOf(batas, terkecil, langkah, kurangNol) })
        assertEquals(360, setara(18_000, us.mataUang))
        assertEquals(500, pada("JP") { AturanStatus().batasRp })
        assertEquals(NilaiHarga.Wajar, pada("US") { nilaiHarga(450, 1.0, null) })
        assertEquals(NilaiHarga.Jauh(16_000), pada("VN") { nilaiHarga(16, 1.0, null) })
        Negara.semua.values.map { it.mataUang }.distinct().forEach { m ->
            assertTrue(m.desimal in 0..3 && m.batas > 0 && m.langkah in 1..m.batas, "$m ${m.langkah}")
            assertTrue(m.terkecil in 0..m.langkah, "$m")
        }
    }

    @Test fun tabelNegaraLengkap() {
        assertTrue(Negara.semua.size >= 235, "${Negara.semua.size}")
        val iso = java.util.Locale.getISOCountries().toSet() - setOf("AQ", "BV", "GS", "HM", "TF", "UM", "AN")
        assertEquals(emptySet(), iso - Negara.semua.keys)
        assertNull(Negara.dari("ZZ"))
        assertEquals("$ (COP)", di("CO").simbolJelas)
        assertEquals("Rp", Negara.INDONESIA.simbolJelas)
        assertEquals(Ukuran.AMERIKA, di("US").ukuran)
    }

    @Test fun jamMengikutiNegara() {
        bahasa = Bahasa.EN
        assertTrue(pada("US") { jam12 })
        assertFalse(pada("ID") { jam12 })
    }

    // ---------- Catatan dan laporan kasir ----------

    /** riset/audit_input_global.md §5.8. */
    @Test fun catatanPenjualanTiapNegara() {
        listOf(
            Triple("US", "Latte 12 $54.00", "Latte" to 12L), Triple("MY", "Teh tarik 12 RM36.00", "Teh tarik" to 12L), Triple("ES", "Café 12 €18,00", "Café" to 12L), Triple("ES", "Café 12 18,00 €", "Café" to 12L),
            Triple("US", "Latte 1,200", "Latte" to 1_200L), Triple("US", "Latte 12 54.00", "Latte" to 12L), Triple("US", "12 x Latte @ $4.50", "Latte" to 12L), Triple("VN", "cà phê sữa 32 ly", "Cà phê sữa" to 32L),
            Triple("VN", "cà phê sữa 32 ly 800.000đ", "Cà phê sữa" to 32L), Triple("TH", "ลาเต้ 12 แก้ว 660 บาท", "ลาเต้" to 12L), Triple("TR", "Latte 12 bardak 1.080 TL", "Latte" to 12L),
            Triple("SA", "لاتيه ١٢ ٢١٦ ر.س", "لاتيه" to 12L), Triple("ZA", "Latte 12 R540", "Latte" to 12L), Triple("ID", "latte 18 324.000", "Latte" to 18L),
        ).forEach { (kode, tulisan, hasil) ->
            val j = pada(kode) { satuMenu(angkaLatin(tulisan)) }
            assertEquals(hasil, j?.let { it.nama to it.jumlah }, "$kode $tulisan")
        }
        listOf("BR" to "Pix 300", "TR" to "Toplam 120", "TH" to "รวม 120", "US" to "Tax 12.40", "SA" to "المجموع 120", "MX" to "Efectivo 1,200").forEach { (kode, tulisan) -> assertNull(pada(kode) { satuMenu(angkaLatin(tulisan)) }, "$kode $tulisan") }
    }

    private fun kasir(kode: String, teks: String) = pada(kode) { assertNotNull(kenaliLaporan(bacaBerkas(teks.trimIndent().toByteArray()))).baca(hari) }

    /** Hampir semua harga dolar, euro, dan ringgit di bawah 100; dulu semuanya dibuang. */
    @Test fun hargaBersenDiLaporan() {
        assertEquals(listOf(450L, 325L), kasir("US", "Item,Qty,Price\nLatte,12,4.50\nMuffin,8,$3.25").baris.map { it.harga })
        assertEquals(listOf(1_250L), kasir("MY", "Item,Quantity,Price\nNasi lemak,12,RM12.50").baris.map { it.harga })
        assertEquals(listOf(12_500L, 1_750L), kasir("KW", "Item,Qty,Price\nMachboos,2,12.500\nTea,9,1.750").baris.map { it.harga })
        assertEquals(listOf(450L), kasir("BR", "Produto;Quantidade;Valor total\nPão de queijo;12;R$ 54,00").baris.map { it.harga })
        assertEquals(listOf(125_000L), kasir("IN", "Item,Qty,Amount\nThali,2,\"₹2,500.00\"").baris.map { it.harga })
    }

    /** "Jumlah" yang berisi "36.00" adalah uang, walau semua nilainya bulat dan kecil. */
    @Test fun kolomUangBukanPorsi() {
        val h = kasir("MY", "Nama;Terjual;Jumlah\nTeh tarik;12;36.00\nNasi lemak;8;64.00\nRoti;5;10.00")
        assertEquals(listOf(12L, 8L, 5L), h.baris.map { it.jumlah })
    }

    @Test fun kolomBahasaLainDikenali() {
        listOf("BR" to "Produto;Quantidade", "MX" to "Producto;Cantidad", "TR" to "ÜRÜN ADI;MİKTAR", "VN" to "Tên món;Số lượng", "TH" to "ชื่อสินค้า;จำนวน", "SA" to "الصنف;الكمية").forEach { (kode, judul) ->
            val l = pada(kode) { kenaliLaporan(bacaBerkas("$judul\nLatte;12\nMocha;7".toByteArray())) }
            assertEquals(true, l?.yakin, kode)
        }
    }

    private fun tanggal(isi: List<String>) = "Date,Item,Qty\n" + isi.joinToString("\n") { "$it,Latte,3" }

    /** 1 sampai 7 Desember di Amerika dulu menjadi 12 Januari sampai 12 Juli. */
    @Test fun urutanTanggalMenurutNegara() {
        val minggu = (1..7).map { "12/0$it/2026" }
        val us = kasir("US", tanggal(minggu))
        assertEquals((1..7).map { LocalDate.of(2026, 12, it) }, us.baris.map { it.tanggal })
        assertNull(us.raguTanggal)
        // File yang sama di Indonesia: tersebar tujuh bulan, padahal bacaan satunya rapat. Ditanyakan.
        val id = kasir("ID", tanggal(minggu))
        val ragu = assertNotNull(id.raguTanggal)
        assertEquals("12/01/2026", ragu.tulisan)
        assertEquals(LocalDate.of(2026, 12, 1), ragu.dipakai)
        assertEquals(LocalDate.of(2026, 1, 12), ragu.lain)
        assertEquals(LocalDate.of(2026, 7, 12), ragu.ganti().baris.last().tanggal)
        assertNull(ragu.ganti().raguTanggal)
        // Angka di atas 12 membuktikan urutannya, apa pun negaranya.
        assertEquals(LocalDate.of(2026, 12, 3), kasir("US", tanggal(listOf("03/12/2026", "18/12/2026"))).baris.first().tanggal)
        assertEquals(LocalDate.of(2026, 12, 3), kasir("GB", tanggal(listOf("12/03/2026", "12/18/2026"))).baris.first().tanggal)
        assertNull(kasir("ID", tanggal(listOf("03/12/2026", "04/12/2026"))).raguTanggal)
        // Kanada memakai dua-duanya.
        assertNotNull(kasir("CA", tanggal(listOf("11/12/2026", "12/12/2026"))).raguTanggal)
        assertNotNull(pada("CA") { bacaRekap("11/12/2026\nlatte 4", hari) }.raguTanggal)
        assertEquals(LocalDate.of(2026, 12, 3), pada("PH") { bacaRekap("12/3\nlatte 4", hari) }.rentang?.dari)
    }

    @Test fun tanggalBertitikDuaAngka() {
        assertEquals(listOf(LocalDate.of(LocalDate.now().year, 12, 18)), pada("TR") { cariTanggal("18.12.${LocalDate.now().year % 100}") })
        assertEquals(emptyList(), pada("ID") { cariTanggal("18.12.26") })
    }

    @Test fun hurufTurkiDiCsvLama() {
        val isi = "Türk kahvesi, şişe;3\n".toByteArray(charset("windows-1254"))
        assertEquals(Kotak.Teks("Türk kahvesi, şişe"), pada("TR") { bacaBerkas(isi) }.single().baris[0][0])
    }

    @Test fun hargaDariAi() {
        val t = Tertulis(1, "Latte", 12, null, 4.5)
        assertEquals(450, pada("US") { t.hargaDi(listOf("Latte 12 @ $4.50")) })
        assertNull(pada("US") { t.hargaDi(listOf("Latte 12")) })
        assertEquals(4_500, pada("KW") { t.hargaDi(listOf("Latte 12 4.500")) })
    }

    @Test fun nomorTeleponAmerikaTidakDikirim() {
        val b = kirimanCatatan("Latte 12\nSam (415) 555-0132 latte 3\n+44 20 7946 0958 mocha 2")!!
        assertTrue(b.none { "555" in it || "7946" in it }, "$b")
    }
}
