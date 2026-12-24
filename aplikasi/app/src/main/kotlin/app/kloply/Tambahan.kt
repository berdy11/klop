package app.kloply

import androidx.compose.runtime.mutableStateListOf
import app.kloply.mesin.rataTakar
import java.time.Instant
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

/**
 * Keterangan di sekitar angka stok: hasil Uji takar dan belanja rutin.
 * Semuanya satu tabel dan satu jalan cadangan. Tidak ada yang mengubah hitungan laporan.
 */
sealed interface Tambahan {
    val id: String
    val saat: Instant

    fun data(): JSONObject

    companion object {
        /** Null bila jenisnya belum dikenal versi ini. */
        fun dari(kunci: String, o: JSONObject): Tambahan? {
            val id = kunci.substringAfter(':')
            return when (kunci.substringBefore(':')) {
                "uji" -> UjiTakar(
                    id, Instant.ofEpochMilli(o.getLong("saat")), o.getString("menu_id"), o.getString("menu"), o.getString("bahan_id"), o.getString("bahan"),
                    o.getString("satuan"), o.pecahan("resep"), o.getJSONArray("isi").run { (0 until length()).map(::getDouble) }.filter { it > 0 },
                ).takeIf { it.isi.isNotEmpty() }
                "rutin" -> BelanjaRutin(
                    id, Instant.ofEpochMilli(o.getLong("saat")), o.getString("nama"), o.getDouble("jumlah"), o.getString("satuan"), o.getLong("nilai_rp"),
                ).takeIf { it.jumlah > 0 }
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
) : Tambahan {
    override fun data(): JSONObject = JSONObject().put("saat", saat.toEpochMilli()).put("nama", nama).put("jumlah", jumlah).put("satuan", satuan).put("nilai_rp", nilaiRp)
}

interface SimpananTambahan {
    fun bacaTambahan(): List<Tambahan>
    fun simpanTambahan(t: Tambahan)
    fun hapusTambahan(kunci: String)
}

/** Semua keterangan tambahan, yang terbaru di atas. Setiap perubahan langsung tersimpan di HP. */
class BukuTambahan(private val simpanan: SimpananTambahan? = null, private val jam: () -> Instant = Instant::now) {
    private val daftar = mutableStateListOf<Tambahan>().apply { addAll(simpanan?.bacaTambahan().orEmpty().sortedByDescending { it.saat }) }
    val isi: List<Tambahan> get() = daftar

    fun sekarang(): Instant = Instant.ofEpochMilli(jam().toEpochMilli())

    fun idBaru(): String = UUID.randomUUID().toString()

    fun simpan(t: Tambahan) {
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
    val rutin: List<BelanjaRutin> get() = daftar.filterIsInstance<BelanjaRutin>().asReversed()

    fun rutin(nama: String, satuan: String): BelanjaRutin? = rutin.find { samaNama(it.nama, nama) && it.satuan == satuan }

    /** Uji terakhir untuk tiap menu yang memakai bahan ini. */
    fun uji(bahanId: String): List<UjiTakar> = daftar.filterIsInstance<UjiTakar>().filter { it.bahanId == bahanId }.distinctBy { it.menuId }
}
