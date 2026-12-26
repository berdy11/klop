package app.kloply.mesin

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.floor
import kotlin.math.roundToInt

private val polaRibuan = HashMap<String, Regex>()

/** Angka yang sudah berpemisah ribuan di negara itu. Negara yang memakai spasi tidak punya pola: spasinya dibuang lebih dulu. */
private fun polaRibuan(g: Negara): Regex? = if (g.ribuan != '.' && g.ribuan != ',') null else synchronized(polaRibuan) {
    polaRibuan.getOrPut("${g.ribuan}${g.tandaDesimal}${g.india}") {
        val (r, d) = "\\${g.ribuan}" to "\\${g.tandaDesimal}"
        Regex("[1-9]\\d{0,2}($r\\d{3})+($d\\d+)?" + if (g.india) "|[1-9]\\d?($r\\d{2})*$r\\d{3}($d\\d+)?" else "")
    }
}
private val POLA_ANGKA = Regex("\\d+([.,]\\d*)?|[.,]\\d+")

/**
 * Membaca jumlah yang diketik: koma dan titik sama-sama diterima (aturan pemilik butir 72).
 * "1.500" dibaca seribu lima ratus; "1.5" dan "1,5" dibaca satu setengah.
 * Pemisahnya mengikuti negara usaha: di Amerika "1,500" seribu lima ratus, dan "1.500" satu setengah.
 * Kosong atau bukan angka menghasilkan null, tidak pernah diam-diam menjadi angka lain.
 */
fun bacaAngka(teks: String, g: Negara = negara): Double? {
    val t = tandaBiasa(teks, g)
    val baku = when {
        polaRibuan(g)?.matches(t) == true -> t.filterNot { it == g.ribuan }.replace(',', '.')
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
