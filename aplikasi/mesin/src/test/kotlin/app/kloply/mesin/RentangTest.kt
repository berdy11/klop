package app.kloply.mesin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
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

    @Test fun hariYangSama() {
        val minggu = Rentang(des(18), des(24))
        assertEquals(7, minggu.lama)
        assertEquals(des(24), minggu.hari.last())
        assertEquals(3, minggu.irisan(Rentang(des(22), des(28))))
        assertEquals(1, Rentang(des(18)).irisan(minggu))
        assertEquals(0, minggu.irisan(Rentang(des(25))))
    }

    @Test fun batasPenjualanSaatMenghitung() {
        fun pada(jam: String) = tanggalHitung(ZonedDateTime.parse("2026-12-24T$jam:00+08:00[Asia/Makassar]"))
        assertEquals(des(24), pada("21:30"))
        assertEquals(des(23), pada("09:00"))
        assertEquals(des(23), pada("00:30"))
    }

    @Test fun jadwalHitungSelaluDiJamYangSama() {
        // Dihitung setelah tutup: hari yang sama. Dihitung lewat tengah malam atau sebelum buka: sehari sesudah penjualannya.
        assertEquals(LocalDateTime.of(2026, 12, 25, 22, 0), jadwalBerikut(des(18), LocalTime.of(22, 0)))
        assertEquals(LocalDateTime.of(2026, 12, 26, 1, 0), jadwalBerikut(des(18), LocalTime.of(1, 0)))
        fun pertama(jam: String) = jadwalPertama(ZonedDateTime.parse("2026-12-24T$jam:00+08:00[Asia/Makassar]"), LocalTime.of(22, 0)).toLocalDate()
        assertEquals(des(24), pertama("20:00"))
        assertEquals(des(25), pertama("22:00"))
    }

    @Test fun satuanYangEnakDibaca() {
        assertEquals("1,5\u00A0liter", jumlahBaca(1500.0, "ml"))
        assertEquals("900\u00A0gram", jumlahBaca(900.0, "gram"))
        assertEquals("2.400\u00A0set", jumlahBaca(2400.0, "set"))
    }

    @Test fun hariLiburTidakDihitungSebagaiHariJualan() {
        // Tutup setiap Senin: 14 hari jualan ada di dalam 16 hari kalender.
        val hari = Rentang(LocalDate.of(2026, 11, 2), LocalDate.of(2026, 12, 18)).hari.filter { it.dayOfWeek.value != 1 }
        assertEquals(Rentang(LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 18)), rentangHari(hari, 14))
        assertEquals(Rentang(LocalDate.of(2026, 11, 3), LocalDate.of(2026, 12, 18)), rentangHari(hari, 999))
        assertEquals(null, rentangHari(emptyList(), 14))
        assertEquals("Desember 2026", bulanTahun(java.time.YearMonth.of(2026, 12)))
    }
}
