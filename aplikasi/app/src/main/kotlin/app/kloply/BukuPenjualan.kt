package app.kloply

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import app.kloply.mesin.Rentang
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.ribuan
import app.kloply.mesin.tanggalJual
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/** Nama dan harga jual ikut disimpan, supaya catatan lama tetap benar walau menunya diubah atau dihapus. */
data class Terjual(val menuId: String, val nama: String, val jumlah: Long, val harga: Long?)

data class Penjualan(val id: String, val rentang: Rentang, val saat: Instant, val isi: List<Terjual>) {
    val porsi = isi.sumOf { it.jumlah }

    /** Null bila ada menu terjual yang harganya belum diisi, supaya totalnya tidak terlihat lebih kecil. */
    val rupiah: Long? = nilaiJual(isi)
}

fun nilaiJual(isi: List<Terjual>): Long? =
    isi.filter { it.jumlah > 0 }.let { l -> if (l.any { it.harga == null }) null else l.sumOf { it.jumlah * it.harga!! } }

interface SimpananPenjualan {
    fun bacaPenjualan(): List<Penjualan>

    /** Menghapus dan menyimpan sekaligus: keduanya terjadi, atau tidak sama sekali. */
    fun gantiPenjualan(buang: List<Penjualan>, baru: List<Penjualan>)
}

/** Isian yang belum disimpan. */
interface SimpananDraf {
    fun baca(): Map<String, String>
    fun tulis(isi: Map<String, String>)
}

class DrafHp(konteks: Context, nama: String = "draf_penjualan") : SimpananDraf {
    private val berkas = konteks.getSharedPreferences(nama, Context.MODE_PRIVATE)

    override fun baca(): Map<String, String> = berkas.all.mapNotNull { (k, v) -> (v as? String)?.let { k to it } }.toMap()

    override fun tulis(isi: Map<String, String>) = berkas.edit {
        clear()
        isi.forEach { (k, v) -> putString(k, v) }
    }
}

/** Isian layar penjualan. Kosong berarti tidak tahu; 0 berarti memang tidak ada yang terjual. */
class IsianJual(val ubahId: String?, rentang: Rentang, awal: Map<String, String> = emptyMap()) {
    var rentang by mutableStateOf(rentang)
    private val isi = mutableStateMapOf<String, String>().apply { putAll(awal) }

    /** Tulisan apa adanya per id menu. */
    val teks: Map<String, String> get() = isi

    fun teks(id: String) = isi[id].orEmpty()

    fun tulis(id: String, t: String) {
        if (t.isBlank()) isi.remove(id) else isi[id] = t
    }

    fun ganti(semua: Map<String, String>) {
        isi.clear()
        isi.putAll(semua)
    }

    /** Porsi selalu angka bulat. */
    fun jumlah(id: String): Long? = bacaAngka(teks(id))?.takeIf { it >= 0 && it % 1 == 0.0 && it < 1e9 }?.toLong()

    fun salah(id: String) = teks(id).isNotBlank() && jumlah(id) == null

    /** Satu ketukan − dari 0 mengosongkan lagi. */
    fun geser(id: String, arah: Int) {
        val lama = jumlah(id)
        tulis(id, if (arah < 0 && (lama ?: 0) == 0L) "" else ribuan((lama ?: 0) + arah))
    }

    companion object {
        fun dari(p: Penjualan) = IsianJual(p.id, p.rentang, p.isi.associate { it.menuId to ribuan(it.jumlah) })

        val Penyimpan = listSaver<IsianJual?, String?>(
            save = { i ->
                if (i == null) emptyList()
                else listOf(i.ubahId, i.rentang.dari.toString(), i.rentang.sampai.toString()) + i.teks.flatMap { listOf(it.key, it.value) }
            },
            restore = { l ->
                if (l.isEmpty()) null
                else IsianJual(
                    l[0], Rentang(LocalDate.parse(l[1]!!), LocalDate.parse(l[2]!!)),
                    l.drop(3).chunked(2).associate { it[0]!! to it[1]!! },
                )
            },
        )
    }
}

/** Penjualan per tanggal, yang terakhir disimpan di atas. Satu tanggal hanya ada di satu catatan. */
class BukuPenjualan(
    private val simpanan: SimpananPenjualan,
    private val simpananDraf: SimpananDraf,
    val zona: ZoneId = ZoneId.systemDefault(),
    private val jam: () -> Instant = Instant::now,
) {
    private val daftar = mutableStateListOf<Penjualan>().apply { addAll(simpanan.bacaPenjualan().sortedByDescending { it.saat }) }
    val isi: List<Penjualan> get() = daftar

    private var draf by mutableStateOf(simpananDraf.baca())

    fun pernah(menuId: String) = daftar.any { p -> p.isi.any { it.menuId == menuId } }

    fun hariIni(): LocalDate = jam().atZone(zona).toLocalDate()

    /** Hari penjualan terakhir yang mungkin direkap sekarang. */
    fun terakhir(): LocalDate = tanggalJual(jam().atZone(zona))

    /** Banyaknya menu di isian yang belum disimpan. */
    fun terisiDraf(ada: (String) -> Boolean) = draf.keys.count { it.startsWith(MENU) && ada(it.removePrefix(MENU)) }

    /** Melanjutkan isian yang belum disimpan, dengan tanggal aslinya; bila tidak ada, mulai dari yang kosong. */
    fun mulai(): IsianJual {
        val dari = draf["dari"]
        val sampai = draf["sampai"]
        val isi = draf.filterKeys { it.startsWith(MENU) }.mapKeys { it.key.removePrefix(MENU) }
        if (isi.isEmpty() || dari == null || sampai == null) return IsianJual(null, Rentang(terakhir()))
        return IsianJual(null, Rentang(LocalDate.parse(dari), LocalDate.parse(sampai)), isi)
    }

    /** Hanya untuk penjualan baru; mengubah catatan lama tidak menimpa isian yang sedang ditunda. */
    fun simpanDraf(i: IsianJual) {
        if (i.ubahId != null) return
        draf = if (i.teks.isEmpty()) {
            emptyMap()
        } else {
            i.teks.mapKeys { MENU + it.key } + mapOf("dari" to i.rentang.dari.toString(), "sampai" to i.rentang.sampai.toString())
        }
        simpananDraf.tulis(draf)
    }

    fun hapusDraf() {
        draf = emptyMap()
        simpananDraf.tulis(draf)
    }

    fun bentrok(r: Rentang, kecuali: String?) = daftar.filter { it.id != kecuali && it.rentang.bentrok(r) }

    fun baru(r: Rentang, isi: List<Terjual>) =
        Penjualan(UUID.randomUUID().toString(), r, Instant.ofEpochMilli(jam().toEpochMilli()), isi)

    /** Mengganti [buang] dengan [p]; hasilnya mengembalikan keadaan semula. */
    fun simpan(p: Penjualan, buang: List<Penjualan>): () -> Unit {
        ganti(buang, listOf(p))
        return { ganti(listOf(p), buang) }
    }

    fun hapus(p: Penjualan): () -> Unit {
        ganti(listOf(p), emptyList())
        return { ganti(emptyList(), listOf(p)) }
    }

    private fun ganti(buang: List<Penjualan>, baru: List<Penjualan>) {
        simpanan.gantiPenjualan(buang, baru)
        val lepas = buang.map { it.id }.toSet()
        daftar.removeAll { it.id in lepas }
        daftar.addAll(baru)
        daftar.sortByDescending { it.saat }
    }

    private companion object { const val MENU = "menu:" }
}

/** Shift kedua ditambahkan ke yang pertama, menu per menu. */
fun gabungkan(lama: List<Terjual>, baru: List<Terjual>): List<Terjual> {
    val tambahan = baru.associateBy { it.menuId }
    val ada = lama.map { it.menuId }.toSet()
    return lama.map { l -> tambahan[l.menuId]?.let { it.copy(jumlah = l.jumlah + it.jumlah, harga = it.harga ?: l.harga) } ?: l } + baru.filter { it.menuId !in ada }
}
