package app.kloply

import androidx.annotation.StringRes
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import app.kloply.mesin.BahanResep
import app.kloply.mesin.Modal
import app.kloply.mesin.hitungModal
import app.kloply.mesin.isiPasti
import app.kloply.mesin.kunciHuruf
import app.kloply.mesin.takaranBeli
import java.time.Instant
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

/** [kode] disimpan di basis data. Rapor Menu dihitung per kelompok (01_mekanisme.md §9). */
enum class Kelompok(val kode: String, @param:StringRes val nama: Int) {
    KOPI("kopi", R.string.kelompok_kopi),
    NON_KOPI("non_kopi", R.string.kelompok_non_kopi),
    MAKANAN("makanan", R.string.kelompok_makanan),
    CAMILAN("camilan", R.string.kelompok_camilan),
}

/**
 * Resep sekali masak untuk bahan setengah jadi, misalnya sirup, saus, atau kaldu (01_mekanisme.md §4). [hasil] dalam satuan takar
 * bahan itu, dari sekali timbang. Null: belum diisi.
 */
data class Buatan(val resep: List<IsiResep> = emptyList(), val hasil: Double? = null) {
    /** Sudah bisa ditelusuri sampai ke bahan mentahnya. */
    val lengkap get() = hasil != null && hasil > 0 && resep.any { it.jumlah != null && it.jumlah > 0 }

    fun data(): JSONObject = JSONObject().put("hasil", hasil ?: JSONObject.NULL).put(
        "isi", JSONArray().apply { resep.forEach { put(JSONObject().put("bahan_id", it.bahanId).put("jumlah", it.jumlah ?: JSONObject.NULL)) } },
    )

    companion object {
        fun dari(o: JSONObject) = Buatan(
            o.optJSONArray("isi").semua { r -> IsiResep(r.getString("bahan_id"), r.pecahan("jumlah")?.takeIf { it > 0 }) }, o.pecahan("hasil")?.takeIf { it > 0 },
        )
    }
}

/** Bahan ditakar dalam [takar] (gram) dan dibeli per [kemasan] (pak) yang isinya [isi] satuan takar. */
data class Bahan(
    val id: String,
    val nama: String,
    val takar: String,
    val kemasan: String,
    val isi: Double,
    val harga: Long?,
    val hargaSaat: Instant,
    val contoh: Boolean = false,
    /** Pilihan pengguna di tab Hitung. Null: mengikuti resep, jadi dihitung bila ada menu yang memakainya. */
    val dihitung: Boolean? = null,
    /** Bagian yang terpakai setelah dikupas atau dibersihkan, 0 sampai 1, dari sekali timbang. Null: semuanya terpakai. */
    val bersih: Double? = null,
    /** Satuan lain untuk bahan ini dan isinya dalam [takar]: sendok yang sudah ditimbang, atau kemasan yang dulu dipakai. */
    val ukuran: Map<String, Double> = emptyMap(),
    /** Tempat simpannya, supaya bahan di rak yang sama dihitung berurutan. Null: belum ditentukan. */
    val tempat: String? = null,
    /** Resep masaknya bila dibuat sendiri. Null: dibeli. */
    val buatan: Buatan? = null,
)

data class IsiResep(val bahanId: String, val jumlah: Double?)

data class Menu(
    val id: String,
    val nama: String,
    val kelompok: Kelompok,
    /** Tanpa pajak. Null bila belum diisi. */
    val hargaJual: Long?,
    val resep: List<IsiResep>,
    val urutan: Int,
    val contoh: Boolean = false,
    /** Sudah dihapus dari daftar, tetapi resepnya masih dipakai laporan karena pernah terjual atau dicatat. */
    val arsip: Boolean = false,
    /** Takaran di [resep] untuk sekali buat, yang jadinya sekian porsi. Null: untuk satu porsi. 0: jumlah jadinya belum diisi. */
    val hasil: Double? = null,
) {
    /** Takaran bersih satu porsi. Null bila takaran atau jumlah jadinya belum diisi. */
    fun perPorsi(i: IsiResep): Double? = when {
        i.jumlah == null -> null
        hasil == null -> i.jumlah
        hasil > 0 -> i.jumlah / hasil
        else -> null
    }

    val hasilKosong get() = hasil == 0.0
}

interface SimpananMenu {
    fun bacaBahan(): List<Bahan>
    fun bacaMenu(): List<Menu>
    fun simpanBahan(b: Bahan)
    fun hapusBahan(id: String)
    fun simpanMenu(m: Menu)
    fun hapusMenu(id: String)
}

/** Huruf besar dan spasi ganda tidak membuat nama menjadi berbeda (butir 87). */
fun samaNama(a: String, b: String) = kunciNama(a) == kunciNama(b)

internal fun kunciNama(s: String) = kunciHuruf(s.trim()).replace(Regex("\\s+"), " ")

/** Menu, resep, dan bahan. Setiap perubahan langsung tersimpan di HP. */
class DaftarMenu(
    private val simpanan: SimpananMenu,
    private val catatan: BukuCatatan,
    private val pernahTerjual: (String) -> Boolean = { false },
) {
    private val daftarBahan = mutableStateListOf<Bahan>().apply { addAll(simpanan.bacaBahan()) }
    /** Termasuk yang sudah diarsipkan. */
    private val daftarMenu = mutableStateListOf<Menu>().apply { addAll(simpanan.bacaMenu().sortedBy { it.urutan }) }
    val bahan: List<Bahan> get() = daftarBahan
    val menu: List<Menu> by derivedStateOf { daftarMenu.filter { !it.arsip } }
    val semuaMenu: List<Menu> get() = daftarMenu

    /** Mengganti isinya dengan yang sudah tersimpan di basis data. */
    internal fun pasang(bahan: List<Bahan>, menu: List<Menu>) {
        daftarBahan.clear()
        daftarBahan.addAll(bahan)
        daftarMenu.clear()
        daftarMenu.addAll(menu.sortedBy { it.urutan })
    }

    /** Menu dan resep yang sama, dengan harga dari belanja cabang lain. Hanya untuk dibaca. */
    fun untuk(catatan: BukuCatatan): DaftarMenu {
        val bahan = daftarBahan.toList()
        val menu = daftarMenu.toList()
        return DaftarMenu(
            object : SimpananMenu {
                override fun bacaBahan() = bahan
                override fun bacaMenu() = menu
                override fun simpanBahan(b: Bahan) = error("hanya dibaca")
                override fun hapusBahan(id: String) = error("hanya dibaca")
                override fun simpanMenu(m: Menu) = error("hanya dibaca")
                override fun hapusMenu(id: String) = error("hanya dibaca")
            },
            catatan, pernahTerjual,
        )
    }

    private val diResep: Set<String> by derivedStateOf { bahanMenu(menu) }

    /** Yang perlu dihitung stoknya: bahan di resep, ditambah atau dikurangi pilihan pengguna. */
    val bahanDihitung: List<Bahan> by derivedStateOf { daftarBahan.filter { it.dihitung ?: (it.id in diResep) } }

    fun bahan(id: String) = daftarBahan.find { it.id == id }
    fun menu(id: String) = menu.find { it.id == id }
    fun cariBahan(nama: String) = daftarBahan.find { samaNama(it.nama, nama) }
    fun cariMenu(nama: String) = menu.find { samaNama(it.nama, nama) }

    /** Semua bahan di resep [menu], termasuk bahan mentah di dalam bahan buatan sendiri. */
    fun bahanMenu(menu: List<Menu>): Set<String> = HashSet<String>().also { ke -> menu.forEach { m -> m.resep.forEach { isinya(it.bahanId, ke) } } }

    /** [id] beserta semua yang masuk ke dalamnya. */
    private fun isinya(id: String, ke: MutableSet<String>) {
        if (ke.add(id)) bahan(id)?.buatan?.resep?.forEach { isinya(it.bahanId, ke) }
    }

    /** Yang boleh masuk ke resep masak [b]: bukan dirinya sendiri, dan bukan yang dibuat dari [b]. */
    fun bolehUntuk(b: Bahan): List<Bahan> = daftarBahan.filter { x -> b.id !in HashSet<String>().also { isinya(x.id, it) } }

    /**
     * Bahan mentah dalam satu satuan takar [b], termasuk yang ikut terbuang saat dibersihkan. Null bila [b] dibeli, atau resep
     * masaknya belum lengkap.
     */
    fun mentah(b: Bahan): Map<String, Double>? =
        if (b.buatan?.lengkap == true) HashMap<String, Double>().also { urai(b.id, 1.0, emptySet(), it) } else null

    /** Mengubah takaran bersih satu bahan menjadi yang diambil dari stok, sampai ke bahan mentahnya. */
    private fun urai(id: String, jumlah: Double, lewat: Set<String>, ke: MutableMap<String, Double>) {
        val b = bahan(id)
        val buatan = b?.buatan?.takeIf { it.lengkap && id !in lewat }
        if (buatan == null) ke[id] = (ke[id] ?: 0.0) + takaranBeli(jumlah, b?.bersih ?: 1.0)
        else buatan.resep.forEach { i -> if (i.jumlah != null) urai(i.bahanId, jumlah * i.jumlah / buatan.hasil!!, lewat + id, ke) }
    }

    /** Harga per kemasan. Untuk bahan buatan sendiri: dari bahan mentahnya, atau null bila salah satunya belum ada harganya. */
    fun hargaKemasan(b: Bahan): Double? {
        val isi = mentah(b) ?: return hargaBeli(b)
        var jumlah = 0.0
        for ((id, n) in isi) {
            val x = bahan(id) ?: return null
            jumlah += n * (hargaBeli(x) ?: return null) / x.isi
        }
        return jumlah * b.isi
    }

    /** Harga satu satuan takar tiap bahan mentah di dalam [b], menurut [kunciNama]. Kosong bila [b] dibeli; yang harganya belum diketahui dilewati. */
    fun hargaMentah(b: Bahan): Map<String, Double> =
        mentah(b).orEmpty().keys.mapNotNull(::bahan).mapNotNull { x -> hargaBeli(x)?.let { kunciNama(x.nama) to it / x.isi } }.toMap()

    /** Dari belanja di Catat bila lebih baru daripada harga yang ditulis di resep. */
    private fun hargaBeli(b: Bahan): Double? {
        val beli = catatan.belanjaTerakhir(b.nama, b.kemasan)
        return if (beli != null && (b.harga == null || beli.saat > b.hargaSaat)) beli.nilaiRp!! / beli.jumlah else b.harga?.toDouble()
    }

    /** Modal satu porsi. */
    fun modal(m: Menu): Modal = modal(m.resep.map { it.bahanId to m.perPorsi(it) })

    /** Modal sekali masak. */
    fun modal(b: Buatan): Modal = modal(b.resep.map { it.bahanId to it.jumlah })

    /** Yang ikut terbuang saat dibersihkan masuk ke harganya, supaya takaran di layar tetap sama dengan resepnya. */
    private fun modal(isi: List<Pair<String, Double?>>): Modal {
        val m = hitungModal(
            isi.mapNotNull { (id, n) ->
                bahan(id)?.let { b -> BahanResep(b.nama, n, b.takar, hargaKemasan(b)?.div(b.isi * (b.bersih?.takeIf { mentah(b) == null } ?: 1.0))) }
            },
        )
        if (m !is Modal.HargaKurang) return m
        // Harga bahan buatan sendiri kosong karena bahan mentahnya, jadi itu yang disebut.
        return Modal.HargaKurang(
            m.bahan.flatMap { n -> cariBahan(n)?.let(::mentah)?.keys?.mapNotNull(::bahan)?.filter { hargaBeli(it) == null }?.map { it.nama } ?: listOf(n) }.distinct(),
        )
    }

    /**
     * Bahan yang diambil dari stok untuk satu porsi: takaran bersih dibagi hasil bersihnya, dan bahan buatan sendiri diurai menjadi
     * bahan mentahnya (01_mekanisme.md §4).
     */
    fun takaran(m: Menu): Map<String, Double> = LinkedHashMap<String, Double>().also { ke -> m.resep.forEach { i -> m.perPorsi(i)?.let { urai(i.bahanId, it, emptySet(), ke) } } }

    /** Satuan buatan sendiri yang sudah pernah dipakai, supaya cukup ditulis sekali. */
    val kemasanDipakai: List<String> get() = daftarBahan.map { it.kemasan }.distinct()
    /** Tempat simpan menurut bahan pertamanya di daftar. */
    val tempatDipakai: List<String> get() = bahanDihitung.mapNotNull { it.tempat }.distinct()
    val takarDipakai: List<String> get() = daftarBahan.map { it.takar }.distinct()

    fun tambahMenu(nama: String, kelompok: Kelompok, hargaJual: Long?): Menu =
        Menu(UUID.randomUUID().toString(), nama, kelompok, hargaJual, emptyList(), (daftarMenu.maxOfOrNull { it.urutan } ?: 0) + 1)
            .also(::taruh)

    /** Mengubah menu contoh membuatnya menjadi milik pengguna, jadi tidak ikut terhapus bersama contoh lain. */
    fun ubahMenu(m: Menu) = taruh(m.copy(contoh = false))

    /** Menyimpan apa adanya, juga untuk mengembalikan yang baru dihapus. */
    fun taruh(m: Menu) {
        simpanan.simpanMenu(m)
        val di = daftarMenu.indexOfFirst { it.id == m.id }
        if (di >= 0) {
            daftarMenu[di] = m
        } else {
            val sesudah = daftarMenu.indexOfFirst { it.urutan > m.urutan }
            if (sesudah < 0) daftarMenu.add(m) else daftarMenu.add(sesudah, m)
        }
    }

    /** Menu yang pernah terjual atau dicatat hanya diarsipkan; tanpa resepnya, bahan yang terpakai tampak hilang. */
    fun hapusMenu(m: Menu) {
        if (pernahTerjual(m.id) || catatan.semua.any { it.jenis != JenisCatatan.BELANJA && samaNama(it.nama, m.nama) }) {
            taruh(m.copy(arsip = true))
            return
        }
        simpanan.hapusMenu(m.id)
        daftarMenu.removeAll { it.id == m.id }
    }

    /** Yang ditakar gram dianggap dibeli per kg, ml per liter; bisa diganti saat mengisi harganya. */
    fun tambahBahan(nama: String, takar: String): Bahan {
        val kemasan = when (takar) { "gram" -> "kg"; "ml" -> "liter"; else -> takar }
        return bahanBaru(nama, takar, kemasan, isiPasti(kemasan, takar) ?: 1.0).also(::taruh)
    }

    /** Bahan yang ditulis di tab Hitung: langsung ikut dihitung walau belum ada di resep. */
    fun tambahBahanHitung(nama: String, takar: String, kemasan: String, isi: Double): Bahan =
        bahanBaru(nama, takar, kemasan, isi).copy(dihitung = true).also(::taruh)

    private fun bahanBaru(nama: String, takar: String, kemasan: String, isi: Double) =
        Bahan(UUID.randomUUID().toString(), nama, takar, kemasan, isi, null, Instant.EPOCH)

    /** Mengurungkan bahan yang baru ditulis. Yang keburu dipakai resep tetap ada, hanya tidak ikut dihitung. */
    fun batalTambah(b: Bahan) {
        if (daftarMenu.any { m -> m.resep.any { it.bahanId == b.id } } || b.id in diBuatan) return hitungBahan(b, false)
        simpanan.hapusBahan(b.id)
        daftarBahan.removeAll { it.id == b.id }
    }

    /** Yang masuk ke resep masak bahan lain. */
    private val diBuatan: Set<String> get() = daftarBahan.flatMapTo(HashSet()) { x -> x.buatan?.resep.orEmpty().map { it.bahanId } }

    /** Resep masak [b]. Yang masih kosong sama sekali tidak disimpan, jadi [b] tetap bahan yang dibeli. */
    fun ubahBuatan(b: Bahan, buatan: Buatan?) = taruh(b.copy(buatan = buatan?.takeIf { it.resep.isNotEmpty() || it.hasil != null }, contoh = false))

    /** Pilihan yang sama dengan resepnya tidak disimpan, supaya daftarnya tetap mengikuti resep. */
    fun hitungBahan(b: Bahan, ya: Boolean) = taruh(b.copy(dihitung = ya.takeIf { it != (b.id in diResep) }))

    /** Kemasan yang diganti tetap diingat isinya, supaya belanja lama dengan kemasan itu masih bisa dihitung. */
    fun ubahHarga(b: Bahan, kemasan: String, isi: Double, harga: Long?, bersih: Double? = b.bersih) = taruh(
        b.copy(
            kemasan = kemasan, isi = isi, harga = harga, hargaSaat = Instant.ofEpochMilli(catatan.sekarang().toEpochMilli()), contoh = false, bersih = bersih,
            ukuran = if (kemasan == b.kemasan || b.contoh || isiPasti(b.kemasan, b.takar) != null) b.ukuran - kemasan else b.ukuran - kemasan + (b.kemasan to b.isi),
        ),
    )

    fun taruh(b: Bahan) {
        simpanan.simpanBahan(b)
        val di = daftarBahan.indexOfFirst { it.id == b.id }
        if (di >= 0) daftarBahan[di] = b else daftarBahan.add(b)
    }

    /** Menu contoh yang belum diubah dan belum pernah terjual, jadi belum tentu ada di usahanya. */
    val menuContoh: List<Menu> get() = menu.filter { it.contoh && !pernahTerjual(it.id) }

    /** Bahan contoh yang masih dipakai menu pengguna tetap ada. */
    fun hapusContoh(): () -> Unit {
        val menuContoh = menuContoh
        menuContoh.forEach(::hapusMenu)
        val dipakai = daftarMenu.flatMapTo(HashSet()) { m -> m.resep.map { it.bahanId } } + diBuatan
        val bahanContoh = daftarBahan.filter { it.contoh && it.id !in dipakai && it.dihitung != true }
        bahanContoh.forEach { b ->
            simpanan.hapusBahan(b.id)
            daftarBahan.removeAll { it.id == b.id }
        }
        return {
            bahanContoh.forEach(::taruh)
            menuContoh.forEach(::taruh)
        }
    }

    /** Pilihan di Catat: bahan sendiri, dan untuk bahan terbuang juga menu yang sudah jadi. */
    fun pilihanCatat(belanja: Boolean): List<PilihanCepat> {
        // Yang dibuat sendiri tidak dibeli; yang dibelanjakan bahan mentahnya.
        val bahan = daftarBahan.filter { !belanja || it.buatan?.lengkap != true }.map { PilihanCepat(it.nama, it.kemasan, hargaKemasan(it)) }
        if (belanja) return bahan
        return bahan + menu.map { PilihanCepat(it.nama, "porsi", (modal(it) as? Modal.Ada)?.rp?.toDouble()) }
    }
}
