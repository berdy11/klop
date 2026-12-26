package app.kloply

import android.Manifest
import android.app.NotificationManager
import android.app.job.JobScheduler
import java.time.Duration
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Kabar hitungan karyawan: hanya selama ada link, hanya bila dinyalakan, dan tanpa membuka isi kirimannya. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 33, 36])
class KabarLinkTest {
    @get:Rule val bahasa = BahasaUji()

    private val konteks get() = RuntimeEnvironment.getApplication()
    private val relay = RelayTiruan(Instant.parse("2026-12-18T13:30:00Z"))
    private val bahan = HitungUji.hitungan
    private val penjadwal get() = konteks.getSystemService(JobScheduler::class.java)
    private fun tampil() = shadowOf(konteks.getSystemService(NotificationManager::class.java)).allNotifications
    private fun link() = LinkHitung(relay, "https://hitung.contoh.id", DrafHp(konteks, "link")) { relay.kini }.apply { runBlocking { assertNull(buat("Kedai", bahan)) } }
    private fun kabar() = KabarLink(konteks, relay) { relay.kini }
    private fun kirim(l: LinkHitung, siapa: String) = relay.kirim(l.tautan(l.aktif!!), siapa, "Dimas", bahan.map { 2.0 })

    @Test fun kabarSekaliUntukSetiapKirimanBaru() = runBlocking {
        shadowOf(konteks).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val l = link()
        val k = kabar()
        k.atur(true, l.aktif, 0)
        val kerja = penjadwal.allPendingJobs.single()
        assertEquals(15 * 60_000L, kerja.intervalMillis)
        assertEquals(true, kerja.isPersisted)
        k.periksa()
        assertEquals(0, tampil().size)

        kirim(l, "a")
        k.periksa()
        val n = tampil().single()
        assertEquals("Hitungan karyawan sudah masuk", n.extras.getCharSequence("android.title").toString())
        assertEquals("Buka untuk memeriksa dan menyetujuinya.", n.extras.getCharSequence("android.text").toString())
        assertEquals(AKSI_SETUJU, shadowOf(n.contentIntent).savedIntent.action)

        // Aplikasinya dibuka: yang sudah terlihat tidak dikabarkan lagi, yang baru tetap.
        k.atur(true, l.aktif, 1)
        assertEquals(0, tampil().size)
        k.periksa()
        assertEquals(0, tampil().size)
        kirim(l, "b")
        k.periksa()
        assertEquals(1, tampil().size)
    }

    @Test fun berhentiSetelahLinknyaSelesai() = runBlocking {
        shadowOf(konteks).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val l = link()
        val k = kabar()
        k.atur(false, l.aktif, 0)
        assertEquals(0, penjadwal.allPendingJobs.size)
        k.atur(true, l.aktif, 0)
        assertNotNull(penjadwal.getPendingJob(1))
        k.atur(true, null, 0)
        assertEquals(0, penjadwal.allPendingJobs.size)

        k.atur(true, l.aktif, 0)
        relay.kini += Duration.ofHours(25)
        val sebelum = relay.terlihat.size
        k.periksa()
        assertEquals(sebelum, relay.terlihat.size)
        assertEquals(0, penjadwal.allPendingJobs.size)
    }
}
