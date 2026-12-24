package app.kloply

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf
import androidx.core.content.edit
import app.kloply.mesin.duaDesimal
import java.time.Instant

data class BahanHitung(
    val nama: String,
    /** Yang dihitung di rak: kotak, botol, pak. */
    val kemasan: String,
    /** Isi satu kemasan, bila perlu disebut: "1 liter". */
    val isi: String?,
    val tempat: String,
    val hitunganLalu: Double?,
) {
    val kemasanLengkap = if (isi == null) kemasan else "$kemasan $isi".replace(' ', '\u00A0')
}

data class RiwayatHitung(val saat: Instant, val jumlahBahan: Int, val oleh: String)

/** Tempat menyimpan hitungan yang belum dikirim. */
interface SimpananHitungan {
    fun baca(): Map<String, Double>
    fun tulis(nama: String, jumlah: Double?)
    fun kosongkan()
}

/** Setiap angka langsung tersimpan di HP, jadi hitungan yang terputus bisa dilanjutkan walau aplikasinya ditutup. */
class SimpananHp(konteks: Context) : SimpananHitungan {
    private val berkas = konteks.getSharedPreferences("hitungan", Context.MODE_PRIVATE)

    override fun baca(): Map<String, Double> =
        berkas.all.mapNotNull { (nama, v) -> (v as? String)?.toDoubleOrNull()?.let { nama to it } }.toMap()

    override fun tulis(nama: String, jumlah: Double?) =
        berkas.edit { if (jumlah == null) remove(nama) else putString(nama, jumlah.toString()) }

    override fun kosongkan() = berkas.edit { clear() }
}

/**
 * Hitungan yang sedang berjalan. Bahan yang belum ada di sini berarti belum dihitung;
 * 0 berarti stoknya habis. Keduanya tidak pernah disamakan.
 */
class HitunganStok(val bahan: List<BahanHitung>, private val simpanan: SimpananHitungan) {
    private val jumlah = mutableStateMapOf<String, Double>().apply {
        val dikenal = bahan.mapTo(HashSet()) { it.nama }
        putAll(simpanan.baca().filterKeys { it in dikenal })
    }

    val terisi: Int get() = jumlah.size
    val total: Int get() = bahan.size

    operator fun get(b: BahanHitung): Double? = jumlah[b.nama]

    operator fun set(b: BahanHitung, nilai: Double?) {
        val bersih = nilai?.let { duaDesimal(it.coerceAtLeast(0.0)) }
        if (bersih == null) jumlah.remove(b.nama) else jumlah[b.nama] = bersih
        simpanan.tulis(b.nama, bersih)
    }

    /** Bahan pertama yang belum dihitung; bila semua sudah, bahan terakhir. */
    fun lanjutDari(): Int = bahan.indexOfFirst { this[it] == null }.let { if (it < 0) bahan.lastIndex else it }

    fun kosongkan() {
        jumlah.clear()
        simpanan.kosongkan()
    }
}
