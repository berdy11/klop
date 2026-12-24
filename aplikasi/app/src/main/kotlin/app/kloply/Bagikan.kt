package app.kloply

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.time.LocalDate

/** "Kloply Kedai Teduh 2026-12-24.xlsx" */
fun namaBerkas(usaha: String, hari: LocalDate, akhiran: String): String =
    listOf("Kloply", usaha.replace(Regex("[^\\p{L}\\p{N} _-]"), " ").trim().replace(Regex(" +"), " "), hari.toString())
        .filter { it.isNotEmpty() }.joinToString(" ") + ".$akhiran"

/** File sementara di cache. Yang lama dihapus dulu, supaya data usaha tidak menumpuk di sana. */
fun berkasSementara(konteks: Context, nama: String): File =
    File(File(konteks.cacheDir, "ekspor").apply { deleteRecursively(); mkdirs() }, nama)

/** Membuka pilihan berbagi milik Android. Hanya aplikasi yang dipilih pengguna yang bisa membaca filenya. */
fun bagikan(konteks: Context, berkas: File, jenis: String, judul: String) {
    val alamat = FileProvider.getUriForFile(konteks, "${konteks.packageName}.berkas", berkas)
    val kirim = Intent(Intent.ACTION_SEND).setType(jenis).putExtra(Intent.EXTRA_STREAM, alamat)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        .apply { clipData = ClipData.newRawUri(berkas.name, alamat) }
    konteks.startActivity(Intent.createChooser(kirim, judul))
}
