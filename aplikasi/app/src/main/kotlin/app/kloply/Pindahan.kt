package app.kloply

import app.kloply.mesin.Rentang
import java.time.Instant
import kotlin.math.roundToLong

/** Paling banyak cabang yang buka [D]. */
const val BATAS_CABANG = 3

/** Hitungan dua cabang dianggap satu minggu yang sama bila batasnya berjarak kurang dari ini [D]. */
private const val HARI_SEMINGGU = 7L

/**
 * Satu bahan yang masuk ke cabang yang laporannya disusun, atau keluar dari sana. [lawan]: cabang di ujung lainnya.
 * [hargaMentah]: lihat [Pindah.hargaMentah].
 */
data class BahanPindah(
    val id: String, val saat: Instant, val masuk: Boolean, val nama: String, val jumlah: Double, val satuan: String, val nilaiRp: Long?, val lawan: String,
    val hargaMentah: Map<String, Double> = emptyMap(),
)

/**
 * Yang mengubah stok [cabang]: yang dikirimnya, dan yang benar-benar diterimanya. Yang masih di jalan sudah keluar dari asalnya
 * dan belum masuk ke tujuannya. Yang diterima dinilai dengan harga cabang pengirim, jadi total semua cabang tidak berubah [D].
 */
fun bahanPindah(semua: List<Tambahan>, cabang: String): List<BahanPindah> {
    val kirim = semua.filterIsInstance<Pindah>().associateBy { it.id }
    return semua.mapNotNull { t ->
        when {
            t is Pindah && t.dari == cabang -> BahanPindah(t.id, t.saat, false, t.nama, t.jumlah, t.satuan, t.nilaiRp, t.ke, t.hargaMentah)
            t is Terima && t.ke == cabang && t.jumlah > 0 -> {
                val asal = kirim[t.id]?.takeIf { it.satuan == t.satuan }
                BahanPindah(
                    t.id, t.saat, true, t.nama, t.jumlah, t.satuan, asal?.nilaiRp?.let { (it / asal.jumlah * t.jumlah).roundToLong() }, t.dari,
                    asal?.hargaMentah.orEmpty(),
                )
            }
            else -> null
        }
    }
}

/** Satu pemindahan dari dua sisinya. [pindah] null: cabang asalnya belum mencatat. [terima] null: masih di jalan. */
data class DuaSisi(val pindah: Pindah?, val terima: Terima?) {
    val id get() = pindah?.id ?: terima!!.id
    val saat: Instant get() = pindah?.saat ?: terima!!.saat
    val dari get() = pindah?.dari ?: terima!!.dari
    val ke get() = pindah?.ke ?: terima!!.ke
    val nama get() = pindah?.nama ?: terima!!.nama
    val satuan get() = pindah?.satuan ?: terima!!.satuan
    val jumlah get() = pindah?.jumlah ?: terima!!.jumlah
    val diJalan get() = terima == null

    /** Yang dikirim tetapi tidak diterima. Tidak dibebankan ke cabang mana pun [D]. */
    val kurang: Double get() = if (pindah == null || terima == null || pindah.satuan != terima.satuan) 0.0 else maxOf(pindah.jumlah - terima.jumlah, 0.0)
}

/** Semua pemindahan, yang terbaru di atas. */
fun semuaPindah(semua: List<Tambahan>): List<DuaSisi> {
    val terima = semua.filterIsInstance<Terima>().associateBy { it.id }
    val kirim = semua.filterIsInstance<Pindah>()
    val ada = kirim.mapTo(HashSet()) { it.id }
    return (kirim.map { DuaSisi(it, terima[it.id]) } + terima.values.filter { it.id !in ada }.map { DuaSisi(null, it) }).sortedByDescending { it.saat }
}

/** Bahan hilang dibagi modal bahan yang seharusnya terpakai, supaya cabang besar dan kecil bisa dibandingkan [D]. Null bila belum ada pembandingnya. */
val Laporan.persenHilang: Double?
    get() = bahan.sumOf { it.periode.seharusnya * (it.hasil.hargaRata ?: 0.0) }.takeIf { it > 0 }?.let { hilangRp / it }

/** Satu cabang di halaman Semua cabang. [ikut]: laporannya dari minggu yang sama dengan laporan terbaru, jadi masuk total. */
data class RingkasCabang(val cabang: Cabang, val laporan: Laporan?, val pernahDihitung: Boolean, val ikut: Boolean)

/**
 * Bahan yang terpakai lebih banyak di [dari] dan lebih sedikit di [ke] pada minggu yang sama. Hanya petunjuk: pengguna yang memutuskan.
 * [lebih] dan [kurang] dalam satuan takar, [saat] ada di dalam kedua laporannya.
 */
data class DugaPindah(val bahan: Bahan, val dari: Cabang, val ke: Cabang, val lebih: Double, val kurang: Double, val saat: Instant, val sampai: String) {
    /** Dugaan yang sama tidak ditanyakan lagi setelah dijawab "Bukan pindah bahan". */
    val kunci get() = "${bahan.id}|${dari.id}|${ke.id}|$sampai"
}

data class RingkasSemua(val cabang: List<RingkasCabang>, val duga: List<DugaPindah>) {
    val ikut get() = cabang.filter { it.ikut }
    val totalRp get() = ikut.sumOf { it.laporan!!.hilangRp }

    /** Dari tanggal paling awal sampai paling akhir di laporan yang dijumlah. Null bila belum ada satu pun. */
    val rentang: Rentang? get() = ikut.map { it.laporan!!.sendiri!!.rentang }.takeIf { it.isNotEmpty() }?.let { r -> Rentang(r.minOf { it.dari }, r.maxOf { it.sampai }) }
}

fun ringkasSemua(cabang: List<Cabang>, laporan: Map<String, Laporan?>, pernah: Set<String>, pindah: List<Tambahan>, daftar: DaftarMenu, batasRp: Long, bukan: Set<String>): RingkasSemua {
    val terbaru = laporan.values.mapNotNull { it?.sendiri?.rentang?.sampai }.maxOrNull()
    val isi = cabang.map { c ->
        val l = laporan[c.id]
        RingkasCabang(c, l, c.id in pernah, l != null && l.sendiri!!.rentang.sampai > terbaru!!.minusDays(HARI_SEMINGGU))
    }
    return RingkasSemua(isi, dugaPindah(isi.filter { it.ikut && it.cabang.ditutup == null }, pindah, daftar, batasRp, bukan))
}

private class Beda(val cabang: Cabang, val jumlah: Double, val harga: Double?, val awal: Instant, val akhir: Instant, val sampai: String)

private fun dugaPindah(cabang: List<RingkasCabang>, pindah: List<Tambahan>, daftar: DaftarMenu, batasRp: Long, bukan: Set<String>): List<DugaPindah> {
    val beda = HashMap<String, MutableList<Beda>>()
    cabang.forEach { c ->
        val s = c.laporan!!.sendiri!!
        fun catat(r: RincianBahan, jumlah: Double, harga: Double?) {
            beda.getOrPut(r.akhir.bahanId) { ArrayList() } += Beda(c.cabang, jumlah, harga, r.awal.saat, r.akhir.saat, s.rentang.sampai.toString())
        }
        c.laporan.bahan.forEach { b -> b.rincian?.let { r -> catat(r, r.keTakar(b.hasil.belumJelas), b.hasil.hargaRata?.let { it / r.keTakar(1.0) }) } }
        // Stok yang bertambah tanpa belanja: terpakainya negatif, jadi kurangnya lebih besar lagi dari yang seharusnya.
        s.belumBisa.filter { it.alasan == Alasan.BERTAMBAH }.forEach { b ->
            b.rincian?.let { r -> catat(r, -b.jumlah - r.menu.sumOf { it.jumlah } - r.keluar.sumOf { it.jumlah }, null) }
        }
    }
    return beda.mapNotNull { (id, l) ->
        val bahan = daftar.bahan(id) ?: return@mapNotNull null
        val lebih = l.maxBy { it.jumlah }
        val kurang = l.minBy { it.jumlah }
        val harga = lebih.harga ?: return@mapNotNull null
        val sama = minOf(lebih.jumlah, -kurang.jumlah)
        val saat = minOf(lebih.akhir, kurang.akhir)
        val awal = maxOf(lebih.awal, kurang.awal)
        if (sama <= 0 || sama * harga < batasRp || saat <= awal) return@mapNotNull null
        val tercatat = pindah.any { t ->
            t is Pindah && samaNama(t.nama, bahan.nama) && t.saat > awal && t.saat <= saat && setOf(t.dari, t.ke) == setOf(lebih.cabang.id, kurang.cabang.id)
        }
        DugaPindah(bahan, lebih.cabang, kurang.cabang, lebih.jumlah, -kurang.jumlah, saat, maxOf(lebih.sampai, kurang.sampai)).takeIf { !tercatat && it.kunci !in bukan }
    }.sortedByDescending { minOf(it.lebih, it.kurang) * (it.bahan.harga ?: 0) / it.bahan.isi }
}
