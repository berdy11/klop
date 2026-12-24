package app.kloply

import app.kloply.mesin.AturanStatus
import app.kloply.mesin.Belanja
import app.kloply.mesin.PeriodeBahan
import app.kloply.mesin.Rentang
import app.kloply.mesin.isiPasti
import app.kloply.mesin.jumlah
import app.kloply.mesin.satuanBaca
import app.kloply.mesin.tanggal
import app.kloply.mesin.tanggalRentang
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToLong

/** Kenapa satu bahan belum bisa dibandingkan. Alasannya ditulis, bahannya tidak dihilangkan diam-diam. */
enum class Alasan { BELUM_DUA_KALI, BERTAMBAH, TANPA_PENJUALAN, SATUAN_BEDA, TANPA_HARGA }

/** [jumlah] dalam satuan takar: yang terpakai, atau selisihnya untuk [Alasan.TANPA_HARGA]. */
data class BelumBisa(val nama: String, val alasan: Alasan, val jumlah: Double, val takar: String, val rincian: RincianBahan? = null)

/** Bahan yang terpakai menurut satu menu. [porsi] bisa pecahan bila total penjualannya dibagi rata. */
data class PakaiMenu(val menuId: String, val nama: String, val porsi: Double, val takaran: Double) {
    val jumlah get() = porsi * takaran
}

/** Catatan terbuang atau dipakai sendiri; [jumlah] sudah dalam satuan takar, juga bila yang dicatat adalah menu. */
data class KeluarBahan(val catatan: Catatan, val jumlah: Double)

/** Asal angka satu bahan (01_mekanisme.md §9). Semua jumlah dalam satuan takar; [tulis] membuatnya enak dibaca. */
data class RincianBahan(
    val awal: IsiHitungan,
    val akhir: IsiHitungan,
    val belanja: List<Catatan>,
    val keluar: List<KeluarBahan>,
    val menu: List<PakaiMenu>,
    val takar: String,
    private val bagi: Double,
    val satuan: String,
    /** Ada menu terjual yang resepnya masih contoh. */
    val resepContoh: Boolean,
) {
    fun tulis(x: Double) = jumlah(x / bagi, satuan)

    /** Dua belanja dengan jumlah dan total yang sama dalam 24 jam [D]. */
    val belanjaKembar: Boolean = belanja.sortedBy { it.saat }.groupBy { Triple(it.jumlah, it.satuan, it.nilaiRp) }.values
        .any { l -> l.zipWithNext().any { (a, b) -> Duration.between(a.saat, b.saat) <= Duration.ofHours(24) } }
}

/** Keterangan yang hanya ada di laporan dari data pengguna. */
data class LaporanSendiri(
    val rentang: Rentang,
    val belumBisa: List<BelumBisa>,
    /** Hari tanpa catatan penjualan; bisa tutup, bisa lupa dicatat. */
    val hariKosong: List<LocalDate>,
    /** Menu terjual yang bahannya belum bisa dihitung. */
    val tanpaResep: List<String>,
    /** Ada menu terjual yang resepnya masih contoh. */
    val resepContoh: Boolean,
    /** Ada total beberapa hari yang melewati tanggal hitung, jadi dibagi rata per hari (perkiraan). */
    val dibagiRata: Boolean,
    /** Laporan sebelumnya hanya dibandingkan bila lama harinya hampir sama. */
    val sebelumnya: Long?,
    /** Banyaknya laporan sampai yang ini. */
    val ke: Int,
)

/** Cukup untuk tren dan kebiasaan usaha tanpa menghitung ulang seluruh riwayat [D]. */
private const val BATAS_HITUNGAN = 13

/**
 * Laporan dari dua hitungan terakhir (01_mekanisme.md §2). Resep yang dibetulkan ikut membetulkan laporannya.
 * Null bila belum ada dua hitungan.
 */
fun susunLaporan(
    riwayat: List<Hitungan>,
    catatan: List<Catatan>,
    penjualan: List<Penjualan>,
    daftar: DaftarMenu,
    aturan: AturanStatus = AturanStatus(),
): Laporan? {
    if (riwayat.size < 2) return null
    val data = DataPeriode(catatan, penjualan, daftar, aturan)
    val rasio = HashMap<String, MutableList<Double>>()
    val lalu = ArrayList<Pair<Rentang, Long>>()
    val dipakai = riwayat.takeLast(BATAS_HITUNGAN)
    var hasil: Laporan? = null
    for (i in 1..dipakai.lastIndex) {
        val terakhir = i == dipakai.lastIndex
        val p = data.hitung(dipakai[i - 1], dipakai[i], rasio)
        if (terakhir) {
            hasil = Laporan(
                usaha = "", rentang = tanggalRentang(p.rentang), bahan = p.bahan.map { it.second },
                mingguLalu = lalu.map { (r, rp) -> tanggal(r.sampai) to rp }, cakupan = p.cakupan,
                sendiri = LaporanSendiri(
                    p.rentang, p.belumBisa, p.hariKosong, p.tanpaResep, p.resepContoh, p.dibagiRata,
                    lalu.lastOrNull()?.takeIf { (r, _) ->
                        r.sampai.plusDays(1) == p.rentang.dari && abs(r.lama - p.rentang.lama) <= 1
                    }?.second,
                    riwayat.size - 1,
                ),
            )
        } else if (p.bahan.isNotEmpty()) {
            lalu += p.rentang to p.bahan.sumOf { it.second.hasil.hilangRp ?: 0 }
        }
        p.bahan.forEach { (id, b) -> b.hasil.rasio?.let { rasio.getOrPut(id) { ArrayList() } += it } }
    }
    return hasil
}

private class HasilPeriode(
    val rentang: Rentang,
    val bahan: List<Pair<String, BarisBahan>>,
    val belumBisa: List<BelumBisa>,
    val hariKosong: List<LocalDate>,
    val tanpaResep: List<String>,
    val resepContoh: Boolean,
    val dibagiRata: Boolean,
    val cakupan: Double?,
)

/** Catatan dikelompokkan per nama sekali saja, supaya riwayat panjang tetap ringan. */
private class DataPeriode(
    catatan: List<Catatan>,
    private val penjualan: List<Penjualan>,
    private val daftar: DaftarMenu,
    private val aturan: AturanStatus,
) {
    private val belanja = catatan.filter { it.jenis == JenisCatatan.BELANJA }.groupBy { kunciNama(it.nama) }
    private val keluar = catatan.filter { it.jenis != JenisCatatan.BELANJA }.groupBy { kunciNama(it.nama) }
    private val menu = daftar.semuaMenu.associateBy { it.id }

    /** Takaran per porsi: id menu → id bahan → jumlah. */
    private val takaran = menu.mapValues { (_, m) -> m.resep.mapNotNull { r -> r.jumlah?.let { r.bahanId to it } }.toMap() }
    private val namaBahan = daftar.bahan.mapTo(HashSet()) { kunciNama(it.nama) }

    /** Menu yang dicatat terbuang atau dipakai sendiri. Yang masih ada di daftar didahulukan dari arsip bernama sama. */
    private val keluarMenu: List<Pair<String, List<Catatan>>> = daftar.semuaMenu.sortedBy { it.arsip }
        .distinctBy { kunciNama(it.nama) }
        .mapNotNull { m -> kunciNama(m.nama).takeIf { it !in namaBahan }?.let(keluar::get)?.let { m.id to it } }

    fun hitung(a: Hitungan, b: Hitungan, rasio: Map<String, List<Double>>): HasilPeriode {
        val rentang = Rentang(a.sampai.plusDays(1), b.sampai)
        val porsi = HashMap<String, Double>()
        val nama = HashMap<String, String>()
        val tercatat = HashSet<LocalDate>()
        var dibagi = false
        penjualan.forEach { p ->
            val hari = p.rentang.irisan(rentang)
            if (hari == 0L) return@forEach
            if (hari < p.rentang.lama) dibagi = true
            tercatat += p.rentang.hari
            p.isi.forEach { t ->
                porsi[t.menuId] = (porsi[t.menuId] ?: 0.0) + t.jumlah * hari.toDouble() / p.rentang.lama
                nama[t.menuId] = t.nama
            }
        }
        val laku = porsi.filterValues { it > 0 }.keys
        val awal = a.isi.associateBy { it.bahanId }
        val akhir = b.isi.associateBy { it.bahanId }
        val siap = ArrayList<Pair<String, BarisBahan>>()
        val belum = ArrayList<BelumBisa>()
        (daftar.bahanDipakai.map { it.id } + akhir.keys.filter { it in awal }).distinct().forEach { id ->
            val x = awal[id]
            val y = akhir[id]
            if (x == null || y == null) {
                daftar.bahan(id)?.let { belum += BelumBisa(it.nama, Alasan.BELUM_DUA_KALI, 0.0, it.takar) }
            } else {
                when (val h = satuBahan(x, y, porsi, rasio[id].orEmpty())) {
                    is BarisBahan -> siap += id to h
                    is BelumBisa -> belum += h
                }
            }
        }

        val biaya = siap.sumOf { (_, s) -> s.hasil.sebenarnya * (s.hasil.hargaRata ?: 0.0) }
        // Bahan yang tidak dibandingkan dinilai dari belanjanya atau dari resep menu terjual, mana yang lebih besar.
        val dibandingkan = siap.map { kunciNama(it.second.nama) }.toSet()
        val dibeli = belanja.filterKeys { it !in dibandingkan }
            .mapValues { (_, l) -> l.filter { di(it.saat, a.saat, b.saat) }.sumOf { it.nilaiRp ?: 0 }.toDouble() }
        val menurutResep = daftar.bahan.filter { kunciNama(it.nama) !in dibandingkan }.associate { x ->
            val terpakai = porsi.entries.sumOf { (id, n) -> (takaran[id]?.get(x.id) ?: 0.0) * n }
            kunciNama(x.nama) to terpakai * (daftar.hargaKemasan(x) ?: 0.0) / x.isi
        }
        val lain = (dibeli.keys + menurutResep.keys).sumOf { maxOf(dibeli[it] ?: 0.0, menurutResep[it] ?: 0.0) }
        return HasilPeriode(
            rentang, siap, belum,
            if (porsi.isEmpty()) emptyList() else rentang.hari.filter { it !in tercatat },
            laku.filter { takaran[it].isNullOrEmpty() }.map { menu[it]?.nama ?: nama.getValue(it) }.sorted(),
            laku.any { menu[it]?.contoh == true }, dibagi,
            if (biaya + lain > 0) biaya / (biaya + lain) else null,
        )
    }

    private fun di(saat: Instant, dari: Instant, sampai: Instant) = saat > dari && saat <= sampai

    /** [BarisBahan] bila bisa dibandingkan, [BelumBisa] bila tidak. */
    private fun satuBahan(x: IsiHitungan, y: IsiHitungan, porsi: Map<String, Double>, riwayat: List<Double>): Any {
        val b = daftar.bahan(y.bahanId)
        val namaIni = b?.nama ?: y.nama
        val kunci = kunciNama(namaIni)
        fun isiSatuan(satuan: String): Double? = when (satuan) {
            y.kemasan -> y.isi
            x.kemasan -> x.isi
            b?.kemasan -> b?.isi
            else -> isiPasti(satuan, y.takar)
        }
        fun List<Catatan>?.masa() = orEmpty().filter { di(it.saat, x.saat, y.saat) }

        val beli = belanja[kunci].masa()
        val langsung = keluar[kunci].masa()
        if ((beli + langsung).any { isiSatuan(it.satuan) == null }) return BelumBisa(namaIni, Alasan.SATUAN_BEDA, 0.0, y.takar)

        val dipakaiKeluar = langsung.map { KeluarBahan(it, it.jumlah * isiSatuan(it.satuan)!!) } +
            keluarMenu.flatMap { (id, l) -> takaran[id]?.get(y.bahanId)?.let { t -> l.masa().map { KeluarBahan(it, it.jumlah * t) } }.orEmpty() }
        val (buang, sendiri) = dipakaiKeluar.partition { it.catatan.jenis.terbuang }
        val terbuang = buang.sumOf { it.jumlah }
        val dikeluarkan = sendiri.sumOf { it.jumlah }

        val dibeli = beli.sumOf { it.jumlah * isiSatuan(it.satuan)!! }
        val terpakai = x.takaran + dibeli - y.takaran
        // Menu yang jumlahnya kosong berarti tidak tahu, bukan nol: tanpa catatan apa pun, bahannya tidak dibandingkan.
        val resep = porsi.mapNotNull { (id, n) -> takaran[id]?.get(y.bahanId)?.let { PakaiMenu(id, menu.getValue(id).nama, n, it) } }
            .sortedByDescending { it.jumlah }
        val seharusnya = resep.sumOf { it.jumlah }
        val (bagi, satuan) = satuanBaca(maxOf(terpakai, seharusnya), y.takar)
        val rincian = RincianBahan(
            x, y, beli, dipakaiKeluar, resep, y.takar, bagi, satuan, resep.any { it.porsi > 0 && menu.getValue(it.menuId).contoh },
        )
        if (terpakai < 0) return BelumBisa(namaIni, Alasan.BERTAMBAH, -terpakai, y.takar, rincian)
        if (resep.isEmpty()) return BelumBisa(namaIni, Alasan.TANPA_PENJUALAN, terpakai, y.takar, rincian)

        val rpBeli = beli.sumOf { it.nilaiRp ?: 0 }
        val harga = x.harga?.div(x.isi)
            ?: (rpBeli / dibeli).takeIf { dibeli > 0 && rpBeli > 0 }
            ?: b?.let { daftar.hargaKemasan(it)?.div(it.isi) }
            ?: return BelumBisa(namaIni, Alasan.TANPA_HARGA, terpakai - seharusnya - dikeluarkan, y.takar, rincian)
        return BarisBahan(
            namaIni, satuan,
            PeriodeBahan(
                stokAwal = x.takaran / bagi, hargaStokAwal = harga * bagi,
                belanja = beli.map { c ->
                    val jumlah = c.jumlah * isiSatuan(c.satuan)!!
                    Belanja(jumlah / bagi, c.nilaiRp ?: (jumlah * harga).roundToLong())
                },
                stokAkhir = y.takaran / bagi, seharusnya = seharusnya / bagi,
                dikeluarkan = dikeluarkan / bagi, terbuang = terbuang / bagi,
            ),
            riwayat, rincian, aturan,
        )
    }
}
