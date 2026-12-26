package app.kloply.mesin

import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val POLA_SINGKAT = Regex("([\\d.,]+)(rb|ribu|k|jt|juta)", RegexOption.IGNORE_CASE)
private val POLA_SINGKAT_EN = Regex("([\\d.,]+)(k|m|rb|jt)", RegexOption.IGNORE_CASE)

/** "Rp390.000", "390000", "390rb", dan "1,2jt" sama-sama dibaca; dalam bahasa Inggris juga "1.2m". Kosong, 0, atau bukan angka menghasilkan null. */
fun bacaRupiah(teks: String): Long? {
    val t = angkaLatin(teks).trim().replace(Regex("^[Rr][Pp]\\.?"), "").filterNot { it.isWhitespace() || it == '\u00A0' }.removeSuffix(",-")
    val inggris = bahasa == Bahasa.EN
    val singkat = (if (inggris) POLA_SINGKAT_EN else POLA_SINGKAT).matchEntire(t)
    val nilai = if (singkat != null) {
        val kali = if (singkat.groupValues[2].lowercase().first() in "jm") 1_000_000 else 1_000
        (if (inggris) bacaAngka(singkat.groupValues[1]) else singkat.groupValues[1].replace(',', '.').toDoubleOrNull())?.times(kali)
    } else {
        bacaAngka(t)
    }
    return nilai?.takeIf { it >= 1 && it < 1e12 }?.roundToLong()
}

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
        // Belum ada pembanding: total di bawah Rp500 hampir pasti kurang tiga nol (butir 87) [D].
        return if (total < 500) NilaiHarga.Jauh(total * 1000) else NilaiHarga.Wajar
    }
    val per = total / jumlah
    if (per >= hargaTerakhir * 3 || per <= hargaTerakhir / 3) {
        val wajar = hargaTerakhir * jumlah
        val usul = listOf(0.001, 0.01, 0.1, 10.0, 100.0, 1000.0).map { total * it }.firstOrNull { it / wajar in 0.6..1.6 }
        return NilaiHarga.Jauh(usul?.roundToLong())
    }
    return if (per > hargaTerakhir * 1.1) NilaiHarga.Naik(((per / hargaTerakhir - 1) * 100).roundToInt()) else NilaiHarga.Wajar
}
