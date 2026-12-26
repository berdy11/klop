package app.kloply

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.PersistableBundle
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

/** Pesan yang isinya terlihat dan penerimanya dipilih pengguna sendiri (kebijakan IZN-9). */
fun bagikanTeks(konteks: Context, teks: String, judul: String) =
    konteks.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, teks), judul))

/**
 * Menyalin tanpa menampilkan isinya di pratinjau papan klip Android 13 ke atas
 * (https://developer.android.com/develop/ui/views/touch-and-input/copy-paste#SensitiveContent, dibuka 24 Des 2026).
 */
fun salinRahasia(konteks: Context, nama: String, teks: String) {
    val isi = ClipData.newPlainText(nama, teks)
    isi.description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
    konteks.getSystemService(ClipboardManager::class.java).setPrimaryClip(isi)
}

fun salin(konteks: Context, nama: String, teks: String) =
    konteks.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(nama, teks))

/** Membuka pilihan berbagi milik Android. Hanya aplikasi yang dipilih pengguna yang bisa membaca filenya. */
fun bagikan(konteks: Context, berkas: File, jenis: String, judul: String) {
    val alamat = FileProvider.getUriForFile(konteks, "${konteks.packageName}.berkas", berkas)
    val kirim = Intent(Intent.ACTION_SEND).setType(jenis).putExtra(Intent.EXTRA_STREAM, alamat)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        .apply { clipData = ClipData.newRawUri(berkas.name, alamat) }
    konteks.startActivity(Intent.createChooser(kirim, judul))
}
