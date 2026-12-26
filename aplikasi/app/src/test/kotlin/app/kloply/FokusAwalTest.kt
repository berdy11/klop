package app.kloply

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Modifier
import app.kloply.tema.IsianTeks
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Android 8 memberi fokus ke isian pertama begitu layarnya terbuka, lalu papan ketiknya naik sendiri dan menutupi isi di bawahnya.
 * Terlihat di emulator Android 8, 27 Des 2026.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 27], qualifiers = "w360dp-h800dp-xhdpi")
class FokusAwalTest {
    @Test fun isianTidakTerpilihSendiriSaatLayarDibuka() {
        val pengendali = Robolectric.buildActivity(ComponentActivity::class.java).create()
        val layar = pengendali.get()
        layar.tampilkan(Setelan(DrafHp(layar.applicationContext, "setelan"))) { IsianTeks("Nama usaha", "", "Kedai Teduh", {}, KeyboardOptions.Default, Modifier) }
        pengendali.start().postCreate(null).resume().visible().windowFocusChanged(true)
        shadowOf(Looper.getMainLooper()).idle()
        // Yang dilakukan ViewRootImpl Android 8 saat layar pertama kali digambar; Robolectric tidak menirunya.
        // Activity.currentFocus selalu null di Robolectric, jadi fokusnya dibaca dari susunan layarnya.
        val akar = layar.window.decorView
        akar.restoreDefaultFocus()
        assertEquals(android.R.id.content, akar.findFocus()?.id, "yang mendapat fokus: ${akar.findFocus()?.javaClass?.simpleName}")
    }
}
