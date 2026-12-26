package app.kloply.mesin

import java.io.OutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Satu sel. Yang tidak diketahui ditulis null dan selnya dibiarkan kosong, bukan 0 (butir 56). */
sealed interface Sel {
    data class Teks(val isi: String) : Sel
    data class Angka(val isi: Double) : Sel
    /** Bilangan bulat, atau uang dalam satuan terkecil dengan [desimal] angka sen: 1250 dan 2 menjadi 12,50. */
    data class Uang(val isi: Long, val desimal: Int = 0) : Sel
    data class Tanggal(val isi: LocalDate) : Sel
    data class Waktu(val isi: LocalDateTime) : Sel
}

/** Satu lembar kerja; baris pertamanya nama kolom. */
class Tabel(val nama: String, val kolom: List<String>, val baris: List<List<Sel?>>)

private const val KEPALA = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>"""
private const val LEMBAR = "http://schemas.openxmlformats.org/spreadsheetml/2006/main"
private const val HUBUNGAN = "http://schemas.openxmlformats.org/officeDocument/2006/relationships"
private const val PAKET = "http://schemas.openxmlformats.org/package/2006"
private const val JENIS_ISI = "application/vnd.openxmlformats-officedocument.spreadsheetml"

/** Urutannya sama dengan cellXfs di [GAYA]. */
private const val GAYA_JUDUL = 1
private const val GAYA_UANG = 2
private const val GAYA_UANG_DUA = 5
private const val GAYA_UANG_TIGA = 6
private const val GAYA_TANGGAL = 3
private const val GAYA_WAKTU = 4

private const val GAYA = """$KEPALA
<styleSheet xmlns="$LEMBAR"><numFmts count="3"><numFmt numFmtId="166" formatCode="#,##0.000"/><numFmt numFmtId="164" formatCode="dd/mm/yyyy"/><numFmt numFmtId="165" formatCode="dd/mm/yyyy\ hh:mm"/></numFmts><fonts count="2"><font><sz val="11"/><name val="Calibri"/></font><font><b/><sz val="11"/><name val="Calibri"/></font></fonts><fills count="2"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill></fills><borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders><cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs><cellXfs count="7"><xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/><xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/><xf numFmtId="3" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/><xf numFmtId="164" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/><xf numFmtId="165" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/><xf numFmtId="4" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/><xf numFmtId="166" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/></cellXfs></styleSheet>"""

/**
 * Menulis file Excel (.xlsx) tanpa pustaka tambahan: arsip ZIP berisi XML menurut ECMA-376. Tulisan selalu disimpan
 * sebagai teks (inlineStr), jadi nama menu yang diawali "=" tidak pernah dijalankan sebagai rumus.
 */
fun tulisExcel(tabel: List<Tabel>, keluar: OutputStream) {
    require(tabel.isNotEmpty()) { "File Excel butuh minimal satu lembar" }
    ZipOutputStream(keluar).use { zip ->
        val tulis = zip.bufferedWriter()
        fun bagian(nama: String, isi: Appendable.() -> Unit) {
            zip.putNextEntry(ZipEntry(nama))
            tulis.isi()
            tulis.flush()
            zip.closeEntry()
        }
        bagian("[Content_Types].xml") {
            append("$KEPALA\n<Types xmlns=\"$PAKET/content-types\">")
            append("<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>")
            append("<Default Extension=\"xml\" ContentType=\"application/xml\"/>")
            append("<Override PartName=\"/xl/workbook.xml\" ContentType=\"$JENIS_ISI.sheet.main+xml\"/>")
            append("<Override PartName=\"/xl/styles.xml\" ContentType=\"$JENIS_ISI.styles+xml\"/>")
            tabel.indices.forEach {
                append("<Override PartName=\"/xl/worksheets/sheet${it + 1}.xml\" ContentType=\"$JENIS_ISI.worksheet+xml\"/>")
            }
            append("</Types>")
        }
        bagian("_rels/.rels") {
            append("$KEPALA\n<Relationships xmlns=\"$PAKET/relationships\">")
            append("<Relationship Id=\"rId1\" Type=\"$HUBUNGAN/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>")
        }
        bagian("xl/workbook.xml") {
            append("$KEPALA\n<workbook xmlns=\"$LEMBAR\" xmlns:r=\"$HUBUNGAN\"><bookViews><workbookView/></bookViews><sheets>")
            tabel.forEachIndexed { i, t -> append("<sheet name=\"${aman(namaLembar(t.nama))}\" sheetId=\"${i + 1}\" r:id=\"rId${i + 1}\"/>") }
            append("</sheets></workbook>")
        }
        bagian("xl/_rels/workbook.xml.rels") {
            append("$KEPALA\n<Relationships xmlns=\"$PAKET/relationships\">")
            tabel.indices.forEach {
                append("<Relationship Id=\"rId${it + 1}\" Type=\"$HUBUNGAN/worksheet\" Target=\"worksheets/sheet${it + 1}.xml\"/>")
            }
            append("<Relationship Id=\"rId${tabel.size + 1}\" Type=\"$HUBUNGAN/styles\" Target=\"styles.xml\"/></Relationships>")
        }
        bagian("xl/styles.xml") { append(GAYA) }
        tabel.forEachIndexed { i, t -> bagian("xl/worksheets/sheet${i + 1}.xml") { lembar(t) } }
    }
}

private fun Appendable.lembar(t: Tabel) {
    append("$KEPALA\n<worksheet xmlns=\"$LEMBAR\"><sheetViews><sheetView workbookViewId=\"0\">")
    // Nama kolom tetap terlihat saat digulir.
    append("<pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/></sheetView></sheetViews><cols>")
    t.kolom.forEachIndexed { i, nama ->
        val lebar = (t.baris.take(200).maxOfOrNull { panjang(it.getOrNull(i)) } ?: 0).coerceAtLeast(nama.length).coerceIn(8, 40) + 2
        append("<col min=\"${i + 1}\" max=\"${i + 1}\" width=\"$lebar\" customWidth=\"1\"/>")
    }
    append("</cols><sheetData>")
    baris(1, t.kolom.map { Sel.Teks(it) }, GAYA_JUDUL)
    t.baris.forEachIndexed { i, b -> baris(i + 2, b, 0) }
    append("</sheetData></worksheet>")
}

private fun Appendable.baris(nomor: Int, isi: List<Sel?>, gayaTeks: Int) {
    append("<row r=\"$nomor\">")
    isi.forEachIndexed { i, s ->
        val di = "r=\"${hurufKolom(i)}$nomor\""
        when (s) {
            null -> Unit
            is Sel.Teks -> append("<c $di s=\"$gayaTeks\" t=\"inlineStr\"><is><t xml:space=\"preserve\">${aman(s.isi)}</t></is></c>")
            is Sel.Angka -> append("<c $di><v>${s.isi}</v></c>")
            is Sel.Uang -> {
                val gaya = when (s.desimal) { 0 -> GAYA_UANG; 3 -> GAYA_UANG_TIGA; else -> GAYA_UANG_DUA }
                append("<c $di s=\"$gaya\"><v>${java.math.BigDecimal.valueOf(s.isi, s.desimal).toPlainString()}</v></c>")
            }
            is Sel.Tanggal -> append("<c $di s=\"$GAYA_TANGGAL\"><v>${hariKe(s.isi)}</v></c>")
            is Sel.Waktu -> append("<c $di s=\"$GAYA_WAKTU\"><v>${hariKe(s.isi.toLocalDate()) + s.isi.toLocalTime().toSecondOfDay() / 86_400.0}</v></c>")
        }
    }
    append("</row>")
}

private fun panjang(s: Sel?) = when (s) {
    null -> 0
    is Sel.Teks -> s.isi.length
    is Sel.Angka -> angka(s.isi).length
    is Sel.Uang -> ribuan(s.isi).length + if (s.desimal > 0) 1 else 0
    is Sel.Tanggal -> 10
    is Sel.Waktu -> 16
}

/** Tanggal di Excel adalah banyaknya hari sejak 30 Des 1899. */
private fun hariKe(t: LocalDate): Long = ChronoUnit.DAYS.between(LocalDate.of(1899, 12, 30), t)

/** 0 → "A", 26 → "AA" */
internal fun hurufKolom(i: Int): String = (if (i >= 26) hurufKolom(i / 26 - 1) else "") + ('A' + i % 26)

/** Excel menolak nama lembar yang lebih dari 31 huruf atau memakai tanda ini. */
private fun namaLembar(nama: String) = nama.replace(Regex("[\\[\\]:*?/\\\\]"), " ").take(31)

/** Tanda kendali yang tidak sah di XML dibuang, supaya satu nama aneh tidak merusak seluruh file. */
private fun aman(s: String): String = buildString(s.length) {
    s.forEachIndexed { i, c ->
        when {
            c == '&' -> append("&amp;")
            c == '<' -> append("&lt;")
            c == '>' -> append("&gt;")
            c == '"' -> append("&quot;")
            c < ' ' && c != '\n' && c != '\t' -> Unit
            c == '\uFFFE' || c == '\uFFFF' -> Unit
            c.isHighSurrogate() && s.getOrNull(i + 1)?.isLowSurrogate() != true -> Unit
            c.isLowSurrogate() && s.getOrNull(i - 1)?.isHighSurrogate() != true -> Unit
            else -> append(c)
        }
    }
}
