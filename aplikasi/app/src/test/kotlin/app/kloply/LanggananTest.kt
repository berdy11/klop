package app.kloply

import android.app.Activity
import app.kloply.mesin.Hak
import app.kloply.mesin.KabarPaket
import app.kloply.mesin.Paket
import app.kloply.mesin.StatusLangganan
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Google Play tiruan. Harganya contoh; yang tampil di aplikasi selalu dari Google Play. */
internal class TokoTiruan(var adaUsaha: Boolean = true) : Toko {
    var putus = false
    var punya = listOf<Pembelian>()
    var hasil = HasilBeli.BERHASIL
    val diakui = mutableListOf<String>()
    var dibeli: Penawaran? = null
    var untuk: Identitas? = null
    var lama: Pembelian? = null
    var belumDijual = false

    override suspend fun penawaran(): List<Penawaran>? = when {
        putus -> null
        belumDijual -> emptyList()
        else -> listOf(
            Penawaran(Paket.PRO, false, "Rp39.000", 39_000_000_000), Penawaran(Paket.PRO, true, "Rp349.000", 349_000_000_000),
            Penawaran(Paket.USAHA, false, "Rp89.000", 89_000_000_000), Penawaran(Paket.USAHA, true, "Rp799.000", 799_000_000_000),
        ).filter { adaUsaha || it.paket != Paket.USAHA }
    }

    override suspend fun pembelian(): List<Pembelian>? = if (putus) null else punya

    override suspend fun beli(layar: Activity, p: Penawaran, untuk: Identitas?, lama: Pembelian?): HasilBeli {
        dibeli = p
        this.untuk = untuk
        this.lama = lama
        if (hasil == HasilBeli.BERHASIL) punya = listOf(Pembelian("token-baru", p.paket, StatusLangganan.AKTIF, false, KINI))
        if (hasil == HasilBeli.MENUNGGU) punya = listOf(Pembelian("token-baru", p.paket, StatusLangganan.TERTUNDA, false, KINI))
        return hasil
    }

    override suspend fun akui(p: Pembelian): Boolean {
        diakui += p.token
        punya = punya.map { if (it.token == p.token) it.copy(diakui = true) else it }
        return true
    }

    companion object { val KINI: Instant = Instant.parse("2026-12-18T13:30:00Z") }
}

internal class SimpananDrafUji(awal: Map<String, String> = emptyMap()) : SimpananDraf {
    var isi = awal
    override fun baca() = isi
    override fun tulis(isi: Map<String, String>) { this.isi = isi }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LanggananTest {
    private val zona = ZoneId.of("Asia/Makassar")
    private val konteks get() = RuntimeEnvironment.getApplication()
    private var kini = TokoTiruan.KINI
    private val toko = TokoTiruan()
    private val simpanan = SimpananDrafUji()

    /** Bentuk jawabannya mengikuti server/usaha/003_batas_dan_langganan.sql dan server/langganan di cabang server-langganan. */
    private inner class Server : Sambungan {
        val minta = mutableListOf<Pair<String, JSONObject>>()
        var baca = """[{"berlaku":false,"paket":"gratis","keadaan":"gratis","berakhir":null,"batas_cabang":1,"cabang_aktif":[],"uji_sampai":null,"produk":null,"paket_dasar":null}]"""
        var periksa = Jawaban(404, """{"code":"NOT_FOUND","message":"Requested function was not found"}""")
        var uji = "\"2027-01-01T13:30:00+00:00\""

        override suspend fun minta(metode: String, jalur: String, isi: String?, token: String?): Jawaban {
            val nama = jalur.substringAfterLast('/')
            minta += nama to JSONObject(isi ?: "{}")
            return when (nama) {
                "langganan_baca" -> Jawaban(200, baca)
                "uji_mulai" -> Jawaban(200, uji)
                "langganan-periksa" -> periksa
                else -> Jawaban(204, "")
            }
        }

        fun banyak(nama: String) = minta.count { it.first == nama }
    }

    private val server = Server()

    private fun cadangan(masuk: Boolean = true): Cadangan {
        val sampai = (kini.epochSecond + 9_999_999).toString()
        val akun = if (masuk) mapOf("akses" to "a", "segar" to "s", "sampai" to sampai, "orang" to "orang-1", "email" to "nama@contoh.id") else emptyMap()
        return Cadangan(
            Akun(server, SimpananDrafUji(akun)) { kini }, SimpananDrafUji(mapOf("orang" to "orang-1", "usaha" to "usaha-1", "siap" to "1")),
            BasisData(konteks), SimpananDrafUji(), Setelan(SimpananDrafUji()), jam = { kini },
        )
    }

    /** Dibuat lagi dari simpanan yang sama, seperti saat aplikasinya dibuka lagi. */
    private fun buka(c: Cadangan? = null) = Langganan(simpanan, toko, c, zona) { kini }

    private fun maju(hari: Long) { kini += Duration.ofDays(hari) }

    private fun beli(l: Langganan, paket: Paket = Paket.PRO) = runBlocking {
        l.beli(Robolectric.buildActivity(Activity::class.java).get(), toko.penawaran()!!.first { it.paket == paket })
    }

    @Test fun cobaLaluHabisWalauJamDimundurkan() {
        val l = buka()
        assertEquals(Hak(Paket.GRATIS), l.hak)
        assertEquals(LocalDate.of(2027, 1, 1), l.mulaiCoba())
        assertTrue(l.hak.coba)
        maju(13)
        assertEquals(KabarPaket.AKAN_HABIS, buka().kabar)
        buka().tutupKabar(KabarPaket.AKAN_HABIS)
        assertNull(buka().kabar)
        maju(1)
        buka().lihatJam()
        assertEquals(KabarPaket.HABIS, buka().kabar)
        // Jam HP dimundurkan, lalu aplikasinya dibuka lagi.
        maju(-10)
        assertEquals(Hak(Paket.GRATIS), buka().hak)
        assertNull(buka().mulaiCoba())
    }

    @Test fun beliTanpaAkunLangsungTerbukaDanDiakui() {
        val l = buka()
        assertEquals(HasilBeli.BERHASIL, beli(l))
        assertEquals(Paket.PRO, l.hak.paket)
        assertFalse(l.hak.coba)
        assertEquals(listOf("token-baru"), toko.diakui)
        assertNull(toko.untuk)
        // Tanpa internet, tetap terbuka beberapa hari sejak terakhir diperiksa.
        toko.putus = true
        maju(6)
        assertEquals(false, runBlocking { buka().selaraskan() })
        assertEquals(Paket.PRO, buka().hak.paket)
        maju(2)
        assertEquals(Paket.GRATIS, buka().hak.paket)
        toko.putus = false
        runBlocking { buka().selaraskan() }
        assertEquals(Paket.PRO, buka().hak.paket)
    }

    @Test fun pembayaranYangBelumMasukTidakMembukaApaPun() {
        toko.hasil = HasilBeli.MENUNGGU
        val l = buka()
        beli(l)
        assertEquals(Paket.GRATIS, l.hak.paket)
        assertEquals(StatusLangganan.TERTUNDA, l.berbayar?.status)
        assertEquals(emptyList(), toko.diakui)
        toko.punya = toko.punya.map { it.copy(status = StatusLangganan.AKTIF) }
        runBlocking { l.selaraskan() }
        assertEquals(Paket.PRO, l.hak.paket)
        assertEquals(listOf("token-baru"), toko.diakui)
    }

    @Test fun batalDanGagalTidakMengubahApaPun() {
        listOf(HasilBeli.BATAL, HasilBeli.SAMBUNGAN, HasilBeli.GAGAL).forEach {
            toko.hasil = it
            val l = buka()
            assertEquals(it, beli(l))
            assertEquals(Hak(Paket.GRATIS), l.hak)
            assertTrue(l.catatan.bolehCoba)
        }
    }

    @Test fun langgananBerakhirKembaliKeGratis() {
        val l = buka()
        beli(l)
        toko.punya = toko.punya.map { it.copy(status = StatusLangganan.BERHENTI) }
        runBlocking { l.selaraskan() }
        assertEquals(Paket.PRO, l.hak.paket)
        toko.punya = emptyList()
        runBlocking { l.selaraskan() }
        assertEquals(Hak(Paket.GRATIS), l.hak)
        assertNull(l.berbayar)
        assertFalse(l.catatan.bolehCoba)
    }

    @Test fun naikPaketMenyebutLanggananLama() {
        val l = buka()
        beli(l)
        beli(l, Paket.USAHA)
        assertEquals("token-baru", toko.lama?.token)
        assertEquals(Paket.USAHA, l.hak.paket)
    }

    @Test fun serverMemeriksaDanMengakui() {
        server.periksa = Jawaban(
            200,
            """{"hasil":"tersimpan","diakui":true,"langganan":{"berlaku":true,"paket":"pro","keadaan":"aktif","berakhir":"2027-01-18T13:30:00+00:00","batas_cabang":1,"cabang_aktif":["c"],"uji_sampai":null,"produk":"kloply_pro","paket_dasar":"monthly"}}""",
        )
        server.baca = """[{"berlaku":true,"paket":"pro","keadaan":"aktif","berakhir":"2027-01-18T13:30:00+00:00","uji_sampai":null}]"""
        val l = buka(cadangan())
        beli(l)
        assertEquals(sidik("orang-1"), toko.untuk?.akun)
        assertEquals("usaha-1", toko.untuk?.usaha)
        val kiriman = server.minta.last { it.first == "langganan-periksa" }.second
        assertEquals("usaha-1", kiriman.getString("usaha"))
        assertEquals("token-baru", kiriman.getString("purchaseToken"))
        assertTrue(kiriman.getBoolean("pindah"))
        assertEquals(emptyList(), toko.diakui)
        assertEquals(Instant.parse("2027-01-18T13:30:00Z"), l.catatan.server?.sampai)
        // Setelah diakui, token yang sama tidak dikirim berulang.
        toko.punya = toko.punya.map { it.copy(diakui = true) }
        val kini = server.banyak("langganan-periksa")
        runBlocking { l.selaraskan(); l.selaraskan() }
        assertEquals(kini, server.banyak("langganan-periksa"))
    }

    @Test fun serverBelumTerpasangHpYangMengakuiSetelahSehari() {
        val l = buka(cadangan())
        beli(l)
        assertEquals(Paket.PRO, l.hak.paket)
        assertEquals(emptyList(), toko.diakui)
        maju(1)
        runBlocking { l.selaraskan() }
        assertEquals(listOf("token-baru"), toko.diakui)
    }

    @Test fun tokenYangTidakDikenalGoogleDitolak() {
        server.periksa = Jawaban(404, """{"galat":"token_tidak_dikenal"}""")
        val l = buka(cadangan())
        beli(l)
        assertEquals(Paket.GRATIS, l.hak.paket)
        maju(2)
        runBlocking { l.selaraskan() }
        assertEquals(Paket.GRATIS, l.hak.paket)
        assertEquals(emptyList(), toko.diakui)
    }

    @Test fun langgananUsahaDiHpKeduaDanSetelahKeluar() {
        server.baca = """[{"berlaku":true,"paket":"usaha","keadaan":"berhenti","berakhir":"2026-12-28T13:30:00+00:00","uji_sampai":"2026-12-20T13:30:00+00:00"}]"""
        val c = cadangan()
        val l = buka(c)
        runBlocking { l.selaraskan() }
        assertEquals(Paket.USAHA, l.hak.paket)
        assertEquals(StatusLangganan.BERHENTI, l.berbayar?.status)
        assertEquals(LocalDate.of(2026, 12, 20), l.cobaSampai)
        runBlocking { c.keluar(); l.selaraskan() }
        assertNull(l.catatan.server)
        assertTrue(l.hak.coba)
    }

    @Test fun kepalaCabangTidakDibatasiAtauDitawari() {
        val sampai = (kini.epochSecond + 9_999_999).toString()
        val akun = mapOf("akses" to "a", "segar" to "s", "sampai" to sampai, "orang" to "orang-2", "email" to "kepala@contoh.id")
        val l = buka(
            Cadangan(
                Akun(server, SimpananDrafUji(akun)) { kini }, SimpananDrafUji(mapOf("orang" to "orang-2", "usaha" to "usaha-1", "cabang" to "c1", "cabangku" to "c2", "siap" to "1")),
                BasisData(konteks), SimpananDrafUji(), Setelan(SimpananDrafUji()), jam = { kini },
            ),
        )
        runBlocking { l.selaraskan() }
        assertEquals(Hak.TERBUKA, l.hak)
        assertNull(l.kabar)
        // Paket usahanya hanya bisa dibaca pemilik, jadi tidak ditanyakan.
        assertEquals(0, server.minta.size)
    }

    @Test fun masaCobaTercatatDiAkunSekaliSaja() {
        server.uji = "\"2026-12-21T13:30:00+00:00\""
        val l = buka(cadangan())
        l.mulaiCoba()
        runBlocking { l.selaraskan(); l.selaraskan() }
        assertEquals(1, server.banyak("uji_mulai"))
        // Akunnya sudah pernah mulai lebih awal, misalnya di HP lama.
        assertEquals(LocalDate.of(2026, 12, 21), l.cobaSampai)
    }

    @Test fun pembayaranGagalDikabarkanLagiBilaTerulang() {
        val l = buka()
        beli(l)
        toko.punya = toko.punya.map { it.copy(status = StatusLangganan.DITAHAN) }
        runBlocking { l.selaraskan() }
        assertEquals(Paket.GRATIS, l.hak.paket)
        assertEquals(KabarPaket.BAYAR, l.kabar)
        l.tutupKabar(KabarPaket.BAYAR)
        assertNull(l.kabar)
        toko.punya = toko.punya.map { it.copy(status = StatusLangganan.AKTIF) }
        runBlocking { l.selaraskan() }
        toko.punya = toko.punya.map { it.copy(status = StatusLangganan.DITAHAN) }
        runBlocking { l.selaraskan() }
        assertEquals(KabarPaket.BAYAR, l.kabar)
    }

    @Test fun hargaDariGooglePlay() = runBlocking {
        val l = buka()
        assertEquals(HargaToko.Memuat, l.harga)
        toko.putus = true
        l.ambilHarga()
        assertEquals(HargaToko.Gagal, l.harga)
        toko.putus = false
        l.ambilHarga()
        assertEquals("Rp349.000", (l.harga as HargaToko.Ada).cari(Paket.PRO, true)?.harga)
    }
}
