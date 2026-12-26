package app.kloply.mesin

import java.text.Normalizer

import kotlin.math.abs

/** Singkatan dan bahasa Inggris yang lazim di nama menu kasir; nilainya kata yang sama di daftar menu. */
private val KATA_SAMA = mapOf(
    "ice" to "es", "iced" to "es", "dingin" to "es", "hot" to "panas", "coklat" to "cokelat", "choco" to "cokelat", "chocolate" to "cokelat",
    "coffee" to "kopi", "coffe" to "kopi", "kopsu" to "kopi susu", "tea" to "teh", "milk" to "susu", "sugar" to "gula", "chicken" to "ayam",
    "rice" to "nasi", "fried" to "goreng", "nasgor" to "nasi goreng", "migor" to "mie goreng", "mi" to "mie", "noodle" to "mie",
    "bread" to "roti", "egg" to "telur", "orange" to "jeruk", "avocado" to "alpukat", "mango" to "mangga", "strawberry" to "stroberi",
    "vanilla" to "vanila", "caramel" to "karamel", "capuccino" to "cappuccino", "capucino" to "cappuccino", "cappucino" to "cappuccino",
)

/** Huruf besar, tanda baca, dan singkatan tidak membuat nama menjadi berbeda. */
fun kunciKasir(nama: String): String =
    kunciHuruf(nama).map { if (it.isLetterOrDigit() || it.category in TANDA) it else ' ' }.joinToString("").split(' ').filter { it.isNotEmpty() }
        .joinToString(" ") { KATA_SAMA[it] ?: it }

/** Tebakan menu untuk satu nama di laporan. [pasti] hanya bila namanya memang sama; selain itu pengguna yang memutuskan. */
data class Tebakan<T>(val isi: T, val pasti: Boolean, val mirip: Double)

/** Di bawah ini dua nama lebih mungkin menu yang berbeda, misalnya "es teh manis" dan "es teh tawar" [D]. */
private const val CUKUP_MIRIP = 0.62

/** Menu yang paling mungkin dimaksud [nama], atau null bila tidak ada yang cukup mirip. */
fun <T> tebakMenu(nama: String, calon: List<Pair<String, T>>): Tebakan<T>? {
    val kunci = kunciKasir(nama)
    if (kunci.isEmpty()) return null
    calon.firstOrNull { kunciKasir(it.first) == kunci }?.let { return Tebakan(it.second, true, 1.0) }
    val a = kunci.split(' ')
    return calon.map { (n, isi) -> Tebakan(isi, false, mirip(a, kunciKasir(n).split(' '))) }
        .filter { it.mirip >= CUKUP_MIRIP }.maxByOrNull { it.mirip }
}

/** 0 sampai 1. Kata yang panjang lebih menentukan daripada "es" atau "L". */
private fun mirip(a: List<String>, b: List<String>): Double {
    fun searah(x: List<String>, y: List<String>) = x.sumOf { k -> k.length * (y.maxOfOrNull { miripKata(k, it) } ?: 0.0) } / x.sumOf { it.length }.coerceAtLeast(1)
    return (searah(a, b) + searah(b, a)) / 2
}

private fun miripKata(x: String, y: String): Double {
    if (x == y) return 1.0
    val (s, l) = if (x.length <= y.length) x to y else y to x
    if (s.any { it.isDigit() } || l.any { it.isDigit() }) return 0.0
    val beda = if (l.length >= 5 && l.length - s.length <= 2) jarak(s, l) else 99
    return when {
        beda == 1 -> 0.9
        s.length >= 3 && l.startsWith(s) -> 0.85
        beda == 2 && l.length >= 8 -> 0.8
        // "jmb" untuk jumbo, "alpkt" untuk alpukat: huruf pertamanya sama dan urutannya tetap.
        s.length >= 3 && s[0] == l[0] && s.length * 3 >= l.length && terkandung(s, l) -> 0.8
        else -> 0.0
    }
}

private fun terkandung(s: String, l: String): Boolean {
    var i = 0
    l.forEach { if (i < s.length && s[i] == it) i++ }
    return i == s.length
}

/** Banyaknya huruf yang harus diganti, ditambah, atau dibuang. */
private fun jarak(a: String, b: String): Int {
    if (abs(a.length - b.length) > 2) return 99
    var lama = IntArray(b.length + 1) { it }
    for (i in 1..a.length) {
        val baru = IntArray(b.length + 1)
        baru[0] = i
        for (j in 1..b.length) baru[j] = minOf(lama[j] + 1, baru[j - 1] + 1, lama[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1)
        lama = baru
    }
    return lama[b.length]
}

/** Tanda yang menjadi bagian dari hurufnya, misalnya nada Thai: tanpa ini "ไข่" (telur) dan "ไข้" (demam) dianggap nama yang sama. */
private val TANDA = setOf(CharCategory.NON_SPACING_MARK, CharCategory.COMBINING_SPACING_MARK)

/** Huruf kecil untuk mencocokkan nama, apa pun bahasa HP-nya: "İSKENDER" sama dengan "iskender", dan "ế" sama walau ditulis terpisah. */
fun kunciHuruf(teks: String): String = Normalizer.normalize(teks, Normalizer.Form.NFC).lowercase().replace("\u0307", "")
