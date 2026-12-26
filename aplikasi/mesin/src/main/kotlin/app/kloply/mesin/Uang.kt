package app.kloply.mesin

import java.math.BigDecimal

/** Sebutan lain untuk mata uang yang sama, selain simbol dan kodenya sendiri. Tanda baca setempat dari CLDR 49 [S], singkatan sehari-harinya [D]. */
private val SEBUTAN_UANG: Map<String, String> = mapOf(
    "USD" to "$ us$", "BRL" to "r$", "MXN" to "mx$ mxn$", "COP" to "col$", "ARS" to "ar$", "CLP" to "cl$", "PEN" to "s/", "VES" to "bs", "AUD" to "a$", "CAD" to "ca$ c$",
    "SGD" to "s$", "NZD" to "nz$", "HKD" to "hk$", "TWD" to "nt$ 元", "TRY" to "tl", "VND" to "đ vnđ", "THB" to "บาท baht", "CNY" to "元 rmb", "JPY" to "円 ￥", "KRW" to "원",
    "INR" to "rs", "PKR" to "rs ₨", "LKR" to "rs රු", "NPR" to "rs रु", "BDT" to "tk", "PHP" to "php p", "MYR" to "rm", "IDR" to "rp", "KHR" to "riel",
    "SAR" to "رس ﷼ sr ريال", "AED" to "دإ dh dhs درهم", "EGP" to "جم le جنيه", "KWD" to "دك kd دينار", "BHD" to "دب bd دينار", "QAR" to "رق ﷼ qr ريال", "OMR" to "رع ﷼ ro ريال",
    "JOD" to "دأ jd دينار", "IQD" to "دع دينار", "LBP" to "لل ll", "MAD" to "دم dh dhs درهم", "TND" to "دت", "DZD" to "دج", "LYD" to "دل", "SDG" to "جس", "YER" to "ري ﷼",
    "RUB" to "руб р", "UAH" to "грн", "PLN" to "zl", "CHF" to "sfr fr", "ILS" to "nis שח", "ZAR" to "r", "GEL" to "ლ",
)

private fun kunciLambang(t: String) = t.lowercase().filterNot { it == '.' || it == '\u200B' || it.isWhitespace() }

private val lambang = HashMap<String, Set<String>>()

/** Semua cara menulis mata uang [g] di samping angkanya. */
private fun lambangUang(g: Negara): Set<String> = synchronized(lambang) {
    lambang.getOrPut(g.kode) { (listOf(g.simbol, g.mataUang.kode) + SEBUTAN_UANG[g.mataUang.kode].orEmpty().split(' ')).map(::kunciLambang).filter { it.isNotEmpty() }.toSet() }
}

private val SPANYOL_PORTUGIS = "ES MX AR CO CL PE EC BO PY UY VE CR PA GT HN NI SV DO CU PR GQ BR PT AO MZ CV ST GW TL".split(' ').toSet()

/** Singkatan ribu dan juta yang dipakai di negaranya, menurut CLDR decimalFormats [S]; "rb", "jt", "tr", dan "k" kebiasaan sehari-hari [D]. */
private fun kaliUang(g: Negara): Map<String, Long> = HashMap<String, Long>().apply {
    put("k", 1_000)
    // Di Indonesia "m" bisa berarti miliar, jadi tidak ditebak.
    if (g.kode != "ID") put("m", 1_000_000)
    when (g.kode) {
        "ID", "MY", "BN" -> putAll(mapOf("rb" to 1_000L, "ribu" to 1_000L, "jt" to 1_000_000L, "juta" to 1_000_000L))
        "VN" -> putAll(mapOf("n" to 1_000L, "nghìn" to 1_000L, "ngàn" to 1_000L, "tr" to 1_000_000L, "triệu" to 1_000_000L))
        "TR" -> putAll(mapOf("bin" to 1_000L, "b" to 1_000L, "mn" to 1_000_000L, "milyon" to 1_000_000L))
        "TH" -> putAll(mapOf("พัน" to 1_000L, "ล้าน" to 1_000_000L))
        in SPANYOL_PORTUGIS -> putAll(mapOf("mil" to 1_000L, "mi" to 1_000_000L))
    }
    if (g.jam12 || g.mataUang.kode in SEBUTAN_UANG) putAll(mapOf("ألف" to 1_000L, "مليون" to 1_000_000L))
}

private val POLA_UANG_DIKETIK = Regex("([^\\d.,][^\\d]*)?([\\d.,]*\\d[.,]?)([^\\d]*)")
private val POLA_KELOMPOK = Regex("\\d{1,3}(?:([.,])\\d{3})(?:\\1\\d{3})*")
private val POLA_KELOMPOK_INDIA = Regex("\\d{1,2}(?:,\\d{2})*,\\d{3}")

/** Angka dengan tanda baca apa pun menjadi titik desimal: dipakai semua pembaca, supaya "٫" dan "’" tidak hilang diam-diam. */
internal fun tandaBiasa(teks: String, g: Negara): String =
    angkaLatin(teks).filterNot { it.isWhitespace() || it == '\'' || it == '’' || it == 'ʼ' || it == '٬' }.replace('٫', g.tandaDesimal)

/**
 * Nilai angka uang tanpa lambangnya, dalam satuan biasa (dolar, bukan sen). [singkat]: diikuti "rb" atau "k", jadi tiga angka di
 * belakang koma tetap pecahan. Null bila tidak pasti: "$4.505" tidak ditebak menjadi 4,51 atau 4.505.
 */
internal fun nilaiUang(t: String, g: Negara, singkat: Boolean = false): BigDecimal? {
    val desimal = g.mataUang.desimal
    val akhir = t.indexOfLast { it == '.' || it == ',' }
    if (akhir < 0) return t.toBigDecimalOrNull()
    val tanda = t[akhir]
    val depan = t.substring(0, akhir)
    val belakang = t.substring(akhir + 1)
    fun utuh(s: String): String? = when {
        s.all { it.isDigit() } -> s.ifEmpty { "0" }
        POLA_KELOMPOK.matches(s) || g.india && POLA_KELOMPOK_INDIA.matches(s) -> s.filter { it.isDigit() }
        else -> null
    }
    if (belakang.isEmpty()) return utuh(depan)?.toBigDecimalOrNull()
    val bedaTanda = depan.any { (it == '.' || it == ',') && it != tanda }
    if (!bedaTanda && depan.any { it == tanda }) return utuh(t)?.toBigDecimalOrNull()
    val mirip = !bedaTanda && belakang.length == 3 && depan.length in 1..3 && depan[0] != '0'
    if (mirip && (tanda == g.ribuan || !singkat && (tanda != g.tandaDesimal || desimal == 0))) return (depan + belakang).toBigDecimalOrNull()
    // Uang tanpa sen kadang tetap ditulis ",00".
    if (!singkat && belakang.length > maxOf(desimal, 2)) return null
    return utuh(depan)?.let { "$it.$belakang".toBigDecimalOrNull() }
}

/**
 * Uang yang diketik atau ditempel, menurut kebiasaan negaranya, menjadi satuan terkecil: "Rp390.000", "390rb", "$12.50", "12,50 €",
 * "₹1,25,000". Kosong, 0, minus, mata uang lain, atau yang tidak pasti menghasilkan null, tidak pernah diam-diam menjadi angka lain.
 */
fun bacaUang(teks: String, g: Negara = negara): Long? {
    val t = tandaBiasa(teks, g)
    val m = POLA_UANG_DIKETIK.matchEntire(t) ?: return null
    val sah = lambangUang(g)
    var isi = m.groupValues[2]
    val awal = m.groupValues[1]
    if (awal.isNotEmpty()) {
        if (kunciLambang(awal) !in sah) return null
        if (awal.endsWith('.') && awal.none { it.isLetter() }) isi = ".$isi"
    }
    // "12.000,-" dan "500/-".
    val akhir = m.groupValues[3].let { if (it.trimStart('/', '.', ',') in listOf("-", "–", "—")) "" else kunciLambang(it) }
    var kali = 1L
    if (akhir.isNotEmpty() && akhir !in sah) kali = kaliUang(g).entries.firstOrNull { (k, _) -> akhir.startsWith(k) && akhir.removePrefix(k).let { it.isEmpty() || it in sah } }?.value ?: return null
    val pecah = g.mataUang.pecah
    val nilai = (nilaiUang(isi, g, kali > 1) ?: return null).multiply(BigDecimal.valueOf(kali * pecah)).stripTrailingZeros()
    if (nilai.scale() > 0) return null
    return nilai.toBigInteger().takeIf { it.signum() > 0 && it < (1_000_000_000_000L * pecah).toBigInteger() }?.toLong()
}

/** Angka contoh yang aslinya rupiah, disetarakan dengan daya beli mata uang [u] lalu dirapikan [D]. Rupiah tidak berubah. */
fun setara(rp: Long, u: MataUang = negara.mataUang): Long {
    if (u.kode == "IDR") return rp
    val nilai = rp.toDouble() * u.batas / 25_000
    var langkah = 1L
    while (nilai / langkah >= 100) langkah *= 10
    langkah = maxOf(langkah, u.langkah)
    return maxOf(langkah, Math.round(nilai / langkah) * langkah)
}

private val mataUangDikenal: Set<String> by lazy { Negara.semua.values.map { it.mataUang.kode.lowercase() }.toSet() }

/** Angka di file tanpa lambang uangnya: "Rp 18.750", "RM12.50", "18,00 €". Tulisan lain dibiarkan, supaya "Latte 2" bukan angka. */
internal fun tanpaLambang(teks: String, g: Negara = negara): String {
    val m = POLA_BERLAMBANG.matchEntire(teks.trim()) ?: return teks
    fun buang(t: String) = kunciLambang(t).let { k -> k.isEmpty() || k == "rp" || k in lambangUang(g) || k in mataUangDikenal || k.any { it.category == CharCategory.CURRENCY_SYMBOL } && k.length <= 4 }
    val (kurung, minus, awal, minusDalam, isi, akhir) = m.destructured
    if (!buang(awal) || !buang(akhir.trimEnd(')'))) return teks
    val titik = if (awal.trimEnd().endsWith('.') && awal.none { it.isLetter() }) "." else ""
    return kurung + minus + minusDalam + titik + isi + if (akhir.endsWith(')')) ")" else ""
}

private val POLA_BERLAMBANG = Regex("(\\()?([-−])?\\s*([^\\d.,()−-][^\\d()−-]*)?([-−])?\\s*([\\d.,][\\d.,\\s'’]*?(?:[,.][-–])?)\\s*([^\\d.,]*)")

/**
 * Lambang uang untuk dicari di dalam sebuah kalimat, sebagai pola. Yang hanya satu huruf ("R", "K") harus ditulis besar, dan hanya
 * berlaku di depan angka, supaya "L" di belakang angka tetap ukuran gelas.
 */
internal fun polaLambang(g: Negara, depan: Boolean): String {
    val kata = lambangUang(g).filter { k -> k.any { it.isLetter() } && (k.length > 1 || depan || k[0].code > 0x7F) }.sortedByDescending { it.length }
        .map { k -> if (k.length == 1 && k[0].code < 0x7F) "(?-i:${k.uppercase()})" else k.map { if (it.isLetterOrDigit()) "$it" else "\\$it" }.joinToString("\\.?") }
    return (kata + if (depan) "\\p{L}{0,3}\\p{Sc}" else "\\p{Sc}").joinToString("|")
}

/** Singkatan ribu dan juta yang cukup jelas di dalam kalimat; satu huruf selain "k" terlalu mirip ukuran. */
internal fun polaKali(g: Negara): String = kaliUang(g).keys.filter { it == "k" || it.length > 1 }.sortedByDescending { it.length }.joinToString("|")

internal fun kaliUang(kata: String, g: Negara): Long = kaliUang(g)[kata.lowercase()] ?: 1

private val polaUang = HashMap<String, Regex>()

/** Uang di sebuah baris foto: berlambang, berpemisah ribuan, atau bersen lengkap. */
internal fun polaUang(g: Negara): Regex = synchronized(polaUang) {
    polaUang.getOrPut(g.kode) {
        val depan = "(?<![a-z])(?:${polaLambang(g, true)})\\.?\\s*"
        val belakang = "\\s*(?:${polaLambang(g, false)})(?![\\p{L}\\d]|\\s*\\d)"
        val d = "\\${g.tandaDesimal}"
        val spasi = g.ribuan != '.' && g.ribuan != ','
        val r = if (spasi) "['’ ]" else "\\${g.ribuan}"
        listOfNotNull(
            "(?:$depan)?(?<![\\d.,])\\d{1,3}(?:$r\\d{3})+(?!\\d)(?:$d\\d{1,3}(?!\\d))?(?:,-)?" + if (spasi) belakang else "(?:$belakang)?",
            "$depan\\d[\\d.,]*",
            if (g.mataUang.desimal > 0) "(?<![\\d.,])\\d+$d\\d{${g.mataUang.desimal}}(?!\\d)(?:$belakang)?" else null,
            "(?<![\\d.,])\\d[\\d.,]*$belakang",
        ).joinToString("|").toRegex(RegexOption.IGNORE_CASE)
    }
}
