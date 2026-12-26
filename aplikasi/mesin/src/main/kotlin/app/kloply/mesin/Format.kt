package app.kloply.mesin

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.roundToLong

private const val SPASI_TETAP = '\u00A0'

/** 194250 → "194.250", "194,250", atau "1,94,250" menurut negaranya. Ditulis sendiri supaya hasilnya sama di semua HP dan versi Android. */
fun ribuan(n: Long, g: Negara = negara): String {
    val isi = berpemisah(n.toString().removePrefix("-"), g)
    return if (n < 0) terbacaKiri("−$isi") else isi
}

private fun berpemisah(utuh: String, g: Negara): String {
    if (utuh.length < 3 + g.minRibuan) return utuh
    val depan = utuh.dropLast(3).reversed().chunked(if (g.india) 2 else 3).joinToString(g.ribuan.toString()).reversed()
    return depan + g.ribuan + utuh.takeLast(3)
}

/** Di dalam kalimat Arab, minus dan lambang uang pindah ke sisi yang salah kecuali diapit tanda arah (Unicode UAX #9) [S]. */
private fun terbacaKiri(teks: String) = if (bahasa.kananKeKiri) "\u200E$teks\u200E" else teks

private fun berlambang(isi: String, minus: Boolean, g: Negara): String {
    val sela = if (g.spasi) SPASI_TETAP.toString() else ""
    return terbacaKiri((if (minus) "−" else "") + if (g.simbolDepan) g.simbol + sela + isi else isi + sela + g.simbol)
}

/** Uang dalam satuan terkecilnya: 25000 → "Rp25.000", 1250 → "$12.50", 1200 → "$12". Sennya ditulis lengkap, atau tidak sama sekali bila nol [D]. */
fun uang(n: Long, g: Negara = negara): String {
    val pecah = g.mataUang.pecah
    val sen = abs(n % pecah)
    val isi = berpemisah(abs(n / pecah).toString(), g) + if (sen == 0L) "" else g.tandaDesimal + sen.toString().padStart(g.mataUang.desimal, '0')
    return berlambang(isi, n < 0, g)
}

/** Untuk angka besar di Beranda, grafik, dan kartu: sen dibuang mulai 1.000 satuan, karena di situ yang dicari besarnya [D]. */
fun uangRingkas(n: Long, g: Negara = negara): String {
    val pecah = g.mataUang.pecah
    return uang(if (pecah > 1 && abs(n) >= 1000 * pecah) (n.toDouble() / pecah).roundToLong() * pecah else n, g)
}

/** Harga per gram atau per ml: dua angka lebih teliti dari uang biasa, supaya $0.0185 tidak menjadi $0.02 [D]. [x] dalam satuan terkecil. */
fun uangSatuan(x: Double, g: Negara = negara): String {
    val desimal = g.mataUang.desimal
    val nilai = BigDecimal.valueOf(x).movePointLeft(desimal).setScale(desimal + 2, RoundingMode.HALF_UP).stripTrailingZeros()
        .let { if (it.scale() in 1 until desimal) it.setScale(desimal) else it }
    val teks = nilai.abs().toPlainString()
    val pecahan = teks.substringAfter('.', "")
    return berlambang(berpemisah(teks.substringBefore('.'), g) + if (pecahan.isEmpty()) "" else g.tandaDesimal + pecahan, nilai.signum() < 0, g)
}

/** Angka uang tanpa lambangnya, untuk isian yang lambangnya sudah tertulis di sampingnya. */
fun uangPolos(n: Long, g: Negara = negara): String {
    val sen = abs(n % g.mataUang.pecah)
    return berpemisah((n / g.mataUang.pecah).toString(), g) + if (sen == 0L) "" else g.tandaDesimal + sen.toString().padStart(g.mataUang.desimal, '0')
}

/** 106.5 → "106,5"; 96.0 → "96". Paling banyak dua angka di belakang koma. */
fun angka(x: Double, desimal: Int = 2, g: Negara = negara): String {
    val bulat = BigDecimal.valueOf(x).setScale(desimal, RoundingMode.HALF_UP).stripTrailingZeros()
    val teks = bulat.abs().toPlainString()
    val isi = berpemisah(teks.substringBefore('.'), g) + teks.substringAfter('.', "").let { if (it.isEmpty()) "" else g.tandaDesimal + it }
    return if (bulat.signum() < 0) terbacaKiri("−$isi") else isi
}

/** Angka dan satuannya disatukan spasi tak terputus, supaya tidak terpisah baris. */
fun jumlah(x: Double, satuan: String): String = angka(x) + SPASI_TETAP + satuanTampil(satuan, x)

/** "8,4%"; dalam bahasa Turki tandanya di depan, "%8,4" (CLDR) [S]. */
fun persen(rasio: Double, desimal: Int = 1): String = angka(rasio * 100, desimal).let { if (bahasa == Bahasa.TR) "%$it" else "$it%" }

/** Satuan yang enak dibaca untuk jumlah sebesar [x]: 2.000 ml menjadi liter. Nilai pertama adalah pembaginya. */
fun satuanBaca(x: Double, takar: String): Pair<Double, String> = when {
    abs(x) >= 1000 && takar == "gram" -> 1000.0 to "kg"
    abs(x) >= 1000 && takar == "ml" -> 1000.0 to "liter"
    else -> 1.0 to takar
}

/** 1500 ml → "1,5 liter" */
fun jumlahBaca(x: Double, takar: String): String = satuanBaca(x, takar).let { (bagi, satuan) -> jumlah(x / bagi, satuan) }

/** Pemisah daftar yang dibaca pengguna: Arab memakai koma Arab (CLDR listPatterns [S]). */
val koma: String get() = if (bahasa == Bahasa.AR) "، " else ", "
