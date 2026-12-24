package app.kloply.tema

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.PowerManager
import android.os.Vibrator
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import app.kloply.R

/**
 * Getar bawaan sistem, tanpa izin VIBRATE. Konstanta baru diganti yang lama di Android yang belum mengenalnya, supaya aksinya
 * tetap terasa. Pasangannya mengikuti kekuatan yang sama di kode Android (desain/03_gerak_aksi_dan_suara.md §10).
 */
internal class GetarHp(private val layar: View, private val asli: HapticFeedback) : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
        val k = konstantaGetar(hapticFeedbackType, Build.VERSION.SDK_INT)
        if (k == null) asli.performHapticFeedback(hapticFeedbackType) else layar.performHapticFeedback(k)
    }
}

/** Null bila bawaan Compose sudah ada di semua versi yang didukung. */
@SuppressLint("InlinedApi")
internal fun konstantaGetar(jenis: HapticFeedbackType, versi: Int): Int? = when (jenis) {
    HapticFeedbackType.Confirm -> if (versi >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.VIRTUAL_KEY
    HapticFeedbackType.Reject -> if (versi >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
    HapticFeedbackType.SegmentTick -> if (versi >= 34) HapticFeedbackConstants.SEGMENT_TICK else HapticFeedbackConstants.CONTEXT_CLICK
    HapticFeedbackType.ToggleOn -> if (versi >= 34) HapticFeedbackConstants.TOGGLE_ON else HapticFeedbackConstants.VIRTUAL_KEY
    HapticFeedbackType.ToggleOff -> if (versi >= 34) HapticFeedbackConstants.TOGGLE_OFF else HapticFeedbackConstants.CONTEXT_CLICK
    else -> null
}

fun adaMotorGetar(konteks: Context): Boolean = konteks.getSystemService(Vibrator::class.java)?.hasVibrator() == true

/** Kenapa bunyinya tidak terdengar walau sakelarnya menyala; null bila HP-nya siap. */
internal fun bunyiTertahan(konteks: Context): Int? {
    val suara = konteks.getSystemService(AudioManager::class.java)
    return when {
        suara.ringerMode == AudioManager.RINGER_MODE_VIBRATE -> R.string.lain_suara_getar_saja
        suara.ringerMode == AudioManager.RINGER_MODE_SILENT -> R.string.lain_suara_senyap
        suara.getStreamVolume(AudioManager.STREAM_SYSTEM) == 0 -> R.string.lain_suara_nol
        else -> null
    }
}

/** Kenapa getarnya tidak terasa walau sakelarnya menyala; null bila HP-nya siap. */
@Suppress("DEPRECATION") // Pembacaannya masih mengikuti pengaturan sentuhan di Android baru.
internal fun getarTertahan(konteks: Context): Int? = when {
    Settings.System.getInt(konteks.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 0 -> R.string.lain_getar_hp
    konteks.getSystemService(PowerManager::class.java).isPowerSaveMode -> R.string.lain_getar_hemat
    else -> null
}
