package app.kloply.mesin

import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.streaming.SXSSFWorkbook
import org.apache.poi.xssf.usermodel.XSSFWorkbook

/** Berkas Excel di sini ditulis pustaka lain (Apache POI), bukan penulis milik Kloply, supaya pembacanya benar-benar diuji. */
class BacaBerkasTest {
    private fun t(s: String) = Kotak.Teks(s)
    private fun a(x: Number) = Kotak.Angka(x.toDouble())
    private fun gagal(isi: ByteArray) = assertFailsWith<GagalBaca> { bacaBerkas(isi) }.sebab

    private fun isi(w: Workbook) = ByteArrayOutputStream().also { w.use { b -> b.write(it) } }.toByteArray()

    private fun laporan(w: Workbook, banyak: Int = 3): ByteArray {
        val gaya = w.createCellStyle().apply { dataFormat = w.createDataFormat().getFormat("dd/mm/yyyy hh:mm") }
        w.createSheet("Penjualan").apply {
            createRow(0).createCell(0).setCellValue("Laporan Penjualan Produk")
            createRow(2).apply { listOf("Nama Produk", "Terjual", "Harga", "Tanggal", "Rumus").forEachIndexed { i, s -> createCell(i).setCellValue(s) } }
            repeat(banyak) { i ->
                createRow(3 + i).apply {
                    createCell(0).setCellValue("Es kopi – susu ☕ no. $i")
                    createCell(1).setCellValue(41.0 + i)
                    createCell(2).setCellValue(18_500.5)
                    createCell(3).apply { setCellValue(LocalDateTime.of(2026, 12, 18, 21, 30)); cellStyle = gaya }
                    createCell(4).cellFormula = "B${4 + i}*2"
                }
            }
        }
        w.createSheet("Kosong")
        w.creationHelper.createFormulaEvaluator().evaluateAll()
        return isi(w)
    }

    private fun periksa(l: List<Lembaran>, banyak: Int = 3) {
        val s = l.single()
        assertEquals("Penjualan", s.nama)
        assertEquals(listOf(t("Laporan Penjualan Produk")), s.baris[0])
        assertEquals(t("Terjual"), s.baris[2][1])
        repeat(banyak) { i ->
            assertEquals(
                listOf(t("Es kopi – susu ☕ no. $i"), a(41 + i), a(18_500.5), Kotak.Waktu(LocalDateTime.of(2026, 12, 18, 21, 30)), a((41 + i) * 2)),
                s.baris[3 + i],
            )
        }
    }

    @Test fun excelBaru() = periksa(bacaBerkas(laporan(XSSFWorkbook())))

    @Test fun excelLama() = periksa(bacaBerkas(laporan(HSSFWorkbook())))

    /** Daftar teks yang panjang terpotong menjadi beberapa rekaman di format lama. */
    @Test fun excelLamaYangPanjang() = periksa(bacaBerkas(laporan(HSSFWorkbook(), 3_000)), 3_000)

    /** Penulis lain menaruh teks langsung di selnya. */
    @Test fun excelBaruTanpaDaftarTeks() {
        val w = SXSSFWorkbook(XSSFWorkbook(), 100, false, false)
        w.createSheet("A").createRow(0).apply { createCell(0).setCellValue("Latte"); createCell(2).setCellValue(7.0) }
        assertEquals(listOf(listOf(t("Latte"), null, a(7))), bacaBerkas(isi(w)).single().baris)
    }

    @Test fun eksporKloplySendiri() {
        val keluar = ByteArrayOutputStream()
        tulisExcel(listOf(Tabel("Coba", listOf("Nama", "Hari"), listOf(listOf(Sel.Teks("Susu & gula"), Sel.Tanggal(LocalDate.of(2026, 12, 24)))))), keluar)
        val b = bacaBerkas(keluar.toByteArray()).single().baris
        assertEquals(listOf(t("Susu & gula"), Kotak.Waktu(LocalDateTime.of(2026, 12, 24, 0, 0))), b[1])
    }

    @Test fun csvDenganPemisahApaPun() {
        listOf(';', ',', '\t', '|').forEach { p ->
            val csv = listOf("Produk${p}Terjual", "\"Roti \"\"sobek\"\"$p besar\"${p}12", "Latte${p}7").joinToString("\r\n")
            assertEquals(
                listOf(listOf(t("Produk"), t("Terjual")), listOf(t("Roti \"sobek\"$p besar"), t("12")), listOf(t("Latte"), t("7"))),
                bacaBerkas(csv.toByteArray()).single().baris, "pemisah $p",
            )
        }
        // Koma desimal tidak membuat koma terpilih sebagai pemisah.
        assertEquals(listOf(t("Latte"), t("41"), t("15000,50")), bacaBerkas("Menu;Qty;Harga\nLatte;41;15000,50\nMoka;3;9000,00".toByteArray()).single().baris[1])
        assertEquals(listOf(t("a"), t("b,c")), bacaBerkas("sep=;\na;b,c\n".toByteArray()).single().baris[0])
    }

    @Test fun hurufDariBerbagaiAplikasi() {
        listOf(Charsets.UTF_8, charset("windows-1252")).forEach { assertEquals(t("Café crème"), bacaBerkas("Café crème;1\n".toByteArray(it)).single().baris[0][0]) }
        val utf16 = byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + "Kopi;1\n".toByteArray(Charsets.UTF_16LE)
        assertEquals(t("Kopi"), bacaBerkas(utf16).single().baris[0][0])
    }

    @Test fun tabelWebBernamaXls() {
        val web = "<html><table><tr><th colspan=2>Laporan</th><th>x</th></tr><tr><td><b>Kopi &amp; susu</b><td>4&nbsp;1</td></tr></table></html>"
        assertEquals(listOf(listOf(t("Laporan"), null, t("x")), listOf(t("Kopi & susu"), t("4 1"))), bacaBerkas(web.toByteArray()).single().baris)
    }

    @Test fun zipBerisiBeberapaFile() {
        val keluar = ByteArrayOutputStream()
        ZipOutputStream(keluar).use { z ->
            fun taruh(n: String, b: ByteArray) { z.putNextEntry(ZipEntry(n)); z.write(b); z.closeEntry() }
            taruh("ringkasan.pdf", "%PDF-1.4".toByteArray())
            taruh("data/item.csv", "Items,Quantity\nLatte,2\n".toByteArray())
            taruh("lama.xls", laporan(HSSFWorkbook()))
        }
        assertEquals(listOf("item.csv", "lama.xls: Penjualan"), bacaBerkas(keluar.toByteArray()).map { it.nama })
    }

    @Test fun sebabGagalnyaJelas() {
        assertEquals(SebabGagal.PDF, gagal("%PDF-1.7 apa saja".toByteArray()))
        assertEquals(SebabGagal.KOSONG, gagal(ByteArray(0)))
        assertEquals(SebabGagal.KOSONG, gagal(isi(HSSFWorkbook().apply { createSheet("A") })))
        assertEquals(SebabGagal.FOTO, gagal(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0)))
        assertEquals(SebabGagal.TIDAK_DIKENAL, gagal(ByteArray(500) { (it % 7).toByte() }))
        val utuh = laporan(HSSFWorkbook(), 500)
        assertEquals(SebabGagal.RUSAK, gagal(utuh.copyOf(utuh.size / 3)))
        assertEquals(SebabGagal.RUSAK, gagal(laporan(XSSFWorkbook()).let { it.copyOf(it.size / 3) }))
    }

    @Test fun formatTanggalDiExcel() {
        listOf("dd/mm/yyyy", "[$-421]dd mmmm yyyy", "h:mm", "yyyy\\-mm\\-dd").forEach { assertTrue(formatTanggal(it), it) }
        listOf("General", "#,##0", "\"Rp\"#,##0", "0.00%", "[Red]0", "#,##0\\ \"menu\"").forEach { assertTrue(!formatTanggal(it), it) }
    }

    // ---------- Laporan kasir ----------

    private val hari = LocalDate.of(2026, 12, 24)
    private fun kenal(teks: String, nama: String = "") = assertNotNull(kenaliLaporan(bacaBerkas(teks.trimIndent().toByteArray(), nama)))
    private fun List<JualTerbaca>.ringkas() = map { Triple(it.nama, it.tanggal?.dayOfMonth, it.jumlah) }

    /** Rekap per produk: judul di atas tabel, baris total di bawah, tanggal di atas tabel (bentuk Pawoon). */
    @Test fun rekapPerProduk() {
        val l = kenal(
            """
            Laporan Penjualan Produk;;;;
            Outlet;Kedai;;;
            Tanggal;12/12/2026 - 18/12/2026;;;
            Nama Produk;Kategori;Terjual;Penjualan Kotor;Total
            Es Kopi Susu - 16 oz;Kopi;1.412;Rp 25.416.000,00;Rp 25.000.000,00
            Latte;Kopi;48;Rp 1.056.000,00;Rp 1.056.000,00
            Kotak kosong;Kopi;;;
            Grand Total;;1.460;;
            """,
        )
        assertEquals(1, l.ragu.size)
        val h = l.baca(hari)
        assertEquals(listOf(Triple("Es Kopi Susu - 16 oz", null, 1412L), Triple("Latte", null, 48L)), h.baris.ringkas())
        assertEquals(listOf(18_000L, 22_000L), h.baris.map { it.harga })
        assertEquals(Rentang(LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 18)), h.rentang)
        assertEquals(listOf("Kotak kosong"), h.sisa)
        assertNull(h.bedaTotal)
        assertTrue(!h.perHari && !h.berjam)
    }

    /** Satu baris per barang per transaksi, dengan jam, varian, dan baris refund (bentuk Moka). */
    @Test fun perTransaksi() {
        val h = kenal(
            """
            Outlet,Receipt Number,Date,Time,Category,Items,Variant,Quantity,Gross Sales,Refunds,Event Type
            A,1,17/12/2026,21:10,Kopi,Latte,Regular,2,44000,0,Payment
            A,2,18/12/2026,00:40,Kopi,Latte,Large,1,26000,0,Payment
            A,3,18/12/2026,09:00,Kopi,LATTE,Regular,3,66000,0,Payment
            A,4,18/12/2026,09:30,Kopi,Full Refund for: Latte,Regular,1,-22000,22000,Refund
            """,
        ).baca(hari)
        assertEquals(listOf(Triple("Latte", 17, 2L), Triple("Latte (Large)", 17, 1L), Triple("LATTE", 18, 3L)), h.baris.ringkas())
        assertEquals(listOf(0L, 0L, 1L), h.baris.map { it.kembali })
        assertEquals(22_000, h.baris[0].harga)
        assertTrue(h.perHari && h.berjam)
        assertEquals(Rentang(LocalDate.of(2026, 12, 17), LocalDate.of(2026, 12, 18)), h.rentang)
    }

    /** Tambahan menu disebut dengan jumlahnya; yang hanya mengurangi gula atau es tidak. */
    @Test fun tambahanMenuDisebut() {
        val h = kenal(
            """
            Date,Items,Variant,Quantity,Modifier Applied,Gross Sales,Event Type
            17/12/2026,Latte,Regular,2,"Extra Shot, Less Sugar",54000,Payment
            17/12/2026,Latte,Regular,1,"Oat Milk (1), extra shot",31000,Payment
            18/12/2026,Es teh,Regular,4,"50%, Iced, Normal Ice",40000,Payment
            18/12/2026,Es teh,Regular,1,Topping Boba,14000,Payment
            18/12/2026,Es teh,Regular,1,Topping Boba,-14000,Refund
            """,
        ).baca(hari)
        assertEquals(listOf(Triple("Extra Shot", 17, 3L), Triple("Oat Milk", 17, 1L), Triple("Topping Boba", 18, 1L)), h.ekstra.ringkas())
        assertEquals(listOf(Triple("Latte", 17, 3L), Triple("Es teh", 18, 5L)), h.baris.ringkas())
        assertEquals(emptyList(), kenal("Nama Produk;Nama Opsi Tambahan;Terjual\nKopi - 16 oz;16 oz;12\nTeh;-;3").baca(hari).ekstra)
    }

    @Test fun jumlahDanRefundTidakTertukar() {
        val l = kenal("PRODUK;SKU;JUMLAH;PENJUALAN;JUMLAH REFUND;REFUND (RP)\nEs Kopi;K1;412;7416000;3;54000\nLatte;K2;148;3256000;0;0")
        assertEquals("JUMLAH", l.namaKolom(l.kolomJumlah!!))
        assertEquals(listOf(412L to 3L, 148L to 0L), l.baca(hari).baris.map { it.jumlah to it.kembali })
    }

    /** "Jumlah" di tabel buatan sendiri sering berisi rupiah. */
    @Test fun tabelBuatanSendiri() {
        val l = kenal("No;Menu;Laku;Harga;Jumlah\n1;Es teh;40;5000;200000\n2;Nasi ayam;32;18000;576000\n3;Rendang;11;25000;275000")
        assertEquals(listOf(40L, 32L, 11L), l.baca(hari).baris.map { it.jumlah })
        assertEquals(listOf(5_000L, 18_000L, 25_000L), l.baca(hari).baris.map { it.harga })
    }

    /** Nama kolomnya tidak dikenal dan ada dua yang mirip jumlah: ditanya sekali. */
    @Test fun kolomYangRaguDitanyakan() {
        val l = kenal("Masakan;Senin;Selasa\nRendang;4;7\nGulai;3;2\nSoto;9;9")
        assertEquals(listOf(1, 2), l.ragu)
        assertEquals("Selasa", l.namaKolom(2))
        assertEquals("Rendang" to listOf("4", "7"), l.contoh().first())
        assertEquals(listOf(7L, 2L, 9L), l.pilihJumlah(2).baca(hari).baris.map { it.jumlah })
        assertEquals(l.sidik, l.pilihJumlah(2).sidik)
    }

    @Test fun totalYangBerbedaDikabarkan() {
        assertEquals(50L to 48L, kenal("Menu;Qty\nLatte;41\nMoka;7\nTotal;50").baca(hari).bedaTotal)
    }

    @Test fun tanggalDariNamaBerkas() {
        val h = kenal("Nama Barang;Jumlah\nLatte;4\nMoka;2", "Laporan_Penjualan_12-12-2026_sampai_18-12-2026.csv").baca(hari)
        assertEquals(Rentang(LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 18)), h.rentang)
    }

    @Test fun bukanLaporanPenjualan() {
        assertNull(kenaliLaporan(bacaBerkas("Halo, ini surat biasa\nTanpa angka apa pun".toByteArray())))
    }

    @Test fun angkaDiFile() {
        mapOf("1.284" to 1284.0, "15000.00" to 15_000.0, "1,284.50" to 1284.5, "Rp 18.750,00" to 18_750.0, "39166.67" to 39_166.67, "-2" to -2.0, "(3)" to -3.0)
            .forEach { (teks, nilai) -> assertEquals(nilai, angkaBerkas(t(teks)), teks) }
        assertNull(angkaBerkas(t("Latte 2")))
        assertNull(angkaBerkas(t("-")))
    }
}
