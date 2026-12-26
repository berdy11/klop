package app.kloply

import android.database.SQLException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import app.kloply.mesin.Negara
import app.kloply.mesin.negara
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID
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

/** Yang sudah diterima server untuk satu butir. [versi] bertambah setiap kiriman, supaya isi yang kembali ke semula tetap terkirim.
 * [cabang] dan [ke] diingat supaya kabar penghapusannya sampai di cabang yang sama. */
data class Tanda(val sidik: String, val versi: Int, val cabang: String? = null, val ke: String? = null)

/** Cadangan yang sudah ada di akun. [terakhir] null bila waktunya belum sempat dibaca. [cabang]: id cabang yang dipegang akun ini di usaha orang lain. */
data class CadanganAda(val id: String, val nama: String, val terakhir: Instant?, val cabang: String? = null)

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

/** Pemilik mengubah semuanya. Kepala cabang hanya mencatat untuk cabangnya, dan tidak pernah mengirim menu, bahan, atau harga. */
enum class Peran { PEMILIK, KEPALA }

/** Hasil menyambungkan catatan di HP ini dengan akun yang baru masuk. */
enum class HasilSambung { DICADANGKAN, DIKEMBALIKAN, MEMILIH, TERTUNDA }

/**
 * Cadangan otomatis dan penyamaan antar-HP: setiap yang berubah dikirim sebagai kejadian baru, dan server tidak pernah menimpa yang lama
 * (server/usaha/README.md). HP tetap sumber pertama; tanpa internet, semuanya menunggu di sini.
 * Isi HP diganti seluruhnya hanya oleh [kembalikan] dan [sambungAnggota]; perubahan dari HP lain digabung oleh [samakan].
 * Semua fungsinya dipanggil dari utas utama.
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
    /** Hitungan yang belum dikirim di semua cabang, untuk bahan yang digabung. */
    private val pindahkanDraf: (Map<String, String>) -> Unit = {},
    val jam: () -> Instant = Instant::now,
) {
    private var ingatan by mutableStateOf(simpanan.baca())
    private val antre = Mutex()

    var keadaan by mutableStateOf(KeadaanCadangan.BERES)
        private set

    /** Kalimat untuk [KeadaanCadangan.MASALAH] yang sebabnya diketahui. */
    var sebab by mutableStateOf<Int?>(null)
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

    /** Banyaknya catatan yang uangnya dikosongkan karena usahanya memakai mata uang lain, untuk dikabarkan satu kali. */
    var uangDikosongkan by mutableIntStateOf(0)

    /** Nama usaha yang tidak bisa dibuka lagi oleh kepala cabang di HP ini, untuk dikabarkan satu kali. */
    var dikeluarkan by mutableStateOf<String?>(null)

    /** Layar yang terbuka memakai daftar bahan, menu, atau persiapannya, jadi ketiganya belum boleh berganti. */
    var tahanMenu = false

    /** Terakhir kali semua perubahan sampai di server. */
    val terakhir: Instant? get() = if (tersambung) ingatan["terakhir"]?.toLongOrNull()?.let(Instant::ofEpochMilli) else null

    /** Tetap diketahui tanpa internet dan setelah sesinya berakhir. */
    val peran: Peran get() = if (ingatan["cabangku"] == null) Peran.PEMILIK else Peran.KEPALA

    /** Id cabang yang dipegang kepala cabang, sama seperti [Cabang.id]. Null bagi pemilik. */
    val cabangKu: String? get() = ingatan["cabangku"]?.let(::idHp)

    /** Id usahanya di server, untuk undangan. Null sebelum tersambung. */
    val usahaId: String? get() = if (tersambung) ingatan["usaha"] else null

    /** Id satu cabang di server, untuk undangan. */
    fun idServer(cabang: String): String = if (cabang == Cabang.PERTAMA) ingatan.getValue("cabang") else cabang

    private fun idHp(cabang: String) = if (cabang == ingatan["cabang"]) Cabang.PERTAMA else cabang

    /** Catatan di HP ini sudah punya tempat di akun yang sedang masuk. */
    private val tersambung get() = ingatan["siap"] != null && ingatan["orang"] == akun.orang

    /** Bertambah setiap isi HP diganti seluruhnya: buku yang dibaca sebelum itu tidak boleh ditulis lagi. */
    private var angkatan = 0

    /** Buku yang sedang tampil di layar. */
    private var tempat: Usaha? = null

    private class CabangServer(val nama: String, val ditutup: Instant?)

    /** Cabang di server menurut id di HP, sejak terakhir dibaca. */
    private var cabangAda = emptyMap<String, CabangServer>()
    private var terkunci = emptySet<String>()

    /** Server yang belum memasang SQL 003 menolak keterangan cabang dari kepala cabang. */
    private var tanpaSetelan = false

    /** Isi yang semuanya sudah sampai, supaya tidak diperiksa ulang tiap menit. */
    private var sudah: IsiCadangan? = null

    /** Menu yang diubah di HP kepala cabang dan sudah pernah ditarik ulang. */
    private var diulang = emptySet<String>()

    private fun ingat(baru: Map<String, String>) {
        ingatan = baru
        simpanan.tulis(baru)
    }

    private suspend fun rpc(nama: String, vararg isi: Pair<String, Any?>): Jawaban =
        akun.panggil("POST", "/rest/v1/rpc/$nama", JSONObject().apply { isi.forEach { (k, v) -> put(k, v ?: JSONObject.NULL) } }.toString())

    private fun gagal(j: Jawaban) {
        sebab = null
        keadaan = if (j.kode == 0 || j.kode == 408 || j.kode == 429) KeadaanCadangan.MENUNGGU else KeadaanCadangan.MASALAH
    }

    /** Dipanggil setelah kodenya cocok. Cadangan langsung dikembalikan hanya bila HP ini masih kosong. */
    suspend fun setelahMasuk(isi: IsiCadangan): HasilSambung = antre.withLock {
        if (tersambung) return HasilSambung.DICADANGKAN
        val salinanLain = peran == Peran.KEPALA
        if (salinanLain) kosongkan()
        val ada = cari() ?: return HasilSambung.TERTUNDA
        if (ada.isEmpty()) return HasilSambung.DICADANGKAN
        if (ada.size == 1 && (salinanLain || !isi.milikSendiri)) return if (ambil(ada.single()) == null) HasilSambung.DIKEMBALIKAN else HasilSambung.TERTUNDA
        tawarkan(ada)
        HasilSambung.MEMILIH
    }

    /** Mengirim semua yang berubah sejak kiriman terakhir. Bila bukunya sedang tampil di layar, sekaligus mengambil dari HP lain. */
    suspend fun selaraskan(isi: IsiCadangan) {
        tempat?.let { return samakan(it) }
        antre.withLock { if (siap(isi)) kirim(isi) }
    }

    /**
     * Mengambil yang dicatat HP lain, menggabungkannya dengan [u], lalu mengirim yang berubah di sini. Isi [u] hanya berganti bila
     * selama digabung tidak ada yang mengubahnya.
     */
    suspend fun samakan(u: Usaha) = samakan(u, angkatan)

    private suspend fun samakan(u: Usaha, ke: Int) {
        antre.withLock {
            if (ke != angkatan || !siap(u.untukCadangan()) || !masihAnggota(ke) || ke != angkatan) return
            val tergabung = gabungkan(u, ke)
            if (ke != angkatan) return
            if (tergabung) {
                tutupYangSudahDitutup(u)
                kirim(u.untukCadangan())
            } else {
                tertunda = u.untukCadangan().let { isi -> withContext(latar) { susun(isi, bacaTanda(), ingatan["hp"].orEmpty(), jam()).count(::boleh) } }
            }
        }
    }

    /** Punya tempat di server. Yang belum, dibuatkan; yang akunnya sudah punya cadangan, memilih dulu. */
    private suspend fun siap(isi: IsiCadangan): Boolean {
        if (!akun.masuk || keadaan == KeadaanCadangan.MEMILIH) return false
        if (tersambung) return true
        // Salinan usaha orang lain tidak pernah menjadi cadangan akun ini.
        if (peran == Peran.KEPALA) {
            kosongkan()
            return false
        }
        val ada = cari() ?: return false
        if (ada.isNotEmpty()) {
            tawarkan(ada)
            return false
        }
        if (!isi.milikSendiri && isi.namaUsaha.isEmpty()) {
            keadaan = KeadaanCadangan.BERES
            return false
        }
        return buat(isi.namaUsaha)
    }

    /** Mengikuti setiap perubahan [u] selama aplikasinya hidup. Perubahan yang berdekatan dikirim sekali jalan. */
    suspend fun ikuti(u: Usaha) {
        val ke = angkatan
        tempat = u
        try {
            snapshotFlow { if (akun.masuk) tersambung to u.untukCadangan() else null }.conflate().collect { ada ->
                if (ada == null) return@collect
                delay(JEDA_KIRIM)
                do {
                    samakan(u, ke)
                    val ulangi = keadaan == KeadaanCadangan.MENUNGGU && akun.masuk && ke == angkatan
                    if (ulangi) delay(JEDA_ULANG)
                } while (ulangi)
            }
        } finally {
            if (tempat === u) tempat = null
        }
    }

    /** Mengambil dari HP lain begitu layarnya terlihat, lalu tiap menit selama terlihat. */
    suspend fun jaga(u: Usaha) {
        val ke = angkatan
        while (ke == angkatan) {
            samakan(u, ke)
            delay(JEDA_ULANG)
        }
    }

    /** Usaha yang bisa dibuka akun ini: miliknya yang sudah ada isinya, dan yang cabangnya ia pegang. Null bila gagal. */
    private suspend fun cari(): List<CadanganAda>? {
        val j = akun.panggil("GET", "/rest/v1/usaha?select=id,nama,urut&pemilik=eq.${akun.orang}&urut=gt.0&order=dibuat.desc")
        val milik = j.larik()?.map { CadanganAda(it.getString("id"), it.getString("nama"), null) }
        if (milik == null) {
            gagal(j)
            return null
        }
        val a = akun.panggil("GET", "/rest/v1/anggota?select=usaha_id,cabang_id&orang=eq.${akun.orang}&order=masuk.desc")
        val anggota = a.larik()
        if (anggota == null) {
            gagal(a)
            return null
        }
        return milik + anggota.map { CadanganAda(it.getString("usaha_id"), namaUsaha(it.getString("usaha_id")) ?: return null, null, it.getString("cabang_id")) }
    }

    private suspend fun namaUsaha(id: String): String? {
        val j = akun.panggil("GET", "/rest/v1/usaha?select=nama&id=eq.$id")
        val nama = j.larik()?.firstOrNull()?.getString("nama")
        if (nama == null) gagal(j)
        return nama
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
            lupakanServer()
            ingat(
                mapOf("orang" to akun.orang.orEmpty(), "hp" to acak(), "usaha" to acak(), "cabang" to acak(), "nama" to nama.ifEmpty { NAMA_SEMENTARA }),
            )
        }
        val j = rpc("usaha_buat", "id" to ingatan["usaha"], "nama" to ingatan["nama"], "cabang_id" to ingatan["cabang"], "cabang_nama" to Cabang.NAMA_PERTAMA)
        // 23505: kiriman sebelumnya sudah diterima, hanya jawabannya yang tidak sampai.
        if (!j.beres && j.galat != "23505") {
            gagal(j)
            return false
        }
        ingat(ingatan + ("siap" to "1"))
        return true
    }

    // ---------- Mengambil ----------

    /**
     * Setelan usaha disimpan di luar basis data, jadi tandanya dibaca dari ingatan yang ditulis setelah setelannya. Aplikasi yang mati
     * di antaranya tidak membuat setelan lama disangka perubahan baru.
     */
    private fun bacaTanda(): Map<String, Tanda> {
        val tanda = basis.bacaTanda()
        val dasar = ingatan["dasar"] ?: return tanda
        return tanda + (KUNCI_USAHA to Tanda(sidikTeks(dasar), tanda[KUNCI_USAHA]?.versi ?: 0))
    }

    /** Halaman demi halaman; tidak ada yang dipakai sebelum semuanya sampai. Jawaban yang gagal diberikan ke [onGagal]. */
    private suspend fun tarik(usaha: String, dari: Long, onGagal: (Jawaban) -> Unit): Tarikan? {
        val isi = LinkedHashMap<String, Masuk>()
        val id = HashSet<String>()
        var urut = dari
        while (true) {
            val j = akun.panggil("GET", "/rest/v1/kejadian?select=id,urut,isi&usaha_id=eq.$usaha&urut=gt.$urut&order=urut&limit=$SEKALI_AMBIL")
            val halaman = j.larik()
            if (halaman == null) {
                onGagal(j)
                return null
            }
            if (halaman.isEmpty()) return Tarikan(dari, urut, isi, id)
            halaman.forEach { k ->
                id += k.getString("id")
                val o = k.getJSONObject("isi")
                val kunci = o.optString("kunci")
                val data = o.optJSONObject("data")
                isi[kunci] = Masuk(data, data ?: isi[kunci]?.berisi)
            }
            urut = halaman.last().getLong("urut")
        }
    }

    /** False bila belum tersambung, atau isinya terus berubah. Yang di HP ini tetap seperti semula. */
    private suspend fun gabungkan(u: Usaha, ke: Int): Boolean {
        val usaha = ingatan.getValue("usaha")
        val kepala = cabangKu
        val versi = BuildConfig.VERSION_CODE.toString()
        // Yang dulu belum dikenal mungkin sudah dikenal versi ini.
        var dari = ingatan["urut"]?.toLongOrNull()?.takeIf { ingatan["asing"].let { a -> a == null || a == versi } } ?: 0
        if (kepala != null && dari > 0) {
            val isi = u.untukCadangan()
            val kotor = if (isi == sudah) emptySet() else withContext(latar) {
                susun(isi, bacaTanda(), "", jam()).filter { it.bersama && it.kunci != KUNCI_USAHA && it.kunci != KUNCI_PADANAN }.mapTo(HashSet()) { "${it.kunci}|${it.tanda.sidik}" }
            }
            if (kotor.any { it !in diulang }) dari = 0
            diulang = kotor
        }
        var t = tarik(usaha, dari, ::gagal) ?: return false
        repeat(ULANG_GABUNG) {
            if (ke != angkatan) return false
            if (t.isi.isEmpty() && !(kepala != null && t.dari == 0L)) {
                if (ingatan["urut"] != t.urut.toString()) ingat(ingatan + ("urut" to t.urut.toString()))
                return true
            }
            val lokal = u.untukCadangan()
            val dasar = ingatan["dasar"]?.let(::JSONObject)
            val g = withContext(latar) { gabung(lokal, bacaTanda(), t, ingatan["hp"].orEmpty(), jam(), kepala, dasar, u.riwayat.zona) }
            if (g.kurang && t.dari > 0) {
                t = tarik(usaha, 0, ::gagal) ?: return false
                return@repeat
            }
            if (ke != angkatan) return false
            // Digabung nanti, setelah layarnya ditutup. Yang dicatat di sini tetap boleh dikirim.
            if (tahanMenu && (g.isi.bahan != lokal.bahan || g.isi.menu != lokal.menu || g.isi.setup - "kenal" != lokal.setup - "kenal")) return true
            if (u.untukCadangan() != lokal) return@repeat
            // Mulai dari sini tidak ada jeda: basis data, buku di layar, setelan, lalu nomor urutnya.
            try {
                val tanda = basis.bacaTanda()[KUNCI_USAHA]
                basis.terapkan(lokal, g.isi, g.tanda.mapValues { (k, x) -> if (k == KUNCI_USAHA) x.copy(sidik = tanda?.sidik.orEmpty()) else x })
            } catch (_: SQLException) {
                sebab = null
                keadaan = KeadaanCadangan.MASALAH
                return false
            }
            u.pasang(g.isi, g.pindah)
            if (g.tanpaUang > 0) uangDikosongkan = g.tanpaUang
            if (g.pindah.isNotEmpty()) pindahkanDraf(g.pindah)
            sudah = null
            val asing = if (g.asing || t.dari > 0 && ingatan["asing"] != null) versi else null
            ingat(ingatan - "asing" + listOfNotNull("urut" to t.urut.toString(), g.dasar?.let { "dasar" to it.toString() }, asing?.let { "asing" to it }))
            return true
        }
        keadaan = KeadaanCadangan.MENUNGGU
        return false
    }

    // ---------- Mengirim ----------

    /** Kepala cabang hanya mengirim catatan cabangnya. */
    private fun boleh(k: Kiriman) = cabangKu.let { it == null || k.milik(it) }

    private suspend fun kirim(isi: IsiCadangan) {
        val kepala = cabangKu
        if (isi == sudah && isi.tambahan.none { it is Cabang && siapDitutup(it) }) {
            keadaan = KeadaanCadangan.BERES
            return
        }
        var sisa = withContext(latar) { susun(isi, bacaTanda(), ingatan.getValue("hp"), jam()) }.filter(::boleh)
        tertunda = sisa.size
        val adaKiriman = sisa.isNotEmpty() || kepala == null && namaBerubah(isi)
        val batas = if (kepala == null) samakanCabang(isi) ?: return else false
        if (sisa.any { k -> k.tempat.any { it != Cabang.PERTAMA && it !in cabangAda } }) bacaCabang()?.let { return gagal(it) }
        if (sisa.any { it.penulis in terkunci }) pakaiYangDibuka(sisa)?.let { return gagal(it) }
        var ulang = 0
        while (true) {
            // Cabang yang sudah ditutup di server tidak menerima apa pun lagi; catatannya tetap ada di HP ini.
            sisa = sisa.filter { k -> k.tempat.none { cabangAda[it]?.ditutup != null } }
            tertunda = sisa.size
            val bagian = sisa.filter { k -> k.penulis !in terkunci && k.tempat.all { it == Cabang.PERTAMA || it in cabangAda } && !(tanpaSetelan && k.asal == "setelan") }
                .take(SEKALI_KIRIM)
            if (bagian.isEmpty()) break
            keadaan = KeadaanCadangan.MENGIRIM
            val daftar = JSONArray()
            bagian.forEach { daftar.put(it.json(ingatan.getValue("cabang"))) }
            val j = rpc("kejadian_kirim", "usaha" to ingatan["usaha"], "daftar" to daftar)
            if (j.beres) {
                withContext(latar) { basis.simpanTanda(bagian.associate { it.kunci to it.tanda }) }
                terkirim(bagian, j)
                sisa = sisa - bagian.toSet()
                continue
            }
            if (ulang++ >= ULANG_KIRIM) return gagal(j)
            when {
                "cabang sudah ditutup" in j.pesan -> bacaCabang()?.let { return gagal(it) }
                "cabang dikunci" in j.pesan -> pakaiYangDibuka(sisa)?.let { return gagal(it) }
                kepala != null && !tanpaSetelan && "hanya pemilik" in j.pesan -> tanpaSetelan = true
                else -> return gagal(j)
            }
        }
        if (tanpaSetelan) sisa = sisa.filter { it.asal != "setelan" }
        if (kepala == null) {
            if (namaBerubah(isi)) {
                val j = rpc("usaha_nama", "usaha" to ingatan["usaha"], "nama" to isi.namaUsaha)
                if (!j.beres) return gagal(j)
                ingat(ingatan + ("nama" to isi.namaUsaha))
            }
            isi.tambahan.filterIsInstance<Cabang>().filter { c -> siapDitutup(c) && sisa.none { c.id in it.tempat } }.forEach { c ->
                val ada = cabangAda.getValue(c.id)
                val j = rpc("cabang_ubah", "usaha" to ingatan["usaha"], "cabang" to idServer(c.id), "nama" to ada.nama, "tutup" to true)
                if (!j.beres) return gagal(j)
                cabangAda = cabangAda + (c.id to CabangServer(ada.nama, c.ditutup))
            }
        }
        tertunda = sisa.size
        sebab = if (batas) R.string.cadang_batas_cabang else if (sisa.any { it.penulis in terkunci }) R.string.cadang_cabang_dikunci else null
        keadaan = if (batas || sisa.isNotEmpty()) KeadaanCadangan.MASALAH else KeadaanCadangan.BERES
        if (keadaan == KeadaanCadangan.BERES) {
            sudah = isi
            if (adaKiriman) ingat(ingatan + ("terakhir" to jam().toEpochMilli().toString()))
        }
    }

    /** Bila tidak ada kiriman HP lain di antaranya, yang baru dikirim tidak perlu ditarik lagi. */
    private fun terkirim(bagian: List<Kiriman>, j: Jawaban) {
        val baru = HashMap<String, String>()
        bagian.find { it.kunci == KUNCI_USAHA }?.data?.let { baru["dasar"] = it.toString() }
        val urut = j.isi.trim().toLongOrNull()
        if (urut != null && ingatan["urut"] == (urut - bagian.size).toString()) baru["urut"] = urut.toString()
        if (baru.isNotEmpty()) ingat(ingatan + baru)
    }

    private fun namaBerubah(isi: IsiCadangan) = isi.namaUsaha.isNotEmpty() && isi.namaUsaha != ingatan["nama"]

    // ---------- Cabang di server ----------

    /** Yang tertua, juga bila sudah ditutup, adalah cabang pertama. Hasilnya jawaban yang gagal, atau null. */
    private suspend fun bacaCabang(): Jawaban? {
        val j = akun.panggil("GET", "/rest/v1/cabang?select=id,nama,ditutup&usaha_id=eq.${ingatan["usaha"]}&order=dibuat,id")
        cabangAda = j.larik()?.associate { idHp(it.getString("id")) to CabangServer(it.getString("nama"), it.waktu("ditutup")) } ?: return j
        return null
    }

    /** Cabang di luar batas paket (SQL 003). Hasilnya jawaban yang gagal, atau null. */
    private suspend fun bacaTerkunci(): Jawaban? {
        if (cabangAda.isEmpty()) bacaCabang()?.let { return it }
        val j = rpc("cabang_aktif", "usaha" to ingatan["usaha"])
        if (!j.beres) return j
        val aktif = try { JSONArray(j.isi).let { a -> List(a.length()) { idHp(a.getString(it)) } } } catch (_: JSONException) { return j }
        terkunci = cabangAda.filterValues { it.ditutup == null }.keys - aktif.toSet()
        return null
    }

    /**
     * Di paket yang tidak memuat semua cabangnya, cabang yang sedang dibuka pemilik adalah yang dipakai (desain/05_aturan_sementara.md
     * P32); berpindah cabang sudah disetujuinya di layar. Hasilnya jawaban yang gagal, atau null.
     */
    private suspend fun pakaiYangDibuka(sisa: List<Kiriman>): Jawaban? {
        bacaTerkunci()?.let { return it }
        val cabang = setelan.cabang
        if (cabangKu != null || cabang !in terkunci || sisa.none { it.penulis == cabang }) return null
        val j = rpc("cabang_pilih", "usaha" to ingatan["usaha"], "cabang" to idServer(cabang))
        return if (j.beres) bacaTerkunci() else j
    }

    private fun namaServer(c: Cabang) = c.nama.trim().take(PANJANG_NAMA).trim().ifEmpty { Cabang.NAMA_PERTAMA }

    /**
     * Cabang dibuat dan dinamai lebih dulu, karena server menolak catatan untuk cabang yang belum ada. Hasilnya: ada cabang yang
     * ditolak karena batas paket. Null bila gagal; keadaannya sudah ditulis.
     */
    private suspend fun samakanCabang(isi: IsiCadangan): Boolean? {
        val cabang = isi.tambahan.filterIsInstance<Cabang>().sortedWith(compareBy({ it.id != Cabang.PERTAMA }, { it.saat }, { it.id }))
        fun perlu(c: Cabang) = cabangAda[c.id].let { it == null || it.ditutup == null && it.nama != namaServer(c) }
        if (cabang.none(::perlu)) return false
        bacaCabang()?.let { gagal(it); return null }
        var batas = false
        // Putaran kedua untuk dua cabang yang bertukar nama.
        repeat(2) {
            cabang.filter(::perlu).forEach { c ->
                val nama = namaServer(c)
                var ke = 1
                while (ke <= ULANG_NAMA && perlu(c)) {
                    val pakai = if (ke == 1) nama else "${nama.take(PANJANG_NAMA - 4)} $ke"
                    val j = if (c.id in cabangAda) rpc("cabang_ubah", "usaha" to ingatan["usaha"], "cabang" to idServer(c.id), "nama" to pakai, "tutup" to false)
                    else rpc("cabang_tambah", "usaha" to ingatan["usaha"], "id" to c.id, "nama" to pakai)
                    when {
                        j.beres -> {
                            cabangAda = cabangAda + (c.id to CabangServer(pakai, null))
                            break
                        }
                        j.galat == "23505" -> {
                            // Namanya sudah dipakai, atau cabangnya sudah dibuat dan hanya jawabannya yang hilang.
                            if (c.id !in cabangAda) bacaCabang()?.let { gagal(it); return null }
                            if (cabangAda[c.id]?.nama != pakai) ke++
                        }
                        "batas cabang" in j.pesan -> {
                            batas = true
                            break
                        }
                        else -> {
                            gagal(j)
                            return null
                        }
                    }
                }
            }
        }
        return batas
    }

    /** Diberi jeda supaya penutupan yang diurungkan tidak telanjur sampai: server tidak bisa membuka cabang lagi. */
    private fun siapDitutup(c: Cabang) =
        c.ditutup != null && cabangAda[c.id].let { it != null && it.ditutup == null } && !jam().isBefore(c.ditutup.plusMillis(JEDA_TUTUP))

    private fun tutupYangSudahDitutup(u: Usaha) {
        if (cabangKu != null) return
        u.tambahan.semua.filterIsInstance<Cabang>().filter { it.ditutup == null }.forEach { c -> cabangAda[c.id]?.ditutup?.let { u.tambahan.simpan(c.copy(ditutup = it)) } }
    }

    // ---------- Kepala cabang ----------

    /**
     * Membuka usaha yang cabangnya baru dipegang akun ini, setelah undangannya diterima. Seluruh isi HP ini diganti dengan yang boleh
     * dibacanya, jadi catatan sendiri harus ditanyakan dulu. Null bila berhasil.
     */
    suspend fun sambungAnggota(usaha: String): Gangguan? = antre.withLock {
        val j = akun.panggil("GET", "/rest/v1/anggota?select=cabang_id&usaha_id=eq.$usaha&orang=eq.${akun.orang}")
        val baris = j.larik() ?: return j.gangguan() ?: Gangguan.SERVER
        val nama = namaUsaha(usaha) ?: return Gangguan.SAMBUNGAN
        ambil(CadanganAda(usaha, nama, null, baris.firstOrNull()?.getString("cabang_id") ?: return Gangguan.SERVER))
    }

    /** Hanya jawaban utuh dari server yang dianggap dikeluarkan; tanpa internet atau sesi habis, salinannya tetap ada. */
    private suspend fun masihAnggota(ke: Int): Boolean {
        val cabang = ingatan["cabangku"] ?: return true
        val usaha = ingatan.getValue("usaha")
        val j = akun.panggil("GET", "/rest/v1/anggota?select=cabang_id&usaha_id=eq.$usaha&orang=eq.${akun.orang}")
        val baris = j.larik()
        if (ke != angkatan) return false
        if (baris == null) {
            gagal(j)
            return true
        }
        val kini = baris.firstOrNull()?.getString("cabang_id")
        if (kini == cabang) return true
        val nama = ingatan["nama"].orEmpty()
        if (kini == null) {
            kosongkan()
            dikeluarkan = nama
        } else {
            // Dipindah ke cabang lain: yang boleh dibaca berganti, jadi semuanya diambil ulang.
            ambil(CadanganAda(usaha, nama, null, kini))
        }
        return false
    }

    /** Menghapus salinan usaha orang lain dari HP ini. Mengulangnya aman. */
    private suspend fun kosongkan() = withContext(NonCancellable) {
        angkatan++
        kosongkanDraf()
        withContext(latar) { basis.gantiSemua(KOSONG, emptyMap()) }
        // Kembali ke perkenalan: di sana ada pintu masuk dan undangan.
        setup.tulis(emptyMap())
        negara = Negara.INDONESIA
        setelan.batasRp = Setelan.BATAS_AWAL
        setelan.cabang = Cabang.PERTAMA
        lupakanServer()
        ingat(emptyMap())
        bersihkan()
        dikembalikan++
    }

    // ---------- Mengganti seluruh isi HP ----------

    /** Dipanggil tepat sebelum isi HP diganti dari luar, misalnya dengan file ekspor. Buku yang lama tidak lagi disamakan. */
    fun isiAkanDiganti() {
        angkatan++
        sudah = null
    }

    /** Memakai salah satu cadangan. Catatan yang ada di HP ini diganti. */
    suspend fun kembalikan(c: CadanganAda): Gangguan? = antre.withLock { ambil(c) }

    /** Tetap memakai catatan di HP ini, di tempat yang baru; isinya dikirim oleh [ikuti]. Cadangan lama tidak disentuh. False bila gagal. */
    suspend fun pakaiHpIni(isi: IsiCadangan): Boolean = antre.withLock {
        if (!buat(isi.namaUsaha)) {
            keadaan = KeadaanCadangan.MEMILIH
            return false
        }
        pilihan = emptyList()
        keadaan = KeadaanCadangan.BERES
        true
    }

    private suspend fun ambil(c: CadanganAda): Gangguan? {
        val orang = akun.orang ?: return Gangguan.SESI
        val j = akun.panggil("GET", "/rest/v1/cabang?select=id&usaha_id=eq.${c.id}&order=dibuat,id&limit=1")
        val pertama = (j.larik() ?: return j.gangguan() ?: Gangguan.SERVER).firstOrNull()?.getString("id") ?: return Gangguan.SERVER
        val kepala = c.cabang?.let { if (it == pertama) Cabang.PERTAMA else it }
        var gangguan: Gangguan? = null
        val t = tarik(c.id, 0) { gangguan = it.gangguan() ?: Gangguan.SERVER } ?: return gangguan
        val g = withContext(latar) { gabung(KOSONG, TANDA_KOSONG, t, "", jam(), kepala) }
        // Mulai dari sini tidak boleh berhenti di tengah: catatan, persiapan, dan tandanya berganti bersama.
        return withContext(NonCancellable) {
            try {
                withContext(latar) { basis.gantiSemua(g.isi, g.tanda) }
            } catch (_: SQLException) {
                // Isi HP tetap seperti semula.
                return@withContext Gangguan.SERVER
            }
            angkatan++
            kosongkanDraf()
            setup.tulis(g.isi.setup + ("kenal" to "1"))
            negara = negaraDari(g.isi.setup)
            setelan.batasRp = g.isi.batasRp
            if (kepala != null) setelan.cabang = kepala
            lupakanServer()
            ingat(
                mapOf(
                    "orang" to orang, "hp" to acak(), "usaha" to c.id, "cabang" to pertama, "nama" to c.nama, "siap" to "1",
                    "terakhir" to jam().toEpochMilli().toString(), "urut" to t.urut.toString(),
                ) + listOfNotNull(
                    g.dasar?.let { "dasar" to it.toString() }, c.cabang?.let { "cabangku" to it }, if (g.asing) "asing" to BuildConfig.VERSION_CODE.toString() else null,
                ),
            )
            bersihkan()
            kabar = c.nama
            dikembalikan++
            null
        }
    }

    /**
     * Berhenti mencadangkan. Tempatnya diingat, supaya masuk lagi dengan akun yang sama langsung melanjutkan. Salinan milik kepala cabang
     * ikut dihapus, karena bukan usahanya; ia mendapatkannya lagi saat masuk [D].
     */
    suspend fun keluar() {
        bersihkan()
        akun.keluar()
        if (peran == Peran.KEPALA) kosongkan()
    }

    suspend fun hapusAkun(): Gangguan? {
        akun.hapus()?.let { return it }
        if (peran == Peran.KEPALA) {
            kosongkan()
            return null
        }
        ingat(emptyMap())
        withContext(latar) { basis.kosongkanTanda() }
        lupakanServer()
        bersihkan()
        return null
    }

    private fun bersihkan() {
        pilihan = emptyList()
        tertunda = 0
        sebab = null
        keadaan = KeadaanCadangan.BERES
    }

    private fun lupakanServer() {
        cabangAda = emptyMap()
        terkunci = emptySet()
        tanpaSetelan = false
        sudah = null
        diulang = emptySet()
    }

    private companion object {
        const val JEDA_KIRIM = 3_000L // [D]
        const val JEDA_ULANG = 60_000L // [D]
        const val JEDA_TUTUP = 60_000L // [D]
        const val SEKALI_KIRIM = 200 // server menerima sampai 500
        const val SEKALI_AMBIL = 500
        const val ULANG_GABUNG = 5
        const val ULANG_KIRIM = 3
        const val ULANG_NAMA = 20
        const val PANJANG_NAMA = 60 // batas di server/usaha/001_usaha.sql
        const val NAMA_SEMENTARA = "Usahaku"
        val KOSONG = IsiCadangan(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyMap(), Setelan.batasAwal(emptyMap()))

        /** Setelan bawaan di HP kosong bukan perubahan, jadi selalu kalah dari cadangannya. */
        val TANDA_KOSONG = KOSONG.butir().associate { it.kunci to Tanda(it.sidik, 0) }
    }
}

/** Mengganti isi semua buku yang tampil sekaligus. Yang tidak berubah tidak disentuh, supaya layarnya tidak meloncat. */
internal fun Usaha.pasang(baru: IsiCadangan, pindah: Map<String, String>) = Snapshot.withMutableSnapshot {
    val lama = untukCadangan()
    if (baru.bahan != lama.bahan || baru.menu != lama.menu) daftar.pasang(baru.bahan, baru.menu)
    if (baru.catatan != lama.catatan) buku.pasang(baru.catatan)
    if (baru.penjualan != lama.penjualan || baru.padanan != lama.padanan) jual.pasang(baru.penjualan, baru.padanan)
    if (baru.hitungan != lama.hitungan) riwayat.pasang(baru.hitungan)
    if (baru.tambahan != lama.tambahan) tambahan.pasang(baru.tambahan)
    // Negaranya lebih dulu: angka awal batasnya mengikuti mata uang.
    setup.pasang(baru.setup)
    if (setelan.batasRp != baru.batasRp) setelan.batasRp = baru.batasRp
    if (pindah.isNotEmpty()) hitungan.pindahkan(pindah)
}

/** Kalimat galat dari server, misalnya "batas cabang". */
private val Jawaban.pesan: String get() = objek()?.optString("message").orEmpty()

private fun JSONObject.waktu(kunci: String): Instant? = if (isNull(kunci)) null else OffsetDateTime.parse(getString(kunci)).toInstant()

private fun acak() = UUID.randomUUID().toString()

internal fun Jawaban.larik(): List<JSONObject>? =
    if (!beres) null else try { JSONArray(isi).let { a -> List(a.length()) { a.getJSONObject(it) } } } catch (_: JSONException) { null }

/** Satu kejadian untuk server. [data] null berarti yang lama dihapus. */
internal class Kiriman(val kunci: String, val saat: Instant, val data: JSONObject?, val tanda: Tanda, hp: String) {
    val asal = kunci.substringBefore(':')

    /** Tetap sama bila dikirim ulang, jadi tidak tercatat dua kali. */
    val id: String by lazy { UUID.nameUUIDFromBytes("$hp|$kunci|${tanda.versi}|${tanda.sidik}".toByteArray()).toString() }

    /** Berlaku untuk semua cabang, jadi hanya ditulis pemilik. */
    val bersama get() = asal in IsiCadangan.BERSAMA && tanda.cabang == null

    /** Semua cabang yang disebut; server menolaknya bila salah satunya sudah ditutup. */
    val tempat: List<String> get() = listOfNotNull(tanda.cabang, tanda.ke)

    /** Cabang yang menulisnya: yang menerima untuk "terima", selebihnya cabang itu sendiri. */
    val penulis: String? get() = if (asal == "terima") tanda.ke else tanda.cabang

    /** Boleh ditulis kepala [cabang]. */
    fun milik(cabang: String) = !bersama && asal != "harga_jual" && penulis == cabang

    /** [pertama]: id cabang pertama di server; cabang lain memakai id yang sama di HP dan di server. */
    fun json(pertama: String): JSONObject {
        val sendiri = asal in IsiCadangan.BERSAMA || asal == "pindah" || asal == "terima"
        fun server(cabang: String?): Any = when (cabang) {
            null -> JSONObject.NULL
            Cabang.PERTAMA -> pertama
            else -> cabang
        }
        return JSONObject()
            .put("id", id)
            .put("jenis", if (data == null && !sendiri) "batal" else asal)
            .put("terjadi", saat.toString())
            .put("cabang_id", server(tanda.cabang))
            .put("cabang_ke", server(tanda.ke))
            .put("isi", JSONObject().put("kunci", kunci).apply { if (data == null) put("hapus", true) else put("data", data) })
    }
}

internal fun susun(isi: IsiCadangan, tanda: Map<String, Tanda>, hp: String, kini: Instant): List<Kiriman> = susun(isi.butir(), tanda, hp, kini)

/** Yang baru, yang berubah, dan yang dihapus sejak [tanda] terakhir. */
internal fun susun(butir: List<Butir>, tanda: Map<String, Tanda>, hp: String, kini: Instant): List<Kiriman> {
    val ada = butir.mapTo(HashSet()) { it.kunci }
    return butir.filter { tanda[it.kunci]?.sidik != it.sidik }
        .map { Kiriman(it.kunci, it.saat ?: kini, it.data, Tanda(it.sidik, (tanda[it.kunci]?.versi ?: 0) + 1, it.cabang, it.ke), hp) } +
        tanda.filter { (k, t) -> t.sidik.isNotEmpty() && k !in ada }.map { (k, t) -> Kiriman(k, kini, null, t.copy(sidik = "", versi = t.versi + 1), hp) }
}
