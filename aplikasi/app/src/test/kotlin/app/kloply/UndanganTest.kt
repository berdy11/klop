package app.kloply

import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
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
    t.semuaCabang[t.cabang] = "Dago"
    t.semuaCabang[BUAH_BATU] = "Buah Batu"
    if (undang) t.undangan[BUAH_BATU] = ServerTiruan.Undangan(KODE_UNDANGAN, "Rina", server.kini.plusSeconds(3 * 86_400))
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
        assertNull(hp.cadangan.kembalikan((terima(KODE_UNDANGAN, isi.isi) as Hasil.Ada).isi))
    }

    @Test fun kodeDibacaDariLinkPesanDanTempelanSaja() {
        val pesan = "Halo Rina, kamu diajak memegang cabang Buah Batu.\nhttps://go.kloply.cloud/join#$KODE_UNDANGAN\n\nBerlaku sampai Senin."
        assertEquals(KODE_UNDANGAN, ambilUndangan(pesan))
        assertEquals(KODE_UNDANGAN, ambilUndangan("  ${KODE_UNDANGAN.uppercase()} "))
        assertEquals(KODE_UNDANGAN, ambilUndangan("kloply://join/$KODE_UNDANGAN"))
        assertNull(ambilUndangan("https://go.kloply.cloud/join#${KODE_UNDANGAN.take(30)}"))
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
        t.anggota += JSONObject().put("usaha_id", t.id).put("cabang_id", t.cabang).put("orang", RINA).put("panggilan", "Rina").put("masuk", "2026-12-18T14:00:00+00:00")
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

    @Test fun kepalaCabangHanyaMenerimaDanMengirimCabangnya() = runBlocking {
        val t = usahaDuaCabang(server)
        val hp = Hp(server)
        hp.masuk()
        undangan(hp).jadiKepala(hp)
        assertTrue(hp.usaha().kepalaCabang)
        assertEquals(BUAH_BATU, hp.cadangan.kepala)
        assertEquals(BUAH_BATU, hp.setelan.cabang)
        assertEquals("Buah Batu", hp.cadangan.namaKepala)
        val u = hp.usaha()
        assertEquals("Kedai Teduh", u.setup.nama)
        assertEquals(listOf(BUAH_BATU), u.buku.semua.map { it.cabang })
        assertTrue(u.riwayat.semua.isEmpty() && u.jual.semua.isEmpty())
        assertTrue(u.daftar.menu.isNotEmpty() && u.daftar.menu.all { it.hargaJual == null })

        // Yang hanya milik pemilik tidak ikut dikirim, jadi catatan cabangnya tidak ikut ditolak.
        val awal = t.kejadian.size
        BukuCatatan(hp.basis, BUAH_BATU) { hp.kini }.tambah(JenisCatatan.BASI, "Gula aren cair", 1.0, "botol", null)
        BukuTambahan(hp.basis, BUAH_BATU) { hp.kini }.simpan(CatatanTim("t", hp.kini, "gula", "Simpan di rak"))
        val kini = hp.usaha()
        kini.daftar.tambahMenu("Es jeruk", Kelompok.NON_KOPI, 10_000)
        kini.setelan.batasRp = 50_000
        kini.setup.nama = "Nama lain"
        hp.kirim(kini)
        assertEquals(KeadaanCadangan.BERES, hp.cadangan.keadaan)
        assertEquals(0, hp.cadangan.tertunda)
        assertEquals(listOf("basi", "setelan"), t.kejadian.drop(awal).map { it.getString("jenis") }.sorted())
        assertTrue(t.kejadian.drop(awal).all { it.getString("cabang_id") == BUAH_BATU })
        assertEquals("Kedai Teduh", t.nama)
    }

    @Test fun kepalaCabangPertamaMembacaCatatanTanpaIdCabang() = runBlocking {
        val t = usahaDuaCabang(server)
        t.undangan[t.cabang] = t.undangan.remove(BUAH_BATU)!!
        val hp = Hp(server)
        hp.masuk()
        undangan(hp).jadiKepala(hp)
        assertEquals(t.cabang, hp.cadangan.kepala)
        assertEquals(Cabang.PERTAMA, hp.setelan.cabang)
        assertEquals(1, hp.usaha().riwayat.isi.size)
        assertTrue(hp.usaha().buku.semua.all { it.cabang == Cabang.PERTAMA })
    }

    @Test fun kepalaCabangGantiHpLangsungMembukaCabangnya() = runBlocking {
        usahaDuaCabang(server)
        Hp(server).run {
            masuk()
            undangan(this).jadiKepala(this)
            tinggalkan()
        }
        val hp = Hp(server)
        hp.masuk()
        assertEquals(HasilSambung.DIKEMBALIKAN, hp.cadangan.setelahMasuk(hp.usaha().untukCadangan()))
        assertEquals(BUAH_BATU, hp.cadangan.kepala)
    }

    @Test fun salinanDihapusSaatDikeluarkan() = runBlocking {
        val t = usahaDuaCabang(server)
        val hp = Hp(server)
        hp.masuk()
        undangan(hp).jadiKepala(hp)
        BukuCatatan(hp.basis, BUAH_BATU) { hp.kini }.tambah(JenisCatatan.BASI, "Gula aren cair", 1.0, "botol", null)
        t.anggota.clear()
        val terkirim = t.kejadian.size

        // Tanpa internet tidak ada yang dihapus.
        server.putus = true
        hp.kirim(hp.usaha())
        assertTrue(hp.usaha().buku.semua.isNotEmpty())
        assertEquals(KeadaanCadangan.MENUNGGU, hp.cadangan.keadaan)
        server.putus = false
        val lama = hp.cadangan.dikembalikan
        hp.kirim(hp.usaha())
        assertEquals(lama + 1, hp.cadangan.dikembalikan)
        assertEquals(terkirim, t.kejadian.size)
        val u = hp.usaha()
        assertFalse(u.kepalaCabang)
        assertFalse(u.untukCadangan().milikSendiri)
        assertTrue(u.daftar.bahan.isEmpty() && u.tambahan.semua.isEmpty())
        assertFalse(u.setup.kenal)
        assertEquals(Cabang.PERTAMA, hp.setelan.cabang)
        assertTrue(hp.basis.bacaTanda().isEmpty())
        assertEquals(SalinanDilepas("Kedai Teduh", "Buah Batu", 1), hp.cadangan.dilepas)
        // Kabarnya tetap ada setelah aplikasinya dibuka lagi, sampai dibaca.
        assertNotNull(Hp(server).cadangan.dilepas)
        hp.cadangan.sudahDibaca()
        assertNull(Hp(server).cadangan.dilepas)
    }

    @Test fun keluarDanGantiAkunTidakMembawaCatatanCabang() = runBlocking {
        val t = usahaDuaCabang(server)
        val hp = Hp(server)
        hp.masuk()
        undangan(hp).jadiKepala(hp)
        hp.cadangan.keluar()
        assertFalse(hp.cadangan.akun.masuk)
        assertFalse(hp.usaha().untukCadangan().milikSendiri)
        assertNull(hp.cadangan.dilepas)
        assertEquals(1, t.anggota.size)

        // Sesinya diakhiri server, lalu masuk dengan akun lain.
        hp.masuk()
        assertEquals(HasilSambung.DIKEMBALIKAN, hp.cadangan.setelahMasuk(hp.usaha().untukCadangan()))
        server.orang = "30000000-0000-0000-0000-000000000000"
        hp.masuk()
        assertEquals(HasilSambung.DICADANGKAN, hp.cadangan.setelahMasuk(hp.usaha().untukCadangan()))
        assertFalse(hp.usaha().untukCadangan().milikSendiri)
        hp.kirim(hp.usaha())
        assertEquals(listOf(t), server.tempat)
    }
}
