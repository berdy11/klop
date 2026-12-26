package app.kloply.mesin

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HitunganTest {
    @Test fun komaDanTitikDiterima() {
        assertEquals(1.5, bacaAngka("1,5"))
        assertEquals(1.5, bacaAngka("1.5"))
        assertEquals(1500.0, bacaAngka("1.500"))
        assertEquals(1500.25, bacaAngka("1.500,25"))
        assertEquals(0.5, bacaAngka(",5"))
        assertEquals(2.0, bacaAngka("2,"))
        assertEquals(0.0, bacaAngka("0"))
    }

    @Test fun bukanAngkaTidakMenjadiAngka() {
        listOf("", " ", "-", "-2", "dua", "1,2,3", ",", "1e9").forEach { assertNull(bacaAngka(it), it) }
    }

    @Test fun seperempatanDitulisPecahan() {
        assertEquals("2" to "¼", pecahan(2.25))
        assertEquals("0" to "½", pecahan(0.5))
        assertEquals("1,3" to null, pecahan(1.3))
        assertEquals("7" to null, pecahan(7.0))
    }

    @Test fun jumlahJanggalDitanyaUlang() {
        assertTrue(terlaluBanyak(45.0, 14.0))
        assertFalse(terlaluBanyak(42.0, 14.0))
        assertFalse(terlaluBanyak(45.0, null))
        assertFalse(terlaluBanyak(45.0, 0.0))
        // Nol dan yang di bawah seperempat hitungan lalu.
        listOf(0.0 to 14.0, 3.0 to 14.0, 0.0 to null).forEach { (x, lalu) -> assertTrue(perluDicek(x, lalu), "$x $lalu") }
        listOf(3.5 to 14.0, 14.0 to 14.0, 42.0 to 14.0, 0.0 to 0.0, 2.0 to 0.0, 0.25 to null, 0.25 to 1.0).forEach { (x, lalu) -> assertFalse(perluDicek(x, lalu), "$x $lalu") }
    }

    @Test fun waktuMengikutiZonaHp() {
        val saat = ZonedDateTime.parse("2026-12-18T14:48:00Z")
        assertEquals("Jum 18\u00A0Des, 21.48\u00A0WIB", waktu(saat.withZoneSameInstant(ZoneId.of("Asia/Jakarta"))))
        assertEquals("Jum 18\u00A0Des, 22.48\u00A0WITA", waktu(saat.withZoneSameInstant(ZoneId.of("Asia/Makassar"))))
        assertEquals("Jumat, 25\u00A0Des", hariTanggal(LocalDate.of(2026, 12, 25)))
    }

    @Test fun sapaanMengikutiJam() {
        assertEquals(BagianHari.MALAM, bagianHari(LocalTime.of(3, 59)))
        assertEquals(BagianHari.PAGI, bagianHari(LocalTime.of(4, 0)))
        assertEquals(BagianHari.SIANG, bagianHari(LocalTime.of(10, 0)))
        assertEquals(BagianHari.SORE, bagianHari(LocalTime.of(14, 0)))
        assertEquals(BagianHari.MALAM, bagianHari(LocalTime.of(18, 30)))
    }
}
