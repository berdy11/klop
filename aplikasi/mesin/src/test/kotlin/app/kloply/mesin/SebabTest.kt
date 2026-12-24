package app.kloply.mesin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SebabTest {
    /** Seharusnya 100; terpakai 100 + [lebih] + [terbuang]. */
    private fun sebab(lebih: Double, riwayat: List<Double> = emptyList(), terbuang: Double = 0.0, data: PetunjukData = PetunjukData()): List<KemungkinanSebab> {
        val p = PeriodeBahan(300.0, 1000.0, stokAkhir = 200.0 - lebih - terbuang, seharusnya = 100.0, terbuang = terbuang)
        return kemungkinanSebab(p, hitungSelisih(p), riwayat, data)
    }

    @Test fun dalamBatasBiasanyaTidakDicariSebabnya() {
        assertEquals(emptyList(), sebab(0.0))
        assertEquals(emptyList(), sebab(10.0))
        assertEquals(emptyList(), sebab(-10.0))
        // Terbuang yang dicatat sudah jelas sebabnya, berapa pun jumlahnya.
        assertEquals(emptyList(), sebab(5.0, terbuang = 60.0))
        assertEquals(emptyList(), sebab(20.0, listOf(0.2, 0.2, 0.2, 0.2)))
    }

    @Test fun tanpaPetunjukSemuanyaCekDulu() {
        val s = sebab(30.0)
        assertEquals(listOf(Sebab.TERBUANG_BELUM_DICATAT, Sebab.TAKARAN, Sebab.PENJUALAN_TIDAK_TERCATAT), s.map { it.sebab })
        assertTrue(s.none { it.mungkin })
        assertEquals(listOf(Sebab.TAKARAN, Sebab.PENJUALAN_TIDAK_TERCATAT), sebab(30.0, terbuang = 2.0).map { it.sebab })
    }

    @Test fun lebihYangStabilMenunjukTakaran() {
        assertEquals(KemungkinanSebab(Sebab.TAKARAN, true), sebab(30.0, listOf(0.25, 0.28)).first())
        assertEquals(KemungkinanSebab(Sebab.LONJAKAN, false), sebab(30.0, listOf(0.05, 0.04)).first())
        assertEquals(Sebab.LONJAKAN, sebab(30.0, listOf(-0.05, 0.0)).first().sebab)
    }

    @Test fun petunjukDariCatatanDidahulukan() {
        val s = sebab(30.0, listOf(0.25, 0.28), data = PetunjukData(adaHariKosong = true, resepContoh = true, belanjaKembar = true))
        assertEquals(listOf(Sebab.BELANJA_DOBEL, Sebab.PENJUALAN_KOSONG, Sebab.RESEP_CONTOH), s.map { it.sebab })
        assertTrue(s.all { it.mungkin })
    }

    @Test fun kurangDariResepPunyaSebabSendiri() {
        assertEquals(
            listOf(Sebab.BELANJA_BELUM_DICATAT, Sebab.SALAH_HITUNG, Sebab.PORSI_KECIL),
            sebab(-30.0, data = PetunjukData(adaHariKosong = true, belanjaKembar = true)).map { it.sebab },
        )
    }

    @Test fun tidakAdaPenjualanTetapDijelaskan() {
        val p = PeriodeBahan(10.0, 1000.0, stokAkhir = 5.0, seharusnya = 0.0)
        assertEquals(3, kemungkinanSebab(p, hitungSelisih(p), listOf(0.1, 0.1), PetunjukData()).size)
    }
}
