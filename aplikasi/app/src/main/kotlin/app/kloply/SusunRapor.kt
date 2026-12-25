package app.kloply

import app.kloply.mesin.HasilRapor
import app.kloply.mesin.MenuJual
import app.kloply.mesin.Modal
import app.kloply.mesin.PesanAntar
import app.kloply.mesin.Rentang
import app.kloply.mesin.hargaDenganPromo
import app.kloply.mesin.hitungRapor
import java.time.LocalDate
import kotlin.math.roundToLong

/** Yang belum ada pada menu yang terjual, sehingga untungnya belum bisa dihitung. */
enum class Kurang { HARGA, RESEP, HARGA_BAHAN }

data class MenuKurang(val id: String, val nama: String, val terjual: Double, val kurang: Kurang)

/** Kenapa menunya belum digolongkan. Alasannya ditulis, dan angka yang sudah ada tetap tampil. */
enum class BelumRapor { TANPA_MENU, NOL, BELUM_LENGKAP, SEDIKIT, HARGA_BERUBAH, PENDEK, SAMA }

data class RaporKelompok(
    val kelompok: Kelompok,
    val rentang: Rentang,
    /** Banyaknya hari yang punya catatan penjualan. */
    val hariJualan: Int,
    val hasil: HasilRapor,
    /** Null bila menunya sudah bisa digolongkan. */
    val belum: BelumRapor?,
    val belumLengkap: List<MenuKurang>,
    val hargaBerubah: List<String>,
    /** Ada di daftar menu, tetapi jumlah terjualnya tidak pernah ditulis di rentang ini. Tidak tahu bukan berarti nol. */
    val tanpaCatatan: List<String>,
    val resepContoh: Boolean,
    /** Ada total beberapa hari yang melewati ujung rentang, jadi dibagi rata per hari (perkiraan). */
    val dibagiRata: Boolean,
    /** Harga jual rata-rata yang tercatat, sebelum dikurangi promo dan potongan pesan antar. */
    val hargaTercatat: Map<String, Long> = emptyMap(),
    /** Uang yang diterima dari tiap rupiah harga jual; di bawah 1 bila ada potongan pesan antar. */
    val sisa: Double = 1.0,
    /** Menu yang resepnya diganti setelah rentang ini mulai. Modalnya memakai resep yang sekarang. */
    val resepDiganti: List<Pair<String, LocalDate>> = emptyList(),
)

/** Syarat tampil Rapor Menu, aturan Kloply [D] (01_mekanisme.md §10): dua akhir pekan ikut terhitung. */
const val HARI_RAPOR = 14
private const val MENU_RAPOR = 3

/** Tanggal yang punya catatan penjualan, dari yang terlama. */
fun hariJualan(penjualan: List<Penjualan>): List<LocalDate> = penjualan.flatMap { it.rentang.hari }.distinct().sorted()

private class Jumlah(var porsi: Double = 0.0, var rupiah: Double = 0.0, val harga: MutableSet<Long> = HashSet(), var tanpaHarga: Boolean = false)

/**
 * Rapor satu kelompok menu (01_mekanisme.md §10). Yang ikut adalah menu yang masih ada di daftar dan jumlah
 * terjualnya ditulis di rentang ini, termasuk yang ditulis 0. Harganya bersih: sudah dikurangi promo dan potongan pesan antar.
 */
fun susunRapor(
    kelompok: Kelompok,
    rentang: Rentang,
    penjualan: List<Penjualan>,
    daftar: DaftarMenu,
    antar: PesanAntar? = null,
    promo: List<Promo> = emptyList(),
    /** Id menu dan tanggal resepnya terakhir diganti. */
    gantiResep: Map<String, LocalDate> = emptyMap(),
): RaporKelompok {
    val menu = daftar.menu.filter { it.kelompok == kelompok }
    val dariId = menu.associateBy { it.id }
    val jumlah = HashMap<String, Jumlah>()
    var dibagi = false
    var hari = 0L
    penjualan.forEach { p ->
        val kena = p.rentang.irisan(rentang)
        if (kena == 0L) return@forEach
        if (kena < p.rentang.lama) dibagi = true
        // Satu tanggal hanya ada di satu catatan penjualan, jadi tidak terhitung dua kali.
        hari += kena
        p.isi.forEach { t ->
            val m = dariId[t.menuId] ?: return@forEach
            val j = jumlah.getOrPut(m.id) { Jumlah() }
            if (t.jumlah == 0L) return@forEach
            val porsi = t.jumlah * kena.toDouble() / p.rentang.lama
            j.porsi += porsi
            // Penjualan yang dicatat sebelum harganya diisi memakai harga sekarang.
            val harga = t.harga ?: m.hargaJual
            if (harga == null) {
                j.tanpaHarga = true
            } else {
                j.rupiah += porsi * harga
                j.harga += harga
            }
        }
    }

    val lengkap = ArrayList<MenuJual>()
    val belumLengkap = ArrayList<MenuKurang>()
    val berubah = ArrayList<String>()
    val tercatat = HashMap<String, Long>()
    val sisa = antar?.sisa ?: 1.0
    var contoh = false
    menu.forEach { m ->
        val j = jumlah[m.id] ?: return@forEach
        val harga = if (j.tanpaHarga) null else if (j.porsi > 0) (j.rupiah / j.porsi).roundToLong() else m.hargaJual
        val modal = daftar.modal(m)
        when {
            modal is Modal.BelumAda -> belumLengkap += MenuKurang(m.id, m.nama, j.porsi, Kurang.RESEP)
            harga == null -> belumLengkap += MenuKurang(m.id, m.nama, j.porsi, Kurang.HARGA)
            modal is Modal.HargaKurang -> belumLengkap += MenuKurang(m.id, m.nama, j.porsi, Kurang.HARGA_BAHAN)
            modal is Modal.Ada -> {
                val kena = promo.filter { it.menuId == m.id && it.rentang.bentrok(rentang) }
                val porsiPromo = kena.sumOf { it.porsi * it.rentang.irisan(rentang) / it.rentang.lama }
                val hargaPromo = if (porsiPromo > 0) kena.sumOf { it.harga * it.porsi * it.rentang.irisan(rentang) / it.rentang.lama } / porsiPromo else 0.0
                tercatat[m.id] = harga
                lengkap += MenuJual(m.id, m.nama, j.porsi, (hargaDenganPromo(harga.toDouble(), j.porsi, porsiPromo, hargaPromo.roundToLong()) * sisa).roundToLong(), modal.rp)
                if (j.harga.size > 1) berubah += m.nama
                if (m.contoh) contoh = true
            }
        }
    }

    val hasil = hitungRapor(lengkap)
    val laku = lengkap.count { it.terjual > 0 }
    return RaporKelompok(
        kelompok, rentang, hari.toInt(), hasil,
        when {
            menu.isEmpty() -> BelumRapor.TANPA_MENU
            laku == 0 && belumLengkap.none { it.terjual > 0 } -> BelumRapor.NOL
            belumLengkap.isNotEmpty() -> BelumRapor.BELUM_LENGKAP
            laku < MENU_RAPOR -> BelumRapor.SEDIKIT
            berubah.isNotEmpty() -> BelumRapor.HARGA_BERUBAH
            hari < HARI_RAPOR -> BelumRapor.PENDEK
            hasil.samaSemua -> BelumRapor.SAMA
            else -> null
        },
        belumLengkap, berubah, menu.filter { it.id !in jumlah }.map { it.nama }, contoh, dibagi, tercatat, sisa,
        lengkap.filter { it.terjual > 0 }.mapNotNull { m -> gantiResep[m.id]?.takeIf { it > rentang.dari }?.let { m.nama to it } },
    )
}
