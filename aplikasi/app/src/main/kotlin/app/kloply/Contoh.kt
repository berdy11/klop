package app.kloply

import app.kloply.mesin.Belanja
import app.kloply.mesin.HasilSelisih
import app.kloply.mesin.PeriodeBahan
import app.kloply.mesin.Status
import app.kloply.mesin.hitungSelisih
import app.kloply.mesin.nilaiStatus
import java.time.Instant
import java.time.LocalDateTime

data class BarisBahan(
    val nama: String,
    val satuan: String,
    val periode: PeriodeBahan,
    val riwayat: List<Double>,
    val petunjuk: String? = null,
) {
    val hasil: HasilSelisih = hitungSelisih(periode)
    val status: Status = nilaiStatus(hasil, riwayat).status
}

data class Laporan(
    val usaha: String,
    val rentang: String,
    val bahan: List<BarisBahan>,
    /** Bahan hilang minggu-minggu sebelumnya, dari yang terlama. */
    val mingguLalu: List<Pair<String, Long>>,
    /** Porsi biaya bahan yang ikut dihitung, 0 sampai 1. */
    val cakupan: Double,
) {
    val sudahJelasRp = bahan.sumOf { it.hasil.sudahJelasRp ?: 0 }
    val belumJelasRp = bahan.sumOf { it.hasil.belumJelasRp ?: 0 }
    val hilangRp = sudahJelasRp + belumJelasRp
    private val urut = bahan.sortedByDescending { it.hasil.hilangRp ?: 0 }
    val terbesar = urut.filter { (it.hasil.hilangRp ?: 0) > 0 }.take(3)
    val lainnya = urut.drop(terbesar.size)
}

/**
 * Data contoh, dipakai sampai penyimpanan data selesai. Layar selalu menuliskan "data contoh".
 * Angkanya mengikuti prototipe; semua rupiah dan status dihitung oleh :mesin.
 */
object Contoh {
    private val normal = listOf(0.02, 0.03, 0.025, 0.02)

    val laporan = Laporan(
        usaha = "Kedai Teduh",
        rentang = "12–18 Des",
        cakupan = 0.82,
        mingguLalu = listOf(
            "9 Nov" to 520_000L, "16 Nov" to 610_000L, "23 Nov" to 455_000L,
            "30 Nov" to 540_000L, "7 Des" to 488_000L,
        ),
        bahan = listOf(
            BarisBahan(
                "Susu UHT full cream", "liter",
                PeriodeBahan(18.0, 18_500.0, listOf(Belanja(96.0, 1_776_000)), stokAkhir = 7.5, seharusnya = 96.0, terbuang = 2.0),
                normal, "Mungkin takaran lebih dari resep, atau ada yang basi belum dicatat.",
            ),
            BarisBahan(
                "Gula aren cair", "liter",
                PeriodeBahan(4.0, 58_000.0, listOf(Belanja(12.0, 696_000)), stokAkhir = 7.0, seharusnya = 7.8),
                listOf(0.08, 0.09, 0.10, 0.08), "Coba cek takaran gula di resep dengan Uji takar.",
            ),
            BarisBahan(
                "Espresso blend", "kg",
                PeriodeBahan(2.6, 210_000.0, listOf(Belanja(8.0, 1_680_000)), stokAkhir = 4.0, seharusnya = 6.3),
                listOf(0.03, 0.04, 0.03, 0.04), "Mungkin ada espresso yang dibuang saat kalibrasi gilingan.",
            ),
            BarisBahan(
                "Susu kental manis putih 490\u00A0gram", "kaleng",
                PeriodeBahan(12.0, 12_000.0, listOf(Belanja(24.0, 288_000)), stokAkhir = 9.0, seharusnya = 26.0),
                listOf(0.04, 0.05, 0.04, 0.03),
            ),
            BarisBahan(
                "Bubuk cokelat", "kg",
                PeriodeBahan(3.0, 95_000.0, stokAkhir = 2.0, seharusnya = 1.0), normal,
            ),
            BarisBahan(
                "Matcha bubuk", "pak",
                PeriodeBahan(6.0, 85_000.0, stokAkhir = 5.0, seharusnya = 1.0), normal,
            ),
            BarisBahan(
                "Es krim vanila", "bak",
                PeriodeBahan(3.0, 95_000.0, stokAkhir = 2.0, seharusnya = 1.0), normal,
            ),
        ),
    )

    /** Bahan yang wajib dihitung, urut menurut tempatnya. */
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

    /** Jam hitung mengikuti zona waktu usaha [D]; contoh ini memakai zona waktu HP. */
    val hitungBerikut: LocalDateTime = LocalDateTime.of(2026, 12, 25, 21, 30)

    val riwayat = listOf(
        RiwayatHitung(Instant.parse("2026-12-18T14:34:00Z"), 15, "Rina"),
        RiwayatHitung(Instant.parse("2026-12-11T14:40:00Z"), 15, "Dimas"),
        RiwayatHitung(Instant.parse("2026-12-04T14:31:00Z"), 15, "Rina"),
    )

    // Takaran dan harga contoh mengikuti prototipe; modalnya selalu dihitung, tidak ditulis tangan.
    private fun bahan(id: String, nama: String, takar: String, kemasan: String, isi: Double, harga: Long) =
        Bahan("contoh-$id", nama, takar, kemasan, isi, harga, Instant.EPOCH, contoh = true)

    val bahan = listOf(
        bahan("espresso", "Espresso blend", "gram", "pak", 1000.0, 210_000),
        bahan("susu", "Susu UHT full cream", "ml", "kotak", 1000.0, 18_500),
        bahan("aren", "Gula aren cair", "ml", "botol", 1000.0, 58_000),
        bahan("pandan", "Sirup pandan", "ml", "botol", 1000.0, 61_800),
        bahan("eskrim", "Es krim vanila", "ml", "bak", 5000.0, 95_000),
        bahan("gelas", "Gelas, tutup, sedotan", "set", "set", 1.0, 1_400),
    )

    private fun menu(urutan: Int, nama: String, kelompok: Kelompok, harga: Long?, vararg resep: Pair<String, Double>) =
        Menu("contoh-menu-$urutan", nama, kelompok, harga, resep.map { IsiResep("contoh-${it.first}", it.second) }, urutan, contoh = true)

    val menu = listOf(
        menu(1, "Kopi susu gula aren", Kelompok.KOPI, 20_000, "espresso" to 18.0, "susu" to 150.0, "aren" to 25.0, "gelas" to 1.0),
        menu(2, "Cafe latte", Kelompok.KOPI, 25_000, "espresso" to 18.0, "susu" to 200.0, "gelas" to 1.0),
        menu(3, "Cappuccino", Kelompok.KOPI, 25_000, "espresso" to 18.0, "susu" to 150.0, "gelas" to 1.0),
        menu(4, "Americano", Kelompok.KOPI, 18_000, "espresso" to 18.0, "gelas" to 1.0),
        menu(5, "Es kopi pandan", Kelompok.KOPI, 28_000, "espresso" to 18.0, "susu" to 150.0, "pandan" to 25.0, "gelas" to 1.0),
        menu(6, "Kopi tubruk", Kelompok.KOPI, 12_000, "espresso" to 12.0, "gelas" to 1.0),
        menu(7, "Affogato", Kelompok.KOPI, 30_000, "espresso" to 18.0, "eskrim" to 120.0, "gelas" to 1.0),
        menu(8, "Cokelat susu", Kelompok.NON_KOPI, null),
        menu(9, "Matcha latte", Kelompok.NON_KOPI, null),
        menu(10, "Roti bakar cokelat", Kelompok.MAKANAN, null),
    )
}
