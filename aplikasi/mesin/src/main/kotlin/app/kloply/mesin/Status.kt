package app.kloply.mesin

import kotlin.math.roundToLong

enum class Status { AMAN, SEDANG, BESAR }

/**
 * Aturan warna status (01_mekanisme.md §3). Semua angka di sini keputusan Kloply [D], bukan standar industri.
 *
 * [kaliJauh] mengisi arti "jauh di atas normal" yang belum punya angka di dokumen:
 * perlu disetujui pemilik.
 */
data class AturanStatus(
    val periodeKalibrasi: Int = 4,
    val batasAwal: Double = 0.10,
    val batasRp: Long = negara.mataUang.batas,
    val kaliJauh: Double = 2.0,
)

data class HasilStatus(
    val status: Status,
    /** Normal usaha itu sendiri, atau batas awal selama masa kalibrasi. */
    val normal: Double,
    val masihKalibrasi: Boolean,
)

/** [riwayat]: rasio selisih periode-periode sebelumnya untuk bahan yang sama. */
fun nilaiStatus(
    hasil: HasilSelisih,
    riwayat: List<Double>,
    aturan: AturanStatus = AturanStatus(),
): HasilStatus {
    val kalibrasi = riwayat.size < aturan.periodeKalibrasi
    val normal = if (kalibrasi) aturan.batasAwal else max0(median(riwayat))
    val rasio = hasil.rasio ?: return HasilStatus(Status.AMAN, normal, kalibrasi)
    val status = when {
        rasio <= normal -> Status.AMAN
        // Selama kalibrasi tidak pernah merah.
        kalibrasi -> Status.SEDANG
        rasio >= normal * aturan.kaliJauh && (hasil.belumJelasRp ?: 0) >= aturan.batasRp -> Status.BESAR
        else -> Status.SEDANG
    }
    return HasilStatus(status, normal, kalibrasi)
}

fun median(nilai: List<Double>): Double {
    require(nilai.isNotEmpty()) { "Median butuh minimal satu nilai" }
    val urut = nilai.sorted()
    val tengah = urut.size / 2
    return if (urut.size % 2 == 1) urut[tengah] else (urut[tengah - 1] + urut[tengah]) / 2
}

private fun max0(x: Double) = if (x > 0) x else 0.0

private const val LONJAKAN_KALI = 2.0
private const val LONJAKAN_LAPORAN = 2

/** Bahan terbuang yang dicatat di satu laporan: nilainya dan berapa hari laporannya. */
data class TerbuangTercatat(val rp: Long, val hari: Long)

/**
 * Terbuang yang tercatat jauh di atas biasanya (01_mekanisme.md §3): minimal dua kali rata-rata, dengan beda minimal [batasRp].
 * Rata-ratanya per hari, karena lama laporan tidak selalu sama. Hasilnya nilai yang biasa untuk lama yang sama;
 * null bila wajar atau laporan sebelumnya belum cukup. Kelipatan dan banyaknya laporan keputusan Kloply [D].
 */
fun lonjakanTerbuang(kini: TerbuangTercatat, sebelumnya: List<TerbuangTercatat>, batasRp: Long): Long? {
    if (sebelumnya.size < LONJAKAN_LAPORAN) return null
    val biasa = sebelumnya.sumOf { it.rp }.toDouble() / sebelumnya.sumOf { it.hari } * kini.hari
    return biasa.roundToLong().takeIf { kini.rp >= biasa * LONJAKAN_KALI && kini.rp - biasa >= batasRp }
}
