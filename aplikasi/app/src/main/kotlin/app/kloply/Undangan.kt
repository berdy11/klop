package app.kloply

import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.kloply.mesin.Bahasa
import app.kloply.mesin.bahasa
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener
import java.time.DateTimeException
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime

/** Isi jawaban server, atau kalimat tentang sebab gagalnya. */
sealed interface Hasil<out T> {
    data class Ada<T>(val isi: T) : Hasil<T>
    data class Gagal(@param:StringRes val teks: Int) : Hasil<Nothing>
}

/** Undangan yang dilihat calon kepala cabang sebelum menerimanya. */
data class IsiUndangan(
    val usaha: String,
    val cabang: String,
    /** Nama panggilan yang ditulis pemilik. */
    val panggilan: String,
    /** Terisi bila akunnya sudah menjadi kepala cabang, misalnya jawaban server yang lalu tidak pernah sampai. */
    val sudah: CabangDipegang? = null,
)

/** Cabang di usaha orang lain yang dipegang akun ini. Kedua id-nya id di server. */
data class CabangDipegang(val id: String, val usaha: String, val cabang: String, val namaCabang: String)

data class KepalaCabang(val orang: String, val panggilan: String, val masuk: Instant)

/** Undangan yang dibuat dari HP ini dan belum diterima. Kodenya diingat supaya bisa dikirim lagi. */
data class UndanganKeluar(val usaha: String, val kode: String, val panggilan: String, val sampai: Instant)

/** Halaman yang membuka aplikasi (web/hitung/join.html). Kodenya setelah tanda #, jadi tidak pernah terkirim ke server web. */
private const val ALAMAT_UNDANGAN = BuildConfig.HITUNG_ALAMAT + "/join"

/** Halamannya sama; angkanya hanya memilih bahasa kartunya di WhatsApp (web/kartu.txt). */
internal fun tautanUndangan(kode: String): String = "$ALAMAT_UNDANGAN${if (bahasa == Bahasa.ID) "" else "-${bahasa.ordinal + 1}"}#$kode"

private const val KODE = "([0-9a-fA-F]{32})(?![0-9a-zA-Z])"
private val KODE_LINK = Regex("join(?:-[0-9]{1,2})?[#/]$KODE")
private val KODE_SAJA = Regex("(?<![0-9a-zA-Z])$KODE")

/** Kode dari link, atau dari pesan WhatsApp yang ditempel utuh. Null bila tidak ada, misalnya karena linknya terpotong. */
fun ambilUndangan(teks: String): String? = (KODE_LINK.findAll(teks).lastOrNull() ?: KODE_SAJA.findAll(teks).lastOrNull())?.groupValues?.get(1)?.lowercase()

/**
 * Undangan yang datang dari luar: tombol di halaman undangan (kloply://join/KODE), atau pesannya yang dibagikan ke Kloply.
 * Kosong bila kodenya terpotong, supaya pengguna bisa menempel pesannya. Null bila bukan undangan.
 */
internal fun undanganDari(i: Intent): String? = when {
    i.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0 -> null
    i.action == Intent.ACTION_VIEW && i.data?.scheme == "kloply" -> i.data.toString().let { ambilUndangan(it).orEmpty() }
    i.action == Intent.ACTION_SEND -> i.getCharSequenceExtra(Intent.EXTRA_TEXT)?.let { KODE_LINK.find(it) }?.groupValues?.get(1)?.lowercase()
    else -> null
}

/** Sebab yang ditulis fungsi di server/usaha/001_usaha.sql, atau gangguan umum. Null bila berhasil. */
@StringRes
private fun Jawaban.sebab(): Int? = when (val g = gangguan()) {
    null -> null
    Gangguan.SERVER -> when (objek()?.optString("message")) {
        "undangan tidak berlaku" -> R.string.undang_lewat
        "sudah pemilik" -> R.string.undang_sendiri
        "cabang tidak ada", "bukan pemilik" -> R.string.undang_belum_siap
        else -> g.teks
    }
    else -> g.teks
}

private fun Jawaban.teks(): String? = try { if (beres) JSONTokener(isi).nextValue() as? String else null } catch (_: JSONException) { null }

private fun waktuServer(teks: String?): Instant? = try { teks?.let { OffsetDateTime.parse(it).toInstant() } } catch (_: DateTimeException) { null }

/** Yang dipegang akun ini, dari yang terakhir diterima. [gagal] terisi bila belum terbaca. */
private class Dipegang(val isi: List<CabangDipegang>, val gagal: Jawaban? = null)

private suspend fun Akun.cabangDipegang(): Dipegang {
    val j = panggil("GET", "/rest/v1/anggota?select=usaha_id,cabang_id&orang=eq.$orang&order=masuk.desc")
    val saya = j.larik() ?: return Dipegang(emptyList(), j)
    return Dipegang(
        saya.map { a ->
            val (id, cabang) = a.getString("usaha_id") to a.getString("cabang_id")
            val u = panggil("GET", "/rest/v1/usaha?select=nama&id=eq.$id")
            val c = panggil("GET", "/rest/v1/cabang?select=id,nama&usaha_id=eq.$id")
            val usaha = u.larik()?.firstOrNull() ?: return Dipegang(emptyList(), u)
            val nama = (c.larik() ?: return Dipegang(emptyList(), c)).find { it.getString("id") == cabang }?.getString("nama")
            CabangDipegang(id, usaha.getString("nama"), cabang, nama.orEmpty())
        },
    )
}

/** Mengundang dan mengeluarkan kepala cabang (untuk pemilik), serta melihat dan menerima undangan (server/usaha/README.md). */
class Undangan(private val cadangan: Cadangan, private val simpanan: SimpananDraf) {
    private val akun = cadangan.akun
    private var keluar by mutableStateOf(simpanan.baca().mapNotNull { (c, isi) -> bacaKeluar(isi)?.let { c to it } }.toMap())

    val masuk: Boolean get() = akun.masuk

    // ---------- Pemilik ----------

    /** Yang masih berlaku untuk cabang ini. */
    fun menunggu(cabang: String): UndanganKeluar? = keluar[cabang]?.takeIf { it.usaha == cadangan.usahaId && cadangan.jam() < it.sampai }

    private fun ingat(cabang: String, u: UndanganKeluar?) {
        keluar = if (u == null) keluar - cabang else keluar + (cabang to u)
        simpanan.tulis(
            keluar.mapValues { (_, k) ->
                JSONObject().put("usaha", k.usaha).put("kode", k.kode).put("panggilan", k.panggilan).put("sampai", k.sampai.toEpochMilli()).toString()
            },
        )
    }

    private fun tempat(usaha: String, cabang: String) = JSONObject().put("usaha", usaha).put("cabang", cadangan.idServer(cabang))

    /** Undangan baru untuk [cabang]; yang lama untuk cabang yang sama tidak berlaku lagi. Null berarti berhasil. */
    suspend fun buat(cabang: String, panggilan: String): Int? {
        val usaha = cadangan.usahaId ?: return if (akun.masuk) R.string.undang_belum_siap else R.string.ganggu_sesi
        val kode = SandiLink.baru()
        val j = akun.panggil("POST", "/rest/v1/rpc/undangan_buat", tempat(usaha, cabang).put("panggilan", panggilan).put("kode", kode).toString())
        j.sebab()?.let { return it }
        ingat(cabang, UndanganKeluar(usaha, kode, panggilan, waktuServer(j.teks()) ?: return R.string.ganggu_server))
        return null
    }

    suspend fun batalkan(cabang: String): Int? {
        val usaha = cadangan.usahaId ?: return R.string.ganggu_sesi
        akun.panggil("POST", "/rest/v1/rpc/undangan_batal", tempat(usaha, cabang).toString()).sebab()?.let { return it }
        ingat(cabang, null)
        return null
    }

    /** Kepala cabang ini sekarang. Undangan yang sudah diterima tidak menunggu lagi. */
    suspend fun kepala(cabang: String): Hasil<List<KepalaCabang>> {
        val usaha = cadangan.usahaId ?: return Hasil.Gagal(R.string.undang_belum_siap)
        val j = akun.panggil(
            "GET", "/rest/v1/anggota?select=orang,panggilan,masuk&usaha_id=eq.$usaha&cabang_id=eq.${cadangan.idServer(cabang)}&order=masuk",
        )
        val isi = j.larik() ?: return Hasil.Gagal(j.sebab() ?: R.string.ganggu_server)
        val daftar = isi.map { KepalaCabang(it.getString("orang"), it.getString("panggilan"), waktuServer(it.getString("masuk")) ?: cadangan.jam()) }
        val dikirim = keluar[cabang]?.let { it.sampai - UMUR }
        if (dikirim != null && daftar.any { it.masuk >= dikirim }) ingat(cabang, null)
        return Hasil.Ada(daftar)
    }

    /** Catatannya tetap ada; salinan di HP-nya dihapus saat HP itu tersambung. */
    suspend fun keluarkan(orang: String): Int? =
        akun.panggil("POST", "/rest/v1/rpc/anggota_keluar", JSONObject().put("usaha", cadangan.usahaId).put("orang", orang).toString()).sebab()

    // ---------- Calon kepala cabang ----------

    suspend fun lihat(kode: String): Hasil<IsiUndangan> {
        val j = akun.panggil("POST", "/rest/v1/rpc/undangan_lihat", JSONObject().put("kode", kode).toString())
        val isi = j.larik() ?: return Hasil.Gagal(j.sebab() ?: R.string.ganggu_server)
        isi.firstOrNull()?.let { return Hasil.Ada(IsiUndangan(it.getString("nama_usaha"), it.getString("nama_cabang"), it.getString("panggilan"))) }
        // Server tidak membedakan yang salah, yang lewat 3 hari, dan yang sudah dipakai, supaya kodenya tidak bisa ditebak-tebak.
        val dipegang = akun.cabangDipegang()
        return when {
            dipegang.gagal != null -> Hasil.Gagal(dipegang.gagal.sebab() ?: R.string.ganggu_server)
            dipegang.isi.isEmpty() -> Hasil.Gagal(R.string.undang_lewat)
            else -> dipegang.isi.first().let { Hasil.Ada(IsiUndangan(it.usaha, it.namaCabang, "", it)) }
        }
    }

    /** Menerima undangan. Catatannya baru diambil oleh [Cadangan.sambungAnggota]. */
    suspend fun terima(kode: String, u: IsiUndangan): Hasil<CabangDipegang> {
        u.sudah?.let { return Hasil.Ada(it) }
        val j = akun.panggil("POST", "/rest/v1/rpc/undangan_terima", JSONObject().put("kode", kode).toString())
        val salah = j.sebab()
        if (salah != null && salah != R.string.undang_lewat) return Hasil.Gagal(salah)
        val dipegang = akun.cabangDipegang()
        // Undangannya sudah terpakai, dan jawaban server sebelumnya bisa saja tidak pernah sampai ke HP ini.
        val ada = dipegang.isi.find { if (salah == null) it.id == j.teks() else it.usaha == u.usaha && it.namaCabang == u.cabang }
        return if (ada != null) Hasil.Ada(ada) else Hasil.Gagal(salah ?: dipegang.gagal?.sebab() ?: R.string.ganggu_server)
    }

    private companion object {
        /** Umur undangan di server/usaha/001_usaha.sql. */
        val UMUR: Duration = Duration.ofDays(3)

        fun bacaKeluar(isi: String): UndanganKeluar? = try {
            JSONObject(isi).run { UndanganKeluar(getString("usaha"), getString("kode"), getString("panggilan"), Instant.ofEpochMilli(getLong("sampai"))) }
        } catch (_: JSONException) {
            null
        }
    }
}
