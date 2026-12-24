package app.kloply

import androidx.core.content.FileProvider

/** Lima belas bahan dengan tempat simpan, untuk menguji daftar yang panjang. */
object HitungUji {
    val hitungan = listOf(
        BahanHitung("Susu UHT full cream", "kotak", "1 liter", "Kulkas bar", 7.5),
        BahanHitung("Susu kental manis putih 490\u00A0gram", "kaleng", null, "Kulkas bar", 9.0),
        BahanHitung("Krimer cair", "kotak", null, "Kulkas bar", 4.0),
        BahanHitung("Susu oat", "kotak", null, "Kulkas bar", 3.0),
        BahanHitung("Gula aren cair", "botol", "1 liter", "Rak kering", 7.0),
        BahanHitung("Espresso blend", "pak", "1 kg", "Rak kering", 4.0),
        BahanHitung("Sirup karamel", "botol", "750 ml", "Rak kering", 3.0),
        BahanHitung("Sirup pandan", "botol", null, "Rak kering", 3.0),
        BahanHitung("Bubuk cokelat", "pak", "1 kg", "Rak kering", 2.0),
        BahanHitung("Matcha bubuk", "pak", "100 gram", "Rak kering", 5.0),
        BahanHitung("Gelas plastik 16\u00A0oz", "slop", null, "Rak kering", 14.0),
        BahanHitung("Roti tawar", "bungkus", null, "Rak kering", 6.0),
        BahanHitung("Es krim vanila", "bak", "5 liter", "Freezer", 2.0),
        BahanHitung("Kentang beku", "pak", null, "Freezer", 5.0),
        BahanHitung("Nugget ayam", "pak", null, "Freezer", 4.0),
    )
}

/**
 * FileProvider mengingat letak foldernya selama prosesnya hidup. Di HP letaknya tetap, tetapi setiap tes Robolectric memakai
 * folder baru, jadi ingatan dari tes sebelumnya dihapus dulu.
 */
internal fun lupakanLetakBerkas() {
    val ingatan = FileProvider::class.java.getDeclaredField("sCache").apply { isAccessible = true }.get(null) as MutableMap<*, *>
    ingatan.clear()
}
