package app.kloply.mesin

import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.YearMonth
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Jawaban AI di sini ditulis tangan. Ketepatan AI-nya sendiri diukur di server/baca/uji/ketepatan.ts. */
class BantuanTest {
    private val hariIni = LocalDate.of(2026, 12, 18)
    private fun des(h: Int) = LocalDate.of(2026, 12, h)
    private fun tabel(isi: String, nama: String = "") = bacaBerkas(isi.trimIndent().toByteArray(), nama)
    private fun daftar(menu: String, vararg jumlah: String, awal: Int = 2, akhir: Int? = null, sekali: Boolean = false, kolom: Map<Kolom, Int> = emptyMap(), semua: LocalDate? = null, lembar: Int = 1) =
        LetakDaftar(lembar, awal, akhir, nomorKolom(menu), sekali, jumlah.map(::nomorKolom), kolom, semua)
    private fun jawab(vararg d: LetakDaftar) = JawabanBantuan(d.toList(), emptyList(), emptyList())
    private fun jawab(s: LetakSilang) = JawabanBantuan(emptyList(), listOf(s), emptyList())
    private fun HasilBaca.ringkas() = baris.map { Triple(it.nama, it.tanggal?.dayOfMonth, it.jumlah) }

    @Test fun kirimanTanpaDataOrang() {
        val k = kirimanTabel(tabel("""
            Outlet;Kedai;;;
            Kasir: Budi;;;;
            Barang;Laku;Nama Kasir;No HP;Pesan
            Kopi susu;3;Sari;0812 3456 7890;hubungi 081234567890 atau a@b.co
            Latte;2;Dewi;081298765432;-
        """))
        assertTrue(k.semua)
        assertTrue("4: A=Kopi susu | B=3 | E=hubungi … atau …" in k.isi, k.isi)
        listOf("Budi", "Sari", "Dewi", "0812").forEach { assertTrue(it !in k.isi, it) }
        // Judul laporan yang menyebut kasir tidak membuang kolom menunya.
        assertTrue("A=Kopi" in kirimanTabel(tabel("Laporan Kasir;;\nMenu;Laku;Total\nKopi;3;9000")).isi)
    }

    @Test fun tabelPanjangDikirimSebagian() {
        val l = Lembaran("", List(5_000) { i -> listOf(Kotak.Teks("Menu $i"), Kotak.Angka(i.toDouble())) })
        val k = kirimanTabel(listOf(l))
        assertTrue(!k.semua && k.isi.lines().size in 120..200)
        assertTrue("1: A=Menu 0 | B=0" in k.isi && "5000: A=Menu 4999" in k.isi && "…" in k.isi)
        assertEquals("AB", hurufKolom(27))
        assertEquals(27, Sumbu.dari("ab")!!.kolom)
        assertEquals(2, Sumbu.dari("3")!!.baris)
        assertNull(Sumbu.dari("kolom A"))
    }

    /** Angkanya dari file, jadi file ribuan baris tetap utuh walau yang dikirim hanya contohnya. */
    @Test fun angkaTabelDibacaDariFileAsli() {
        val isi = "Keterangan,Keluar,Tgl\n" + (1..3_000).joinToString("\n") { "${if (it % 2 == 0) "Kopi susu" else "Latte"},1,${if (it <= 1_500) "17" else "18"}/12/2026" }
        val h = assertNotNull(bacaMenurut(tabel(isi), jawab(daftar("A", "B", kolom = mapOf(Kolom.TANGGAL to 2))), hariIni))
        assertEquals(listOf(Triple("Latte", 17, 750L), Triple("Kopi susu", 17, 750L), Triple("Latte", 18, 750L), Triple("Kopi susu", 18, 750L)), h.ringkas())
    }

    @Test fun beberapaKolomDijumlahkanDanNamaDitulisSekali() {
        val l = tabel("""
            Sajian;Varian;Makan di sini;Bawa pulang;Omzet
            Kopi susu;Panas;3;2;75000
            ;Dingin;4;;60000
            Roti;;1;1 pcs;20000
            TOTAL;;8;3;155000
        """)
        val h = assertNotNull(bacaMenurut(l, jawab(daftar("A", "C", "D", sekali = true, kolom = mapOf(Kolom.VARIAN to 1, Kolom.NILAI to 4))), hariIni))
        assertEquals(mapOf("Kopi susu (Panas)" to 5L, "Kopi susu (Dingin)" to 4L, "Roti" to 2L), h.baris.associate { it.nama to it.jumlah })
        assertEquals(emptyList(), h.sisa)
    }

    @Test fun duaTabelBerdampingan() {
        val l = tabel("Minuman;;;Makanan;\nNama;Laku;;Nama;Laku\nLatte;5;;Nasi goreng;7\nTeh;2;;Mie;3")
        val h = assertNotNull(bacaMenurut(l, jawab(daftar("A", "B", awal = 3), daftar("D", "E", awal = 3)), hariIni))
        assertEquals(mapOf("Latte" to 5L, "Teh" to 2L, "Nasi goreng" to 7L, "Mie" to 3L), h.baris.associate { it.nama to it.jumlah })
    }

    @Test fun satuLembarPerHari() {
        val l = listOf("17", "18").map { Lembaran(it, listOf(listOf(Kotak.Teks("Latte"), Kotak.Angka(it.toDouble() - 10)))) }
        val h = assertNotNull(bacaMenurut(l, jawab(daftar("A", "B", awal = 1, semua = des(17)), daftar("A", "B", awal = 1, semua = des(18), lembar = 2)), hariIni))
        assertEquals(listOf(Triple("Latte", 17, 7L), Triple("Latte", 18, 8L)), h.ringkas())
        // Tanggal yang tidak tertulis di mana pun tidak dipakai.
        assertEquals(null, assertNotNull(bacaMenurut(l.take(1), jawab(daftar("A", "B", awal = 1, semua = des(5))), hariIni)).baris.single().tanggal)
    }

    @Test fun tanggalMenyamping() {
        val l = tabel("Rekap Desember 2026;;;;\nMenu;16;17;18;Total\nLatte;1;2;3;6\nTeh;4;;5;9\nTotal;5;2;8;15")
        fun baca(bulan: YearMonth?, akhir: String?) =
            bacaMenurut(l, jawab(LetakSilang(1, 3, null, 1, akhir?.let(::nomorKolom), Sumbu.dari("A")!!, Sumbu.dari("2"), bulan, null)), hariIni)
        val benar = listOf(Triple("Latte", 16, 1L), Triple("Latte", 17, 2L), Triple("Latte", 18, 3L), Triple("Teh", 16, 4L), Triple("Teh", 18, 5L))
        assertEquals(benar, assertNotNull(baca(YearMonth.of(2026, 12), "D")).ringkas())
        // Kolom dan baris total tetap dilewati walau ikut ditunjuk.
        assertEquals(benar, assertNotNull(baca(YearMonth.of(2026, 12), null)).ringkas())
        // Letak tanggal yang lupa disebut dicari sendiri; nomor sif bukan tanggal.
        fun tanpaLetak(l: List<Lembaran>, bulan: YearMonth?) = assertNotNull(bacaMenurut(l, jawab(LetakSilang(1, 3, null, 1, null, Sumbu.dari("A")!!, null, bulan, null)), hariIni)).ringkas()
        assertEquals(benar, tanpaLetak(l, YearMonth.of(2026, 12)))
        assertEquals(listOf(Triple("Latte", null, 6L)), tanpaLetak(tabel("Rekap Desember 2026;;;\nMenu;1;2;3\nLatte;1;2;3"), null))
        // Bulan yang tidak tertulis tidak dipercaya; porsinya dijumlahkan dan tanggalnya ditanyakan.
        assertEquals(listOf(Triple("Latte", null, 6L), Triple("Teh", null, 9L)), assertNotNull(baca(YearMonth.of(2026, 11), null)).ringkas())
    }

    @Test fun menuMenyampingTanggalMenurun() {
        val l = tabel("Tanggal;Latte;Teh;Jumlah\n17/12/2026;2;4;6\n18/12/2026;3;5;8")
        val h = assertNotNull(bacaMenurut(l, jawab(LetakSilang(1, 2, null, 1, null, Sumbu.dari("1")!!, Sumbu.dari("A"), null, null)), hariIni))
        assertEquals(listOf(Triple("Latte", 17, 2L), Triple("Teh", 17, 4L), Triple("Latte", 18, 3L), Triple("Teh", 18, 5L)), h.ringkas())
    }

    @Test fun menuDiJudulKolomSatuTabelPerMenu() {
        val l = tabel("Hari;Latte;Teh;Setoran\n17/12/2026;2;4;60000\n18/12/2026;3;;75000")
        val h = assertNotNull(bacaMenurut(l, jawab(daftar("B", "B", kolom = mapOf(Kolom.TANGGAL to 0)), daftar("C", "C", kolom = mapOf(Kolom.TANGGAL to 0))), hariIni))
        assertEquals(setOf(Triple("Latte", 17, 2L), Triple("Latte", 18, 3L), Triple("Teh", 17, 4L)), h.ringkas().toSet())
    }

    @Test fun letakYangSalahDitolak() {
        val l = tabel("Menu;Laku;Omzet;Tgl\nLatte;5;125000;17/12/2027\nTeh;4;40000;17/12/2027")
        assertNull(bacaMenurut(l, jawab(daftar("A", "C")), hariIni), "kolom uang")
        assertNull(bacaMenurut(l, jawab(daftar("A", "B", kolom = mapOf(Kolom.TANGGAL to 3))), hariIni), "tanggal yang belum terjadi")
        assertNull(bacaMenurut(l, jawab(daftar("A", "Z")), hariIni))
        assertNull(bacaMenurut(l, jawab(daftar("A", "B", awal = 90)), hariIni))
        assertNull(bacaMenurut(l, jawab(daftar("A", "B", lembar = 4)), hariIni))
        assertNull(bacaMenurut(l, JawabanBantuan(emptyList(), emptyList(), emptyList()), hariIni))
    }

    // ---------- Angka yang ditulis AI ----------

    private fun periksa(teks: String, vararg t: Tertulis) = periksaTulisan(assertNotNull(kirimanCatatan(teks.trimIndent())).mapIndexed { i, b -> i + 1 to b }, t.toList(), hariIni)
    private fun t(baris: Int, nama: String, jumlah: Long, tanggal: LocalDate? = null, harga: Long? = null) = Tertulis(baris, nama, jumlah, tanggal, harga?.toDouble())

    @Test fun angkaTulisanDicocokkan() {
        val h = periksa(
            """
            [18/12, 21:05] Sari Kasir: Rekap 18/12 ya kak
            aren tadi laku 41, trus latte 18
            es teh
            selusin
            setoran 1.230.000
            Total 71
            """,
            t(2, "Aren", 41, des(18)), t(2, "Latte", 81, des(18)), t(4, "Es teh", 12, des(18)), t(5, "Roti", 9, des(17)),
        )
        assertEquals(listOf(null, Ragu.TakCocok, null, Ragu.TakCocok), h.baris.map { it.ragu })
        assertEquals(listOf(des(18), des(18), des(18), null), h.baris.map { it.tanggal })
        assertTrue("latte 18" in h.baris[1].asal)
        assertEquals(71L to 143L, h.bedaTotal)
    }

    @Test fun satuAngkaTidakDipakaiDuaMenu() {
        val h = periksa("latte sama teh 18", t(1, "Latte", 18), t(1, "Teh", 18))
        assertEquals(listOf(null, Ragu.TakCocok), h.baris.map { it.ragu })
    }

    @Test fun nomorBarisYangMelesetTetapDitemukan() {
        val h = periksa("latte 18\nteh 9\nroti 4", t(2, "Latte", 18), t(1, "Teh", 9, harga = 5_000), t(3, "Roti", 4))
        assertTrue(h.baris.all { it.ragu == null && it.harga == null })
        assertEquals(emptyList(), h.sisa)
        assertEquals(listOf("teh 9"), periksa("latte 18\nteh 9", t(1, "Latte", 18)).sisa)
    }

    @Test fun catatanTerlaluPanjang() {
        assertNull(kirimanCatatan(List(500) { "latte $it" }.joinToString("\n")))
        assertNull(kirimanCatatan(" \n "))
        assertEquals("1: a 1\n2: b 2", bernomor(listOf("a 1", "b 2")))
    }

    private fun k(teks: String, x: Int, y: Int, yakin: Float = 95f) = KataFoto(teks, yakin, x, y, x + teks.length * 20, y + 40, y / 100)

    @Test fun fotoDibandingkanDenganBacaanHp() {
        val kata = listOf(k("17/12/2026", 0, 0), k("Latte", 0, 100), k("18", 800, 100), k("Teh", 0, 200), k("9", 800, 200, 50f), k("Roti", 0, 300))
        val h = periksaFoto(kata, listOf(t(1, "Latte", 18), t(2, "Teh", 9), t(3, "Roti", 4), t(4, "Kue", 2)), hariIni)
        assertEquals(listOf(null, Ragu.KurangJelas, Ragu.KurangJelas, Ragu.KurangJelas), h.baris.map { it.ragu })
        assertEquals(listOf(true, true, true, false), h.baris.map { it.letak != null })
        assertEquals(Rentang(des(17)), h.rentang)
        assertEquals(1, periksaFoto(emptyList(), listOf(t(1, "Latte", 18)), hariIni).baris.size)
    }

    @Test fun halamanPdfMenjadiBaris() {
        val b = barisTerbaca(listOf(k("Latte", 0, 100), k("18", 800, 100, 40f), k("Teh", 0, 200), k("9", 800, 200)))
        assertEquals(listOf("Latte 18" to setOf(18L), "Teh 9" to emptySet()), b.map { it.teks to it.samar })
        val h = periksaTulisan(b.mapIndexed { i, x -> i + 1 to x.teks }, listOf(t(1, "Latte", 18), t(2, "Teh", 9)), hariIni, samar = b.withIndex().associate { (i, x) -> i + 1 to x.samar })
        assertEquals(listOf(Ragu.KurangJelas, null), h.baris.map { it.ragu })
    }

    // ---------- Jenis file tambahan ----------

    private fun zip(vararg isi: Pair<String, String>) = ByteArrayOutputStream().also { o ->
        ZipOutputStream(o).use { z -> isi.forEach { (n, t) -> z.putNextEntry(ZipEntry(n)); z.write(t.toByteArray()); z.closeEntry() } }
    }.toByteArray()

    private fun sel(vararg t: String) = t.joinToString("") { "<w:tc><w:p><w:r><w:t>$it</w:t></w:r></w:p></w:tc>" }

    @Test fun dokumenWord() {
        val isi = """<w:document xmlns:w="w"><w:body><w:p><w:r><w:t>Rekap 18 Des 2026</w:t></w:r></w:p><w:p/>
            <w:tbl><w:tr>${sel("Menu", "Terjual")}</w:tr><w:tr>${sel("Latte", "18")}</w:tr><w:tr>${sel("Es teh", "9")}</w:tr></w:tbl></w:body></w:document>"""
        val h = assertNotNull(kenaliLaporan(bacaBerkas(zip("[Content_Types].xml" to "<a/>", "word/document.xml" to isi)))).baca(hariIni)
        assertEquals(mapOf("Latte" to 18L, "Es teh" to 9L), h.baris.associate { it.nama to it.jumlah })
        assertEquals(Rentang(des(18)), h.rentang)
    }

    @Test fun lembarLibreOffice() {
        fun a(n: Int) = """<table:table-cell office:value-type="float" office:value="$n"><text:p>$n</text:p></table:table-cell>"""
        fun s(t: String) = """<table:table-cell office:value-type="string"><text:p>$t</text:p></table:table-cell>"""
        val isi = """<office:document-content xmlns:office="o" xmlns:table="t" xmlns:text="x"><table:table table:name="Des">
            <table:table-row>${s("Menu")}<table:table-cell table:number-columns-repeated="2"/>${s("Terjual")}</table:table-row>
            <table:table-row table:number-rows-repeated="3"><table:table-cell/></table:table-row>
            <table:table-row>${s("Latte")}<table:table-cell table:number-columns-repeated="2"/>${a(18)}</table:table-row></table:table></office:document-content>"""
        val l = bacaBerkas(zip("META-INF/manifest.xml" to "<a/>", "content.xml" to isi)).single()
        assertEquals("Des" to Kotak.Angka(18.0), l.nama to l.baris[4][3])
        assertEquals(18L, assertNotNull(kenaliLaporan(listOf(l))).baca(hariIni).porsi)
    }

    @Test fun excelBerbentukXml() {
        val isi = """<?xml version="1.0"?><Workbook xmlns="urn:schemas-microsoft-com:office:spreadsheet" xmlns:ss="urn:schemas-microsoft-com:office:spreadsheet"><Worksheet ss:Name="Lap"><Table>
            <Row><Cell><Data ss:Type="String">Produk</Data></Cell><Cell ss:Index="3"><Data ss:Type="String">Qty</Data></Cell></Row>
            <Row><Cell><Data ss:Type="String">Latte</Data></Cell><Cell ss:Index="3"><Data ss:Type="Number">18</Data></Cell></Row></Table></Worksheet></Workbook>"""
        assertEquals(18L, assertNotNull(kenaliLaporan(bacaBerkas(isi.toByteArray(), "a.xls"))).baca(hariIni).porsi)
    }

    @Test fun hanyaLaporanYangJelasTidakButuhBantuan() {
        fun yakin(isi: String) = assertNotNull(kenaliLaporan(tabel(isi))).yakin
        assertTrue(yakin("Menu;Terjual\nLatte;18\nTeh;9"))
        assertTrue(!yakin("Menu;Jumlah;Dine In;Takeaway\nLatte;25000;7;3\nTeh;18000;4;9"))
        assertTrue(!yakin("Latte;18\nTeh;9"))
        assertEquals(2, banyakLaporan(tabel("Menu;Terjual\nLatte;18").let { it + it }))
    }
}
