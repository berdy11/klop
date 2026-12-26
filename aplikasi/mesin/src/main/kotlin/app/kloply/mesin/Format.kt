package app.kloply.mesin

import kotlin.math.abs
import java.math.BigDecimal
import java.math.RoundingMode

private const val SPASI_TETAP = '\u00A0'

/** 194250 → "194.250", atau "194,250" dalam bahasa Inggris. Ditulis sendiri supaya hasilnya sama di semua HP dan versi Android. */
fun ribuan(n: Long, b: Bahasa = bahasa): String {
    val angka = n.toString().removePrefix("-")
    val isi = angka.reversed().chunked(3).joinToString(if (b == Bahasa.EN) "," else ".").reversed()
    return if (n < 0) "−$isi" else isi
}

fun rupiah(n: Long): String = if (n < 0) "−Rp" + ribuan(n).drop(1) else "Rp" + ribuan(n)

/** 106.5 → "106,5"; 96.0 → "96". Paling banyak dua angka di belakang koma. */
fun angka(x: Double, desimal: Int = 2, b: Bahasa = bahasa): String {
    val bulat = BigDecimal.valueOf(x).setScale(desimal, RoundingMode.HALF_UP).stripTrailingZeros()
    val teks = bulat.abs().toPlainString()
    val isi = ribuan(teks.substringBefore('.').toLong(), b) +
        teks.substringAfter('.', "").let { if (it.isEmpty()) "" else if (b == Bahasa.EN) ".$it" else ",$it" }
    return if (bulat.signum() < 0) "−$isi" else isi
}

/** Angka dan satuannya disatukan spasi tak terputus, supaya tidak terpisah baris. */
fun jumlah(x: Double, satuan: String): String = angka(x) + SPASI_TETAP + satuanTampil(satuan, x)

fun persen(rasio: Double, desimal: Int = 1): String = angka(rasio * 100, desimal) + "%"

/** Satuan yang enak dibaca untuk jumlah sebesar [x]: 2.000 ml menjadi liter. Nilai pertama adalah pembaginya. */
fun satuanBaca(x: Double, takar: String): Pair<Double, String> = when {
    abs(x) >= 1000 && takar == "gram" -> 1000.0 to "kg"
    abs(x) >= 1000 && takar == "ml" -> 1000.0 to "liter"
    else -> 1.0 to takar
}

/** 1500 ml → "1,5 liter" */
fun jumlahBaca(x: Double, takar: String): String = satuanBaca(x, takar).let { (bagi, satuan) -> jumlah(x / bagi, satuan) }
