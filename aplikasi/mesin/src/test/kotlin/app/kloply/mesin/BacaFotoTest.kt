package app.kloply.mesin

import java.time.LocalDate
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class BacaFotoTest {
    private val hari = LocalDate.of(2026, 12, 24)

    /** Kata yang diawali "?" dibuat samar. Baris ke-i miring sebesar [miring] di atas sampai [bawah] di baris terakhir. */
    private fun foto(teks: String, yakin: Float = 95f, miring: Double = 0.0, bawah: Double = miring): List<KataFoto> {
        val baris = teks.trimIndent().lines()
        return baris.flatMapIndexed { i, l ->
            val lereng = miring + (bawah - miring) * i / maxOf(1, baris.size - 1)
            Regex("\\S+").findAll(l).map { m ->
                val kata = m.value.removePrefix("?")
                val kiri = m.range.first * 24
                val y = 100 + i * 60 + (kiri * lereng).roundToInt()
                KataFoto(kata, if (m.value != kata) 60f else yakin, kiri, y, kiri + kata.length * 22, y + 30, i)
            }
        }
    }

    private fun baca(teks: String, menu: Set<String> = emptySet()) = assertNotNull(bacaFoto(foto(teks), hari) { it in menu })
    private fun HasilBaca.ringkas() = baris.map { it.nama to it.jumlah }

    @Test fun kartuDenganOmzetDiBawahNamanya() {
        val r = baca("""
            Penjualan Produk
            24 Des 2026
            Kopi Susu Gula Aren       41
            Rp 738.000
            Ayam Geprek Lv 3          16
            Rp 336.000
            Total 57
        """)
        assertEquals(listOf("Kopi Susu Gula Aren" to 41L, "Ayam Geprek Lv 3" to 16L), r.ringkas())
        assertEquals(listOf(null, Ragu.DuaAngka(16)), r.baris.map { it.ragu })
        assertEquals(Rentang(hari), r.rentang)
        assertEquals(listOf("Penjualan Produk"), r.sisa)
        assertNull(r.bedaTotal)
        // Potongannya di sekitar angkanya, tidak melewati tepi tulisan.
        assertEquals(Letak(668 - 270, 220, 668, 250), r.baris[0].letak)
    }

    @Test fun tabelDanStruk() {
        val r = baca("""
            KEDAI UJI
            LAPORAN SHIFT 24-12-26
            Menu                 Qty   Total
            Caffe Latte          18    450,000
            Es Teh Manis         37    Rp222.000
            41x Kopi Susu              Rp 738 .000
            Roti Bakar 9x              153.000
        """)
        assertEquals(listOf("Caffe Latte" to 18L, "Es Teh Manis" to 37L, "Kopi Susu" to 41L, "Roti Bakar" to 9L), r.ringkas())
        assertEquals(listOf("KEDAI UJI", "Menu Qty Total"), r.sisa)
    }

    /** Difoto agak menyerong: garis atas naik, garis bawah turun, dan pembacanya memutus baris terakhir. */
    @Test fun fotoMenyerongDisusunLagi() {
        val teks = "Kopi Susu Gula Aren                     41\n" + (1..8).joinToString("\n") { "Menu nomor$it panjang sekali              ${10 + it}" } + "\nEs Teh                                  37"
        val kata = foto(teks, miring = -0.05, bawah = 0.04).map { if (it.teks == "37") KataFoto(it.teks, it.yakin, it.kiri, it.atas, it.kanan, it.bawah, 99) else it }
        val r = assertNotNull(bacaFoto(kata, hari))
        assertEquals(10, r.baris.size)
        assertEquals("Kopi Susu Gula Aren" to 41L, r.ringkas().first())
        assertEquals("Es Teh" to 37L, r.ringkas().last())
    }

    /** Terjadi di emulator, 25 Des 2026: "41" terbaca "A1". Barisnya ditanyakan, dan omzet di bawahnya tidak dianggap tertinggal. */
    @Test fun angkaYangTerbacaHurufDitanyakan() {
        val r = baca("""
            Nama menu                Qty
            Kopi Susu Gula Aren       A1
            Rp 738.000
            Cafe Latte                18
            Rp 450.000
            Americano                 12
            Rp 240.000
            Es Teh Manis              37
            Rp 222.000
            Roti Bakar                kn
            Rp 60.000
            Total 113
        """)
        assertEquals(listOf("Cafe Latte" to 18L, "Americano" to 12L, "Es Teh Manis" to 37L, "Kopi Susu Gula Aren" to 41L, "Roti Bakar" to 0L), r.ringkas())
        // Keduanya tetap dipastikan pengguna: yang satu tinggal diiyakan, yang satu diketik.
        assertEquals(listOf(Ragu.KurangJelas, Ragu.TakTerbaca), r.baris.takeLast(2).map { it.ragu })
        assertEquals(listOf("Nama menu Qty"), r.sisa)
        assertEquals(113L to 108L, r.bedaTotal)
    }

    @Test fun yangSamarDitandaiDanFotoBuramDitolak() {
        val r = baca("Latte   ?18\nMocha    4l\nAmericano   12")
        assertEquals(listOf("Latte" to 18L, "Mocha" to 41L, "Americano" to 12L), r.ringkas())
        assertEquals(listOf(Ragu.KurangJelas, Ragu.KurangJelas, null), r.baris.map { it.ragu })
        assertNull(bacaFoto(foto("Latte 18\nMocha 4", yakin = 70f), hari))
        assertNull(bacaFoto(emptyList(), hari))
    }

    @Test fun jumlahDiBawahNamanya() {
        val r = baca("Kopi Susu\n41 terjual\nRp 738.000\nLatte\nRp 450.000\n18\nMocha\nEs Teh   7", setOf("Mocha"))
        assertEquals(listOf("Kopi Susu" to 41L, "Latte" to 18L, "Mocha" to 0L, "Es Teh" to 7L), r.ringkas())
        // Menunya dikenal tetapi angkanya tidak terbaca: tetap tampil, supaya bisa diisi.
        assertEquals(Ragu.TakTerbaca, r.baris[2].ragu)
        // Angkanya entah di mana, jadi yang ditunjukkan selebar tulisannya.
        assertEquals(Letak(0, 460, 238, 490), r.baris[2].letak)
        assertEquals(emptyList(), r.sisa)
    }

    @Test fun totalYangBerbedaDisebutkan() {
        assertEquals(60L to 57L, baca("Latte 41\nMocha 16\nTotal 60").bedaTotal)
        // Banyaknya menu, bukan porsi.
        assertNull(baca("Latte 41\nMocha 16\nTotal item 2").bedaTotal)
        assertNull(baca("Latte 41\nMocha 16\nTotal Rp 1.074.000").bedaTotal)
    }

    @Test fun bilahHpDanTanggalPendekTidakMenjadiMenu() {
        val r = baca("21.30          LTE 87%\n18/12 - 24/12\nAyam 1/2 ekor   12\nTotal Penjualan Rp 900.000\nLatte 3\nLatte 2")
        assertEquals(listOf("Ayam 1/2 ekor" to 12L, "Latte" to 5L), r.ringkas())
        assertEquals(Ragu.Dijumlahkan, r.baris[1].ragu)
        assertEquals(Rentang(LocalDate.of(2026, 12, 18), hari), r.rentang)
    }
}
