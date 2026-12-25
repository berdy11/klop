package app.kloply.mesin

import kotlin.math.max
import kotlin.math.roundToLong

/** Satu kali belanja bahan: jumlah dalam satuan stok dan total yang dibayar. */
data class Belanja(val jumlah: Double, val totalRp: Long)

/**
 * Data satu bahan dari satu hitung stok ke hitung stok berikutnya (01_mekanisme.md §2).
 * Semua jumlah memakai satuan stok yang sama, misalnya liter.
 */
data class PeriodeBahan(
    val stokAwal: Double,
    /** Harga per satuan untuk stok awal, dalam rupiah. */
    val hargaStokAwal: Double,
    val belanja: List<Belanja> = emptyList(),
    val stokAkhir: Double,
    /** Σ porsi terjual × takaran beli. */
    val seharusnya: Double,
    val transferMasuk: Double = 0.0,
    val transferKeluar: Double = 0.0,
    val retur: Double = 0.0,
    /** Makan karyawan, promo, dan tester: bukan bahan hilang. */
    val dikeluarkan: Double = 0.0,
    /** Basi, tumpah, dan gagal yang dicatat: tetap bahan hilang. */
    val terbuang: Double = 0.0,
    /** Nilai [transferMasuk] menurut harga pengirimnya, ikut di rata-rata harga seperti belanja [D]. Null: harganya tidak diketahui. */
    val transferMasukRp: Double? = null,
) {
    init {
        val jumlah = listOf(
            stokAwal, hargaStokAwal, stokAkhir, seharusnya, transferMasuk,
            transferKeluar, retur, dikeluarkan, terbuang,
        ) + belanja.map { it.jumlah } + listOfNotNull(transferMasukRp)
        require(jumlah.all { it.isFinite() && it >= 0 }) { "Jumlah harus angka 0 atau lebih" }
        require(belanja.all { it.totalRp >= 0 }) { "Total belanja harus 0 atau lebih" }
    }
}

data class HasilSelisih(
    val sebenarnya: Double,
    /** Selisih tak terjelaskan. Negatif berarti terpakai lebih sedikit dari seharusnya. */
    val belumJelas: Double,
    /** Terbuang tercatat + selisih tak terjelaskan bila positif. */
    val hilang: Double,
    /** Rata-rata tertimbang; null bila belum ada stok maupun belanja. */
    val hargaRata: Double?,
    val sudahJelasRp: Long?,
    val belumJelasRp: Long?,
    /** Selisih tak terjelaskan ÷ seharusnya; null bila seharusnya 0. */
    val rasio: Double?,
) {
    /** Selalu sama dengan jumlah dua bagiannya, supaya angka di layar cocok. */
    val hilangRp: Long? =
        if (sudahJelasRp == null || belumJelasRp == null) null else sudahJelasRp + belumJelasRp
}

/** Takaran beli per porsi = takaran bersih ÷ yield. Yield 1.0 untuk bahan tanpa sisa potongan. */
fun takaranBeli(takaranBersih: Double, hasilBersih: Double): Double {
    require(takaranBersih.isFinite() && takaranBersih >= 0) { "Takaran harus 0 atau lebih" }
    require(hasilBersih > 0 && hasilBersih <= 1) { "Hasil bersih harus di atas 0 sampai 1" }
    return takaranBersih / hasilBersih
}

fun hitungSelisih(p: PeriodeBahan): HasilSelisih {
    val sebenarnya = p.stokAwal + p.belanja.sumOf { it.jumlah } + p.transferMasuk -
        p.transferKeluar - p.retur - p.stokAkhir
    val belumJelas = bersih(sebenarnya - p.seharusnya - p.dikeluarkan - p.terbuang)
    val harga = hargaRata(p)
    return HasilSelisih(
        sebenarnya = bersih(sebenarnya),
        belumJelas = belumJelas,
        hilang = bersih(p.terbuang + max(belumJelas, 0.0)),
        hargaRata = harga,
        sudahJelasRp = harga?.let { (p.terbuang * it).roundToLong() },
        belumJelasRp = harga?.let { (max(belumJelas, 0.0) * it).roundToLong() },
        rasio = if (p.seharusnya > 0) belumJelas / p.seharusnya else null,
    )
}

/** Rata-rata tertimbang per periode: (stok awal + belanja periode itu), ditambah bahan dari cabang lain yang harganya diketahui. */
private fun hargaRata(p: PeriodeBahan): Double? {
    val masuk = if (p.transferMasukRp == null) 0.0 else p.transferMasuk
    val jumlah = p.stokAwal + p.belanja.sumOf { it.jumlah } + masuk
    if (jumlah <= 0) return null
    return (p.stokAwal * p.hargaStokAwal + p.belanja.sumOf { it.totalRp } + (p.transferMasukRp ?: 0.0)) / jumlah
}

/** Membuang sisa pembulatan biner supaya 0,1 + 0,2 − 0,3 menjadi 0, bukan 0,00000000000000006. */
private fun bersih(x: Double): Double = (x * 1_000_000).roundToLong() / 1_000_000.0
