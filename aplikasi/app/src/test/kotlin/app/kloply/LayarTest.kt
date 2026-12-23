package app.kloply

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import app.kloply.layar.LayarPerkenalan
import app.kloply.tema.TemaKloply
import app.kloply.mesin.Status
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class LayarTest {
    @get:Rule val aturan = createComposeRule()

    private fun potret(nama: String, gelap: Boolean = false, isi: @androidx.compose.runtime.Composable () -> Unit) {
        aturan.setContent { TemaKloply(gelap, isi) }
        aturan.onRoot().captureRoboImage("build/tangkapan/$nama.png")
    }

    @Test fun mulaiMembukaBeranda() {
        aturan.setContent { TemaKloply(false) { AplikasiKloply() } }
        aturan.onNodeWithText("Mulai").performClick()
        aturan.onNodeWithText("Laporan 12–18 Des").assertIsDisplayed()
        aturan.onNodeWithContentDescription("Hitung").performClick()
        aturan.onNodeWithContentDescription("Hitung").assertIsSelected()
    }

    @Test fun contohDihitungOlehMesin() {
        val susu = Contoh.laporan.terbesar.first()
        assertEquals("Susu UHT full cream", susu.nama)
        assertEquals(194_250, susu.hasil.hilangRp)
        assertEquals(Status.BESAR, susu.status)
        assertEquals(Contoh.laporan.hilangRp, Contoh.laporan.bahan.sumOf { it.hasil.hilangRp ?: 0 })
    }

    @Test fun potretPerkenalan() = potret("perkenalan") { LayarPerkenalan {} }

    @Test fun potretBeranda() = potret("beranda") { KerangkaTab(Tab.BERANDA) {} }

    @Test fun potretBerandaGelap() = potret("beranda-gelap", gelap = true) { KerangkaTab(Tab.BERANDA) {} }

    @Test @Config(qualifiers = "w360dp-h1400dp-xhdpi")
    fun potretBerandaPanjang() = potret("beranda-panjang") { KerangkaTab(Tab.BERANDA) {} }

    @Test @Config(qualifiers = "w320dp-h1500dp-xhdpi", fontScale = 1.3f)
    fun potretBerandaHurufBesar() = potret("beranda-320-huruf-130") { KerangkaTab(Tab.BERANDA) {} }
}
