package app.kloply

import app.kloply.mesin.AturanStatus
import app.kloply.mesin.Bahasa
import app.kloply.mesin.Belanja
import app.kloply.mesin.HasilSelisih
import app.kloply.mesin.PeriodeBahan
import app.kloply.mesin.Status
import app.kloply.mesin.bahasa
import app.kloply.mesin.hitungSelisih
import app.kloply.mesin.nilaiStatus
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

data class BarisBahan(
    val nama: String,
    val satuan: String,
    val periode: PeriodeBahan,
    val riwayat: List<Double>,
    /** Null untuk data contoh. */
    val rincian: RincianBahan? = null,
    val aturan: AturanStatus = AturanStatus(),
    /** Terbuang yang biasanya dicatat selama ini, bila yang sekarang jauh di atasnya (01_mekanisme.md §3). */
    val terbuangBiasa: Long? = null,
) {
    val hasil: HasilSelisih = hitungSelisih(periode)
    val status: Status = nilaiStatus(hasil, riwayat, aturan).status
}

data class Laporan(
    val usaha: String,
    val rentang: String,
    val bahan: List<BarisBahan>,
    /** Bahan hilang minggu-minggu sebelumnya, dari yang terlama. Hanya untuk contoh; laporan sendiri memakai [LaporanSendiri.tren]. */
    val mingguLalu: List<Pair<String, Long>>,
    /** Porsi biaya bahan yang ikut dihitung, 0 sampai 1; null bila tidak ada biaya yang tercatat. */
    val cakupan: Double?,
    /** Null untuk laporan contoh. */
    val sendiri: LaporanSendiri? = null,
) {
    val sudahJelasRp = bahan.sumOf { it.hasil.sudahJelasRp ?: 0 }
    val belumJelasRp = bahan.sumOf { it.hasil.belumJelasRp ?: 0 }
    val hilangRp = sudahJelasRp + belumJelasRp
    private val urut = bahan.sortedByDescending { it.hasil.hilangRp ?: 0 }
    val terbesar = urut.filter { (it.hasil.hilangRp ?: 0) > 0 }.take(3)
    val lainnya = urut.drop(terbesar.size)
}

/** Isi contoh yang ikut bahasa aplikasi. Yang sudah terpasang di menu pengguna tidak ikut berganti nama. */
internal fun menurutBahasa(id: String, en: String) = if (bahasa == Bahasa.EN) en else id

/** Dibuat sekali untuk setiap bahasa. */
private class PerBahasa<T : Any>(private val buat: () -> T) {
    private val siap = ConcurrentHashMap<Bahasa, T>()
    val kini: T get() = siap.getOrPut(bahasa, buat)
}

/**
 * Data contoh, tampil di Beranda sampai stok pertama dihitung. Layar selalu menuliskan "data contoh".
 * Angkanya mengikuti prototipe; semua rupiah dan status dihitung oleh :mesin.
 */
object Contoh {
    private val normal = listOf(0.02, 0.03, 0.025, 0.02)

    private val laporanSiap = PerBahasa {
        Laporan(
            usaha = "Kedai Teduh",
            rentang = menurutBahasa("12–18 Des", "Dec 12–18"),
            cakupan = 0.82,
            mingguLalu = listOf(
                menurutBahasa("9 Nov", "Nov 9") to 520_000L, menurutBahasa("16 Nov", "Nov 16") to 610_000L, menurutBahasa("23 Nov", "Nov 23") to 455_000L,
                menurutBahasa("30 Nov", "Nov 30") to 540_000L, menurutBahasa("7 Des", "Dec 7") to 488_000L,
            ),
            bahan = listOf(
                BarisBahan(
                    menurutBahasa("Susu UHT full cream", "Full cream UHT milk"), "liter",
                    PeriodeBahan(18.0, 18_500.0, listOf(Belanja(96.0, 1_776_000)), stokAkhir = 7.5, seharusnya = 96.0, terbuang = 2.0),
                    normal,
                ),
                BarisBahan(
                    menurutBahasa("Gula aren cair", "Liquid palm sugar"), "liter",
                    PeriodeBahan(4.0, 58_000.0, listOf(Belanja(12.0, 696_000)), stokAkhir = 7.0, seharusnya = 7.8),
                    listOf(0.08, 0.09, 0.10, 0.08),
                ),
                BarisBahan(
                    "Espresso blend", "kg",
                    PeriodeBahan(2.6, 210_000.0, listOf(Belanja(8.0, 1_680_000)), stokAkhir = 4.0, seharusnya = 6.3),
                    listOf(0.03, 0.04, 0.03, 0.04),
                ),
                BarisBahan(
                    menurutBahasa("Susu kental manis putih 490\u00A0gram", "Sweetened condensed milk 490\u00A0g"), "kaleng",
                    PeriodeBahan(12.0, 12_000.0, listOf(Belanja(24.0, 288_000)), stokAkhir = 9.0, seharusnya = 26.0),
                    listOf(0.04, 0.05, 0.04, 0.03),
                ),
                BarisBahan(
                    menurutBahasa("Bubuk cokelat", "Cocoa powder"), "kg",
                    PeriodeBahan(3.0, 95_000.0, stokAkhir = 2.0, seharusnya = 1.0), normal,
                ),
                BarisBahan(
                    menurutBahasa("Matcha bubuk", "Matcha powder"), "pak",
                    PeriodeBahan(6.0, 85_000.0, stokAkhir = 5.0, seharusnya = 1.0), normal,
                ),
                BarisBahan(
                    menurutBahasa("Es krim vanila", "Vanilla ice cream"), "bak",
                    PeriodeBahan(3.0, 95_000.0, stokAkhir = 2.0, seharusnya = 1.0), normal,
                ),
            ),
        )
    }
    val laporan get() = laporanSiap.kini

    // Takaran dan harga contoh mengikuti prototipe; modalnya selalu dihitung, tidak ditulis tangan.
    private fun bahan(id: String, nama: String, takar: String, kemasan: String, isi: Double, harga: Long) =
        Bahan("contoh-$id", nama, takar, kemasan, isi, harga, Instant.EPOCH, contoh = true)

    private val bahanSiap = PerBahasa {
        listOf(
            bahan("espresso", "Espresso blend", "gram", "pak", 1000.0, 210_000),
            bahan("susu", menurutBahasa("Susu UHT full cream", "Full cream UHT milk"), "ml", "kotak", 1000.0, 18_500),
            bahan("aren", menurutBahasa("Gula aren cair", "Liquid palm sugar"), "ml", "botol", 1000.0, 58_000),
            bahan("pandan", menurutBahasa("Sirup pandan", "Pandan syrup"), "ml", "botol", 1000.0, 61_800),
            bahan("eskrim", menurutBahasa("Es krim vanila", "Vanilla ice cream"), "ml", "bak", 5000.0, 95_000),
            bahan("gelas", menurutBahasa("Gelas, tutup, sedotan", "Cup, lid, straw"), "set", "set", 1.0, 1_400),
        )
    }
    val bahan get() = bahanSiap.kini

    private fun menu(urutan: Int, nama: String, kelompok: Kelompok, harga: Long?, vararg resep: Pair<String, Double>) =
        Menu("contoh-menu-$urutan", nama, kelompok, harga, resep.map { IsiResep("contoh-${it.first}", it.second) }, urutan, contoh = true)

    private val menuSiap = PerBahasa {
        listOf(
            menu(1, menurutBahasa("Kopi susu gula aren", "Palm sugar milk coffee"), Kelompok.KOPI, 20_000, "espresso" to 18.0, "susu" to 150.0, "aren" to 25.0, "gelas" to 1.0),
            menu(2, "Cafe latte", Kelompok.KOPI, 25_000, "espresso" to 18.0, "susu" to 200.0, "gelas" to 1.0),
            menu(3, "Cappuccino", Kelompok.KOPI, 25_000, "espresso" to 18.0, "susu" to 150.0, "gelas" to 1.0),
            menu(4, "Americano", Kelompok.KOPI, 18_000, "espresso" to 18.0, "gelas" to 1.0),
            menu(5, menurutBahasa("Es kopi pandan", "Iced pandan coffee"), Kelompok.KOPI, 28_000, "espresso" to 18.0, "susu" to 150.0, "pandan" to 25.0, "gelas" to 1.0),
            menu(6, menurutBahasa("Kopi tubruk", "Tubruk coffee"), Kelompok.KOPI, 12_000, "espresso" to 12.0, "gelas" to 1.0),
            menu(7, "Affogato", Kelompok.KOPI, 30_000, "espresso" to 18.0, "eskrim" to 120.0, "gelas" to 1.0),
            menu(8, menurutBahasa("Cokelat susu", "Chocolate milk"), Kelompok.NON_KOPI, null),
            menu(9, "Matcha latte", Kelompok.NON_KOPI, null),
            menu(10, menurutBahasa("Roti bakar cokelat", "Chocolate toast"), Kelompok.MAKANAN, null),
        )
    }
    val menu get() = menuSiap.kini
}
