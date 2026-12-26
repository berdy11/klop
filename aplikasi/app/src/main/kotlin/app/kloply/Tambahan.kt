package app.kloply

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import app.kloply.mesin.PesanAntar
import app.kloply.mesin.Rentang
import app.kloply.mesin.rataTakar
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

/**
 * Keterangan di sekitar angka stok: hasil Uji takar, belanja rutin, catatan tim, jejak perubahan, promo, dan pesan antar.
 * Semuanya satu tabel dan satu jalan cadangan. Tidak ada yang mengubah hitungan laporan stok; promo dan pesan antar hanya
 * dipakai Rapor Menu.
 */
sealed interface Tambahan {
    val id: String
    val saat: Instant

    /** Null: berlaku untuk semua cabang. */
    val cabang: String? get() = null

    /** Isi yang khas jenisnya. Yang disimpan dan dikirim adalah [isi]. */
    fun data(): JSONObject

    companion object {
        /** Null bila jenisnya belum dikenal versi ini. */
        fun dari(kunci: String, o: JSONObject): Tambahan? {
            val id = kunci.substringAfter(':')
            val cabang = o.cabang()
            return when (kunci.substringBefore(':')) {
                "uji" -> UjiTakar(
                    id, Instant.ofEpochMilli(o.getLong("saat")), o.getString("menu_id"), o.getString("menu"), o.getString("bahan_id"), o.getString("bahan"),
                    o.getString("satuan"), o.pecahan("resep"), o.getJSONArray("isi").run { (0 until length()).map(::getDouble) }.filter { it > 0 },
                ).takeIf { it.isi.isNotEmpty() }
                "rutin" -> BelanjaRutin(
                    id, Instant.ofEpochMilli(o.getLong("saat")), o.getString("nama"), o.getDouble("jumlah"), o.getString("satuan"), o.getLong("nilai_rp"), cabang,
                ).takeIf { it.jumlah > 0 }
                "tim" -> CatatanTim(
                    id, Instant.ofEpochMilli(o.getLong("saat")), o.getString("bahan_id"), o.getString("isi"), o.kata("foto"), cabang,
                )
                "ubah" -> Perubahan(
                    id, Instant.ofEpochMilli(o.getLong("saat")), o.getString("jenis"), o.getString("nama"),
                    Keadaan.dari(o.getJSONObject("lama")), o.optJSONObject("baru")?.let(Keadaan::dari), cabang,
                )
                "promo" -> Promo(
                    id, Instant.ofEpochMilli(o.getLong("saat")), o.getString("menu_id"),
                    Rentang(LocalDate.parse(o.getString("dari")), LocalDate.parse(o.getString("sampai"))), o.getDouble("porsi"), o.getLong("harga"), cabang,
                ).takeIf { it.porsi > 0 }
                "antar" -> SetelanAntar(
                    Instant.ofEpochMilli(o.getLong("saat")), PesanAntar(o.getDouble("bagian"), o.getDouble("potongan"), o.getDouble("naik")),
                )
                "pantau" -> Dipantau(Instant.ofEpochMilli(o.getLong("saat")), o.getJSONArray("isi").run { (0 until length()).map(::getString) })
                "ganti" -> GantiResep(id, Instant.ofEpochMilli(o.getLong("saat")))
                "cabang" -> Cabang(id, Instant.ofEpochMilli(o.getLong("saat")), o.getString("nama"), if (o.isNull("ditutup")) null else Instant.ofEpochMilli(o.getLong("ditutup")))
                "pindah" -> Pindah(
                    id, Instant.ofEpochMilli(o.getLong("saat")), o.getString("dari"), o.getString("ke"), o.getString("nama"), o.getDouble("jumlah"),
                    o.getString("satuan"), if (o.isNull("nilai_rp")) null else o.getLong("nilai_rp"),
                    o.optJSONObject("harga_mentah")?.run { keys().asSequence().associateWith { getDouble(it) } }.orEmpty().filterValues { it >= 0 },
                ).takeIf { it.jumlah > 0 && it.dari != it.ke }
                "terima" -> Terima(
                    id, Instant.ofEpochMilli(o.getLong("saat")), o.getString("dari"), o.getString("ke"), o.getString("nama"), o.getDouble("jumlah"), o.getString("satuan"),
                ).takeIf { it.jumlah >= 0 && it.dari != it.ke }
                else -> null
            }
        }
    }
}

/** Kunci di tabel dan di cadangan, misalnya "uji:…". */
val Tambahan.kunci: String
    get() = when (this) {
        is UjiTakar -> "uji:$id"
        is BelanjaRutin -> "rutin:$id"
        is CatatanTim -> "tim:$id"
        is Perubahan -> "ubah:$id"
        is Promo -> "promo:$id"
        is SetelanAntar -> "antar:$id"
        is GantiResep -> "ganti:$id"
        is Dipantau -> "pantau:$id"
        is Cabang -> "cabang:$id"
        is Pindah -> "pindah:$id"
        is Terima -> "terima:$id"
    }

/** Jenisnya di cadangan. Yang memuat harga jual dikirim sebagai harga jual, supaya tidak terbaca kepala cabang. */
internal val Tambahan.jenisButir: String
    get() = when (this) {
        is Pindah -> "pindah"
        is Terima -> "terima"
        is Promo, is SetelanAntar -> "harga_jual"
        is Perubahan -> if (jenis == Perubahan.JUAL && (lama.nilaiRp != null || baru?.nilaiRp != null)) "harga_jual" else "setelan"
        else -> "setelan"
    }

/** Kuncinya di cadangan, sama dengan [Butir.kunci]. Kunci pindah dan terima sudah diawali jenisnya. */
internal val Tambahan.kunciButir: String get() = if (this is Pindah || this is Terima) kunci else "$jenisButir:$kunci"

/** Yang disimpan di HP dan dikirim ke server. Cabang pertama tidak ditulis, supaya catatan lama tidak ikut berubah. */
fun Tambahan.isi(): JSONObject = data().apply { cabang?.takeIf { it != Cabang.PERTAMA }?.let { put("cabang", it) } }

internal fun JSONObject.cabang(): String = optString("cabang").ifEmpty { Cabang.PERTAMA }

/**
 * Satu tempat usaha dengan stok dan laporannya sendiri. [id] sama dengan id cabangnya di server, kecuali [PERTAMA]: cabang yang
 * sudah ada sejak usahanya dibuat. Cabang tidak pernah dihapus, hanya ditutup, supaya laporannya tetap bisa dibuka.
 */
data class Cabang(override val id: String, override val saat: Instant, val nama: String, val ditutup: Instant? = null) : Tambahan {
    override fun data(): JSONObject = JSONObject().put("saat", saat.toEpochMilli()).put("nama", nama).put("ditutup", ditutup?.toEpochMilli() ?: JSONObject.NULL)

    companion object {
        const val PERTAMA = "pertama"

        /** Nama di server sebelum pengguna menamainya sendiri. */
        const val NAMA_PERTAMA = "Pusat"
    }
}

/**
 * Bahan yang keluar dari cabang [dari], ditulis oleh cabang itu. [nilaiRp]: harga di cabang asalnya, jadi total semua cabang tidak berubah [D].
 * [hargaMentah]: hanya untuk bahan buatan sendiri, harga satu satuan takar tiap bahan mentahnya di cabang asal, menurut [kunciNama].
 */
data class Pindah(
    override val id: String, override val saat: Instant, val dari: String, val ke: String, val nama: String, val jumlah: Double, val satuan: String, val nilaiRp: Long?,
    val hargaMentah: Map<String, Double> = emptyMap(),
) : Tambahan {
    override val cabang get() = dari

    override fun data(): JSONObject = JSONObject().put("saat", saat.toEpochMilli()).put("dari", dari).put("ke", ke).put("nama", nama).put("jumlah", jumlah)
        .put("satuan", satuan).put("nilai_rp", nilaiRp ?: JSONObject.NULL)
        .apply { if (hargaMentah.isNotEmpty()) put("harga_mentah", JSONObject().also { o -> hargaMentah.toSortedMap().forEach { (k, x) -> o.put(k, x) } }) }
}

/**
 * Yang benar-benar diterima cabang [ke], ditulis oleh cabang itu. [id] sama dengan [Pindah]-nya; tanpa pasangan berarti cabang asalnya
 * belum mencatat. [jumlah] 0: tidak sampai.
 */
data class Terima(
    override val id: String, override val saat: Instant, val dari: String, val ke: String, val nama: String, val jumlah: Double, val satuan: String,
) : Tambahan {
    override val cabang get() = ke

    override fun data(): JSONObject =
        JSONObject().put("saat", saat.toEpochMilli()).put("dari", dari).put("ke", ke).put("nama", nama).put("jumlah", jumlah).put("satuan", satuan)
}

/** Hasil timbang satu bahan untuk beberapa porsi. [resep]: takaran per porsi di resep saat diuji. */
data class UjiTakar(
    override val id: String,
    override val saat: Instant,
    val menuId: String,
    val menu: String,
    val bahanId: String,
    val bahan: String,
    val satuan: String,
    val resep: Double?,
    val isi: List<Double>,
) : Tambahan {
    val rata: Double get() = rataTakar(isi)!!

    override fun data() = JSONObject().put("saat", saat.toEpochMilli()).put("menu_id", menuId).put("menu", menu).put("bahan_id", bahanId).put("bahan", bahan)
        .put("satuan", satuan).put("resep", resep ?: JSONObject.NULL).put("isi", JSONArray(isi))
}

/** Belanja yang sering diulang. [jumlah] dan [nilaiRp] hanya dipakai sebelum ada belanja lain untuk bahan yang sama. */
data class BelanjaRutin(
    override val id: String,
    override val saat: Instant,
    val nama: String,
    val jumlah: Double,
    val satuan: String,
    val nilaiRp: Long,
    override val cabang: String = Cabang.PERTAMA,
) : Tambahan {
    override fun data(): JSONObject = JSONObject().put("saat", saat.toEpochMilli()).put("nama", nama).put("jumlah", jumlah).put("satuan", satuan).put("nilai_rp", nilaiRp)
}

/** Pesan untuk tim tentang satu bahan. [foto]: nama berkas di HP ini; fotonya sendiri tidak ikut dicadangkan. */
data class CatatanTim(override val id: String, override val saat: Instant, val bahanId: String, val isi: String, val foto: String? = null, override val cabang: String = Cabang.PERTAMA) : Tambahan {
    override fun data(): JSONObject = JSONObject().put("saat", saat.toEpochMilli()).put("bahan_id", bahanId).put("isi", isi).put("foto", foto ?: JSONObject.NULL)
}

/** Angka satu catatan pada satu saat. */
data class Keadaan(val jumlah: Double, val satuan: String, val nilaiRp: Long?, val tanggal: LocalDate) {
    fun data(): JSONObject = JSONObject().put("jumlah", jumlah).put("satuan", satuan).put("nilai_rp", nilaiRp ?: JSONObject.NULL).put("tanggal", tanggal.toString())

    companion object {
        fun dari(o: JSONObject) = Keadaan(
            o.getDouble("jumlah"), o.getString("satuan"), if (o.isNull("nilai_rp")) null else o.getLong("nilai_rp"), LocalDate.parse(o.getString("tanggal")),
        )
    }
}

/**
 * Jejak satu catatan yang dibetulkan atau dihapus (01_mekanisme.md §9). [jenis]: kode [JenisCatatan], [HITUNG], [JUAL], [PINDAH], atau [TERIMA].
 * [nama] kosong bila yang berubah satu hitungan atau satu catatan penjualan utuh. [baru] null: dihapus.
 */
data class Perubahan(
    override val id: String,
    override val saat: Instant,
    val jenis: String,
    val nama: String,
    val lama: Keadaan,
    val baru: Keadaan?,
    override val cabang: String = Cabang.PERTAMA,
) : Tambahan {
    override fun data(): JSONObject =
        JSONObject().put("saat", saat.toEpochMilli()).put("jenis", jenis).put("nama", nama).put("lama", lama.data()).put("baru", baru?.data() ?: JSONObject.NULL)

    companion object {
        const val HITUNG = "hitung"
        const val JUAL = "jual"
        const val PINDAH = "pindah"
        const val TERIMA = "terima"
    }
}

/** Porsi satu menu yang terjual dengan harga promo di [rentang]. */
data class Promo(
    override val id: String, override val saat: Instant, val menuId: String, val rentang: Rentang, val porsi: Double, val harga: Long,
    override val cabang: String = Cabang.PERTAMA,
) : Tambahan {
    override fun data(): JSONObject = JSONObject().put("saat", saat.toEpochMilli()).put("menu_id", menuId)
        .put("dari", rentang.dari.toString()).put("sampai", rentang.sampai.toString()).put("porsi", porsi).put("harga", harga)
}

/** Satu untuk seluruh usaha, jadi kuncinya tetap. */
data class SetelanAntar(override val saat: Instant, val isi: PesanAntar) : Tambahan {
    override val id get() = "pesan"
    override fun data(): JSONObject = JSONObject().put("saat", saat.toEpochMilli()).put("bagian", isi.bagian).put("potongan", isi.potongan).put("naik", isi.naik)
}

/** Kapan resep satu menu yang sudah terjual terakhir diganti, supaya Rapor Menu bisa menyebutkannya. [id]: id menunya. */
data class GantiResep(override val id: String, override val saat: Instant) : Tambahan {
    override fun data(): JSONObject = JSONObject().put("saat", saat.toEpochMilli())
}

/** Bahan yang dipilih untuk tetap dipantau di paket Gratis. Satu untuk seluruh usaha, dan ikut cadangan supaya tidak dipilih ulang di HP baru. */
data class Dipantau(override val saat: Instant, val isi: List<String>) : Tambahan {
    override val id get() = "bahan"
    override fun data(): JSONObject = JSONObject().put("saat", saat.toEpochMilli()).put("isi", JSONArray(isi))
}

interface SimpananTambahan {
    fun bacaTambahan(): List<Tambahan>
    fun simpanTambahan(t: Tambahan)
    fun hapusTambahan(kunci: String)
}

/** Semua keterangan tambahan, yang terbaru di atas. Setiap perubahan langsung tersimpan di HP. */
class BukuTambahan(private val simpanan: SimpananTambahan? = null, val cabang: String = Cabang.PERTAMA, private val jam: () -> Instant = Instant::now) {
    private val daftar = mutableStateListOf<Tambahan>().apply { addAll(simpanan?.bacaTambahan().orEmpty().sortedByDescending { it.saat }) }

    /** Semua cabang, untuk dicadangkan. */
    val semua: List<Tambahan> get() = daftar

    /** Milik cabang yang sedang dibuka, dan yang berlaku untuk semua cabang. */
    val isi: List<Tambahan> by derivedStateOf { daftar.filter { it.cabang == null || it.cabang == cabang } }

    /** Mengganti isinya dengan yang sudah tersimpan di basis data. */
    internal fun pasang(baru: List<Tambahan>) {
        daftar.clear()
        daftar.addAll(baru.sortedByDescending { it.saat })
    }

    fun sekarang(): Instant = Instant.ofEpochMilli(jam().toEpochMilli())

    fun idBaru(): String = UUID.randomUUID().toString()

    /** Keterangan yang dibuat di layar selalu milik cabang yang sedang dibuka. */
    private fun milikku(t: Tambahan): Tambahan = when (t) {
        is BelanjaRutin -> t.copy(cabang = cabang)
        is CatatanTim -> t.copy(cabang = cabang)
        is Promo -> t.copy(cabang = cabang)
        else -> t
    }

    fun simpan(baru: Tambahan) {
        val t = milikku(baru)
        simpanan?.simpanTambahan(t)
        daftar.removeAll { it.kunci == t.kunci }
        val di = daftar.indexOfFirst { it.saat <= t.saat }
        if (di < 0) daftar.add(t) else daftar.add(di, t)
    }

    fun hapus(t: Tambahan) {
        simpanan?.hapusTambahan(t.kunci)
        daftar.removeAll { it.kunci == t.kunci }
    }

    /** Dari yang pertama ditambahkan, supaya urutannya tidak berubah-ubah. */
    val rutin: List<BelanjaRutin> get() = isi.filterIsInstance<BelanjaRutin>().asReversed()

    fun rutin(nama: String, satuan: String): BelanjaRutin? = rutin.find { samaNama(it.nama, nama) && it.satuan == satuan }

    fun tim(bahanId: String): List<CatatanTim> = isi.filterIsInstance<CatatanTim>().filter { it.bahanId == bahanId }

    /** Yang terbaru di atas. */
    val perubahan: List<Perubahan> get() = isi.filterIsInstance<Perubahan>()

    val antar: PesanAntar? get() = daftar.firstNotNullOfOrNull { (it as? SetelanAntar)?.isi }
    val dipantau: Dipantau? get() = daftar.firstNotNullOfOrNull { it as? Dipantau }
    val promo: List<Promo> get() = isi.filterIsInstance<Promo>()

    /** Mencatat apa yang berubah. Hasilnya menghapus jejaknya lagi bila perubahannya diurungkan. */
    private fun jejak(isi: List<Perubahan>): () -> Unit {
        isi.forEach(::simpan)
        return { isi.forEach(::hapus) }
    }

    private fun perubahan(jenis: String, nama: String, lama: Keadaan, baru: Keadaan?, cabang: String = this.cabang) =
        Perubahan(idBaru(), sekarang(), jenis, nama, lama, baru, cabang).takeIf { lama != baru }

    fun diubah(lama: Catatan, baru: Catatan?, zona: ZoneId): () -> Unit {
        fun Catatan.keadaan() = Keadaan(jumlah, satuan, nilaiRp, saat.atZone(zona).toLocalDate())
        return jejak(listOfNotNull(perubahan(lama.jenis.kode, lama.nama, lama.keadaan(), baru?.keadaan())))
    }

    /** Hitungan yang dihapus utuh menjadi satu jejak; yang dibetulkan satu jejak per bahan yang angkanya berubah. */
    fun diubah(lama: Hitungan, baru: Hitungan?): () -> Unit {
        if (baru == null) return jejak(listOfNotNull(perubahan(Perubahan.HITUNG, "", Keadaan(lama.isi.size.toDouble(), "bahan", null, lama.sampai), null)))
        val kini = baru.isi.associateBy { it.bahanId }
        return jejak(
            lama.isi.mapNotNull { x ->
                perubahan(
                    Perubahan.HITUNG, x.nama, Keadaan(x.jumlah, x.kemasan, null, lama.sampai),
                    kini[x.bahanId]?.let { Keadaan(it.jumlah, it.kemasan, null, baru.sampai) },
                )
            },
        )
    }

    fun diubah(lama: List<Penjualan>, baru: List<Penjualan>): () -> Unit {
        fun Penjualan.keadaan() = Keadaan(porsi.toDouble(), "porsi", rupiah, rentang.dari)
        return jejak(lama.mapNotNull { l -> perubahan(Perubahan.JUAL, "", l.keadaan(), baru.find { it.rentang.bentrok(l.rentang) }?.keadaan()) })
    }

    /** Jejaknya milik cabang yang mencatatnya, juga bila diubah saat cabang lain sedang dibuka. */
    fun diubah(lama: Pindah, baru: Pindah?, zona: ZoneId): () -> Unit {
        fun Pindah.keadaan() = Keadaan(jumlah, satuan, nilaiRp, saat.atZone(zona).toLocalDate())
        return jejak(listOfNotNull(perubahan(Perubahan.PINDAH, lama.nama, lama.keadaan(), baru?.keadaan(), lama.dari)))
    }

    fun diubah(lama: Terima, baru: Terima?, zona: ZoneId): () -> Unit {
        fun Terima.keadaan() = Keadaan(jumlah, satuan, null, saat.atZone(zona).toLocalDate())
        return jejak(listOfNotNull(perubahan(Perubahan.TERIMA, lama.nama, lama.keadaan(), baru?.keadaan(), lama.ke)))
    }

    /** Semua pemindahan bahan antar cabang, yang terbaru di atas. */
    val semuaPindah: List<DuaSisi> by derivedStateOf { semuaPindah(daftar) }

    val gantiResep: List<GantiResep> get() = daftar.filterIsInstance<GantiResep>()

    /** Hasilnya mengembalikan tanda sebelumnya. */
    fun tandaiResep(menuId: List<String>): () -> Unit {
        val lama = gantiResep.filter { it.id in menuId }
        val baru = menuId.map { GantiResep(it, sekarang()) }
        baru.forEach(::simpan)
        return {
            baru.forEach(::hapus)
            lama.forEach(::simpan)
        }
    }

    /** Uji terakhir untuk tiap menu yang memakai bahan ini. */
    fun uji(bahanId: String): List<UjiTakar> = daftar.filterIsInstance<UjiTakar>().filter { it.bahanId == bahanId }.distinctBy { it.menuId }
}
