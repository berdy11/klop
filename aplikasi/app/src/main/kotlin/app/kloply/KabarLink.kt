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

/** Satu link yang diperiksa selama aplikasinya tertutup. [nama] null bila usahanya hanya punya satu tempat. [ada]: kiriman yang sudah terlihat di aplikasi. */
class LinkDiperiksa(val cabang: String, val nama: String?, val link: LinkAktif?, val ada: Int)

/**
 * Memberi tahu bahwa hitungan karyawan sudah masuk saat Kloply tertutup. Hanya berjalan bila pengguna menyalakannya, dan hanya
 * selama ada link yang masih bisa diisi. Yang dibaca hanya banyaknya kiriman; isinya baru dibuka di dalam aplikasi.
 */
class KabarLink(private val konteks: Context, private val server: Sambungan? = sambunganServer(), private val jam: () -> Instant = Instant::now) {
    private val simpanan = DrafHp(konteks, "kabar_link")
    private val penjadwal = konteks.getSystemService(JobScheduler::class.java)
    val kanal = Kanal(konteks, "kiriman", 2, R.string.lain_kabari)

    /** Dipanggil selama aplikasinya terbuka. [ada]: kiriman yang sudah terlihat di aplikasi. */
    fun atur(nyala: Boolean, link: LinkAktif?, ada: Int) = atur(nyala, listOf(LinkDiperiksa(Cabang.PERTAMA, null, link, ada)), Cabang.PERTAMA)

    /** Semua cabang diperiksa, bukan hanya yang sedang dibuka. Kabar cabang [dibuka] sudah terlihat di layar, jadi notifikasinya ditutup. */
    fun atur(nyala: Boolean, semua: List<LinkDiperiksa>, dibuka: String) {
        val dipakai = if (nyala) semua.filter { it.link?.tutup == false } else emptyList()
        val lama = simpanan.baca()
        lama.cabang().filter { c -> c == dibuka || dipakai.none { it.cabang == c } }.plus(dibuka).forEach { kanal.tutup(it) }
        if (dipakai.isEmpty()) return berhenti()
        simpanan.tulis(
            dipakai.flatMap { l ->
                listOfNotNull(
                    kunci("pemilik", l.cabang) to l.link!!.pemilik, kunci("akhir", l.cabang) to (l.link.dibuat + UMUR).toEpochMilli().toString(),
                    kunci("ada", l.cabang) to l.ada.toString(), l.nama?.let { kunci("nama", l.cabang) to it },
                )
            }.toMap(),
        )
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
        val masih = isi.cabang().filter { jam().toEpochMilli() <= (isi[kunci("akhir", it)]?.toLongOrNull() ?: 0) }
        if (server == null || masih.isEmpty()) return berhenti()
        if (!kanal.boleh) return
        masih.forEach { periksa(it, isi.getValue(kunci("pemilik", it))) }
    }

    private suspend fun periksa(cabang: String, pemilik: String) {
        val j = server!!.minta("POST", "/rest/v1/rpc/relay_ambil", JSONObject().put("token_pemilik", pemilik).toString())
        if (!j.beres) return
        val banyak = try { JSONArray(j.isi).length() } catch (_: JSONException) { return }
        // Aplikasinya dibuka, atau linknya diganti, selagi menunggu jawaban.
        val kini = simpanan.baca()
        if (kini[kunci("pemilik", cabang)] != pemilik || banyak <= (kini[kunci("ada", cabang)]?.toIntOrNull() ?: 0)) return
        simpanan.tulis(kini + (kunci("ada", cabang) to banyak.toString()))
        val nama = kini[kunci("nama", cabang)]
        val teks = teksBerbahasa(konteks)
        kanal.tampilkan(
            teks.getString(R.string.kabar_judul), if (nama == null) teks.getString(R.string.kabar_isi) else teks.getString(R.string.kabar_isi_cabang, nama),
            Notification.CATEGORY_STATUS, AKSI_SETUJU, cabang, terpisah = true,
        )
    }

    private companion object {
        /** Setelah 12 jam linknya tidak bisa dibuka lagi, tetapi hitungan yang terlambat dikirim masih diterima sampai sehari. */
        val UMUR: Duration = Duration.ofHours(24)

        /** Cabang pertama memakai kunci tanpa tambahan, sama seperti sebelum ada cabang. */
        fun kunci(nama: String, cabang: String) = if (cabang == Cabang.PERTAMA) nama else "$nama:$cabang"
        fun Map<String, String>.cabang() = keys.filter { it.substringBefore(':') == "pemilik" }.map { it.substringAfter(':', Cabang.PERTAMA) }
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
