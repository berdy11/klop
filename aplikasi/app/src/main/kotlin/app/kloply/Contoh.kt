package app.kloply

import app.kloply.mesin.AturanStatus
import app.kloply.mesin.Bahasa
import app.kloply.mesin.Belanja
import app.kloply.mesin.HasilSelisih
import app.kloply.mesin.PeriodeBahan
import app.kloply.mesin.Rentang
import app.kloply.mesin.Status
import app.kloply.mesin.bahasa
import app.kloply.mesin.hitungSelisih
import app.kloply.mesin.negara
import app.kloply.mesin.nilaiStatus
import app.kloply.mesin.setara
import app.kloply.mesin.tanggalRentang
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToLong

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
    /** Terisi hanya di laporan contoh. */
    val contoh: WaktuLaporan? = null,
    /** Porsi biaya bahan yang ikut dihitung, 0 sampai 1; null bila tidak ada biaya yang tercatat. */
    val cakupan: Double?,
    /** Null untuk laporan contoh. */
    val sendiri: LaporanSendiri? = null,
) {
    val waktu: WaktuLaporan? get() = sendiri ?: contoh

    val sudahJelasRp = bahan.sumOf { it.hasil.sudahJelasRp ?: 0 }
    val belumJelasRp = bahan.sumOf { it.hasil.belumJelasRp ?: 0 }
    val hilangRp = sudahJelasRp + belumJelasRp
    private val urut = bahan.sortedByDescending { it.hasil.hilangRp ?: 0 }
    val terbesar = urut.filter { (it.hasil.hilangRp ?: 0) > 0 }.take(3)
    val lainnya = urut.drop(terbesar.size)
}

/** Isi contoh yang ikut bahasa aplikasi; selain Indonesia memakai nama Inggris [D]. Yang sudah terpasang di menu pengguna tidak ikut berganti nama. */
internal fun menurutBahasa(id: String, en: String) = if (bahasa == Bahasa.ID) id else en

/**
 * Harga contoh menurut mata uang usahanya, dalam satuan terkecilnya. Dolar Amerika ditulis sendiri: susu, kopi, dan es krim dari harga
 * rata-rata kota di Amerika, BLS Average Price Data, November 2026 (APU0000709112, APU0000717311, APU0000710411) [S], dibulatkan;
 * selebihnya [D]. Mata uang lain memakai [setara] [D]. Rupiah tidak berubah.
 */
private fun contohHarga(rupiah: Long, sen: Long): Long = if (negara.mataUang.kode == "USD") sen else setara(rupiah)

/** Dibuat sekali untuk setiap bahasa dan mata uang. */
private class PerBahasa<T : Any>(private val buat: () -> T) {
    private val siap = ConcurrentHashMap<Pair<Bahasa, String>, T>()
    val kini: T get() = siap.getOrPut(bahasa to negara.kode, buat)
}

/**
 * Data contoh, tampil di Beranda sampai stok pertama dihitung. Layar selalu menuliskan "data contoh".
 * Angkanya mengikuti prototipe; semua rupiah dan status dihitung oleh :mesin.
 */
object Contoh {
    private val normal = listOf(0.02, 0.03, 0.025, 0.02)

    /** Enam minggu contoh sampai Jumat 18 Desember. Tahunnya tidak pernah tampil. */
    val periode: List<Rentang> = LocalDate.of(2026, 12, 18).let { akhir -> List(6) { akhir.minusWeeks(5L - it) }.map { Rentang(it.minusDays(6), it) } }
    private val rupiahMinggu = listOf(520_000L, 610_000L, 455_000L, 540_000L, 488_000L, 412_000L)

    /** Minggu terbaru dihitung dari bahannya; minggu sebelumnya sebanding dengan yang di Indonesia. */
    private val totalSiap = PerBahasa {
        val terbaru = isiSiap.kini.sumOf { it.hilang * it.harga }
        rupiahMinggu.map { (terbaru * it / rupiahMinggu.last()).roundToLong() }
    }
    private val totalMinggu get() = totalSiap.kini

    /** Satu bahan di minggu terbaru: berapa yang hilang, dan berapa di antaranya yang tercatat terbuang. */
    private class Contohan(
        val nama: String, val satuan: String, rupiah: Long, sen: Long, val awal: Double, val akhir: Double, val seharusnya: Double,
        val hilang: Double = 0.0, val terbuang: Double = 0.0, val riwayat: List<Double> = normal,
    ) {
        val harga = contohHarga(rupiah, sen).toDouble()
    }

    private val isiSiap = PerBahasa {
        listOf(
            Contohan(menurutBahasa("Susu UHT full cream", "Full cream UHT milk"), "liter", 18_500, 110, 18.0, 7.5, 96.0, 10.5, 2.0),
            Contohan(menurutBahasa("Gula aren cair", "Liquid palm sugar"), "liter", 58_000, 900, 4.0, 7.0, 7.8, 1.2, riwayat = listOf(0.08, 0.09, 0.10, 0.08)),
            Contohan("Espresso blend", "kg", 210_000, 2_050, 2.6, 4.0, 6.3, 0.3, riwayat = listOf(0.03, 0.04, 0.03, 0.04)),
            Contohan(menurutBahasa("Krimer cair", "Liquid creamer"), "kotak", 22_000, 350, 3.0, 4.0, 9.0, 1.0, 1.0),
            Contohan(menurutBahasa("Susu oat", "Oat milk"), "liter", 38_000, 400, 3.0, 3.0, 10.0, 0.5, 0.5),
            Contohan(menurutBahasa("Gelas plastik 16\u00A0oz", "Plastic cup 16\u00A0oz"), "buah", 900, 12, 200.0, 150.0, 640.0, 20.0, 20.0),
            Contohan(menurutBahasa("Sirup karamel", "Caramel syrup"), "botol", 56_600, 900, 3.0, 3.0, 5.0, 0.25),
            Contohan(
                menurutBahasa("Susu kental manis putih 490\u00A0gram", "Sweetened condensed milk 490\u00A0g"), "kaleng", 12_000, 280, 12.0, 9.0, 26.0, 1.0,
                riwayat = listOf(0.04, 0.05, 0.04, 0.03),
            ),
            Contohan(menurutBahasa("Bubuk cokelat", "Cocoa powder"), "kg", 95_000, 1_400, 3.0, 2.0, 1.0),
            Contohan(menurutBahasa("Matcha bubuk", "Matcha powder"), "pak", 85_000, 1_800, 6.0, 5.0, 1.0),
            Contohan(menurutBahasa("Es krim vanila", "Vanilla ice cream"), "bak", 95_000, 1_500, 3.0, 2.0, 1.0),
            Contohan(menurutBahasa("Sirup pandan", "Pandan syrup"), "botol", 61_800, 900, 3.0, 2.0, 1.0),
        )
    }

    /**
     * Yang hilang di satu minggu. Minggu lama sebanding dengan totalnya, dibulatkan ke 0,1 supaya enak dibaca;
     * sisa pembulatannya masuk ke susu, jadi totalnya tetap tepat.
     */
    private fun hilang(minggu: Int): List<Pair<Double, Double>> {
        val isi = isiSiap.kini
        if (minggu == periode.lastIndex) return isi.map { it.hilang to it.terbuang }
        val kali = totalMinggu[minggu].toDouble() / totalMinggu.last()
        fun bulat(x: Double) = (x * kali * 10).roundToLong() / 10.0
        val lain = isi.drop(1).map { b -> bulat(b.hilang).let { it to if (b.terbuang > 0) it else 0.0 } }
        val susu = (totalMinggu[minggu] - lain.indices.sumOf { lain[it].first * isi[it + 1].harga }) / isi[0].harga
        return listOf(susu to bulat(isi[0].terbuang)) + lain
    }

    private fun susun(awal: Int, akhir: Int): Laporan {
        val banyak = akhir - awal + 1
        val hilang = (awal..akhir).map(::hilang)
        val rentang = Rentang(periode[awal].dari, periode[akhir].sampai)
        return Laporan(
            usaha = "Kedai Teduh",
            rentang = tanggalRentang(rentang),
            cakupan = 0.82,
            contoh = WaktuContoh(
                rentang, banyak, awal == periode.lastIndex, periode.zip(totalMinggu, ::TitikTren),
                if (awal < banyak) null else totalMinggu.subList(awal - banyak, awal).sum(),
            ),
            bahan = isiSiap.kini.mapIndexed { i, b ->
                val seharusnya = b.seharusnya * banyak
                val masuk = b.akhir + seharusnya + hilang.sumOf { it[i].first } - b.awal
                BarisBahan(
                    b.nama, b.satuan,
                    PeriodeBahan(b.awal, b.harga, listOf(Belanja(masuk, (masuk * b.harga).roundToLong())), stokAkhir = b.akhir, seharusnya = seharusnya, terbuang = hilang.sumOf { it[i].second }),
                    b.riwayat, aturan = AturanStatus().let { it.copy(batasRp = it.batasRp * banyak) },
                )
            },
        )
    }

    private val laporanSiap = PerBahasa { susun(periode.lastIndex, periode.lastIndex) }
    val laporan get() = laporanSiap.kini

    fun laporanUntuk(r: Rentang): Laporan? {
        val awal = periode.indexOfFirst { it.dari == r.dari }
        val akhir = periode.indexOfFirst { it.sampai == r.sampai }
        return if (awal < 0 || akhir < awal) null else susun(awal, akhir)
    }

    // Takaran dan harga contoh mengikuti prototipe; modalnya selalu dihitung, tidak ditulis tangan.
    private fun bahan(id: String, nama: String, takar: String, kemasan: String, isi: Double, rupiah: Long, sen: Long) =
        Bahan("contoh-$id", nama, takar, kemasan, isi, contohHarga(rupiah, sen), Instant.EPOCH, contoh = true)

    private val bahanSiap = PerBahasa {
        listOf(
            bahan("espresso", "Espresso blend", "gram", "pak", 1000.0, 210_000, 2_050),
            bahan("susu", menurutBahasa("Susu UHT full cream", "Full cream UHT milk"), "ml", "kotak", 1000.0, 18_500, 110),
            bahan("aren", menurutBahasa("Gula aren cair", "Liquid palm sugar"), "ml", "botol", 1000.0, 58_000, 900),
            bahan("pandan", menurutBahasa("Sirup pandan", "Pandan syrup"), "ml", "botol", 1000.0, 61_800, 900),
            bahan("eskrim", menurutBahasa("Es krim vanila", "Vanilla ice cream"), "ml", "bak", 5000.0, 95_000, 1_500),
            bahan("gelas", menurutBahasa("Gelas, tutup, sedotan", "Cup, lid, straw"), "set", "set", 1.0, 1_400, 18),
        )
    }
    val bahan get() = bahanSiap.kini

    private fun menu(urutan: Int, nama: String, kelompok: Kelompok, rupiah: Long?, sen: Long?, vararg resep: Pair<String, Double>) =
        Menu("contoh-menu-$urutan", nama, kelompok, if (rupiah == null || sen == null) null else contohHarga(rupiah, sen), resep.map { IsiResep("contoh-${it.first}", it.second) }, urutan, contoh = true)

    private val menuSiap = PerBahasa {
        listOf(
            menu(1, menurutBahasa("Kopi susu gula aren", "Palm sugar milk coffee"), Kelompok.KOPI, 20_000, 550, "espresso" to 18.0, "susu" to 150.0, "aren" to 25.0, "gelas" to 1.0),
            menu(2, "Cafe latte", Kelompok.KOPI, 25_000, 525, "espresso" to 18.0, "susu" to 200.0, "gelas" to 1.0),
            menu(3, "Cappuccino", Kelompok.KOPI, 25_000, 525, "espresso" to 18.0, "susu" to 150.0, "gelas" to 1.0),
            menu(4, "Americano", Kelompok.KOPI, 18_000, 375, "espresso" to 18.0, "gelas" to 1.0),
            menu(5, menurutBahasa("Es kopi pandan", "Iced pandan coffee"), Kelompok.KOPI, 28_000, 600, "espresso" to 18.0, "susu" to 150.0, "pandan" to 25.0, "gelas" to 1.0),
            menu(6, menurutBahasa("Kopi tubruk", "Tubruk coffee"), Kelompok.KOPI, 12_000, 300, "espresso" to 12.0, "gelas" to 1.0),
            menu(7, "Affogato", Kelompok.KOPI, 30_000, 650, "espresso" to 18.0, "eskrim" to 120.0, "gelas" to 1.0),
            menu(8, menurutBahasa("Cokelat susu", "Chocolate milk"), Kelompok.NON_KOPI, null, null),
            menu(9, "Matcha latte", Kelompok.NON_KOPI, null, null),
            menu(10, menurutBahasa("Roti bakar cokelat", "Chocolate toast"), Kelompok.MAKANAN, null, null),
        )
    }
    val menu get() = menuSiap.kini
}
