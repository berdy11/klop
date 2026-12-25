package app.kloply

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import java.time.Duration
import java.time.Instant

/** Membuka tab Hitung dari pengingat. */
internal const val AKSI_HITUNG = "app.kloply.HITUNG"
private const val AKSI_BUNYI = "app.kloply.PENGINGAT"
private const val KANAL = "hitung"
private const val NOMOR = 1
private const val PALING_BANYAK = 2

/**
 * Pengingat hitung stok: sekali pada jamnya, dan sekali lagi esoknya bila belum dihitung. Paling banyak dua per minggu,
 * di bawah batas tiga (01_mekanisme.md §12; desain/04_perilaku_pengguna.md S35) [D].
 *
 * Jadwalnya dititipkan ke AlarmManager tanpa izin alarm tepat (kebijakan IZN-8), jadi bisa mundur beberapa menit.
 * Isinya tidak pernah menyebut uang atau selisih, karena terlihat di layar kunci.
 */
class Pengingat(private val konteks: Context, private val jam: () -> Instant = Instant::now) {
    private val simpanan = DrafHp(konteks, "pengingat")
    private val alarm = konteks.getSystemService(AlarmManager::class.java)
    private val notifikasi = konteks.getSystemService(NotificationManager::class.java)
    private val teks get() = teksBerbahasa(konteks)

    /** Mengikuti jadwal terbaru. [saat] null: pengingatnya dimatikan, atau jam hitungnya belum dipilih. */
    fun atur(saat: Instant?, bahan: Int) {
        val lama = simpanan.baca()["saat"]
        val baru = saat?.takeIf { bahan > 0 }?.toEpochMilli()?.toString()
        // Sudah dihitung, atau jadwalnya berubah: pengingat yang masih tampil tidak berlaku lagi.
        if (lama != null && lama != baru) notifikasi.cancel(NOMOR)
        val tampil = simpanan.baca().filterKeys { it == "tampil" }
        simpanan.tulis(if (baru == null) tampil else tampil + mapOf("saat" to baru, "bahan" to bahan.toString()))
        pasang()
    }

    /** Memasang lagi yang berikutnya; dipakai juga setelah HP dinyalakan ulang, karena jadwalnya hilang. */
    fun pasang() {
        val saat = simpanan.baca()["saat"]?.toLongOrNull()?.let(Instant::ofEpochMilli)
        val berikut = saat?.let { listOf(it, it + Duration.ofDays(1)) }?.firstOrNull { it > jam() }
        val titipan = PendingIntent.getBroadcast(konteks, 0, Intent(konteks, PenerimaPengingat::class.java).setAction(AKSI_BUNYI), PendingIntent.FLAG_IMMUTABLE)
        if (berikut == null) alarm.cancel(titipan) else alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, berikut.toEpochMilli(), titipan)
    }

    fun tampilkan() {
        val bahan = simpanan.baca()["bahan"]?.toIntOrNull() ?: return
        if (!boleh()) return
        // Penjaga terakhir: apa pun yang mengubah jadwalnya, tidak pernah lebih dari dua dalam tujuh hari.
        val seminggu = simpanan.baca()["tampil"].orEmpty().split(",").mapNotNull { it.toLongOrNull() }.filter { it > (jam() - Duration.ofDays(7)).toEpochMilli() }
        if (seminggu.size >= PALING_BANYAK) return
        simpanan.tulis(simpanan.baca() + ("tampil" to (seminggu + jam().toEpochMilli()).joinToString(",")))
        buatKanal()
        val buka = PendingIntent.getActivity(
            konteks, 0, Intent(konteks, MainActivity::class.java).setAction(AKSI_HITUNG).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_IMMUTABLE,
        )
        notifikasi.notify(
            NOMOR,
            Notification.Builder(konteks, KANAL).setSmallIcon(R.drawable.ic_notifikasi).setColor(konteks.getColor(R.color.jingga))
                .setContentTitle(teks.getString(R.string.ingat_judul)).setContentText(teks.teksBanyak(R.plurals.ingat_isi, bahan))
                .setCategory(Notification.CATEGORY_REMINDER).setContentIntent(buka).setAutoCancel(true).build(),
        )
    }

    /** Null: pengingat bisa tampil. Selain itu kalimat yang menjelaskan apa yang mematikannya. */
    fun tertahan(): Int? = when {
        !boleh() -> R.string.lain_ingat_tertahan
        notifikasi.getNotificationChannel(KANAL)?.importance == NotificationManager.IMPORTANCE_NONE -> R.string.lain_ingat_tertahan
        else -> null
    }

    private fun boleh() = notifikasi.areNotificationsEnabled() && !butuhIzin(konteks)

    /** Dibuat saat pertama dipakai, supaya namanya muncul di pengaturan HP hanya bila memang berguna. */
    fun buatKanal() = notifikasi.createNotificationChannel(
        NotificationChannel(KANAL, teks.getString(R.string.lain_ingat), NotificationManager.IMPORTANCE_DEFAULT),
    )

    companion object {
        /** Android 13 ke atas meminta izin sebelum menampilkan notifikasi. */
        fun butuhIzin(konteks: Context) = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            konteks.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    }
}

class PenerimaPengingat : BroadcastReceiver() {
    override fun onReceive(konteks: Context, maksud: Intent) {
        val pengingat = Pengingat(konteks.applicationContext)
        if (maksud.action == AKSI_BUNYI) pengingat.tampilkan()
        pengingat.pasang()
    }
}
