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

/** Getar sentuhan di pengaturan HP. */
@Suppress("DEPRECATION") // Pembacaannya masih mengikuti pengaturan sentuhan di Android baru.
internal fun getarSentuhanHp(konteks: Context): Boolean =
    Settings.System.getInt(konteks.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) != 0

/** Android menahan getar selama HP hemat baterai, apa pun pilihannya. */
internal fun hematBaterai(konteks: Context): Boolean = konteks.getSystemService(PowerManager::class.java).isPowerSaveMode
