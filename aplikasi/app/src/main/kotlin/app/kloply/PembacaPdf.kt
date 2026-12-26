package app.kloply

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import app.kloply.mesin.GagalBaca
import app.kloply.mesin.KataFoto
import app.kloply.mesin.SebabGagal
import java.io.File
import java.io.IOException

/** Rekap satu kafe jarang lebih dari ini, dan setiap halaman butuh beberapa detik di HP murah [D]. */
private const val BATAS_HALAMAN = 5
private const val LEBAR_HALAMAN = 1600

/** Menggambar halaman PDF satu per satu, supaya hanya satu halaman utuh yang ada di memori. */
fun interface PembacaPdf {
    fun gambar(isi: ByteArray, perHalaman: (Bitmap) -> Unit)
}

/** Lewat pembaca PDF milik Android; filenya tidak keluar dari HP. */
class PdfHp(private val konteks: Context) : PembacaPdf {
    override fun gambar(isi: ByteArray, perHalaman: (Bitmap) -> Unit) {
        // Pembacanya butuh berkas sungguhan, sedangkan yang dibagikan aplikasi lain bisa berupa aliran.
        val berkas = File.createTempFile("laporan", ".pdf", konteks.cacheDir)
        try {
            berkas.writeBytes(isi)
            PdfRenderer(ParcelFileDescriptor.open(berkas, ParcelFileDescriptor.MODE_READ_ONLY)).use { r ->
                if (r.pageCount > BATAS_HALAMAN) throw GagalBaca(SebabGagal.TERLALU_BESAR)
                for (i in 0 until r.pageCount) r.openPage(i).use { h ->
                    val b = Bitmap.createBitmap(LEBAR_HALAMAN, (LEBAR_HALAMAN.toLong() * h.height / h.width).toInt().coerceIn(1, LEBAR_HALAMAN * 4), Bitmap.Config.ARGB_8888)
                    b.eraseColor(Color.WHITE)
                    h.render(b, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    perHalaman(b)
                    b.recycle()
                }
            }
        } catch (_: SecurityException) {
            throw GagalBaca(SebabGagal.TERKUNCI)
        } finally {
            berkas.delete()
        }
    }
}

/** Kata dari semua halaman, dengan letak seolah halamannya bersambung ke bawah. */
class HalamanTerbaca(val kata: List<KataFoto>, val foto: FotoBaca)

/** GagalBaca dari [pdf] diteruskan; galat lain berarti filenya rusak. */
fun bacaHalaman(isi: ByteArray, pdf: PembacaPdf, pembaca: PembacaFoto): HalamanTerbaca {
    val kata = ArrayList<KataFoto>()
    val kecil = ArrayList<Bitmap>()
    var atas = 0
    try {
        pdf.gambar(isi) { h ->
            val baris = (kata.maxOfOrNull { it.baris } ?: -1) + 1
            pembaca.baca(abukan(h)).forEach { k -> kata += KataFoto(k.teks, k.yakin, k.kiri, k.atas + atas, k.kanan, k.bawah + atas, k.baris + baris) }
            kecil += Bitmap.createScaledBitmap(h, maxOf(1, h.width / 2), maxOf(1, h.height / 2), true).copy(Bitmap.Config.RGB_565, false)
            atas += kecil.last().height * 2
        }
    } catch (e: GagalBaca) {
        throw e
    } catch (_: IOException) {
        throw GagalBaca(SebabGagal.RUSAK)
    }
    if (kecil.isEmpty()) throw GagalBaca(SebabGagal.KOSONG)
    val sambung = Bitmap.createBitmap(kecil.maxOf { it.width }, kecil.sumOf { it.height }, Bitmap.Config.RGB_565)
    val kanvas = android.graphics.Canvas(sambung)
    var y = 0f
    kecil.forEach { kanvas.drawBitmap(it, 0f, y, null); y += it.height }
    return HalamanTerbaca(kata, FotoBaca(sambung, 0.5f))
}
