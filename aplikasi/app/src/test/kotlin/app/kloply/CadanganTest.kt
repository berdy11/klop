package app.kloply

import app.kloply.mesin.Rentang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import org.json.JSONObject
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.net.ServerSocket
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Base64
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Simpanan yang terpisah untuk tiap HP di dalam satu pengujian. */
internal class KonteksHp(asal: Context, private val nama: String) : ContextWrapper(asal) {
    override fun getDatabasePath(name: String): File = super.getDatabasePath(nama + name)
    override fun deleteDatabase(name: String): Boolean = super.deleteDatabase(nama + name)
    override fun getSharedPreferences(name: String, mode: Int): SharedPreferences = super.getSharedPreferences(nama + name, mode)
    override fun deleteSharedPreferences(name: String): Boolean = super.deleteSharedPreferences(nama + name)
}

/** Satu HP: isi, akun, dan cadangannya dibaca dari simpanan yang sama seperti di aplikasi. [nama] membedakan HP di pengujian yang sama. */
internal class Hp(server: Sambungan, nama: String = "") {
    val konteks: Context = RuntimeEnvironment.getApplication().let { if (nama.isEmpty()) it else KonteksHp(it, nama) }
    private val zona = ZoneId.of("Asia/Makassar")

    // Jumat 18 Des 2026, 21.30 WITA.
    var kini: Instant = Instant.parse("2026-12-18T13:30:00Z")
    val basis = BasisData(konteks)
    val setelan = Setelan(DrafHp(konteks, "setelan"))
    val cadangan = Cadangan(
        Akun(server, DrafHp(konteks, "akun")) { kini }, DrafHp(konteks, "cadangan"), basis, DrafHp(konteks, "setup"), setelan,
        latar = Dispatchers.Unconfined, jam = { kini },
        kosongkanDraf = { listOf("draf_penjualan", "hitungan").forEach { DrafHp(konteks, it).tulis(emptyMap()) } },
    )

    fun usaha(cabang: String = Cabang.PERTAMA): Usaha {
        val buku = BukuCatatan(basis, cabang) { kini }
        val jual = BukuPenjualan(basis, DrafHp(konteks), zona, cabang) { kini }
        val daftar = DaftarMenu(basis, buku, jual::pernah)
        val setup = SetupAwal(DrafHp(konteks, "setup"))
        val riwayat = BukuHitungan(basis, zona, { setup.jam }, cabang) { kini }
        return Usaha(
            HitunganStok(SimpananHp(konteks)) { bahanHitung(daftar, riwayat) }, buku, daftar, jual, riwayat, setup, setelan, cadangan,
            tambahan = BukuTambahan(basis, cabang) { kini },
        )
    }

    /** Usaha yang sudah berjalan: satu belanja, satu bahan terbuang, satu penjualan, dan satu hitungan. */
    fun berisi() = usaha().apply {
        setup.kenal = true
        setup.jenis = JenisUsaha.KOPI
        setup.nama = "Kedai Teduh"
        setup.jam = LocalTime.of(21, 30)
        setup.pasangContoh(daftar)
        setup.selesai = true
        buku.tambah(JenisCatatan.BELANJA, "Susu UHT full cream", 6.0, "kotak", 111_000, kini.minusSeconds(7200))
        buku.tambah(JenisCatatan.BASI, "Susu UHT full cream", 0.5, "kotak", null, kini.minusSeconds(3600))
        val kopi = daftar.cariMenu(menurutBahasa("Kopi susu gula aren", "Palm sugar milk coffee"))!!
        jual.simpan(jual.baru(Rentang(LocalDate.of(2026, 12, 18)), listOf(Terjual(kopi.id, kopi.nama, 45, 18_000))), emptyList())
        hitungan[hitungan.bahan.first()] = 2.5
        riwayat.kirim(hitungan, LocalDate.of(2026, 12, 18))
        hitungan.kosongkan()
    }

    suspend fun masuk() = assertNull(cadangan.akun.periksaKode("nama@contoh.id", "123456"))

    suspend fun kirim(u: Usaha) = cadangan.selaraskan(u.untukCadangan())

    /** Seperti pindah ke HP lain: tidak ada yang tersisa di sini. */
    fun tinggalkan() {
        basis.close()
        konteks.deleteDatabase("kloply.db")
        listOf("setelan", "akun", "cadangan", "setup", "draf_penjualan", "hitungan", "undangan").forEach(konteks::deleteSharedPreferences)
    }
}

/** PostgREST dan SQL sungguhan dari server/usaha/, dijalankan .github/workflows/usaha.yml. Masuknya ditiru dengan tanda buatan sendiri. */
private class ServerUji(alamat: String) : Sambungan {
    private val http = SambunganHttp(alamat, "uji")

    /** Akun yang dipakai untuk masuk berikutnya. */
    var orang = UUID.randomUUID().toString()

    override suspend fun minta(metode: String, jalur: String, isi: String?, token: String?): Jawaban {
        if (jalur.startsWith("/rest/v1/")) return http.minta(metode, jalur.removePrefix("/rest/v1"), isi, token)
        // auth.users diisi lewat fungsi yang hanya ada di basis data uji.
        http.minta("POST", "/rpc/uji_daftar", JSONObject().put("id", orang).toString()).let { assertTrue(it.beres, it.toString()) }
        return Jawaban(
            200,
            JSONObject().put("access_token", tanda()).put("refresh_token", "x").put("expires_in", 3600)
                .put("user", JSONObject().put("id", orang).put("email", "nama@contoh.id")).toString(),
        )
    }

    private fun tanda(): String {
        fun b64(b: ByteArray) = Base64.getUrlEncoder().withoutPadding().encodeToString(b)
        val badan = b64("""{"alg":"HS256","typ":"JWT"}""".toByteArray()) + "." + b64("""{"role":"authenticated","sub":"$orang"}""".toByteArray())
        val mac = Mac.getInstance("HmacSHA256").apply { init(SecretKeySpec("hanya-untuk-uji-di-github-actions-0001".toByteArray(), "HmacSHA256")) }
        return badan + "." + b64(mac.doFinal(badan.toByteArray()))
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CadanganTest {
    @get:Rule val bahasa = BahasaUji()

    private val server = ServerTiruan()

    private fun jumlahKirim() = server.panggilan.count { it == "kejadian_kirim" }

    private fun pindahHp(server: Sambungan) = runBlocking {
        val lama = Hp(server)
        val u = lama.berisi()
        lama.masuk()
        assertEquals(HasilSambung.DICADANGKAN, lama.cadangan.setelahMasuk(u.untukCadangan()))
        lama.kirim(u)
        assertEquals(KeadaanCadangan.BERES, lama.cadangan.keadaan)
        assertEquals(0, lama.cadangan.tertunda)

        // Yang diubah dan dihapus setelah kiriman pertama juga harus benar di HP baru.
        u.buku.hapus(u.buku.isi.first { it.jenis == JenisCatatan.BASI })
        u.daftar.ubahHarga(u.daftar.cariBahan("Gula aren cair")!!, "botol", 1000.0, 38_500)
        u.daftar.hapusMenu(u.daftar.cariMenu("Cafe latte")!!)
        u.daftar.tambahMenu("Es jeruk \"spesial\"", Kelompok.NON_KOPI, 10_000)
        u.setup.nama = "Kedai Senja"
        u.setelan.batasRp = 50_000
        u.daftar.tambahBahanHitung("Tisu", "lembar", "pak", 250.0)
        val dilewati = u.daftar.bahanDihitung.first()
        u.daftar.hitungBahan(dilewati, false)
        lama.kirim(u)
        assertEquals(KeadaanCadangan.BERES, lama.cadangan.keadaan)
        assertEquals(lama.kini, lama.cadangan.terakhir)
        val semula = u.untukCadangan()
        lama.tinggalkan()

        val baru = Hp(server)
        val kosong = baru.usaha().untukCadangan()
        assertFalse(kosong.milikSendiri)
        baru.masuk()
        assertEquals(HasilSambung.DIKEMBALIKAN, baru.cadangan.setelahMasuk(kosong))
        assertEquals("Kedai Senja", baru.cadangan.kabar)
        assertEquals(1, baru.cadangan.dikembalikan)
        val kembali = baru.usaha().untukCadangan()
        assertEquals(semula.bahan, kembali.bahan)
        assertEquals(listOf(false, true), listOf(dilewati.nama, "Tisu").map { n -> kembali.bahan.first { it.nama == n }.dihitung })
        assertEquals(semula.menu, kembali.menu)
        assertEquals(semula, kembali)
        // Yang baru dikembalikan tidak dikirim lagi.
        assertEquals(0, susun(kembali, baru.basis.bacaTanda(), "hp", baru.kini).size)

        assertNull(baru.cadangan.hapusAkun())
        assertFalse(baru.cadangan.akun.masuk)
        // Catatan di HP ini tetap ada, dan cadangannya mulai dari awal bila masuk lagi.
        assertEquals(semula, baru.usaha().untukCadangan())
        baru.masuk()
        assertEquals(HasilSambung.DICADANGKAN, baru.cadangan.setelahMasuk(kembali))
        baru.tinggalkan()
    }

    @Test fun catatanKembaliUtuhDiHpBaru() = pindahHp(server)

    @Test fun catatanKembaliUtuhLewatPostgrestSungguhan() {
        val alamat = System.getenv("KLOPLY_UJI_SERVER")
        assumeTrue("Hanya dijalankan oleh usaha.yml", !alamat.isNullOrEmpty())
        pindahHp(ServerUji(alamat!!))
    }

    /** Aturan akses dan nomor urutnya milik server sungguhan; ragam bentroknya diuji di [SinkronTest]. */
    @Test fun duaHpDanKepalaCabangLewatPostgrestSungguhan() = runBlocking {
        val alamat = System.getenv("KLOPLY_UJI_SERVER")
        assumeTrue("Hanya dijalankan oleh usaha.yml", !alamat.isNullOrEmpty())
        val server = ServerUji(alamat!!)
        fun isi(u: Usaha) = u.untukCadangan().butir().associate { it.kunci to it.data.toString() }.toSortedMap()
        val a = Hp(server, "pa")
        val ua = a.berisi()
        val b = Hp(server, "pb")
        a.masuk()
        a.cadangan.samakan(ua)
        assertEquals(KeadaanCadangan.BERES, a.cadangan.keadaan)
        b.masuk()
        assertEquals(HasilSambung.DIKEMBALIKAN, b.cadangan.setelahMasuk(b.usaha().untukCadangan()))
        val ub = b.usaha()
        assertEquals(0, susun(ub.untukCadangan(), b.basis.bacaTanda(), "hp", b.kini).size)

        val cabang = UUID.randomUUID().toString()
        ua.tambahan.simpan(Cabang(Cabang.PERTAMA, a.kini, "Dago"))
        ua.tambahan.simpan(Cabang(cabang, a.kini, "Antapani"))
        a.usaha(cabang).buku.tambah(JenisCatatan.BELANJA, "Gula aren cair", 2.0, "botol", 58_000)
        val ua2 = a.usaha()
        ua2.setup.nama = "Kedai Senja"
        ub.setelan.batasRp = 50_000
        ub.buku.hapus(ub.buku.isi.first { it.jenis == JenisCatatan.BASI })
        repeat(3) { a.cadangan.samakan(ua2); b.cadangan.samakan(ub) }
        listOf(a, b).forEach { assertEquals(KeadaanCadangan.BERES, it.cadangan.keadaan) }
        assertEquals(isi(ua2), isi(ub))
        assertEquals("Kedai Senja" to 50_000L, ua2.setup.nama to ua2.setelan.batasRp)

        val usaha = a.cadangan.usahaId!!
        val kode = "k".repeat(24) + UUID.randomUUID().toString().take(8)
        suspend fun Hp.rpc(nama: String, vararg x: Pair<String, String>) =
            cadangan.akun.panggil("POST", "/rest/v1/rpc/$nama", JSONObject(x.toMap()).toString()).also { assertTrue(it.beres, "$nama: $it") }
        a.rpc("undangan_buat", "usaha" to usaha, "cabang" to a.cadangan.idServer(cabang), "panggilan" to "Rina", "kode" to kode)
        server.orang = UUID.randomUUID().toString()
        val k = Hp(server, "pk")
        k.masuk()
        k.rpc("undangan_terima", "kode" to kode)
        assertNull(k.cadangan.sambungAnggota(usaha))
        assertEquals(cabang, k.cadangan.cabangKu)
        val uk = k.usaha(cabang)
        assertEquals(listOf(2.0), uk.buku.semua.map { it.jumlah })
        assertTrue(uk.daftar.semuaMenu.isNotEmpty() && uk.daftar.semuaMenu.all { it.hargaJual == null })
        val beli = uk.buku.tambah(JenisCatatan.BELANJA, "Gula aren cair", 5.0, "botol", 58_000)
        uk.tambahan.simpan(CatatanTim("tk", k.kini, uk.daftar.bahan.first().id, "Simpan di rak", cabang = cabang))
        k.cadangan.samakan(uk)
        assertEquals(KeadaanCadangan.BERES, k.cadangan.keadaan)
        a.cadangan.samakan(ua2)
        assertTrue(beli in ua2.buku.semua)
        assertTrue(ua2.tambahan.semua.any { it.kunci == "tim:tk" })

        a.rpc("anggota_keluar", "usaha" to usaha, "orang" to server.orang)
        k.cadangan.samakan(uk)
        assertEquals("Kedai Senja", k.cadangan.dikeluarkan)
        assertTrue(k.usaha().daftar.semuaMenu.isEmpty())

        // Ditutup setelah catatannya sampai, dan tidak menghentikan cabang lain.
        ua2.tambahan.simpan(ua2.semuaCabang.first { it.id == cabang }.copy(ditutup = a.kini))
        a.kini = a.kini.plusSeconds(61)
        a.cadangan.samakan(ua2)
        assertEquals(KeadaanCadangan.BERES, a.cadangan.keadaan)
        b.cadangan.samakan(ub)
        assertEquals(isi(ua2), isi(ub))
        listOf(a, b, k).forEach { it.tinggalkan() }
    }

    @Test fun jawabanYangHilangTidakMembuatCatatanDobel() = runBlocking {
        val hp = Hp(server)
        val u = hp.berisi()
        hp.masuk()
        server.jawabanHilang = true
        repeat(2) { hp.kirim(u) }
        assertEquals(KeadaanCadangan.MENUNGGU, hp.cadangan.keadaan)
        assertNull(hp.cadangan.terakhir)
        server.jawabanHilang = false
        hp.kirim(u)
        server.jawabanHilang = true
        u.buku.tambah(JenisCatatan.TUMPAH, "Gula aren cair", 0.25, "botol", null)
        hp.kirim(u)
        assertEquals(1, hp.cadangan.tertunda)
        server.jawabanHilang = false
        hp.kirim(u)
        assertEquals(KeadaanCadangan.BERES, hp.cadangan.keadaan)
        assertEquals(1, server.tempat.size)
        assertEquals(u.untukCadangan().butir().size, server.tempat.single().kejadian.size)
        val sudah = jumlahKirim()
        hp.kirim(u)
        assertEquals(sudah, jumlahKirim())
    }

    @Test fun isiYangKembaliKeSemulaTetapTerkirim() = runBlocking {
        val hp = Hp(server)
        val u = hp.berisi()
        hp.masuk()
        hp.kirim(u)
        val awal = u.setelan.batasRp
        listOf(50_000L, awal).forEach {
            u.setelan.batasRp = it
            hp.kirim(u)
        }
        val terakhir = server.tempat.single().kejadian.last().getJSONObject("isi")
        assertEquals("setelan:usaha", terakhir.getString("kunci"))
        assertEquals(awal, terakhir.getJSONObject("data").getLong("batas_rp"))
    }

    @Test fun hargaJualSelaluTerpisahDariMenuDanPenjualan() = runBlocking {
        val hp = Hp(server)
        val u = hp.berisi()
        u.daftar.tambahMenu("Es jeruk", Kelompok.NON_KOPI, 10_000)
        hp.masuk()
        hp.kirim(u)
        val kejadian = server.tempat.single().kejadian
        assertEquals(2, kejadian.count { it.getString("jenis") == "harga_jual" })
        kejadian.filter { it.getString("jenis") in setOf("menu", "resep", "penjualan") }.forEach { assertFalse("\"harga\"" in it.toString(), it.toString()) }
        // Catatan milik cabang membawa cabangnya; menu dan resep berlaku untuk semua.
        kejadian.forEach { assertEquals(it.getString("jenis") in IsiCadangan.BERSAMA, it.isNull("cabang_id"), it.toString()) }
    }

    @Test fun hpYangSudahBerisiTidakPernahDigantiTanpaDipilih() = runBlocking {
        val lama = Hp(server)
        lama.berisi().let { lama.masuk(); lama.kirim(it) }
        lama.tinggalkan()

        val hp = Hp(server)
        val u = hp.usaha()
        u.setup.nama = "Warung Baru"
        u.daftar.tambahMenu("Nasi uduk", Kelompok.MAKANAN, 12_000)
        val milikku = u.untukCadangan()
        hp.masuk()
        assertEquals(HasilSambung.MEMILIH, hp.cadangan.setelahMasuk(milikku))
        val ada = hp.cadangan.pilihan.single()
        assertEquals("Kedai Teduh", ada.nama)
        assertNotNull(ada.terakhir)
        val sudah = jumlahKirim()
        hp.kirim(u)
        assertEquals(sudah, jumlahKirim())
        assertEquals(milikku, hp.usaha().untukCadangan())

        assertTrue(hp.cadangan.pakaiHpIni(milikku))
        hp.kirim(u)
        assertEquals(setOf("Kedai Teduh", "Warung Baru"), server.tempat.map { it.nama }.toSet())
        assertEquals(milikku, hp.usaha().untukCadangan())

        // Cadangan lama masih bisa diambil sesudahnya.
        assertNull(hp.cadangan.kembalikan(ada))
        assertEquals("Kedai Teduh", hp.usaha().setup.nama)
    }

    @Test fun pengambilanYangGagalTidakMengubahIsiHp() = runBlocking {
        val lama = Hp(server)
        lama.berisi().let { lama.masuk(); lama.kirim(it) }
        lama.tinggalkan()
        val hp = Hp(server)
        hp.masuk()
        server.putus = true
        val u = hp.usaha()
        assertEquals(HasilSambung.TERTUNDA, hp.cadangan.setelahMasuk(u.untukCadangan()))
        assertEquals(KeadaanCadangan.MENUNGGU, hp.cadangan.keadaan)
        assertFalse(hp.usaha().untukCadangan().milikSendiri)
        server.putus = false
        // Dicoba di belakang: cadangan lama ditawarkan, tidak langsung menggantikan.
        hp.kirim(u)
        assertEquals(KeadaanCadangan.MEMILIH, hp.cadangan.keadaan)
        assertEquals(0, hp.cadangan.dikembalikan)
    }

    @Test fun sesiDiperbaruiSendiriDanBerhentiBilaDitolak() = runBlocking {
        val hp = Hp(server)
        val u = hp.berisi()
        hp.masuk()
        hp.kirim(u)
        assertEquals(0, server.panggilan.count { it == "token" })
        hp.kini = hp.kini.plusSeconds(7200)
        u.setelan.batasRp = 50_000
        hp.kirim(u)
        assertEquals(KeadaanCadangan.BERES, hp.cadangan.keadaan)
        assertEquals(1, server.panggilan.count { it == "token" })

        // Tanpa internet, sesinya tidak dianggap berakhir.
        hp.kini = hp.kini.plusSeconds(7200)
        u.setelan.batasRp = 75_000
        server.putus = true
        hp.kirim(u)
        assertTrue(hp.cadangan.akun.masuk)
        assertEquals(KeadaanCadangan.MENUNGGU, hp.cadangan.keadaan)

        server.putus = false
        server.sesiMati = true
        hp.kirim(u)
        assertFalse(hp.cadangan.akun.masuk)
        assertTrue(hp.cadangan.akun.terputus)

        // Masuk lagi dengan akun yang sama melanjutkan tempat yang sama.
        server.sesiMati = false
        hp.masuk()
        assertEquals(HasilSambung.DICADANGKAN, hp.cadangan.setelahMasuk(u.untukCadangan()))
        hp.kirim(u)
        assertEquals(1, server.tempat.size)
        assertEquals(KeadaanCadangan.BERES, hp.cadangan.keadaan)
    }

    @Test fun keluarBerlakuTanpaInternetDanAkunLainTidakMemakaiTempatnya() = runBlocking {
        val hp = Hp(server)
        val u = hp.berisi()
        hp.masuk()
        hp.kirim(u)
        server.putus = true
        hp.cadangan.keluar()
        assertFalse(hp.cadangan.akun.masuk)
        assertNull(hp.cadangan.akun.email)
        val sudah = server.panggilan.size
        hp.kirim(u)
        assertEquals(sudah, server.panggilan.size)

        server.putus = false
        server.orang = "20000000-0000-0000-0000-000000000000"
        val milikOrangLain = server.tempat.toList()
        server.tempat.clear()
        hp.masuk()
        assertNull(hp.cadangan.terakhir)
        hp.kirim(u)
        assertTrue(server.tempat.single().id != milikOrangLain.single().id)
        assertEquals(u.untukCadangan().butir().size, server.tempat.single().kejadian.size)
    }

    @Test fun hpKosongTidakMembuatTempatDiServer() = runBlocking {
        val hp = Hp(server)
        hp.masuk()
        hp.kirim(hp.usaha())
        assertEquals(0, server.tempat.size)
        assertEquals(KeadaanCadangan.BERES, hp.cadangan.keadaan)
    }

    @Test fun galatServerMenjadiKalimatYangTepat() = runBlocking {
        fun g(kode: Int, sebutan: String = "") = Jawaban(kode, """{"code":$kode,"error_code":"$sebutan"}""").gangguan()
        assertEquals(Gangguan.KODE, Hp(server).cadangan.akun.periksaKode("nama@contoh.id", "000000"))
        assertEquals(Gangguan.SAMBUNGAN, Jawaban(0, "").gangguan())
        assertEquals(Gangguan.SERING, g(429, "over_email_send_rate_limit"))
        assertEquals(Gangguan.EMAIL, g(400, "email_address_invalid"))
        assertEquals(Gangguan.SERVER, Jawaban(502, "<html>").gangguan())
        assertNull(Jawaban(204, "").gangguan())
    }

    @Test fun kodeDiambilDariKetikanMaupunKalimat() {
        assertEquals("123", ambilKode("123", "12"))
        assertEquals("12", ambilKode("12", "123"))
        assertEquals("123456", ambilKode("1234567", "123456"))
        assertEquals("654321", ambilKode("Kode masuk Kloply: 654 321. Berlaku 10 menit."))
        assertEquals("654321", ambilKode("654-321"))
        assertEquals("654321", ambilKode("12654321", "12"))
        assertEquals("", ambilKode("belum ada"))
        listOf("nama@gmail.com", " nama@kedai.co.id ").forEach { assertTrue(emailLengkap(it), it) }
        listOf("", "nama", "nama@", "nama@gmail", "nama@gmail.", "na ma@gmail.com").forEach { assertFalse(emailLengkap(it), it) }
    }

    @Test fun sambunganHttpMembacaJawabanGagalDanTerputus() = runBlocking {
        val soket = ServerSocket(0)
        var diterima = ""
        val jawab = thread {
            soket.accept().use { s ->
                val baca = s.getInputStream().bufferedReader()
                val kepala = generateSequence { baca.readLine()?.takeIf { it.isNotEmpty() } }.toList()
                val panjang = kepala.first { it.startsWith("Content-Length", true) }.substringAfter(':').trim().toInt()
                diterima = kepala.joinToString("\n") + "\n" + CharArray(panjang).also { baca.read(it) }.concatToString()
                val isi = """{"error_code":"otp_expired"}"""
                s.getOutputStream().write("HTTP/1.1 403 Forbidden\r\nContent-Length: ${isi.length}\r\nConnection: close\r\n\r\n$isi".toByteArray())
            }
        }
        val http = SambunganHttp("http://localhost:${soket.localPort}", "kunci-uji")
        val j = http.minta("POST", "/auth/v1/verify", """{"a":1}""", "tanda-uji")
        jawab.join(5000)
        soket.close()
        assertEquals(Jawaban(403, """{"error_code":"otp_expired"}"""), j)
        assertTrue(diterima.startsWith("POST /auth/v1/verify"))
        listOf("apikey: kunci-uji", "Authorization: Bearer tanda-uji", """{"a":1}""").forEach { assertTrue(it in diterima, diterima) }
        assertEquals(0, http.minta("GET", "/", null, null).kode)
    }
}
