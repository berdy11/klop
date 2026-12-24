package app.kloply

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.time.Duration
import java.util.UUID

/** Cukup untuk membaca label dan nota di layar HP, sekitar 200–400 KB per foto (perkiraan) [D]. */
private const val SISI_FOTO = 1280
private const val MUTU_FOTO = 82

/** Foto yang catatannya dihapus tetap ada selama ini, supaya catatan yang dikembalikan masih punya fotonya [D]. */
private val UMUR_LEPAS: Duration = Duration.ofDays(30)

/**
 * Foto catatan tim. Disimpan di ruang aplikasi sendiri: tidak muncul di galeri, tidak dikirim ke mana pun, dan ikut hilang
 * bila aplikasinya dihapus. Diambil lewat pemilih foto atau aplikasi kamera HP, jadi tidak butuh izin (kebijakan IZN-5, IZN-6).
 */
class Foto(private val konteks: Context) {
    private val folder get() = File(konteks.filesDir, "foto").apply { mkdirs() }
    private val sementara get() = File(File(konteks.cacheDir, "kamera").apply { mkdirs() }, "jepret.jpg")

    fun berkas(nama: String): File? = File(folder, File(nama).name).takeIf { it.isFile }

    /** Tempat aplikasi kamera menaruh hasilnya. */
    fun untukKamera(): Uri = FileProvider.getUriForFile(konteks, "${konteks.packageName}.berkas", sementara.apply { delete(); createNewFile() })

    fun dariKamera(): String? = simpan(hasilKamera()).also { sementara.delete() }

    fun hasilKamera(): Uri = Uri.fromFile(sementara)

    /** Dikecilkan dan ditegakkan sebelum disimpan. Letak dan data kamera lain tidak ikut tersimpan. Null bila bukan foto yang terbaca. */
    fun simpan(dari: Uri): String? = try {
        bukaGambar(konteks.contentResolver, dari) { l, t -> minOf(1f, SISI_FOTO.toFloat() / maxOf(l, t)) }?.let { b ->
            val nama = "${UUID.randomUUID()}.jpg"
            File(folder, nama).outputStream().use { b.compress(Bitmap.CompressFormat.JPEG, MUTU_FOTO, it) }
            nama
        }
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }

    /** Membuang foto yang sudah lama tidak dipakai catatan mana pun. */
    fun bersihkan(dipakai: Set<String>, kini: Long = System.currentTimeMillis()) {
        folder.listFiles().orEmpty().filter { it.name !in dipakai && kini - it.lastModified() > UMUR_LEPAS.toMillis() }.forEach { it.delete() }
    }
}

/** Foto yang sudah tegak, dengan ukuran asli dikali [skala] (lebar dan tinggi setelah tegak). Null bila bukan foto yang terbaca. */
internal fun bukaGambar(isi: ContentResolver, dari: Uri, skala: (lebar: Int, tinggi: Int) -> Float): Bitmap? {
    fun <T> buka(baca: (InputStream) -> T): T = (isi.openInputStream(dari) ?: throw IOException("Foto tidak bisa dibuka")).use(baca)
    val batas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    buka { BitmapFactory.decodeStream(it, null, batas) }
    if (batas.outWidth <= 0 || batas.outHeight <= 0) return null
    val putar = when (buka { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    val s = if (putar % 180 == 0f) skala(batas.outWidth, batas.outHeight) else skala(batas.outHeight, batas.outWidth)
    // Dibuka sekecil mungkin tanpa lebih kecil dari yang diminta.
    val pilihan = BitmapFactory.Options().apply { inSampleSize = generateSequence(1) { it * 2 }.first { s * (it * 2) > 1 } }
    val b = buka { BitmapFactory.decodeStream(it, null, pilihan) } ?: return null
    val akhir = s * batas.outWidth / b.width
    val m = Matrix().apply { postScale(akhir, akhir); postRotate(putar) }
    return if (m.isIdentity) b else Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
}
