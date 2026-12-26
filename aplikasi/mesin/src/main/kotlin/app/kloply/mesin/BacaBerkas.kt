package app.kloply.mesin

import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeParseException
import java.util.zip.DataFormatException
import java.util.zip.Inflater
import javax.xml.parsers.SAXParserFactory
import kotlin.math.floor
import kotlin.math.roundToLong
import org.xml.sax.Attributes
import org.xml.sax.InputSource
import org.xml.sax.SAXException
import org.xml.sax.helpers.DefaultHandler

/** Satu sel dari file yang dibaca. Sel kosong ditulis null. */
sealed interface Kotak {
    data class Teks(val isi: String) : Kotak
    data class Angka(val isi: Double) : Kotak
    data class Waktu(val isi: LocalDateTime) : Kotak
}

/** Satu lembar dari file yang dibaca. [nama] adalah nama lembar atau nama file di dalam ZIP. */
class Lembaran(val nama: String, val baris: List<List<Kotak?>>)

enum class SebabGagal { PDF, FOTO, TERLALU_BESAR, TIDAK_DIKENAL, RUSAK, TERKUNCI, KOSONG }

class GagalBaca(val sebab: SebabGagal) : IOException(sebab.name)

/** Laporan sebulan satu kafe sekitar 1 MB (riset ekspor kasir); batas ini menjaga HP dengan memori kecil [D]. */
const val BATAS_BERKAS = 20 * 1024 * 1024
private const val BATAS_ISI_ZIP = 120L * 1024 * 1024
private const val BATAS_BARIS = 200_000

/** Membaca paling banyak [BATAS_BERKAS]; yang lebih besar ditolak, bukan dipotong diam-diam. */
fun bacaSemua(dari: InputStream): ByteArray {
    val isi = dari.readNBytesAman(BATAS_BERKAS + 1)
    if (isi.size > BATAS_BERKAS) throw GagalBaca(SebabGagal.TERLALU_BESAR)
    return isi
}

/** InputStream.readNBytes baru ada di Android 13. */
private fun InputStream.readNBytesAman(batas: Int): ByteArray {
    val keluar = java.io.ByteArrayOutputStream()
    val wadah = ByteArray(16 * 1024)
    while (keluar.size() < batas) {
        val n = read(wadah, 0, minOf(wadah.size, batas - keluar.size()))
        if (n < 0) break
        keluar.write(wadah, 0, n)
    }
    return keluar.toByteArray()
}

/**
 * Membaca .xlsx, .xls, .ods, .docx, .csv, .txt, dan .zip berisi file seperti itu. Jenisnya dikenali dari isinya, bukan dari namanya, karena
 * banyak laporan ".xls" sebenarnya tabel web atau CSV. Lembar kosong tidak ikut.
 */
fun bacaBerkas(isi: ByteArray, nama: String = ""): List<Lembaran> {
    val lembar = try {
        bacaIsi(isi, nama, 0)
    } catch (e: GagalBaca) {
        throw e
    } catch (_: IOException) {
        throw GagalBaca(SebabGagal.RUSAK)
    } catch (_: SAXException) {
        throw GagalBaca(SebabGagal.RUSAK)
    } catch (_: IndexOutOfBoundsException) {
        throw GagalBaca(SebabGagal.RUSAK)
    } catch (_: IllegalArgumentException) {
        throw GagalBaca(SebabGagal.RUSAK)
    }.filter { l -> l.baris.any { b -> b.any { it != null } } }
    if (lembar.isEmpty()) throw GagalBaca(SebabGagal.KOSONG)
    return lembar
}

private fun ByteArray.diawali(vararg tanda: Int) = size >= tanda.size && tanda.indices.all { this[it] == tanda[it].toByte() }

private fun bacaIsi(isi: ByteArray, nama: String, dalam: Int): List<Lembaran> = when {
    isi.isEmpty() -> throw GagalBaca(SebabGagal.KOSONG)
    isi.diawali(0x25, 0x50, 0x44, 0x46) -> throw GagalBaca(SebabGagal.PDF)
    isi.diawali(0xFF, 0xD8, 0xFF) || isi.diawali(0x89, 0x50, 0x4E, 0x47) -> throw GagalBaca(SebabGagal.FOTO)
    isi.diawali(0x50, 0x4B, 0x05, 0x06) -> throw GagalBaca(SebabGagal.KOSONG)
    isi.diawali(0x50, 0x4B) -> bacaZip(isi, dalam)
    isi.diawali(0xD0, 0xCF, 0x11, 0xE0) -> bacaXls(isi)
    else -> bacaTulisan(isi, nama)
}

private fun bacaZip(isi: ByteArray, dalam: Int): List<Lembaran> {
    // Gambar dan grafik di dalam file tidak dibutuhkan.
    val bagian = isiZip(isi) { n -> !n.startsWith("xl/") || n.endsWith(".xml") || n.endsWith(".rels") }
    if ("xl/workbook.xml" in bagian) return bacaXlsx(bagian)
    bagian["word/document.xml"]?.let { return bacaWord(it) }
    if ("META-INF/manifest.xml" in bagian) bagian["content.xml"]?.let { return bacaTabelXml(it, "") }
    if (dalam > 0) throw GagalBaca(SebabGagal.TIDAK_DIKENAL)
    // Laporan yang dikirim sebagai ZIP berisi beberapa file; yang bukan tabel dilewati.
    val hasil = bagian.filterKeys { !it.startsWith("__MACOSX") }.flatMap { (n, b) ->
        try {
            val pendek = n.substringAfterLast('/')
            bacaIsi(b, pendek, dalam + 1).map { l -> Lembaran(if (l.nama.isEmpty() || l.nama == pendek) pendek else "$pendek: ${l.nama}", l.baris) }
        } catch (_: IOException) {
            emptyList()
        } catch (_: SAXException) {
            emptyList()
        }
    }
    if (hasil.isEmpty()) throw GagalBaca(SebabGagal.TIDAK_DIKENAL)
    return hasil
}

/**
 * Membaca ZIP lewat daftar isinya di akhir file (PKWARE APPNOTE 4.3). ZipInputStream membaca dari depan dan menolak file yang
 * ukurannya baru ditulis belakangan dengan format 64-bit, padahal begitulah sebagian server kasir menulis Excel.
 */
internal fun isiZip(b: ByteArray, perlu: (String) -> Boolean): Map<String, ByteArray> {
    fun rusak(): Nothing = throw GagalBaca(SebabGagal.RUSAK)
    fun dua(i: Int) = if (i < 0 || i + 2 > b.size) rusak() else (b[i].toInt() and 0xFF) or (b[i + 1].toInt() and 0xFF shl 8)
    fun empat(i: Int) = dua(i).toLong() or (dua(i + 2).toLong() shl 16)
    fun delapan(i: Int) = empat(i) or (empat(i + 4) shl 32)
    fun letak(x: Long) = if (x < 0 || x >= b.size) rusak() else x.toInt()

    val akhir = (b.size - 22 downTo maxOf(0, b.size - 22 - 0xFFFF)).firstOrNull { empat(it) == 0x06054b50L } ?: rusak()
    var i = empat(akhir + 16).let { x ->
        if (x != 0xFFFFFFFFL) letak(x)
        else if (akhir < 20 || empat(akhir - 20) != 0x07064b50L) rusak()
        else letak(delapan(letak(delapan(akhir - 12)) + 48))
    }
    val hasil = LinkedHashMap<String, ByteArray>()
    var total = 0L
    while (i + 46 <= b.size && empat(i) == 0x02014b50L && hasil.size < 2_000) {
        val nama = String(b, i + 46, dua(i + 28).also { if (i + 46 + it > b.size) rusak() }, Charsets.UTF_8)
        val tambahan = i + 46 + dua(i + 28)
        val ukuran = longArrayOf(empat(i + 24), empat(i + 20), empat(i + 42))
        // Ukuran 64-bit ditulis di bagian tambahan, hanya untuk nilai yang tidak muat.
        var t = tambahan
        while (t + 4 <= tambahan + dua(i + 30)) {
            if (dua(t) == 1) {
                var p = t + 4
                for (k in ukuran.indices) if (ukuran[k] == 0xFFFFFFFFL) { ukuran[k] = delapan(p); p += 8 }
            }
            t += 4 + dua(t + 2)
        }
        if (!nama.endsWith("/") && perlu(nama)) {
            if (dua(i + 8) and 1 != 0) throw GagalBaca(SebabGagal.TERKUNCI)
            val kepala = letak(ukuran[2])
            val mulai = kepala + 30 + dua(kepala + 26) + dua(kepala + 28)
            val padat = ukuran[1]
            if (padat < 0 || mulai + padat > b.size) rusak()
            val satu = when (dua(i + 10)) {
                0 -> b.copyOfRange(mulai, mulai + padat.toInt())
                8 -> kembangkan(b, mulai, padat.toInt(), BATAS_ISI_ZIP - total)
                else -> throw GagalBaca(SebabGagal.TIDAK_DIKENAL)
            }
            total += satu.size
            hasil[nama] = satu
        }
        i = tambahan + dua(i + 30) + dua(i + 32)
    }
    return hasil
}

private fun kembangkan(b: ByteArray, mulai: Int, banyak: Int, batas: Long): ByteArray {
    val alat = Inflater(true)
    val keluar = java.io.ByteArrayOutputStream()
    val wadah = ByteArray(16 * 1024)
    try {
        alat.setInput(b, mulai, banyak)
        while (!alat.finished()) {
            val n = alat.inflate(wadah)
            if (n == 0 && (alat.needsInput() || alat.needsDictionary())) throw GagalBaca(SebabGagal.RUSAK)
            keluar.write(wadah, 0, n)
            if (keluar.size() > batas) throw GagalBaca(SebabGagal.TERLALU_BESAR)
        }
    } catch (_: DataFormatException) {
        throw GagalBaca(SebabGagal.RUSAK)
    } finally {
        alat.end()
    }
    return keluar.toByteArray()
}

// ---------- Excel baru (.xlsx, ECMA-376) ----------

private fun bacaXml(isi: ByteArray, penangan: DefaultHandler) =
    SAXParserFactory.newInstance().newSAXParser().parse(InputSource(ByteArrayInputStream(isi)), penangan)

/** Tidak pernah membuka alamat atau file lain yang disebut di dalam XML. */
private abstract class Penangan : DefaultHandler() {
    override fun resolveEntity(publicId: String?, systemId: String?) = InputSource(ByteArrayInputStream(ByteArray(0)))
    protected fun pendek(qName: String) = qName.substringAfter(':')
    protected fun Attributes.nilai(nama: String): String? =
        getValue(nama) ?: (0 until length).firstOrNull { getQName(it).substringAfter(':') == nama }?.let(::getValue)
}

private class TeksBersama : Penangan() {
    val isi = ArrayList<String>()
    private val kini = StringBuilder()
    private var diTeks = false
    private var diFonetik = false

    override fun startElement(uri: String?, lokal: String?, q: String, a: Attributes) {
        when (pendek(q)) { "si" -> kini.setLength(0); "t" -> diTeks = true; "rPh" -> diFonetik = true }
    }

    override fun characters(ch: CharArray, awal: Int, banyak: Int) { if (diTeks && !diFonetik) kini.append(ch, awal, banyak) }

    override fun endElement(uri: String?, lokal: String?, q: String) {
        when (pendek(q)) { "si" -> isi += kini.toString(); "t" -> diTeks = false; "rPh" -> diFonetik = false }
    }
}

/** Mencari gaya sel yang menampilkan tanggal; di Excel tanggal hanyalah angka dengan gaya tertentu. */
private class GayaTanggal : Penangan() {
    private val format = HashMap<Int, Boolean>()
    private val gaya = ArrayList<Int>()
    private var diXf = false
    val tanggal: Set<Int> get() = gaya.indices.filter { i -> gaya[i].let { format[it] ?: formatBawaanTanggal(it) } }.toSet()

    override fun startElement(uri: String?, lokal: String?, q: String, a: Attributes) {
        when (pendek(q)) {
            "numFmt" -> a.nilai("numFmtId")?.toIntOrNull()?.let { format[it] = formatTanggal(a.nilai("formatCode").orEmpty()) }
            "cellXfs" -> diXf = true
            "xf" -> if (diXf) gaya += a.nilai("numFmtId")?.toIntOrNull() ?: 0
        }
    }

    override fun endElement(uri: String?, lokal: String?, q: String) { if (pendek(q) == "cellXfs") diXf = false }
}

internal fun formatBawaanTanggal(id: Int) = id in 14..22 || id in 27..36 || id in 45..47 || id in 50..58

/** Huruf d, m, y, h, atau s di luar tanda kutip dan kurung siku menandakan tanggal atau jam. */
internal fun formatTanggal(kode: String): Boolean {
    val bersih = kode.replace(Regex("\"[^\"]*\"|\\\\.|\\[[^\\]]*]|_."), "")
    return bersih.any { it in "dmyhsDMYHS" } && !bersih.contains("General", ignoreCase = true)
}

private class BukuKerja : Penangan() {
    val lembar = ArrayList<Pair<String, String>>()
    var sejak1904 = false

    override fun startElement(uri: String?, lokal: String?, q: String, a: Attributes) {
        when (pendek(q)) {
            "sheet" -> if (a.nilai("state").let { it == null || it == "visible" }) lembar += a.nilai("name").orEmpty() to (a.getValue("r:id") ?: a.nilai("id").orEmpty())
            "workbookPr" -> sejak1904 = a.nilai("date1904").let { it == "1" || it == "true" }
        }
    }
}

private class Hubungan : Penangan() {
    val isi = HashMap<String, String>()
    override fun startElement(uri: String?, lokal: String?, q: String, a: Attributes) {
        if (pendek(q) == "Relationship") isi[a.nilai("Id").orEmpty()] = a.nilai("Target").orEmpty()
    }
}

private class IsiLembar(private val teks: List<String>, private val tanggal: Set<Int>, private val sejak1904: Boolean) : Penangan() {
    val susun = SusunBaris()
    private val kini = StringBuilder()
    private var baris = -1
    private var kolom = -1
    private var jenis = ""
    private var gaya = 0
    private var diNilai = false

    override fun startElement(uri: String?, lokal: String?, q: String, a: Attributes) {
        when (pendek(q)) {
            "row" -> {
                baris = a.nilai("r")?.toIntOrNull()?.minus(1) ?: (baris + 1)
                kolom = -1
            }
            "c" -> {
                kolom = a.nilai("r")?.let(::nomorKolom) ?: (kolom + 1)
                jenis = a.nilai("t").orEmpty()
                gaya = a.nilai("s")?.toIntOrNull() ?: 0
                kini.setLength(0)
            }
            "v", "t" -> diNilai = true
        }
    }

    override fun characters(ch: CharArray, awal: Int, banyak: Int) { if (diNilai) kini.append(ch, awal, banyak) }

    override fun endElement(uri: String?, lokal: String?, q: String) {
        when (pendek(q)) {
            "v", "t" -> diNilai = false
            "c" -> {
                val isi = kini.toString()
                val sel = when (jenis) {
                    "s" -> isi.trim().toIntOrNull()?.let(teks::getOrNull)?.let(::kotakTeks)
                    "inlineStr", "str" -> kotakTeks(isi)
                    "b", "e" -> null
                    "d" -> try { Kotak.Waktu(LocalDateTime.parse(isi.trim().removeSuffix("Z"))) } catch (_: DateTimeParseException) { kotakTeks(isi) }
                    else -> isi.trim().toDoubleOrNull()?.let { if (gaya in tanggal) waktuExcel(it, sejak1904) else Kotak.Angka(it) }
                }
                susun.taruh(baris, kolom, sel)
            }
        }
    }
}

/** Mengumpulkan sel yang datang satu per satu menjadi baris yang rapat. */
internal class SusunBaris {
    private val isi = ArrayList<ArrayList<Kotak?>>()
    val baris: List<List<Kotak?>> get() = isi

    fun taruh(baris: Int, kolom: Int, sel: Kotak?) {
        if (sel == null || baris < 0 || kolom < 0 || kolom > 255) return
        if (baris >= BATAS_BARIS) throw GagalBaca(SebabGagal.TERLALU_BESAR)
        while (isi.size <= baris) isi += ArrayList<Kotak?>()
        val b = isi[baris]
        while (b.size <= kolom) b += null
        b[kolom] = sel
    }
}

internal fun kotakTeks(t: String): Kotak? = angkaLatin(t).trim().takeIf { it.isNotEmpty() }?.let(Kotak::Teks)

/** "AB12" → 27 */
internal fun nomorKolom(alamat: String): Int {
    var n = 0
    for (c in alamat) {
        if (c !in 'A'..'Z') break
        n = n * 26 + (c - 'A' + 1)
    }
    return n - 1
}

/** Angka Excel adalah banyaknya hari sejak 30 Des 1899; pecahannya jam. */
internal fun waktuExcel(x: Double, sejak1904: Boolean): Kotak {
    if (x < 1 || x > 100_000) return Kotak.Angka(x)
    val hari = floor(x).toLong() + if (sejak1904) 1462 else 0
    val detik = ((x - floor(x)) * 86_400).roundToLong()
    return Kotak.Waktu(LocalDate.of(1899, 12, 30).plusDays(hari).atStartOfDay().plusSeconds(detik))
}

private fun bacaXlsx(bagian: Map<String, ByteArray>): List<Lembaran> {
    val buku = BukuKerja().also { bacaXml(bagian.getValue("xl/workbook.xml"), it) }
    val hubungan = Hubungan().also { h -> bagian["xl/_rels/workbook.xml.rels"]?.let { bacaXml(it, h) } }
    val teks = TeksBersama().also { t -> bagian["xl/sharedStrings.xml"]?.let { bacaXml(it, t) } }.isi
    val tanggal = GayaTanggal().also { g -> bagian["xl/styles.xml"]?.let { bacaXml(it, g) } }.tanggal
    return buku.lembar.mapIndexedNotNull { i, (nama, id) ->
        val tujuan = hubungan.isi[id]?.let { if (it.startsWith("/")) it.drop(1) else "xl/$it" } ?: "xl/worksheets/sheet${i + 1}.xml"
        bagian[tujuan]?.let { Lembaran(nama, IsiLembar(teks, tanggal, buku.sejak1904).also { l -> bacaXml(it, l) }.susun.baris) }
    }
}

// ---------- Tulisan: CSV, tab, dan tabel web ----------

/** Huruf bawaan Windows di negara yang bukan 1252 [S: Microsoft, Code Page Identifiers]. */
private val HURUF_WINDOWS: Map<String, String> =
    ("TR AZ".split(' ').map { it to "windows-1254" } + "SA AE EG KW QA BH OM JO IQ LB LY MA TN DZ SD SY YE PS MR".split(' ').map { it to "windows-1256" } +
        "RU UA BY BG RS MK KZ KG".split(' ').map { it to "windows-1251" } + "PL CZ SK HU RO SI HR BA ME AL".split(' ').map { it to "windows-1250" } +
        listOf("TH" to "windows-874", "VN" to "windows-1258", "GR" to "windows-1253", "CY" to "windows-1253", "IL" to "windows-1255")).toMap()

/** Excel di Windows sering menyimpan CSV sebagai huruf bawaan negaranya, atau UTF-16. */
internal fun jadiTeks(isi: ByteArray): String = when {
    isi.diawali(0xEF, 0xBB, 0xBF) -> String(isi, 3, isi.size - 3, Charsets.UTF_8)
    isi.diawali(0xFF, 0xFE) -> String(isi, 2, isi.size - 2, Charsets.UTF_16LE)
    isi.diawali(0xFE, 0xFF) -> String(isi, 2, isi.size - 2, Charsets.UTF_16BE)
    else -> try {
        Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(isi)).toString()
    } catch (_: CharacterCodingException) {
        String(isi, HURUF_WINDOWS[negara.kode]?.takeIf(Charset::isSupported)?.let(Charset::forName) ?: Charset.forName("windows-1252"))
    }
}

private fun bacaTulisan(isi: ByteArray, nama: String): List<Lembaran> {
    val teks = jadiTeks(isi)
    val contoh = teks.take(4_000)
    // File biner lain, misalnya gambar atau dokumen Word lama.
    if (contoh.count { it < ' ' && it !in "\r\n\t" } > contoh.length / 100) throw GagalBaca(SebabGagal.TIDAK_DIKENAL)
    if ("urn:schemas-microsoft-com:office:spreadsheet" in teks.take(4_000)) return bacaTabelXml(isi, nama)
    if (Regex("<table[\\s>]", RegexOption.IGNORE_CASE).containsMatchIn(teks.take(200_000))) return listOf(Lembaran(nama, bacaTabelWeb(teks)))
    return listOf(Lembaran(nama, bacaCsv(teks).map { b -> b.map(::kotakTeks) }))
}

/** Pemisahnya dikenali sendiri: titik koma, tab, pipa, atau koma (riset ekspor kasir §4). */
internal fun bacaCsv(teks: String): List<List<String>> {
    var isi = teks
    val petunjuk = Regex("^\\s*sep=(.)\\r?\\n", RegexOption.IGNORE_CASE).find(teks)
    if (petunjuk != null) {
        isi = teks.substring(petunjuk.range.last + 1)
        return belahCsv(isi, petunjuk.groupValues[1][0], Int.MAX_VALUE)
    }
    val pemisah = listOf(';', '\t', '|', ',').maxByOrNull { p ->
        val kolom = belahCsv(isi, p, 60).map { it.size }.filter { it > 1 }
        // Yang paling sering menghasilkan jumlah kolom yang sama, bukan yang kolomnya paling banyak.
        kolom.groupingBy { it }.eachCount().values.maxOrNull() ?: 0
    }!!
    return belahCsv(isi, pemisah, Int.MAX_VALUE)
}

private fun belahCsv(teks: String, pemisah: Char, batas: Int): List<List<String>> {
    val hasil = ArrayList<List<String>>()
    var baris = ArrayList<String>()
    val sel = StringBuilder()
    var kutip = false
    var i = 0
    fun tutupBaris() {
        baris.add(sel.toString())
        sel.setLength(0)
        if (baris.size > 1 || baris[0].isNotBlank()) hasil += baris
        baris = ArrayList()
        if (hasil.size > BATAS_BARIS) throw GagalBaca(SebabGagal.TERLALU_BESAR)
    }
    while (i < teks.length && hasil.size < batas) {
        val c = teks[i]
        when {
            kutip && c == '"' && teks.getOrNull(i + 1) == '"' -> { sel.append('"'); i++ }
            kutip && c == '"' -> kutip = false
            kutip -> sel.append(c)
            c == '"' && sel.isBlank() -> { sel.setLength(0); kutip = true }
            c == pemisah -> { baris.add(sel.toString()); sel.setLength(0) }
            c == '\n' -> tutupBaris()
            c == '\r' -> if (teks.getOrNull(i + 1) != '\n') tutupBaris()
            else -> sel.append(c)
        }
        i++
    }
    if (hasil.size < batas && (sel.isNotEmpty() || baris.isNotEmpty())) tutupBaris()
    return hasil
}

private val POLA_BARIS_WEB = Regex("<tr[\\s>].*?(?=<tr[\\s>]|</table|$)", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
private val POLA_SEL_WEB = Regex("<t[dh]([^>]*)>(.*?)(?=</t[dh]>|<t[dh][\\s>]|</tr>|$)", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
private val POLA_GABUNG = Regex("colspan\\s*=\\s*[\"']?(\\d+)", RegexOption.IGNORE_CASE)

/** Banyak kasir menyimpan tabel web dengan nama ".xls". */
private fun bacaTabelWeb(teks: String): List<List<Kotak?>> = POLA_BARIS_WEB.findAll(teks).map { b ->
    POLA_SEL_WEB.findAll(b.value).flatMap { s ->
        val isi = s.groupValues[2].replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), " ").replace(Regex("<[^>]*>"), "")
        val gabung = POLA_GABUNG.find(s.groupValues[1])?.groupValues?.get(1)?.toIntOrNull()?.coerceIn(1, 50) ?: 1
        listOf(kotakTeks(tandaWeb(isi))) + List(gabung - 1) { null }
    }.toList()
}.toList()

private fun tandaWeb(t: String) = t.replace("&nbsp;", " ").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"")
    .replace(Regex("&#(\\d{1,6});")) { m -> m.groupValues[1].toInt().takeIf { it in 32..0xFFFF }?.toChar()?.toString().orEmpty() }
    .replace("&amp;", "&").replace(Regex("\\s+"), " ")

// ---------- Word, OpenDocument, dan Excel berbentuk XML ----------

/** Tabel di dokumen Word menjadi baris dan kolom; tulisan biasa menjadi satu baris per paragraf. */
private class IsiWord : Penangan() {
    val susun = SusunBaris()
    private val kini = StringBuilder()
    private var baris = 0
    private var kolom = 0
    private var dalam = 0
    private var diTeks = false

    override fun startElement(uri: String?, lokal: String?, q: String, a: Attributes) {
        when (pendek(q)) {
            "tbl" -> dalam++
            "tr" -> if (dalam == 1) kolom = 0
            "tc" -> if (dalam == 1) kini.setLength(0)
            "p" -> if (dalam == 0) kini.setLength(0)
            "t" -> diTeks = true
            "tab", "br" -> if (kini.isNotEmpty()) kini.append(if (dalam == 0 && pendek(q) == "tab") '\t' else ' ')
        }
    }

    override fun characters(ch: CharArray, awal: Int, banyak: Int) { if (diTeks) kini.append(ch, awal, banyak) }

    override fun endElement(uri: String?, lokal: String?, q: String) {
        when (pendek(q)) {
            "t" -> diTeks = false
            "tbl" -> dalam--
            "tc" -> if (dalam == 1) susun.taruh(baris, kolom++, kotakTeks(kini.toString()))
            "tr" -> if (dalam == 1) baris++
            "p" -> if (dalam > 0) kini.append(' ') else {
                if (kini.isNotBlank()) kini.toString().split('\t').forEachIndexed { i, t -> susun.taruh(baris, i, kotakTeks(t)) }.also { baris++ }
            }
        }
    }
}

/** LibreOffice (.ods), dan Excel 2003 berbentuk XML yang masih dipakai sebagian kasir dengan nama ".xls". */
private class IsiTabelXml(private val nama: String) : Penangan() {
    private val lembar = ArrayList<Pair<String, SusunBaris>>()
    private val kini = StringBuilder()
    private var baris = -1
    private var kolom = -1
    private var ulangBaris = 1
    private var ulangSel = 1
    private var jenis = ""
    private var nilai: String? = null
    private var diSel = false
    val hasil get() = lembar.map { (n, s) -> Lembaran(n, s.baris) }

    override fun startElement(uri: String?, lokal: String?, q: String, a: Attributes) {
        when (pendek(q)) {
            "Worksheet", "table" -> { lembar += a.nilai(if (pendek(q) == "table") "name" else "Name").orEmpty().ifEmpty { nama } to SusunBaris(); baris = -1; ulangBaris = 1 }
            "Row", "table-row" -> {
                baris = a.nilai("Index")?.toIntOrNull()?.minus(1) ?: (baris + ulangBaris)
                ulangBaris = a.nilai("number-rows-repeated")?.toIntOrNull()?.coerceAtLeast(1) ?: 1
                kolom = -1
                ulangSel = 1
            }
            "Cell", "table-cell", "covered-table-cell" -> {
                kolom = a.nilai("Index")?.toIntOrNull()?.minus(1) ?: (kolom + ulangSel)
                ulangSel = a.nilai("number-columns-repeated")?.toIntOrNull()?.coerceAtLeast(1) ?: ((a.nilai("MergeAcross")?.toIntOrNull() ?: 0) + 1)
                jenis = a.nilai("value-type").orEmpty()
                nilai = a.nilai("date-value") ?: a.nilai("value")
                kini.setLength(0)
                diSel = true
            }
            "Data" -> jenis = a.nilai("Type").orEmpty()
        }
    }

    override fun characters(ch: CharArray, awal: Int, banyak: Int) { if (diSel) kini.append(ch, awal, banyak) }

    override fun endElement(uri: String?, lokal: String?, q: String) {
        if (pendek(q) !in setOf("Cell", "table-cell")) return
        diSel = false
        val isi = (nilai ?: kini.toString()).trim()
        val sel = when (jenis) {
            "Number", "float", "currency", "percentage" -> isi.toDoubleOrNull()?.let(Kotak::Angka)
            "DateTime", "date" -> waktuIso(isi)
            else -> kotakTeks(kini.toString())
        } ?: return
        lembar.lastOrNull()?.second?.taruh(baris, kolom, sel)
    }
}

private fun waktuIso(t: String): Kotak? = try {
    Kotak.Waktu(if (t.length <= 10) LocalDate.parse(t).atStartOfDay() else LocalDateTime.parse(t.removeSuffix("Z")))
} catch (_: DateTimeParseException) {
    kotakTeks(t)
}

private fun bacaWord(isi: ByteArray) = listOf(Lembaran("", IsiWord().also { bacaXml(isi, it) }.susun.baris))

private fun bacaTabelXml(isi: ByteArray, nama: String) = IsiTabelXml(nama).also { bacaXml(isi, it) }.hasil
