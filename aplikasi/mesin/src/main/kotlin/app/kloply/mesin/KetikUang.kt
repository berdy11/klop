package app.kloply.mesin

private const val PALING_PANJANG = 11

/** Isi kolom uang setelah satu ketikan. [lewatRibuan]: tanda desimalnya diketik dengan tanda ribuan, jadi "1,20" masih bisa menjadi "1,200". */
class KetikanUang(val teks: String, val kursor: Int, val lewatRibuan: Boolean = false)

/** Angka dan paling banyak satu tanda desimal negaranya, tanpa pemisah ribuan. Null bila ada yang lain. */
private fun mentah(teks: String, g: Negara): String? {
    val desimal = g.mataUang.desimal
    val di = teks.indexOf(g.tandaDesimal).takeIf { desimal > 0 } ?: -1
    val utuh = if (di < 0) teks else teks.substring(0, di)
    val sen = if (di < 0) null else teks.substring(di + 1)
    fun angka(t: String) = t.all { it in '0'..'9' }
    if (!angka(utuh) || sen != null && (!angka(sen) || sen.length > desimal)) return null
    val rapi = utuh.trimStart('0').ifEmpty { utuh.take(1) }.ifEmpty { if (sen == null) "" else "0" }.take(PALING_PANJANG)
    return if (sen == null) rapi else rapi + g.tandaDesimal + sen
}

/** Isi kolom uang dari tulisan apa pun: "$1,200.00" menjadi "1200.00", "Rp38.000" menjadi "38000". Yang tidak pasti menjadi kosong. */
fun mentahUang(teks: String, g: Negara = negara): String = mentah(teks, g) ?: bacaUang(teks, g)?.let { uangMentah(it, g) }.orEmpty()

private fun uangMentah(n: Long, g: Negara): String {
    val sen = n % g.mataUang.pecah
    return (n / g.mataUang.pecah).toString() + if (sen == 0L) "" else g.tandaDesimal + sen.toString().padStart(g.mataUang.desimal, '0')
}

/**
 * Isi kolom uang dari [lama] ke [baru]. Titik dan koma dari papan ketik mana pun menjadi tanda desimal, karena pemisah ribuannya ditulis
 * sendiri; tiga angka setelah tanda ribuan membuktikan yang dimaksud ribuan. Tempelan yang tidak pasti ditolak, bukan ditebak [D].
 */
fun ketikUang(lama: String, baru: String, kursor: Int, lewatRibuan: Boolean = false, g: Negara = negara): KetikanUang {
    val tulisan = angkaLatin(baru).replace('٫', g.tandaDesimal)
    val sisa = tulisan.length - kursor
    fun jadi(t: String, lewat: Boolean) = KetikanUang(t, (t.length - sisa).coerceIn(0, t.length), lewat && g.tandaDesimal in t)
    mentah(tulisan, g)?.let { return jadi(it, lewatRibuan) }
    val tetap = KetikanUang(lama, (lama.length - sisa).coerceIn(0, lama.length), lewatRibuan)
    val satuHuruf = tulisan.length == lama.length + 1 && kursor > 0 && tulisan.removeRange(kursor - 1, kursor) == lama
    if (!satuHuruf) return mentahUang(tulisan, g).let { if (it.isEmpty()) tetap else KetikanUang(it, it.length) }
    val c = tulisan[kursor - 1]
    return when {
        c.isDigit() && lewatRibuan && g.mataUang.desimal == 2 && tulisan.length - tulisan.indexOf(g.tandaDesimal) == 4 ->
            mentah(tulisan.filter { it != g.tandaDesimal }, g)?.let { jadi(it, false) } ?: tetap
        (c == '.' || c == ',') && g.mataUang.desimal > 0 && g.tandaDesimal !in lama ->
            mentah(tulisan.replaceRange(kursor - 1, kursor, g.tandaDesimal.toString()), g)?.let { jadi(it, true) } ?: tetap
        else -> tetap
    }
}

/** Isi kolom uang seperti yang tampil di layar, dan letak setiap angkanya di sana. */
class UangTampil(val teks: String, val letak: List<Int>)

fun tampilUang(isi: String, g: Negara = negara): UangTampil? {
    val utuh = isi.substringBefore(g.tandaDesimal)
    val hasil = uang((utuh.toLongOrNull() ?: return null) * g.mataUang.pecah, g)
    val letak = hasil.indices.filter { hasil[it] in '0'..'9' }
    // Angka yang tertulis harus sebanyak yang diketik; kalau tidak, letak kursornya meleset.
    if (letak.size != utuh.length) return null
    val sen = isi.substring(utuh.length)
    val akhir = letak.last() + 1
    return UangTampil(hasil.substring(0, akhir) + sen + hasil.substring(akhir), letak + sen.indices.map { akhir + it })
}
