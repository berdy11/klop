package app.kloply.mesin

import kotlin.math.roundToInt
import kotlin.math.roundToLong

/** Hasil membandingkan harga di nota dengan belanja terakhir. */
sealed interface NilaiHarga {
    data object Wajar : NilaiHarga
    /** Naik lebih dari 10% [D]. */
    data class Naik(val persen: Int) : NilaiHarga
    /** Tiga kali lipat atau sepertiga harga lama [D]. [usul]: total yang paling mungkin dimaksud, misalnya kurang tiga nol. */
    data class Jauh(val usul: Long?) : NilaiHarga
}

/** Pengguna tetap boleh menyimpan angkanya; hasil ini hanya untuk bertanya ulang. */
fun nilaiHarga(total: Long, jumlah: Double, hargaTerakhir: Double?): NilaiHarga {
    if (hargaTerakhir == null || hargaTerakhir <= 0 || jumlah <= 0) {
        // Belum ada pembanding: total sekecil ini hampir pasti kurang tiga nol (butir 87) [D].
        return if (total < negara.mataUang.kurangNol) NilaiHarga.Jauh(total * 1000) else NilaiHarga.Wajar
    }
    val per = total / jumlah
    if (per >= hargaTerakhir * 3 || per <= hargaTerakhir / 3) {
        val wajar = hargaTerakhir * jumlah
        val usul = listOf(0.001, 0.01, 0.1, 10.0, 100.0, 1000.0).map { total * it }.firstOrNull { it / wajar in 0.6..1.6 }
        return NilaiHarga.Jauh(usul?.roundToLong())
    }
    return if (per > hargaTerakhir * 1.1) NilaiHarga.Naik(((per / hargaTerakhir - 1) * 100).roundToInt()) else NilaiHarga.Wajar
}
