package app.kloply

import android.content.Context
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.core.content.edit
import app.kloply.mesin.Bahasa
import app.kloply.mesin.bahasa
import app.kloply.mesin.duaDesimal
import app.kloply.mesin.satuanTampil

data class BahanHitung(
    val nama: String,
    /** Yang dihitung di rak: kotak, botol, pak. */
    val kemasan: String,
    /** Isi satu kemasan, bila perlu disebut: "1 liter". */
    val isi: String?,
    /** Null bila tempat simpannya belum dicatat. */
    val tempat: String?,
    val hitunganLalu: Double?,
    val id: String = nama,
    /** Isi satu kemasan dalam satuan takar resep: 1.000 untuk kotak 1 liter yang ditakar ml. */
    val isiTakar: Double = 1.0,
    val takar: String = kemasan,
    /** Harga per kemasan saat ini. */
    val harga: Double? = null,
) {
    val kemasanLengkap = when {
        isi == null -> satuanTampil(kemasan)
        bahasa == Bahasa.EN -> "${satuanTampil(kemasan)} ($isi)"
        else -> "$kemasan $isi"
    }.let { if (isi == null) it else it.replace(' ', '\u00A0') }
}

/** Tempat menyimpan hitungan yang belum dikirim. */
interface SimpananHitungan {
    fun baca(): Map<String, Double>
    fun tulis(id: String, jumlah: Double?)
    fun kosongkan()
}

internal fun SimpananHitungan.pindahkan(ke: Map<String, String>) {
    val ada = baca()
    ke.forEach { (lama, baru) ->
        val n = ada[lama] ?: return@forEach
        tulis(lama, null)
        if (baru !in ada) tulis(baru, n)
    }
}

/** Setiap angka langsung tersimpan di HP, jadi hitungan yang terputus bisa dilanjutkan walau aplikasinya ditutup. */
class SimpananHp(konteks: Context, cabang: String = Cabang.PERTAMA) : SimpananHitungan {
    private val berkas = konteks.getSharedPreferences(perCabang("hitungan", cabang), Context.MODE_PRIVATE)

    override fun baca(): Map<String, Double> =
        berkas.all.mapNotNull { (id, v) -> (v as? String)?.toDoubleOrNull()?.let { id to it } }.toMap()

    override fun tulis(id: String, jumlah: Double?) =
        berkas.edit { if (jumlah == null) remove(id) else putString(id, jumlah.toString()) }

    override fun kosongkan() = berkas.edit { clear() }
}

/**
 * Hitungan yang sedang berjalan. Bahan yang belum ada di sini berarti belum dihitung;
 * 0 berarti stoknya habis. Keduanya tidak pernah disamakan.
 */
class HitunganStok(private val simpanan: SimpananHitungan, sumber: () -> List<BahanHitung>) {
    /** Mengikuti resep: bahan baru di resep langsung ikut dihitung. */
    val bahan: List<BahanHitung> by derivedStateOf(sumber)

    private val jumlah = mutableStateMapOf<String, Double>().apply { putAll(simpanan.baca()) }

    val terisi: Int get() = bahan.count { jumlah[it.id] != null }
    val total: Int get() = bahan.size

    operator fun get(b: BahanHitung): Double? = jumlah[b.id]

    operator fun set(b: BahanHitung, nilai: Double?) {
        val bersih = nilai?.let { duaDesimal(it.coerceAtLeast(0.0)) }
        if (bersih == null) jumlah.remove(b.id) else jumlah[b.id] = bersih
        simpanan.tulis(b.id, bersih)
    }

    /** Bahan pertama yang belum dihitung; bila semua sudah, bahan terakhir. */
    fun lanjutDari(): Int = bahan.indexOfFirst { this[it] == null }.let { if (it < 0) bahan.lastIndex else it }

    /** Bahan yang digabung ke bahan lain membawa angkanya, supaya hitungan yang sedang berjalan tidak hilang. */
    internal fun pindahkan(ke: Map<String, String>) {
        simpanan.pindahkan(ke)
        ke.forEach { (lama, baru) -> jumlah.remove(lama)?.let { if (baru !in jumlah) jumlah[baru] = it } }
    }

    fun kosongkan() {
        jumlah.clear()
        simpanan.kosongkan()
    }
}
