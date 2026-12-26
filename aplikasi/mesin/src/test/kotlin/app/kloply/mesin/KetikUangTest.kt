package app.kloply.mesin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/** Mengetik dan menempel harga di setiap negara. */
class KetikUangTest {
    private fun ketik(kode: String, tombol: String, awal: String = ""): String {
        val g = assertNotNull(Negara.dari(kode))
        var k = KetikanUang(awal, awal.length)
        tombol.forEach { c -> k = ketikUang(k.teks, k.teks.substring(0, k.kursor) + c + k.teks.substring(k.kursor), k.kursor + 1, k.lewatRibuan, g) }
        return k.teks
    }

    private fun nilai(kode: String, tombol: String) = bacaUang(ketik(kode, tombol), assertNotNull(Negara.dari(kode)))

    /** Dulu mengetik 4.50 menjadi 450. */
    @Test fun senDiketik() {
        assertEquals(450, nilai("US", "4.50"))
        assertEquals(450, nilai("BR", "4,50"))
        assertEquals(4_500, nilai("KW", "4.500"))
        assertEquals(50, nilai("US", ".50"))
        assertEquals(1_200, nilai("JP", "1200"))
        assertEquals(3_000, nilai("ID", "3000"))
        assertEquals("4.50", ketik("US", "4.509"))
        assertEquals("4.5", ketik("US", "4.a5."))
    }

    /** Papan ketik angka di HP sering hanya punya titik, atau hanya koma. */
    @Test fun tandaDariPapanKetikLain() {
        assertEquals(450, nilai("ES", "4.50"))
        assertEquals(450, nilai("US", "4,50"))
        assertEquals(120_000, nilai("US", "1,200"))
        assertEquals(120_050, nilai("US", "1,200.50"))
        assertEquals(120_000, nilai("DE", "1.200"))
        assertEquals(1_250_000, nilai("US", "12,500"))
        assertEquals(12_500, nilai("ID", "12.500"))
        assertEquals(1_200, nilai("KR", "1,200"))
        assertEquals(450, nilai("SA", "٤٫٥٠"))
    }

    /** Dulu menempel "$1,200.00" menjadi 120000 dolar. */
    @Test fun menempel() {
        fun tempel(kode: String, teks: String, lama: String = "") = assertNotNull(Negara.dari(kode)).let { g -> ketikUang(lama, teks, teks.length, g = g).teks }
        assertEquals("1200", tempel("US", "$1,200.00"))
        assertEquals("1200.5", tempel("US", "1200.5"))
        assertEquals("1200.50", tempel("US", "$1,200.50"))
        assertEquals("1200,50", tempel("DE", "1.200,50 €"))
        assertEquals("38000", tempel("ID", "38rb"))
        assertEquals("38000", tempel("ID", "Rp38.000"))
        assertEquals("125000", tempel("IN", "₹1,25,000"))
        // Yang tidak pasti ditolak; yang sudah tertulis tetap.
        assertEquals("", tempel("US", "4.505"))
        assertEquals("7.25", tempel("US", "€12", "7.25"))
        assertEquals("7.25", tempel("US", "banyak", "7.25"))
        assertEquals("", tempel("US", "", "7.25"))
    }

    @Test fun kursorTetapDiDepanAngkaYangSama() {
        val us = assertNotNull(Negara.dari("US"))
        assertEquals(3, ketikUang("1250", "12.50", 3, g = us).let { assertEquals("12.50", it.teks); it.kursor })
        // Menghapus tanda desimal.
        assertEquals("1250", ketikUang("12.50", "1250", 2, g = us).teks)
    }

    /** Di semua negara: yang tampil terbaca kembali, dan letak angkanya sebanyak yang diketik. */
    @Test fun semuaNegara() = Negara.semua.values.forEach { g ->
        val harga = listOf("5", "45", "1200", "1250000") + if (g.mataUang.desimal > 0) listOf("4${g.tandaDesimal}", "4${g.tandaDesimal}5", "1200${g.tandaDesimal}50") else emptyList()
        harga.forEach { isi ->
            val t = assertNotNull(tampilUang(isi, g), "${g.kode} $isi")
            assertEquals(isi, t.letak.map { t.teks[it] }.joinToString(""), g.kode)
            assertEquals(bacaUang(isi, g), bacaUang(t.teks, g), "${g.kode} ${t.teks}")
            assertEquals(isi.trimEnd(g.tandaDesimal), mentahUang(isi, g).trimEnd(g.tandaDesimal))
        }
    }
}
