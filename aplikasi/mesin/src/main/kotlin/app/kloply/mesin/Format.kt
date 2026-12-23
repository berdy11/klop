package app.kloply.mesin

import java.math.BigDecimal
import java.math.RoundingMode

private const val SPASI_TETAP = '\u00A0'

/** 194250 → "194.250". Ditulis sendiri supaya hasilnya sama di semua HP dan versi Android. */
fun ribuan(n: Long): String {
    val angka = n.toString().removePrefix("-")
    val isi = angka.reversed().chunked(3).joinToString(".").reversed()
    return if (n < 0) "−$isi" else isi
}

fun rupiah(n: Long): String = if (n < 0) "−Rp" + ribuan(n).drop(1) else "Rp" + ribuan(n)

/** 106.5 → "106,5"; 96.0 → "96". Paling banyak dua angka di belakang koma. */
fun angka(x: Double, desimal: Int = 2): String {
    val bulat = BigDecimal.valueOf(x).setScale(desimal, RoundingMode.HALF_UP).stripTrailingZeros()
    val teks = bulat.abs().toPlainString()
    val isi = ribuan(teks.substringBefore('.').toLong()) +
        teks.substringAfter('.', "").let { if (it.isEmpty()) "" else ",$it" }
    return if (bulat.signum() < 0) "−$isi" else isi
}

/** Angka dan satuannya disatukan spasi tak terputus, supaya tidak terpisah baris. */
fun jumlah(x: Double, satuan: String): String = angka(x) + SPASI_TETAP + satuan

fun persen(rasio: Double, desimal: Int = 1): String = angka(rasio * 100, desimal) + "%"
