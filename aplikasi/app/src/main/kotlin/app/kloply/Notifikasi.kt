package app.kloply

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.StringRes

/** Android 13 ke atas meminta izin sebelum menampilkan notifikasi. */
internal fun butuhIzinNotifikasi(konteks: Context) = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
    konteks.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED

/**
 * Satu jenis notifikasi, yang bisa dimatikan sendiri di pengaturan HP. Isinya tidak pernah menyebut uang, selisih, atau nama
 * orang, karena terlihat di layar kunci.
 */
class Kanal(private val konteks: Context, private val id: String, private val nomor: Int, @param:StringRes private val nama: Int) {
    private val pengelola = konteks.getSystemService(NotificationManager::class.java)

    /** Dibuat saat pertama dipakai, supaya namanya muncul di pengaturan HP hanya bila memang berguna. */
    fun buat() = pengelola.createNotificationChannel(NotificationChannel(id, teksBerbahasa(konteks).getString(nama), NotificationManager.IMPORTANCE_DEFAULT))

    val boleh: Boolean get() = pengelola.areNotificationsEnabled() && !butuhIzinNotifikasi(konteks)

    /** Null: notifikasinya bisa tampil. Selain itu kalimat yang menjelaskan apa yang mematikannya. */
    fun tertahan(): Int? =
        R.string.lain_ingat_tertahan.takeIf { !boleh || pengelola.getNotificationChannel(id)?.importance == NotificationManager.IMPORTANCE_NONE }

    fun tampilkan(judul: String, isi: String, jenis: String, aksi: String) {
        buat()
        val buka = PendingIntent.getActivity(
            konteks, 0, Intent(konteks, MainActivity::class.java).setAction(aksi).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_IMMUTABLE,
        )
        pengelola.notify(
            nomor,
            Notification.Builder(konteks, id).setSmallIcon(R.drawable.ic_notifikasi).setColor(konteks.getColor(R.color.jingga))
                .setContentTitle(judul).setContentText(isi).setCategory(jenis).setContentIntent(buka).setAutoCancel(true)
                // Diperbarui tanpa berbunyi lagi selama yang lama masih tampil.
                .setOnlyAlertOnce(true).build(),
        )
    }

    fun tutup() = pengelola.cancel(nomor)
}
