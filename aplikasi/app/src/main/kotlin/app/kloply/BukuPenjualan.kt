package app.kloply

import android.content.Context
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import app.kloply.mesin.Negara
import app.kloply.mesin.Rentang
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.kunciKasir
import app.kloply.mesin.negara
import app.kloply.mesin.ribuan
import app.kloply.mesin.tanggalJual
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/** Nama dan harga jual ikut disimpan, supaya catatan lama tetap benar walau menunya diubah atau dihapus. */
data class Terjual(val menuId: String, val nama: String, val jumlah: Long, val harga: Long?)

/**
 * Nama di laporan kasir yang belum dicocokkan ke menu. Penjualannya ditahan: tersimpan, tetapi belum ikut dihitung (butir 87).
 */
data class BelumCocok(val nama: String, val jumlah: Long, val harga: Long?)

/** Jawaban pengguna untuk satu nama di laporan kasir, supaya tidak ditanya lagi. [menuId] null: nama itu diabaikan. */
data class Padanan(val nama: String, val menuId: String?) {
    val kunci: String get() = kunciKasir(nama)
}

/** Satu nama yang menunggu dicocokkan, dijumlahkan dari semua tanggal. */
data class PerluCocok(val nama: String, val jumlah: Long)

data class Penjualan(
    val id: String,
    val rentang: Rentang,
    /** Sama untuk semua tanggal yang diambil dari satu laporan. */
    val saat: Instant,
    val isi: List<Terjual>,
    val belum: List<BelumCocok> = emptyList(),
    val cabang: String = Cabang.PERTAMA,
    /** Nama tambahan menu di laporan kasir yang bahannya tidak ikut dihitung, paling banyak [EKSTRA_DISIMPAN]. */
    val ekstra: List<String> = emptyList(),
) {
    val porsi = isi.sumOf { it.jumlah }

    /** Null bila ada menu terjual yang harganya belum diisi, supaya totalnya tidak terlihat lebih kecil. */
    val rupiah: Long? = nilaiJual(isi)
}

const val EKSTRA_DISIMPAN = 5

fun nilaiJual(isi: List<Terjual>): Long? =
    isi.filter { it.jumlah > 0 }.let { l -> if (l.any { it.harga == null }) null else l.sumOf { it.jumlah * it.harga!! } }

interface SimpananPenjualan {
    fun bacaPenjualan(): List<Penjualan>

    /** Menghapus dan menyimpan sekaligus: keduanya terjadi, atau tidak sama sekali. */
    fun gantiPenjualan(buang: List<Penjualan>, baru: List<Penjualan>)

    fun bacaPadanan(): List<Padanan> = emptyList()
    fun simpanPadanan(p: Padanan) = Unit
    fun hapusPadanan(kunci: String) = Unit
}

/** Isian yang belum disimpan. */
interface SimpananDraf {
    fun baca(): Map<String, String>
    fun tulis(isi: Map<String, String>)
}

/** Nama simpanan yang isinya berbeda di tiap cabang. */
internal fun perCabang(nama: String, cabang: String) = if (cabang == Cabang.PERTAMA) nama else "${nama}_$cabang"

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
    val cabang: String = Cabang.PERTAMA,
    private val jam: () -> Instant = Instant::now,
) {
    private val daftar = mutableStateListOf<Penjualan>().apply { addAll(simpanan.bacaPenjualan().sortedByDescending { it.saat }) }

    /** Semua cabang, untuk dicadangkan dan dibandingkan. */
    val semua: List<Penjualan> get() = daftar

    /** Penjualan cabang yang sedang dibuka. */
    val isi: List<Penjualan> by derivedStateOf { daftar.filter { it.cabang == cabang } }

    /** Mengganti isinya dengan yang sudah tersimpan di basis data. */
    internal fun pasang(baru: List<Penjualan>, padanan: List<Padanan>) {
        daftar.clear()
        daftar.addAll(baru.sortedByDescending { it.saat })
        ingatan.clear()
        padanan.forEach { ingatan[it.kunci] = it }
    }

    private var draf by mutableStateOf(menurutNegara(simpananDraf.baca()))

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
            i.teks.mapKeys { MENU + it.key } + listOfNotNull(
                "dari" to i.rentang.dari.toString(), "sampai" to i.rentang.sampai.toString(), ("negara" to negara.kode).takeIf { negara != Negara.INDONESIA },
            )
        }
        simpananDraf.tulis(draf)
    }

    /** Setelah negaranya diganti, angka yang sudah diketik ditulis dengan tanda bacanya yang baru. */
    fun tulisUlangDraf() {
        if (draf.isEmpty()) return
        draf = menurutNegara(draf) - "bahasa" - "negara" + listOfNotNull(("negara" to negara.kode).takeIf { negara != Negara.INDONESIA })
        simpananDraf.tulis(draf)
    }

    fun hapusDraf() {
        draf = emptyMap()
        simpananDraf.tulis(draf)
    }

    fun bentrok(r: Rentang, kecuali: String?) = isi.filter { it.id != kecuali && it.rentang.bentrok(r) }

    /** Waktu menyimpan. Semua tanggal dari satu laporan memakai waktu yang sama. */
    fun saatIni(): Instant = Instant.ofEpochMilli(jam().toEpochMilli())

    fun baru(r: Rentang, isi: List<Terjual>, belum: List<BelumCocok> = emptyList(), saat: Instant = saatIni(), ekstra: List<String> = emptyList()) =
        Penjualan(UUID.randomUUID().toString(), r, saat, isi, belum, cabang, ekstra.distinct().take(EKSTRA_DISIMPAN))

    /** Mengganti [buang] dengan [p]; hasilnya mengembalikan keadaan semula. */
    fun simpan(p: Penjualan, buang: List<Penjualan>): () -> Unit = simpan(listOf(p), buang)

    fun simpan(baru: List<Penjualan>, buang: List<Penjualan>): () -> Unit {
        ganti(buang, baru)
        return { ganti(baru, buang) }
    }

    fun hapus(p: Penjualan): () -> Unit = simpan(emptyList(), listOf(p))

    /** Semua tanggal yang diambil dari laporan yang sama dengan [p], dari yang terlama. */
    fun serombongan(p: Penjualan): List<Penjualan> = isi.filter { it.saat == p.saat }.sortedBy { it.rentang.dari }

    // ---------- Nama di laporan kasir ----------

    private val ingatan = mutableStateMapOf<String, Padanan>().apply { simpanan.bacaPadanan().forEach { put(it.kunci, it) } }

    /** Semua jawaban, untuk dicadangkan. */
    val semuaPadanan: List<Padanan> get() = ingatan.values.sortedBy { it.kunci }

    fun padanan(nama: String): Padanan? = ingatan[kunciKasir(nama)]

    /** Nama yang bukan menu, misalnya "Biaya bungkus". */
    fun diabaikan(nama: String) = padanan(nama)?.let { it.menuId == null } == true

    /** Hasilnya mengembalikan jawaban sebelumnya. */
    fun ingat(p: Padanan): () -> Unit {
        val lama = ingatan[p.kunci]
        simpanan.simpanPadanan(p)
        ingatan[p.kunci] = p
        return { if (lama == null) lupakan(p.nama) else ingat(lama) }
    }

    fun lupakan(nama: String) {
        val kunci = kunciKasir(nama)
        simpanan.hapusPadanan(kunci)
        ingatan.remove(kunci)
    }

    /** Yang paling banyak terjual di atas. Yang diabaikan tidak ditanyakan lagi. */
    val perluCocok: List<PerluCocok> by derivedStateOf {
        isi.flatMap { it.belum }.groupBy { kunciKasir(it.nama) }.filterKeys { k -> ingatan[k].let { it == null || it.menuId != null } }
            .map { (_, l) -> PerluCocok(l.first().nama, l.sumOf { it.jumlah }) }.sortedByDescending { it.jumlah }
    }

    /** Harga per porsi yang tertulis di laporan untuk nama yang belum cocok. */
    fun hargaKasir(nama: String): Long? = kunciKasir(nama).let { k -> daftar.firstNotNullOfOrNull { p -> p.belum.firstOrNull { it.harga != null && kunciKasir(it.nama) == k }?.harga } }

    /** Penjualan yang tadinya ditahan ikut dihitung sebagai [menu]; null berarti nama itu diabaikan. */
    fun cocokkan(nama: String, menu: Menu?): () -> Unit {
        val lupa = ingat(Padanan(nama, menu?.id))
        if (menu == null) return lupa
        val kunci = kunciKasir(nama)
        val lama = daftar.filter { p -> p.belum.any { kunciKasir(it.nama) == kunci } }
        val baru = lama.map { p ->
            val (cocok, sisa) = p.belum.partition { kunciKasir(it.nama) == kunci }
            val tambahan = Terjual(menu.id, menu.nama, cocok.sumOf { it.jumlah }, menu.hargaJual ?: cocok.firstNotNullOfOrNull { it.harga })
            p.copy(isi = gabungkan(p.isi, listOf(tambahan)), belum = sisa)
        }
        ganti(lama, baru)
        return { ganti(baru, lama); lupa() }
    }

    private fun ganti(buang: List<Penjualan>, baru: List<Penjualan>) {
        simpanan.gantiPenjualan(buang, baru)
        val lepas = buang.map { it.id }.toSet()
        daftar.removeAll { it.id in lepas }
        daftar.addAll(baru)
        daftar.sortByDescending { it.saat }
    }

    private companion object {
        const val MENU = "menu:"

        /** "1.250" yang diketik saat negaranya Indonesia menjadi "1,250" setelah negaranya diganti ke Amerika, dan sebaliknya. */
        fun menurutNegara(isi: Map<String, String>): Map<String, String> {
            // Versi lama mengikuti bahasa, dan bahasa lain saat itu hanya Inggris.
            val lama = Negara.dari(isi["negara"] ?: "US".takeIf { "bahasa" in isi }) ?: Negara.INDONESIA
            if (lama == negara) return isi
            return isi.mapValues { (k, v) -> if (k.startsWith(MENU)) bacaAngka(v, lama)?.let { angka(it) } ?: v else v }
        }
    }
}

/** Shift kedua ditambahkan ke yang pertama, menu per menu. */
fun gabungkan(lama: List<Terjual>, baru: List<Terjual>): List<Terjual> {
    val tambahan = baru.associateBy { it.menuId }
    val ada = lama.map { it.menuId }.toSet()
    return lama.map { l -> tambahan[l.menuId]?.let { it.copy(jumlah = l.jumlah + it.jumlah, harga = it.harga ?: l.harga) } ?: l } + baru.filter { it.menuId !in ada }
}
