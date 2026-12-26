package app.kloply

import app.kloply.mesin.AturanStatus
import app.kloply.mesin.Modal
import app.kloply.mesin.Rentang
import app.kloply.mesin.Status
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Laporan dari data pengguna, tanpa layar. Angka harapannya dihitung tangan di komentar. */
class LaporanTest {
    private val zona = ZoneId.of("Asia/Makassar")
    private fun des(h: Int) = LocalDate.of(2026, 12, h)
    private fun saat(h: Int, jam: Int = 21) = des(h).atTime(jam, 30).atZone(zona).toInstant()

    private class Menu1(var bahan: List<Bahan>, var menu: List<Menu>) : SimpananMenu {
        override fun bacaBahan() = bahan
        override fun bacaMenu() = menu
        override fun simpanBahan(b: Bahan) = Unit
        override fun hapusBahan(id: String) = Unit
        override fun simpanMenu(m: Menu) = Unit
        override fun hapusMenu(id: String) = Unit
    }

    private class Catatan1(val isi: List<Catatan>) : SimpananCatatan {
        override fun baca() = isi
        override fun simpan(c: Catatan) = Unit
        override fun hapus(id: String) = Unit
    }

    private class Riwayat1 : SimpananRiwayat {
        override fun bacaHitungan() = emptyList<Hitungan>()
        override fun simpanHitungan(h: Hitungan) = Unit
        override fun hapusHitungan(id: String) = Unit
    }

    private val susu = Bahan("susu", "Susu", "ml", "kotak", 1000.0, 20_000, Instant.EPOCH)
    private val kopi = Bahan("kopi", "Kopi", "gram", "pak", 1000.0, 200_000, Instant.EPOCH)
    private val latte = Menu("latte", "Latte", Kelompok.KOPI, 25_000, listOf(IsiResep("susu", 200.0), IsiResep("kopi", 18.0)), 1)
    private val matcha = Menu("matcha", "Matcha", Kelompok.NON_KOPI, 25_000, emptyList(), 2)

    private fun hitungan(h: Int, vararg stok: Pair<Bahan, Double>) = Hitungan(
        "h$h", des(h), saat(h),
        stok.map { (b, n) -> IsiHitungan(b.id, b.nama, n, b.kemasan, b.isi, b.takar, b.harga?.toDouble(), saat(h)) },
    )

    private fun jual(r: Rentang, vararg isi: Pair<Menu, Long>) =
        Penjualan("j$r", r, saat(24), isi.map { (m, n) -> Terjual(m.id, m.nama, n, m.hargaJual) })

    private var urut = 0
    private fun catat(jenis: JenisCatatan, nama: String, jumlah: Double, satuan: String, rp: Long?, pada: Instant) =
        Catatan("c${urut++}", pada, jenis, nama, jumlah, satuan, rp)

    private fun daftar(catatan: List<Catatan>, menu: List<Menu> = listOf(latte, matcha), bahan: List<Bahan> = listOf(susu, kopi)) =
        DaftarMenu(Menu1(bahan, menu), BukuCatatan(Catatan1(catatan))) { true }

    private fun laporan(
        riwayat: List<Hitungan>,
        penjualan: List<Penjualan>,
        catatan: List<Catatan> = emptyList(),
        daftar: DaftarMenu = daftar(catatan),
    ) = susunLaporan(riwayat, catatan, penjualan, daftar)

    private val minggu = Rentang(des(18), des(24))

    @Test fun satuHitunganBelumMenjadiLaporan() = assertNull(laporan(listOf(hitungan(17, susu to 5.0)), emptyList()))

    @Test fun selisihDihitungDariSemuaCatatan() {
        val c = listOf(
            catat(JenisCatatan.BELANJA, "susu ", 10.0, "kotak", 220_000, saat(20)),
            // Sebelum hitungan pertama: sudah ada di stok awal, jadi tidak dihitung lagi.
            catat(JenisCatatan.BELANJA, "Susu", 7.0, "kotak", 140_000, saat(16)),
            catat(JenisCatatan.BASI, "Susu", 500.0, "ml", null, saat(21)),
            catat(JenisCatatan.MAKAN, "Latte", 5.0, "porsi", null, saat(22)),
            catat(JenisCatatan.BELANJA, "Gula", 2.0, "kg", 57_000, saat(22)),
        )
        val l = assertNotNull(laporan(listOf(hitungan(17, susu to 10.0, kopi to 2.0), hitungan(24, susu to 7.0, kopi to 0.91)), listOf(jual(minggu, latte to 50L)), c))
        val s = l.bahan.first { it.nama == "Susu" }
        // Terpakai 10 + 10 − 7 = 13 liter; resep 50 × 0,2 = 10; karyawan 1; basi 0,5; belum jelas 1,5.
        assertEquals("liter", s.satuan)
        assertEquals(13.0, s.hasil.sebenarnya)
        assertEquals(1.5, s.hasil.belumJelas)
        // Harga rata-rata (10 × 20.000 + 220.000) ÷ 20 = 21.000 per liter.
        assertEquals(31_500L, s.hasil.belumJelasRp)
        assertEquals(10_500L, s.hasil.sudahJelasRp)
        // Kopi: terpakai 1.090 gram; resep 900; karyawan 90; belum jelas 100 gram × Rp200.
        assertEquals(20_000L, l.bahan.first { it.nama == "Kopi" }.hasil.hilangRp)
        assertEquals(62_000L, l.hilangRp)
        // Biaya susu 273.000 + kopi 218.000, dan gula 57.000 yang tidak dihitung stoknya.
        assertEquals(491_000.0 / 548_000.0, l.cakupan!!, 1e-9)
        val r = s.rincian!!
        assertEquals(listOf("Latte" to 50.0), r.menu.map { it.nama to it.porsi })
        assertEquals("10\u00A0liter", r.tulis(r.menu.sumOf { it.jumlah }))
        assertEquals(1, r.belanja.size)
        // Basi 500 ml, dan 5 porsi latte untuk karyawan = 1.000 ml susu.
        assertEquals(mapOf("Susu" to 500.0, "Latte" to 1000.0), r.keluar.associate { it.catatan.nama to it.jumlah })
        assertEquals("18–24\u00A0Des", l.rentang)
        assertEquals(emptyList(), l.sendiri!!.hariKosong)
        assertNull(l.sendiri!!.sebelumnya)
    }

    /** Hitungan singkat memberi angka awal, lalu laporan mingguannya kembali dari stok awal (01_mekanisme.md §11). */
    @Test fun hitunganSingkatSetelahStokAwal() {
        val teh = Bahan("teh", "Teh", "gram", "pak", 100.0, 9_000, Instant.EPOCH)
        val tisu = Bahan("tisu", "Tisu", "pcs", "pak", 100.0, 900_000, Instant.EPOCH)
        val lain = (1..5).map { Bahan("b$it", "Bahan $it", "gram", "pak", 100.0, 100_000L * it, Instant.EPOCH) }
        val semua = listOf(susu, kopi, teh, tisu) + lain
        val d = daftar(emptyList(), listOf(latte.copy(resep = latte.resep + (lain + teh).map { IsiResep(it.id, 1.0) })), semua)
        val riwayat = Riwayat1()
        var kini = des(17).atTime(22, 0).atZone(zona)
        var dipilih: String? = null
        val b = BukuHitungan(riwayat, zona, { LocalTime.of(22, 0) }, cepat = { dipilih }) { kini.toInstant() }
        val awal = hitungan(17, *semua.map { it to 2.0 }.toTypedArray())
        b.taruh(awal)
        fun daftarHitung() = bahanHitung(d, b).map { it.nama }.toSet()
        // Tisu mahal, tetapi tidak ada di resep, jadi tidak bisa dibandingkan.
        val lima = setOf("Bahan 5", "Bahan 4", "Bahan 3", "Bahan 2", "Kopi")
        assertEquals(lima, bahanCepat(awal, d).map { it.nama }.toSet())
        assertEquals(des(24).atTime(22, 0).atZone(zona), b.berikut)
        dipilih = awal.id
        assertEquals(des(18).atTime(22, 0).atZone(zona), b.berikut)
        assertEquals(lima, daftarHitung())
        // Terlewat dua hari: kembali ke jadwal mingguan dan semua bahan.
        kini = des(20).atTime(22, 0).atZone(zona)
        assertEquals(des(24).atTime(22, 0).atZone(zona), b.berikut)
        assertEquals(semua.size, bahanHitung(d, b).size + 1)
        kini = des(18).atTime(22, 5).atZone(zona)
        b.taruh(hitungan(18, kopi to 1.9, lain[4] to 1.9, lain[3] to 2.0, lain[2] to 2.0, lain[1] to 2.0))
        assertEquals(des(24).atTime(22, 0).atZone(zona), b.berikut)
        assertEquals(2.0, bahanHitung(d, b).single { it.nama == "Susu" }.hitunganLalu)
        assertEquals(1.9, bahanHitung(d, b).single { it.nama == "Kopi" }.hitunganLalu)
        val j = listOf(jual(Rentang(des(18)), latte to 5L), jual(Rentang(des(19), des(24)), latte to 30L))
        val angkaAwal = laporan(b.isi, j, daftar = d)!!
        assertTrue(angkaAwal.sendiri!!.angkaAwal)
        assertEquals(Rentang(des(18)), angkaAwal.sendiri!!.rentang)
        assertEquals(lima, angkaAwal.bahan.map { it.nama }.toSet())
        // Hitungan mingguan membandingkan semua bahan dari stok awalnya.
        b.taruh(hitungan(24, *semua.map { it to 1.0 }.toTypedArray()))
        val minggu = laporan(b.isi, j, daftar = d)!!
        assertEquals(listOf(Rentang(des(18), des(24))), periodeLaporan(b.isi))
        assertEquals(false, minggu.sendiri!!.angkaAwal)
        assertTrue(minggu.bahan.any { it.nama == "Susu" })
        // Hitungan ketiga yang juga singkat dan dekat tidak ikut terlewat.
        assertEquals(1, periodeLaporan(listOf(awal, hitungan(18, kopi to 1.0), hitungan(19, kopi to 1.0))).size)
        assertEquals(2, periodeLaporan(listOf(awal, hitungan(18, kopi to 1.0), hitungan(19, kopi to 1.0), hitungan(26, kopi to 1.0))).size)
    }

    /** Yang dikembalikan ke pemasok mengurangi yang terpakai, bukan menjadi bahan hilang. */
    @Test fun returBukanBahanHilang() {
        val c = listOf(
            catat(JenisCatatan.BELANJA, "Susu", 10.0, "kotak", 200_000, saat(20)),
            catat(JenisCatatan.RETUR, "Susu", 3.0, "kotak", 60_000, saat(21)),
            // Sesudah hitungan terakhir: milik laporan berikutnya.
            catat(JenisCatatan.RETUR, "Susu", 1.0, "kotak", 20_000, saat(25)),
        )
        fun susu(c: List<Catatan>) = laporan(listOf(hitungan(17, susu to 10.0), hitungan(24, susu to 7.0)), listOf(jual(minggu, latte to 50L)), c)!!.bahan.single { it.nama == "Susu" }
        val s = susu(c)
        assertEquals(listOf(10.0, 0.0, 0L), listOf(s.hasil.sebenarnya, s.hasil.belumJelas, s.hasil.hilangRp))
        assertEquals(3.0, s.periode.retur)
        assertEquals(1, s.rincian!!.retur.size)
        assertEquals(60_000L, susu(c.take(1)).hasil.hilangRp)
        // Tidak bisa mengembalikan lebih banyak dari yang ada.
        assertEquals(Alasan.BERTAMBAH, laporan(listOf(hitungan(17, susu to 1.0), hitungan(24, susu to 1.0)), listOf(jual(minggu, latte to 5L)), c.drop(1))!!.sendiri!!.belumBisa.single { it.nama == "Susu" }.alasan)
    }

    @Test fun yangBelumBisaDibandingkanDisebutAlasannya() {
        val gula = Bahan("gula", "Gula", "gram", "kg", 1000.0, null, Instant.EPOCH)
        val teh = Bahan("teh", "Teh", "gram", "pak", 100.0, 9_000, Instant.EPOCH)
        val es = Menu("es", "Es teh", Kelompok.NON_KOPI, 8_000, listOf(IsiResep("teh", 5.0)), 3)
        val manis = latte.copy(resep = latte.resep + IsiResep("gula", 10.0))
        val c = listOf(catat(JenisCatatan.BELANJA, "Kopi", 1.0, "ikat", 90_000, saat(20)))
        val l = laporan(
            listOf(hitungan(17, susu to 3.0, kopi to 2.0, gula to 2.0, teh to 4.0), hitungan(24, susu to 5.0, kopi to 1.0, gula to 1.0, teh to 3.0)),
            listOf(jual(minggu, manis to 50L, matcha to 4L)), c, daftar(c, listOf(manis, matcha, es), listOf(susu, kopi, gula, teh)),
        )!!
        assertEquals(
            mapOf("Susu" to Alasan.BERTAMBAH, "Kopi" to Alasan.SATUAN_BEDA, "Gula" to Alasan.TANPA_HARGA, "Teh" to Alasan.TANPA_PENJUALAN),
            l.sendiri!!.belumBisa.associate { it.nama to it.alasan },
        )
        assertEquals(500.0, l.sendiri!!.belumBisa.first { it.nama == "Gula" }.jumlah)
        assertEquals(listOf("Matcha"), l.sendiri!!.tanpaResep)
        assertEquals(0, l.bahan.size)
    }

    @Test fun selisihBahanBuatanSendiriDitelusuriKeBahanMentah() {
        val gula = Bahan("gula", "Gula aren", "gram", "kg", 1000.0, 20_000, Instant.EPOCH)
        // Sekali masak: 500 gram gula aren menjadi 1 liter sirup.
        val sirup = Bahan("sirup", "Sirup aren", "ml", "liter", 1000.0, null, Instant.EPOCH, buatan = Buatan(listOf(IsiResep("gula", 500.0)), 1000.0))
        val manis = Menu("manis", "Kopi aren", Kelompok.KOPI, 18_000, listOf(IsiResep("sirup", 20.0)), 3)
        val c = listOf(
            catat(JenisCatatan.BELANJA, "Gula aren", 1.0, "kg", 20_000, saat(20)),
            catat(JenisCatatan.BASI, "Sirup aren", 100.0, "ml", null, saat(21)),
        )
        val d = daftar(c, listOf(manis), listOf(gula, sirup))
        assertEquals(setOf("gula", "sirup"), d.bahanDihitung.map { it.id }.toSet())
        // Harga sirup dari gulanya: 500 gram × Rp20 untuk 1 liter.
        assertEquals(10_000.0, d.hargaKemasan(sirup))
        assertEquals(200L, (d.modal(manis) as Modal.Ada).rp)
        val awal = hitungan(17, gula to 2.0, sirup to 1.0)
        val l = laporan(listOf(awal, hitungan(24, gula to 2.5, sirup to 0.5)), listOf(jual(minggu, manis to 50L)), c, d)!!
        // Stok awal 2.000 + 500 di sirup, belanja 1.000, stok akhir 2.500 + 250: terpakai 750 gram.
        // Resep 50 × 10 gram = 500, sirup yang basi 50, jadi 200 gram belum jelas.
        val g = l.bahan.single()
        assertEquals("Gula aren", g.nama)
        val r = g.rincian!!
        assertEquals(listOf(DiWadah("Sirup aren", 500.0, 250.0)), r.diWadah)
        assertEquals(listOf("Sirup aren" to 50.0), r.keluar.map { it.catatan.nama to it.jumlah })
        assertEquals(4_000L, g.hasil.belumJelasRp)
        assertEquals(1_000L, g.hasil.sudahJelasRp)
        assertEquals(1.0, l.cakupan)
        assertEquals(emptyList(), l.sendiri!!.belumBisa)

        // Sirupnya baru dihitung sekali: gulanya tidak dituduh hilang, sebabnya disebut.
        val sekali = laporan(listOf(hitungan(17, gula to 2.0), hitungan(24, gula to 2.5, sirup to 0.5)), listOf(jual(minggu, manis to 50L)), c, d)!!
        assertEquals(0, sekali.bahan.size)
        assertEquals(
            mapOf("Gula aren" to (Alasan.WADAH_BELUM to "Sirup aren"), "Sirup aren" to (Alasan.BELUM_DUA_KALI to null)),
            sekali.sendiri!!.belumBisa.associate { it.nama to (it.alasan to it.karena) },
        )
    }

    @Test fun cakupanMenghitungBahanYangBelumDibandingkan() {
        // Susu 10 kotak = 200.000. Kopi tidak dihitung stoknya, menurut resep 900 gram = 180.000.
        val l = laporan(listOf(hitungan(17, susu to 10.0), hitungan(24, susu to 0.0)), listOf(jual(minggu, latte to 50L)))!!
        assertEquals(200_000.0 / 380_000.0, l.cakupan!!, 1e-9)
    }

    @Test fun belanjaKembarDikenali() {
        val h = listOf(hitungan(17, susu to 10.0), hitungan(24, susu to 10.0))
        fun kembar(jamKedua: Int, jumlah: Double) = laporan(
            h, listOf(jual(minggu, latte to 50L)),
            listOf(catat(JenisCatatan.BELANJA, "Susu", 5.0, "kotak", 100_000, saat(20, 9)), catat(JenisCatatan.BELANJA, "Susu", jumlah, "kotak", 100_000, saat(21, jamKedua))),
        )!!.bahan.first { it.nama == "Susu" }.rincian!!.belanjaKembar
        assertTrue(kembar(8, 5.0))
        assertTrue(!kembar(11, 5.0))
        assertTrue(!kembar(8, 6.0))
    }

    @Test fun nolBerbedaDariKosong() {
        val r = listOf(hitungan(17, susu to 5.0), hitungan(24, susu to 4.0))
        // Latte ditulis 0: susunya memang tidak terpakai menurut penjualan, jadi selisihnya nyata.
        assertEquals(20_000L, laporan(r, listOf(jual(minggu, latte to 0L)))!!.hilangRp)
        val kosong = laporan(r, listOf(jual(minggu, matcha to 3L)))!!.sendiri!!.belumBisa.associate { it.nama to it.alasan }
        assertEquals(mapOf("Susu" to Alasan.TANPA_PENJUALAN, "Kopi" to Alasan.BELUM_DUA_KALI), kosong)
    }

    @Test fun totalYangMelewatiTanggalHitungDibagiPerHari() {
        val r = listOf(hitungan(20, susu to 10.0), hitungan(24, susu to 2.0))
        // Total 18–24 Des: 4 dari 7 hari masuk, jadi 70 porsi menjadi 40 porsi = 8 liter.
        val l = laporan(r, listOf(jual(minggu, latte to 70L)))!!
        assertTrue(l.sendiri!!.dibagiRata)
        assertEquals(0L, l.hilangRp)
        val bolong = laporan(r, listOf(jual(Rentang(des(21)), latte to 10L), jual(Rentang(des(23), des(24)), latte to 30L)))!!
        assertEquals(listOf(des(22)), bolong.sendiri!!.hariKosong)
    }

    @Test fun menuYangDihapusTetapDihitung() {
        val d = daftar(emptyList())
        val r = listOf(hitungan(17, susu to 10.0), hitungan(24, susu to 0.0))
        val j = listOf(jual(minggu, latte to 50L))
        d.hapusMenu(d.menu.first())
        assertEquals(listOf("Matcha"), d.menu.map { it.nama })
        assertEquals(0L, laporan(r, j, daftar = d)!!.hilangRp)
        d.taruh(latte)
        assertEquals(listOf("Latte", "Matcha"), d.menu.map { it.nama })
    }

    @Test fun merahSetelahEmpatLaporan() {
        // Tiap minggu 50 latte = 10 liter; lebihnya 2%, lalu 30% di minggu terakhir.
        val h = listOf(1 to 60.0, 5 to 49.8, 9 to 39.6, 13 to 29.4, 17 to 19.2, 21 to 6.2).map { (t, n) -> hitungan(t, susu to n) }
        val j = listOf(2, 6, 10, 14, 18).map { jual(Rentang(des(it), des(it + 3)), latte to 50L) }
        val awal = laporan(h.take(5), j)!!
        assertEquals(Status.AMAN, awal.bahan.single().status)
        val l = laporan(h, j)!!
        assertEquals(Status.BESAR, l.bahan.single().status)
        // Selisihnya 3 liter = Rp60.000; batas yang diatur pengguna di atas itu membuatnya tidak ditandai besar.
        fun dengan(batas: Long) = susunLaporan(h, emptyList(), j, daftar(emptyList()), AturanStatus(batasRp = batas))!!.bahan.single().status
        assertEquals(Status.BESAR, dengan(60_000))
        assertEquals(Status.SEDANG, dengan(60_001))
        assertEquals(5, l.sendiri!!.tren.size)
        assertEquals(4_000L, l.sendiri!!.sebelumnya)
        assertEquals(5, l.sendiri!!.ke)
    }

    @Test fun periodeLamaDanGabungannya() {
        // Lebihnya 0,2 liter = Rp4.000 per laporan, lalu 3 liter = Rp60.000 di laporan terakhir.
        val h = listOf(1 to 60.0, 5 to 49.8, 9 to 39.6, 13 to 29.4, 17 to 19.2, 21 to 6.2).map { (t, n) -> hitungan(t, susu to n) }
        val j = listOf(2, 6, 10, 14, 18).map { jual(Rentang(des(it), des(it + 3)), latte to 50L) }
        fun lihat(dari: Int, sampai: Int) = susunLaporan(h, emptyList(), j, daftar(emptyList()), pilihan = Rentang(des(dari), des(sampai)))
        assertEquals(listOf(2, 6, 10, 14, 18).map { Rentang(des(it), des(it + 3)) }, periodeLaporan(h))

        val lama = assertNotNull(lihat(10, 13))
        assertEquals("10–13\u00A0Des", lama.rentang)
        assertEquals(4_000L, lama.hilangRp)
        assertEquals(listOf(4_000L, 4_000L, 4_000L, 4_000L, 60_000L), lama.sendiri!!.tren.map { it.rp })
        assertEquals(listOf(1, 3, 4_000L, false), lama.sendiri!!.run { listOf(banyak, ke, sebelumnya, terbaru) })

        // 14–21: terpakai 29,4 − 6,2 = 23,2 liter untuk 20 liter. 6–13: 20,4 liter untuk 20 liter.
        val gabung = assertNotNull(lihat(14, 21))
        assertEquals(64_000L, gabung.hilangRp)
        assertEquals(listOf(2, 4, 8_000L, false), gabung.sendiri!!.run { listOf(banyak, ke, sebelumnya, terbaru) })
        assertNull(lihat(2, 21)!!.sendiri!!.sebelumnya)

        // Yang terbaru sama persis dengan laporan biasa, dan periode yang sudah tidak ada tidak dikarang.
        val baru = laporan(h, j)!!
        assertEquals(baru.sendiri, lihat(18, 21)!!.sendiri)
        assertEquals(baru.bahan.map { it.status }, lihat(18, 21)!!.bahan.map { it.status })
        assertTrue(baru.sendiri!!.terbaru)
        assertNull(lihat(3, 9))
        assertNull(lihat(10, 14))
    }

    @Test fun riwayatPanjangMenggeserGrafiknya() {
        val h = List(20) { i -> Hitungan("p$i", des(1).plusDays(i * 4L), saat(1).plusSeconds(i * 345_600L), hitungan(1, susu to 100.0 - i * 5).isi) }
        val j = List(19) { i -> jual(Rentang(des(2).plusDays(i * 4L), des(5).plusDays(i * 4L)), latte to 20L) }
        fun tren(p: Rentang?) = susunLaporan(h, emptyList(), j, daftar(emptyList()), pilihan = p)!!.sendiri!!.tren.map { it.rentang }
        val semua = periodeLaporan(h)
        assertEquals(semua.takeLast(12), tren(null))
        assertEquals(semua.takeLast(12), tren(semua[7]))
        assertEquals(semua.take(7), tren(semua[6]))
        assertEquals(semua, tren(Rentang(semua.first().dari, semua.last().sampai)))
    }

    @Test fun bahanDipilihSendiriUntukDihitung() {
        val d = daftar(emptyList())
        fun nama() = d.bahanDihitung.map { it.nama }
        assertEquals(listOf("Susu", "Kopi"), nama())
        val tisu = d.tambahBahanHitung("Tisu", "lembar", "pak", 250.0)
        assertEquals(listOf("Susu", "Kopi", "Tisu"), nama())

        // Tidak dihitung lagi, lalu dikembalikan: pilihannya kosong lagi karena sudah sama dengan resepnya.
        d.hitungBahan(d.bahan("susu")!!, false)
        assertEquals(listOf("Kopi", "Tisu"), nama())
        d.hitungBahan(d.bahan("susu")!!, true)
        assertNull(d.bahan("susu")!!.dihitung)

        // Tisu terhitung stoknya, tetapi belum ada di resep: pemakaiannya disebut, selisihnya tidak dikarang.
        val h = listOf(hitungan(17, susu to 10.0, tisu to 3.0), hitungan(24, susu to 0.0, tisu to 1.0))
        val l = laporan(h, listOf(jual(minggu, latte to 50L)), daftar = d)!!
        assertEquals(listOf(Alasan.TANPA_RESEP to 500.0), l.sendiri!!.belumBisa.filter { it.nama == "Tisu" }.map { it.alasan to it.jumlah })

        // Mengurungkan bahan yang keburu dipakai resep tidak merusak resepnya.
        d.taruh(latte.copy(resep = latte.resep + IsiResep(tisu.id, 1.0)))
        d.batalTambah(tisu)
        assertEquals(false, d.bahan(tisu.id)!!.dihitung)
        d.taruh(latte)
        d.batalTambah(d.bahan(tisu.id)!!)
        assertNull(d.bahan(tisu.id))
    }

    @Test fun batasPenjualanTidakMundurDanYangSamaDibetulkan() {
        var kini = ZonedDateTime.of(2026, 12, 24, 21, 30, 0, 0, zona)
        val b = BukuHitungan(Riwayat1(), zona) { kini.toInstant() }
        assertEquals(listOf(des(24), des(23)), b.pilihanSampai())
        val isi = HashMap<String, Double>()
        val simpanan = object : SimpananHitungan {
            override fun baca() = isi
            override fun tulis(id: String, jumlah: Double?) { if (jumlah == null) isi.remove(id) else isi[id] = jumlah }
            override fun kosongkan() = isi.clear()
        }
        val d = daftar(emptyList())
        val h = HitunganStok(simpanan) { bahanHitung(d, b) }
        assertEquals(listOf("kotak 1\u00A0liter", "pak 1\u00A0kg").map { it.replace(' ', '\u00A0') }, h.bahan.map { it.kemasanLengkap })
        h[h.bahan[0]] = 4.0
        h[h.bahan[1]] = 2.0
        b.kirim(h, des(24))
        h.kosongkan()
        assertEquals(4.0, h.bahan[0].hitunganLalu)

        // Paginya dibetulkan sebelum buka: batasnya masih tanggal 24, jadi hitungannya tetap satu.
        kini = kini.withDayOfMonth(25).withHour(8)
        assertEquals(listOf(des(24), des(25)), b.pilihanSampai())
        h[h.bahan[0]] = 5.0
        b.kirim(h, des(24))
        assertEquals(mapOf("Kopi" to 2.0, "Susu" to 5.0), b.isi.single().isi.associate { it.nama to it.jumlah })
        assertEquals(kini.plusWeeks(1), b.berikut)
    }
}
