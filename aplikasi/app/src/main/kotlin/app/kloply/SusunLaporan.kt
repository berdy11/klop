package app.kloply

import app.kloply.mesin.AturanStatus
import app.kloply.mesin.Belanja
import app.kloply.mesin.PeriodeBahan
import app.kloply.mesin.Rentang
import app.kloply.mesin.TerbuangTercatat
import app.kloply.mesin.isiPasti
import app.kloply.mesin.jumlah
import app.kloply.mesin.kunciKasir
import app.kloply.mesin.lonjakanTerbuang
import app.kloply.mesin.satuanBaca
import app.kloply.mesin.tanggalRentang
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToLong

/** Kenapa satu bahan belum bisa dibandingkan. Alasannya ditulis, bahannya tidak dihilangkan diam-diam. */
enum class Alasan { BELUM_DUA_KALI, WADAH_BELUM, BERTAMBAH, TANPA_RESEP, TANPA_PENJUALAN, SATUAN_BEDA, TANPA_HARGA }

/**
 * [jumlah] dalam satuan takar: yang terpakai, atau selisihnya untuk [Alasan.TANPA_HARGA]. [karena]: bahan buatan sendiri yang
 * menjadi sebabnya, untuk [Alasan.WADAH_BELUM].
 */
data class BelumBisa(
    val nama: String, val alasan: Alasan, val jumlah: Double, val takar: String, val rincian: RincianBahan? = null, val karena: String? = null,
)

/** Bahan yang terpakai menurut satu menu. [porsi] bisa pecahan bila total penjualannya dibagi rata. */
data class PakaiMenu(val menuId: String, val nama: String, val porsi: Double, val takaran: Double) {
    val jumlah get() = porsi * takaran
}

/** Catatan terbuang atau dipakai sendiri; [jumlah] sudah dalam satuan takar, juga bila yang dicatat adalah menu. */
data class KeluarBahan(val catatan: Catatan, val jumlah: Double)

/** Bahan yang dipindah dari atau ke cabang lain; [jumlah] sudah dalam satuan takar. */
data class JumlahPindah(val pindah: BahanPindah, val jumlah: Double)

/** Bahan mentah yang ada di dalam bahan buatan sendiri saat stok dihitung, misalnya gula aren di dalam sirup. Dalam satuan takar. */
data class DiWadah(val nama: String, val awal: Double, val akhir: Double)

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
    val diWadah: List<DiWadah> = emptyList(),
    val pindah: List<JumlahPindah> = emptyList(),
    /** Yang dikembalikan ke pemasok. */
    val retur: List<Catatan> = emptyList(),
) {
    fun tulis(x: Double) = jumlah(x / bagi, satuan)

    /** Dari satuan baca ke satuan takar. */
    fun keTakar(x: Double) = x * bagi

    /** Yang masuk dari cabang lain, atau yang keluar ke sana. */
    fun pindah(masuk: Boolean) = pindah.filter { it.pindah.masuk == masuk }

    /** Dua belanja dengan jumlah dan total yang sama dalam 24 jam [D]. */
    val belanjaKembar: Boolean = belanja.sortedBy { it.saat }.groupBy { Triple(it.jumlah, it.satuan, it.nilaiRp) }.values
        .any { l -> l.zipWithNext().any { (a, b) -> Duration.between(a.saat, b.saat) <= Duration.ofHours(24) } }
}

/** Bahan hilang di satu laporan, untuk grafiknya. */
data class TitikTren(val rentang: Rentang, val rp: Long)

/** Letak satu laporan di antara laporan lain, untuk grafik, pembanding, dan pilihan periodenya. */
interface WaktuLaporan {
    val rentang: Rentang

    /** Banyaknya laporan yang digabung: 1, atau lebih bila pengguna memilih periode yang panjang. */
    val banyak: Int

    /** Laporan paling baru, yang juga tertulis di kepala Beranda. */
    val terbaru: Boolean

    /** Dari yang terlama. Laporan yang belum punya hasil dilewati. */
    val tren: List<TitikTren>

    /** Bahan hilang di sejumlah laporan sebelumnya, sebanyak [banyak]. Hanya terisi bila lama harinya hampir sama. */
    val sebelumnya: Long?
}

data class WaktuContoh(
    override val rentang: Rentang, override val banyak: Int, override val terbaru: Boolean, override val tren: List<TitikTren>, override val sebelumnya: Long?,
) : WaktuLaporan

/** Keterangan yang hanya ada di laporan dari data pengguna. */
data class LaporanSendiri(
    override val rentang: Rentang,
    override val banyak: Int,
    override val terbaru: Boolean,
    override val tren: List<TitikTren>,
    val belumBisa: List<BelumBisa>,
    /** Hari tanpa catatan penjualan; bisa tutup, bisa lupa dicatat. */
    val hariKosong: List<LocalDate>,
    /** Menu terjual yang bahannya belum bisa dihitung. */
    val tanpaResep: List<String>,
    /** Nama di laporan kasir yang belum dicocokkan ke menu, jadi penjualannya belum ikut. */
    val belumCocok: List<String>,
    /** Ada menu terjual yang resepnya masih contoh. */
    val resepContoh: Boolean,
    /** Ada total beberapa hari yang melewati tanggal hitung, jadi dibagi rata per hari (perkiraan). */
    val dibagiRata: Boolean,
    override val sebelumnya: Long?,
    /** Banyaknya laporan sampai yang ini. */
    val ke: Int,
    /** Tambahan menu di laporan kasir, misalnya "Extra shot", yang bahannya tidak ikut dihitung. */
    val ekstra: List<String> = emptyList(),
    /** Dari hitungan singkat setelah stok awal: baru sebagian bahan, dan hanya sehari atau dua hari. */
    val angkaAwal: Boolean = false,
) : WaktuLaporan

/** Cukup untuk tren dan kebiasaan usaha tanpa menghitung ulang seluruh riwayat [D]. */
private const val BATAS_TREN = 12

/** Semua periode laporan, dari yang terlama: selalu dari hitung stok ke hitung stok berikutnya (butir 81). */
fun periodeLaporan(riwayat: List<Hitungan>): List<Rentang> = antarHitungan(untukLaporan(riwayat))

private fun antarHitungan(riwayat: List<Hitungan>) = riwayat.zipWithNext { a, b -> Rentang(a.sampai.plusDays(1), b.sampai) }

/** Hitungan singkat hanya dipakai selama menjadi yang terakhir ([hitunganCepat]). */
private fun untukLaporan(riwayat: List<Hitungan>): List<Hitungan> =
    if (riwayat.size > 2) hitunganCepat(riwayat)?.let { riwayat - it } ?: riwayat else riwayat

/**
 * Laporan dari dua hitungan terakhir (01_mekanisme.md §2). Resep yang dibetulkan ikut membetulkan laporannya.
 * [pilihan] adalah satu periode lama atau beberapa periode berurutan. Gabungannya dihitung dari stok awal periode pertama ke
 * stok akhir periode terakhir, jadi bahan yang terlewat di tengah tetap terhitung dan salah hitung di tengah saling menutup.
 * Null bila belum ada dua hitungan, atau bila periodenya sudah tidak ada.
 */
fun susunLaporan(
    semuaHitungan: List<Hitungan>,
    catatan: List<Catatan>,
    penjualan: List<Penjualan>,
    daftar: DaftarMenu,
    aturan: AturanStatus = AturanStatus(),
    pilihan: Rentang? = null,
    /** Nama di laporan kasir yang sengaja diabaikan pengguna. */
    diabaikan: (String) -> Boolean = { false },
    /** Bahan yang dipantau di paket ini. Null: semuanya. Semua laporan memakai daftar yang sama, supaya angkanya bisa dibandingkan. */
    dipantau: Set<String>? = null,
    /** Hari terlama yang ditampilkan di grafik. Null: semuanya. */
    sejak: LocalDate? = null,
    /** Bahan yang masuk dari cabang lain dan yang keluar ke sana ([bahanPindah]). */
    pindah: List<BahanPindah> = emptyList(),
): Laporan? {
    val riwayat = untukLaporan(semuaHitungan)
    val periode = antarHitungan(riwayat)
    val awal = if (pilihan == null) periode.lastIndex else periode.indexOfFirst { it.dari == pilihan.dari }
    val akhir = if (pilihan == null) periode.lastIndex else periode.indexOfFirst { it.sampai == pilihan.sampai }
    if (awal < 0 || akhir < awal) return null
    val banyak = akhir - awal + 1
    val data = DataPeriode(catatan, penjualan, daftar, aturan, diabaikan, dipantau, pindah)

    // Grafiknya tetap sampai laporan terbaru selama periodenya masih di dalamnya; yang lebih lama digeser ke periode itu.
    val trenAkhir = if (awal > periode.lastIndex - BATAS_TREN) periode.lastIndex else akhir
    val trenAwal = minOf(awal, trenAkhir - BATAS_TREN + 1).coerceAtLeast(0)
    // Kebiasaan bahan selalu dari laporan-laporan sebelum periode ini, supaya laporan lama tidak berubah statusnya.
    val biasa = (awal - BATAS_TREN + 1).coerceAtLeast(0) until awal
    val rasio = HashMap<String, MutableList<Double>>()
    val terbuang = HashMap<String, MutableList<TerbuangTercatat>>()
    val tren = ArrayList<TitikTren>()
    for (i in minOf(trenAwal, biasa.first)..trenAkhir) {
        val p = data.hitung(riwayat[i], riwayat[i + 1], emptyMap())
        if (i >= trenAwal && p.bahan.isNotEmpty() && (sejak == null || i == trenAkhir || p.rentang.sampai >= sejak)) tren += TitikTren(p.rentang, p.hilangRp)
        if (i in biasa) p.bahan.forEach { (id, b) ->
            b.hasil.rasio?.let { rasio.getOrPut(id) { ArrayList() } += it }
            terbuang.getOrPut(id) { ArrayList() } += TerbuangTercatat(b.hasil.sudahJelasRp ?: 0, p.rentang.lama)
        }
    }

    val p = data.hitung(riwayat[awal], riwayat[akhir + 1], rasio, banyak)
    val banding = if (awal < banyak) null else data.hitung(riwayat[awal - banyak], riwayat[awal], emptyMap(), banyak)
    return Laporan(
        usaha = "", rentang = tanggalRentang(p.rentang), bahan = p.bahan.map { (id, b) ->
            val biasanya = lonjakanTerbuang(TerbuangTercatat(b.hasil.sudahJelasRp ?: 0, p.rentang.lama), terbuang[id].orEmpty(), b.aturan.batasRp)
            if (biasanya == null) b else b.copy(terbuangBiasa = biasanya)
        }, cakupan = p.cakupan,
        sendiri = LaporanSendiri(
            p.rentang, banyak, banyak == 1 && akhir == periode.lastIndex, tren, p.belumBisa, p.hariKosong, p.tanpaResep, p.belumCocok, p.resepContoh, p.dibagiRata,
            banding?.takeIf { it.bahan.isNotEmpty() && abs(it.rentang.lama - p.rentang.lama) <= banyak }?.hilangRp,
            awal + 1, p.ekstra, semuaHitungan.size == 2 && hitunganCepat(semuaHitungan) != null,
        ),
    )
}

private class HasilPeriode(
    val rentang: Rentang,
    val bahan: List<Pair<String, BarisBahan>>,
    val belumBisa: List<BelumBisa>,
    val hariKosong: List<LocalDate>,
    val tanpaResep: List<String>,
    val belumCocok: List<String>,
    val ekstra: List<String>,
    val resepContoh: Boolean,
    val dibagiRata: Boolean,
    val cakupan: Double?,
) {
    val hilangRp get() = bahan.sumOf { it.second.hasil.hilangRp ?: 0 }
}

/** Catatan dikelompokkan per nama sekali saja, supaya riwayat panjang tetap ringan. */
private class DataPeriode(
    catatan: List<Catatan>,
    private val penjualan: List<Penjualan>,
    private val daftar: DaftarMenu,
    private val aturan: AturanStatus,
    private val diabaikan: (String) -> Boolean,
    private val dipantau: Set<String>?,
    pindah: List<BahanPindah>,
) {
    private val pindah = pindah.groupBy { kunciNama(it.nama) }
    private val belanja = catatan.filter { it.jenis == JenisCatatan.BELANJA }.groupBy { kunciNama(it.nama) }
    private val retur = catatan.filter { it.jenis == JenisCatatan.RETUR }.groupBy { kunciNama(it.nama) }
    private val keluar = catatan.filter { !it.jenis.pemasok }.groupBy { kunciNama(it.nama) }
    private val menu = daftar.semuaMenu.associateBy { it.id }

    /** Yang diambil dari stok per porsi: id menu → id bahan → jumlah. */
    private val takaran = menu.mapValues { (_, m) -> daftar.takaran(m) }
    private val namaMenu = daftar.menu.mapTo(HashSet()) { kunciKasir(it.nama) }
    private val namaBahan = daftar.bahan.mapTo(HashSet()) { kunciNama(it.nama) }
    private val adaResep = daftar.bahanMenu(daftar.semuaMenu)

    /** Bahan buatan sendiri dan bahan mentah di dalam satu satuan takarnya. Selisihnya ditelusuri ke bahan mentah (01_mekanisme.md §4). */
    private val buatan: Map<String, Pair<Bahan, Map<String, Double>>> = daftar.bahan.mapNotNull { b -> daftar.mentah(b)?.let { b.id to (b to it) } }.toMap()

    /** Menu yang dicatat terbuang atau dipakai sendiri. Yang masih ada di daftar didahulukan dari arsip bernama sama. */
    private val keluarMenu: List<Pair<String, List<Catatan>>> = daftar.semuaMenu.sortedBy { it.arsip }
        .distinctBy { kunciNama(it.nama) }
        .mapNotNull { m -> kunciNama(m.nama).takeIf { it !in namaBahan }?.let(keluar::get)?.let { m.id to it } }

    /** [banyak] laporan yang digabung menaikkan batas rupiahnya sebanyak itu juga [D]. */
    fun hitung(a: Hitungan, b: Hitungan, rasio: Map<String, List<Double>>, banyak: Int = 1): HasilPeriode {
        val batas = if (banyak == 1) aturan else aturan.copy(batasRp = aturan.batasRp * banyak)
        val rentang = Rentang(a.sampai.plusDays(1), b.sampai)
        val porsi = HashMap<String, Double>()
        val nama = HashMap<String, String>()
        val tercatat = HashSet<LocalDate>()
        val belumCocok = LinkedHashMap<String, String>()
        val ekstra = LinkedHashMap<String, String>()
        var dibagi = false
        penjualan.forEach { p ->
            val hari = p.rentang.irisan(rentang)
            if (hari == 0L) return@forEach
            if (hari < p.rentang.lama) dibagi = true
            tercatat += p.rentang.hari
            p.ekstra.forEach { if (kunciKasir(it) !in namaMenu) ekstra.putIfAbsent(kunciKasir(it), it) }
            p.belum.forEach { if (!diabaikan(it.nama)) belumCocok.putIfAbsent(kunciKasir(it.nama), it.nama) }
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
        (daftar.bahanDihitung.map { it.id } + akhir.keys.filter { it in awal }).distinct().filter { dipantau == null || it in dipantau }.forEach { id ->
            val x = awal[id]
            val y = akhir[id]
            // Wadah yang baru sekali dihitung membuat bahan mentahnya tampak hilang atau bertambah, padahal hanya berpindah.
            val wadah = buatan.filterValues { (_, isi) -> id in isi }
            val sekali = wadah.keys.firstOrNull { (it in awal) != (it in akhir) }
            if (x == null || y == null) {
                daftar.bahan(id)?.let { belum += BelumBisa(it.nama, Alasan.BELUM_DUA_KALI, 0.0, it.takar) }
            } else if (sekali != null) {
                belum += BelumBisa(daftar.bahan(id)?.nama ?: y.nama, Alasan.WADAH_BELUM, 0.0, y.takar, karena = wadah.getValue(sekali).first.nama)
            } else if (id !in buatan) {
                when (val h = satuBahan(x, y, porsi, rasio[id].orEmpty(), batas, wadah.values.map { (b, isi) -> Wadah(b, isi.getValue(id), awal[b.id], akhir[b.id]) })) {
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
            belumCocok.values.toList(), ekstra.values.toList(),
            laku.any { menu[it]?.contoh == true }, dibagi,
            if (biaya + lain > 0) biaya / (biaya + lain) else null,
        )
    }

    private fun di(saat: Instant, dari: Instant, sampai: Instant) = saat > dari && saat <= sampai

    /** Satu bahan buatan sendiri dan [per], bahan mentah di dalam satu satuan takarnya. */
    private class Wadah(val b: Bahan, val per: Double, val awal: IsiHitungan?, val akhir: IsiHitungan?)

    /** Isi satu [satuan] di catatan, menurut kemasan saat dihitung, kemasan sekarang, lalu satuan yang pernah ditimbang. */
    private fun isiSatuan(satuan: String, takar: String, x: IsiHitungan?, y: IsiHitungan?, b: Bahan?): Double? = when (satuan) {
        y?.kemasan -> y?.isi
        x?.kemasan -> x?.isi
        b?.kemasan -> b?.isi
        in b?.ukuran.orEmpty() -> b?.ukuran?.get(satuan)
        else -> isiPasti(satuan, takar)
    }

    /** [BarisBahan] bila bisa dibandingkan, [BelumBisa] bila tidak. */
    private fun satuBahan(
        x: IsiHitungan, y: IsiHitungan, porsi: Map<String, Double>, riwayat: List<Double>, batas: AturanStatus, wadah: List<Wadah>,
    ): Any {
        val b = daftar.bahan(y.bahanId)
        val namaIni = b?.nama ?: y.nama
        val kunci = kunciNama(namaIni)
        fun isiSatuan(satuan: String) = isiSatuan(satuan, y.takar, x, y, b)
        fun List<Catatan>?.masa() = orEmpty().filter { di(it.saat, x.saat, y.saat) }

        val beli = belanja[kunci].masa()
        val langsung = keluar[kunci].masa()
        val kembali = retur[kunci].masa()
        if ((beli + langsung + kembali).any { isiSatuan(it.satuan) == null }) return BelumBisa(namaIni, Alasan.SATUAN_BEDA, 0.0, y.takar)

        val pindahIni = pindah[kunci].orEmpty().filter { di(it.saat, x.saat, y.saat) }
        if (pindahIni.any { isiSatuan(it.satuan) == null }) return BelumBisa(namaIni, Alasan.SATUAN_BEDA, 0.0, y.takar)
        // Sirup yang dipindah membawa gula arennya, dengan harga gula aren di cabang asalnya. Bila itu tidak tercatat, memakai harga di cabang ini.
        val pindahWadah = wadah.flatMap { d ->
            pindah[kunciNama(d.b.nama)].orEmpty().filter { di(it.saat, x.saat, y.saat) }.map { p ->
                val n = p.jumlah * d.per * (isiSatuan(p.satuan, d.b.takar, d.awal, d.akhir, d.b) ?: return BelumBisa(namaIni, Alasan.SATUAN_BEDA, 0.0, y.takar))
                JumlahPindah(p.copy(nilaiRp = p.hargaMentah[kunci]?.let { (it * n).roundToLong() }), n)
            }
        }
        val dipindah = pindahIni.map { JumlahPindah(it, it.jumlah * isiSatuan(it.satuan)!!) } + pindahWadah
        val (masuk, pergi) = dipindah.partition { it.pindah.masuk }

        // Bahan buatan sendiri yang terbuang atau dipakai sendiri ikut membawa bahan mentahnya.
        val lewatWadah = wadah.flatMap { d ->
            keluar[kunciNama(d.b.nama)].masa().map { c ->
                KeluarBahan(c, c.jumlah * d.per * (isiSatuan(c.satuan, d.b.takar, d.awal, d.akhir, d.b) ?: return BelumBisa(namaIni, Alasan.SATUAN_BEDA, 0.0, y.takar)))
            }
        }
        val diWadah = wadah.mapNotNull { d ->
            if (d.awal == null || d.akhir == null) null else DiWadah(d.b.nama, d.awal.takaran * d.per, d.akhir.takaran * d.per)
        }.filter { it.awal > 0 || it.akhir > 0 }
        val stokAwal = x.takaran + diWadah.sumOf { it.awal }
        val stokAkhir = y.takaran + diWadah.sumOf { it.akhir }

        val dipakaiKeluar = langsung.map { KeluarBahan(it, it.jumlah * isiSatuan(it.satuan)!!) } + lewatWadah +
            keluarMenu.flatMap { (id, l) -> takaran[id]?.get(y.bahanId)?.let { t -> l.masa().map { KeluarBahan(it, it.jumlah * t) } }.orEmpty() }
        val (buang, sendiri) = dipakaiKeluar.partition { it.catatan.jenis.terbuang }
        val terbuang = buang.sumOf { it.jumlah }
        val dikeluarkan = sendiri.sumOf { it.jumlah }

        val dibeli = beli.sumOf { it.jumlah * isiSatuan(it.satuan)!! }
        val dikembalikan = kembali.sumOf { it.jumlah * isiSatuan(it.satuan)!! }
        val terpakai = stokAwal + dibeli + masuk.sumOf { it.jumlah } - pergi.sumOf { it.jumlah } - dikembalikan - stokAkhir
        // Menu yang jumlahnya kosong berarti tidak tahu, bukan nol: tanpa catatan apa pun, bahannya tidak dibandingkan.
        val resep = porsi.mapNotNull { (id, n) -> takaran[id]?.get(y.bahanId)?.let { PakaiMenu(id, menu.getValue(id).nama, n, it) } }
            .sortedByDescending { it.jumlah }
        val seharusnya = resep.sumOf { it.jumlah }
        val (bagi, satuan) = satuanBaca(maxOf(terpakai, seharusnya), y.takar)
        val rincian = RincianBahan(
            x, y, beli, dipakaiKeluar, resep, y.takar, bagi, satuan, resep.any { it.porsi > 0 && menu.getValue(it.menuId).contoh }, diWadah, dipindah, kembali,
        )
        if (terpakai < 0) return BelumBisa(namaIni, Alasan.BERTAMBAH, -terpakai, y.takar, rincian)
        if (y.bahanId !in adaResep) return BelumBisa(namaIni, Alasan.TANPA_RESEP, terpakai, y.takar, rincian)
        if (resep.isEmpty()) return BelumBisa(namaIni, Alasan.TANPA_PENJUALAN, terpakai, y.takar, rincian)

        val rpBeli = beli.sumOf { it.nilaiRp ?: 0 }
        val harga = x.harga?.div(x.isi)
            ?: (rpBeli / dibeli).takeIf { dibeli > 0 && rpBeli > 0 }
            ?: masuk.filter { it.pindah.nilaiRp != null && it.jumlah > 0 }.takeIf { it.isNotEmpty() }?.let { l -> l.sumOf { it.pindah.nilaiRp!! } / l.sumOf { it.jumlah } }
            ?: b?.let { daftar.hargaKemasan(it)?.div(it.isi) }
            ?: return BelumBisa(namaIni, Alasan.TANPA_HARGA, terpakai - seharusnya - dikeluarkan, y.takar, rincian)
        return BarisBahan(
            namaIni, satuan,
            PeriodeBahan(
                stokAwal = stokAwal / bagi, hargaStokAwal = harga * bagi,
                belanja = beli.map { c ->
                    val jumlah = c.jumlah * isiSatuan(c.satuan)!!
                    Belanja(jumlah / bagi, c.nilaiRp ?: (jumlah * harga).roundToLong())
                },
                stokAkhir = stokAkhir / bagi, seharusnya = seharusnya / bagi,
                dikeluarkan = dikeluarkan / bagi, terbuang = terbuang / bagi,
                retur = dikembalikan / bagi,
                transferMasuk = masuk.sumOf { it.jumlah } / bagi, transferKeluar = pergi.sumOf { it.jumlah } / bagi,
                transferMasukRp = masuk.takeIf { it.isNotEmpty() }?.sumOf { it.pindah.nilaiRp?.toDouble() ?: (it.jumlah * harga) },
            ),
            riwayat, rincian, batas,
        )
    }
}
