package app.kloply

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.kloply.mesin.Negara
import app.kloply.mesin.Modal
import java.time.Instant
import java.time.LocalTime

/** [kode] disimpan di HP. */
enum class JenisUsaha(val kode: String, @param:StringRes val nama: Int, @param:StringRes val isi: Int, @param:DrawableRes val ikon: Int) {
    KOPI("kopi", R.string.jenis_kopi, R.string.jenis_kopi_isi, R.drawable.ic_kopi),
    KAFE("kafe", R.string.jenis_kafe, R.string.jenis_kafe_isi, R.drawable.ic_toko),
    RESTO("resto", R.string.jenis_resto, R.string.jenis_resto_isi, R.drawable.ic_api),
    BAKERI("bakeri", R.string.jenis_bakeri, R.string.jenis_bakeri_isi, R.drawable.ic_kotak),
    LAIN("lain", R.string.jenis_lain, R.string.jenis_lain_isi, R.drawable.ic_tambah),
}

/** Urutan persiapan (01_mekanisme.md §11). [HASIL] bukan langkah isian. */
enum class LangkahSetup {
    USAHA, JUAL, RESEP, HARGA, HASIL;

    val nomor get() = minOf(ordinal + 1, BANYAK)

    companion object { const val BANYAK = 4 }
}

/**
 * Isian persiapan. Setiap ketikan langsung tersimpan, jadi persiapannya bisa ditunda dan dilanjutkan
 * dari tempat yang sama (butir 56).
 */
class SetupAwal(private val simpanan: SimpananDraf, /** Kode negara menurut HP ini, untuk usaha yang baru dibuat. */ private val tebakan: () -> String? = { null }) {
    private var isi by mutableStateOf(simpanan.baca())

    init {
        app.kloply.mesin.negara = negaraDari(isi)
    }

    /** Semua isian, untuk dicadangkan. */
    val semua: Map<String, String> get() = isi

    /** Isian yang berubah di HP lain. Perkenalan yang sudah dilewati di HP ini tidak diulang. */
    internal fun pasang(baru: Map<String, String>) {
        val jadi = baru - "kenal" + isi.filterKeys { it == "kenal" }
        if (jadi == isi) return
        isi = jadi
        simpanan.tulis(jadi)
        app.kloply.mesin.negara = negaraDari(jadi)
    }

    /** Menentukan mata uang, tanda baca angka, dan jamnya. Menggantinya lewat [gantiNegara], yang menjaga uang lama. */
    var negara: Negara
        get() = negaraDari(isi)
        internal set(v) {
            tulis(KUNCI_NEGARA, v.kode)
            app.kloply.mesin.negara = v
        }

    private fun tulis(kunci: String, nilai: String?) {
        isi = if (nilai.isNullOrEmpty()) isi - kunci else isi + (kunci to nilai)
        simpanan.tulis(isi)
    }

    /** Layar perkenalan sudah dilewati. */
    var kenal: Boolean
        get() = isi["kenal"] != null
        set(v) = tulis("kenal", if (v) "1" else null)

    var jenis: JenisUsaha?
        get() = JenisUsaha.entries.find { it.kode == isi["jenis"] }
        set(v) = tulis("jenis", v?.kode)

    /** Ditulis sendiri bila [jenis] adalah [JenisUsaha.LAIN]. */
    var jenisLain: String
        get() = isi["jenis_lain"].orEmpty()
        set(v) = tulis("jenis_lain", v)

    var nama: String
        get() = isi["nama"].orEmpty()
        set(v) = tulis("nama", v.take(60))

    /** Jam hitung stok; null bila belum dipilih. */
    var jam: LocalTime?
        get() = isi["jam"]?.let(LocalTime::parse)
        set(v) = tulis("jam", v?.toString())

    /** Ajakan mengisi nama dan jam di Beranda sudah ditolak, jadi tidak ditanyakan lagi. */
    var tanpaLengkap: Boolean
        get() = isi["tanpa_lengkap"] != null
        set(v) = tulis("tanpa_lengkap", if (v) "1" else null)

    /** Ajakan membuat akun di Beranda sudah ditolak. Akunnya tetap ada di Lainnya. */
    var tanpaAkun: Boolean
        get() = isi["tanpa_akun"] != null
        set(v) = tulis("tanpa_akun", if (v) "1" else null)

    var langkah: LangkahSetup
        get() = LangkahSetup.entries.find { it.name == isi["langkah"] } ?: LangkahSetup.USAHA
        set(v) = tulis("langkah", v.name)

    /** Persiapan ditutup dengan "Nanti". */
    var ditunda: Boolean
        get() = isi["ditunda"] != null
        set(v) = tulis("ditunda", if (v) "1" else null)

    var selesai: Boolean
        get() = isi["selesai"] != null
        set(v) = tulis("selesai", if (v) "1" else null)

    /** Null sebelum memilih; true bila penjualannya memang belum pernah dicatat. */
    var tanpaPenjualan: Boolean?
        get() = isi["tanpa_jual"]?.toBoolean()
        set(v) = tulis("tanpa_jual", v?.toString())

    /** Penjualan yang disimpan dari persiapan, supaya langkahnya bisa dibuka lagi tanpa mencatat dua kali. */
    var jualId: String?
        get() = isi["jual_id"]
        set(v) = tulis("jual_id", v)

    /** Menu yang resepnya diisi lebih dulu; null berarti dipilihkan. */
    var menuId: String?
        get() = isi["menu_id"]
        set(v) = tulis("menu_id", v)

    /** Jenis yang menu contohnya sedang terpasang. */
    var terpasang: String?
        get() = isi["terpasang"]
        private set(v) = tulis("terpasang", v)

    /** Persiapan belum selesai, tetapi langkah pertamanya sudah. */
    val berjalan get() = !selesai && terpasang != null

    /** Yang sudah memakai aplikasi sebelum ada persiapan tidak disuruh mengulang dari awal. */
    fun sesuaikan(u: Usaha) {
        if (selesai || jenis != null) return
        if (u.buku.isi.isNotEmpty() || u.jual.isi.isNotEmpty() || u.riwayat.isi.isNotEmpty() || u.daftar.semuaMenu.any { !it.contoh }) {
            kenal = true
            selesai = true
            return
        }
        // Hanya untuk usaha yang benar-benar baru; yang lama tetap rupiah walau HP-nya sedang di luar negeri.
        if (isi.keys.none { it != "kenal" && it != KUNCI_NEGARA }) tebakNegara()
    }

    private fun tebakNegara() {
        if (isi[KUNCI_NEGARA] == null) tebakan()?.let(Negara::dari)?.let { negara = it }
    }

    /**
     * Menu contoh mengikuti jenis usaha. Contoh lama yang belum disentuh diganti; menu yang sudah diubah
     * atau sudah ada penjualannya tetap (03_audit_bagaimana_jika.md).
     */
    fun pasangContoh(daftar: DaftarMenu) {
        val j = jenis ?: return
        if (terpasang == j.kode) return
        daftar.hapusContoh()
        val (menu, bahan) = contohUsaha(j)
        // Contoh lama yang sudah dipakai menu sendiri tidak ditimpa, walau namanya masih dalam bahasa sebelumnya.
        val id = bahan.associate { b -> b.id to (daftar.cariBahan(b.nama) ?: daftar.bahan(b.id) ?: b.also(daftar::taruh)).id }
        menu.filter { m -> daftar.semuaMenu.none { it.id == m.id } && daftar.cariMenu(m.nama) == null }.forEach { m ->
            val urutan = (daftar.semuaMenu.maxOfOrNull { it.urutan } ?: 0) + 1
            daftar.taruh(m.copy(urutan = urutan, resep = m.resep.map { it.copy(bahanId = id.getValue(it.bahanId)) }))
        }
        menuId = null
        terpasang = j.kode
    }

    /**
     * Mengganti jenis usaha dari Lainnya. Menu contoh ikut berganti hanya bila masih ada yang belum disentuh, atau persiapannya
     * belum selesai dan menunya masih kosong; menu buatan pengguna tidak pernah ikut. Hasilnya mengembalikan semuanya
     * seperti semula.
     */
    fun gantiJenis(baru: JenisUsaha, tulisan: String, daftar: DaftarMenu): () -> Unit {
        val lama = listOf("jenis", "jenis_lain", "menu_id", "terpasang").associateWith { isi[it] }
        val pasang = baru.kode != terpasang && (daftar.menuContoh.isNotEmpty() || !selesai && daftar.menu.isEmpty())
        val contohLama = if (pasang) daftar.hapusContoh() else null
        jenis = baru
        jenisLain = if (baru == JenisUsaha.LAIN) tulisan.trim() else ""
        terpasang = if (pasang) null else baru.kode
        if (pasang) pasangContoh(daftar)
        return {
            if (contohLama != null) {
                daftar.hapusContoh()
                contohLama()
            }
            lama.forEach { (k, v) -> tulis(k, v) }
        }
    }

    /** Melanjutkan yang ditunda. Penjualan yang sementara itu dicatat dari tab Catat ikut dipakai, tidak diminta lagi. */
    fun lanjutkan(u: Usaha) {
        ditunda = false
        if (penjualan(u) != null) return
        jualId = u.jual.isi.firstOrNull()?.id
        if (jualId != null) tanpaPenjualan = false
    }

    /** Penjualan dari file atau catatan menggantikan langkah mengetik; lanjutnya ke resep menu yang paling laris. */
    fun pakaiJual(u: Usaha, baru: List<Penjualan>) {
        tanpaPenjualan = false
        jualId = baru.maxByOrNull { it.porsi }?.id
        if (!berjalan) return
        menuId = null
        menuId = menu(u)?.id
        langkah = LangkahSetup.RESEP
    }

    fun penjualan(u: Usaha): Penjualan? = jualId?.let { id -> u.jual.isi.find { it.id == id } }

    /** Menu untuk langkah resep: yang dipilih, lalu yang paling laris dan sudah ada bahannya, lalu yang paling laris. */
    fun menu(u: Usaha): Menu? {
        menuId?.let(u.daftar::menu)?.let { return it }
        val laku = penjualan(u)?.isi.orEmpty().filter { it.jumlah > 0 }.sortedByDescending { it.jumlah }.mapNotNull { u.daftar.menu(it.menuId) }
        val calon = laku.ifEmpty { u.daftar.menu }
        return calon.firstOrNull { u.daftar.modal(it) != Modal.BelumAda } ?: calon.firstOrNull { it.resep.isNotEmpty() } ?: calon.firstOrNull()
    }
}

/**
 * Menu dan bahan contoh per jenis usaha, tanpa harga: harga belanja dan harga jual selalu diisi pengguna,
 * supaya angka contoh tidak terbaca sebagai hasil usahanya. Takaran hanya ada untuk kopi dan ditandai
 * perkiraan; jenis lain belum ada sumbernya, jadi takarannya kosong.
 */
fun contohUsaha(j: JenisUsaha): Pair<List<Menu>, List<Bahan>> {
    fun kopi(vararg urutan: Int) = Contoh.menu.filter { it.urutan in urutan }.map { it.copy(hargaJual = null) }

    fun bahan(id: String, nama: String, takar: String, kemasan: String, isi: Double) =
        Bahan("contoh-$id", nama, takar, kemasan, isi, null, Instant.EPOCH, contoh = true)

    fun menu(id: String, nama: String, kelompok: Kelompok, vararg resep: String) =
        Menu("contoh-$id", nama, kelompok, null, resep.map { IsiResep("contoh-$it", null) }, 0, contoh = true)

    val menu = when (j) {
        JenisUsaha.KOPI -> kopi(1, 2, 3, 4, 5, 8, 9)
        JenisUsaha.KAFE -> kopi(1, 2, 3, 10) + menu("kentang", menurutBahasa("Kentang goreng", "French fries"), Kelompok.CAMILAN)
        JenisUsaha.RESTO -> listOf(
            menu("nasi-ayam", menurutBahasa("Nasi ayam goreng", "Fried chicken rice"), Kelompok.MAKANAN, "ayam", "beras", "minyak"),
            menu("nasi-telur", menurutBahasa("Nasi telur balado", "Balado egg rice"), Kelompok.MAKANAN),
            menu("nasi-rendang", menurutBahasa("Nasi rendang", "Rendang rice"), Kelompok.MAKANAN),
            menu("kangkung", menurutBahasa("Tumis kangkung", "Stir-fried water spinach"), Kelompok.MAKANAN),
            menu("es-teh", menurutBahasa("Es teh manis", "Sweet iced tea"), Kelompok.NON_KOPI),
        )
        JenisUsaha.BAKERI -> listOf(
            menu("roti-cokelat", menurutBahasa("Roti cokelat", "Chocolate bun"), Kelompok.MAKANAN, "terigu", "gula", "mentega", "telur"),
            menu("donat", menurutBahasa("Donat gula", "Sugar donut"), Kelompok.MAKANAN),
            menu("roti-sobek", menurutBahasa("Roti sobek", "Pull-apart bread"), Kelompok.MAKANAN),
            menu("roti-tawar", menurutBahasa("Roti tawar", "White bread"), Kelompok.MAKANAN),
            menu("bolu", menurutBahasa("Bolu pandan", "Pandan sponge cake"), Kelompok.MAKANAN),
        )
        JenisUsaha.LAIN -> emptyList()
    }
    val semua = Contoh.bahan.map { it.copy(harga = null) } + listOf(
        bahan("ayam", menurutBahasa("Ayam", "Chicken"), "potong", "potong", 1.0), bahan("beras", menurutBahasa("Beras", "Rice"), "gram", "kg", 1000.0),
        bahan("minyak", menurutBahasa("Minyak goreng", "Cooking oil"), "ml", "liter", 1000.0), bahan("terigu", menurutBahasa("Tepung terigu", "Wheat flour"), "gram", "kg", 1000.0),
        bahan("gula", menurutBahasa("Gula pasir", "Sugar"), "gram", "kg", 1000.0), bahan("mentega", menurutBahasa("Mentega", "Butter"), "gram", "kg", 1000.0),
        bahan("telur", menurutBahasa("Telur", "Eggs"), "butir", "butir", 1.0),
    )
    val dipakai = menu.flatMap { m -> m.resep.map { it.bahanId } }.toSet()
    return menu to semua.filter { it.id in dipakai }
}
