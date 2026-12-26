package app.kloply.mesin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class SelisihTest {
    /** Contoh susu di prototipe: 18 + 96 − 7,5 = 106,5 L; seharusnya 96 L; basi 2 L; Rp18.500 per liter. */
    private val susu = PeriodeBahan(
        stokAwal = 18.0, hargaStokAwal = 18_500.0,
        belanja = listOf(Belanja(96.0, 1_776_000)),
        stokAkhir = 7.5, seharusnya = 96.0, terbuang = 2.0,
    )

    @Test fun contohSusuCocokDenganPrototipe() {
        val h = hitungSelisih(susu)
        assertEquals(106.5, h.sebenarnya)
        assertEquals(8.5, h.belumJelas)
        assertEquals(10.5, h.hilang)
        assertEquals(37_000, h.sudahJelasRp)
        assertEquals(157_250, h.belumJelasRp)
        assertEquals(194_250, h.hilangRp)
    }

    @Test fun makanKaryawanBukanBahanHilang() {
        val h = hitungSelisih(susu.copy(dikeluarkan = 3.0))
        assertEquals(5.5, h.belumJelas)
        assertEquals(7.5, h.hilang)
    }

    @Test fun terbuangTercatatTetapHilang() {
        val semuaDicatat = hitungSelisih(susu.copy(terbuang = 10.5))
        assertEquals(0.0, semuaDicatat.belumJelas)
        assertEquals(194_250, semuaDicatat.hilangRp)
    }

    @Test fun selisihNegatifTidakMengurangiYangTerbuang() {
        val h = hitungSelisih(susu.copy(seharusnya = 110.0))
        assertEquals(-5.5, h.belumJelas)
        assertEquals(2.0, h.hilang)
        assertEquals(0, h.belumJelasRp)
    }

    @Test fun transferDanReturIkutDihitung() {
        val h = hitungSelisih(susu.copy(transferMasuk = 4.0, transferKeluar = 1.0, retur = 2.0))
        assertEquals(107.5, h.sebenarnya)
    }

    @Test fun hargaMemakaiRataRataTertimbang() {
        val h = hitungSelisih(
            PeriodeBahan(10.0, 10_000.0, listOf(Belanja(30.0, 420_000)), stokAkhir = 0.0, seharusnya = 40.0),
        )
        assertEquals(13_000.0, h.hargaRata)
    }

    @Test fun bahanDariCabangLainIkutRataRataHarganya() {
        val p = PeriodeBahan(2.0, 30_000.0, stokAkhir = 1.0, seharusnya = 7.0, transferMasuk = 6.0, transferMasukRp = 120_000.0)
        assertEquals(22_500.0, hitungSelisih(p).hargaRata)
        assertEquals(0.0, hitungSelisih(p).belumJelas)
        // Harganya tidak diketahui: hanya jumlahnya yang ikut.
        assertEquals(30_000.0, hitungSelisih(p.copy(transferMasukRp = null)).hargaRata)
        assertEquals(20_000.0, hitungSelisih(p.copy(stokAwal = 0.0, stokAkhir = 0.0, seharusnya = 6.0)).hargaRata)
    }

    @Test fun tanpaStokDanBelanjaHargaKosong() {
        val h = hitungSelisih(PeriodeBahan(0.0, 0.0, stokAkhir = 0.0, seharusnya = 0.0))
        assertNull(h.hargaRata)
        assertNull(h.hilangRp)
        assertNull(h.rasio)
    }

    @Test fun sisaPembulatanTidakMunculSebagaiSelisih() {
        val h = hitungSelisih(PeriodeBahan(0.1, 1.0, listOf(Belanja(0.2, 1)), stokAkhir = 0.0, seharusnya = 0.3))
        assertEquals(0.0, h.belumJelas)
    }

    @Test fun jumlahTidakMasukAkalDitolak() {
        assertFailsWith<IllegalArgumentException> { susu.copy(stokAkhir = -1.0) }
        assertFailsWith<IllegalArgumentException> { susu.copy(stokAwal = Double.NaN) }
        assertFailsWith<IllegalArgumentException> { takaranBeli(100.0, 0.0) }
    }

    @Test fun takaranBeliDibagiHasilBersih() {
        assertEquals(125.0, takaranBeli(100.0, 0.8))
        assertEquals(150.0, takaranBeli(150.0, 1.0))
    }
}
