package app.kloply.mesin

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/** Satu bahan di resep. [hargaSatuan] per satuan takar, misalnya Rp210 per gram. */
data class BahanResep(val nama: String, val jumlah: Double?, val satuan: String, val hargaSatuan: Double?)

data class RincianModal(val nama: String, val jumlah: Double, val satuan: String, val nilaiRp: Long)

sealed interface Modal {
    /** Belum ada satu pun takaran yang diisi. */
    data object BelumAda : Modal

    /** Harga bahan ini belum diisi. Modalnya tidak ditampilkan, supaya tidak terlihat lebih murah dari sebenarnya. */
    data class HargaKurang(val bahan: List<String>) : Modal
    data class Ada(val rp: Long, val rincian: List<RincianModal>) : Modal
}

/** Modal per porsi = jumlah (takaran × harga per satuan takar). Bahan tanpa takaran tidak ikut. */
fun hitungModal(resep: List<BahanResep>): Modal {
    val terisi = resep.filter { it.jumlah != null && it.jumlah > 0 }
    if (terisi.isEmpty()) return Modal.BelumAda
    val kurang = terisi.filter { it.hargaSatuan == null }
    if (kurang.isNotEmpty()) return Modal.HargaKurang(kurang.map { it.nama })
    return Modal.Ada(
        terisi.sumOf { it.jumlah!! * it.hargaSatuan!! }.roundToLong(),
        terisi.map { RincianModal(it.nama, it.jumlah!!, it.satuan, (it.jumlah * it.hargaSatuan!!).roundToLong()) },
    )
}

/** Untung per porsi dan bagian modal dari harga jual, dalam persen. */
data class Untung(val rp: Long, val persenModal: Int) {
    val rugi get() = rp < 0
    val besarnya get() = abs(rp)
}

fun hitungUntung(hargaJual: Long, modal: Long): Untung =
    Untung(hargaJual - modal, (modal * 100.0 / hargaJual).roundToInt())

/** Kemasan di bawah 100 gram atau ml hampir selalu maksudnya kg atau liter (butir 87) [D]. */
fun usulIsiKemasan(isi: Double, takar: String): Double? =
    if ((takar == "gram" || takar == "ml") && isi > 0 && isi < 100) isi * 1000 else null

/** Tulisan lain untuk satuan yang sudah dikenal, supaya "KG" dan "kilo" tidak dianggap satuan baru. */
private val SATUAN_BAKU = mapOf(
    "g" to "gram", "gr" to "gram", "grm" to "gram", "kilo" to "kg", "kilogram" to "kg", "l" to "liter", "ltr" to "liter", "lt" to "liter",
    "mililiter" to "ml", "cc" to "ml", "pack" to "pak", "bungkus" to "pak",
)

fun satuanBaku(teks: String): String = teks.trim().lowercase().replace(Regex("\\s+"), " ").let { kodeSatuan(it) ?: SATUAN_BAKU[it] ?: it }

/** Nama satuan buatan sendiri harus punya huruf; "12" hampir pasti isi kemasan yang salah kolom. */
fun satuanSah(teks: String): Boolean = teks.any { it.isLetter() }

/** Bagian yang terpakai dari satu kali timbang [S] (yield test, ilmu/01_food_cost_control.md). Null bila beratnya tidak masuk akal. */
fun hasilBersih(sebelum: Double?, sesudah: Double?): Double? =
    if (sebelum == null || sesudah == null || sebelum <= 0 || sesudah <= 0 || sesudah > sebelum) null else sesudah / sebelum

/** Isi kemasan yang sudah pasti; null bila perlu diisi pengguna. */
fun isiPasti(kemasan: String, takar: String): Double? = when {
    kemasan == takar -> 1.0
    kemasan == "kg" && takar == "gram" || kemasan == "liter" && takar == "ml" -> 1000.0
    else -> null
}
