package app.kloply

import android.app.Activity
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import app.kloply.mesin.Berbayar
import app.kloply.mesin.CatatanPaket
import app.kloply.mesin.Hak
import app.kloply.mesin.KabarPaket
import app.kloply.mesin.NilaiBahan
import app.kloply.mesin.Paket
import app.kloply.mesin.StatusLangganan
import app.kloply.mesin.terpantau
import app.kloply.mesin.urutNilai
import java.security.MessageDigest
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeParseException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Harga dari Google Play. Tidak pernah ditulis di kode. */
sealed interface HargaToko {
    data object Memuat : HargaToko

    data object Gagal : HargaToko

    /** Kosong bila produknya belum dijual. */
    data class Ada(val isi: List<Penawaran>) : HargaToko {
        fun cari(paket: Paket, tahunan: Boolean) = isi.find { it.paket == paket && it.tahunan == tahunan }
    }
}

/**
 * Paket yang berlaku di HP ini. Sumbernya masa coba yang dihitung aplikasi, langganan di Google Play, dan langganan yang
 * dicatat server untuk usahanya. Yang terakhir diketahui disimpan, jadi tetap jalan tanpa internet.
 */
class Langganan(
    private val simpanan: SimpananDraf,
    private val toko: Toko?,
    /** Null bila aplikasinya dirakit tanpa server. */
    private val cadangan: Cadangan? = null,
    val zona: ZoneId = ZoneId.systemDefault(),
    private val jam: () -> Instant = Instant::now,
) {
    private var isi by mutableStateOf(simpanan.baca())
    private val antre = Mutex()
    val catatan: CatatanPaket by derivedStateOf { CatatanPaket.dari(isi) }

    /** Tidak pernah mundur, walau jam HP-nya dimundurkan. */
    var kini: Instant by mutableStateOf(CatatanPaket.dari(isi).waktu(jam()))
        private set

    /** HP kepala cabang mengikuti paket pemiliknya, dan batasnya dijaga server. Di sini tidak ada yang dibatasi atau dijual [D] (P19). */
    val kepala: Boolean get() = cadangan?.peran == Peran.KEPALA
    val hak: Hak by derivedStateOf { if (kepala) Hak.TERBUKA else catatan.hak(kini) }

    /** Yang berlaku atau yang bermasalah; null bila gratis atau masih masa coba. */
    val berbayar: Berbayar? get() = catatan.langganan(kini)
    val cobaSampai: LocalDate? get() = catatan.cobaSampai?.atZone(zona)?.toLocalDate()
    val hariIni: LocalDate by derivedStateOf { kini.atZone(zona).toLocalDate() }

    /** Hari terlama yang ditampilkan. Null: semuanya. */
    val sejak: LocalDate? by derivedStateOf { hak.riwayatSejak(hariIni) }

    var harga: HargaToko by mutableStateOf(HargaToko.Memuat)
        private set

    /** Kabar untuk Beranda, selama belum ditutup pengguna. */
    val kabar: KabarPaket? get() = if (kepala) null else catatan.kabar(kini)?.takeIf { it.name !in tertutup }
    private val tertutup get() = isi["tertutup"].orEmpty().split(',')

    private fun tulis(vararg baru: Pair<String, String?>) {
        val jadi = isi.toMutableMap()
        baru.forEach { (k, v) -> if (v == null) jadi.remove(k) else jadi[k] = v }
        if (jadi == isi) return
        isi = jadi
        simpanan.tulis(jadi)
    }

    private fun catat(c: CatatanPaket) {
        val d = c.data()
        tulis(*KUNCI.map { it to d[it] }.toTypedArray())
    }

    fun lihatJam() {
        kini = catatan.waktu(jam())
        catat(catatan.copy(terlihat = kini))
    }

    /** Masa coba dihitung sejak ditekan, tanpa kartu. Hasilnya hari terakhirnya. */
    fun mulaiCoba(): LocalDate? {
        lihatJam()
        if (!catatan.bolehCoba) return null
        catat(catatan.copy(coba = kini))
        return cobaSampai
    }

    fun tutupKabar(k: KabarPaket) = tulis("tertutup" to (tertutup + k.name).filter { it.isNotEmpty() }.distinct().joinToString(","))

    suspend fun ambilHarga() {
        if (harga !is HargaToko.Ada) harga = HargaToko.Memuat
        harga = toko?.penawaran()?.let { HargaToko.Ada(it) } ?: if (toko == null) HargaToko.Ada(emptyList()) else HargaToko.Gagal
    }

    suspend fun beli(layar: Activity, p: Penawaran): HasilBeli {
        val toko = toko ?: return HasilBeli.TIDAK_ADA
        val lama = toko.pembelian()?.firstOrNull { it.status in BERJALAN }
        val akun = cadangan?.akun?.takeIf { it.masuk }?.orang
        val usaha = cadangan?.usahaId
        val hasil = toko.beli(layar, p, if (akun != null && usaha != null) Identitas(sidik(akun), usaha) else null, lama)
        if (hasil == HasilBeli.BERHASIL || hasil == HasilBeli.MENUNGGU) selaraskan(pindah = true)
        return hasil
    }

    /**
     * Mencocokkan dengan Google Play dan server. [pindah]: pengguna sendiri yang memintanya, jadi langganan yang tercatat untuk
     * usaha lain di akun yang sama dipindahkan ke usaha ini. False bila Google Play tidak bisa ditanya.
     */
    suspend fun selaraskan(pindah: Boolean = false): Boolean = antre.withLock {
        lihatJam()
        if (kepala) return@withLock true
        val beli = toko?.pembelian()?.filter { sidik(it.token) !in ditolak }
        if (beli != null) {
            catatPlay(beli)
            beli.filter { it.status != StatusLangganan.TERTUNDA }.forEach { laporkan(it, pindah) }
        }
        bacaServer()
        if (catatan.kabar(kini) != KabarPaket.BAYAR) tulis("tertutup" to isi["tertutup"]?.split(',')?.minus(KabarPaket.BAYAR.name)?.joinToString(","))
        beli != null
    }

    /** Berjalan selama aplikasinya terbuka: saat dibuka, setelah masuk akun, lalu setiap jam. */
    suspend fun ikuti() = snapshotFlow { cadangan?.akun?.orang.takeIf { cadangan?.akun?.masuk == true } to cadangan?.usahaId }.collectLatest {
        while (true) {
            selaraskan()
            delay(JEDA_PERIKSA)
        }
    }

    private val ditolak get() = isi["ditolak"].orEmpty().split(',')

    private fun catatPlay(beli: List<Pembelian>) {
        val p = beli.map { Berbayar(it.paket, it.status, null, kini) }.maxWithOrNull(compareBy({ it.berlaku(kini) }, { it.paket }))
        // Yang dulu ada dan sekarang tidak: sudah habis.
        catat(catatan.copy(play = p ?: catatan.play?.copy(status = StatusLangganan.HABIS)))
    }

    /** Server memeriksa tokennya ke Google dan mengakuinya. Tanpa akun atau tanpa server, HP ini sendiri yang mengakui [D]. */
    private suspend fun laporkan(p: Pembelian, pindah: Boolean) {
        val akun = cadangan?.akun?.takeIf { it.masuk }
        val usaha = cadangan?.usahaId
        var sendiri = akun == null || usaha == null || kini >= p.saat + TUNGGU_SERVER
        if (akun != null && usaha != null) {
            val tanda = sidik("${p.token}|${akun.orang}|$usaha")
            if (p.diakui && !pindah && isi["terkirim"] == tanda) return
            val minta = JSONObject().put("usaha", usaha).put("purchaseToken", p.token)
            if (pindah) minta.put("pindah", true)
            val j = akun.panggil("POST", "/functions/v1/langganan-periksa", minta.toString())
            val jawab = j.objek()
            when {
                j.beres && jawab != null -> {
                    jawab.optJSONObject("langganan")?.let(::catatServer)
                    tulis("terkirim" to tanda)
                    if (jawab.optBoolean("diakui")) return
                }
                // Google tidak mengenal tokennya, jadi bukan pembelian sungguhan.
                jawab?.optString("galat") in PALSU -> {
                    tulis("ditolak" to (ditolak + sidik(p.token)).filter { it.isNotEmpty() }.joinToString(","))
                    catat(catatan.copy(play = catatan.play?.copy(status = StatusLangganan.HABIS)))
                    return
                }
                // Tercatat untuk akun Kloply lain. Yang membayar tetap akun Google Play di HP ini.
                jawab?.optString("galat") == "akun_lain" -> sendiri = true
            }
        }
        if (!p.diakui && sendiri) toko?.akui(p)
    }

    private suspend fun bacaServer() {
        val akun = cadangan?.akun ?: return
        if (!akun.masuk) {
            // Keluar dari akun: langganan usahanya ikut dilepas. Sesi yang diakhiri server tidak dianggap keluar.
            if (!akun.terputus && catatan.server != null) catat(catatan.copy(server = null))
            return
        }
        val coba = catatan.coba
        if (coba != null && isi["coba_akun"] != akun.orang) {
            val j = akun.panggil("POST", "/rest/v1/rpc/uji_mulai", JSONObject().put("mulai", coba.toString()).toString())
            val sampai = if (j.beres) saat(j.isi.trim().trim('"')) else null
            if (sampai != null) {
                catat(catatan.cocokkanCoba(sampai))
                tulis("coba_akun" to akun.orang)
            }
        }
        val usaha = cadangan?.usahaId ?: return
        val j = akun.panggil("POST", "/rest/v1/rpc/langganan_baca", JSONObject().put("usaha", usaha).toString())
        if (j.beres) (baris(j.isi) ?: return).let(::catatServer)
    }

    private fun catatServer(o: JSONObject) {
        val paket = Paket.entries.find { it.kode == o.optString("paket") && it != Paket.GRATIS }
        val status = StatusLangganan.entries.find { it.kode == o.optString("keadaan") }
        val baru = if (paket != null && status != null) Berbayar(paket, status, saat(o.optString("berakhir")), kini)
        else catatan.server?.copy(status = StatusLangganan.HABIS)
        val coba = saat(o.optString("uji_sampai"))
        catat((if (coba == null) catatan else catatan.cocokkanCoba(coba)).copy(server = baru))
    }

    private companion object {
        val KUNCI = listOf("coba", "terlihat", "play", "server")
        val BERJALAN = setOf(StatusLangganan.AKTIF, StatusLangganan.TENGGANG, StatusLangganan.BERHENTI)
        val PALSU = setOf("token_tidak_dikenal", "produk_tidak_dikenal")
        const val JEDA_PERIKSA = 3_600_000L // [D]

        /** Server diberi waktu sehari untuk mengakui; batas dari Google tiga hari [D]. */
        val TUNGGU_SERVER: Duration = Duration.ofDays(1)
    }
}

internal fun sidik(teks: String): String =
    MessageDigest.getInstance("SHA-256").digest(teks.toByteArray()).joinToString("") { "%02x".format(it) }

private fun saat(teks: String?): Instant? = try {
    teks?.takeIf { it.isNotEmpty() && it != "null" }?.let { OffsetDateTime.parse(it).toInstant() }
} catch (_: DateTimeParseException) {
    null
}

/** Fungsi yang menjawab satu baris bisa sampai sebagai daftar atau langsung sebagai isinya. */
private fun baris(isi: String): JSONObject? = try {
    if (isi.trimStart().startsWith("[")) JSONArray(isi).optJSONObject(0) else JSONObject(isi)
} catch (_: JSONException) {
    null
}

/** Bahan yang dipantau di paket ini. Yang tidak terpilih hanya tidak dihitung; datanya tidak pernah diubah atau dihapus. */
class Pantauan(val langganan: Langganan, private val daftar: DaftarMenu, private val buku: BukuCatatan, private val tambahan: BukuTambahan) {
    /** Bahan yang dipilih untuk tetap dipantau di paket Gratis. Null: belum memilih. */
    val pilihan: List<String>? get() = tambahan.dipantau?.isi

    fun pilih(bahan: List<String>?) {
        if (bahan == null) tambahan.dipantau?.let(tambahan::hapus) else tambahan.simpan(Dipantau(tambahan.sekarang(), bahan))
    }

    /** Semua bahan yang dihitung beserta belanjanya selama riwayat yang tampil, dari yang terbesar. */
    val nilai: List<NilaiBahan> by derivedStateOf {
        val sejak = Hak(Paket.GRATIS).riwayatSejak(langganan.hariIni)!!.atStartOfDay(langganan.zona).toInstant()
        val belanja = buku.isi.filter { it.jenis == JenisCatatan.BELANJA && it.saat >= sejak }.groupBy { kunciNama(it.nama) }
            .mapValues { (_, l) -> l.sumOf { it.nilaiRp ?: 0L }.toDouble() }
        val semua = daftar.bahanDihitung.map { NilaiBahan(it.id, belanja[kunciNama(it.nama)] ?: 0.0, daftar.hargaKemasan(it) ?: 0.0) }
        val urut = urutNilai(semua).withIndex().associate { (i, id) -> id to i }
        semua.sortedBy { urut[it.id] }
    }

    /** Null: semuanya dipantau. */
    val dipantau: Set<String>? by derivedStateOf {
        val batas = langganan.hak.batasBahan
        if (batas == null || daftar.bahanDihitung.size <= batas) null else terpantau(nilai.map { it.id }, batas, pilihan)
    }
    val terkunci: Int get() = dipantau?.let { daftar.bahanDihitung.size - it.size } ?: 0

    /** Bahan berikutnya melebihi batas paketnya. */
    val penuh: Boolean get() = langganan.hak.batasBahan?.let { (dipantau?.size ?: daftar.bahanDihitung.size) >= it } == true

    /** Nama setiap bahan, untuk daftar pilihannya. */
    fun namaBahan(): Map<String, String> = daftar.bahan.associate { it.id to it.nama }

    /** Pilihan bawaannya disimpan sejak pertama dipakai, supaya daftarnya tidak berubah sendiri setiap ada belanja baru. */
    fun tetapkan() {
        val p = dipantau
        if (p != null && pilihan.isNullOrEmpty()) pilih(nilai.map { it.id }.filter { it in p })
    }

    /** Bahan yang baru ditambahkan pengguna di tab Hitung ikut dipantau. */
    fun tambah(id: String) {
        val p = pilihan ?: return
        if (id !in p) pilih(p.filter { x -> daftar.bahanDihitung.any { it.id == x } } + id)
    }
}
