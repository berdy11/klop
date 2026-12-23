package app.kloply

import androidx.annotation.DrawableRes
import app.kloply.mesin.Belanja
import app.kloply.mesin.HasilSelisih
import app.kloply.mesin.PeriodeBahan
import app.kloply.mesin.Status
import app.kloply.mesin.hitungSelisih
import app.kloply.mesin.nilaiStatus

data class BarisBahan(
    val nama: String,
    @param:DrawableRes val ikon: Int,
    val satuan: String,
    val periode: PeriodeBahan,
    val riwayat: List<Double>,
    val petunjuk: String? = null,
) {
    val hasil: HasilSelisih = hitungSelisih(periode)
    val status: Status = nilaiStatus(hasil, riwayat).status
}

data class Laporan(
    val usaha: String,
    val rentang: String,
    val bahan: List<BarisBahan>,
    /** Bahan hilang minggu-minggu sebelumnya, dari yang terlama. */
    val mingguLalu: List<Pair<String, Long>>,
    /** Porsi biaya bahan yang ikut dihitung, 0 sampai 1. */
    val cakupan: Double,
) {
    val sudahJelasRp = bahan.sumOf { it.hasil.sudahJelasRp ?: 0 }
    val belumJelasRp = bahan.sumOf { it.hasil.belumJelasRp ?: 0 }
    val hilangRp = sudahJelasRp + belumJelasRp
    private val urut = bahan.sortedByDescending { it.hasil.hilangRp ?: 0 }
    val terbesar = urut.filter { (it.hasil.hilangRp ?: 0) > 0 }.take(3)
    val lainnya = urut.drop(terbesar.size)
}

/**
 * Data contoh, dipakai sampai penyimpanan data selesai. Layar selalu menuliskan "data contoh".
 * Angkanya mengikuti prototipe; semua rupiah dan status dihitung oleh :mesin.
 */
object Contoh {
    private val normal = listOf(0.02, 0.03, 0.025, 0.02)

    val laporan = Laporan(
        usaha = "Kedai Teduh",
        rentang = "12–18 Des",
        cakupan = 0.82,
        mingguLalu = listOf(
            "9 Nov" to 520_000L, "16 Nov" to 610_000L, "23 Nov" to 455_000L,
            "30 Nov" to 540_000L, "7 Des" to 488_000L,
        ),
        bahan = listOf(
            BarisBahan(
                "Susu UHT full cream", R.drawable.ic_tetes, "liter",
                PeriodeBahan(18.0, 18_500.0, listOf(Belanja(96.0, 1_776_000)), stokAkhir = 7.5, seharusnya = 96.0, terbuang = 2.0),
                normal, "Mungkin takaran lebih dari resep, atau ada yang basi belum dicatat.",
            ),
            BarisBahan(
                "Gula aren cair", R.drawable.ic_botol, "liter",
                PeriodeBahan(4.0, 58_000.0, listOf(Belanja(12.0, 696_000)), stokAkhir = 7.0, seharusnya = 7.8),
                listOf(0.08, 0.09, 0.10, 0.08), "Coba cek takaran gula di resep dengan Uji takar.",
            ),
            BarisBahan(
                "Espresso blend", R.drawable.ic_biji, "kg",
                PeriodeBahan(2.6, 210_000.0, listOf(Belanja(8.0, 1_680_000)), stokAkhir = 4.0, seharusnya = 6.3),
                listOf(0.03, 0.04, 0.03, 0.04), "Mungkin ada espresso yang dibuang saat kalibrasi gilingan.",
            ),
            BarisBahan(
                "Susu kental manis putih 490\u00A0g", R.drawable.ic_kotak, "kaleng",
                PeriodeBahan(12.0, 12_000.0, listOf(Belanja(24.0, 288_000)), stokAkhir = 9.0, seharusnya = 26.0),
                listOf(0.04, 0.05, 0.04, 0.03),
            ),
            BarisBahan(
                "Bubuk cokelat", R.drawable.ic_kotak, "kg",
                PeriodeBahan(3.0, 95_000.0, stokAkhir = 2.0, seharusnya = 1.0), normal,
            ),
            BarisBahan(
                "Matcha bubuk", R.drawable.ic_kotak, "pak",
                PeriodeBahan(6.0, 85_000.0, stokAkhir = 5.0, seharusnya = 1.0), normal,
            ),
            BarisBahan(
                "Es krim vanila", R.drawable.ic_kotak, "bak",
                PeriodeBahan(3.0, 145_000.0, stokAkhir = 2.0, seharusnya = 1.0), normal,
            ),
        ),
    )
}
