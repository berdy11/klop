package app.kloply

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import app.kloply.tema.BatasUlang
import app.kloply.tema.BentukRupiah
import app.kloply.tema.Bunyi
import app.kloply.tema.IsianKode
import app.kloply.tema.IsianTeks
import app.kloply.tema.IsianUang
import app.kloply.tema.TemaKloply
import app.kloply.tema.TombolUtama
import app.kloply.tema.angkaUang
import app.kloply.tema.GetarHp
import app.kloply.tema.Rasa
import app.kloply.tema.kerasDiHp
import app.kloply.tema.rasa
import app.kloply.tema.wav
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Isian harga dan bunyi: yang tertulis, yang tersimpan, dan yang terdengar. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class UmpanTest {
    @get:Rule val aturan = createComposeRule()

    private val terdengar = mutableListOf<Pair<Bunyi, Int>>()
    private var tulisan by mutableStateOf("")

    private fun bukaIsian(awal: String = "") {
        tulisan = awal
        aturan.setContent { TemaKloply(false) { IsianUang("Harga", "Contoh: Rp20.000", tulisan, { tulisan = it }, Modifier) } }
    }

    private val isian get() = aturan.onNodeWithContentDescription("Harga")

    @Test fun mengetikHargaLangsungBertitikDanBerRp() {
        bukaIsian()
        "3000".forEach { isian.performTextInput(it.toString()) }
        isian.assertTextEquals("Rp3.000")
        assertEquals("3000", tulisan)
        isian.performTextInput("0")
        isian.assertTextEquals("Rp30.000")
        isian.performTextReplacement("")
        assertEquals("", tulisan)
    }

    /** Butir 72: isi lama terpilih saat disentuh, jadi angka baru menggantikannya, bukan menyambungnya. */
    @Test fun hargaBaruMenggantikanHargaLama() {
        bukaIsian("60000")
        isian.performClick()
        "85000".forEach { isian.performTextInput(it.toString()) }
        isian.assertTextEquals("Rp85.000")
        assertEquals("85000", tulisan)
        // Kursor dipindah untuk membetulkan satu angka: yang sudah ditulis tidak ikut terhapus.
        isian.performTextInputSelection(TextRange(5))
        isian.performTextInput("0")
        isian.assertTextEquals("Rp850.000")
    }

    @Test fun jumlahLamaTergantiTetapiTulisanTidak() {
        var jumlah by mutableStateOf("12")
        var nama by mutableStateOf("Kedai")
        aturan.setContent {
            TemaKloply(false) {
                Column {
                    IsianTeks("Porsi", "", jumlah, { jumlah = it }, KeyboardOptions(keyboardType = KeyboardType.Decimal), Modifier)
                    IsianTeks("Nama", "", nama, { nama = it }, KeyboardOptions.Default, Modifier)
                }
            }
        }
        aturan.onNodeWithContentDescription("Porsi").performClick()
        "7,5".forEach { aturan.onNodeWithContentDescription("Porsi").performTextInput(it.toString()) }
        aturan.onNodeWithContentDescription("Nama").performClick()
        aturan.onNodeWithContentDescription("Nama").performTextInput("X")
        aturan.runOnIdle {
            assertEquals("7,5", jumlah)
            assertEquals("Kedai", nama.replace("X", ""))
            assertEquals(6, nama.length)
        }
    }

    @Test fun hargaLamaDanTempelanIkutDibaca() {
        bukaIsian("Rp25.000")
        isian.assertTextEquals("Rp25.000")
        isian.performTextReplacement("38rb")
        isian.assertTextEquals("Rp38.000")
        assertEquals("38000", tulisan)
        isian.performTextReplacement("Rp 1.250.000,-")
        assertEquals("1250000", tulisan)
    }

    /** Menyisipkan angka di tengah tidak melempar kursornya ke ujung. */
    @Test fun kursorTetapDiTempatnya() {
        bukaIsian("12000")
        isian.performTextInputSelection(TextRange(1))
        isian.performTextInput("5")
        isian.performTextInput("7")
        isian.assertTextEquals("Rp1.572.000")
    }

    @Test fun angkaUangMembuangYangBukanAngka() {
        assertEquals("", angkaUang(""))
        assertEquals("", angkaUang("banyak"))
        assertEquals("0", angkaUang("000"))
        assertEquals("5", angkaUang("05"))
        assertEquals("3000", angkaUang("3000,"))
        assertEquals("99999999999", angkaUang("999999999999999"))
    }

    @Test fun letakKursorCocokDenganAngkanya() {
        listOf("0", "7", "300", "3000", "12345", "1250000", "99999999999").forEach { angka ->
            val t = BentukRupiah.filter(AnnotatedString(angka))
            for (i in 0..angka.length) assertEquals(i, t.offsetMapping.transformedToOriginal(t.offsetMapping.originalToTransformed(i)), "$angka di $i")
            for (i in 0..t.text.length) assertTrue(t.offsetMapping.transformedToOriginal(i) in 0..angka.length)
        }
        assertEquals("", BentukRupiah.filter(AnnotatedString("")).text.text)
    }

    @Test fun setiapKotakKodeBernadaLebihTinggi() {
        var kode by mutableStateOf("")
        aturan.setContent {
            TemaKloply(false, bunyi = { b, n -> terdengar += b to n }) { IsianKode(kode, { kode = it.take(6) }, "Kode", {}) }
        }
        "482913".forEach { aturan.onNodeWithContentDescription("Kode").performTextInput(it.toString()); aturan.waitForIdle() }
        assertEquals(listOf(0, 2, 4, 7, 9, 12), terdengar.map { it.second })
        assertTrue(terdengar.all { it.first == Bunyi.ANGKA })
        terdengar.clear()
        aturan.onNodeWithContentDescription("Kode").performTextReplacement("48291")
        aturan.waitForIdle()
        assertEquals(listOf(Bunyi.ANGKA_HAPUS), terdengar.map { it.first })
        // Ditempel sekaligus: satu bunyi, bukan enam.
        aturan.runOnIdle { kode = "" }
        aturan.waitForIdle()
        terdengar.clear()
        aturan.onNodeWithContentDescription("Kode").performTextReplacement("135790")
        aturan.waitForIdle()
        assertEquals(listOf(Bunyi.ANGKA to 12), terdengar)
    }

    @Test fun tombolYangBelumSiapBerbunyiLain() {
        var ditekan = 0
        aturan.setContent {
            TemaKloply(false, bunyi = { b, n -> terdengar += b to n }) {
                Column {
                    TombolUtama("Siap") { ditekan++ }
                    TombolUtama("Belum", siap = false) { ditekan++ }
                }
            }
        }
        aturan.onNodeWithText("Siap").performClick()
        assertTrue(terdengar.isEmpty())
        aturan.onNodeWithText("Belum").performClick()
        assertEquals(listOf(Bunyi.SALAH to 0), terdengar)
        assertEquals(2, ditekan)
    }

    @Test fun setiapBunyiPendekDanTidakPecah() {
        Bunyi.entries.forEach { b ->
            val isi = b.rakit()
            val detik = isi.size / Bunyi.LAJU.toDouble()
            assertTrue(detik < 0.45, "$b $detik detik")
            val puncak = isi.maxOf { abs(it.toInt()) }
            assertTrue(puncak in 1_000..32_000, "$b puncak $puncak")
            // Mulai dan berakhir dari diam, supaya tidak ada bunyi "tek".
            assertTrue(abs(isi.first().toInt()) < 400 && abs(isi.last().toInt()) < 100, "$b tepi ${isi.first()} ${isi.last()}")
            val w = wav(isi)
            assertEquals(44 + isi.size * 2, w.size)
            assertEquals("RIFF", w.decodeToString(0, 4))
        }
    }

    /** Laporan pemilik, 26 Des 2026: volume HP sudah penuh, bunyinya tetap harus didekatkan ke telinga. */
    @Test fun semuaBunyiSamaJelasDiPengerasSuaraHp() {
        Bunyi.entries.forEach { b ->
            val keras = kerasDiHp(b.rakit().map { it / 32767.0 }.toDoubleArray(), Bunyi.LAJU)
            assertTrue(abs(keras - b.sasaran) < .5, "$b $keras dBFS, sasarannya ${b.sasaran}")
        }
    }

    /** Laporan pemilik, 26 Des 2026: bunyinya tidak boleh ikut hilang saat getarnya dimatikan. */
    @Test fun bunyiTetapAdaSaatGetarDimatikan() {
        aturan.setContent {
            TemaKloply(false, getar = { PilihanGetar.MATI }, bunyi = { b, n -> terdengar += b to n }) { TombolUtama("Belum", siap = false) {} }
        }
        aturan.onNodeWithText("Belum").performClick()
        assertEquals(listOf(Bunyi.SALAH to 0), terdengar)
    }

    /** Laporan pemilik, 25 Des 2026: getarnya tidak terasa di HP yang getar sentuhannya mati, walau sakelarnya dinyalakan. */
    @Test fun sakelarGetarMengalahkanPengaturanHp() {
        var pilihan = PilihanGetar.IKUT_HP
        var hp = true
        val terasa = mutableListOf<Pair<Rasa, Boolean>>()
        val diam = object : HapticFeedback { override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit }
        val getar = GetarHp(diam, { pilihan }, { hp }) { r, paksa -> terasa += r to paksa }
        fun coba() = terasa.apply { clear(); getar.performHapticFeedback(HapticFeedbackType.Confirm) }.toList()

        assertEquals(listOf(Rasa.KLIK to false), coba())
        hp = false
        assertTrue(coba().isEmpty())
        pilihan = PilihanGetar.NYALA
        assertEquals(listOf(Rasa.KLIK to true), coba())
        hp = true
        pilihan = PilihanGetar.MATI
        assertTrue(coba().isEmpty())
    }

    @Test fun pilihanGetarTersimpan() {
        val simpanan = object : SimpananDraf {
            var isi = mapOf<String, String>()
            override fun baca() = isi
            override fun tulis(isi: Map<String, String>) { this.isi = isi }
        }
        assertEquals(PilihanGetar.IKUT_HP, Setelan(simpanan).getar)
        listOf(PilihanGetar.NYALA, PilihanGetar.MATI, PilihanGetar.NYALA, PilihanGetar.IKUT_HP).forEach {
            Setelan(simpanan).getar = it
            assertEquals(it, Setelan(simpanan).getar)
        }
    }

    /** Aksi yang berhasil selalu terasa, dan setiap getar punya pola sendiri untuk HP yang tidak mengenal efek bawaan. */
    @Test fun setiapAksiPunyaGetar() {
        listOf(Bunyi.SIMPAN, Bunyi.TAMBAH, Bunyi.HAPUS, Bunyi.KIRIM, Bunyi.SETUJUI).forEach { assertEquals(HapticFeedbackType.Confirm, it.getar) }
        Bunyi.entries.mapNotNull { it.getar }.forEach { assertTrue(rasa(it) != null, "$it") }
        Rasa.entries.forEach { r ->
            assertEquals(r.jeda.size, r.kuat.size)
            assertTrue(r.jeda.sum() <= 200, "$r terlalu panjang")
        }
    }

    @Test fun bunyiYangSamaTidakBerulangTerus() {
        val batas = BatasUlang()
        assertTrue(batas.boleh(Bunyi.HAPUS, 1_000))
        assertTrue(batas.boleh(Bunyi.HAPUS, 2_000))
        assertFalse(batas.boleh(Bunyi.HAPUS, 3_000))
        assertTrue(batas.boleh(Bunyi.SIMPAN, 3_100))
        assertTrue(batas.boleh(Bunyi.HAPUS, 3_200))
        // Roda jam boleh terus berbunyi, asal tidak bertumpuk.
        assertTrue(batas.boleh(Bunyi.RODA, 4_000))
        assertFalse(batas.boleh(Bunyi.RODA, 4_010))
        assertTrue(batas.boleh(Bunyi.RODA, 4_040))
        assertTrue(batas.boleh(Bunyi.RODA, 4_080))
    }
}
