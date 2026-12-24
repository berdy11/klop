package app.kloply.mesin

import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.Base64
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

private const val TANDA = "kloply-data-"
private const val VERSI = 1

/** Satu sel Excel memuat paling banyak 32.767 huruf (Microsoft, "Excel specifications and limits") [S]. */
private const val PANJANG_SEL = 30_000

/**
 * Salinan utuh di dalam file ekspor, supaya bisa dimasukkan lagi tanpa menebak dari lembar lain. Dipadatkan lalu ditulis sebagai
 * huruf biasa, jadi tetap utuh walau filenya disimpan ulang oleh Excel atau Google Sheets.
 */
fun lembarSalinan(nama: String, keterangan: String, isi: String): Tabel {
    val padat = ByteArrayOutputStream().also { k -> GZIPOutputStream(k).use { it.write(isi.toByteArray()) } }.toByteArray()
    val teks = Base64.getEncoder().encodeToString(padat)
    return Tabel(nama, listOf(keterangan), (listOf("$TANDA$VERSI", sidik(teks)) + teks.chunked(PANJANG_SEL)).map { listOf(Sel.Teks(it)) })
}

sealed interface Salinan {
    data class Ada(val isi: String) : Salinan
    /** Dibuat oleh aplikasi yang lebih baru. */
    data object LebihBaru : Salinan
    /** Bukan file ekspor, atau salinannya sudah terpotong. */
    data object TidakAda : Salinan
}

fun bukaSalinan(lembar: List<Lembaran>): Salinan {
    lembar.forEach { l ->
        val isi = l.baris.mapNotNull { b -> (b.firstOrNull() as? Kotak.Teks)?.isi }.dropWhile { !it.startsWith(TANDA) }
        val versi = isi.firstOrNull()?.removePrefix(TANDA)?.toIntOrNull() ?: return@forEach
        if (versi > VERSI) return Salinan.LebihBaru
        val teks = isi.drop(2).joinToString("")
        if (isi.getOrNull(1) != sidik(teks)) return Salinan.TidakAda
        return Salinan.Ada(String(GZIPInputStream(Base64.getDecoder().decode(teks).inputStream()).use(::bacaSemua)))
    }
    return Salinan.TidakAda
}

private fun sidik(teks: String) = MessageDigest.getInstance("SHA-256").digest(teks.toByteArray()).joinToString("") { "%02x".format(it) }
