package app.kloply

import android.app.ActivityManager
import android.app.Notification
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.Duration
import java.time.Instant

/** Membuka halaman persetujuan dari notifikasi. */
internal const val AKSI_SETUJU = "app.kloply.SETUJU"
private const val PEKERJAAN = 1

/** Paling sering yang diizinkan Android untuk pekerjaan berkala; saat HP lama tidak dipakai, jaraknya bisa lebih jauh. */
private const val JEDA = 15 * 60_000L

/**
 * Memberi tahu bahwa hitungan karyawan sudah masuk saat Kloply tertutup. Hanya berjalan bila pengguna menyalakannya, dan hanya
 * selama ada link yang masih bisa diisi. Yang dibaca hanya banyaknya kiriman; isinya baru dibuka di dalam aplikasi.
 */
class KabarLink(private val konteks: Context, private val server: Sambungan? = sambunganServer(), private val jam: () -> Instant = Instant::now) {
    private val simpanan = DrafHp(konteks, "kabar_link")
    private val penjadwal = konteks.getSystemService(JobScheduler::class.java)
    val kanal = Kanal(konteks, "kiriman", 2, R.string.lain_kabari)

    /** Dipanggil selama aplikasinya terbuka. [ada]: kiriman yang sudah terlihat di aplikasi. */
    fun atur(nyala: Boolean, link: LinkAktif?, ada: Int) {
        kanal.tutup()
        if (!nyala || link == null || link.tutup) return berhenti()
        simpanan.tulis(mapOf("pemilik" to link.pemilik, "akhir" to (link.dibuat + UMUR).toEpochMilli().toString(), "ada" to ada.toString()))
        // Yang sudah terpasang dibiarkan, supaya jaraknya tidak mulai dari awal setiap kali aplikasinya dibuka.
        if (penjadwal.getPendingJob(PEKERJAAN) != null) return
        penjadwal.schedule(JobInfo.Builder(PEKERJAAN, ComponentName(konteks, PemeriksaLink::class.java)).setPeriodic(JEDA).setPersisted(true).build())
    }

    private fun berhenti() {
        simpanan.tulis(emptyMap())
        penjadwal.cancel(PEKERJAAN)
    }

    suspend fun periksa() {
        val isi = simpanan.baca()
        val pemilik = isi["pemilik"]
        val akhir = isi["akhir"]?.toLongOrNull() ?: 0
        if (server == null || pemilik == null || jam().toEpochMilli() > akhir) return berhenti()
        if (!kanal.boleh) return
        val j = server.minta("POST", "/rest/v1/rpc/relay_ambil", JSONObject().put("token_pemilik", pemilik).toString())
        if (!j.beres) return
        val banyak = try { JSONArray(j.isi).length() } catch (_: JSONException) { return }
        // Aplikasinya dibuka, atau linknya diganti, selagi menunggu jawaban.
        val kini = simpanan.baca()
        if (kini["pemilik"] != pemilik || banyak <= (kini["ada"]?.toIntOrNull() ?: 0)) return
        simpanan.tulis(kini + ("ada" to banyak.toString()))
        val teks = teksBerbahasa(konteks)
        kanal.tampilkan(teks.getString(R.string.kabar_judul), teks.getString(R.string.kabar_isi), Notification.CATEGORY_STATUS, AKSI_SETUJU)
    }

    private companion object {
        /** Setelah 12 jam linknya tidak bisa dibuka lagi, tetapi hitungan yang terlambat dikirim masih diterima sampai sehari. */
        val UMUR: Duration = Duration.ofHours(24)
    }
}

/** Dijalankan Android, juga setelah HP dinyalakan ulang. */
class PemeriksaLink : JobService() {
    private val lingkup = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onStartJob(p: JobParameters): Boolean {
        // Selama layarnya terbuka, kirimannya sudah diambil dan langsung terlihat di sana.
        val proses = ActivityManager.RunningAppProcessInfo().also(ActivityManager::getMyMemoryState)
        if (proses.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND) return false
        lingkup.launch {
            try {
                KabarLink(applicationContext).periksa()
            } finally {
                jobFinished(p, false)
            }
        }
        return true
    }

    override fun onStopJob(p: JobParameters): Boolean {
        lingkup.cancel()
        return false
    }

    override fun onDestroy() {
        lingkup.cancel()
        super.onDestroy()
    }
}
