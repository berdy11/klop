package app.kloply.mesin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RaporTest {
    private fun m(nama: String, harga: Long, modal: Long, terjual: Int) = MenuJual(nama, nama, terjual.toDouble(), harga, modal)

    /** Contoh ilmu/02_menu_engineering.md §6b. */
    private val minuman = listOf(
        m("Aren", 18_000, 7_500, 300), m("Teh", 6_000, 1_500, 260), m("Pandan", 25_000, 9_000, 40),
        m("Matcha", 22_000, 15_000, 30), m("Americano", 15_000, 4_000, 70),
    )

    private fun golongan(menu: List<MenuJual>) = hitungRapor(menu).menu.associate { it.menu.nama to it.golongan }

    @Test fun contohKafeSamaDenganHitunganTangan() {
        val r = hitungRapor(minuman)
        assertEquals(0.14, r.batasLaku, 1e-9)
        assertEquals(5_940_000.0 / 700, r.rataUntung, 1e-6)
        assertEquals(
            mapOf(
                "Aren" to Golongan.ANDALAN, "Teh" to Golongan.LARIS_TIPIS, "Pandan" to Golongan.UNTUNG_KURANG_LAKU,
                "Matcha" to Golongan.KURANG_SEMUA, "Americano" to Golongan.UNTUNG_KURANG_LAKU,
            ),
            golongan(minuman),
        )
        assertEquals(1.237, r.menu.first().rasio!!, 1e-3)
    }

    /** LQA hlm. 45–46: dua menu di golongan yang sama bisa sangat berbeda jaraknya dengan rata-rata. */
    @Test fun yangTipisDenganBatasDiberiTanda() {
        fun dekat(vararg menu: MenuJual) = hitungRapor(menu.toList()).menu.map { it.dekat }
        // Batas laku 23,3%. A 50%, B 30% (28% di atas batas), C 20% (14% di bawah batas), rata-rata untung 10.000.
        assertEquals(
            listOf(Dekat.NYARIS_ANDALAN, null, Dekat.NYARIS_ANDALAN),
            dekat(m("A", 19_800, 10_000, 50), m("B", 18_000, 10_000, 30), m("C", 23_500, 10_000, 20)),
        )
        // Tepat di batas atau sedikit di atasnya: rawan turun, bukan nyaris naik.
        assertEquals(Dekat.RAWAN_TURUN, dekat(m("A", 20_000, 10_000, 50), m("B", 15_000, 10_000, 26), m("C", 25_000, 10_000, 24)).last())
    }

    @Test fun tepatDiBatasMasukYangAtas() {
        // Tiga menu, batas 70 dari 300 porsi. Untungnya sama, jadi semuanya tepat di rata-rata.
        val r = golongan(listOf(m("A", 21_100, 10_000, 160), m("B", 21_100, 10_000, 70), m("C", 21_100, 10_000, 70)))
        assertEquals(setOf(Golongan.ANDALAN), r.values.toSet())
    }

    @Test fun semuaSamaDikenali() {
        assertTrue(hitungRapor(List(5) { m("M$it", 20_000, 9_000, 100) }).samaSemua)
        assertTrue(!hitungRapor(minuman).samaSemua)
    }

    @Test fun nolPenjualanDanMenuRugi() {
        val nol = hitungRapor(listOf(m("A", 20_000, 9_000, 0)))
        assertEquals(0.0, nol.rataUntung)
        assertEquals(0.0, nol.menu.single().bagian)

        val rugi = hitungRapor(listOf(m("A", 10_000, 12_000, 50), m("B", 10_000, 13_000, 40), m("C", 10_000, 11_000, 30)))
        assertTrue(rugi.rataUntung < 0)
        assertTrue(rugi.menu.all { it.rasio == null && it.dekat == null })
        assertEquals(Golongan.LARIS_TIPIS, rugi.menu[1].golongan)
    }

    @Test fun hargaBersihSetelahPesanAntar() {
        assertEquals(1.0, PesanAntar(0.0, 0.2).sisa, 1e-9)
        // 30% pesanan dipotong 20%: 0,7 + 0,3 × 0,8.
        assertEquals(0.94, PesanAntar(0.3, 0.2).sisa, 1e-9)
        // Harga di aplikasinya dinaikkan 25%, jadi potongannya tertutup.
        assertEquals(1.0, PesanAntar(0.3, 0.2, 0.25).sisa, 1e-9)
    }

    @Test fun hargaRataSaatPromo() {
        assertEquals(17_000.0, hargaDenganPromo(20_000.0, 100.0, 30.0, 10_000), 1e-9)
        // Promo yang dicatat lebih banyak dari yang terjual tidak membuat harganya lebih rendah dari harga promo.
        assertEquals(10_000.0, hargaDenganPromo(20_000.0, 20.0, 30.0, 10_000), 1e-9)
        assertEquals(20_000.0, hargaDenganPromo(20_000.0, 0.0, 5.0, 10_000), 1e-9)
    }

    @Test fun batasAmanDibulatkanKeAtas() {
        assertEquals(213, batasAman(260.0, 4_500, 5_500))
        // 290 × 16.120 ÷ 17.120 = 273,06
        assertEquals(274, batasAman(290.0, 16_120, 17_120))
        assertEquals(290, batasAman(290.0, 16_120, 16_120))
        assertNull(batasAman(100.0, -1_000, 500))
        assertNull(batasAman(100.0, 1_000, 0))
    }
}
