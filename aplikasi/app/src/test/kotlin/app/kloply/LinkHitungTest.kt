package app.kloply

import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import app.kloply.layar.pesanLink
import app.kloply.mesin.Bahasa
import app.kloply.mesin.bahasa
import app.kloply.tema.TemaKloply
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val ALAMAT = "https://hitung.contoh.id"

/** Meniru server/relay/001_relay.sql. Aturan aslinya diuji di server/relay/tes.sql dan lewat [LinkHitungTest.halamanDanAplikasiSalingMengerti]. */
internal class RelayTiruan(var kini: Instant) : Sambungan {
    class Titipan(val token: String, val pemilik: String, val tugas: String, val dibuat: Instant) {
        val hasil = linkedMapOf<String, Pair<String, Instant>>()
    }

    val titipan = mutableListOf<Titipan>()

    /** Semua isi yang pernah sampai di server. */
    val terlihat = mutableListOf<String>()
    var putus = false
    var tolak: Int? = null

    override suspend fun minta(metode: String, jalur: String, isi: String?, token: String?): Jawaban {
        if (putus) return Jawaban(0, "")
        tolak?.let { return Jawaban(it, "{}") }
        terlihat += isi!!
        val o = JSONObject(isi)
        return when (jalur.removePrefix("/rest/v1/rpc/")) {
            "relay_buat" -> {
                titipan += Titipan(o.getString("token"), o.getString("token_pemilik"), o.getString("tugas"), kini)
                Jawaban(200, "\"${kini.plusSeconds(12 * 3600).atOffset(ZoneOffset.UTC)}\"")
            }
            "relay_ambil" -> Jawaban(
                200,
                JSONArray(
                    titipan.filter { it.pemilik == o.getString("token_pemilik") }.flatMap { t ->
                        t.hasil.map { (p, h) -> JSONObject().put("pengirim", p).put("hasil", h.first).put("dikirim", h.second.atOffset(ZoneOffset.UTC).toString()) }
                    },
                ).toString(),
            )
            "relay_hapus" -> Jawaban(200, titipan.removeAll { it.pemilik == o.getString("token_pemilik") }.toString())
            else -> Jawaban(404, "{}")
        }
    }

    /** Seperti halaman karyawan: hanya memakai isi linknya. False bila linknya sudah tidak ada. */
    fun kirim(tautan: String, pengirim: String, nama: String, jumlah: List<Double?>, jeda: Long = 0, versiLain: String? = null): Boolean {
        val rahasia = tautan.substringAfter('#')
        val t = titipan.find { it.token == rahasia.take(32) } ?: return false
        val isi = versiLain ?: JSONObject().put("versi", 1).put("nama", nama).put("jeda", jeda)
            .put("jumlah", JSONArray(jumlah.map { it ?: JSONObject.NULL })).toString()
        t.hasil[pengirim] = SandiLink.rapat(rahasia.drop(32), "hasil", isi) to kini
        return true
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class LinkHitungTest {
    @get:Rule val aturan = aturanLayar()

    private val konteks get() = RuntimeEnvironment.getApplication()
    private val zona = ZoneId.of("Asia/Makassar")

    // Jumat 18 Des 2026, 21.30 WITA.
    private val relay = RelayTiruan(Instant.parse("2026-12-18T13:30:00Z"))
    private val simpanan get() = DrafHp(konteks, "link")
    private val bahan = HitungUji.hitungan
    private val jumat = LocalDate.of(2026, 12, 18)

    private fun link(server: Sambungan = relay) = LinkHitung(server, ALAMAT, simpanan) { relay.kini }

    private fun LinkHitung.dibuat() = apply { runBlocking { assertNull(buat("Kedai Teduh", bahan)) } }

    private fun LinkHitung.tautan() = tautan(aktif!!)

    /** Semua bahan sama dengan hitungan lalu, kecuali yang disebut. */
    private fun jumlah(vararg beda: Pair<Int, Double?>) = bahan.mapIndexed { i, b -> if (beda.any { it.first == i }) beda.first { it.first == i }.second else b.hitunganLalu }

    private fun usaha(link: LinkHitung?): Usaha {
        val basis = BasisData(konteks)
        val buku = BukuCatatan(basis) { relay.kini }
        val jual = BukuPenjualan(basis, DrafHp(konteks), zona) { relay.kini }
        val daftar = DaftarMenu(basis, buku, jual::pernah)
        val setup = SetupAwal(DrafHp(konteks, "setup")).apply {
            kenal = true
            jenis = JenisUsaha.KOPI
            nama = "Kedai Teduh"
            jam = LocalTime.of(21, 30)
            pasangContoh(daftar)
            selesai = true
        }
        val riwayat = BukuHitungan(basis, zona, { setup.jam }) { relay.kini }
        return Usaha(
            HitunganStok(SimpananHp(konteks)) { bahan }, buku, daftar, jual, riwayat, setup, Setelan(DrafHp(konteks, "setelan")), link = link,
        )
    }

    @Test fun hanyaIsiTersandiYangSampaiDiServer() = runBlocking {
        val l = link().dibuat()
        val aktif = l.aktif!!
        assertEquals("$ALAMAT/#${aktif.token}${aktif.kunci}", l.tautan())
        relay.kirim(l.tautan(), "a", "Dimas", jumlah())
        l.ambil()
        l.lepas()
        l.bersihkan()
        val semua = relay.terlihat.joinToString()
        listOf(aktif.kunci, "Kedai", "Susu", "kotak", "Dimas").forEach { assertFalse(it in semua, it) }

        // Karyawan melihat bahannya, tetapi bukan angka hitungan lalu.
        assertTrue(relay.titipan.isEmpty())
        val tugas = JSONObject(SandiLink.buka(aktif.kunci, "tugas", JSONObject(relay.terlihat.first()).getString("tugas"))!!)
        assertEquals("Kedai Teduh", tugas.getString("usaha"))
        val susu = tugas.getJSONArray("bahan").getJSONObject(0)
        assertEquals(setOf("nama", "kemasan", "isi", "tempat", "wajar", "sedikit"), susu.keys().asSequence().toSet())
        assertEquals(listOf(22.5, 1.88), listOf("wajar", "sedikit").map(susu::getDouble))
        assertNull(SandiLink.buka(aktif.kunci, "hasil", JSONObject(relay.terlihat.first()).getString("tugas")))
        assertNull(SandiLink.buka(SandiLink.baru(), "tugas", JSONObject(relay.terlihat.first()).getString("tugas")))
        assertNull(SandiLink.buka(aktif.kunci, "tugas", "bukan base64!"))
    }

    @Test fun kartuWhatsAppBergantian() {
        val l = link().dibuat()
        val a = l.aktif!!
        assertEquals(listOf("1", "2", "3", "1"), List(4) { l.bagikan(a).removePrefix("$ALAMAT/").substringBefore('#') })
        bahasa = Bahasa.EN
        assertEquals("4", l.tautan(a).removePrefix("$ALAMAT/").substringBefore('#'))
        bahasa = Bahasa.AR
        assertEquals("25", l.tautan(a).removePrefix("$ALAMAT/").substringBefore('#'))
        bahasa = Bahasa.ID
        // Urutannya diingat setelah aplikasinya ditutup dan setelah linknya diganti.
        assertEquals("$ALAMAT/2#${a.token}${a.kunci}", link().bagikan(a))
        assertTrue(link().dibuat().let { it.bagikan(it.aktif!!) }.startsWith("$ALAMAT/3#"))
    }

    @Test fun kirimanTetapAdaSetelahAplikasinyaDitutup() = runBlocking {
        val awal = link().dibuat()
        relay.kini += java.time.Duration.ofMinutes(20)
        relay.kirim(awal.tautan(), "a", "  Dimas\n\u200B Saputra ", jumlah(1 to null), jeda = 300_000)
        awal.ambil()
        val lagi = link()
        assertEquals(awal.aktif, lagi.aktif)
        assertEquals(awal.kiriman, lagi.kiriman)
        val k = lagi.kiriman.single()
        assertEquals("Dimas Saputra", k.nama)
        assertNull(k.jumlah[1])
        // Lima menit sebelum terkirim, menurut jam server.
        assertEquals(Instant.parse("2026-12-18T13:45:00Z"), k.saat)
        // Mengambil tidak menghapus: karyawan masih bisa membetulkan, dan perbaikannya menggantikan kiriman lamanya.
        assertTrue(relay.kirim(awal.tautan(), "a", "Dimas", jumlah(1 to 2.0)))
        lagi.ambil()
        assertEquals(2.0, lagi.kiriman.single().jumlah[1])
        // Sinyal putus atau server menolak tidak menghilangkan yang sudah ada.
        relay.putus = true
        lagi.ambil()
        relay.putus = false
        relay.tolak = 503
        lagi.ambil()
        assertEquals(1, lagi.kiriman.size)
    }

    @Test fun kirimanRusakDiabaikan() = runBlocking {
        val l = link().dibuat()
        relay.kirim(l.tautan(), "a", "Pendek", listOf(1.0))
        relay.kirim(l.tautan(), "b", "Minus", jumlah(0 to -1.0))
        relay.kirim(l.tautan(), "c", "Besar", jumlah(0 to 1e12))
        relay.kirim(l.tautan(), "d", "", emptyList(), versiLain = "bukan json")
        relay.kirim(l.tautan(), "e", "", emptyList(), versiLain = """{"versi":1,"jumlah":["x"]}""")
        relay.titipan.single().hasil["f"] = "bukan sandi" to relay.kini
        l.ambil()
        assertTrue(l.kiriman.isEmpty())
        // Jeda yang tidak masuk akal tidak memindahkan hitungan ke sebelum linknya dibuat.
        relay.kirim(l.tautan(), "g", "Rina", jumlah(), jeda = Long.MAX_VALUE)
        l.ambil()
        assertEquals(l.aktif!!.dibuat, l.kiriman.single().saat)
    }

    @Test fun pembatalanTanpaSinyalMenyusul() = runBlocking {
        val l = link().dibuat()
        val tautan = l.tautan()
        relay.putus = true
        assertFalse(l.batalkan())
        assertNull(l.aktif)
        assertFalse(l.berlaku)
        relay.putus = false
        val lagi = link()
        assertNull(lagi.aktif)
        lagi.bersihkan()
        assertFalse(relay.kirim(tautan, "a", "Dimas", jumlah()))

        // Yang sudah masuk tetap menunggu disetujui.
        lagi.dibuat()
        relay.kirim(lagi.tautan(), "a", "Dimas", jumlah())
        lagi.ambil()
        assertTrue(lagi.batalkan())
        assertFalse(lagi.berlaku)
        assertEquals("Dimas", lagi.kiriman.single().nama)
        assertTrue(relay.titipan.isEmpty())
    }

    @Test fun linkBaruMenggantikanYangLamaHanyaBilaJadi() = runBlocking {
        val l = link().dibuat()
        val lama = l.tautan()
        relay.kirim(lama, "a", "Dimas", jumlah())
        l.ambil()
        relay.putus = true
        assertEquals(Gangguan.SAMBUNGAN, l.buat("Kedai Teduh", bahan))
        assertEquals(lama, l.tautan())
        assertEquals(1, l.kiriman.size)
        relay.putus = false
        relay.tolak = 429
        assertEquals(Gangguan.SERING, l.buat("Kedai Teduh", bahan))
        relay.tolak = null
        l.dibuat()
        assertTrue(l.kiriman.isEmpty())
        l.bersihkan()
        assertFalse(relay.kirim(lama, "a", "Dimas", jumlah()))
        assertTrue(relay.kirim(l.tautan(), "a", "Dimas", jumlah()))
    }

    @Test fun lewatSehariTanpaIsiLinknyaDilupakan() = runBlocking {
        val l = link().dibuat()
        relay.kini += java.time.Duration.ofHours(13)
        l.ambil()
        assertFalse(l.berlaku)
        // Hitungan yang terlambat dikirim masih diterima.
        assertNotNull(l.aktif)
        relay.kini += java.time.Duration.ofHours(12)
        l.ambil()
        assertNull(l.aktif)
    }

    @Test fun mengurungkanPersetujuan() = runBlocking {
        val l = link().dibuat()
        relay.kirim(l.tautan(), "a", "Dimas", jumlah())
        l.ambil()
        val lama = l.lepas()!!
        assertNull(l.aktif)
        l.kembalikan(lama)
        assertTrue(l.berlaku)
        l.bersihkan()
        assertEquals(1, relay.titipan.size)

        // Servernya sudah telanjur menghapus: hitungannya kembali, linknya tidak.
        val lagi = l.lepas()!!
        l.bersihkan()
        l.kembalikan(lagi)
        assertFalse(l.berlaku)
        assertEquals("Dimas", l.kiriman.single().nama)
    }

    @Test fun gantiIsiHpMelupakanLink() = runBlocking {
        val l = link().dibuat()
        relay.kirim(l.tautan(), "a", "Dimas", jumlah())
        l.ambil()
        LinkHitung.lupakan(simpanan)
        val lagi = link()
        assertNull(lagi.aktif)
        assertTrue(lagi.kiriman.isEmpty())
        lagi.bersihkan()
        assertTrue(relay.titipan.isEmpty())
        LinkHitung.lupakan(simpanan)
        assertTrue(simpanan.baca().isEmpty())
    }

    @Test fun duaOrangHanyaMemilihYangBerbeda() {
        val dimas = KirimanLink("a", "Dimas", jumlah(0 to 6.0, 1 to null, 2 to null), Instant.parse("2026-12-18T13:42:00Z"))
        val rina = KirimanLink("b", "Rina", jumlah(0 to 7.0, 2 to null, 3 to null), Instant.parse("2026-12-18T13:55:00Z"))
        val aktif = LinkAktif("t", "p", "k", relay.kini, relay.kini, bahan)
        val p = PilihanLink(aktif, listOf(dimas, rina))
        assertEquals(listOf(0), p.beda)
        assertEquals(bahan.size - 1, p.terisi(emptyMap()))
        assertEquals(1, p.belumDipilih(emptyMap()))
        val hasil = p.hasil(mapOf(0 to PilihAngka.Dari(0)))
        assertEquals(listOf("Dimas", "Rina"), hasil.oleh)
        assertEquals(bahan.size - 1, hasil.isi.size)
        fun isi(i: Int) = hasil.isi.single { it.bahan == bahan[i] }
        assertEquals(6.0, isi(0).jumlah)
        assertEquals(dimas.saat, isi(0).saat)
        // Yang dihitung satu orang saja langsung dipakai.
        assertEquals(rina.saat, isi(1).saat)
        assertEquals(dimas.saat, isi(3).saat)
        assertTrue(hasil.isi.none { it.bahan == bahan[2] })
        assertTrue(hasil.dibetulkan.isEmpty())

        // Masing-masing menghitung sebagian; yang belum dihitung diisi pemilik; dan yang salah ketik dibetulkan.
        val pilih = mapOf(0 to PilihAngka.Dijumlah, 2 to PilihAngka.Ditulis(4.5), 3 to PilihAngka.Ditulis(1.0))
        assertEquals(0, p.belumDipilih(pilih))
        assertEquals(bahan.size, p.terisi(pilih))
        val betul = p.hasil(pilih)
        assertEquals(listOf(13.0, 4.5, 1.0), listOf(0, 2, 3).map { i -> betul.isi.single { it.bahan == bahan[i] }.jumlah })
        assertEquals(mapOf(bahan[3].id to bahan[3].hitunganLalu), betul.dibetulkan)
        assertEquals(listOf("Dimas", "Rina"), betul.oleh)
    }

    @Test fun namaTersimpanDanBisaDihapus() {
        val basis = BasisData(konteks)
        // HP yang memakai versi sebelum link hitung.
        basis.writableDatabase.run {
            turunkan(6)
            execSQL("INSERT INTO hitungan VALUES('lama', '2026-12-11', 1)")
        }
        basis.close()
        val riwayat = BukuHitungan(BasisData(konteks), zona) { relay.kini }
        assertEquals(emptyList(), riwayat.isi.single().oleh)
        val isi = listOf(Terhitung(bahan[0], 6.0, relay.kini.minusSeconds(600)))
        riwayat.setujui(HasilLink(isi, listOf("Rina", "Dimas")), jumat)
        val lagi = BukuHitungan(BasisData(konteks), zona) { relay.kini }
        assertEquals(listOf("Rina", "Dimas"), lagi.terakhir!!.oleh)
        assertEquals(relay.kini.minusSeconds(600), lagi.terakhir!!.saat)
        assertEquals(listOf("Dimas", "Rina"), lagi.nama)
        lagi.hapusNama("Rina")
        assertEquals(listOf("Dimas"), BukuHitungan(BasisData(konteks), zona) { relay.kini }.nama)
        // Batas yang sama: angkanya diganti, hitungannya tetap satu.
        lagi.setujui(HasilLink(listOf(Terhitung(bahan[0], 5.0, relay.kini), Terhitung(bahan[1], 2.0, relay.kini)), listOf("Budi")), jumat)
        assertEquals(2, lagi.isi.size)
        assertEquals(listOf(5.0, 2.0), lagi.terakhir!!.isi.map { it.jumlah })
        assertEquals(listOf("Dimas", "Budi"), lagi.terakhir!!.oleh)
    }

    /** Link dari aplikasi diisi oleh kode halaman karyawan yang sebenarnya, lewat PostgREST dan SQL relay sungguhan. */
    @Test fun halamanDanAplikasiSalingMengerti() = runBlocking {
        val alamat = System.getenv("KLOPLY_UJI_SERVER")
        assumeTrue("Hanya dijalankan oleh relay.yml", !alamat.isNullOrEmpty())
        val http = SambunganHttp(alamat!!, "uji")
        val server = object : Sambungan {
            override suspend fun minta(metode: String, jalur: String, isi: String?, token: String?) = http.minta(metode, jalur.removePrefix("/rest/v1"), isi, token)
        }
        fun isi(l: LinkHitung, nama: String, jumlah: String): List<String> {
            val p = ProcessBuilder("node", File("../../web/uji/isi.mjs").path, alamat, l.tautan(), nama, jumlah).redirectErrorStream(true).start()
            val keluar = p.inputStream.bufferedReader().readText()
            assertTrue(p.waitFor(30, TimeUnit.SECONDS) && p.exitValue() == 0, keluar)
            return keluar.trim().lines()
        }
        val l = LinkHitung(server, ALAMAT, simpanan)
        assertNull(l.buat("Kedai \"Teduh\" & Kopi", bahan.take(3)))
        assertTrue(l.berlaku)
        val (tugas, jawab) = isi(l, "Dimas Ñ", "[2.25,null,0]")
        assertEquals("terima", jawab)
        assertEquals("Kedai \"Teduh\" & Kopi", JSONObject(tugas).getString("usaha"))
        assertEquals("Susu kental manis putih 490\u00A0gram", JSONObject(tugas).getJSONArray("bahan").getJSONObject(1).getString("nama"))
        l.ambil()
        assertEquals("Dimas Ñ" to listOf(2.25, null, 0.0), l.kiriman.single().let { it.nama to it.jumlah })
        isi(l, "", "[3,1,0]")
        l.ambil()
        assertEquals(2, l.kiriman.size)
        val lama = l.tautan()
        assertTrue(l.batalkan())
        val p = ProcessBuilder("node", File("../../web/uji/isi.mjs").path, alamat, lama, "x", "[1,1,1]").redirectErrorStream(true).start()
        assertTrue("mati" in p.inputStream.bufferedReader().readText())
    }

    // ---------- Layar ----------

    private fun buka(u: Usaha, gelap: Boolean = false) = aturan.setContent { TemaKloply(gelap) { AlurUtama(u) } }

    private fun ketuk(teks: String) = aturan.onAllNodes(hasText(teks)).onLast().performClick()

    private fun keTab(nama: String) = aturan.onNodeWithContentDescription(nama).performClick()

    private fun gulir(teks: String) = aturan.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(teks))

    private fun potret(nama: String) { aturan.terbaca(nama); aturan.onAllNodes(isRoot()).onLast().captureRoboImage("build/tangkapan/$nama.png") }

    @Test @Config(qualifiers = "w360dp-h1100dp-xhdpi")
    fun dariBagikanSampaiDisetujui() {
        val l = link()
        val u = usaha(l)
        buka(u)
        keTab("Hitung")
        ketuk("Bagikan link hitung")
        // Membuka lembarnya saja belum membuat link.
        assertTrue(relay.terlihat.isEmpty())
        aturan.waitForIdle()
        aturan.terbaca("link-bagikan")
        captureScreenRoboImage("build/tangkapan/link-bagikan.png")
        ketuk("Kirim ke WA")
        aturan.waitForIdle()
        val pilih = shadowOf(konteks).nextStartedActivity
        assertEquals(Intent.ACTION_CHOOSER, pilih.action)
        val kirim = pilih.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        assertNull(kirim.`package`)
        val pesan = kirim.getStringExtra(Intent.EXTRA_TEXT)!!
        assertEquals(pesanLink(konteks.resources, "Kedai Teduh", l.aktif!!, l.tautan(), zona), pesan)
        assertTrue(l.tautan() in pesan.lines())
        assertTrue(l.tautan().startsWith("$ALAMAT/1#"))
        aturan.onNodeWithText("Link hitung aktif").assertIsDisplayed()
        aturan.onNodeWithText("Sampai Sab 19\u00A0Des, 09.30\u00A0WITA").assertIsDisplayed()
        aturan.terbaca("link-aktif")
        aturan.onRoot().captureRoboImage("build/tangkapan/link-aktif.png")

        // Dibagikan lagi: hitungan yang sama, bukan link baru; hanya kartunya yang berganti.
        ketuk("Bagikan lagi link hitung")
        ketuk("Salin link")
        aturan.waitForIdle()
        assertEquals(1, relay.titipan.size)
        val papan = konteks.getSystemService(ClipboardManager::class.java).primaryClip!!
        assertEquals(l.tautan(), papan.getItemAt(0).text.toString())
        assertTrue(l.tautan().startsWith("$ALAMAT/2#"))
        assertTrue(papan.description.extras.getBoolean("android.content.extra.IS_SENSITIVE"))

        relay.kini += java.time.Duration.ofMinutes(20)
        relay.kirim(l.tautan(), "a", "Dimas", jumlah(4 to 30.0, 13 to null), jeda = 60_000)
        runBlocking { l.ambil() }
        aturan.onNodeWithText("Hitungan Dimas").assertIsDisplayed()
        aturan.onNodeWithText("Menunggu disetujui · 14 bahan").assertIsDisplayed()
        aturan.terbaca("link-menunggu")
        aturan.onRoot().captureRoboImage("build/tangkapan/link-menunggu.png")
        keTab("Beranda")
        aturan.onNodeWithContentDescription("Pemberitahuan, ada yang menunggu").assertIsDisplayed()
        aturan.terbaca("link-beranda")
        aturan.onRoot().captureRoboImage("build/tangkapan/link-beranda.png")
        ketuk("Hitungan Dimas")
        aturan.onNodeWithText("Dihitung Jum 18\u00A0Des, 21.49\u00A0WITA lewat link, tanpa melihat hitungan lalu.\n1 bahan belum dihitung dan tidak dianggap 0.").assertIsDisplayed()
        aturan.onNodeWithText("Jauh dari hitungan lalu, 7\u00A0botol. Mungkin salah ketik.", substring = true).assertIsDisplayed()
        aturan.terbaca("setuju")
        aturan.onRoot().captureRoboImage("build/tangkapan/setuju.png")

        // Karyawan membetulkan angkanya tepat sebelum disetujui: yang lama tidak ikut disetujui.
        relay.kirim(l.tautan(), "a", "Dimas", jumlah(4 to 3.0))
        ketuk("Setujui hitungan")
        aturan.waitForIdle()
        assertTrue(u.riwayat.isi.isEmpty())
        aturan.onNodeWithText("Angkanya baru diperbarui dari HP karyawan. Cek lagi, ya.").assertIsDisplayed()
        aturan.terbaca("setuju-diperbarui")
        aturan.onRoot().captureRoboImage("build/tangkapan/setuju-diperbarui.png")

        // Salah ketik dibetulkan tanpa meminta karyawan menghitung ulang.
        val asli = l.kiriman.single().jumlah[0]!!
        aturan.onNodeWithText(bahan[0].nama).performScrollTo().performClick()
        aturan.waitForIdle()
        aturan.onNode(hasSetTextAction()).performTextReplacement("5,5")
        aturan.waitForIdle()
        aturan.terbaca("setuju-betulkan")
        captureScreenRoboImage("build/tangkapan/setuju-betulkan.png")
        ketuk("Pakai angka ini")
        aturan.waitForIdle()
        aturan.onNodeWithText("Kamu betulkan dari", substring = true).assertIsDisplayed()
        aturan.terbaca("setuju-dibetulkan")
        aturan.onRoot().captureRoboImage("build/tangkapan/setuju-dibetulkan.png")
        ketuk("Setujui hitungan")
        aturan.waitForIdle()
        val h = u.riwayat.terakhir!!
        assertEquals(jumat, h.sampai)
        assertEquals(3.0, h.isi.single { it.nama == "Gula aren cair" }.jumlah)
        assertEquals(5.5, h.isi.single { it.bahanId == bahan[0].id }.jumlah)
        u.tambahan.perubahan.single().let { assertEquals(listOf(asli, 5.5), listOf(it.lama.jumlah, it.baru!!.jumlah)) }
        assertEquals(listOf("Dimas"), h.oleh)
        assertTrue(relay.titipan.isEmpty())
        aturan.onNodeWithText("Hitungan Dimas disetujui").assertIsDisplayed()
        ketuk("Urungkan")
        aturan.waitForIdle()
        assertTrue(u.riwayat.isi.isEmpty())
        assertTrue(u.tambahan.perubahan.isEmpty())
        aturan.onNodeWithText("Hitungan Dimas").assertIsDisplayed()
        aturan.onNodeWithText("Link hitung aktif").assertDoesNotExist()
    }

    @Test @Config(qualifiers = "w360dp-h1300dp-xhdpi")
    fun duaHitunganDipilihPemilik() {
        val l = link().dibuat()
        relay.kirim(l.tautan(), "a", "Dimas", jumlah(0 to 6.0, 4 to 7.0))
        relay.kini += java.time.Duration.ofMinutes(13)
        relay.kirim(l.tautan(), "b", "Rina", jumlah(0 to 6.5, 4 to 9.0, 5 to null))
        runBlocking { l.ambil() }
        val u = usaha(l)
        buka(u)
        keTab("Hitung")
        aturan.onNodeWithText("Dari Dimas dan Rina. Pilih yang dipakai.").assertIsDisplayed()
        ketuk("Ada 2 hitungan")
        ketuk("Setujui hitungan")
        assertTrue(u.riwayat.isi.isEmpty())
        aturan.onNodeWithText("Pilih dulu angka untuk 2 bahan").assertIsDisplayed()
        aturan.terbaca("setuju-dua")
        aturan.onRoot().captureRoboImage("build/tangkapan/setuju-dua.png")
        ketuk("Dimas")
        // Masing-masing menghitung sebagian: angkanya dijumlahkan.
        ketuk("Dijumlah: 16\u00A0botol")
        ketuk("Rina: 9\u00A0botol")
        ketuk("Dijumlah: 16\u00A0botol")
        aturan.terbaca("setuju-dua-dipilih")
        aturan.onRoot().captureRoboImage("build/tangkapan/setuju-dua-dipilih.png")
        ketuk("Setujui hitungan")
        aturan.waitForIdle()
        val h = u.riwayat.terakhir!!
        assertEquals(listOf(6.0, 16.0), listOf(0, 4).map { i -> h.isi.single { it.bahanId == bahan[i].id }.jumlah })
        assertEquals(bahan.size, h.isi.size)
        aturan.onNodeWithText("Hitungan Dimas dan Rina disetujui").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w360dp-h1100dp-xhdpi")
    fun mintaHitungUlangMembuatLinkBaru() {
        val l = link().dibuat()
        val lama = l.tautan()
        relay.kirim(lama, "a", "", jumlah())
        runBlocking { l.ambil() }
        val u = usaha(l)
        buka(u, gelap = true)
        ketuk("Hitungan karyawan")
        aturan.terbaca("setuju-gelap")
        aturan.onRoot().captureRoboImage("build/tangkapan/setuju-gelap.png")
        ketuk("Minta hitung ulang")
        relay.putus = true
        ketuk("Salin link")
        aturan.waitForIdle()
        aturan.onNodeWithText("Tidak ada koneksi internet. Link hitung butuh internet untuk dibuat. Coba lagi saat ada sinyal.").assertIsDisplayed()
        aturan.waitForIdle()
        aturan.terbaca("link-ulang-putus")
        captureScreenRoboImage("build/tangkapan/link-ulang-putus.png")
        assertEquals(1, l.kiriman.size)
        relay.putus = false
        ketuk("Salin link")
        aturan.waitForIdle()
        assertTrue(l.kiriman.isEmpty())
        assertFalse(lama == l.tautan())
        aturan.onNodeWithText("Link hitung aktif").assertIsDisplayed()
        ketuk("Batalkan")
        aturan.waitForIdle()
        aturan.terbaca("link-batal")
        captureScreenRoboImage("build/tangkapan/link-batal.png")
        ketuk("Batalkan link")
        aturan.waitForIdle()
        aturan.onNodeWithText("Link hitung aktif").assertDoesNotExist()
        aturan.onNodeWithText("Link sudah tidak berlaku").assertIsDisplayed()
        aturan.onNodeWithText("Bagikan link hitung").assertIsDisplayed()
    }

    @Test fun namaDihapusDariLainnya() {
        val u = usaha(null)
        u.riwayat.setujui(HasilLink(bahan.map { Terhitung(it, 2.0, relay.kini) }, listOf("Dimas", "Rina")), jumat)
        buka(u)
        keTab("Hitung")
        gulir("15 bahan · penjualan sampai 18\u00A0Des\nDihitung Dimas dan Rina")
        aturan.onNodeWithText("Bagikan link hitung").assertDoesNotExist()
        potret("link-riwayat")
        keTab("Lainnya")
        aturan.onNodeWithText("Nama panggilan karyawan").performScrollTo()
        ketuk("Nama panggilan karyawan")
        aturan.waitForIdle()
        aturan.terbaca("link-panggilan")
        captureScreenRoboImage("build/tangkapan/link-panggilan.png")
        aturan.onNodeWithContentDescription("Hapus nama Rina").performClick()
        aturan.waitForIdle()
        assertEquals(listOf("Dimas"), u.riwayat.nama)
        aturan.onNodeWithText("Nama Rina dihapus").assertIsDisplayed()
        ketuk("Urungkan")
        aturan.waitForIdle()
        assertEquals(listOf("Dimas", "Rina"), u.riwayat.nama)
    }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi", fontScale = 2f)
    fun potretSetujuHurufBesar() {
        val l = link().dibuat()
        relay.kirim(l.tautan(), "a", "Dimas", jumlah(0 to 6.0))
        relay.kirim(l.tautan(), "b", "Dimas", jumlah(0 to 60.0))
        runBlocking { l.ambil() }
        buka(usaha(l))
        keTab("Hitung")
        gulir("Ada 2 hitungan")
        ketuk("Ada 2 hitungan")
        aturan.onNodeWithText("Dimas 2: 60\u00A0kotak").performScrollTo().performClick()
        potret("setuju-320-huruf-200")
        assertTrue(aturan.onNodeWithText("Dimas 2: 60\u00A0kotak").fetchSemanticsNode().config[SemanticsProperties.Selected])
    }
}
