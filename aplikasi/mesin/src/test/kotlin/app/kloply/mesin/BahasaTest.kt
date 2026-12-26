package app.kloply.mesin

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BahasaTest {
    @BeforeTest fun inggris() { bahasa = Bahasa.EN }
    @AfterTest fun kembali() { bahasa = Bahasa.ID }

    @Test fun angkaMemakaiPemisahInggris() {
        assertEquals("194,250", ribuan(194_250))
        assertEquals("−1,500.25", angka(-1500.25))
        assertEquals("Rp1,240,000", rupiah(1_240_000))
        assertEquals("−Rp25,000", rupiah(-25_000))
        assertEquals("8.4%", persen(0.084))
    }

    @Test fun titikDanKomaBertukarHanyaUntukYangDiketik() {
        assertEquals(1250.0, bacaAngka("1,250"))
        assertEquals(1.25, bacaAngka("1.250"))
        assertEquals(1500.25, bacaAngka("1,500.25"))
        assertEquals(1.5, bacaAngka("1.5"))
        assertEquals(1.5, bacaAngka("1,5"))
        listOf("1.250,5", "1,2,3", "1.250.000", "two", "").forEach { assertNull(bacaAngka(it), it) }
        assertEquals(1250.0, bacaAngka("1.250", Bahasa.ID))
        assertEquals(1.25, bacaAngka("1,250", Bahasa.ID))
    }

    /** Yang ditulis aplikasi harus terbaca lagi sebagai angka yang sama, dalam dua bahasa; yang lain menunggu pemisah menurut negara. */
    @Test fun yangDitulisTerbacaLagi() = listOf(Bahasa.ID, Bahasa.EN).forEach { b ->
        bahasa = b
        listOf(0.0, 0.25, 1.25, 999.0, 1000.0, 1250.0, 1250.5, 12_345.67, 1_000_000.0).forEach { assertEquals(it, bacaAngka(angka(it)), "$b $it") }
        listOf(500L, 1_250L, 25_000L, 1_240_000L).forEach { assertEquals(it, bacaRupiah(rupiah(it)), "$b $it") }
    }

    @Test fun rupiahSingkat() {
        assertEquals(38_000, bacaRupiah("38k"))
        assertEquals(1_200_000, bacaRupiah("1.2m"))
        assertEquals(1_500_000, bacaRupiah("1,500k"))
        assertEquals(38_000, bacaRupiah("38rb"))
    }

    @Test fun tanggalDanJam() {
        val jakarta = ZoneId.of("Asia/Jakarta")
        assertEquals("Fri Dec\u00A018, 9:48\u00A0PM\u00A0WIB", waktu(ZonedDateTime.parse("2026-12-18T14:48:00Z").withZoneSameInstant(jakarta)))
        assertEquals("12:05\u00A0AM\u00A0WIB", jam(LocalTime.of(0, 5), jakarta))
        assertEquals("12:00\u00A0PM\u00A0WIB", jam(LocalTime.NOON, jakarta))
        assertEquals("Friday, Dec\u00A025", hariTanggal(LocalDate.of(2026, 12, 25)))
        assertEquals("Dec\u00A018–24", tanggalRentang(Rentang(LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 24))))
        assertEquals("Nov\u00A029–Dec\u00A05", tanggalRentang(Rentang(LocalDate.of(2026, 11, 29), LocalDate.of(2026, 12, 5))))
        assertEquals("August 2026", bulanTahun(YearMonth.of(2026, 8)))
        assertEquals("December 24", tanggalPanjang(LocalDate.of(2026, 12, 24)))
        assertEquals(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), HARI_PENDEK)
    }

    @Test fun satuanDiterjemahkanSaatTampilSaja() {
        assertEquals("1\u00A0bottle", jumlah(1.0, "botol"))
        assertEquals("2.5\u00A0bottles", jumlah(2.5, "botol"))
        assertEquals("1.5\u00A0L", jumlahBaca(1500.0, "ml"))
        assertEquals("3\u00A0jeriken", jumlah(3.0, "jeriken"))
        assertEquals("botol", satuanBaku("Bottles"))
        assertEquals("pak", satuanBaku("pack"))
        assertEquals("gram", satuanBaku("g"))
        bahasa = Bahasa.ID
        assertEquals("2,5\u00A0botol", jumlah(2.5, "botol"))
        assertEquals("bottle", satuanBaku("bottle"))
    }

    /** Catatan kasir mengikuti kebiasaan kasirnya, bukan bahasa aplikasi. */
    @Test fun rekapTetapDibacaCaraIndonesia() {
        val inggris = satuMenu("Latte 12 Rp300.000")
        bahasa = Bahasa.ID
        val indonesia = satuMenu("Latte 12 Rp300.000")
        assertEquals(indonesia?.nama, inggris?.nama)
        assertEquals(indonesia?.jumlah, inggris?.jumlah)
        assertEquals(12, inggris?.jumlah)
    }

    @Test fun tanggalInggrisDiRekapTidakMenjadiMenu() {
        val hariIni = LocalDate.of(2026, 12, 18)
        listOf("17 December", "Thursday, December 17", "Sales Thursday 17 Dec 2026", "Dec 17:").forEach { judul ->
            val r = bacaRekap("$judul\nlatte 18 cups\nginger tea 4", hariIni)
            assertEquals(listOf("latte" to 18L, "ginger tea" to 4L), r.baris.map { it.nama.lowercase() to it.jumlah }, judul)
            assertEquals(LocalDate.of(2026, 12, 17), r.rentang?.dari, judul)
        }
        assertEquals("decaf", bacaRekap("decaf 12", hariIni).baris.single().nama.lowercase())
    }
}
