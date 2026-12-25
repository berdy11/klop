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
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import app.kloply.KabarLink
import app.kloply.Kanal
import app.kloply.Pengingat
import app.kloply.R
import app.kloply.Setelan
import app.kloply.butuhIzinNotifikasi
import app.kloply.tema.BarisSakelar

/**
 * Menyalakan atau mematikan satu jenis notifikasi. Izin notifikasi baru diminta di sini, saat pengguna sendiri yang
 * menyalakannya (kebijakan IZN-7). Bila izinnya sudah pernah ditolak, dibukakan pengaturan notifikasi HP.
 */
@Composable
internal fun pengaturNotifikasi(setelan: Setelan, kanal: Kanal, ubah: (Boolean) -> Unit): (Boolean) -> Unit {
    val konteks = LocalContext.current
    fun bukaPengaturan() = konteks.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, konteks.packageName))
    val minta = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { boleh ->
        setelan.pernahMintaNotifikasi = true
        // Ditolak: pilihannya tetap menyala, dan barisnya menyebut bahwa notifikasinya mati di HP.
        if (boleh) kanal.buat()
    }
    return { ya ->
        ubah(ya)
        if (ya) when {
            butuhIzinNotifikasi(konteks) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                if (setelan.pernahMintaNotifikasi) bukaPengaturan() else minta.launch(Manifest.permission.POST_NOTIFICATIONS)
            kanal.tertahan() != null -> bukaPengaturan()
            else -> kanal.buat()
        }
    }
}

@Composable
internal fun pengaturPengingat(setelan: Setelan): (Boolean) -> Unit {
    val konteks = LocalContext.current
    return pengaturNotifikasi(setelan, remember { Pengingat(konteks.applicationContext).kanal }) { setelan.ingatkan = it }
}

/** Yang tampil mati adalah yang benar-benar tidak akan berbunyi, juga bila yang mematikannya HP-nya. */
@Composable
private fun BarisNotifikasi(setelan: Setelan, kanal: Kanal, nyala: Boolean, nama: Int, aktif: Int, mati: Int, ubah: (Boolean) -> Unit) {
    val didepan = LocalWindowInfo.current.isWindowFocused
    val tertahan = if (nyala) remember(didepan) { kanal.tertahan() } else null
    BarisSakelar(
        stringResource(nama), stringResource(tertahan ?: if (nyala) aktif else mati), nyala && tertahan == null, pengaturNotifikasi(setelan, kanal, ubah),
    )
}

@Composable
internal fun BarisPengingat(setelan: Setelan) {
    val konteks = LocalContext.current
    BarisNotifikasi(
        setelan, remember { Pengingat(konteks.applicationContext).kanal }, setelan.ingatkan, R.string.lain_ingat, R.string.lain_ingat_aktif,
        R.string.lain_ingat_mati,
    ) { setelan.ingatkan = it }
}

@Composable
internal fun BarisKabari(setelan: Setelan) {
    val konteks = LocalContext.current
    BarisNotifikasi(
        setelan, remember { KabarLink(konteks.applicationContext, null).kanal }, setelan.kabari, R.string.lain_kabari, R.string.lain_kabari_aktif,
        R.string.lain_ingat_mati,
    ) { setelan.kabari = it }
}
