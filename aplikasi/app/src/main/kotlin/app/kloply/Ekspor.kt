package app.kloply

import android.content.Context
import android.content.res.Resources
import app.kloply.mesin.Sel
import app.kloply.mesin.Tabel
import app.kloply.mesin.jumlah
import app.kloply.mesin.lembarSalinan
import app.kloply.mesin.negara
import app.kloply.mesin.satuanTampil
import app.kloply.mesin.tulisExcel
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToLong

const val JENIS_EXCEL = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

private fun teks(s: String?) = s?.takeIf { it.isNotEmpty() }?.let(Sel::Teks)
private fun angka(x: Double?) = x?.let(Sel::Angka)
private fun uang(x: Long?) = x?.let { Sel.Uang(it, negara.mataUang.desimal) }

/** Semua catatan pengguna menjadi satu lembar per jenisnya, dari yang terlama. Yang belum diisi tetap kosong. */
class Ekspor(u: Usaha) {
    /** Null bila usahanya hanya punya satu tempat: lembarnya tetap seperti semula. Selain itu catatan semua cabang ditulis, dengan nama cabangnya. */
    private val cabang = u.semuaCabang.takeIf { u.bercabang }?.map { it.id }
    private val namaCabang = u.semuaCabang.associate { it.id to it.nama }
    // Disalin saat dibuat, jadi aman disusun di luar layar selagi pengguna terus mencatat.
    private fun <T> susun(isi: List<T>, semua: List<T>, milik: (T) -> String): List<T> = if (cabang == null) isi else semua.sortedBy { cabang.indexOf(milik(it)) }
    private val hitungan = susun(u.riwayat.isi, u.riwayat.semua) { it.cabang }.toList()
    private val catatan = susun(u.buku.isi.sortedBy { it.saat }, u.buku.semua.sortedBy { it.saat }) { it.cabang }
    private val penjualan = susun(u.jual.isi.sortedBy { it.rentang.dari }, u.jual.semua.sortedBy { it.rentang.dari }) { it.cabang }
    private val pindah = if (cabang == null) emptyList() else u.tambahan.semuaPindah.asReversed().toList()
    private val menu = u.daftar.menu.toList()
    private val bahan = u.daftar.bahan.map { it to u.daftar.hargaKemasan(it) }
    private val harga = cabang?.flatMap { c -> u.daftar.untuk(u.buku.untuk(c)).let { d -> bahan.map { (b, _) -> Triple(c, b, d.hargaKemasan(b)) } } } ?: bahan.map { (b, n) -> Triple(Cabang.PERTAMA, b, n) }
    private val zona: ZoneId = u.riwayat.zona
    private val usaha = u.setup.nama
    private val hari: LocalDate = u.riwayat.sekarang().toLocalDate()

    val banyakHitungan = hitungan.size
    val banyakCatatan = catatan.size
    val banyakPenjualan = penjualan.size
    val banyakMenu = menu.size
    val banyakHarga = harga.count { it.third != null }

    private val salinan = u.untukCadangan()
    private val dibuat = u.riwayat.sekarang().toInstant()

    val namaBerkas: String get() = namaBerkas(usaha, hari, "xlsx")

    fun tabel(r: Resources): List<Tabel> {
        // Hanya judul uang yang berisi kode mata uangnya; yang lain bisa memuat tanda persen.
        fun judul(kolom: Int) = r.getStringArray(kolom).map { if ("%1\$s" in it) it.format(negara.mataUang.kode) else it }
        fun lembar(nama: Int, kolom: Int, baris: List<List<Sel?>>) = Tabel(r.getString(nama), judul(kolom), baris)
        val contoh = teks(r.getString(R.string.ekspor_contoh))
        // Kolom cabang paling depan, dan hanya bila ada lebih dari satu tempat.
        fun lembarCabang(nama: Int, kolom: Int, baris: List<Pair<String, List<Sel?>>>) =
            if (cabang == null) lembar(nama, kolom, baris.map { it.second })
            else Tabel(r.getString(nama), listOf(r.getString(R.string.ekspor_cabang)) + judul(kolom), baris.map { (c, isi) -> listOf(teks(namaCabang[c])) + isi })
        fun waktu(saat: Instant) = Sel.Waktu(saat.atZone(zona).toLocalDateTime())
        val perBahan = bahan.associate { (b, _) -> b.id to b }
        return listOfNotNull(
            lembarCabang(
                R.string.ekspor_hitungan, R.array.ekspor_kolom_hitungan,
                hitungan.flatMap { h ->
                    h.isi.map {
                        h.cabang to listOf(
                            Sel.Waktu(it.saat.atZone(zona).toLocalDateTime()), Sel.Tanggal(h.sampai), teks(it.nama), angka(it.jumlah),
                            teks(satuanTampil(it.kemasan)), angka(it.isi), teks(satuanTampil(it.takar)), uang(it.harga?.roundToLong()),
                        )
                    }
                },
            ),
            lembarCabang(
                R.string.ekspor_catatan, R.array.ekspor_kolom_catatan,
                catatan.map {
                    it.cabang to listOf(
                        Sel.Waktu(it.saat.atZone(zona).toLocalDateTime()), teks(r.getString(it.jenis.nama)), teks(it.nama), angka(it.jumlah),
                        teks(satuanTampil(it.satuan)), uang(it.nilaiRp),
                    )
                },
            ),
            lembarCabang(
                R.string.ekspor_penjualan, R.array.ekspor_kolom_penjualan,
                penjualan.flatMap { p ->
                    val tanggal = listOf(Sel.Tanggal(p.rentang.dari), Sel.Tanggal(p.rentang.sampai))
                    p.isi.map { p.cabang to tanggal + listOf(teks(it.nama), Sel.Uang(it.jumlah), uang(it.harga), null) } +
                        p.belum.map { p.cabang to tanggal + listOf(teks(it.nama), Sel.Uang(it.jumlah), uang(it.harga), teks(r.getString(R.string.ekspor_belum_cocok))) }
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
            lembarCabang(
                R.string.ekspor_harga, R.array.ekspor_kolom_harga,
                harga.map { (c, b, harga) ->
                    // Yang sudah ada harganya berasal dari catatan pengguna, walau bahannya dulu contoh.
                    val ket = if (b.buatan != null) teks(r.getString(R.string.ekspor_buatan)) else contoh.takeIf { b.contoh && harga == null }
                    c to listOf(teks(b.nama), teks(satuanTampil(b.kemasan)), angka(b.isi), teks(satuanTampil(b.takar)), uang(harga?.roundToLong()), angka(b.bersih?.let { (it * 1000).roundToLong() / 10.0 }), ket)
                },
            ),
            if (pindah.isEmpty()) null else lembar(
                R.string.ekspor_pindah, R.array.ekspor_kolom_pindah,
                pindah.map { d ->
                    listOf(
                        waktu(d.saat), teks(namaCabang[d.dari]), teks(namaCabang[d.ke]), teks(d.nama), angka(d.pindah?.jumlah), teks(satuanTampil(d.satuan)), uang(d.pindah?.nilaiRp),
                        d.terima?.takeIf { it.jumlah > 0 }?.let { waktu(it.saat) }, angka(d.terima?.jumlah),
                    )
                },
            ),
            lembarSalinan(r.getString(R.string.ekspor_salinan), r.getString(R.string.ekspor_salinan_ket), salinan.jadiTeks(dibuat)),
        )
    }
}

fun Ekspor.tulisSementara(konteks: Context): File =
    berkasSementara(konteks, namaBerkas).also { f -> f.outputStream().buffered().use { tulisExcel(tabel(konteks.resources), it) } }
