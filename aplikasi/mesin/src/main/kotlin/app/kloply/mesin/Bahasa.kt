package app.kloply.mesin

import kotlin.math.abs

enum class Bahasa { ID, EN }

/**
 * Bahasa aplikasi yang sedang dipakai: menentukan tulisan angka, tanggal, jam, dan satuan, juga cara membaca angka yang diketik.
 * Diisi sebelum layar digambar. File dan catatan kasir tidak mengikutinya, karena bahasanya milik kasir, bukan milik HP ini.
 */
@Volatile
var bahasa: Bahasa = Bahasa.ID

/**
 * Satuan disimpan sebagai kode berbahasa Indonesia ("botol"), jadi catatan lama dan cadangan tetap cocok setelah bahasanya diganti.
 * Yang diterjemahkan hanya tampilannya: bentuk tunggal, lalu jamaknya.
 */
private val SATUAN_EN: Map<String, Pair<String, String>> = mapOf(
    "gram" to ("g" to "g"), "ml" to ("ml" to "ml"), "kg" to ("kg" to "kg"), "liter" to ("L" to "L"),
    "pak" to ("pack" to "packs"), "botol" to ("bottle" to "bottles"), "kotak" to ("carton" to "cartons"), "butir" to ("pc" to "pcs"),
    "potong" to ("piece" to "pieces"), "lembar" to ("sheet" to "sheets"), "ikat" to ("bunch" to "bunches"), "set" to ("set" to "sets"),
    "bak" to ("tub" to "tubs"), "kaleng" to ("can" to "cans"), "porsi" to ("serving" to "servings"),
    "bahan" to ("ingredient" to "ingredients"), "sendok teh" to ("teaspoon" to "teaspoons"), "sendok makan" to ("tablespoon" to "tablespoons"),
    "centong" to ("ladle" to "ladles"), "gelas" to ("cup" to "cups"),
)

/** Satuan yang ditulis dalam bahasa Inggris dikembalikan ke kodenya, supaya "bottle" dan "botol" tidak menjadi dua satuan. */
private val KODE_EN: Map<String, String> =
    SATUAN_EN.flatMap { (kode, nama) -> listOf(nama.first.lowercase() to kode, nama.second.lowercase() to kode) }.toMap() +
        mapOf("litre" to "liter", "litres" to "liter", "liters" to "liter", "grams" to "gram", "kilos" to "kg")

internal fun kodeSatuan(teks: String): String? = if (bahasa == Bahasa.EN) KODE_EN[teks] else null

/** "botol" → "bottle" atau "bottles" menurut [banyak]. Satuan buatan sendiri tampil seperti yang ditulis pengguna. */
fun satuanTampil(kode: String, banyak: Double = 1.0): String =
    if (bahasa == Bahasa.ID) kode else SATUAN_EN[kode]?.let { if (abs(banyak) == 1.0) it.first else it.second } ?: kode
