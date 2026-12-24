package app.kloply.mesin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HargaTest {
    @Test fun caraMenulisRupiah() {
        assertEquals(390_000, bacaRupiah("Rp390.000"))
        assertEquals(390_000, bacaRupiah("rp 390.000,-"))
        assertEquals(390_000, bacaRupiah("390000"))
        assertEquals(390_000, bacaRupiah("390rb"))
        assertEquals(1_200_000, bacaRupiah("1,2jt"))
        assertEquals(1_200_000, bacaRupiah("1.2 juta"))
        assertEquals(1_235_000, bacaRupiah("1,235jt"))
        listOf("", "Rp", "0", "abc", "-5000", "rb").forEach { assertNull(bacaRupiah(it), it) }
    }

    @Test fun hargaDibandingkanDenganBelanjaTerakhir() {
        assertEquals(NilaiHarga.Wajar, nilaiHarga(444_000, 24.0, 18_500.0))
        assertEquals(NilaiHarga.Wajar, nilaiHarga(20_000, 1.0, 18_500.0))
        assertEquals(NilaiHarga.Naik(19), nilaiHarga(22_000, 1.0, 18_500.0))
    }

    @Test fun kurangNolDitawarkanAngkaYangMungkin() {
        assertEquals(NilaiHarga.Jauh(444_000), nilaiHarga(444, 24.0, 18_500.0))
        assertEquals(NilaiHarga.Jauh(18_500), nilaiHarga(185_000, 1.0, 18_500.0))
        assertEquals(NilaiHarga.Jauh(null), nilaiHarga(74_000, 1.0, 18_500.0))
        assertEquals(NilaiHarga.Jauh(16_000), nilaiHarga(16, 1.0, null))
        assertEquals(NilaiHarga.Wajar, nilaiHarga(16_000, 1.0, null))
    }

    @Test fun pecahanMenggantiBukanMenambah() {
        assertEquals(2.5, gantiPecahan(2.0, 0.5))
        assertEquals(2.25, gantiPecahan(2.5, 0.25))
        assertEquals(2.0, gantiPecahan(2.5, 0.0))
        assertEquals(1.0, gantiPecahan(0.5, 0.0))
    }
}
