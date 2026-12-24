package app.kloply.mesin

import kotlin.math.abs

/** Kemungkinan sebab selisih satu bahan (01_mekanisme.md §8). Selalu tentang bahan dan catatan, tidak pernah tentang orang. */
enum class Sebab {
    // Terpakai lebih banyak dari seharusnya.
    BELANJA_DOBEL, PENJUALAN_KOSONG, RESEP_CONTOH, TAKARAN, LONJAKAN, TERBUANG_BELUM_DICATAT, PENJUALAN_TIDAK_TERCATAT,

    // Terpakai lebih sedikit dari seharusnya.
    BELANJA_BELUM_DICATAT, SALAH_HITUNG, PORSI_KECIL,
}

/** [mungkin]: ada petunjuknya di data, ditulis "Mungkin". Kalau tidak, "Cek dulu". */
data class KemungkinanSebab(val sebab: Sebab, val mungkin: Boolean)

/** Hal yang terlihat di catatan pengguna. */
data class PetunjukData(
    val adaHariKosong: Boolean = false,
    val resepContoh: Boolean = false,
    /** Dua belanja yang sama persis dalam waktu berdekatan. */
    val belanjaKembar: Boolean = false,
)

/**
 * Paling banyak tiga, yang punya petunjuk di data lebih dulu. Kosong bila selisihnya masih dalam batas biasanya.
 * Urutan dan batasnya keputusan Kloply [D]. Belanja yang dicatat dua kali menambah jumlah terpakai, jadi
 * sebab itu ada di selisih lebih.
 */
fun kemungkinanSebab(p: PeriodeBahan, hasil: HasilSelisih, riwayat: List<Double>, data: PetunjukData): List<KemungkinanSebab> {
    val aturan = AturanStatus()
    val rasio = hasil.rasio
    val normal = nilaiStatus(hasil, riwayat, aturan).normal
    if (hasil.belumJelas == 0.0 || rasio != null && abs(rasio) <= normal) return emptyList()
    val sebab = ArrayList<KemungkinanSebab>()
    fun tambah(s: Sebab, mungkin: Boolean = false) { sebab += KemungkinanSebab(s, mungkin) }

    if (hasil.belumJelas < 0) {
        if (data.resepContoh) tambah(Sebab.RESEP_CONTOH, true)
        tambah(Sebab.BELANJA_BELUM_DICATAT)
        tambah(Sebab.SALAH_HITUNG)
        tambah(Sebab.PORSI_KECIL)
        return sebab.take(3)
    }

    if (data.belanjaKembar) tambah(Sebab.BELANJA_DOBEL, true)
    if (data.adaHariKosong) tambah(Sebab.PENJUALAN_KOSONG, true)
    if (data.resepContoh) tambah(Sebab.RESEP_CONTOH, true)
    val polaTerbaca = rasio != null && riwayat.size >= 2
    val melonjak = polaTerbaca && rasio!! >= maxOf(median(riwayat), 0.0) * aturan.kaliJauh
    when {
        melonjak -> tambah(Sebab.LONJAKAN)
        polaTerbaca && riwayat.takeLast(2).all { it > 0 } -> tambah(Sebab.TAKARAN, true)
    }
    if (p.terbuang == 0.0) tambah(Sebab.TERBUANG_BELUM_DICATAT)
    if (!melonjak && !data.resepContoh && sebab.none { it.sebab == Sebab.TAKARAN }) tambah(Sebab.TAKARAN)
    tambah(Sebab.PENJUALAN_TIDAK_TERCATAT)
    return sebab.take(3)
}
