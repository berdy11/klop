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

/** Dipilih lewat [jam12]; null berarti mengikuti kebiasaan bahasanya. */
@Volatile
var pilihanJam12: Boolean? = null

/** Jam 1 sampai 12, bukan 0 sampai 23. Satu-satunya tempat keputusannya: negara usaha mengisi [pilihanJam12], selain itu menurut bahasa. */
val jam12: Boolean get() = pilihanJam12 ?: tata.jam12

/** Pemisah jam dan menit: titik hanya dalam bahasa Indonesia. */
val pemisahJam: String get() = if (bahasa == Bahasa.ID) "." else ":"

/**
 * Tulisan tanggal dan jam satu bahasa. Nama hari dan bulan, urutan, dan sebutan paginya dari CLDR (cldr-dates-full, ca-gregorian) [S];
 * titik di singkatan Portugis dibuang dan sela rentangnya diseragamkan [D]. Tahunnya selalu Masehi dan angkanya selalu 0–9, juga
 * dalam bahasa Thai dan Arab [D].
 *
 * Pola: h hari, d tanggal, b bulan, t tanggal dan bulannya, y tahun.
 */
private class TataWaktu(
    hari: String,
    hariPendek: String,
    bulan: String,
    bulanPanjang: String,
    hariKolom: String = hariPendek,
    val tanggal: String = "{d} {b}",
    val panjang: String = "{d} {b}",
    val berhari: String = "{h}, {t}",
    val berhariPendek: String = berhari,
    val bertahun: String = "{t} {y}",
    val bulanTahun: String = "{b} {y}",
    val sela: String = "$SPASI_KERAS– ",
    val sebelumJam: String = ", ",
    val dua24: Boolean = true,
    val buntut24: String = "",
    val pagi: String,
    val siang: String,
    val sebutanDulu: Boolean = false,
    val jam12: Boolean = false,
) {
    val hari = hari.split(' ')
    val hariPendek = hariPendek.split('|').let { if (it.size == 7) it else hariPendek.split(' ') }
    val hariKolom = hariKolom.split('|').let { if (it.size == 7) it else hariKolom.split(' ') }
    val bulan = bulan.split('|').let { if (it.size == 12) it else bulan.split(' ') }
    val bulanPanjang = bulanPanjang.split('|').let { if (it.size == 12) it else bulanPanjang.split(' ') }

    init { check(this.hari.size == 7 && this.hariPendek.size == 7 && this.hariKolom.size == 7 && this.bulan.size == 12 && this.bulanPanjang.size == 12) }
}

/** Spasi yang tidak boleh terpotong di ujung baris. */
private const val SPASI_KERAS = "\u00A0"

private val ID = TataWaktu(
    "Senin Selasa Rabu Kamis Jumat Sabtu Minggu", "Sen Sel Rab Kam Jum Sab Min", "Jan Feb Mar Apr Mei Jun Jul Agu Sep Okt Nov Des",
    "Januari Februari Maret April Mei Juni Juli Agustus September Oktober November Desember",
    berhariPendek = "{h} {t}", sela = "–", pagi = "AM", siang = "PM",
)

private val TATA: Map<Bahasa, TataWaktu> = mapOf(
    Bahasa.ID to ID,
    Bahasa.EN to TataWaktu(
        "Monday Tuesday Wednesday Thursday Friday Saturday Sunday", "Mon Tue Wed Thu Fri Sat Sun", "Jan Feb Mar Apr May Jun Jul Aug Sep Oct Nov Dec",
        "January February March April May June July August September October November December",
        tanggal = "{b} {d}", panjang = "{b} {d}", berhariPendek = "{h} {t}", bertahun = "{t}, {y}", sela = "–", pagi = "AM", siang = "PM", jam12 = true,
    ),
    Bahasa.ES to TataWaktu(
        "lunes martes miércoles jueves viernes sábado domingo", "lun mar mié jue vie sáb dom", "ene feb mar abr may jun jul ago sep oct nov dic",
        "enero febrero marzo abril mayo junio julio agosto septiembre octubre noviembre diciembre",
        panjang = "{d} de {b}", berhariPendek = "{h} {t}", bulanTahun = "{b} de {y}", dua24 = false, pagi = "a.m.", siang = "p.m.", jam12 = true,
    ),
    Bahasa.PT to TataWaktu(
        "segunda-feira terça-feira quarta-feira quinta-feira sexta-feira sábado domingo", "seg ter qua qui sex sáb dom",
        "jan fev mar abr mai jun jul ago set out nov dez", "janeiro fevereiro março abril maio junho julho agosto setembro outubro novembro dezembro",
        tanggal = "{d} de {b}", panjang = "{d} de {b}", bertahun = "{t} de {y}", bulanTahun = "{b} de {y}", pagi = "AM", siang = "PM",
    ),
    Bahasa.MS to TataWaktu(
        "Isnin Selasa Rabu Khamis Jumaat Sabtu Ahad", "Isn Sel Rab Kha Jum Sab Ahd", "Jan Feb Mac Apr Mei Jun Jul Ogo Sep Okt Nov Dis",
        "Januari Februari Mac April Mei Jun Julai Ogos September Oktober November Disember", pagi = "PG", siang = "PTG", jam12 = true,
    ),
    Bahasa.VI to TataWaktu(
        "Thứ${SPASI_KERAS}Hai Thứ${SPASI_KERAS}Ba Thứ${SPASI_KERAS}Tư Thứ${SPASI_KERAS}Năm Thứ${SPASI_KERAS}Sáu Thứ${SPASI_KERAS}Bảy Chủ${SPASI_KERAS}Nhật",
        "Thứ 2|Thứ 3|Thứ 4|Thứ 5|Thứ 6|Thứ 7|CN", (1..12).joinToString("|") { "thg $it" }, (1..12).joinToString("|") { "tháng $it" },
        hariKolom = "T2 T3 T4 T5 T6 T7 CN", bertahun = "{t}, {y}", bulanTahun = "{b} năm {y}", dua24 = false, pagi = "SA", siang = "CH",
    ),
    Bahasa.TH to TataWaktu(
        "วันจันทร์ วันอังคาร วันพุธ วันพฤหัสบดี วันศุกร์ วันเสาร์ วันอาทิตย์", "จันทร์ อังคาร พุธ พฤหัส ศุกร์ เสาร์ อาทิตย์",
        "ม.ค. ก.พ. มี.ค. เม.ย. พ.ค. มิ.ย. ก.ค. ส.ค. ก.ย. ต.ค. พ.ย. ธ.ค.",
        "มกราคม กุมภาพันธ์ มีนาคม เมษายน พฤษภาคม มิถุนายน กรกฎาคม สิงหาคม กันยายน ตุลาคม พฤศจิกายน ธันวาคม",
        hariKolom = "จ. อ. พ. พฤ. ศ. ส. อา.", berhari = "{h} {t}", sebelumJam = " ", buntut24 = "${SPASI_KERAS}น.", pagi = "AM", siang = "PM",
    ),
    Bahasa.TR to TataWaktu(
        "Pazartesi Salı Çarşamba Perşembe Cuma Cumartesi Pazar", "Pzt Sal Çar Per Cum Cmt Paz", "Oca Şub Mar Nis May Haz Tem Ağu Eyl Eki Kas Ara",
        "Ocak Şubat Mart Nisan Mayıs Haziran Temmuz Ağustos Eylül Ekim Kasım Aralık",
        berhari = "{t} {h}", sebelumJam = " ", pagi = "ÖÖ", siang = "ÖS", sebutanDulu = true,
    ),
    Bahasa.AR to TataWaktu(
        "الاثنين الثلاثاء الأربعاء الخميس الجمعة السبت الأحد", "الاثنين الثلاثاء الأربعاء الخميس الجمعة السبت الأحد",
        "يناير فبراير مارس أبريل مايو يونيو يوليو أغسطس سبتمبر أكتوبر نوفمبر ديسمبر",
        "يناير فبراير مارس أبريل مايو يونيو يوليو أغسطس سبتمبر أكتوبر نوفمبر ديسمبر",
        hariKolom = "إثنين ثلاثاء أربعاء خميس جمعة سبت أحد", berhari = "{h}، {t}", sebelumJam = "، ", pagi = "ص", siang = "م", jam12 = true,
    ),
)

private val tata: TataWaktu get() = TATA.getValue(bahasa)

private fun String.isi(vararg isian: Pair<Char, Any>) = isian.fold(this) { s, (tanda, nilai) -> s.replace("{$tanda}", nilai.toString()) }

private fun Int.dua() = toString().padStart(2, '0')

/** "18 Des", atau "Dec 18" */
fun tanggal(t: LocalDate): String = tata.let { it.tanggal.isi('d' to t.dayOfMonth, 'b' to it.bulan[t.monthValue - 1]).replace(" ", SPASI_KERAS) }

/** "Jumat" */
fun namaHari(t: LocalDate): String = tata.hari[t.dayOfWeek.value - 1]

/** "Jumat, 25 Des" */
fun hariTanggal(t: LocalDate): String = tata.berhari.isi('h' to namaHari(t), 't' to tanggal(t))

/** "Jum 18 Des" */
fun hariTanggalPendek(t: LocalDate): String =
    tata.let { it.berhariPendek.isi('h' to it.hariPendek[t.dayOfWeek.value - 1].replace(" ", SPASI_KERAS), 't' to tanggal(t)) }

/** "9 Jan 2027", atau "Jan 9, 2027" */
fun tanggalTahun(t: LocalDate): String = tata.bertahun.isi('t' to tanggal(t), 'y' to t.year).replace(" ", SPASI_KERAS)

/** WIB, WITA, WIT untuk Indonesia; negara lain memakai singkatan dari sistem (aturan pemilik butir 63). */
fun namaZona(zona: ZoneId): String = when (zona.id) {
    "Asia/Jakarta", "Asia/Pontianak" -> "WIB"
    "Asia/Makassar", "Asia/Ujung_Pandang" -> "WITA"
    "Asia/Jayapura" -> "WIT"
    else -> zona.getDisplayName(TextStyle.SHORT, Locale.ROOT)
}

/** Sebutan pagi atau siang untuk jam 12: "AM", "PM", "ÖÖ". */
fun sebutanJam(siang: Boolean): String = if (siang) tata.siang else tata.pagi

/** Sebutannya ditulis sebelum jamnya, seperti dalam bahasa Turki. */
val sebutanJamDulu: Boolean get() = tata.sebutanDulu

/** "21.30", atau "9:30 PM" */
private fun pukul(t: LocalTime): String {
    val menit = pemisahJam + t.minute.dua()
    if (!jam12) return (if (tata.dua24) t.hour.dua() else t.hour.toString()) + menit + tata.buntut24
    val jam = "${(t.hour + 11) % 12 + 1}$menit"
    val sebutan = sebutanJam(t.hour >= 12)
    return if (sebutanJamDulu) "$sebutan$SPASI_KERAS$jam" else "$jam$SPASI_KERAS$sebutan"
}

/** "21.30 WITA" */
fun jam(t: LocalTime, zona: ZoneId): String = "${pukul(t)}$SPASI_KERAS${namaZona(zona)}"

/** "Jum 18 Des, 22.48 WITA" */
fun waktu(t: ZonedDateTime): String = "${hariTanggalPendek(t.toLocalDate())}${tata.sebelumJam}${jam(t.toLocalTime(), t.zone)}"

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
