package app.kloply

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import app.kloply.mesin.bahasa
import app.kloply.mesin.jumlah
import app.kloply.mesin.tanggalRentang
import app.kloply.mesin.uangRingkas
import app.kloply.tema.HurufKloply
import app.kloply.tema.Terang
import app.kloply.tema.gambarMaduTerang
import java.io.File
import java.io.IOException
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.ceil

const val JENIS_KARTU = "image/jpeg"

/** Siapa yang membacanya. Versi Tim tidak memuat rupiah; keduanya tidak pernah memuat nama orang (AGENTS.md §1.3). */
enum class VersiKartu { PEMILIK, TIM }

data class BarisKartu(val nomor: String, val nama: String, val nilai: String)

/** Semua tulisan di satu kartu WA, dari atas ke bawah. */
data class IsiKartu(
    val usaha: String?,
    val waktu: String,
    val label: String?,
    val utama: String,
    /** True bila [utama] berupa angka, jadi ditulis besar. */
    val angka: Boolean,
    val banding: String?,
    val judul: String?,
    val baris: List<BarisKartu>,
    val pesan: String?,
    val catatan: List<String>,
) {
    /** Isi gambarnya untuk pembaca layar. */
    val dibacakan: String
        get() = (listOfNotNull(usaha, waktu, label, utama, banding, judul) + baris.map { "${it.nomor} ${it.nama} ${it.nilai}" } + listOfNotNull(pesan) + catatan)
            .joinToString(". ") { it.removeSuffix(".") }
}

/** "Turun Rp2.000 dari laporan sebelumnya". [banyak] adalah banyaknya laporan yang digabung. */
fun teksBanding(r: Resources, beda: Long, banyak: Int): String {
    val rp = uangRingkas(abs(beda))
    return when {
        banyak == 1 && beda < 0 -> r.getString(R.string.lapor_turun, rp)
        banyak == 1 && beda > 0 -> r.getString(R.string.lapor_naik, rp)
        banyak == 1 -> r.getString(R.string.lapor_tetap)
        beda < 0 -> r.getString(R.string.periode_turun, rp, banyak)
        beda > 0 -> r.getString(R.string.periode_naik, rp, banyak)
        else -> r.getString(R.string.periode_tetap, banyak)
    }
}

/** Kartu mengikuti periode yang sedang dilihat. [s] adalah [Laporan.sendiri]; laporan contoh tidak pernah dikirim. */
fun isiKartu(r: Resources, usaha: String, l: Laporan, s: LaporanSendiri, versi: VersiKartu): IsiKartu {
    val pemilik = versi == VersiKartu.PEMILIK
    // "Pas" hanya bila semuanya benar-benar pas: yang kurang dari resep atau belum bisa dibandingkan tidak disebut pas.
    val pas = r.getString(
        if (s.belumBisa.isEmpty() && l.bahan.none { it.hasil.belumJelas < 0 }) R.string.kartu_pas else R.string.kartu_tidak_lebih,
    )
    val ada = l.terbesar.isNotEmpty()
    return IsiKartu(
        usaha = usaha.trim().ifEmpty { null },
        waktu = r.getString(R.string.kartu_waktu, tanggalRentang(s.rentang), s.rentang.sampai.year.toString()),
        label = if (pemilik) r.getString(R.string.kartu_hilang) else null,
        utama = when {
            pemilik -> uangRingkas(l.hilangRp)
            ada -> r.getString(R.string.kartu_cek_bareng)
            else -> pas
        },
        angka = pemilik,
        banding = if (pemilik) s.sebelumnya?.let { teksBanding(r, l.hilangRp - it, s.banyak) } else null,
        judul = if (pemilik && ada) r.getString(R.string.beranda_terbesar) else null,
        baris = l.terbesar.mapIndexed { i, b ->
            BarisKartu(
                r.getString(R.string.kartu_nomor, i + 1), b.nama,
                if (pemilik) uangRingkas(b.hasil.hilangRp ?: 0) else r.getString(R.string.beranda_lebih, jumlah(b.hasil.hilang, b.satuan)),
            )
        },
        pesan = if (ada) null else if (pemilik) "$pas." else r.getString(R.string.kartu_terima_kasih),
        catatan = listOfNotNull(
            // Penerimanya tidak melihat catatan di Beranda, jadi angka yang belum lengkap disebut di kartunya juga.
            when {
                s.hariKosong.isNotEmpty() || s.tanpaResep.isNotEmpty() || s.resepContoh -> r.getString(R.string.kartu_sementara)
                s.dibagiRata -> r.getString(R.string.lapor_dibagi)
                else -> null
            },
            r.getString(R.string.beranda_petunjuk),
            r.getString(R.string.kartu_merek),
        ),
    )
}

private const val LEBAR = 360
/** 4:5 supaya pratinjaunya di obrolan tidak terpotong; bertambah tinggi bila isinya panjang [D]. */
private const val TINGGI = 450
private const val SKALA = 3f

private fun px(dp: Int) = dp * SKALA

/**
 * Digambar sendiri, bukan difoto dari layar: hasilnya sama di semua HP, selalu terang, dan tidak ikut ukuran huruf HP.
 * Boleh dipanggil di luar thread utama.
 */
fun gambarKartu(isi: IsiKartu, huruf: FontFamily.Resolver): ImageBitmap {
    val skala = Density(SKALA, 1f)
    val arah = if (bahasa.kananKeKiri) LayoutDirection.Rtl else LayoutDirection.Ltr
    val pengukur = TextMeasurer(huruf, skala, arah, cacheSize = 0)
    val w = Terang
    val tepi = px(24)
    val lebar = px(LEBAR)
    val dalam = lebar - 2 * tepi
    val tulisan = ArrayList<Pair<TextLayoutResult, Offset>>()
    var y = 0f

    fun ukur(teks: String, gaya: TextStyle, warna: Color, maks: Float = dalam) =
        // Tinggi baris kartunya tidak ikut berubah: gambarnya sudah disetujui dan ukurannya tetap.
        pengukur.measure(teks, gaya.copy(color = warna, lineHeightStyle = LineHeightStyle.Default), constraints = Constraints(maxWidth = maks.toInt()))

    fun tulis(teks: String?, gaya: TextStyle, warna: Color, jarak: Int) {
        if (teks == null) return
        y += px(jarak)
        val t = ukur(teks, gaya, warna)
        tulisan += t to Offset(tepi, y)
        y += t.size.height
    }

    tulis(isi.usaha, HurufKloply.namaKepala, w.kepalaTeks, 24)
    tulis(isi.waktu, HurufKloply.kecil, w.kepalaTeks2, if (isi.usaha == null) 24 else 2)
    tulis(isi.label, HurufKloply.kecil, w.kepalaTeks2, 28)
    tulis(isi.utama, if (isi.angka) HurufKloply.angkaKepala else HurufKloply.pembuka, w.kepalaTeks, if (isi.label == null) 28 else 0)
    tulis(isi.banding, HurufKloply.kecil, w.kepalaTeks2, 2)
    val kepala = y + px(28)

    y = kepala + px(12)
    tulis(isi.judul, HurufKloply.kartu, w.teks, 12)
    isi.baris.forEach { b ->
        y += px(12)
        val n = ukur(b.nilai, HurufKloply.angka.copy(textAlign = TextAlign.End), w.teks, dalam * 0.45f)
        // Nama yang panjang turun sejajar dengan namanya, bukan dengan nomornya.
        val t = ukur(b.nama, HurufKloply.isi, w.teks2, dalam - n.size.width - px(16) - px(20))
        tulisan += ukur(b.nomor, HurufKloply.isi, w.teks2) to Offset(tepi, y)
        tulisan += t to Offset(tepi + px(20), y)
        tulisan += n to Offset(lebar - tepi - n.size.width, y)
        y += maxOf(t.size.height, n.size.height)
    }
    tulis(isi.pesan, HurufKloply.isi, w.teks2, 12)

    // Catatannya menempel di bawah, juga bila bahannya sedikit.
    val kaki = isi.catatan.map { ukur(it, HurufKloply.keterangan, w.teks3) }
    val tinggiKaki = kaki.sumOf { it.size.height } + px(6) * (kaki.size - 1)
    val tinggi = ceil(maxOf(px(TINGGI), y + px(28) + tinggiKaki + tepi))
    y = tinggi - tepi - tinggiKaki
    kaki.forEach {
        tulisan += it to Offset(tepi, y)
        y += it.size.height + px(6)
    }

    val gambar = ImageBitmap(lebar.toInt(), tinggi.toInt())
    CanvasDrawScope().draw(skala, arah, Canvas(gambar), Size(lebar, tinggi)) {
        val sudut = px(24)
        gambarMaduTerang(Size(lebar, kepala + sudut))
        // Isinya naik menutup gradasi; sudutnya digambar, bukan dipotong, supaya tepinya halus.
        drawRoundRect(w.latar, Offset(0f, kepala), Size(lebar, tinggi - kepala + sudut), CornerRadius(sudut))
        // Letaknya dihitung dari tepi awal baris: kiri, atau kanan di bahasa Arab.
        tulisan.forEach { (t, letak) -> drawText(t, topLeft = if (arah == LayoutDirection.Rtl) letak.copy(x = lebar - letak.x - t.size.width) else letak) }
    }
    return gambar
}

/** Berkas JPG di cache, siap dibagikan. */
fun tulisKartu(konteks: Context, gambar: ImageBitmap, usaha: String, sampai: LocalDate): File =
    berkasSementara(konteks, namaBerkas(usaha, sampai, "jpg")).also { f ->
        f.outputStream().buffered().use {
            if (!gambar.asAndroidBitmap().compress(Bitmap.CompressFormat.JPEG, 92, it)) throw IOException("Kartunya tidak bisa ditulis")
        }
    }
