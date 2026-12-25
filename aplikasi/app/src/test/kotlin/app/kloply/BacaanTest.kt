package app.kloply

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Pemeriksa di Bacaan.kt sendiri: yang tidak terlihat TalkBack harus ditolaknya. */
@RunWith(RobolectricTestRunner::class)
class BacaanTest {
    @get:Rule val aturan = createComposeRule()

    private fun tombol(alpha: Float) = aturan.setContent {
        Box(Modifier.size(48.dp).alpha(alpha).clickable {}.semantics { contentDescription = "Jumlah" })
    }

    @Test fun tembusPandangDitolak() {
        tombol(0f)
        assertTrue("tembus pandang" in assertFailsWith<AssertionError> { aturan.terbaca("uji") }.message!!)
    }

    @Test fun yangTerlihatLolos() {
        tombol(1f)
        aturan.terbaca("uji")
    }
}
