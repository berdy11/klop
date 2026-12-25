package app.kloply

import androidx.compose.ui.geometry.Offset
import app.kloply.layar.ArenaBalon
import app.kloply.layar.geserRentang
import app.kloply.layar.jariBalon
import app.kloply.layar.pilihBalon
import app.kloply.layar.susunNama
import app.kloply.mesin.Golongan
import app.kloply.mesin.MenuJual
import app.kloply.mesin.Rentang
import app.kloply.mesin.hitungRapor
import java.time.Instant
import java.time.LocalDate
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Rapor Menu dari data pengguna, dan gelembungnya, tanpa layar. */
class RaporTest {
    private fun des(h: Int) = LocalDate.of(2026, 12, h)
    private val duaMinggu = Rentang(des(5), des(18))

    private class MenuR(var menu: List<Menu>) : SimpananMenu {
        // Satu gram harganya Rp1, jadi takarannya langsung menjadi modal.
        override fun bacaBahan() = listOf(Bahan("rp", "Bahan", "gram", "gram", 1.0, 1, Instant.EPOCH))
        override fun bacaMenu() = menu
        override fun simpanBahan(b: Bahan) = Unit
        override fun hapusBahan(id: String) = Unit
        override fun simpanMenu(m: Menu) = Unit
        override fun hapusMenu(id: String) = Unit
    }

    private object CatatanR : SimpananCatatan {
        override fun baca() = emptyList<Catatan>()
        override fun simpan(c: Catatan) = Unit
        override fun hapus(id: String) = Unit
    }

    private fun menu(nama: String, harga: Long?, modal: Double?, kelompok: Kelompok = Kelompok.KOPI) =
        Menu(nama, nama, kelompok, harga, listOf(IsiResep("rp", modal)), 1)

    private val aren = menu("Aren", 18_000, 7_500.0)
    private val teh = menu("Teh", 6_000, 1_500.0)
    private val pandan = menu("Pandan", 25_000, 9_000.0)
    private val semua = listOf(aren, teh, pandan)

    private fun jual(r: Rentang, vararg isi: Pair<Menu, Long>) =
        Penjualan("j$r", r, Instant.EPOCH, isi.map { (m, n) -> Terjual(m.id, m.nama, n, m.hargaJual) })

    private fun rapor(penjualan: List<Penjualan>, menu: List<Menu> = semua, r: Rentang = duaMinggu) =
        susunRapor(Kelompok.KOPI, r, penjualan, DaftarMenu(MenuR(menu), BukuCatatan(CatatanR)))

    @Test fun lengkapLangsungDigolongkan() {
        val r = rapor(listOf(jual(duaMinggu, aren to 300, teh to 260, pandan to 40)))
        assertNull(r.belum)
        assertEquals(14, r.hariJualan)
        assertEquals(
            listOf(Golongan.ANDALAN, Golongan.LARIS_TIPIS, Golongan.UNTUNG_KURANG_LAKU), r.hasil.menu.map { it.golongan },
        )
    }

    @Test fun setiapSyaratPunyaAlasannya() {
        fun belum(vararg p: Penjualan, menu: List<Menu> = semua, r: Rentang = duaMinggu) = rapor(p.toList(), menu, r).belum
        val biasa = arrayOf(aren to 300L, teh to 260L, pandan to 40L)
        assertEquals(BelumRapor.TANPA_MENU, belum(menu = emptyList()))
        assertEquals(BelumRapor.NOL, belum())
        assertEquals(BelumRapor.NOL, belum(jual(duaMinggu, aren to 0)))
        assertEquals(BelumRapor.SEDIKIT, belum(jual(duaMinggu, aren to 300, teh to 260)))
        assertEquals(BelumRapor.PENDEK, belum(jual(Rentang(des(6), des(18)), *biasa)))
        assertEquals(BelumRapor.SAMA, belum(jual(duaMinggu, aren to 9, menu("B", 18_000, 7_500.0) to 9, menu("C", 18_000, 7_500.0) to 9),
            menu = listOf(aren, menu("B", 18_000, 7_500.0), menu("C", 18_000, 7_500.0))))
    }

    @Test fun menuTerjualYangBelumLengkapDisebutSatuPerSatu() {
        val tanpaResep = menu("Tubruk", 12_000, null)
        val tanpaHarga = menu("Affogato", null, 7_000.0)
        val r = rapor(listOf(jual(duaMinggu, aren to 300, teh to 260, pandan to 40, tanpaResep to 5, tanpaHarga to 6)), semua + tanpaResep + tanpaHarga)
        assertEquals(BelumRapor.BELUM_LENGKAP, r.belum)
        assertEquals(listOf("Tubruk" to Kurang.RESEP, "Affogato" to Kurang.HARGA), r.belumLengkap.map { it.nama to it.kurang })
        // Angka yang sudah ada tetap tampil.
        assertEquals(3, r.hasil.menu.size)
    }

    @Test fun kosongBukanNolDanKelompokLainTidakIkut() {
        val matcha = menu("Matcha", 25_000, 9_000.0, Kelompok.NON_KOPI)
        val sepi = menu("Tubruk", 12_000, 4_000.0)
        val lupa = menu("Affogato", 30_000, 9_000.0)
        val r = rapor(listOf(jual(duaMinggu, aren to 300, teh to 260, pandan to 40, sepi to 0, matcha to 900)), semua + matcha + sepi + lupa)
        assertNull(r.belum)
        // Ditulis 0 ikut dibandingkan; yang tidak pernah ditulis tidak.
        assertEquals(listOf("Aren", "Teh", "Pandan", "Tubruk"), r.hasil.menu.map { it.menu.nama })
        assertEquals(listOf("Affogato"), r.tanpaCatatan)
        assertEquals(0.7 / 4, r.hasil.batasLaku, 1e-9)
    }

    @Test fun hargaYangBergantiDirataRataDanTidakDigolongkan() {
        val lama = jual(Rentang(des(5), des(11)), aren to 100, teh to 130, pandan to 20)
        val naik = aren.copy(hargaJual = 20_000)
        val baru = jual(Rentang(des(12), des(18)), naik to 300, teh to 130, pandan to 20)
        val r = rapor(listOf(lama, baru), listOf(naik, teh, pandan))
        assertEquals(BelumRapor.HARGA_BERUBAH, r.belum)
        assertEquals(listOf("Aren"), r.hargaBerubah)
        // (100 × 18.000 + 300 × 20.000) ÷ 400 = 19.500, dikurangi modal 7.500.
        assertEquals(12_000, r.hasil.menu.first().menu.untung)
    }

    @Test fun resepYangDigantiDisebutkan() {
        val terjual = listOf(jual(duaMinggu, aren to 300, teh to 0, pandan to 40))
        fun diganti(vararg isi: Pair<Menu, LocalDate>) =
            susunRapor(Kelompok.KOPI, duaMinggu, terjual, DaftarMenu(MenuR(semua), BukuCatatan(CatatanR)), gantiResep = isi.associate { (m, t) -> m.id to t }).resepDiganti
        assertTrue(diganti().isEmpty())
        // Diganti sebelum atau pada hari pertama rentangnya: semua porsinya memakai resep yang sekarang.
        assertTrue(diganti(aren to des(5)).isEmpty())
        // Yang tidak terjual tidak perlu disebut; yang diganti setelah rentangnya tetap memengaruhi modalnya.
        assertEquals(listOf("Aren" to des(14), "Pandan" to des(20)), diganti(aren to des(14), teh to des(14), pandan to des(20)))
    }

    @Test fun penjualanSebelumHargaDiisiMemakaiHargaSekarang() {
        val dulu = aren.copy(hargaJual = null)
        val r = rapor(listOf(jual(duaMinggu, dulu to 300, teh to 260, pandan to 40)))
        assertNull(r.belum)
        assertEquals(10_500, r.hasil.menu.first().menu.untung)
    }

    @Test fun totalYangMelewatiRentangDibagiRata() {
        // Total 28 hari; yang masuk rentang hanya 14 hari, jadi separuhnya.
        val r = rapor(listOf(jual(Rentang(des(5).minusDays(14), des(18)), aren to 600, teh to 520, pandan to 80)))
        assertTrue(r.dibagiRata)
        assertEquals(300.0, r.hasil.menu.first().menu.terjual, 1e-9)
        assertEquals(14, r.hariJualan)
    }

    @Test fun panahBergeserSepanjangRentangnya() {
        val hari = Rentang(des(1), des(20)).hari
        assertEquals(Rentang(des(1), des(6)), geserRentang(Rentang(des(7), des(20)), hari, -1))
        assertNull(geserRentang(Rentang(des(1), des(6)), hari, -1))
        assertEquals(Rentang(des(7), des(12)), geserRentang(Rentang(des(1), des(6)), hari, 1))
        assertEquals(Rentang(des(15), des(20)), geserRentang(Rentang(des(10), des(15)), hari, 1))
        assertNull(geserRentang(Rentang(des(7), des(20)), hari, 1))
    }

    @Test fun gelembungTidakBertumpukDanTidakKeluar() {
        for (lebar in listOf(272f, 312f, 584f)) for (n in listOf(1, 3, 10)) {
            val arena = ArenaBalon()
            val jari = jariBalon(List(n) { i -> (i * i * 90_000).toDouble() }, lebar, 328f)
            assertTrue(jari.all { it >= 24f }, "bidang sentuh 48 dp")
            arena.pasang(jari.mapIndexed { i, r -> "$i" to r }, lebar, 328f, true)
            repeat(20) {
                repeat(60) { arena.langkah(1 / 60f) }
                arena.terbitkan()
                val b = arena.isi
                b.forEach {
                    assertTrue(it.pusat.x - it.jari > -0.6f && it.pusat.x + it.jari < lebar + 0.6f, "keluar mendatar $lebar $n")
                    assertTrue(it.pusat.y - it.jari > -0.6f && it.pusat.y + it.jari < 328.6f, "keluar tegak $lebar $n")
                }
                for (i in b.indices) for (j in i + 1..b.lastIndex) {
                    val jarak = hypot(b[i].pusat.x - b[j].pusat.x, b[i].pusat.y - b[j].pusat.y)
                    assertTrue(jarak > b[i].jari + b[j].jari - 1.5f, "bertumpuk $lebar $n: $i $j")
                }
            }
        }
    }

    @Test fun gelembungBisaDitarik() {
        val arena = ArenaBalon()
        arena.pasang(listOf("a" to 40f), 312f, 328f, false)
        val b = arena.di(arena.isi[0].pusat)!!
        val lama = b.pusat
        arena.tarik(b, Offset(30f, 0f), 0.016f)
        arena.terbitkan()
        assertEquals(lama.x + 30f, b.pusat.x, 0.01f)
        assertNull(arena.di(Offset(1f, 1f)))
    }

    @Test fun namaDibagiSupayaMuat() {
        // Huruf uji selebar setengah ukurannya.
        fun susun(nama: String, r: Float, skala: Float = 1f) = susunNama(nama, r, skala) { t, u -> t.length * u * 0.5f }
        assertEquals(listOf("Americano"), susun("Americano", 40f).baris)
        val panjang = susun("Kopi susu gula aren", 40f)
        assertTrue(panjang.baris.size > 1)
        assertEquals("Kopi susu gula aren", panjang.baris.joinToString(" "))
        assertTrue(susun("Cappuccino", 24f, 1.3f).baris.single().endsWith("…"))
    }

    @Test fun lebihDariSepuluhMenuDiringkas() {
        val hasil = hitungRapor(List(100) { i -> MenuJual("$i", "Menu $i", (i * 37 % 101).toDouble(), 15_000L + i * 53 % 17 * 1_000, 9_000) })
        val (isi, sisa) = pilihBalon(hasil.menu)
        assertEquals(9, isi.size)
        assertEquals(91, sisa)
        // Setiap golongan yang ada tetap terwakili.
        assertEquals(hasil.menu.map { it.golongan }.toSet(), isi.map { it.golongan }.toSet())
    }
}
