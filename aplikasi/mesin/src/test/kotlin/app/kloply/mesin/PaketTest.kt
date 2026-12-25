package app.kloply.mesin

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PaketTest {
    private val awal = Instant.parse("2026-12-26T03:00:00Z")
    private fun hari(n: Long, jam: Long = 0) = awal + Duration.ofDays(n) + Duration.ofHours(jam)
    private fun bayar(paket: Paket, status: StatusLangganan, sampai: Instant?, diperiksa: Instant = awal) = Berbayar(paket, status, sampai, diperiksa)

    @Test fun tanpaLanggananTidakAdaBatas() {
        val h = Hak.TERBUKA
        assertNull(h.batasBahan)
        assertNull(h.batasCabang)
        assertNull(h.riwayatSejak(LocalDate.of(2026, 12, 26)))
        assertTrue(h.bolehLink && h.bolehRapor && h.bolehFoto && h.peringatanHarga && h.bolehTambahCabang(99))
        assertEquals(emptySet(), h.cabangTerkunci(listOf("a", "b", "c", "d")))
    }

    @Test fun isiSetiapPaket() {
        val gratis = Hak(Paket.GRATIS)
        assertEquals(15, gratis.batasBahan)
        assertEquals(LocalDate.of(2026, 9, 26), gratis.riwayatSejak(LocalDate.of(2026, 12, 26)))
        // Bulan yang lebih pendek: 31 Mei mundur tiga bulan ke akhir Februari.
        assertEquals(LocalDate.of(2027, 2, 28), gratis.riwayatSejak(LocalDate.of(2027, 5, 31)))
        assertFalse(gratis.bolehLink || gratis.bolehRapor || gratis.bolehFoto || gratis.peringatanHarga)
        listOf(Hak(Paket.PRO), Hak(Paket.USAHA)).forEach { h ->
            assertNull(h.batasBahan)
            assertNull(h.riwayatSejak(LocalDate.of(2026, 12, 26)))
            assertTrue(h.bolehLink && h.bolehRapor && h.bolehFoto && h.peringatanHarga)
        }
    }

    @Test fun batasCabang() {
        assertTrue(Hak(Paket.GRATIS).bolehTambahCabang(0))
        assertFalse(Hak(Paket.GRATIS).bolehTambahCabang(1))
        assertFalse(Hak(Paket.PRO).bolehTambahCabang(1))
        assertTrue(Hak(Paket.USAHA).bolehTambahCabang(2))
        assertFalse(Hak(Paket.USAHA).bolehTambahCabang(3))
    }

    @Test fun cabangYangTerkunci() {
        val semua = listOf("a", "b", "c", "d")
        assertEquals(setOf("d"), Hak(Paket.USAHA).cabangTerkunci(semua))
        assertEquals(setOf("b"), Hak(Paket.USAHA).cabangTerkunci(semua, listOf("d", "c")))
        assertEquals(setOf("a", "b", "d"), Hak(Paket.PRO).cabangTerkunci(semua, listOf("c")))
        // Cabang yang dipilih tetapi sudah ditutup tidak memakai jatah.
        assertEquals(setOf("b", "c", "d"), Hak(Paket.PRO).cabangTerkunci(semua, listOf("tutup")))
        assertEquals(emptySet(), Hak(Paket.PRO).cabangTerkunci(listOf("a")))
    }

    @Test fun masaCobaEmpatBelasHari() {
        assertEquals(Hak(Paket.GRATIS), CatatanPaket().hak(awal))
        assertTrue(CatatanPaket().bolehCoba)
        val c = CatatanPaket(coba = awal)
        assertFalse(c.bolehCoba)
        assertEquals(hari(14), c.cobaSampai)
        assertEquals(Hak(Paket.PRO, coba = true), c.hak(awal))
        assertEquals(Hak(Paket.PRO, coba = true), c.hak(hari(14) - Duration.ofSeconds(1)))
        assertEquals(Hak(Paket.GRATIS), c.hak(hari(14)))
        assertFalse(c.bolehCoba)
    }

    @Test fun jamDimundurkanTidakMemperpanjang() {
        val c = CatatanPaket(coba = awal, terlihat = hari(15))
        assertEquals(hari(15), c.waktu(hari(2)))
        assertEquals(Hak(Paket.GRATIS), c.hak(c.waktu(hari(2))))
        assertEquals(hari(16), c.waktu(hari(16)))
        assertEquals(awal, CatatanPaket().waktu(awal))
    }

    @Test fun masaCobaDiAkunLebihAwal() {
        assertEquals(hari(-5), CatatanPaket(coba = awal).cocokkanCoba(hari(9)).coba)
        assertEquals(awal, CatatanPaket(coba = awal).cocokkanCoba(hari(20)).coba)
        assertEquals(hari(-5), CatatanPaket().cocokkanCoba(hari(9)).coba)
    }

    @Test fun langgananAktifTetapJalanTanpaInternet() {
        val b = bayar(Paket.PRO, StatusLangganan.AKTIF, hari(30))
        assertTrue(b.berlaku(hari(30)))
        // Mungkin sudah diperpanjang, hanya belum bisa diperiksa.
        assertTrue(b.berlaku(hari(36)))
        assertFalse(b.berlaku(hari(37)))
        // Dari Google Play di HP, tanpa tanggal akhir.
        val p = bayar(Paket.PRO, StatusLangganan.AKTIF, null)
        assertTrue(p.berlaku(hari(6)))
        assertFalse(p.berlaku(hari(7)))
    }

    @Test fun setiapKeadaanLangganan() {
        fun hak(s: StatusLangganan, kini: Instant = hari(1)) = CatatanPaket(server = bayar(Paket.USAHA, s, hari(5))).hak(kini).paket
        assertEquals(Paket.USAHA, hak(StatusLangganan.AKTIF))
        assertEquals(Paket.USAHA, hak(StatusLangganan.TENGGANG))
        assertEquals(Paket.USAHA, hak(StatusLangganan.BERHENTI))
        assertEquals(Paket.GRATIS, hak(StatusLangganan.BERHENTI, hari(5)))
        listOf(StatusLangganan.DITAHAN, StatusLangganan.JEDA, StatusLangganan.TERTUNDA, StatusLangganan.HABIS).forEach { assertEquals(Paket.GRATIS, hak(it), it.name) }
    }

    @Test fun paketTertinggiYangDipakai() {
        val c = CatatanPaket(coba = awal, play = bayar(Paket.PRO, StatusLangganan.AKTIF, null), server = bayar(Paket.USAHA, StatusLangganan.AKTIF, hari(30)))
        assertEquals(Hak(Paket.USAHA), c.hak(hari(1)))
        assertEquals(Hak(Paket.PRO), c.copy(server = bayar(Paket.USAHA, StatusLangganan.HABIS, hari(-1))).hak(hari(1)))
        // Pembayaran yang belum masuk tidak menutup masa coba yang masih jalan.
        assertEquals(Hak(Paket.PRO, coba = true), CatatanPaket(coba = awal, play = bayar(Paket.PRO, StatusLangganan.TERTUNDA, null)).hak(hari(1)))
        assertFalse(CatatanPaket(play = bayar(Paket.PRO, StatusLangganan.HABIS, null)).bolehCoba)
    }

    @Test fun kabarYangDitampilkan() {
        val c = CatatanPaket(coba = awal)
        assertNull(CatatanPaket().kabar(awal))
        assertNull(c.kabar(hari(12) - Duration.ofSeconds(1)))
        assertEquals(KabarPaket.AKAN_HABIS, c.kabar(hari(12)))
        assertEquals(KabarPaket.HABIS, c.kabar(hari(14)))
        assertNull(c.copy(play = bayar(Paket.PRO, StatusLangganan.AKTIF, null, hari(12))).kabar(hari(13)))
        assertEquals(KabarPaket.BAYAR, c.copy(server = bayar(Paket.PRO, StatusLangganan.TENGGANG, hari(15))).kabar(hari(13)))
        assertEquals(KabarPaket.BAYAR, CatatanPaket(server = bayar(Paket.PRO, StatusLangganan.DITAHAN, hari(-1))).kabar(awal))
    }

    @Test fun tersimpanDanTerbacaLagi() {
        val c = CatatanPaket(
            awal, hari(3), bayar(Paket.PRO, StatusLangganan.BERHENTI, null), bayar(Paket.USAHA, StatusLangganan.TENGGANG, hari(9), hari(2)),
        )
        assertEquals(c, CatatanPaket.dari(c.data()))
        assertEquals(CatatanPaket(), CatatanPaket.dari(emptyMap()))
        // Isi yang rusak tidak membuat aplikasinya berhenti.
        assertEquals(CatatanPaket(), CatatanPaket.dari(mapOf("coba" to "x", "play" to "pro,aktif", "server" to "lain,aktif,1,2")))
    }

    @Test fun hematDibulatkanKeBawah() {
        assertEquals(25, hematTahunan(39_000_000_000, 349_000_000_000))
        assertEquals(50, hematTahunan(100, 600))
        assertNull(hematTahunan(100, 1200))
        assertNull(hematTahunan(0, 1200))
    }

    @Test fun bahanYangDipantau() {
        val urut = urutNilai((1..20).map { NilaiBahan("b$it", if (it > 15) it * 1000.0 else 0.0, it.toDouble()) })
        assertEquals(listOf("b20", "b19", "b18", "b17", "b16", "b15"), urut.take(6))
        assertNull(terpantau(urut, null, null))
        assertNull(terpantau(urut.take(15), 15, listOf("b1")))
        assertEquals(urut.take(15).toSet(), terpantau(urut, 15, null))
        assertEquals(setOf("b1", "b2"), terpantau(urut, 15, listOf("b1", "b2", "sudah dihapus")))
        assertEquals(15, terpantau(urut, 15, urut)?.size)
        // Pilihannya sudah tidak ada semua: kembali ke yang terbesar.
        assertEquals(urut.take(15).toSet(), terpantau(urut, 15, listOf("lain")))
    }
}
