package app.kloply.mesin

import java.time.LocalDate
import kotlin.math.roundToLong

/** Kenapa angkanya perlu dilihat lagi sebelum disimpan (butir 87). */
sealed interface Ragu {
    /** Angka besar di baris yang sama dianggap uang. Dalam satuan biasa (dolar, bukan sen). */
    data class Rupiah(val angka: Double) : Ragu
    data object Besar : Ragu
    data class DuaAngka(val dipakai: Long) : Ragu
    data class Dibulatkan(val tertulis: Double) : Ragu
    /** Tertulis lebih dari sekali, jadi dijumlahkan. */
    data object Dijumlahkan : Ragu
    /** Angkanya samar di foto. */
    data object KurangJelas : Ragu
    /** Nama menunya terbaca, angkanya tidak. Jumlahnya 0 sampai diisi. */
    data object TakTerbaca : Ragu
    /** Ditulis AI, tetapi tidak ketemu di laporan aslinya. */
    data object TakCocok : Ragu
}

/** Satu menu yang terbaca. [tanggal] null bila tidak tertulis. [kembali]: porsi yang dibatalkan atau uangnya dikembalikan. */
data class JualTerbaca(
    val nama: String,
    val jumlah: Long,
    val tanggal: LocalDate? = null,
    val kembali: Long = 0,
    /** Harga satu porsi yang tertulis di laporan. */
    val harga: Long? = null,
    /** Kelompok menu menurut laporan, apa adanya. */
    val kelompok: String? = null,
    val ragu: Ragu? = null,
    /** Tulisan di dalam kurung, misalnya "1 buat anak2". */
    val catatan: String = "",
    /** Letak barisnya di foto. */
    val letak: Letak? = null,
    /** Tulisan aslinya, untuk dibandingkan. */
    val asal: String = "",
)

/** [sisa]: baris yang tidak dibaca sebagai penjualan. Selalu ditampilkan, tidak pernah dibuang diam-diam. */
class HasilBaca(
    val baris: List<JualTerbaca>,
    val sisa: List<String>,
    val rentang: Rentang? = null,
    /** Total yang tertulis dan jumlah yang terbaca, hanya bila berbeda. */
    val bedaTotal: Pair<Long, Long>? = null,
    val raguTanggal: TanggalRagu<HasilBaca>? = null,
)

private const val HARI_BACA = "senin|selasa|rabu|kamis|jum.?at|sabtu|minggu|ahad|monday|tuesday|wednesday|thursday|friday|saturday|sunday"
private val POLA_JUDUL_HARI = Regex("^(?:(?:rekap|penjualan|laporan|terjual|tgl|tanggal|hari|shift|pagi|siang|sore|malam|recap|sales|report|date)\\b[ .:]*)*(?:(?:$HARI_BACA)\\b)?[ ,.:-]*$", RegexOption.IGNORE_CASE)
internal val POLA_AWAL_TANGGAL = Regex(
    "^(?:(?:rekap|penjualan|laporan|terjual|tgl|tanggal|hari|recap|sales|report|date)\\b[ .:]*)*(?:(?:$HARI_BACA)\\b[ ,]*)?" +
        "(\\d{4}-\\d{1,2}-\\d{1,2}|\\d{1,2}[-/]\\d{1,2}(?:[-/]\\d{2,4})?(?=\\s|$|[,:;])|\\d{1,2} (?:jan|feb|mar|apr|mei|jun|jul|agu|agt|ags|sep|okt|nov|des|may|aug|oct|dec)[a-z]*\\b(?: \\d{4})?)[ ,:;-]*",
    RegexOption.IGNORE_CASE,
)
/** "December 17", yang hanya lazim ditulis di aplikasi berbahasa Inggris. */
private val POLA_BULAN_DEPAN = Regex("\\b((?:jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)[a-z]*) (\\d{1,2})(?=\\s*$|[,:;])", RegexOption.IGNORE_CASE)
internal val BUKAN_MENU = Regex(
    "^(?:grand\\s*total|sub\\s?total|total|jumlah|jml|om[sz]et|setoran|pendapatan|pemasukan|kas|tunai|cash|qris|transfer|tf|gofood|grabfood|" +
        "shopeefood|diskon|pajak|uang|modal|kembalian|struk|bill|" +
        // Nama barisnya di negara lain [D]; belum dicek penutur asli.
        "tax|discounts?|tips|revenue|gross sales|net sales|refunds?|card payments?|credit card|doordash|uber ?eats|foodpanda|jualan|jumlah besar|cukai|diskaun|" +
        "efectivo|tarjeta|propinas?|descuentos?|impuestos?|iva|ingresos|ventas totales|pix|dinheiro|cart[aã]o|d[eé]bito|cr[eé]dito|descontos?|gorjetas?|faturamento|ifood|" +
        "tổng(?: cộng)?|doanh thu|tiền mặt|chuyển khoản|giảm giá|รวม(?:ทั้งหมด)?|ยอดรวม|ยอดขาย|เงินสด|เงินโอน|โอน|ส่วนลด|" +
        "toplam|genel toplam|ara toplam|nakit|kredi kart[ıi]|indirim|kdv|ciro|bahşiş|المجموع|الإجمالي|إجمالي|الاجمالي|نقد[اًي]*|خصم|ضريبة|شبكة|مدى)(?![\\p{L}\\p{M}\\d])",
    setOf(RegexOption.IGNORE_CASE),
)

private val polaJumlah = HashMap<String, Regex>()

/** Angka di dalam kalimat beserta tandanya: "@", lambang uang di depan atau belakang, "rb", dan satuan porsinya. */
private fun polaJumlah(g: Negara): Regex = synchronized(polaJumlah) {
    polaJumlah.getOrPut(g.kode) {
        Regex(
            "(?<![a-z\\d.,])(@\\s*)?((?:${polaLambang(g, true)})\\.?\\s*)?(?:x\\s*)?(\\d(?:[\\d.,]*\\d)?)(?:\\s*(${polaKali(g)})(?![\\p{L}\\p{M}]))?([,.]-)?" +
                "(?:\\s*(${polaLambang(g, false)})\\.?(?![\\p{L}\\d]|\\s*\\d))?" +
                "(?:\\s*(pcs|pc|porsi|servings?|gelas|cups?|buah|bks|bungkus|mangkok|mangkuk|piring|orders?|pieces?|biji|cawan|keping|" +
                "vasos?|tazas?|piezas?|pzas?|porciones|porci[oó]n|unidades|unidade|und?s?|copos?|x[ií]caras?|por[cç][oõ]es|ly|cốc|phần|tách|tô|dĩa|đĩa|chai|" +
                "แก้ว|ถ้วย|ที่|จาน|ชิ้น|ขวด|adet|bardak|fincan|porsiyon|كوب|أكواب|حبة|حبات|طبق|أطباق|x)(?![\\p{L}\\p{M}]))?(?![a-z\\d])",
            RegexOption.IGNORE_CASE,
        )
    }
}
private val POLA_PENGIRIM = Regex("^\\s*\\[[^\\]]*]\\s*[^:]{1,40}:\\s*")
private val POLA_KURUNG_ANGKA = Regex("\\(([^)]*\\d[^)]*)\\)")
private val POLA_KURUNG_AKHIR = Regex("(?<=\\d)\\s*\\(([^)]*)\\)\\s*$")
private val POLA_BUTIR = Regex("^[-•*]\\s*|^\\d+[.)]\\s+")

/**
 * Membaca rekap yang ditulis tangan, atau disalin dari WhatsApp: satu "nama jumlah" per baris atau dipisah koma.
 * Rekap beberapa hari sekaligus dibaca menurut tanggal di atasnya. [urutan]: jawaban pengguna bila tanggalnya bisa dibaca dua cara.
 */
fun bacaRekap(teks: String, hariIni: LocalDate, urutan: Boolean? = null): HasilBaca {
    val urut = urutanTanggal(angkaLatin(teks).lineSequence().mapNotNull { POLA_AWAL_TANGGAL.find(bersihkan(it))?.groupValues?.get(1) }.toList(), hariIni, urutan, pendek = true)
    val baris = ArrayList<JualTerbaca>()
    val sisa = ArrayList<String>()
    var tanggal: LocalDate? = null
    angkaLatin(teks).lineSequence().forEach { asli ->
        var l = bersihkan(asli)
        if (bahasa != Bahasa.ID && cariTanggal(POLA_BULAN_DEPAN.replace(l, "$2 $1"), hariIni = hariIni).isNotEmpty()) l = POLA_BULAN_DEPAN.replace(l, "$2 $1")
        POLA_AWAL_TANGGAL.find(l)?.let { m ->
            val t = cariTanggal(m.groupValues[1], urut.bulanDulu, hariIni).firstOrNull()
            if (t != null) { tanggal = t; l = l.substring(m.range.last + 1).trim() }
        }
        if (l.isEmpty() || POLA_JUDUL_HARI.matches(l)) return@forEach
        l = tanpaPemisahTabel(l)
        val kurung = POLA_KURUNG_ANGKA.find(l) ?: POLA_KURUNG_AKHIR.find(l)
        val catatan = kurung?.groupValues?.get(1)?.trim().orEmpty()
        if (kurung != null) l = l.removeRange(kurung.range)
        val bagian = l.split(Regex(",(?!\\d)|;")).map { it.trim().replace(POLA_BUTIR, "").trim() }.filter { it.isNotEmpty() }
        bagian.forEachIndexed { i, p ->
            val b = satuMenu(p)
            if (b == null) { sisa += p; return@forEachIndexed }
            val lengkap = b.copy(tanggal = tanggal, catatan = if (i == bagian.lastIndex) catatan else "")
            val ada = baris.indexOfFirst { it.tanggal == tanggal && kunciKasir(it.nama) == kunciKasir(b.nama) }
            if (ada < 0) baris += lengkap
            else baris[ada] = baris[ada].let { a -> a.copy(jumlah = a.jumlah + b.jumlah, ragu = Ragu.Dijumlahkan, catatan = a.catatan.ifEmpty { lengkap.catatan }) }
        }
    }
    val hari = baris.mapNotNull { it.tanggal }
    return HasilBaca(baris, sisa, if (hari.isEmpty()) null else Rentang(hari.min(), hari.max()), raguTanggal = urut.tanyakan { bacaRekap(teks, hariIni, it) })
}

/** Emoji, tanda tebal WhatsApp, serta jam dan nama pengirim di pesan yang disalin tidak ikut dibaca. */
internal fun bersihkan(l: String): String = buildString {
    POLA_PENGIRIM.replace(l, "").codePoints().forEach { c ->
        val jenis = Character.getType(c).toByte()
        when {
            jenis == Character.OTHER_SYMBOL || jenis == Character.SURROGATE || jenis == Character.FORMAT || c in 0x1F000..0x1FAFF || c == 0xFE0F -> append(' ')
            c == '*'.code || c == '_'.code || c == '~'.code -> append(' ')
            else -> appendCodePoint(c)
        }
    }
}.replace(Regex("\\s+"), " ").trim()

/** Tabel yang disalin dari Excel: "nama;jumlah;rupiah" menjadi satu baris biasa. */
private fun tanpaPemisahTabel(l: String): String {
    val di = l.indexOfFirst { it == ';' || it == '|' }
    if (di <= 0) return l
    val nama = l.substring(0, di)
    val angka = l.substring(di).split(';', '|').joinToString(" ") { tanpaLambang(it) }
    return if (nama.any { it.isLetter() } && !nama.trimEnd().last().isDigit() && angka.none { it.isLetter() }) l.replace(Regex("[;|]+"), " ") else l
}

private class AngkaTertulis(val tempat: IntRange, val nilai: Double, val bersatuan: Boolean, var uang: Boolean, val polos: Boolean)

/** Yang meragukan ditandai dengan alasannya; yang bukan menu menghasilkan null. */
internal fun satuMenu(p: String): JualTerbaca? {
    if (BUKAN_MENU.containsMatchIn(p) || Regex("(^|\\s)-\\s?\\d").containsMatchIn(p) || Regex("\\d\\s*\\+\\s*\\d").containsMatchIn(p)) return null
    val g = negara
    val desimal = g.mataUang.desimal
    val semua = polaJumlah(g).findAll(p).mapNotNull { m ->
        val (at, depan, n, kali, strip, belakang, satuan) = m.destructured
        val bertanda = at.isNotEmpty() || depan.isNotEmpty() || kali.isNotEmpty() || strip.isNotEmpty() || belakang.isNotEmpty()
        val nilai = (if (bertanda) nilaiUang(n, g, kali.isNotEmpty())?.toDouble() ?: bacaAngka(n) else bacaAngka(n)) ?: return@mapNotNull null
        // "324.000" dan "54.00" tanpa lambang pun lebih mungkin uang daripada porsi.
        val bagian = Regex("[.,]\\d+").findAll(n).map { it.value }.toList()
        val sepertiUang = bagian.any { it.length == 4 && it[0] == g.ribuan } || desimal > 0 && bagian.lastOrNull().let { it != null && it.length == desimal + 1 && it[0] != g.ribuan }
        AngkaTertulis(m.range, nilai * kaliUang(kali, g), satuan.isNotEmpty(), satuan.isEmpty() && (bertanda || sepertiUang), !bertanda)
    }.toList()
    if (semua.isEmpty()) return null
    var ragu: Ragu? = null
    var jumlah = semua.filter { !it.uang }
    if (jumlah.isEmpty()) {
        val satu = semua.singleOrNull()?.takeIf { it.polos && it.nilai < 10_000 } ?: return null
        jumlah = listOf(satu)
        ragu = Ragu.Besar
    }
    if (jumlah.size > 1 && jumlah.any { it.nilai < 1000 }) {
        val besar = jumlah.filter { it.nilai >= 1000 }
        if (besar.isNotEmpty()) {
            ragu = Ragu.Rupiah(besar[0].nilai)
            besar.forEach { it.uang = true }
            jumlah = jumlah - besar.toSet()
        }
    }
    val x = jumlah.find { it.bersatuan } ?: jumlah.last()
    if (x.nilai >= 10_000) return null
    if (x.nilai >= 1000 && ragu == null) ragu = Ragu.Besar
    val bulat = x.nilai.roundToLong()
    if (jumlah.size > 1 && !x.bersatuan) ragu = Ragu.DuaAngka(bulat)
    if (bulat.toDouble() != x.nilai) ragu = Ragu.Dibulatkan(x.nilai)

    val nama = StringBuilder()
    var di = 0
    semua.filter { it === x || it.uang }.forEach { a -> nama.append(p, di, a.tempat.first).append(' '); di = a.tempat.last + 1 }
    nama.append(p, di, p.length)
    val rapi = nama.toString().replace(Regex("\\s+"), " ").replace(Regex("^[\\s:=.,\\-–]+|[\\s:=.,\\-–@/]+$"), "").replace(Regex("\\s+x$", RegexOption.IGNORE_CASE), "").trim()
    if (rapi.none { it.isLetter() } || BUKAN_MENU.containsMatchIn(rapi)) return null
    return JualTerbaca(rapi.replaceFirstChar { it.uppercase() }, bulat, ragu = ragu)
}
