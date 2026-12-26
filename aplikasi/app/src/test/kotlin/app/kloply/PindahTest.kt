package app.kloply

import app.kloply.mesin.Rentang
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Bahan yang dipindah antar cabang, di laporan kedua cabangnya. Angka harapannya dihitung tangan di komentar. */
class PindahTest {
    private val zona = ZoneId.of("Asia/Makassar")
    private fun des(h: Int) = LocalDate.of(2026, 12, h)
    private fun saat(h: Int, jam: Int = 21) = des(h).atTime(jam, 30).atZone(zona).toInstant()

    private class MenuTetap(val bahan: List<Bahan>, val menu: List<Menu>) : SimpananMenu {
        override fun bacaBahan() = bahan
        override fun bacaMenu() = menu
        override fun simpanBahan(b: Bahan) = Unit
        override fun hapusBahan(id: String) = Unit
        override fun simpanMenu(m: Menu) = Unit
        override fun hapusMenu(id: String) = Unit
    }

    private object TanpaCatatan : SimpananCatatan {
        override fun baca() = emptyList<Catatan>()
        override fun simpan(c: Catatan) = Unit
        override fun hapus(id: String) = Unit
    }

    private val dago = Cabang(Cabang.PERTAMA, Instant.EPOCH, "Dago")
    private val batu = Cabang("batu", Instant.EPOCH, "Buah Batu")
    private val susu = Bahan("susu", "Susu", "ml", "kotak", 1000.0, 20_000, Instant.EPOCH)
    private val gula = Bahan("gula", "Gula aren", "gram", "kg", 1000.0, 30_000, Instant.EPOCH)
    private val sirup = Bahan("sirup", "Sirup aren", "ml", "botol", 1000.0, null, Instant.EPOCH, buatan = Buatan(listOf(IsiResep("gula", 500.0)), 1000.0))
    private val latte = Menu("latte", "Latte", Kelompok.KOPI, 25_000, listOf(IsiResep("susu", 200.0)), 1)
    private val aren = Menu("aren", "Kopi aren", Kelompok.KOPI, 18_000, listOf(IsiResep("sirup", 20.0)), 2)
    private val daftar = DaftarMenu(MenuTetap(listOf(susu, gula, sirup), listOf(latte, aren)), BukuCatatan(TanpaCatatan)) { true }
    private val minggu = Rentang(des(18), des(24))

    private fun hitungan(h: Int, vararg stok: Pair<Bahan, Double>, harga: Double? = null) = Hitungan(
        "h$h", des(h), saat(h), stok.map { (b, n) -> IsiHitungan(b.id, b.nama, n, b.kemasan, b.isi, b.takar, harga ?: b.harga?.toDouble(), saat(h)) },
    )

    private fun laporan(cabang: Cabang, pindah: List<Tambahan>, porsi: Long, vararg h: Hitungan, menu: Menu = latte) = assertNotNull(
        susunLaporan(
            h.toList(), emptyList(), listOf(Penjualan("j", minggu, saat(24), listOf(Terjual(menu.id, menu.nama, porsi, menu.hargaJual)))), daftar,
            pindah = bahanPindah(pindah, cabang.id),
        ),
    )

    /** 10 liter menjadi 1 liter, terjual 15 latte (3 liter). */
    private fun diDago(vararg pindah: Tambahan) = laporan(dago, pindah.toList(), 15, hitungan(17, susu to 10.0), hitungan(24, susu to 1.0))

    /** 2 liter menjadi 1 liter, terjual 35 latte (7 liter). */
    private fun diBatu(vararg pindah: Tambahan, harga: Double? = null) =
        laporan(batu, pindah.toList(), 35, hitungan(17, susu to 2.0, harga = harga), hitungan(24, susu to 1.0, harga = harga))

    private fun kirim(n: Double = 6.0, pada: Instant = saat(20), satuan: String = "kotak", nama: String = "Susu") =
        Pindah("p", pada, dago.id, batu.id, nama, n, satuan, (n * 20_000).toLong())

    private fun terima(n: Double = 6.0, pada: Instant = saat(20), satuan: String = "kotak", nama: String = "Susu") = Terima("p", pada, dago.id, batu.id, nama, n, satuan)

    private val Laporan.susu get() = bahan.single { it.nama == "Susu" }

    @Test fun tanpaDicatatKeduanyaMeleset() {
        // Dago terpakai 9, seharusnya 3: lebih 6 liter × Rp20.000.
        assertEquals(6.0, diDago().susu.hasil.belumJelas)
        assertEquals(120_000L, diDago().hilangRp)
        // Buah Batu terpakai 1, seharusnya 7.
        assertEquals(-6.0, diBatu().susu.hasil.belumJelas)
        assertEquals(0L, diBatu().hilangRp)
    }

    @Test fun setelahDicatatKeduanyaCocok() {
        assertEquals(3.0, diDago(kirim(), terima()).susu.hasil.sebenarnya)
        assertEquals(0L, diDago(kirim(), terima()).hilangRp)
        val b = diBatu(kirim(), terima())
        assertEquals(7.0, b.susu.hasil.sebenarnya)
        assertEquals(0.0, b.susu.hasil.belumJelas)
        assertEquals(6.0, b.susu.periode.transferMasuk)
        assertEquals(6.0, diDago(kirim(), terima()).susu.periode.transferKeluar)
        assertEquals(listOf(true), b.susu.rincian!!.pindah.map { it.pindah.masuk })
    }

    @Test fun nilainyaMengikutiCabangPengirim() {
        // Stok sendiri 2 × Rp30.000 dan kiriman 6 × Rp20.000: rata-ratanya Rp180.000 ÷ 8 = Rp22.500.
        assertEquals(22_500.0, diBatu(kirim(), terima(), harga = 30_000.0).susu.hasil.hargaRata)
        // Yang keluar dari Dago sama persis dengan yang masuk ke Buah Batu, jadi totalnya tidak berubah.
        val keluar = bahanPindah(listOf(kirim(), terima()), dago.id).single()
        val masuk = bahanPindah(listOf(kirim(), terima()), batu.id).single()
        assertEquals(120_000L, keluar.nilaiRp)
        assertEquals(keluar.nilaiRp, masuk.nilaiRp)
        fun biaya(l: Laporan) = l.susu.hasil.let { it.sebenarnya * it.hargaRata!! }
        assertEquals(biaya(diDago()) + biaya(diBatu()), biaya(diDago(kirim(), terima())) + biaya(diBatu(kirim(), terima())))
    }

    @Test fun masihDiJalanKeluarDariAsalSaja() {
        assertEquals(0L, diDago(kirim()).hilangRp)
        assertEquals(-6.0, diBatu(kirim()).susu.hasil.belumJelas)
        assertTrue(semuaPindah(listOf(kirim())).single().diJalan)
    }

    @Test fun diterimaTanpaCatatanAsalMemakaiHargaSendiri() {
        val b = diBatu(terima(), harga = 30_000.0).susu
        assertEquals(0.0, b.hasil.belumJelas)
        assertEquals(30_000.0, b.hasil.hargaRata)
        assertEquals(6.0, diDago(terima()).susu.hasil.belumJelas)
    }

    @Test fun kurangDiJalanTidakDibebankanKeCabangManaPun() {
        // Dikirim 6, diterima 5. Dago tetap cocok; Buah Batu terpakai 6 dari 7, dan 1 kotaknya ditulis terpisah.
        val semua = arrayOf(kirim(6.0), terima(5.0))
        assertEquals(0L, diDago(*semua).hilangRp)
        assertEquals(6.0, diBatu(*semua).susu.hasil.sebenarnya)
        assertEquals(0L, diBatu(*semua).hilangRp)
        val p = semuaPindah(semua.toList()).single()
        assertEquals(1.0, p.kurang)
        assertEquals(100_000L, bahanPindah(semua.toList(), batu.id).single().nilaiRp)
        // Tidak sampai sama sekali: stok tujuan tidak bertambah.
        assertEquals(emptyList(), bahanPindah(listOf(kirim(), terima(0.0)), batu.id))
        assertEquals(6.0, semuaPindah(listOf(kirim(), terima(0.0))).single().kurang)
    }

    @Test fun sampaiSetelahHitungStokMasukLaporanBerikutnya() {
        val semua = listOf(kirim(pada = saat(24, 20)), terima(pada = saat(25, 9)))
        assertEquals(0L, diDago(*semua.toTypedArray()).hilangRp)
        assertEquals(-6.0, diBatu(*semua.toTypedArray()).susu.hasil.belumJelas)
        val depan = susunLaporan(
            listOf(hitungan(24, susu to 1.0), hitungan(31, susu to 2.0)), emptyList(),
            listOf(Penjualan("k", Rentang(des(25), des(31)), saat(31), listOf(Terjual("latte", "Latte", 25, 25_000)))), daftar, pindah = bahanPindah(semua, batu.id),
        )!!
        // 1 + 6 − 2 = 5 liter untuk 25 latte.
        assertEquals(0.0, depan.susu.hasil.belumJelas)
        assertEquals(5.0, depan.susu.hasil.sebenarnya)
    }

    @Test fun satuanLainDihitungAtauDisebut() {
        assertEquals(0L, diDago(kirim(6.0, satuan = "liter")).hilangRp)
        val l = diDago(kirim(1.0, satuan = "krat"))
        assertEquals(Alasan.SATUAN_BEDA, l.sendiri!!.belumBisa.single { it.nama == "Susu" }.alasan)
    }

    @Test fun bahanBuatanSendiriMembawaBahanMentahnya() {
        // Dago: 2 kg gula dan 3 botol sirup menjadi 2 kg dan 0,5 botol. Sirupnya dipindah 2 botol = 1 kg gula; 25 kopi aren = 250 gram gula.
        val l = laporan(
            dago, listOf(kirim(2.0, satuan = "botol", nama = "Sirup aren")), 25,
            hitungan(17, gula to 2.0, sirup to 3.0), hitungan(24, gula to 2.0, sirup to 0.5), menu = aren,
        )
        val g = l.bahan.single { it.nama == "Gula aren" }
        assertEquals(0.0, g.hasil.belumJelas)
        assertEquals(1000.0, g.rincian!!.pindah(false).single().jumlah)
    }

    @Test fun bahanBuatanSendiriDinilaiDenganHargaCabangAsal() {
        assertEquals(mapOf("gula aren" to 30.0), daftar.hargaMentah(sirup))
        assertEquals(emptyMap(), daftar.hargaMentah(susu))
        // Gula Rp30.000 di Dago dan Rp40.000 di Buah Batu. Dua botol sirup membawa 1 kg gula, jadi Rp30.000.
        val kirim = Pindah("p", saat(20), dago.id, batu.id, sirup.nama, 2.0, "botol", 30_000, daftar.hargaMentah(sirup))
        fun terima(n: Double) = terima(n, satuan = "botol", nama = sirup.nama)
        fun gula(l: Laporan) = l.bahan.single { it.nama == "Gula aren" }
        fun asal(vararg p: Tambahan) =
            gula(laporan(dago, p.toList(), 25, hitungan(17, gula to 2.0, sirup to 3.0), hitungan(24, gula to 2.0, sirup to 0.5), menu = aren))
        // Stoknya habis, jadi semua yang masuk juga terpakai.
        fun tujuan(vararg p: Tambahan) = gula(
            laporan(
                batu, p.toList(), 250, hitungan(17, gula to 1.0, sirup to 1.0, harga = 40_000.0), hitungan(24, gula to 0.0, sirup to 0.0, harga = 40_000.0),
                menu = aren,
            ),
        )
        fun biaya(b: BarisBahan) = b.hasil.sebenarnya * b.hasil.hargaRata!!
        assertEquals(30_000.0, tujuan(kirim, terima(2.0)).periode.transferMasukRp)
        // Dago 1.250 gram lalu 250 gram; Buah Batu 1.500 gram lalu 2.500 gram. Totalnya tetap Rp97.500.
        assertEquals(97_500.0, biaya(asal()) + biaya(tujuan()), 0.001)
        assertEquals(97_500.0, biaya(asal(kirim, terima(2.0))) + biaya(tujuan(kirim, terima(2.0))), 0.001)
        // Yang sampai satu botol: separuhnya.
        assertEquals(15_000.0, tujuan(kirim, terima(1.0)).periode.transferMasukRp)
        // Harga asalnya tidak tercatat: memakai harga sendiri, seperti kiriman yang belum dicatat cabang asalnya.
        assertEquals(40_000.0, tujuan(kirim.copy(hargaMentah = emptyMap()), terima(2.0)).periode.transferMasukRp)
        assertEquals(40_000.0, tujuan(terima(2.0)).periode.transferMasukRp)
    }

    private fun ringkas(pindah: List<Tambahan> = emptyList(), bukan: Set<String> = emptySet(), batas: Long = 25_000, laporanBatu: Laporan? = diBatu(*pindah.toTypedArray())) =
        ringkasSemua(
            listOf(dago, batu, Cabang("anta", Instant.EPOCH, "Antapani")), mapOf(dago.id to diDago(*pindah.toTypedArray()), batu.id to laporanBatu, "anta" to null),
            setOf(dago.id, batu.id), pindah, daftar, batas, bukan,
        )

    @Test fun totalHanyaDariCabangYangSudahDihitung() {
        val r = ringkas()
        assertEquals(listOf(true, true, false), r.cabang.map { it.ikut })
        assertEquals(120_000L, r.totalRp)
        // Rp120.000 dari 3 liter × Rp20.000.
        assertEquals(2.0, r.cabang.first().laporan!!.persenHilang)
        assertEquals(minggu, r.rentang)
        assertNull(ringkasSemua(listOf(dago), mapOf(dago.id to null), emptySet(), emptyList(), daftar, 25_000, emptySet()).rentang)
    }

    @Test fun mungkinAdaBahanYangPindah() {
        val d = ringkas().duga.single()
        assertEquals(listOf("Susu", "Dago", "Buah Batu"), listOf(d.bahan.nama, d.dari.nama, d.ke.nama))
        assertEquals(6000.0, d.lebih)
        assertEquals(6000.0, d.kurang)
        // Dicatat pada saat itu, keduanya langsung cocok dan dugaannya hilang.
        assertEquals(0, ringkas(listOf(kirim(pada = d.saat), terima(pada = d.saat))).duga.size)
        assertEquals(0L, ringkas(listOf(kirim(pada = d.saat), terima(pada = d.saat))).totalRp)
        // Sudah dijawab, terlalu kecil, atau sudah ada catatan pindahnya.
        assertEquals(0, ringkas(bukan = setOf(d.kunci)).duga.size)
        assertEquals(0, ringkas(batas = 150_000).duga.size)
        assertEquals(0, ringkas(listOf(kirim(1.0), terima(1.0))).duga.size)
    }

    @Test fun stokYangBertambahJugaPetunjuk() {
        // Buah Batu 2 liter menjadi 4 liter tanpa belanja, dan terjual 5 latte.
        val l = laporan(batu, emptyList(), 5, hitungan(17, susu to 2.0), hitungan(24, susu to 4.0))
        assertEquals(Alasan.BERTAMBAH, l.sendiri!!.belumBisa.single { it.nama == "Susu" }.alasan)
        assertEquals(3000.0, ringkas(laporanBatu = l).duga.single().kurang)
    }

    @Test fun laporanMingguLaluTidakDijumlah() {
        val lama = susunLaporan(
            listOf(hitungan(10, susu to 9.0), hitungan(17, susu to 2.0)), emptyList(),
            listOf(Penjualan("l", Rentang(des(11), des(17)), saat(17), listOf(Terjual("latte", "Latte", 5, 25_000)))), daftar,
        )
        val r = ringkas(laporanBatu = lama)
        assertEquals(listOf(true, false, false), r.cabang.map { it.ikut })
        assertEquals(120_000L, r.totalRp)
        assertEquals(0, r.duga.size)
    }
}
