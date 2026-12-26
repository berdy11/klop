package app.kloply.mesin

import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

private val BULAN_BACA = mapOf(
    "jan" to 1, "feb" to 2, "mar" to 3, "apr" to 4, "mei" to 5, "may" to 5, "jun" to 6, "jul" to 7, "agu" to 8, "agt" to 8, "ags" to 8,
    "aug" to 8, "sep" to 9, "okt" to 10, "oct" to 10, "nov" to 11, "des" to 12, "dec" to 12,
)
/** Nama lengkap atau singkatannya saja, supaya "10 martabak" tidak terbaca 10 Maret. */
private const val NAMA_BULAN = "(jan(?:uari|uary)?|feb(?:ruari|ruary)?|mar(?:et|ch)?|apr(?:il)?|mei|may|june?|juni|jul[iy]?|agu(?:stus)?|agt|ags|" +
    "aug(?:ust)?|sep(?:t|tember)?|okt(?:ober)?|oct(?:ober)?|nov(?:ember)?|des(?:ember)?|dec(?:ember)?)(?![a-z])"

private val POLA_TAHUN_DULU = Regex("(?<!\\d)(\\d{4})[-/.](\\d{1,2})[-/.](\\d{1,2})(?!\\d)")
private val POLA_ANGKA_SEMUA = Regex("(?<![\\d/.-])(\\d{1,2})([-/.])(\\d{1,2})\\2(\\d{4}|\\d{2})(?!\\d)")
private val POLA_BULAN = Regex("(?<!\\d)(\\d{1,2})[ -]$NAMA_BULAN\\.?,?(?:[ -]'?(\\d{4}|\\d{2})(?![\\d:.]))?", RegexOption.IGNORE_CASE)
private val POLA_BULAN_DULU = Regex("(?<![a-z])$NAMA_BULAN\\.? (\\d{1,2}),? (\\d{4})(?!\\d)", RegexOption.IGNORE_CASE)
private val POLA_PENDEK = Regex("(?<![\\d/.-])(\\d{1,2})[-/](\\d{1,2})(?![\\d/-])")
/** Sebutan pagi dan siang dari CLDR semua bahasa aplikasi [S], ditambah sebutan sehari-harinya. */
private const val SIANG = "p\\.?\\s?m\\.?|petang|ptg|chiều|tối|ch|ös|หลังเที่ยง|مساءً|مساء|م"
private const val PAGI = "a\\.?\\s?m\\.?|pg|sáng|sa|öö|ก่อนเที่ยง|صباحًا|صباحا|ص"
private val POLA_JAM = Regex(
    "(?:(?<!\\p{L})($SIANG|$PAGI)\\s*)?(?<!\\d)(\\d{1,2})[:.](\\d{2})(?:[:.](\\d{2})(?:\\.\\d+)?)?(?:\\s*($SIANG|$PAGI)(?!\\p{L}))?", RegexOption.IGNORE_CASE,
)
private val POLA_SIANG = Regex(SIANG, RegexOption.IGNORE_CASE)

/**
 * Pintu masuk semua tulisan dari luar aplikasi: angka Arab, Persia, dan Thai menjadi 0–9, tanda arah baca dibuang, dan spasi sempit
 * menjadi spasi biasa. Tanpa ini `\d` cocok dengan angka Arab di Android tetapi tidak di Java komputer, sehingga tesnya menipu.
 */
fun angkaLatin(teks: String): String = if (teks.all { it.code < 0x80 }) teks else buildString(teks.length) {
    teks.forEach { c ->
        when {
            c.code >= 0x80 && c.isDigit() -> append('0' + Character.digit(c, 10))
            c == '\u200E' || c == '\u200F' || c == '\u061C' || c in '\u202A'..'\u202E' || c in '\u2066'..'\u2069' -> Unit
            c == '\u202F' || c == '\u00A0' -> append(' ')
            else -> append(c)
        }
    }
}

/** Dengan titik, dua angka di belakang bisa berarti jam ("21.30.15"), kecuali di negara yang menulis tanggalnya begitu. */
private fun mungkinJam(m: MatchResult): Boolean =
    m.groupValues[2] == "." && m.groupValues[4].length == 2 && !(negara.tanggalBertitik && 2000 + m.groupValues[4].toInt() in LocalDate.now().year.let { it - 1..it + 1 })

private const val TAHUN_BUDDHA = 543

/** Tahun Buddha (Thailand, 2569 = 2026) dikenali dari besarnya. Dua angka dianggap Buddha bila tahun Masehinya masih jauh di depan. */
private fun tahunMasehi(t: Int, kini: Int): Int = when {
    t in 2000 + TAHUN_BUDDHA..2099 + TAHUN_BUDDHA -> t - TAHUN_BUDDHA
    t >= 100 -> t
    2000 + t > kini + 1 && 2500 + t - TAHUN_BUDDHA in 2000..kini + 1 -> 2500 + t - TAHUN_BUDDHA
    else -> 2000 + t
}

private fun tanggalSah(tahun: Int, bulan: Int, hari: Int, kini: Int = LocalDate.now().year): LocalDate? = try {
    LocalDate.of(tahunMasehi(tahun, kini), bulan, hari).takeIf { it.year in 2000..2099 }
} catch (_: DateTimeException) {
    null
}

/** Tanpa tahun: tanggal terakhir yang belum lewat [hariIni], karena yang direkap selalu sudah terjadi. */
private fun tanpaTahun(bulan: Int, hari: Int, hariIni: LocalDate): LocalDate? =
    tanggalSah(hariIni.year, bulan, hari)?.takeIf { it <= hariIni } ?: tanggalSah(hariIni.year - 1, bulan, hari)

/**
 * Semua tanggal di dalam [teks], menurut urutannya. Hari ditulis sebelum bulan (18/12/2026) kecuali [bulanDulu].
 * Tanggal tanpa tahun hanya dibaca bila [hariIni] diberikan.
 */
fun cariTanggal(tulisan: String, bulanDulu: Boolean = false, hariIni: LocalDate? = null): List<LocalDate> {
    val teks = angkaLatin(tulisan)
    val kini = (hariIni ?: LocalDate.now()).year
    val ada = ArrayList<Pair<IntRange, LocalDate>>()
    fun tambah(pola: Regex, baca: (MatchResult) -> LocalDate?) = pola.findAll(teks).forEach { m ->
        if (ada.none { it.first.first <= m.range.last && m.range.first <= it.first.last }) baca(m)?.let { ada += m.range to it }
    }
    tambah(POLA_TAHUN_DULU) { m -> m.angka(1)?.let { t -> tanggalSah(t, m.angka(2)!!, m.angka(3)!!, kini) } }
    tambah(POLA_ANGKA_SEMUA) { m ->
        val (a, b) = m.angka(1)!! to m.angka(3)!!
        if (mungkinJam(m)) null
        else tanggalSah(m.angka(4)!!, if (bulanDulu) a else b, if (bulanDulu) b else a, kini)
    }
    tambah(POLA_BULAN_DULU) { m -> tanggalSah(m.angka(3)!!, BULAN_BACA.getValue(m.groupValues[1].take(3).lowercase()), m.angka(2)!!, kini) }
    tambah(POLA_BULAN) { m ->
        val bulan = BULAN_BACA.getValue(m.groupValues[2].take(3).lowercase())
        val tahun = m.angka(3)
        if (tahun != null) tanggalSah(tahun, bulan, m.angka(1)!!, kini) else hariIni?.let { tanpaTahun(bulan, m.angka(1)!!, it) }
    }
    if (hariIni != null) tambah(POLA_PENDEK) { m -> tanpaTahun(m.angka(if (bulanDulu) 1 else 2)!!, m.angka(if (bulanDulu) 2 else 1)!!, hariIni) }
    return ada.sortedBy { it.first.first }.map { it.second }
}

private fun MatchResult.angka(i: Int): Int? = groupValues[i].toIntOrNull()

/** Bulan yang disebut di sebuah judul, misalnya "Rekap Desember". */
internal fun bulanDi(teks: String): Int? =
    Regex("(?<![a-z])$NAMA_BULAN", RegexOption.IGNORE_CASE).find(teks)?.let { BULAN_BACA.getValue(it.groupValues[1].take(3).lowercase()) }

/** Laporan yang menulis bulan di depan ketahuan dari angka keduanya yang lebih dari 12. Null bila tidak ada buktinya. */
private fun urutanTerbukti(contoh: Iterable<String>): Boolean? {
    var ya: Boolean? = null
    contoh.forEach { t ->
        val l = angkaLatin(t)
        (POLA_ANGKA_SEMUA.findAll(l) + POLA_PENDEK.findAll(l)).forEach { m ->
            val kedua = if (m.groupValues.size > 3) m.angka(3)!! else m.angka(2)!!
            if (m.angka(1)!! in 13..31) return false
            if (kedua in 13..31) ya = true
        }
    }
    return ya
}

/** Tanpa bukti di laporannya: menurut kebiasaan negara usaha. */
internal fun bulanDulu(contoh: Iterable<String>): Boolean = urutanTerbukti(contoh) ?: (negara.bulanDulu ?: false)

/** Tanggal yang sama bisa berarti dua hari, misalnya 03/12/2026. [ganti] membaca ulang laporannya dengan urutan satunya. */
class TanggalRagu<T>(val tulisan: String, val dipakai: LocalDate, val lain: LocalDate, internal val bulanDulu: Boolean, val ganti: () -> T)

/** [ragu]: tulisan yang bisa dibaca dua cara, dan dua hasilnya. Null bila sudah pasti. */
internal class Urutan(val bulanDulu: Boolean, val ragu: Triple<String, LocalDate, LocalDate>?) {
    fun <T> tanyakan(ganti: (Boolean) -> T): TanggalRagu<T>? = ragu?.let { (tulisan, a, b) -> TanggalRagu(tulisan, a, b, bulanDulu) { ganti(!bulanDulu) } }
}

/**
 * Urutan hari dan bulan di satu laporan: dari angkanya sendiri, lalu dari negara usaha. Ditanyakan bila negaranya memakai dua-duanya, atau
 * bila hasilnya janggal sedangkan bacaan satunya wajar: ada hari yang belum terjadi, atau tersebar lebih dari dua bulan sedangkan satunya
 * paling lama sebulan [D]. [pilihan]: jawaban pengguna.
 */
internal fun urutanTanggal(contoh: List<String>, hariIni: LocalDate, pilihan: Boolean? = null, pendek: Boolean = false): Urutan {
    (pilihan ?: urutanTerbukti(contoh))?.let { return Urutan(it, null) }
    fun baca(dulu: Boolean) = contoh.flatMap { cariTanggal(it, dulu, hariIni.takeIf { pendek }) }
    val bawaan = negara.bulanDulu ?: false
    val biasa = baca(bawaan)
    val satunya = baca(!bawaan)
    if (biasa == satunya) return Urutan(bawaan, null)
    fun wajar(l: List<LocalDate>, hari: Long) = l.isNotEmpty() && l.max() <= hariIni.plusDays(1) && l.min().plusDays(hari) >= l.max()
    val janggal = !wajar(biasa, 62) && wajar(satunya, 31)
    if (negara.bulanDulu != null && !janggal) return Urutan(bawaan, null)
    val pakai = if (janggal) !bawaan else bawaan
    val ragu = contoh.asSequence().flatMap { t -> angkaLatin(t).let { l -> POLA_ANGKA_SEMUA.findAll(l) + if (pendek) POLA_PENDEK.findAll(l) else emptySequence() } }.firstNotNullOfOrNull { m ->
        val a = cariTanggal(m.value, pakai, hariIni.takeIf { pendek }).firstOrNull()
        val b = cariTanggal(m.value, !pakai, hariIni.takeIf { pendek }).firstOrNull()
        if (a == null || b == null || a == b) null else Triple(m.value, a, b)
    }
    return Urutan(pakai, ragu)
}

internal fun cariJam(tulisan: String): LocalTime? {
    // Tanggalnya dibuang dulu, supaya "18.12.2026" tidak dibaca jam.
    val sisa = listOf(POLA_TAHUN_DULU, POLA_ANGKA_SEMUA, POLA_BULAN_DULU, POLA_BULAN).fold(angkaLatin(tulisan)) { t, p ->
        p.replace(t) { m -> if (p === POLA_ANGKA_SEMUA && mungkinJam(m)) m.value else " " }
    }
    val m = POLA_JAM.find(sisa) ?: return null
    var jam = m.angka(2)!!
    val sebutan = m.groupValues[5].ifEmpty { m.groupValues[1] }
    when {
        sebutan.isEmpty() -> Unit
        POLA_SIANG.matches(sebutan) -> if (jam < 12) jam += 12
        jam == 12 -> jam = 0
    }
    val menit = m.angka(3)!!
    return if (jam in 0..23 && menit in 0..59) LocalTime.of(jam, menit) else null
}

/** Sama dengan [tanggalJual] untuk jam yang tertulis di laporan kasir. */
fun tanggalJual(t: LocalDateTime): LocalDate = if (t.hour < 4) t.toLocalDate().minusDays(1) else t.toLocalDate()
