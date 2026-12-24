package app.kloply.layar

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import app.kloply.Pengingat
import app.kloply.Setelan

/**
 * Menyalakan atau mematikan pengingat hitung stok. Izin notifikasi baru diminta di sini, saat pengguna sendiri yang
 * menyalakannya (kebijakan IZN-7). Bila izinnya sudah pernah ditolak, dibukakan pengaturan notifikasi HP.
 */
@Composable
internal fun pengaturPengingat(setelan: Setelan): (Boolean) -> Unit {
    val konteks = LocalContext.current
    val pengingat = remember { Pengingat(konteks.applicationContext) }
    fun bukaPengaturan() = konteks.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, konteks.packageName))
    val minta = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { boleh ->
        setelan.pernahMintaNotifikasi = true
        // Ditolak: pilihannya tetap menyala, dan barisnya menyebut bahwa notifikasinya mati di HP.
        if (boleh) pengingat.buatKanal()
    }
    return { ya ->
        setelan.ingatkan = ya
        if (ya) when {
            Pengingat.butuhIzin(konteks) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                if (setelan.pernahMintaNotifikasi) bukaPengaturan() else minta.launch(Manifest.permission.POST_NOTIFICATIONS)
            pengingat.tertahan() != null -> bukaPengaturan()
            else -> pengingat.buatKanal()
        }
    }
}
