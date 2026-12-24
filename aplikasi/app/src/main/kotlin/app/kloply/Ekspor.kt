package app.kloply

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import androidx.core.content.FileProvider
import app.kloply.mesin.Sel
import app.kloply.mesin.Tabel
import app.kloply.mesin.tulisExcel
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToLong

const val JENIS_EXCEL = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

private fun teks(s: String?) = s?.takeIf { it.isNotEmpty() }?.let(Sel::Teks)
private fun angka(x: Double?) = x?.let(Sel::Angka)
private fun uang(x: Long?) = x?.let(Sel::Uang)

/** Semua catatan pengguna menjadi satu lembar per jenisnya, dari yang terlama. Yang belum diisi tetap kosong. */
class Ekspor(u: Usaha) {
    // Disalin saat dibuat, jadi aman disusun di luar layar selagi pengguna terus mencatat.
    private val hitungan = u.riwayat.isi.toList()
    private val catatan = u.buku.isi.sortedBy { it.saat }
    private val penjualan = u.jual.isi.sortedBy { it.rentang.dari }
    private val menu = u.daftar.menu.toList()
    private val bahan = u.daftar.bahan.map { it to u.daftar.hargaKemasan(it) }
    private val zona: ZoneId = u.riwayat.zona
    private val usaha = u.setup.nama
    private val hari: LocalDate = u.riwayat.sekarang().toLocalDate()

    val banyakHitungan = hitungan.size
    val banyakCatatan = catatan.size
    val banyakPenjualan = penjualan.size
    val banyakMenu = menu.size
    val banyakHarga = bahan.count { (_, harga) -> harga != null }

    /** "Kloply Kedai Teduh 2026-12-24.xlsx" */
    val namaBerkas: String
        get() = listOf("Kloply", usaha.replace(Regex("[^\\p{L}\\p{N} _-]"), " ").trim().replace(Regex(" +"), " "), hari.toString())
            .filter { it.isNotEmpty() }.joinToString(" ") + ".xlsx"

    fun tabel(r: Resources): List<Tabel> {
        fun lembar(nama: Int, kolom: Int, baris: List<List<Sel?>>) = Tabel(r.getString(nama), r.getStringArray(kolom).toList(), baris)
        val contoh = teks(r.getString(R.string.ekspor_contoh))
        val perBahan = bahan.associate { (b, _) -> b.id to b }
        return listOf(
            lembar(
                R.string.ekspor_hitungan, R.array.ekspor_kolom_hitungan,
                hitungan.flatMap { h ->
                    h.isi.map {
                        listOf(
                            Sel.Waktu(it.saat.atZone(zona).toLocalDateTime()), Sel.Tanggal(h.sampai), teks(it.nama), angka(it.jumlah),
                            teks(it.kemasan), angka(it.isi), teks(it.takar), uang(it.harga?.roundToLong()),
                        )
                    }
                },
            ),
            lembar(
                R.string.ekspor_catatan, R.array.ekspor_kolom_catatan,
                catatan.map {
                    listOf(
                        Sel.Waktu(it.saat.atZone(zona).toLocalDateTime()), teks(r.getString(it.jenis.nama)), teks(it.nama), angka(it.jumlah),
                        teks(it.satuan), uang(it.nilaiRp),
                    )
                },
            ),
            lembar(
                R.string.ekspor_penjualan, R.array.ekspor_kolom_penjualan,
                penjualan.flatMap { p ->
                    p.isi.map { listOf(Sel.Tanggal(p.rentang.dari), Sel.Tanggal(p.rentang.sampai), teks(it.nama), Sel.Uang(it.jumlah), uang(it.harga)) }
                },
            ),
            lembar(
                R.string.ekspor_menu, R.array.ekspor_kolom_menu,
                menu.flatMap { m ->
                    val awal: List<Sel?> = listOf(teks(m.nama), teks(r.getString(m.kelompok.nama)), uang(m.hargaJual))
                    val akhir = contoh.takeIf { m.contoh }
                    if (m.resep.isEmpty()) listOf(awal + listOf(null, null, null, akhir))
                    else m.resep.map { i -> perBahan[i.bahanId].let { b -> awal + listOf(teks(b?.nama), angka(i.jumlah), teks(b?.takar), akhir) } }
                },
            ),
            lembar(
                R.string.ekspor_harga, R.array.ekspor_kolom_harga,
                bahan.map { (b, harga) ->
                    // Yang sudah ada harganya berasal dari catatan pengguna, walau bahannya dulu contoh.
                    val ket = contoh.takeIf { b.contoh && harga == null }
                    listOf(teks(b.nama), teks(b.kemasan), angka(b.isi), teks(b.takar), uang(harga?.roundToLong()), ket)
                },
            ),
        )
    }
}

/** File sementara di cache. Yang lama dihapus dulu, supaya data usaha tidak menumpuk di sana. */
fun Ekspor.tulisSementara(konteks: Context): File {
    val map = File(konteks.cacheDir, "ekspor").apply { deleteRecursively(); mkdirs() }
    return File(map, namaBerkas).also { f -> f.outputStream().buffered().use { tulisExcel(tabel(konteks.resources), it) } }
}

/** Membuka pilihan berbagi milik Android. Hanya aplikasi yang dipilih pengguna yang bisa membaca filenya. */
fun bagikan(konteks: Context, berkas: File, judul: String) {
    val alamat = FileProvider.getUriForFile(konteks, "${konteks.packageName}.berkas", berkas)
    val kirim = Intent(Intent.ACTION_SEND).setType(JENIS_EXCEL).putExtra(Intent.EXTRA_STREAM, alamat)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        .apply { clipData = ClipData.newRawUri(berkas.name, alamat) }
    konteks.startActivity(Intent.createChooser(kirim, judul))
}
