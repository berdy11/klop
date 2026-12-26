package app.kloply

import androidx.annotation.StringRes
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import java.time.Instant
import java.util.UUID
import kotlin.math.roundToLong

/** [kode] disimpan di basis data dan tidak boleh diubah; namanya untuk layar ada di strings.xml. */
enum class JenisCatatan(val kode: String, @param:StringRes val nama: Int) {
    BELANJA("belanja", R.string.jenis_belanja),

    // Tetap dihitung hilang, tetapi sudah jelas sebabnya (01_mekanisme.md §6).
    BASI("basi", R.string.jenis_basi),
    TUMPAH("tumpah", R.string.jenis_tumpah),
    GAGAL("gagal", R.string.jenis_gagal),

    // Dikeluarkan dari hitungan, bukan bahan hilang (01_mekanisme.md §6).
    MAKAN("makan", R.string.jenis_makan),
    PROMO("promo", R.string.jenis_promo),
    TESTER("tester", R.string.jenis_tester),

    // Mengurangi yang masuk, bukan bahan hilang (01_mekanisme.md §2 dan §6).
    RETUR("retur", R.string.jenis_retur);

    val terbuang get() = this == BASI || this == TUMPAH || this == GAGAL

    /** Yang dibeli dari atau dikembalikan ke pemasok: selalu bahan, bukan menu. */
    val pemasok get() = this == BELANJA || this == RETUR
}

data class Catatan(
    val id: String,
    val saat: Instant,
    val jenis: JenisCatatan,
    val nama: String,
    val jumlah: Double,
    val satuan: String,
    /** Belanja: total di nota. Lainnya: jumlah kali harga terakhir. Null bila harganya belum diketahui. */
    val nilaiRp: Long?,
    val cabang: String = Cabang.PERTAMA,
)

interface SimpananCatatan {
    fun baca(): List<Catatan>
    fun simpan(c: Catatan)
    fun hapus(id: String)
}

/** Bahan atau menu yang bisa dipilih cepat, dengan harga terakhir per satuan bila diketahui. */
data class PilihanCepat(val nama: String, val satuan: String, val harga: Double?)

/** Semua catatan, yang terbaru di atas. Setiap perubahan langsung tersimpan di HP. */
class BukuCatatan(private val simpanan: SimpananCatatan, val cabang: String = Cabang.PERTAMA, private val jam: () -> Instant = Instant::now) {
    private val daftar = mutableStateListOf<Catatan>().apply { addAll(simpanan.baca().sortedByDescending { it.saat }) }

    /** Semua cabang, untuk dicadangkan dan dibandingkan. */
    val semua: List<Catatan> get() = daftar

    /** Catatan cabang yang sedang dibuka. */
    val isi: List<Catatan> by derivedStateOf { daftar.filter { it.cabang == cabang } }

    /** Mengganti isinya dengan yang sudah tersimpan di basis data. */
    internal fun pasang(baru: List<Catatan>) {
        daftar.clear()
        daftar.addAll(baru.sortedByDescending { it.saat })
    }

    /** Buku yang sama untuk cabang lain, hanya untuk dibaca. */
    fun untuk(cabang: String): BukuCatatan {
        val semua = daftar.toList()
        return BukuCatatan(object : SimpananCatatan {
            override fun baca() = semua
            override fun simpan(c: Catatan) = error("hanya dibaca")
            override fun hapus(id: String) = error("hanya dibaca")
        }, cabang, jam)
    }

    fun sekarang(): Instant = jam()

    fun tambah(jenis: JenisCatatan, nama: String, jumlah: Double, satuan: String, nilaiRp: Long?, saat: Instant = jam()): Catatan =
        Catatan(UUID.randomUUID().toString(), Instant.ofEpochMilli(saat.toEpochMilli()), jenis, nama, jumlah, satuan, nilaiRp, cabang).also(::simpan)

    /** Menyimpan catatan baru, mengganti yang id-nya sama, atau mengembalikan yang baru dihapus. */
    fun simpan(c: Catatan) {
        simpanan.simpan(c)
        daftar.removeAll { it.id == c.id }
        val di = daftar.indexOfFirst { it.saat <= c.saat }
        if (di < 0) daftar.add(c) else daftar.add(di, c)
    }

    fun hapus(c: Catatan) {
        simpanan.hapus(c.id)
        daftar.removeAll { it.id == c.id }
    }

    /** Harga per satuan dari belanja terakhir. Satuan yang berbeda tidak dibandingkan. */
    fun hargaTerakhir(nama: String, satuan: String): Double? = belanjaTerakhir(nama, satuan)?.let { it.nilaiRp!! / it.jumlah }

    fun belanjaTerakhir(nama: String, satuan: String): Catatan? =
        isi.firstOrNull { it.jenis == JenisCatatan.BELANJA && samaNama(it.nama, nama) && it.satuan == satuan && it.nilaiRp != null }

    /** Yang baru dipakai di depan, supaya yang sering dicatat tidak perlu dicari. Satuan dan harga [bawaan] sudah yang terbaru. */
    fun pilihan(belanja: Boolean, bawaan: List<PilihanCepat>): List<PilihanCepat> =
        (isi.filter { it.jenis.pemasok == belanja }.map { PilihanCepat(it.nama, it.satuan, null) } + bawaan)
            .distinctBy { it.nama.lowercase() }
            .map { p -> bawaan.find { samaNama(it.nama, p.nama) } ?: p.copy(harga = hargaTerakhir(p.nama, p.satuan)) }
}

fun nilai(harga: Double?, jumlah: Double): Long? = harga?.let { (it * jumlah).roundToLong() }
