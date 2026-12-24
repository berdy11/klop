package app.kloply.mesin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ModalTest {
    private val kopiSusu = listOf(
        BahanResep("Espresso blend", 18.0, "gram", 210.0), BahanResep("Susu UHT full cream", 150.0, "ml", 18.5),
        BahanResep("Gula aren cair", 25.0, "ml", 58.0), BahanResep("Gelas, tutup, sedotan", 1.0, "set", 1400.0),
    )

    @Test fun modalPerPorsi() {
        val m = hitungModal(kopiSusu) as Modal.Ada
        assertEquals(9_405, m.rp)
        assertEquals(listOf<Long>(3_780, 2_775, 1_450, 1_400), m.rincian.map { it.nilaiRp })
        assertEquals(Untung(10_595, 47), hitungUntung(20_000, m.rp))
        assertTrue(hitungUntung(9_000, m.rp).rugi)
    }

    @Test fun hargaYangKurangTidakDianggapNol() {
        assertEquals(Modal.HargaKurang(listOf("Boba")), hitungModal(kopiSusu + BahanResep("Boba", 30.0, "gram", null)))
        assertEquals(9_405, (hitungModal(kopiSusu + BahanResep("Boba", null, "gram", null)) as Modal.Ada).rp)
        assertEquals(Modal.BelumAda, hitungModal(listOf(BahanResep("Boba", null, "gram", 90.0))))
    }

    @Test fun isiKemasan() {
        assertEquals(25_000.0, usulIsiKemasan(25.0, "gram"))
        assertNull(usulIsiKemasan(250.0, "ml"))
        assertNull(usulIsiKemasan(12.0, "butir"))
        assertEquals(1000.0, isiPasti("kg", "gram"))
        assertEquals(1.0, isiPasti("butir", "butir"))
        assertNull(isiPasti("kg", "butir"))
    }
}

class SatuanTest {
    @Test fun satuanYangSamaTidakDianggapBaru() {
        assertEquals(listOf("kg", "gram", "liter", "ml", "pak", "jeriken besar"), listOf("KG", " gr", "Ltr", "cc", "bungkus", " Jeriken  besar ").map(::satuanBaku))
        assertEquals(listOf(true, false, false), listOf("toples", "12", " ").map(::satuanSah))
    }

    @Test fun hasilBersihDariSekaliTimbang() {
        assertEquals(0.85, hasilBersih(1000.0, 850.0))
        assertEquals(1.0, hasilBersih(500.0, 500.0))
        assertEquals(null, hasilBersih(500.0, 600.0))
        assertEquals(null, hasilBersih(null, 600.0))
        assertEquals(null, hasilBersih(0.0, 0.0))
    }
}
