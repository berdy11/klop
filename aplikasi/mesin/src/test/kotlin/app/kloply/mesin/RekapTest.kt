package app.kloply.mesin

import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RekapTest {
    private val hari = LocalDate.of(2026, 12, 24)
    private fun baca(t: String) = bacaRekap(t.trimIndent(), hari)
    private fun HasilBaca.ringkas() = baris.map { it.nama to it.jumlah }

    @Test fun catatanWhatsApp() {
        val r = baca("Jumat 18/12\nkopsu aren 41\nlatte 18, americano 12\nroti bakar 9 (1 buat anak2)")
        assertEquals(listOf("Kopsu aren" to 41L, "Latte" to 18L, "Americano" to 12L, "Roti bakar" to 9L), r.ringkas())
        assertEquals("1 buat anak2", r.baris.last().catatan)
        assertEquals(Rentang(LocalDate.of(2026, 12, 18)), r.rentang)
        assertTrue(r.sisa.isEmpty() && r.baris.all { it.ragu == null })
    }

    /** Pesan yang disalin dari WhatsApp membawa jam dan nama pengirimnya. */
    @Test fun beberapaHariSekaligus() {
        val r = baca("[17/12 21.40] Rina: *Rekap Kamis 17 Des*\n☕ latte 20\n[18/12 21.52] Rina: Jumat, 18 Desember 2026\nlatte = 25 cup\n- moka : 3")
        assertEquals(listOf(Triple("Latte", 17, 20L), Triple("Latte", 18, 25L), Triple("Moka", 18, 3L)), r.baris.map { Triple(it.nama, it.tanggal?.dayOfMonth, it.jumlah) })
        assertEquals(Rentang(LocalDate.of(2026, 12, 17), LocalDate.of(2026, 12, 18)), r.rentang)
    }

    @Test fun rupiahDanTotalTidakMenjadiJumlah() {
        val r = baca("latte 18 324.000\namericano 12 x 15rb\nmoka 5 @20.000\ntotal 35\nomzet Rp684.000\nQRIS 200rb")
        assertEquals(listOf("Latte" to 18L, "Americano" to 12L, "Moka" to 5L), r.ringkas())
        assertEquals(listOf("total 35", "omzet Rp684.000", "QRIS 200rb"), r.sisa)
    }

    @Test fun yangMeraguDitandai() {
        assertEquals(Ragu.Rupiah(18_000.0), baca("latte 3 18000").baris.single().ragu)
        assertEquals(Ragu.Besar, baca("es teh 1500").baris.single().ragu)
        assertEquals(Ragu.DuaAngka(4), baca("paket 2 orang 4").baris.single().ragu)
        assertEquals(Ragu.Dibulatkan(2.5), baca("latte 2,5").baris.single().ragu)
        assertEquals(Ragu.Dijumlahkan, baca("latte 2\nLATTE 3").baris.single().ragu)
        assertEquals(5, baca("latte 2\nLATTE 3").baris.single().jumlah)
        assertEquals(listOf("stok 5 + 3", "Semoga besok ramai"), baca("stok 5 + 3\nSemoga besok ramai").sisa)
    }

    @Test fun tabelYangDisalin() {
        assertEquals(listOf("Latte" to 18L, "Moka" to 4L), baca("Latte;18;324000\nMoka\t4\t80000").ringkas())
        assertEquals(listOf("Latte" to 18L, "Kopi susu" to 2L), baca("1. Latte 18\n2) 2x kopi susu").ringkas())
    }

    /** "10 martabak" bukan tanggal 10 Maret. */
    @Test fun namaYangMiripBulan() = assertEquals(listOf("Martabak" to 10L, "Jus mangga" to 9L), baca("10 martabak\njus mangga 9").ringkas())

    @Test fun tanggalDiBerbagaiTulisan() {
        val h = LocalDate.of(2026, 12, 18)
        listOf("18/12/2026", "18-12-26", "2026-12-18", "18 Des 2026", "18 Desember 2026", "Dec 18, 2026", "18.12.2026").forEach { assertEquals(listOf(h), cariTanggal(it), it) }
        assertEquals(listOf(h), cariTanggal("12/18/2026", bulanDulu = true))
        assertEquals(listOf(h), cariTanggal("Jumat 18/12", hariIni = hari))
        // Yang belum terjadi berarti tahun lalu.
        assertEquals(listOf(LocalDate.of(2025, 12, 30)), cariTanggal("30 Des", hariIni = hari))
        assertTrue(cariTanggal("21.30.15").isEmpty() && cariTanggal("31/02/2026").isEmpty())
        assertTrue(bulanDulu(listOf("12/05/2026", "12/18/2026")) && !bulanDulu(listOf("12/05/2026", "18/12/2026")) && !bulanDulu(listOf("12/05/2026")))
    }

    @Test fun jamDiLaporan() {
        assertEquals(LocalTime.of(8, 54), cariJam("2023-01-02 08:54:34"))
        assertEquals(LocalTime.of(21, 5), cariJam("18.12.2026 9:05 PM"))
        assertNull(cariJam("18.12.2026"))
    }

    @Test fun tebakanMenu() {
        val menu = listOf("Kopi susu gula aren", "Es latte", "Es teh jumbo", "Jus alpukat", "Roti bakar cokelat", "Es teh manis").map { it to it }
        fun tebak(n: String) = tebakMenu(n, menu)?.let { it.isi to it.pasti }
        assertEquals("Es latte" to true, tebak("ICE  LATTE"))
        assertEquals("Kopi susu gula aren" to false, tebak("ES KOPSU AREN (L)"))
        assertEquals("Es teh jumbo" to false, tebak("ES TEH JMB"))
        assertEquals("Jus alpukat" to false, tebak("JUS ALPKT"))
        assertEquals("Roti bakar cokelat" to false, tebak("Roti bakar coklat keju"))
        assertNull(tebak("Es teh tawar panas"))
        assertNull(tebak("Kentang goreng"))
        assertNull(tebak("..."))
    }
}
