package app.kloply

import android.content.Intent
import android.net.Uri
import app.kloply.mesin.Bahasa
import app.kloply.mesin.bahasa
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal const val RINA = "20000000-0000-0000-0000-000000000000"
internal const val BUAH_BATU = "6f1c3b52-1c7e-4b0a-9a57-2f0f6f3a9d11"
internal const val KODE_UNDANGAN = "0123456789abcdef0123456789abcdef"

/** Kedai Teduh dengan dua cabang; catatannya sudah di server, dan HP pemiliknya ditinggalkan. */
internal fun usahaDuaCabang(server: ServerTiruan, undang: Boolean = true) = runBlocking {
    val hp = Hp(server)
    val u = hp.berisi()
    BukuTambahan(hp.basis) { hp.kini }.run {
        simpan(Cabang(Cabang.PERTAMA, hp.kini, "Dago"))
        simpan(Cabang(BUAH_BATU, hp.kini, "Buah Batu"))
    }
    BukuCatatan(hp.basis, BUAH_BATU) { hp.kini }.tambah(JenisCatatan.BELANJA, "Gula aren cair", 2.0, "botol", 70_000)
    hp.masuk()
    // Dibaca ulang dari basis data, supaya cabang keduanya ikut.
    hp.kirim(hp.usaha())
    val t = server.tempat.single()
    assertEquals(listOf("Dago", "Buah Batu"), t.semuaCabang.map { it.nama })
    if (undang) t.undangan[BUAH_BATU] = ServerTiruan.UndanganTiruan(KODE_UNDANGAN, "Rina", server.kini.plusSeconds(3 * 86_400))
    hp.tinggalkan()
    server.orang = RINA
    server.panggilan.clear()
    t
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UndanganTest {
    private val server = ServerTiruan()
    private val konteks get() = RuntimeEnvironment.getApplication()

    private fun undangan(hp: Hp) = Undangan(hp.cadangan, DrafHp(konteks, "undangan"))

    private suspend fun Undangan.jadiKepala(hp: Hp) {
        val isi = lihat(KODE_UNDANGAN) as Hasil.Ada
        assertNull(hp.cadangan.sambungAnggota((terima(KODE_UNDANGAN, isi.isi) as Hasil.Ada).isi.id))
    }

    @Test fun kodeDibacaDariLinkPesanDanTempelanSaja() {
        val pesan = "Halo Rina, kamu diajak memegang cabang Buah Batu.\nhttps://go.kloply.cloud/join#$KODE_UNDANGAN\n\nBerlaku sampai Senin."
        assertEquals(KODE_UNDANGAN, ambilUndangan(pesan))
        assertEquals(KODE_UNDANGAN, ambilUndangan("  ${KODE_UNDANGAN.uppercase()} "))
        assertEquals(KODE_UNDANGAN, ambilUndangan("kloply://join/$KODE_UNDANGAN"))
        assertNull(ambilUndangan("https://go.kloply.cloud/join#${KODE_UNDANGAN.take(30)}"))
        // Kartu WhatsApp-nya berbahasa sendiri, tetapi kodenya tetap terbaca oleh HP berbahasa apa pun.
        assertEquals("https://go.kloply.cloud/join#$KODE_UNDANGAN", tautanUndangan(KODE_UNDANGAN))
        assertEquals(listOf("join", "join-2", "join-9"), listOf(Bahasa.ID, Bahasa.EN, Bahasa.AR).map { bahasa = it; tautanUndangan(KODE_UNDANGAN).substringAfterLast('/').substringBefore('#') })
        assertEquals(KODE_UNDANGAN, ambilUndangan("Hi, open ${tautanUndangan(KODE_UNDANGAN)} today"))
        bahasa = Bahasa.ID
        // Link hitung berisi 64 huruf, bukan undangan.
        assertNull(ambilUndangan("https://go.kloply.cloud/1#$KODE_UNDANGAN$KODE_UNDANGAN"))

        fun buka(alamat: String) = Intent(Intent.ACTION_VIEW, Uri.parse(alamat))
        assertEquals(KODE_UNDANGAN, undanganDari(buka("kloply://join/$KODE_UNDANGAN")))
        assertEquals("", undanganDari(buka("kloply://join/abc")))
        assertNull(undanganDari(buka("content://berkas/$KODE_UNDANGAN")))
        // Dibuka dari daftar aplikasi terakhir: undangannya sudah pernah dibuka.
        assertNull(undanganDari(buka("kloply://join/$KODE_UNDANGAN").addFlags(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY)))
        val kirim = Intent(Intent.ACTION_SEND).setType("text/plain")
        assertEquals(KODE_UNDANGAN, undanganDari(Intent(kirim).putExtra(Intent.EXTRA_TEXT, pesan)))
        assertNull(undanganDari(Intent(kirim).putExtra(Intent.EXTRA_TEXT, "Kopi susu 12\nEs teh 5")))
    }

    @Test fun mengundangMengirimLagiMembatalkanDanMengeluarkan() = runBlocking {
        val hp = Hp(server)
        val u = undangan(hp)
        assertEquals(R.string.ganggu_sesi, u.buat(Cabang.PERTAMA, "Rina"))
        hp.masuk()
        assertEquals(R.string.undang_belum_siap, u.buat(Cabang.PERTAMA, "Rina"))
        hp.kirim(hp.berisi())
        val t = server.tempat.single()
        assertEquals(R.string.undang_belum_siap, u.buat(BUAH_BATU, "Rina"))
        assertNull(u.buat(Cabang.PERTAMA, "Rina"))
        val kode = u.menunggu(Cabang.PERTAMA)!!.kode
        assertEquals(kode, t.undangan.getValue(t.cabang).kode)
        assertTrue(Regex("[0-9a-f]{32}").matches(kode))
        // Tetap ada setelah aplikasinya ditutup, dan hanya selama masih berlaku.
        assertEquals(kode, undangan(hp).menunggu(Cabang.PERTAMA)?.kode)
        hp.kini = hp.kini.plusSeconds(3 * 86_400 + 1)
        assertNull(undangan(hp).menunggu(Cabang.PERTAMA))
        hp.kini = hp.kini.minusSeconds(3 * 86_400 + 1)
        assertNull(u.batalkan(Cabang.PERTAMA))
        assertNull(u.menunggu(Cabang.PERTAMA))
        assertTrue(t.undangan.isEmpty())

        assertNull(u.buat(Cabang.PERTAMA, "Rina"))
        t.anggota[RINA] = t.cabang
        t.sapaan[RINA] = "Rina" to "2026-12-18T14:00:00+00:00"
        val kepala = (u.kepala(Cabang.PERTAMA) as Hasil.Ada).isi.single()
        assertEquals("Rina", kepala.panggilan)
        assertEquals(Instant.parse("2026-12-18T14:00:00Z"), kepala.masuk)
        // Yang sudah diterima tidak menunggu lagi.
        assertNull(u.menunggu(Cabang.PERTAMA))
        server.putus = true
        assertEquals(R.string.ganggu_sambungan, u.keluarkan(RINA))
        server.putus = false
        assertNull(u.keluarkan(RINA))
        assertEquals(emptyList(), (u.kepala(Cabang.PERTAMA) as Hasil.Ada).isi)
    }

    @Test fun undanganYangTidakBerlakuPunyaKalimatnya() = runBlocking {
        val t = usahaDuaCabang(server)
        val hp = Hp(server)
        val u = undangan(hp)
        hp.masuk()
        assertEquals(Hasil.Gagal(R.string.undang_lewat), u.lihat("f".repeat(32)))
        server.putus = true
        assertEquals(Hasil.Gagal(R.string.ganggu_sambungan), u.lihat(KODE_UNDANGAN))
        server.putus = false
        val isi = (u.lihat(KODE_UNDANGAN) as Hasil.Ada).isi
        assertEquals(IsiUndangan("Kedai Teduh", "Buah Batu", "Rina"), isi)
        // Lewat 3 hari di antara melihat dan menerima.
        server.kini = server.kini.plusSeconds(3 * 86_400)
        assertEquals(Hasil.Gagal(R.string.undang_lewat), u.terima(KODE_UNDANGAN, isi))
        server.kini = server.kini.minusSeconds(86_400)
        server.orang = t.pemilik
        hp.masuk()
        assertEquals(Hasil.Gagal(R.string.undang_sendiri), u.terima(KODE_UNDANGAN, isi))
    }

    @Test fun jawabanYangHilangTidakMenghanguskanUndangan() = runBlocking {
        usahaDuaCabang(server)
        val hp = Hp(server)
        val u = undangan(hp)
        hp.masuk()
        val isi = (u.lihat(KODE_UNDANGAN) as Hasil.Ada).isi
        server.jawabanHilang = true
        assertEquals(Hasil.Gagal(R.string.ganggu_sambungan), u.terima(KODE_UNDANGAN, isi))
        server.jawabanHilang = false
        assertEquals(BUAH_BATU, (u.terima(KODE_UNDANGAN, isi) as Hasil.Ada).isi.cabang)
        // Dibuka lagi dari pesannya: tetap ada jalan ke cabangnya.
        val lagi = (u.lihat(KODE_UNDANGAN) as Hasil.Ada).isi
        assertEquals("Buah Batu", lagi.sudah?.namaCabang)
        assertEquals(lagi.sudah, (u.terima(KODE_UNDANGAN, lagi) as Hasil.Ada).isi)
    }

    @Test fun yangMenerimaMenjadiKepalaCabang() = runBlocking {
        val t = usahaDuaCabang(server)
        val hp = Hp(server)
        hp.masuk()
        undangan(hp).jadiKepala(hp)
        val u = hp.usaha(hp.setelan.cabang)
        assertTrue(u.kepalaCabang)
        assertEquals(BUAH_BATU, u.cabang)
        assertEquals("Buah Batu", u.namaCabang())
        assertEquals("Kedai Teduh", u.setup.nama)
        assertEquals(listOf(BUAH_BATU), u.buku.semua.map { it.cabang })
        assertEquals(mapOf(RINA to BUAH_BATU), t.anggota.toMap())
        // Keluar dari akun menghapus salinannya, tetapi ia tetap kepala cabang.
        hp.cadangan.keluar()
        assertFalse(hp.usaha().kepalaCabang)
        assertFalse(hp.usaha().untukCadangan().milikSendiri)
        assertFalse(hp.usaha().setup.kenal)
        assertEquals(1, t.anggota.size)
        hp.masuk()
        assertEquals(HasilSambung.DIKEMBALIKAN, hp.cadangan.setelahMasuk(hp.usaha().untukCadangan()))
        assertTrue(hp.usaha().kepalaCabang)
    }

    @Test fun kepalaCabangPertamaMembukaCabangYangTidakDitulisIdnya() = runBlocking {
        val t = usahaDuaCabang(server)
        t.undangan[t.cabang] = t.undangan.remove(BUAH_BATU)!!
        val hp = Hp(server)
        hp.masuk()
        undangan(hp).jadiKepala(hp)
        assertEquals(Cabang.PERTAMA, hp.setelan.cabang)
        assertTrue(hp.usaha().kepalaCabang)
        assertEquals("Dago", hp.usaha().namaCabang())
        assertEquals(1, hp.usaha().riwayat.isi.size)
    }
}
