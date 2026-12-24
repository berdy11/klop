package app.kloply.mesin

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.util.Locale

private val HARI = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
private val BULAN = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

private fun Int.dua() = toString().padStart(2, '0')

/** "18 Des" */
fun tanggal(t: LocalDate): String = "${t.dayOfMonth}\u00A0${BULAN[t.monthValue - 1]}"

/** "Jumat, 25 Des" */
fun hariTanggal(t: LocalDate): String = "${HARI[t.dayOfWeek.value - 1]}, ${tanggal(t)}"

/** "Jum 18 Des" */
fun hariTanggalPendek(t: LocalDate): String = "${HARI[t.dayOfWeek.value - 1].take(3)} ${tanggal(t)}"

/** WIB, WITA, WIT untuk Indonesia; negara lain memakai singkatan dari sistem (aturan pemilik butir 63). */
fun namaZona(zona: ZoneId): String = when (zona.id) {
    "Asia/Jakarta", "Asia/Pontianak" -> "WIB"
    "Asia/Makassar", "Asia/Ujung_Pandang" -> "WITA"
    "Asia/Jayapura" -> "WIT"
    else -> zona.getDisplayName(TextStyle.SHORT, Locale.ROOT)
}

/** "21.30 WITA" */
fun jam(t: LocalTime, zona: ZoneId): String = "${t.hour.dua()}.${t.minute.dua()}\u00A0${namaZona(zona)}"

/** "Jum 18 Des, 22.48 WITA" */
fun waktu(t: ZonedDateTime): String = "${hariTanggalPendek(t.toLocalDate())}, ${jam(t.toLocalTime(), t.zone)}"

enum class BagianHari { PAGI, SIANG, SORE, MALAM }

/** Batas jam mengikuti kebiasaan umum, bukan batas baku (aturan pemilik butir 76). */
fun bagianHari(t: LocalTime): BagianHari {
    val menit = t.hour * 60 + t.minute
    return when {
        menit < 4 * 60 || menit >= 18 * 60 + 30 -> BagianHari.MALAM
        menit < 10 * 60 -> BagianHari.PAGI
        menit < 14 * 60 -> BagianHari.SIANG
        else -> BagianHari.SORE
    }
}
