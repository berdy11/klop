package app.kloply.tema

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Build
import android.os.PowerManager
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import app.kloply.PilihanGetar
import app.kloply.R

/**
 * Rasa getar satu aksi (desain/03_gerak_aksi_dan_suara.md §10). [efek] dibuat pabrik HP untuk motornya sendiri; [jeda] dan [kuat]
 * dipakai di HP yang tidak mengenalnya, cukup panjang untuk motor sederhana. Angkanya [D], perlu dirasakan di HP.
 */
@SuppressLint("InlinedApi")
internal enum class Rasa(val efek: Int, val jeda: LongArray, val kuat: IntArray) {
    TIK(VibrationEffect.EFFECT_TICK, longArrayOf(0, 25), intArrayOf(0, 110)),
    KLIK(VibrationEffect.EFFECT_CLICK, longArrayOf(0, 40), intArrayOf(0, 190)),
    TOLAK(VibrationEffect.EFFECT_DOUBLE_CLICK, longArrayOf(0, 40, 80, 40), intArrayOf(0, 220, 0, 220)),
}

/** Null berarti diserahkan ke getar bawaan sistem, misalnya saat memilih teks. */
internal fun rasa(jenis: HapticFeedbackType): Rasa? = when (jenis) {
    HapticFeedbackType.Confirm, HapticFeedbackType.ToggleOn, HapticFeedbackType.LongPress -> Rasa.KLIK
    HapticFeedbackType.SegmentTick, HapticFeedbackType.ToggleOff -> Rasa.TIK
    HapticFeedbackType.Reject -> Rasa.TOLAK
    else -> null
}

/** Mengikuti getar sentuhan HP sampai pengguna menyalakan atau mematikannya sendiri di Lainnya. */
internal class GetarHp(
    private val asli: HapticFeedback,
    private val pilihan: () -> PilihanGetar,
    private val sentuhanHp: () -> Boolean,
    private val mainkan: (rasa: Rasa, paksa: Boolean) -> Unit,
) : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
        val p = pilihan()
        if (p == PilihanGetar.MATI || p == PilihanGetar.IKUT_HP && !sentuhanHp()) return
        val r = rasa(hapticFeedbackType)
        if (r == null) asli.performHapticFeedback(hapticFeedbackType) else mainkan(r, p == PilihanGetar.NYALA)
    }
}

internal class MotorGetar(konteks: Context) {
    private val motor: Vibrator? = konteks.getSystemService(Vibrator::class.java)?.takeIf { it.hasVibrator() }

    /** [paksa]: dinyalakan pengguna sendiri, jadi tidak digolongkan getar sentuhan yang mungkin mati di pengaturan HP. */
    @Suppress("DEPRECATION") // Cara lama masih satu-satunya sebelum Android 13.
    fun mainkan(r: Rasa, paksa: Boolean) {
        val m = motor ?: return
        val bawaan = Build.VERSION.SDK_INT >= 30 && m.areEffectsSupported(r.efek)[0] == Vibrator.VIBRATION_EFFECT_SUPPORT_YES
        val efek = if (bawaan) VibrationEffect.createPredefined(r.efek) else VibrationEffect.createWaveform(r.jeda, r.kuat, -1)
        if (Build.VERSION.SDK_INT >= 33) {
            m.vibrate(efek, VibrationAttributes.createForUsage(if (paksa) VibrationAttributes.USAGE_MEDIA else VibrationAttributes.USAGE_TOUCH))
        } else {
            val guna = if (paksa) AudioAttributes.USAGE_GAME else AudioAttributes.USAGE_ASSISTANCE_SONIFICATION
            m.vibrate(efek, AudioAttributes.Builder().setUsage(guna).build())
        }
    }
}

fun adaMotorGetar(konteks: Context): Boolean = konteks.getSystemService(Vibrator::class.java)?.hasVibrator() == true

/** Kenapa bunyinya tidak terdengar walau sakelarnya menyala; null bila HP-nya siap. */
internal fun bunyiTertahan(konteks: Context): Int? {
    val suara = konteks.getSystemService(AudioManager::class.java)
    return when {
        suara.ringerMode == AudioManager.RINGER_MODE_VIBRATE -> R.string.lain_suara_getar_saja
        suara.ringerMode == AudioManager.RINGER_MODE_SILENT -> R.string.lain_suara_senyap
        suara.getStreamVolume(AudioManager.STREAM_MUSIC) == 0 -> R.string.lain_suara_nol
        musikBerjalan(suara) -> R.string.lain_suara_musik
        else -> null
    }
}

/** Getar sentuhan di pengaturan HP. */
@Suppress("DEPRECATION") // Pembacaannya masih mengikuti pengaturan sentuhan di Android baru.
internal fun getarSentuhanHp(konteks: Context): Boolean =
    Settings.System.getInt(konteks.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) != 0

/** Android menahan getar selama HP hemat baterai, apa pun pilihannya. */
internal fun hematBaterai(konteks: Context): Boolean = konteks.getSystemService(PowerManager::class.java).isPowerSaveMode
