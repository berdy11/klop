package app.kloply

import app.kloply.mesin.AturanStatus
import app.kloply.mesin.Rentang
import app.kloply.mesin.Status
import java.time.Instant
import java.time.LocalDate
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
        assertEquals(4, l.mingguLalu.size)
        assertEquals(4_000L, l.sendiri!!.sebelumnya)
        assertEquals(5, l.sendiri!!.ke)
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
