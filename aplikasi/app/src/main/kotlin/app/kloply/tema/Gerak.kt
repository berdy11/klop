package app.kloply.tema

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.MotionDurationScale

/**
 * "Kurangi animasi" di Lainnya. Semua animasi Compose membaca skala ini, jadi yang bergerak langsung sampai di akhirnya,
 * sama seperti saat animasi dimatikan dari pengaturan HP.
 */
class SkalaGerak(private val kurangi: () -> Boolean, private val hp: () -> Float) : MotionDurationScale {
    override val scaleFactor: Float get() = if (kurangi()) 0f else hp()
}

/** 0 bila animasi dimatikan di pengaturan HP. */
fun skalaGerakHp(konteks: Context): Float =
    Settings.Global.getFloat(konteks.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)

/** False bila animasi dikurangi, dari HP maupun dari Lainnya. Untuk gerakan yang berjalan sendiri (butir 67). */
@Composable
fun bolehBergerak(): Boolean = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor != 0f
