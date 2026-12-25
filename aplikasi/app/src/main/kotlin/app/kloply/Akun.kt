package app.kloply

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONException
import org.json.JSONObject
import java.time.Instant

/** Sebab permintaan ke server tidak berhasil, dan yang bisa dilakukan pengguna. */
enum class Gangguan(@param:StringRes val teks: Int) {
    SAMBUNGAN(R.string.ganggu_sambungan),
    SERING(R.string.ganggu_sering),
    KODE(R.string.ganggu_kode),
    EMAIL(R.string.ganggu_email),
    EMAIL_DIPAKAI(R.string.ganggu_email_dipakai),
    SESI(R.string.ganggu_sesi),
    SERVER(R.string.ganggu_server),
}

/** Kode galat dari https://supabase.com/docs/guides/auth/debugging/error-codes (dibuka 24 Des 2026). */
internal fun Jawaban.gangguan(): Gangguan? = when {
    beres -> null
    kode == 0 || kode == 408 -> Gangguan.SAMBUNGAN
    kode == 429 -> Gangguan.SERING
    galat == "otp_expired" -> Gangguan.KODE
    galat == "email_exists" -> Gangguan.EMAIL_DIPAKAI
    galat == "email_address_invalid" || galat == "validation_failed" -> Gangguan.EMAIL
    kode == 401 -> Gangguan.SESI
    else -> Gangguan.SERVER
}

/**
 * Masuk dengan kode dari email (keputusan pemilik, 23 Des 2026). Tandanya disimpan di ruang pribadi aplikasi, sama
 * seperti catatan usahanya, dan tidak ikut cadangan Android (allowBackup mati).
 */
class Akun(private val sambungan: Sambungan, private val simpanan: SimpananDraf, private val jam: () -> Instant = Instant::now) {
    private var isi by mutableStateOf(simpanan.baca())
    private val antre = Mutex()

    val masuk: Boolean get() = isi["segar"] != null

    /** Sesinya diakhiri server, bukan oleh pengguna. */
    val terputus: Boolean get() = isi["terputus"] != null
    val email: String? get() = isi["email"]

    /** Id akun di server. Tetap diingat setelah keluar, supaya cadangan yang sama dilanjutkan saat masuk lagi. */
    val orang: String? get() = isi["orang"]

    private fun tulis(baru: Map<String, String>) {
        isi = baru
        simpanan.tulis(baru)
    }

    /** Akunnya dibuat otomatis saat kode pertama cocok, jadi daftar dan masuk memakai langkah yang sama. */
    suspend fun kirimKode(email: String): Gangguan? =
        sambungan.minta("POST", "/auth/v1/otp", JSONObject().put("email", email).put("create_user", true).toString()).gangguan()

    suspend fun periksaKode(email: String, kode: String): Gangguan? {
        val j = sambungan.minta(
            "POST", "/auth/v1/verify", JSONObject().put("type", "email").put("email", email).put("token", kode).toString(),
        )
        return j.gangguan() ?: if (terima(j)) null else Gangguan.SERVER
    }

    /** Kodenya dikirim ke alamat baru dan alamat lama. Emailnya baru berganti setelah keduanya dicocokkan. */
    suspend fun mintaGantiEmail(baru: String): Gangguan? = panggil("PUT", "/auth/v1/user", JSONObject().put("email", baru).toString()).gangguan()

    /**
     * Null berarti kodenya cocok. Setelah kode pertama, server hanya menjawab "lanjutkan dengan email satunya"; setelah kode
     * terakhir, tanda masuknya diperbarui dan [email] berganti (github.com/supabase/auth, internal/api/verify.go, dibuka 26 Des 2026).
     */
    suspend fun periksaGantiEmail(alamat: String, kode: String): Gangguan? {
        val j = sambungan.minta(
            "POST", "/auth/v1/verify", JSONObject().put("type", "email_change").put("email", alamat).put("token", kode).toString(),
        )
        j.gangguan()?.let { return it }
        terima(j)
        return null
    }

    private fun terima(j: Jawaban): Boolean {
        val o = j.objek() ?: return false
        val akses = o.optString("access_token")
        val segar = o.optString("refresh_token")
        val orang = o.optJSONObject("user") ?: return false
        if (akses.isEmpty() || segar.isEmpty()) return false
        val sampai = jam().epochSecond + o.optLong("expires_in", 3600)
        tulis(mapOf("akses" to akses, "segar" to segar, "sampai" to sampai.toString(), "orang" to orang.optString("id"), "email" to orang.optString("email")))
        return true
    }

    /** Permintaan atas nama pengguna. 401 berarti ia harus masuk lagi. */
    suspend fun panggil(metode: String, jalur: String, isi: String? = null): Jawaban {
        val akses = akses(null) ?: return tanpaAkses()
        val j = sambungan.minta(metode, jalur, isi, akses)
        if (j.kode != 401) return j
        // Jam HP yang salah bisa membuat tanda lama disangka masih berlaku.
        return sambungan.minta(metode, jalur, isi, akses(akses) ?: return tanpaAkses())
    }

    private fun tanpaAkses() = Jawaban(if (masuk) 0 else 401, "")

    /** Tanda penyegar hanya sekali pakai, jadi permintaannya diantrekan satu per satu. */
    private suspend fun akses(ditolak: String?): String? = antre.withLock {
        val segar = isi["segar"] ?: return null
        val ada = isi["akses"]
        if (ada != null && ada != ditolak && jam().epochSecond < (isi["sampai"]?.toLongOrNull() ?: 0) - 60) return ada
        val j = sambungan.minta("POST", "/auth/v1/token?grant_type=refresh_token", JSONObject().put("refresh_token", segar).toString())
        // Pengguna bisa saja keluar saat jawabannya ditunggu.
        if (isi["segar"] != segar) return null
        if (j.beres) return if (terima(j)) isi["akses"] else null
        if (j.kode in 400..499 && j.kode != 408 && j.kode != 429) tulis(isi - TANDA + ("terputus" to "1"))
        null
    }

    /** Selalu berhasil di HP ini, juga tanpa internet. */
    suspend fun keluar() {
        val akses = isi["akses"]
        tulis(isi.filterKeys { it == "orang" })
        if (akses != null) sambungan.minta("POST", "/auth/v1/logout?scope=local", "{}", akses)
    }

    /** Menghapus akun dan semua datanya di server. Catatan di HP ini tidak disentuh. */
    suspend fun hapus(): Gangguan? {
        panggil("POST", "/rest/v1/rpc/akun_hapus", "{}").gangguan()?.let { return it }
        tulis(emptyMap())
        return null
    }

    private companion object { val TANDA = setOf("akses", "segar", "sampai") }
}

internal fun Jawaban.objek(): JSONObject? = try { JSONObject(isi) } catch (_: JSONException) { null }

/** Kode di dalam sebuah kalimat, dengan atau tanpa spasi dan tanda hubung (butir 60). */
private val KODE = Regex("""(?<!\d)\d(?:[\s-]?\d){5}(?!\d)""")

/** Isi kotak kode setelah [baru] diketik atau ditempel di atas [lama]. */
fun ambilKode(baru: String, lama: String = ""): String {
    val tempelan = if (lama.isNotEmpty()) baru.removePrefix(lama) else baru
    val utuh = KODE.find(tempelan) ?: KODE.find(baru)
    return (utuh?.value ?: baru).filter { it in '0'..'9' }.take(6)
}

/** Cukup untuk menangkap yang jelas belum selesai diketik; benar tidaknya diketahui dari kode yang sampai. */
fun emailLengkap(email: String): Boolean = Regex("""[^\s@]+@[^\s@]+\.[^\s@.]{2,}""").matches(email.trim())
