package app.kloply.mesin

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.floor
import kotlin.math.roundToInt

private val POLA_RIBUAN = Regex("[1-9]\\d{0,2}(\\.\\d{3})+(,\\d+)?")
private val POLA_RIBUAN_EN = Regex("[1-9]\\d{0,2}(,\\d{3})+(\\.\\d+)?")
private val POLA_ANGKA = Regex("\\d+([.,]\\d*)?|[.,]\\d+")

/**
 * Membaca jumlah yang diketik: koma dan titik sama-sama diterima (aturan pemilik butir 72).
 * "1.500" dibaca seribu lima ratus; "1.5" dan "1,5" dibaca satu setengah.
 * Dalam bahasa Inggris pemisahnya bertukar: "1,500" seribu lima ratus, dan "1.500" satu setengah.
 * Kosong atau bukan angka menghasilkan null, tidak pernah diam-diam menjadi angka lain.
 */
fun bacaAngka(teks: String, b: Bahasa = bahasa): Double? {
    val t = angkaLatin(teks).filterNot { it.isWhitespace() }
    val baku = when {
        b == Bahasa.EN && POLA_RIBUAN_EN.matches(t) -> t.replace(",", "")
        b == Bahasa.ID && POLA_RIBUAN.matches(t) -> t.replace(".", "").replace(',', '.')
        POLA_ANGKA.matches(t) -> t.replace(',', '.')
        else -> return null
    }
    return baku.toDoubleOrNull()?.takeIf { it.isFinite() }?.let(::duaDesimal)
}

fun duaDesimal(x: Double): Double =
    BigDecimal.valueOf(x).setScale(2, RoundingMode.HALF_UP).toDouble()

/** 2.25 → "2" dan "¼"; 1.3 → "1,3" dan null, karena bukan seperempatan. */
fun pecahan(x: Double): Pair<String, String?> {
    val utuh = floor(x)
    val sisa = when (((x - utuh) * 100).roundToInt()) {
        25 -> "¼"
        50 -> "½"
        75 -> "¾"
        else -> return angka(x) to null
    }
    return angka(utuh) to sisa
}

/** Perlu ditanya ulang bila lebih dari tiga kali hitungan lalu. Angka tiga: keputusan Kloply [D]. */
fun terlaluBanyak(jumlah: Double, hitunganLalu: Double?, kali: Double = 3.0): Boolean =
    hitunganLalu != null && hitunganLalu > 0 && jumlah > hitunganLalu * kali

/**
 * Di bawah ini hitungannya ditanya ulang: seperempat hitungan lalu [D], supaya stok yang memang menipis menjelang belanja tidak selalu
 * ditanya. Null bila belum pernah dihitung.
 */
fun batasSedikit(hitunganLalu: Double?): Double? = hitunganLalu?.let { it / 4 }

/** Jauh lebih kecil dari biasanya. Nol juga ditanyakan di hitungan pertama, tetapi tidak bila yang lalu memang sudah nol. */
fun terlaluSedikit(jumlah: Double, hitunganLalu: Double?): Boolean = batasSedikit(hitunganLalu)?.let { jumlah < it } ?: (jumlah == 0.0)

fun perluDicek(jumlah: Double, hitunganLalu: Double?): Boolean = terlaluBanyak(jumlah, hitunganLalu) || terlaluSedikit(jumlah, hitunganLalu)
