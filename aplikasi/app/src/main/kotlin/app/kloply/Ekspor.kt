package app.kloply

import android.content.Context
import android.content.res.Resources
import app.kloply.mesin.Sel
import app.kloply.mesin.Tabel
import app.kloply.mesin.jumlah
import app.kloply.mesin.lembarSalinan
import app.kloply.mesin.satuanTampil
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

    private val salinan = u.untukCadangan()
    private val dibuat = u.riwayat.sekarang().toInstant()

    val namaBerkas: String get() = namaBerkas(usaha, hari, "xlsx")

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
                            teks(satuanTampil(it.kemasan)), angka(it.isi), teks(satuanTampil(it.takar)), uang(it.harga?.roundToLong()),
                        )
                    }
                },
            ),
            lembar(
                R.string.ekspor_catatan, R.array.ekspor_kolom_catatan,
                catatan.map {
                    listOf(
                        Sel.Waktu(it.saat.atZone(zona).toLocalDateTime()), teks(r.getString(it.jenis.nama)), teks(it.nama), angka(it.jumlah),
                        teks(satuanTampil(it.satuan)), uang(it.nilaiRp),
                    )
                },
            ),
            lembar(
                R.string.ekspor_penjualan, R.array.ekspor_kolom_penjualan,
                penjualan.flatMap { p ->
                    val tanggal = listOf(Sel.Tanggal(p.rentang.dari), Sel.Tanggal(p.rentang.sampai))
                    p.isi.map { tanggal + listOf(teks(it.nama), Sel.Uang(it.jumlah), uang(it.harga), null) } +
                        p.belum.map { tanggal + listOf(teks(it.nama), Sel.Uang(it.jumlah), uang(it.harga), teks(r.getString(R.string.ekspor_belum_cocok))) }
                },
            ),
            lembar(
                R.string.ekspor_menu, R.array.ekspor_kolom_menu,
                menu.flatMap { m ->
                    val awal: List<Sel?> = listOf(teks(m.nama), teks(r.getString(m.kelompok.nama)), uang(m.hargaJual))
                    val akhir = contoh.takeIf { m.contoh }
                    if (m.resep.isEmpty()) listOf(awal + listOf(null, null, null, null, akhir))
                    else m.resep.map { i -> perBahan[i.bahanId].let { b -> awal + listOf(teks(b?.nama), angka(i.jumlah), teks(b?.takar?.let { satuanTampil(it) }), angka((m.hasil ?: 1.0).takeIf { it > 0 }), akhir) } }
                } + bahan.flatMap { (x, _) ->
                    val ket = x.buatan?.let { teks(it.hasil?.let { n -> r.getString(R.string.buatan_jadi, jumlah(n, x.takar)) } ?: r.getString(R.string.buatan_lengkapi)) }
                    x.buatan?.resep.orEmpty().map { i ->
                        perBahan[i.bahanId].let { b -> listOf(teks(x.nama), teks(r.getString(R.string.ekspor_buatan)), null, teks(b?.nama), angka(i.jumlah), teks(b?.takar?.let { satuanTampil(it) }), null, ket) }
                    }
                },
            ),
            lembar(
                R.string.ekspor_harga, R.array.ekspor_kolom_harga,
                bahan.map { (b, harga) ->
                    // Yang sudah ada harganya berasal dari catatan pengguna, walau bahannya dulu contoh.
                    val ket = if (b.buatan != null) teks(r.getString(R.string.ekspor_buatan)) else contoh.takeIf { b.contoh && harga == null }
                    listOf(teks(b.nama), teks(satuanTampil(b.kemasan)), angka(b.isi), teks(satuanTampil(b.takar)), uang(harga?.roundToLong()), angka(b.bersih?.let { (it * 1000).roundToLong() / 10.0 }), ket)
                },
            ),
            lembarSalinan(r.getString(R.string.ekspor_salinan), r.getString(R.string.ekspor_salinan_ket), salinan.jadiTeks(dibuat)),
        )
    }
}

fun Ekspor.tulisSementara(konteks: Context): File =
    berkasSementara(konteks, namaBerkas).also { f -> f.outputStream().buffered().use { tulisExcel(tabel(konteks.resources), it) } }
