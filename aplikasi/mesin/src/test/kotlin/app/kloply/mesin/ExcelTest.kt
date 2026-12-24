package app.kloply.mesin

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExcelTest {
    private fun bagian(vararg t: Tabel): Map<String, String> {
        val keluar = ByteArrayOutputStream().also { tulisExcel(t.toList(), it) }
        return ZipInputStream(ByteArrayInputStream(keluar.toByteArray())).use { z ->
            generateSequence { z.nextEntry }.associate { it.name to z.readBytes().decodeToString() }
        }
    }

    private fun isi(vararg sel: Sel?) = bagian(Tabel("Coba", listOf("A"), listOf(sel.toList()))).getValue("xl/worksheets/sheet1.xml")

    @Test fun semuaBagianAdaDanXmlnyaSah() {
        val b = bagian(Tabel("Belanja", listOf("Nama"), listOf(listOf(Sel.Teks("Susu")))), Tabel("Penjualan", listOf("Menu"), emptyList()))
        assertEquals(
            setOf(
                "[Content_Types].xml", "_rels/.rels", "xl/workbook.xml", "xl/_rels/workbook.xml.rels", "xl/styles.xml",
                "xl/worksheets/sheet1.xml", "xl/worksheets/sheet2.xml",
            ),
            b.keys,
        )
        val pembaca = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        b.values.forEach { pembaca.newDocumentBuilder().parse(it.byteInputStream()) }
    }

    /** 24 Des 2026 adalah hari ke-46380 menurut Excel; jam 12.00 menambah setengah hari. */
    @Test fun tanggalDanAngka() {
        val x = isi(Sel.Tanggal(LocalDate.of(2026, 12, 24)), Sel.Waktu(LocalDateTime.of(2026, 12, 24, 12, 0)), Sel.Angka(1.5), Sel.Uang(18_500))
        assertTrue("""<c r="A2" s="3"><v>46380</v></c>""" in x, x)
        assertTrue("""<c r="B2" s="4"><v>46380.5</v></c>""" in x, x)
        assertTrue("""<c r="C2"><v>1.5</v></c>""" in x, x)
        assertTrue("""<c r="D2" s="2"><v>18500</v></c>""" in x, x)
    }

    @Test fun yangTidakDiketahuiKosongBukanNol() {
        val x = isi(null, Sel.Angka(0.0))
        assertFalse("A2" in x.substringAfter("<sheetData>"))
        assertTrue("""<c r="B2"><v>0.0</v></c>""" in x, x)
    }

    @Test fun tulisanTidakPernahMenjadiRumusAtauMerusakFile() {
        val x = isi(Sel.Teks("=1+1"), Sel.Teks("Roti <isi> & \"keju\""), Sel.Teks("Kopi\u0000\u0007 ☕ \uD83D"))
        assertTrue("""t="inlineStr"><is><t xml:space="preserve">=1+1</t>""" in x, x)
        assertTrue("Roti &lt;isi&gt; &amp; &quot;keju&quot;" in x, x)
        assertTrue("Kopi ☕ </t>" in x, x)
    }

    @Test fun namaKolomDanLembar() {
        assertEquals(listOf("A", "Z", "AA", "AZ", "BA"), listOf(0, 25, 26, 51, 52).map(::hurufKolom))
        assertTrue("name=\"Belanja  terbuang\"" in bagian(Tabel("Belanja: terbuang", listOf("A"), emptyList())).getValue("xl/workbook.xml"))
        assertFailsWith<IllegalArgumentException> { bagian() }
    }
}
