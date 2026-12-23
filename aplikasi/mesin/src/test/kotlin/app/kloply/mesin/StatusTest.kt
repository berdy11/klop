package app.kloply.mesin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StatusTest {
    private fun hasil(rasio: Double?, rp: Long) =
        HasilSelisih(0.0, 0.0, 0.0, 1.0, sudahJelasRp = 0, belumJelasRp = rp, rasio = rasio)

    private val stabil = listOf(0.02, 0.03, 0.025, 0.02)

    @Test fun masaKalibrasiTidakPernahMerah() {
        val s = nilaiStatus(hasil(0.9, 5_000_000), riwayat = listOf(0.02, 0.02, 0.02))
        assertEquals(Status.SEDANG, s.status)
        assertTrue(s.masihKalibrasi)
    }

    @Test fun masaKalibrasiMemakaiBatasAwal() {
        assertEquals(Status.AMAN, nilaiStatus(hasil(0.10, 50_000), emptyList()).status)
        assertEquals(Status.SEDANG, nilaiStatus(hasil(0.11, 50_000), emptyList()).status)
    }

    @Test fun merahButuhKeduaSyarat() {
        assertEquals(Status.BESAR, nilaiStatus(hasil(0.09, 157_250), stabil).status)
        assertEquals(Status.SEDANG, nilaiStatus(hasil(0.09, 24_999), stabil).status)
        assertEquals(Status.SEDANG, nilaiStatus(hasil(0.04, 157_250), stabil).status)
    }

    @Test fun setaraNormalDanSelisihNegatifTetapAman() {
        assertEquals(Status.AMAN, nilaiStatus(hasil(0.0225, 90_000), stabil).status)
        assertEquals(Status.AMAN, nilaiStatus(hasil(-0.2, 0), stabil).status)
        assertEquals(Status.AMAN, nilaiStatus(hasil(null, 0), stabil).status)
    }

    @Test fun medianGanjilDanGenap() {
        assertEquals(2.0, median(listOf(3.0, 1.0, 2.0)))
        assertEquals(2.5, median(listOf(4.0, 1.0, 2.0, 3.0)))
    }

    @Test fun formatIndonesia() {
        assertEquals("Rp194.250", rupiah(194_250))
        assertEquals("−Rp1.000", rupiah(-1_000))
        assertEquals("106,5\u00A0liter", jumlah(106.5, "liter"))
        assertEquals("1.250,75", angka(1250.75))
        assertEquals("−0,5", angka(-0.5))
        assertEquals("0", angka(-0.001))
        assertEquals("8,9%", persen(8.5 / 96))
    }
}
