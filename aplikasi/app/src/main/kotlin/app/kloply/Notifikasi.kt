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

/** Id cabang yang harus dibuka, di dalam maksud dari notifikasi. */
internal const val TUJUAN_CABANG = "cabang"

/**
 * Satu jenis notifikasi, yang bisa dimatikan sendiri di pengaturan HP. Isinya tidak pernah menyebut uang, selisih, atau nama
 * orang, karena terlihat di layar kunci.
 */
class Kanal(private val konteks: Context, private val id: String, private val nomor: Int, @param:StringRes private val nama: Int) {
    private val pengelola = konteks.getSystemService(NotificationManager::class.java)

    /** Dibuat saat pertama dipakai, supaya namanya muncul di pengaturan HP hanya bila memang berguna. */
    fun buat() = pengelola.createNotificationChannel(NotificationChannel(id, teksBerbahasa(konteks).getString(nama), NotificationManager.IMPORTANCE_DEFAULT))

    /** Nama yang sudah tampil di pengaturan HP ditulis ulang setelah bahasanya diganti. */
    fun segarkan() { if (pengelola.getNotificationChannel(id) != null) buat() }

    val boleh: Boolean get() = pengelola.areNotificationsEnabled() && !butuhIzinNotifikasi(konteks)

    /** Null: notifikasinya bisa tampil. Selain itu kalimat yang menjelaskan apa yang mematikannya. */
    fun tertahan(): Int? =
        R.string.lain_ingat_tertahan.takeIf { !boleh || pengelola.getNotificationChannel(id)?.importance == NotificationManager.IMPORTANCE_NONE }

    /** [cabang]: cabang yang dibuka saat notifikasinya diketuk. Setiap cabang punya notifikasinya sendiri bila [terpisah]. */
    fun tampilkan(judul: String, isi: String, jenis: String, aksi: String, cabang: String? = null, terpisah: Boolean = false) {
        buat()
        val maksud = Intent(konteks, MainActivity::class.java).setAction(aksi).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (cabang != null) maksud.putExtra(TUJUAN_CABANG, cabang)
        // Isi tambahan tidak membedakan titipan, jadi nomornya yang dibedakan, dan yang lama diperbarui.
        val buka = PendingIntent.getActivity(konteks, cabang?.hashCode() ?: 0, maksud, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        pengelola.notify(
            cabang.takeIf { terpisah }, nomor,
            Notification.Builder(konteks, id).setSmallIcon(R.drawable.ic_notifikasi).setColor(konteks.getColor(R.color.jingga))
                .setContentTitle(judul).setContentText(isi).setCategory(jenis).setContentIntent(buka).setAutoCancel(true)
                // Diperbarui tanpa berbunyi lagi selama yang lama masih tampil.
                .setOnlyAlertOnce(true).build(),
        )
    }

    fun tutup(cabang: String? = null) = pengelola.cancel(cabang, nomor)
}
