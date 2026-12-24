package app.kloply

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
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

/** SQLite bawaan Android, tanpa pustaka tambahan. Waktu disimpan sebagai UTC (butir 63). */
class CatatanHp(konteks: Context) : SQLiteOpenHelper(konteks, "kloply.db", null, 1), SimpananCatatan {
    override fun onCreate(db: SQLiteDatabase) = db.execSQL(
        """CREATE TABLE catatan(
            id TEXT PRIMARY KEY, saat INTEGER NOT NULL, jenis TEXT NOT NULL, nama TEXT NOT NULL,
            jumlah REAL NOT NULL CHECK(jumlah > 0), satuan TEXT NOT NULL, nilai_rp INTEGER)""",
    )

    override fun onUpgrade(db: SQLiteDatabase, lama: Int, baru: Int) = Unit

    override fun baca(): List<Catatan> =
        readableDatabase.rawQuery("SELECT id, saat, jenis, nama, jumlah, satuan, nilai_rp FROM catatan", null).use { k ->
            buildList {
                while (k.moveToNext()) {
                    val jenis = JenisCatatan.entries.find { it.kode == k.getString(2) } ?: continue
                    add(
                        Catatan(
                            k.getString(0), Instant.ofEpochMilli(k.getLong(1)), jenis, k.getString(3),
                            k.getDouble(4), k.getString(5), if (k.isNull(6)) null else k.getLong(6),
                        ),
                    )
                }
            }
        }

    override fun simpan(c: Catatan) {
        val isi = ContentValues().apply {
            put("id", c.id)
            put("saat", c.saat.toEpochMilli())
            put("jenis", c.jenis.kode)
            put("nama", c.nama)
            put("jumlah", c.jumlah)
            put("satuan", c.satuan)
            put("nilai_rp", c.nilaiRp)
        }
        writableDatabase.insertWithOnConflict("catatan", null, isi, SQLiteDatabase.CONFLICT_REPLACE)
            .also { check(it >= 0) { "Catatan gagal disimpan" } }
    }

    override fun hapus(id: String) {
        writableDatabase.delete("catatan", "id = ?", arrayOf(id))
    }
}

/** Bahan atau menu yang bisa dipilih cepat, dengan harga terakhir per satuan bila diketahui. */
data class PilihanCepat(val nama: String, val satuan: String, val harga: Double?)

/** Semua catatan, yang terbaru di atas. Setiap perubahan langsung tersimpan di HP. */
class BukuCatatan(private val simpanan: SimpananCatatan, private val jam: () -> Instant = Instant::now) {
    private val daftar = mutableStateListOf<Catatan>().apply { addAll(simpanan.baca().sortedByDescending { it.saat }) }
    val isi: List<Catatan> get() = daftar

    fun sekarang(): Instant = jam()

    fun tambah(jenis: JenisCatatan, nama: String, jumlah: Double, satuan: String, nilaiRp: Long?): Catatan =
        Catatan(UUID.randomUUID().toString(), Instant.ofEpochMilli(jam().toEpochMilli()), jenis, nama, jumlah, satuan, nilaiRp).also(::simpan)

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
    fun hargaTerakhir(nama: String, satuan: String): Double? =
        daftar.firstOrNull { it.jenis == JenisCatatan.BELANJA && it.nama.equals(nama, true) && it.satuan == satuan && it.nilaiRp != null }
            ?.let { it.nilaiRp!! / it.jumlah }

    /** Yang baru dipakai di depan, supaya yang sering dicatat tidak perlu dicari. Paling banyak delapan [D]. */
    fun pilihan(belanja: Boolean, bawaan: List<PilihanCepat>): List<PilihanCepat> =
        (daftar.filter { (it.jenis == JenisCatatan.BELANJA) == belanja }.map { PilihanCepat(it.nama, it.satuan, null) } + bawaan)
            .distinctBy { it.nama.lowercase() }.take(8)
            .map { p ->
                val harga = hargaTerakhir(p.nama, p.satuan)
                    ?: bawaan.find { it.nama.equals(p.nama, true) && it.satuan == p.satuan }?.harga
                p.copy(harga = harga)
            }
}

fun nilai(harga: Double?, jumlah: Double): Long? = harga?.let { (it * jumlah).roundToLong() }
