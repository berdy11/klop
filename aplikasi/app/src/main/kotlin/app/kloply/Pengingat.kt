package app.kloply

import android.app.AlarmManager
import android.app.Notification
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.Duration
import java.time.Instant

/** Membuka tab Hitung dari pengingat. */
internal const val AKSI_HITUNG = "app.kloply.HITUNG"
private const val AKSI_BUNYI = "app.kloply.PENGINGAT"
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
    private val teks get() = teksBerbahasa(konteks)
    val kanal = Kanal(konteks, "hitung", 1, R.string.lain_ingat)

    /** Mengikuti jadwal terbaru. [saat] null: pengingatnya dimatikan, atau jam hitungnya belum dipilih. */
    fun atur(saat: Instant?, bahan: Int) {
        val lama = simpanan.baca()["saat"]
        val baru = saat?.takeIf { bahan > 0 }?.toEpochMilli()?.toString()
        // Sudah dihitung, atau jadwalnya berubah: pengingat yang masih tampil tidak berlaku lagi.
        if (lama != null && lama != baru) kanal.tutup()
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
        if (!kanal.boleh) return
        // Penjaga terakhir: apa pun yang mengubah jadwalnya, tidak pernah lebih dari dua dalam tujuh hari.
        val seminggu = simpanan.baca()["tampil"].orEmpty().split(",").mapNotNull { it.toLongOrNull() }.filter { it > (jam() - Duration.ofDays(7)).toEpochMilli() }
        if (seminggu.size >= PALING_BANYAK) return
        simpanan.tulis(simpanan.baca() + ("tampil" to (seminggu + jam().toEpochMilli()).joinToString(",")))
        kanal.tampilkan(
            teks.getString(R.string.ingat_judul), teks.teksBanyak(R.plurals.ingat_isi, bahan), Notification.CATEGORY_REMINDER, AKSI_HITUNG,
        )
    }
}

class PenerimaPengingat : BroadcastReceiver() {
    override fun onReceive(konteks: Context, maksud: Intent) {
        val pengingat = Pengingat(konteks.applicationContext)
        if (maksud.action == AKSI_BUNYI) pengingat.tampilkan()
        pengingat.pasang()
    }
}
