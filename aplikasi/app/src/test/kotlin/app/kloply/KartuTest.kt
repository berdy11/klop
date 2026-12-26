package app.kloply

import android.graphics.BitmapFactory
import androidx.compose.ui.text.font.createFontFamilyResolver
import app.kloply.mesin.PeriodeBahan
import app.kloply.mesin.Rentang
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Isi dan gambar kartu WA. Yang paling penting: Versi Tim tidak pernah memuat rupiah. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KartuTest {
    @get:Rule val bahasa = BahasaUji()

    private val konteks = RuntimeEnvironment.getApplication()
    private val minggu = Rentang(LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 18))
    private val biasa = LaporanSendiri(minggu, 1, true, emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), false, false, null, 5)

    private fun kartu(versi: VersiKartu, s: LaporanSendiri = biasa, l: Laporan = Contoh.laporan, usaha: String = "Kedai Teduh") =
        isiKartu(konteks.resources, usaha, l, s, versi)

    private fun simpan(nama: String, isi: IsiKartu): Pair<Int, Int> {
        val g = gambarKartu(isi, createFontFamilyResolver(konteks))
        val berkas = tulisKartu(konteks, g, "Kedai \"Teduh\" / Dago", minggu.sampai)
        assertEquals("Kloply Kedai Teduh Dago 2026-12-18.jpg", berkas.name)
        berkas.copyTo(File("build/tangkapan/$nama.jpg").apply { parentFile!!.mkdirs() }, overwrite = true)
        val b = BitmapFactory.decodeFile(berkas.path)
        return b.width to b.height
    }

    /** Semua bahan persis sesuai resep, atau [kurang] liter lebih sedikit. */
    private fun pas(kurang: Double = 0.0) = Contoh.laporan.copy(
        bahan = listOf(BarisBahan("Susu UHT full cream", "liter", PeriodeBahan(10.0, 18_500.0, emptyList(), stokAkhir = 4.0 + kurang, seharusnya = 6.0), emptyList())),
    )

    @Test fun versiTimTanpaRupiah() {
        val lengkap = biasa.copy(sebelumnya = 1_000_000, hariKosong = listOf(minggu.dari))
        listOf(Contoh.laporan, pas(), pas(1.0)).forEach { l ->
            listOf(biasa, lengkap, lengkap.copy(banyak = 3)).forEach { s ->
                val tim = kartu(VersiKartu.TIM, s, l)
                assertFalse("Rp" in tim.dibacakan, tim.dibacakan)
                assertFalse("laporan sebelumnya" in tim.dibacakan, tim.dibacakan)
                assertTrue("Rp" in kartu(VersiKartu.PEMILIK, s, l).dibacakan)
            }
        }
    }

    @Test fun isiVersiPemilik() {
        val l = Contoh.laporan
        val k = kartu(VersiKartu.PEMILIK, biasa.copy(sebelumnya = l.hilangRp + 2_000))
        assertEquals("Kedai Teduh", k.usaha)
        assertEquals("12–18\u00A0Des\u00A02026", k.waktu)
        assertEquals("Turun Rp2.000 dari laporan sebelumnya", k.banding)
        assertEquals(BarisKartu("1.", "Susu UHT full cream", "Rp194.250"), k.baris.first())
        assertEquals(3, k.baris.size)
        assertEquals(listOf("Selisih adalah petunjuk untuk diperiksa, bukan bukti untuk memotong gaji.", "Dicek dengan Kloply"), k.catatan)
        assertEquals(BarisKartu("1.", "Susu UHT full cream", "Lebih 10,5\u00A0liter"), kartu(VersiKartu.TIM).baris.first())
        assertNull(kartu(VersiKartu.PEMILIK, usaha = "  ").usaha)
        assertEquals("Naik Rp1.000 dari 3 laporan sebelumnya", kartu(VersiKartu.PEMILIK, biasa.copy(banyak = 3, sebelumnya = l.hilangRp - 1_000)).banding)
    }

    @Test fun pasHanyaBilaSemuanyaPas() {
        assertEquals("Semua bahan pas", kartu(VersiKartu.TIM, l = pas()).utama)
        assertEquals("Semua bahan pas.", kartu(VersiKartu.PEMILIK, l = pas()).pesan)
        assertEquals("Tidak ada bahan yang lebih dari resep", kartu(VersiKartu.TIM, l = pas(kurang = 1.0)).utama)
        val belum = biasa.copy(belumBisa = listOf(BelumBisa("Gula aren cair", Alasan.TANPA_RESEP, 2.0, "liter")))
        assertEquals("Tidak ada bahan yang lebih dari resep", kartu(VersiKartu.TIM, belum, pas()).utama)
    }

    @Test fun yangBelumLengkapDisebutDiKartunya() {
        val sementara = "Angka sementara: catatan penjualan atau resepnya belum lengkap."
        assertFalse(sementara in kartu(VersiKartu.PEMILIK).catatan)
        listOf(biasa.copy(hariKosong = listOf(minggu.dari)), biasa.copy(tanpaResep = listOf("Matcha")), biasa.copy(resepContoh = true)).forEach { s ->
            VersiKartu.entries.forEach { assertEquals(sementara, kartu(it, s).catatan.first()) }
        }
        assertTrue("(perkiraan)" in kartu(VersiKartu.PEMILIK, biasa.copy(dibagiRata = true)).catatan.first())
    }

    @Test fun gambarnyaSamaDiSemuaHp() {
        val s = biasa.copy(sebelumnya = Contoh.laporan.hilangRp + 2_000)
        assertEquals(1080 to 1350, simpan("kartu-pemilik", kartu(VersiKartu.PEMILIK, s)))
        assertEquals(1080 to 1350, simpan("kartu-tim", kartu(VersiKartu.TIM, s)))
        assertEquals(1080 to 1350, simpan("kartu-tim-pas", kartu(VersiKartu.TIM, s, pas())))
        assertEquals(1080 to 1350, simpan("kartu-pemilik-pas", kartu(VersiKartu.PEMILIK, s, pas())))
    }

    @Test @Config(qualifiers = "w320dp-h640dp-ldpi", fontScale = 2f)
    fun gambarnyaTidakIkutHurufHp() {
        assertEquals(1080 to 1350, simpan("kartu-hp-kecil", kartu(VersiKartu.PEMILIK, biasa.copy(sebelumnya = 1))))
    }

    @Test fun namaPanjangTidakTerpotong() {
        val panjang = Contoh.laporan.copy(
            bahan = Contoh.laporan.bahan.map { it.copy(nama = "${it.nama} kemasan besar dari pemasok langganan di pasar pagi") },
        )
        val s = biasa.copy(banyak = 4, sebelumnya = 1, resepContoh = true)
        val (lebar, tinggi) = simpan("kartu-panjang", kartu(VersiKartu.PEMILIK, s, panjang, "Kedai Kopi Teduh Sore Hari di Pinggir Danau Sunter Selatan"))
        assertEquals(1080, lebar)
        assertTrue(tinggi > 1350, "$tinggi")
        simpan("kartu-tim-panjang", kartu(VersiKartu.TIM, s, panjang, "Kedai Kopi Teduh Sore Hari di Pinggir Danau Sunter Selatan"))
    }
}
