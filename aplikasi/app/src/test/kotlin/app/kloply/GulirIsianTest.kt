package app.kloply

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.kloply.tema.IsianTeks
import app.kloply.tema.IsianUang
import app.kloply.tema.TemaKloply
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertTrue

/** Isian terakhir di lembar yang isinya muat tanpa digulir: papan ketik menyempitkan tempatnya, dan isiannya harus ikut naik. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi")
class GulirIsianTest {
    @get:Rule val aturan = createComposeRule()

    @Test fun isianTerakhirTetapTerlihatSaatTempatnyaMenyempit() {
        var tinggi by mutableStateOf(400.dp)
        aturan.setContent {
            TemaKloply(gelap = false) {
                // Sama dengan isi Lembar di Komponen.kt.
                Column(Modifier.heightIn(max = tinggi).testTag("wadah").verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
                    Spacer(Modifier.height(280.dp))
                    IsianUang("Harga jual", "Boleh menyusul", "", {}, Modifier)
                }
            }
        }
        aturan.onNodeWithContentDescription("Harga jual").performClick()
        aturan.waitForIdle()
        for (t in listOf(360, 300, 240, 200)) {
            tinggi = t.dp
            aturan.waitForIdle()
        }
        val wadah = aturan.onNodeWithTag("wadah").getUnclippedBoundsInRoot()
        val isian = aturan.onNodeWithContentDescription("Harga jual").getUnclippedBoundsInRoot()
        assertTrue(isian.top >= wadah.top && isian.bottom <= wadah.bottom, "isian $isian, wadah $wadah")
    }

    /** Papan ketik ditutup, layarnya digulir sampai isian yang tadi separuh tertutup tepi atas, lalu disentuh dan diketik lagi. */
    @Test fun isianYangTerpotongTepiAtasTurunLagiBegituDiketik() {
        var teks by mutableStateOf("")
        val gulir = ScrollState(0)
        aturan.setContent {
            TemaKloply(gelap = false) {
                Column(Modifier.height(300.dp).testTag("wadah").verticalScroll(gulir)) {
                    Spacer(Modifier.height(200.dp))
                    IsianTeks("Terjual", "", teks, { teks = it }, KeyboardOptions(keyboardType = KeyboardType.Number), Modifier)
                    Spacer(Modifier.height(600.dp))
                }
            }
        }
        val isian = aturan.onNodeWithContentDescription("Terjual").performClick()
        aturan.waitForIdle()
        val lebih = with(aturan.density) { (isian.getUnclippedBoundsInRoot().top + 30.dp).toPx() }
        aturan.runOnIdle { gulir.dispatchRawDelta(lebih) }
        assertTrue(isian.getUnclippedBoundsInRoot().top < 0.dp)
        isian.performTextInput("4")
        aturan.waitForIdle()
        val letak = isian.getUnclippedBoundsInRoot()
        assertTrue(letak.top >= 0.dp, "isian $letak")
    }
}
