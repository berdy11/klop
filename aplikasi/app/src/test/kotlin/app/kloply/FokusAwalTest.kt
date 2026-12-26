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
        val akar = layar.window.decorView
        val dapat = akar.restoreDefaultFocus()
        fun isi(v: android.view.View, dalam: Int): String = "\n" + " ".repeat(dalam) + v.javaClass.simpleName + " id=${v.id} fokus=${v.isFocused} bisa=${v.isFocusable}/${v.isFocusableInTouchMode} tampak=${v.visibility} ${v.width}x${v.height}" +
            ((v as? android.view.ViewGroup)?.let { g -> (0 until g.childCount).joinToString("") { isi(g.getChildAt(it), dalam + 1) } } ?: "")
        assertEquals(android.R.id.content, layar.currentFocus?.id, "dapat=$dapat terpasang=${akar.isAttachedToWindow}${isi(akar, 0)}")
    }
}
