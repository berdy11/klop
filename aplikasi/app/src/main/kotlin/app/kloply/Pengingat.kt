package app.kloply

import android.app.AlarmManager
import android.app.Notification
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.kloply.layar.sebutNama
import java.time.Duration
import java.time.Instant

/** Membuka tab Hitung dari pengingat. */
internal const val AKSI_HITUNG = "app.kloply.HITUNG"
private const val AKSI_BUNYI = "app.kloply.PENGINGAT"
private const val PALING_BANYAK = 2
private const val PEMISAH = "\n"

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
    fun atur(saat: Instant?, bahan: Int, cabang: List<Cabang> = emptyList()) {
        val lama = simpanan.baca()["saat"]
        val baru = saat?.takeIf { bahan > 0 }?.toEpochMilli()?.toString()
        // Sudah dihitung, atau jadwalnya berubah: pengingat yang masih tampil tidak berlaku lagi.
        if (lama != null && (lama != baru || simpanan.baca()["nama_cabang"] != tempat(cabang)["nama_cabang"])) kanal.tutup()
        val tampil = simpanan.baca().filterKeys { it == "tampil" }
        simpanan.tulis(if (baru == null) tampil else tampil + mapOf("saat" to baru, "bahan" to bahan.toString()) + tempat(cabang))
        pasang()
    }

    /** Lebih dari satu cabang di jam yang sama: yang dibuka yang pertama, dan semuanya disebut. */
    private fun tempat(cabang: List<Cabang>): Map<String, String> =
        if (cabang.isEmpty()) emptyMap() else mapOf("cabang" to cabang.first().id, "nama_cabang" to cabang.joinToString(PEMISAH) { it.nama })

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
        val isi = simpanan.baca()
        val nama = isi["nama_cabang"]?.split(PEMISAH).orEmpty()
        kanal.tampilkan(
            teks.getString(R.string.ingat_judul),
            if (nama.isEmpty()) teks.teksBanyak(R.plurals.ingat_isi, bahan) else teks.getString(R.string.ingat_isi_cabang, sebutNama(teks, nama), bahan),
            Notification.CATEGORY_REMINDER, AKSI_HITUNG, isi["cabang"],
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
