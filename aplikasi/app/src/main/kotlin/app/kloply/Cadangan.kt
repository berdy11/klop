package app.kloply

import android.database.SQLException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

/** Yang sudah diterima server untuk satu butir. [versi] bertambah setiap kiriman, supaya isi yang kembali ke semula tetap terkirim.
 * [cabang] dan [ke] diingat supaya kabar penghapusannya sampai di cabang yang sama. */
data class Tanda(val sidik: String, val versi: Int, val cabang: String? = null, val ke: String? = null)

/**
 * Cadangan yang sudah ada di akun. [terakhir] null bila waktunya belum sempat dibaca. [cabang]: id cabang yang dipegang akun ini di
 * usaha orang lain; null berarti usahanya sendiri.
 */
data class CadanganAda(val id: String, val nama: String, val terakhir: Instant?, val cabang: String? = null, val namaCabang: String? = null)

/** Salinan catatan cabang yang sudah dihapus dari HP ini. [hilang]: catatan yang belum sempat terkirim. */
data class SalinanDilepas(val usaha: String, val cabang: String, val hilang: Int)

enum class KeadaanCadangan {
    /** Tidak ada yang menunggu. */
    BERES,
    MENGIRIM,

    /** Belum tersambung; dicoba lagi sendiri. */
    MENUNGGU,

    /** Tersambung, tetapi ditolak server. */
    MASALAH,

    /** Akunnya sudah punya cadangan, jadi pengguna memilih dulu yang dipakai. */
    MEMILIH,
}

/** Hasil menyambungkan catatan di HP ini dengan akun yang baru masuk. */
enum class HasilSambung { DICADANGKAN, DIKEMBALIKAN, MEMILIH, TERTUNDA }

/**
 * Cadangan otomatis: setiap yang berubah dikirim sebagai kejadian baru, dan server tidak pernah menimpa yang lama
 * (server/usaha/README.md). HP tetap sumber pertama; tanpa internet, semuanya menunggu di sini.
 * Isi HP hanya diganti oleh [kembalikan].
 */
class Cadangan(
    val akun: Akun,
    private val simpanan: SimpananDraf,
    private val basis: BasisData,
    private val setup: SimpananDraf,
    private val setelan: Setelan,
    /** Isian yang tertunda di HP ini, dikosongkan saat isinya diganti cadangan. */
    private val kosongkanDraf: () -> Unit = {},
    private val latar: CoroutineDispatcher = Dispatchers.IO,
    val jam: () -> Instant = Instant::now,
) {
    private var ingatan by mutableStateOf(simpanan.baca())
    private val antre = Mutex()

    var keadaan by mutableStateOf(KeadaanCadangan.BERES)
        private set

    /** Banyaknya perubahan yang belum sampai di server. */
    var tertunda by mutableIntStateOf(0)
        private set
    var pilihan by mutableStateOf<List<CadanganAda>>(emptyList())
        private set

    /** Bertambah setiap isi HP diganti cadangan, supaya semua layar membaca ulang. */
    var dikembalikan by mutableIntStateOf(0)
        private set

    /** Nama usaha yang baru dikembalikan, untuk dikabarkan satu kali. */
    var kabar by mutableStateOf<String?>(null)

    /** Terakhir kali semua perubahan sampai di server. */
    val terakhir: Instant? get() = if (tersambung) ingatan["terakhir"]?.toLongOrNull()?.let(Instant::ofEpochMilli) else null

    /** Catatan di HP ini sudah punya tempat di akun yang sedang masuk. */
    private val tersambung get() = ingatan["siap"] != null && ingatan["orang"] == akun.orang

    /** Id usaha di server, setelah catatannya punya tempat di sana. */
    val tempat: String? get() = if (tersambung) ingatan["usaha"] else null

    /** Id cabang di server yang dipegang akun ini di usaha orang lain. Null berarti pemilik. */
    val kepala: String? get() = ingatan["kepala"]

    val namaKepala: String? get() = ingatan["nama_cabang"]

    /** Dikabarkan sampai dibaca, juga setelah aplikasinya ditutup. */
    val dilepas: SalinanDilepas? get() = ingatan["lepas"]?.let { SalinanDilepas(it, ingatan["lepas_cabang"].orEmpty(), ingatan["lepas_hilang"]?.toIntOrNull() ?: 0) }

    fun idServer(cabang: String): String? = if (cabang == Cabang.PERTAMA) ingatan["cabang"] else cabang

    fun sudahDibaca() = ingat(ingatan - setOf("lepas", "lepas_cabang", "lepas_hilang"))

    private fun ingat(baru: Map<String, String>) {
        ingatan = baru
        simpanan.tulis(baru)
    }

    /** Dipanggil setelah kodenya cocok. Cadangan langsung dikembalikan hanya bila HP ini masih kosong. */
    suspend fun setelahMasuk(isi: IsiCadangan): HasilSambung {
        antre.lock()
        try {
            if (tersambung) return HasilSambung.DICADANGKAN
            // Catatan cabang milik akun sebelumnya tidak ikut ke akun ini.
            val kosong = kepala != null && lepaskan(isi)
            val ada = cari() ?: return HasilSambung.TERTUNDA
            if (ada.isEmpty()) return HasilSambung.DICADANGKAN
            if (ada.size == 1 && (kosong || !isi.milikSendiri)) {
                return if (ambil(ada.single()) == null) HasilSambung.DIKEMBALIKAN else HasilSambung.TERTUNDA
            }
            tawarkan(ada)
            return HasilSambung.MEMILIH
        } finally {
            antre.unlock()
        }
    }

    /** Mengirim semua yang berubah sejak kiriman terakhir. */
    suspend fun selaraskan(isi: IsiCadangan) {
        // Yang sedang berjalan akan disusul oleh pemanggilnya sendiri.
        if (!akun.masuk || keadaan == KeadaanCadangan.MEMILIH || !antre.tryLock()) return
        try {
            if (kepala != null && !(tersambung && masihKepala(isi))) {
                if (!tersambung) lepaskan(isi)
                return
            }
            if (!tersambung) {
                val ada = cari()
                if (ada == null) return
                if (ada.isNotEmpty()) return tawarkan(ada)
                if (!isi.milikSendiri && isi.namaUsaha.isEmpty()) {
                    keadaan = KeadaanCadangan.BERES
                    return
                }
                if (!buat(isi.namaUsaha)) return
            }
            kirim(isi)
        } finally {
            antre.unlock()
        }
    }

    /** Mengikuti setiap perubahan [isi] selama aplikasinya hidup. Perubahan yang berdekatan dikirim sekali jalan. */
    suspend fun ikuti(isi: () -> IsiCadangan) = snapshotFlow { if (akun.masuk) tersambung to isi() else null }.conflate().collect { ada ->
        if (ada == null) return@collect
        delay(JEDA_KIRIM)
        do {
            selaraskan(isi())
            val ulangi = keadaan == KeadaanCadangan.MENUNGGU && akun.masuk
            if (ulangi) delay(JEDA_ULANG)
        } while (ulangi)
    }

    private fun gagal(j: Jawaban) {
        keadaan = if (j.kode == 0 || j.kode == 408 || j.kode == 429) KeadaanCadangan.MENUNGGU else KeadaanCadangan.MASALAH
    }

    /** Usaha milik akun ini yang sudah ada isinya. Null bila gagal. */
    private suspend fun cari(): List<CadanganAda>? {
        val j = akun.panggil("GET", "/rest/v1/usaha?select=id,nama,urut&pemilik=eq.${akun.orang}&urut=gt.0&order=dibuat.desc")
        val daftar = j.larik()
        if (daftar == null) {
            gagal(j)
            return null
        }
        val dipegang = akun.cabangDipegang()
        if (dipegang.gagal != null) {
            gagal(dipegang.gagal)
            return null
        }
        return daftar.map { CadanganAda(it.getString("id"), it.getString("nama"), null) } + dipegang.isi
    }

    private suspend fun tawarkan(ada: List<CadanganAda>) {
        pilihan = ada.map { c ->
            val j = akun.panggil("GET", "/rest/v1/kejadian?select=diterima&usaha_id=eq.${c.id}&order=urut.desc&limit=1")
            c.copy(terakhir = j.larik()?.firstOrNull()?.let { OffsetDateTime.parse(it.getString("diterima")).toInstant() })
        }
        keadaan = KeadaanCadangan.MEMILIH
    }

    /** Tempat baru di akun ini. Id-nya diingat sebelum dikirim, jadi mengulang tidak membuat dua usaha. */
    private suspend fun buat(nama: String): Boolean {
        if (ingatan["usaha"] == null || ingatan["orang"] != akun.orang) {
            withContext(latar) { basis.kosongkanTanda() }
            ingat(
                mapOf("orang" to akun.orang.orEmpty(), "hp" to acak(), "usaha" to acak(), "cabang" to acak(), "nama" to nama.ifEmpty { NAMA_SEMENTARA }),
            )
        }
        val j = akun.panggil(
            "POST", "/rest/v1/rpc/usaha_buat",
            JSONObject().put("id", ingatan["usaha"]).put("nama", ingatan["nama"]).put("cabang_id", ingatan["cabang"]).put("cabang_nama", CABANG_PERTAMA)
                .toString(),
        )
        // 23505: kiriman sebelumnya sudah diterima, hanya jawabannya yang tidak sampai.
        if (!j.beres && j.galat != "23505") {
            gagal(j)
            return false
        }
        ingat(ingatan + ("siap" to "1"))
        return true
    }

    private suspend fun kirim(isi: IsiCadangan) {
        val hp = ingatan.getValue("hp")
        val kiriman = perluKirim(isi, hp)
        tertunda = kiriman.size
        if (kiriman.isEmpty() && !namaBerubah(isi)) {
            keadaan = KeadaanCadangan.BERES
            return
        }
        keadaan = KeadaanCadangan.MENGIRIM
        kiriman.chunked(SEKALI_KIRIM).forEach { bagian ->
            val daftar = JSONArray()
            bagian.forEach { daftar.put(it.json(ingatan.getValue("cabang"))) }
            val j = akun.panggil("POST", "/rest/v1/rpc/kejadian_kirim", JSONObject().put("usaha", ingatan["usaha"]).put("daftar", daftar).toString())
            if (!j.beres) return gagal(j)
            withContext(latar) { basis.simpanTanda(bagian.associate { it.kunci to it.tanda }) }
            tertunda -= bagian.size
        }
        if (namaBerubah(isi)) {
            val j = akun.panggil("POST", "/rest/v1/rpc/usaha_nama", JSONObject().put("usaha", ingatan["usaha"]).put("nama", isi.namaUsaha).toString())
            if (!j.beres) return gagal(j)
            ingat(ingatan + ("nama" to isi.namaUsaha))
        }
        ingat(ingatan + ("terakhir" to jam().toEpochMilli().toString()))
        keadaan = KeadaanCadangan.BERES
    }

    /** Menu, resep, dan setelan usaha hanya dikirim pemilik; dari kepala cabang ditolak server bersama catatan lainnya. */
    private suspend fun perluKirim(isi: IsiCadangan, hp: String): List<Kiriman> = withContext(latar) {
        susun(isi, basis.bacaTanda(), hp, jam()).filter { kepala == null || it.milikCabang }
    }

    private fun namaBerubah(isi: IsiCadangan) = kepala == null && isi.namaUsaha.isNotEmpty() && isi.namaUsaha != ingatan["nama"]

    /** Memakai salah satu cadangan. Catatan yang ada di HP ini diganti. */
    suspend fun kembalikan(c: CadanganAda): Gangguan? {
        antre.lock()
        try {
            return ambil(c)
        } finally {
            antre.unlock()
        }
    }

    /** Tetap memakai catatan di HP ini, di tempat yang baru; isinya dikirim oleh [ikuti]. Cadangan lama tidak disentuh. False bila gagal. */
    suspend fun pakaiHpIni(isi: IsiCadangan): Boolean {
        antre.lock()
        try {
            if (!buat(isi.namaUsaha)) {
                keadaan = KeadaanCadangan.MEMILIH
                return false
            }
            pilihan = emptyList()
            keadaan = KeadaanCadangan.BERES
            return true
        } finally {
            antre.unlock()
        }
    }

    private suspend fun ambil(c: CadanganAda): Gangguan? {
        val orang = akun.orang ?: return Gangguan.SESI
        // Yang tertua, walau sudah ditutup: catatannya ditulis tanpa id cabang ([Cabang.PERTAMA]).
        val cabang = akun.panggil("GET", "/rest/v1/cabang?select=id&usaha_id=eq.${c.id}&order=dibuat,id&limit=1")
        val cabangId = (cabang.larik() ?: return cabang.gangguan() ?: Gangguan.SERVER).firstOrNull()?.getString("id") ?: return Gangguan.SERVER
        val data = LinkedHashMap<String, JSONObject>()
        var urut = 0L
        while (true) {
            val j = akun.panggil("GET", "/rest/v1/kejadian?select=urut,isi&usaha_id=eq.${c.id}&urut=gt.$urut&order=urut&limit=$SEKALI_AMBIL")
            val halaman = j.larik() ?: return j.gangguan() ?: Gangguan.SERVER
            if (halaman.isEmpty()) break
            halaman.forEach { k ->
                val isi = k.getJSONObject("isi")
                val kunci = isi.optString("kunci")
                val baru = isi.optJSONObject("data")
                if (baru == null) data.remove(kunci) else data[kunci] = baru
            }
            urut = halaman.last().getLong("urut")
        }
        val isi = IsiCadangan.dari(data)
        // Mulai dari sini tidak boleh berhenti di tengah: catatan, persiapan, dan tandanya berganti bersama.
        return withContext(NonCancellable) {
            try {
                withContext(latar) { basis.gantiSemua(isi, isi.butir().associate { it.kunci to Tanda(it.sidik, 0, it.cabang, it.ke) }) }
            } catch (_: SQLException) {
                // Isi HP tetap seperti semula.
                return@withContext Gangguan.SERVER
            }
            kosongkanDraf()
            setup.tulis(isi.setup + ("kenal" to "1"))
            setelan.batasRp = isi.batasRp
            setelan.cabang = if (c.cabang == null || c.cabang == cabangId) Cabang.PERTAMA else c.cabang
            ingat(
                mapOf(
                    "orang" to orang, "hp" to acak(), "usaha" to c.id, "cabang" to cabangId, "nama" to c.nama, "siap" to "1",
                    "terakhir" to jam().toEpochMilli().toString(),
                ) + if (c.cabang == null) emptyMap() else mapOf("kepala" to c.cabang, "nama_cabang" to c.namaCabang.orEmpty()),
            )
            pilihan = emptyList()
            tertunda = 0
            keadaan = KeadaanCadangan.BERES
            kabar = c.nama
            dikembalikan++
            null
        }
    }

    // ---------- Kepala cabang ----------

    /** Pemilik bisa mengeluarkan kepala cabang kapan saja, jadi haknya dicek setiap kali tersambung. False bila tidak boleh lanjut mengirim. */
    private suspend fun masihKepala(isi: IsiCadangan): Boolean {
        val j = akun.panggil("GET", "/rest/v1/anggota?select=usaha_id,cabang_id&usaha_id=eq.${ingatan["usaha"]}&orang=eq.${akun.orang}")
        val saya = j.larik()
        if (saya == null) {
            gagal(j)
            return false
        }
        val kini = saya.firstOrNull()?.getString("cabang_id")
        if (kini == kepala) return true
        lepaskan(isi)
        return false
    }

    /**
     * Menghapus salinan catatan cabang dari HP ini. Yang sudah terkirim tetap ada di server, milik usahanya. False bila gagal, dan
     * dicoba lagi saat tersambung berikutnya.
     */
    private suspend fun lepaskan(isi: IsiCadangan?): Boolean = withContext(NonCancellable) {
        val hilang = if (isi == null) 0 else perluKirim(isi, ingatan["hp"].orEmpty()).size
        // Sebelum isinya dihapus, karena isian yang tertunda disimpan per cabang.
        kosongkanDraf()
        try {
            withContext(latar) { basis.gantiSemua(IsiCadangan(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyMap(), Setelan.BATAS_AWAL), emptyMap()) }
        } catch (_: SQLException) {
            keadaan = KeadaanCadangan.MASALAH
            return@withContext false
        }
        setup.tulis(emptyMap())
        setelan.batasRp = Setelan.BATAS_AWAL
        setelan.cabang = Cabang.PERTAMA
        ingat(
            if (isi == null) emptyMap()
            else mapOf("lepas" to ingatan["nama"].orEmpty(), "lepas_cabang" to ingatan["nama_cabang"].orEmpty(), "lepas_hilang" to hilang.toString()),
        )
        bersihkan()
        dikembalikan++
        true
    }

    /**
     * Berhenti mencadangkan. Tempatnya diingat, supaya masuk lagi dengan akun yang sama langsung melanjutkan. Di HP kepala cabang,
     * salinan catatan cabangnya ikut dihapus.
     */
    suspend fun keluar() {
        if (kepala != null) antre.withLock { lepaskan(null) }
        bersihkan()
        akun.keluar()
    }

    suspend fun hapusAkun(): Gangguan? {
        akun.hapus()?.let { return it }
        if (kepala != null) antre.withLock { lepaskan(null) }
        ingat(emptyMap())
        withContext(latar) { basis.kosongkanTanda() }
        bersihkan()
        return null
    }

    private fun bersihkan() {
        pilihan = emptyList()
        tertunda = 0
        keadaan = KeadaanCadangan.BERES
    }

    private companion object {
        const val JEDA_KIRIM = 3_000L // [D]
        const val JEDA_ULANG = 60_000L // [D]
        const val SEKALI_KIRIM = 200 // server menerima sampai 500
        const val SEKALI_AMBIL = 500
        const val CABANG_PERTAMA = "Pusat"
        const val NAMA_SEMENTARA = "Usahaku"
    }
}

private fun acak() = UUID.randomUUID().toString()

internal fun Jawaban.larik(): List<JSONObject>? =
    if (!beres) null else try { JSONArray(isi).let { a -> List(a.length()) { a.getJSONObject(it) } } } catch (_: JSONException) { null }

/** Satu kejadian untuk server. [data] null berarti yang lama dihapus. */
internal class Kiriman(val kunci: String, val saat: Instant, val data: JSONObject?, val tanda: Tanda, private val hp: String) {
    /** Boleh dikirim kepala cabang. */
    val milikCabang: Boolean get() = kunci.substringBefore(':').let { it !in IsiCadangan.BERSAMA || it == "setelan" && tanda.cabang != null }

    /** [pertama]: id cabang pertama di server; cabang lain memakai id yang sama di HP dan di server. */
    fun json(pertama: String): JSONObject {
        val asal = kunci.substringBefore(':')
        val sendiri = asal in IsiCadangan.BERSAMA || asal == "pindah" || asal == "terima"
        fun server(cabang: String?): Any = when (cabang) {
            null -> JSONObject.NULL
            Cabang.PERTAMA -> pertama
            else -> cabang
        }
        return JSONObject()
            // Tetap sama bila dikirim ulang, jadi tidak tercatat dua kali.
            .put("id", UUID.nameUUIDFromBytes("$hp|$kunci|${tanda.versi}|${tanda.sidik}".toByteArray()).toString())
            .put("jenis", if (data == null && !sendiri) "batal" else asal)
            .put("terjadi", saat.toString())
            .put("cabang_id", server(tanda.cabang))
            .put("cabang_ke", server(tanda.ke))
            .put("isi", JSONObject().put("kunci", kunci).apply { if (data == null) put("hapus", true) else put("data", data) })
    }
}

/** Yang baru, yang berubah, dan yang dihapus sejak [tanda] terakhir. */
internal fun susun(isi: IsiCadangan, tanda: Map<String, Tanda>, hp: String, kini: Instant): List<Kiriman> {
    val butir = isi.butir()
    val ada = butir.map { it.kunci }.toSet()
    return butir.filter { tanda[it.kunci]?.sidik != it.sidik }
        .map { Kiriman(it.kunci, it.saat ?: kini, it.data, Tanda(it.sidik, (tanda[it.kunci]?.versi ?: 0) + 1, it.cabang, it.ke), hp) } +
        tanda.filter { (k, t) -> t.sidik.isNotEmpty() && k !in ada }.map { (k, t) -> Kiriman(k, kini, null, t.copy(sidik = "", versi = t.versi + 1), hp) }
}
