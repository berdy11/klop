package app.kloply

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import java.time.Duration
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Pengingat hitung stok: paling banyak dua per minggu, dan diam begitu stoknya sudah dihitung. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 33, 36])
class PengingatTest {
    @get:Rule val bahasa = BahasaUji()

    private val konteks: Context get() = RuntimeEnvironment.getApplication()
    private var kini = Instant.parse("2026-12-24T14:00:00Z")
    private val saat = Instant.parse("2026-12-24T15:00:00Z")
    private val sehari = Duration.ofDays(1)
    private fun pengingat() = Pengingat(konteks) { kini }
    private fun jadwal() = shadowOf(konteks.getSystemService(AlarmManager::class.java)).scheduledAlarms.singleOrNull()?.triggerAtMs?.let(Instant::ofEpochMilli)
    private fun tampil() = shadowOf(konteks.getSystemService(NotificationManager::class.java)).allNotifications

    private fun izinkan() = shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

    @Test fun sekaliPadaJamnyaDanSekaliBesoknya() {
        izinkan()
        val p = pengingat()
        p.atur(saat, 15)
        assertEquals(saat, jadwal())
        kini = saat
        p.tampilkan(); p.pasang()
        val n = tampil().single()
        assertEquals("Waktunya hitung stok", n.extras.getCharSequence("android.title").toString())
        assertEquals("Ada 15 bahan yang perlu dihitung.", n.extras.getCharSequence("android.text").toString())
        val buka = shadowOf(n.contentIntent).savedIntent
        assertEquals(AKSI_HITUNG, buka.action)
        assertEquals(MainActivity::class.java.name, buka.component!!.className)
        assertEquals(saat + sehari, jadwal())
        kini = saat + sehari
        p.tampilkan(); p.pasang()
        // Setelah itu diam: di dalam aplikasi sudah tertulis bahwa hitungannya terlewat.
        assertNull(jadwal())
    }

    @Test fun sudahDihitungBerartiPengingatnyaHilang() {
        izinkan()
        val p = pengingat()
        p.atur(saat, 15)
        kini = saat
        p.tampilkan()
        p.atur(saat + sehari.multipliedBy(7), 15)
        assertEquals(0, tampil().size)
        assertEquals(saat + sehari.multipliedBy(7), jadwal())
        p.atur(null, 15)
        assertNull(jadwal())
    }

    @Test fun tidakPernahLebihDariDuaDalamSeminggu() {
        izinkan()
        val p = pengingat()
        val ada = shadowOf(konteks.getSystemService(NotificationManager::class.java))
        // Belum pernah menghitung: jadwalnya bergeser setiap hari aplikasinya dibuka.
        val muncul = (0L..8L).filter { hari ->
            kini = saat + sehari.multipliedBy(hari)
            p.atur(kini, 15)
            konteks.getSystemService(NotificationManager::class.java).cancelAll()
            p.tampilkan()
            ada.size() == 1
        }
        assertEquals(listOf(0L, 1L, 7L, 8L), muncul)
    }

    @Test fun dipasangLagiSetelahHpDinyalakanUlang() {
        pengingat().atur(Instant.now() + sehari, 15)
        val alarm = konteks.getSystemService(AlarmManager::class.java)
        shadowOf(alarm).scheduledAlarms.toList().forEach { alarm.cancel(it.operation!!) }
        assertNull(jadwal())
        PenerimaPengingat().onReceive(konteks, Intent(Intent.ACTION_BOOT_COMPLETED))
        assertNotNull(jadwal())
        assertEquals(0, tampil().size)
    }

    @Test @Config(sdk = [33]) fun tanpaIzinTidakAdaYangTampil() {
        val p = pengingat()
        p.atur(saat, 15)
        assertEquals(R.string.lain_ingat_tertahan, p.kanal.tertahan())
        p.tampilkan()
        assertEquals(0, tampil().size)
        izinkan()
        assertNull(p.kanal.tertahan())
    }
}
