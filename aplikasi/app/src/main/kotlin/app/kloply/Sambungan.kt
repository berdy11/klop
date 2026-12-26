package app.kloply

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** [kode] 0 berarti tidak tersambung. */
data class Jawaban(val kode: Int, val isi: String) {
    val beres get() = kode in 200..299

    /** Sebutan galat dari server, misalnya "otp_expired" (Supabase Auth) atau "23505" (Postgres). */
    val galat: String
        get() = try {
            JSONObject(isi).run { optString("error_code").ifEmpty { optString("code") } }
        } catch (_: JSONException) {
            ""
        }
}

/** Satu-satunya jalan data keluar dari HP ini. */
interface Sambungan {
    suspend fun minta(metode: String, jalur: String, isi: String? = null, token: String? = null): Jawaban
}

/** HTTPS bawaan Android, tanpa pustaka tambahan. */
class SambunganHttp(
    private val alamat: String,
    /** Kunci publik proyek (publishable). Yang boleh dibaca dan ditulis dibatasi di server, bukan oleh kunci ini. */
    private val kunci: String,
    private val latar: CoroutineDispatcher = Dispatchers.IO,
) : Sambungan {
    override suspend fun minta(metode: String, jalur: String, isi: String?, token: String?): Jawaban = withContext(latar) {
        try {
            val s = URL(alamat + jalur).openConnection() as HttpURLConnection
            try {
                s.requestMethod = metode
                s.connectTimeout = 15_000 // [D]
                s.readTimeout = if (jalur == BantuanBaca.JALUR) 145_000 else 30_000 // [D]; AI dihentikan server setelah 120 detik
                s.setRequestProperty("apikey", kunci)
                s.setRequestProperty("Accept", "application/json")
                if (token != null) s.setRequestProperty("Authorization", "Bearer $token")
                if (isi != null) {
                    s.doOutput = true
                    s.setRequestProperty("Content-Type", "application/json")
                    s.outputStream.use { it.write(isi.toByteArray()) }
                }
                val kode = s.responseCode
                val aliran = if (kode >= 400) s.errorStream else s.inputStream
                Jawaban(kode, aliran?.bufferedReader()?.use { it.readText() }.orEmpty())
            } finally {
                s.disconnect()
            }
        } catch (_: IOException) {
            Jawaban(0, "")
        }
    }
}

/** Null bila aplikasinya dirakit tanpa kunci server: akun dan cadangan tidak ditampilkan. */
fun sambunganServer(): Sambungan? =
    BuildConfig.SERVER_KUNCI.takeIf { it.isNotEmpty() }?.let { SambunganHttp(BuildConfig.SERVER_ALAMAT, it) }
