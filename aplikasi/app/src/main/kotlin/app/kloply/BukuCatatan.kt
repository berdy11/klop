package app.kloply

import androidx.annotation.StringRes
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
    TESTER("tester", R.string.jenis_tester);

    val terbuang get() = this == BASI || this == TUMPAH || this == GAGAL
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
)

interface SimpananCatatan {
    fun baca(): List<Catatan>
    fun simpan(c: Catatan)
    fun hapus(id: String)
}

/** Bahan atau menu yang bisa dipilih cepat, dengan harga terakhir per satuan bila diketahui. */
data class PilihanCepat(val nama: String, val satuan: String, val harga: Double?)

/** Semua catatan, yang terbaru di atas. Setiap perubahan langsung tersimpan di HP. */
class BukuCatatan(private val simpanan: SimpananCatatan, private val jam: () -> Instant = Instant::now) {
    private val daftar = mutableStateListOf<Catatan>().apply { addAll(simpanan.baca().sortedByDescending { it.saat }) }
    val isi: List<Catatan> get() = daftar

    fun sekarang(): Instant = jam()

    fun tambah(jenis: JenisCatatan, nama: String, jumlah: Double, satuan: String, nilaiRp: Long?, saat: Instant = jam()): Catatan =
        Catatan(UUID.randomUUID().toString(), Instant.ofEpochMilli(saat.toEpochMilli()), jenis, nama, jumlah, satuan, nilaiRp).also(::simpan)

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
        daftar.firstOrNull { it.jenis == JenisCatatan.BELANJA && samaNama(it.nama, nama) && it.satuan == satuan && it.nilaiRp != null }

    /** Yang baru dipakai di depan, supaya yang sering dicatat tidak perlu dicari. Satuan dan harga [bawaan] sudah yang terbaru. */
    fun pilihan(belanja: Boolean, bawaan: List<PilihanCepat>): List<PilihanCepat> =
        (daftar.filter { (it.jenis == JenisCatatan.BELANJA) == belanja }.map { PilihanCepat(it.nama, it.satuan, null) } + bawaan)
            .distinctBy { it.nama.lowercase() }
            .map { p -> bawaan.find { samaNama(it.nama, p.nama) } ?: p.copy(harga = hargaTerakhir(p.nama, p.satuan)) }
}

fun nilai(harga: Double?, jumlah: Double): Long? = harga?.let { (it * jumlah).roundToLong() }
