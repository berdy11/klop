package app.kloply.mesin

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

private val HARI_ID = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
private val HARI_EN = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
private val BULAN_ID = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
private val BULAN_EN = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

private val inggris get() = bahasa == Bahasa.EN

private fun Int.dua() = toString().padStart(2, '0')

private fun bulan(t: LocalDate) = (if (inggris) BULAN_EN else BULAN_ID)[t.monthValue - 1]

/** "18 Des", atau "Dec 18" */
fun tanggal(t: LocalDate): String = if (inggris) "${bulan(t)}\u00A0${t.dayOfMonth}" else "${t.dayOfMonth}\u00A0${bulan(t)}"

/** "Jumat" */
fun namaHari(t: LocalDate): String = (if (inggris) HARI_EN else HARI_ID)[t.dayOfWeek.value - 1]

/** "Jumat, 25 Des" */
fun hariTanggal(t: LocalDate): String = "${namaHari(t)}, ${tanggal(t)}"

/** "Jum 18 Des" */
fun hariTanggalPendek(t: LocalDate): String = "${namaHari(t).take(3)} ${tanggal(t)}"

/** WIB, WITA, WIT untuk Indonesia; negara lain memakai singkatan dari sistem (aturan pemilik butir 63). */
fun namaZona(zona: ZoneId): String = when (zona.id) {
    "Asia/Jakarta", "Asia/Pontianak" -> "WIB"
    "Asia/Makassar", "Asia/Ujung_Pandang" -> "WITA"
    "Asia/Jayapura" -> "WIT"
    else -> zona.getDisplayName(TextStyle.SHORT, Locale.ROOT)
}

/** "21.30", atau "9:30 PM" */
private fun pukul(t: LocalTime): String =
    if (inggris) "${(t.hour + 11) % 12 + 1}:${t.minute.dua()}\u00A0${if (t.hour < 12) "AM" else "PM"}" else "${t.hour.dua()}.${t.minute.dua()}"

/** "21.30 WITA" */
fun jam(t: LocalTime, zona: ZoneId): String = "${pukul(t)}\u00A0${namaZona(zona)}"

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

/** Penjualan bisa untuk satu hari atau total beberapa hari; kedua ujungnya ikut dihitung. */
data class Rentang(val dari: LocalDate, val sampai: LocalDate = dari) {
    init { require(dari <= sampai) { "Rentang terbalik" } }

    /** Tanggal yang sama tidak boleh dihitung dua kali. */
    fun bentrok(lain: Rentang) = dari <= lain.sampai && lain.dari <= sampai

    /** Banyaknya hari, kedua ujungnya ikut. */
    val lama: Long get() = ChronoUnit.DAYS.between(dari, sampai) + 1

    val hari: List<LocalDate> get() = List(lama.toInt()) { dari.plusDays(it.toLong()) }

    /** Banyaknya hari yang ada di keduanya. */
    fun irisan(lain: Rentang): Long = if (bentrok(lain)) Rentang(maxOf(dari, lain.dari), minOf(sampai, lain.sampai)).lama else 0
}

/** "Kam 24 Des", "18–24 Des", atau "29 Nov–5 Des"; dalam bahasa Inggris "Dec 18–24" */
fun tanggalRentang(r: Rentang): String = when {
    r.dari == r.sampai -> hariTanggalPendek(r.dari)
    r.dari.year == r.sampai.year && r.dari.month == r.sampai.month ->
        if (inggris) "${tanggal(r.dari)}–${r.sampai.dayOfMonth}" else "${r.dari.dayOfMonth}–${tanggal(r.sampai)}"
    else -> "${tanggal(r.dari)}–${tanggal(r.sampai)}"
}

/**
 * Tanggal penjualan yang paling mungkin dimaksud: sebelum jam 04.00 masih kemarin, karena kafe yang tutup
 * tengah malam merekap setelah lewat jam 12 [D].
 */
fun tanggalJual(t: ZonedDateTime): LocalDate = if (t.hour < 4) t.toLocalDate().minusDays(1) else t.toLocalDate()

/**
 * Hari penjualan terakhir yang sudah tercakup saat stok dihitung (cut-off, 01_mekanisme.md §2). Dari jam 15.00
 * dianggap dihitung setelah tutup; sebelumnya dianggap dihitung sebelum buka [D]. Pengguna tetap bisa menggantinya.
 */
fun tanggalHitung(t: ZonedDateTime): LocalDate = if (t.hour >= MULAI_TUTUP) t.toLocalDate() else t.toLocalDate().minusDays(1)

private const val MULAI_TUTUP = 15

/** Hitungan seminggu setelah yang mencakup penjualan sampai [sampai], di jam yang sama setiap kali (01_mekanisme.md §7). */
fun jadwalBerikut(sampai: LocalDate, jam: LocalTime): LocalDateTime =
    sampai.plusWeeks(1).plusDays(if (jam.hour >= MULAI_TUTUP) 0 else 1).atTime(jam)

/** Hari ini bila jamnya belum lewat, selain itu besok. */
fun jadwalPertama(kini: ZonedDateTime, jam: LocalTime): ZonedDateTime =
    kini.toLocalDate().plusDays(if (kini.toLocalTime() < jam) 0 else 1).atTime(jam).atZone(kini.zone)

private val BULAN_PANJANG_ID = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember",
)
private val BULAN_PANJANG_EN = listOf(
    "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December",
)
private val BULAN_PANJANG get() = if (inggris) BULAN_PANJANG_EN else BULAN_PANJANG_ID

/** "Desember 2026" */
fun bulanTahun(b: YearMonth): String = "${BULAN_PANJANG[b.monthValue - 1]} ${b.year}"

/** "24 Desember", untuk pembaca layar. */
fun tanggalPanjang(t: LocalDate): String =
    if (inggris) "${BULAN_PANJANG[t.monthValue - 1]} ${t.dayOfMonth}" else "${t.dayOfMonth} ${BULAN_PANJANG[t.monthValue - 1]}"

/** "Sen" sampai "Min", kepala kolom kalender. */
val HARI_PENDEK: List<String> get() = (if (inggris) HARI_EN else HARI_ID).map { it.take(3) }

/**
 * Rentang yang berisi [n] hari penjualan terakhir. Hari libur tidak dihitung, jadi rentangnya bisa lebih panjang dari [n] hari.
 * [hari] berurutan dari yang terlama. Null bila belum ada penjualan.
 */
fun rentangHari(hari: List<LocalDate>, n: Int): Rentang? = hari.takeLast(n).takeIf { it.isNotEmpty() }?.let { Rentang(it.first(), it.last()) }
