package app.kloply.mesin

import kotlin.math.roundToLong

/** Uji takar cepat memakai 3 porsi; yang lengkap 6 porsi, jumlah sampel paling sedikit menurut USDA [S] (01_mekanisme.md §8). */
const val SAMPEL_CEPAT = 3
const val SAMPEL_LENGKAP = 6

/** Rata-rata hasil timbang, satu angka di belakang koma: lebih teliti dari itu tidak terbaca di timbangan dapur [D]. */
fun rataTakar(isi: List<Double>): Double? = isi.takeIf { it.isNotEmpty() }?.average()?.let { (it * 10).roundToLong() / 10.0 }

/** Urutan hasil timbang yang jauh dari lainnya: lebih dari dua kali, atau kurang dari setengah, nilai tengahnya [D]. Biasanya salah ketik. */
fun sampelJauh(isi: List<Double>): Int? {
    if (isi.size < SAMPEL_CEPAT) return null
    val tengah = isi.sorted()[isi.size / 2]
    return isi.indexOfFirst { it > tengah * 2 || it < tengah / 2 }.takeIf { it >= 0 }
}
