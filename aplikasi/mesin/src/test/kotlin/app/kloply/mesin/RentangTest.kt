package app.kloply.mesin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import java.time.LocalDate
import java.time.ZonedDateTime

class RentangTest {
    private fun des(h: Int) = LocalDate.of(2026, 12, h)

    @Test fun tulisan() {
        assertEquals("Kam 24\u00A0Des", tanggalRentang(Rentang(des(24))))
        assertEquals("18–24\u00A0Des", tanggalRentang(Rentang(des(18), des(24))))
        assertEquals("29\u00A0Nov–5\u00A0Des", tanggalRentang(Rentang(LocalDate.of(2026, 11, 29), des(5))))
    }

    @Test fun bentrokBilaAdaHariYangSama() {
        val minggu = Rentang(des(18), des(24))
        assertTrue(minggu.bentrok(Rentang(des(24))))
        assertTrue(Rentang(des(18)).bentrok(minggu))
        assertFalse(minggu.bentrok(Rentang(des(25))))
        assertFalse(minggu.bentrok(Rentang(des(11), des(17))))
        assertFailsWith<IllegalArgumentException> { Rentang(des(2), des(1)) }
    }

    @Test fun lewatTengahMalamMasihKemarin() {
        fun pada(jam: String) = tanggalJual(ZonedDateTime.parse("2026-12-24T$jam:00+08:00[Asia/Makassar]"))
        assertEquals(des(23), pada("00:30"))
        assertEquals(des(23), pada("03:59"))
        assertEquals(des(24), pada("04:00"))
    }
}
