package app.kloply

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import app.kloply.mesin.KataFoto
import app.kloply.mesin.Letak
import com.googlecode.tesseract.android.TessBaseAPI
import com.googlecode.tesseract.android.TessBaseAPI.PageIteratorLevel.RIL_TEXTLINE
import com.googlecode.tesseract.android.TessBaseAPI.PageIteratorLevel.RIL_WORD
import java.io.File
import java.io.IOException
import kotlin.math.sqrt

/** Ukuran yang dipakai saat mengukur ketepatannya. Tangkapan layar yang panjang dikecilkan supaya muat di HP bermemori kecil [D]. */
private const val LEBAR_BACA = 1600
private const val TITIK_BACA = 8_000_000.0

/** Dinaikkan bila data bahasanya diganti, supaya salinan lama tidak dipakai. */
private const val VERSI_DATA = "4.1.0"
private val BAHASA_BACA = listOf("ind", "eng")

/** Gambar abu-abu, satu byte per titik. */
class GambarAbu(val titik: ByteArray, val lebar: Int, val tinggi: Int)

/** Mencari kata di gambar. */
fun interface PembacaFoto { fun baca(g: GambarAbu): List<KataFoto> }

/** Foto yang sedang dicek, supaya angkanya bisa dibandingkan dengan aslinya. [skala] dari ukuran saat dibaca. */
class FotoBaca(val gambar: Bitmap, private val skala: Float) {
    /** Satu baris di foto, dengan sedikit ruang di sekelilingnya. */
    fun potongan(l: Letak): Bitmap {
        val tepi = (l.bawah - l.atas) / 2
        val kiri = ((l.kiri - tepi) * skala).toInt().coerceIn(0, gambar.width - 1)
        val atas = ((l.atas - tepi) * skala).toInt().coerceIn(0, gambar.height - 1)
        val kanan = ((l.kanan + tepi) * skala).toInt().coerceIn(kiri + 1, gambar.width)
        val bawah = ((l.bawah + tepi) * skala).toInt().coerceIn(atas + 1, gambar.height)
        return Bitmap.createBitmap(gambar, kiri, atas, kanan - kiri, bawah - atas)
    }
}

/** Null bila bukan foto yang bisa dibuka. */
fun siapkanFoto(isi: ContentResolver, dari: Uri): Pair<GambarAbu, FotoBaca>? = try {
    bukaGambar(isi, dari) { l, t -> minOf(LEBAR_BACA.toDouble() / l, sqrt(TITIK_BACA / (l.toDouble() * t))).toFloat() }?.let { b ->
        val kecil = Bitmap.createScaledBitmap(b, maxOf(1, b.width / 2), maxOf(1, b.height / 2), true)
        abukan(b) to FotoBaca(kecil.copy(Bitmap.Config.RGB_565, false), kecil.width.toFloat() / b.width)
    }
} catch (_: IOException) {
    null
} catch (_: SecurityException) {
    null
} catch (_: OutOfMemoryError) {
    null
}

/** Menjadi abu-abu, lalu yang paling gelap dibuat hitam dan yang paling terang dibuat putih. */
internal fun abukan(b: Bitmap): GambarAbu {
    val lebar = b.width
    val titik = ByteArray(lebar * b.height)
    val baris = IntArray(lebar)
    val banyak = IntArray(256)
    for (y in 0 until b.height) {
        b.getPixels(baris, 0, lebar, 0, y, lebar, 1)
        for (x in 0 until lebar) {
            val c = baris[x]
            val abu = (54 * (c shr 16 and 255) + 183 * (c shr 8 and 255) + 19 * (c and 255)) shr 8
            titik[y * lebar + x] = abu.toByte()
            banyak[abu]++
        }
    }
    fun batas(bagian: Double, urutan: IntProgression): Int {
        var sisa = (titik.size * bagian).toInt()
        return urutan.first { sisa -= banyak[it]; sisa < 0 }
    }
    val gelap = batas(0.02, 0..255)
    val terang = batas(0.01, 255 downTo 0)
    if (terang > gelap) {
        val ganti = ByteArray(256) { ((it - gelap) * 255 / (terang - gelap)).coerceIn(0, 255).toByte() }
        for (i in titik.indices) titik[i] = ganti[titik[i].toInt() and 255]
    }
    return GambarAbu(titik, lebar, b.height)
}

/**
 * Tesseract, seluruhnya di HP: fotonya tidak dikirim ke mana pun. Dipilih karena ML Kit mengirim data pemakaian ke Google
 * (kebijakan/google_play.md, bagian data), sedangkan ini tidak menyambung ke internet sama sekali.
 */
class TesseractFoto(private val konteks: Context) : PembacaFoto {
    override fun baca(g: GambarAbu): List<KataFoto> {
        val api = TessBaseAPI()
        try {
            if (!api.init(data().path, BAHASA_BACA.joinToString("+"), TessBaseAPI.OEM_LSTM_ONLY)) throw IOException("Data bahasanya tidak terbaca")
            api.setPageSegMode(TessBaseAPI.PageSegMode.PSM_SINGLE_BLOCK)
            api.setImage(g.titik, g.lebar, g.tinggi, 1, g.lebar)
            // Membacanya terjadi di sini; hasilnya diambil kata per kata di bawah.
            if (api.utF8Text.isNullOrBlank()) return emptyList()
            val i = api.resultIterator ?: return emptyList()
            val kata = ArrayList<KataFoto>()
            var baris = -1
            try {
                i.begin()
                do {
                    if (i.isAtBeginningOf(RIL_TEXTLINE)) baris++
                    val teks = i.getUTF8Text(RIL_WORD)?.trim().orEmpty()
                    if (teks.isNotEmpty()) i.getBoundingBox(RIL_WORD).let { k -> kata += KataFoto(teks, i.confidence(RIL_WORD), k[0], k[1], k[2], k[3], baris) }
                } while (i.next(RIL_WORD))
            } finally {
                i.delete()
            }
            return kata
        } finally {
            api.recycle()
        }
    }

    /** Data bahasanya harus berupa berkas, jadi disalin sekali dari dalam aplikasi. */
    private fun data(): File {
        val folder = File(konteks.noBackupFilesDir, "baca/$VERSI_DATA")
        val isi = File(folder, "tessdata").apply { mkdirs() }
        BAHASA_BACA.map { "$it.traineddata" }.filterNot { File(isi, it).isFile }.forEach { nama ->
            val baru = File(isi, "$nama.baru")
            konteks.assets.open("tessdata/$nama").use { dari -> baru.outputStream().use(dari::copyTo) }
            if (!baru.renameTo(File(isi, nama))) throw IOException("Data bahasanya tidak tersimpan")
        }
        return folder
    }
}
