package app.kloply

import kotlinx.coroutines.CompletableDeferred
import org.json.JSONArray
import org.json.JSONObject

/** Meniru bagian Supabase yang dipakai aplikasi. Aturan aslinya diuji di server/usaha/tes.sql dan [CadanganTest]. */
internal class ServerTiruan : Sambungan {
    class Tempat(val id: String, var nama: String, val cabang: String) {
        val kejadian = mutableListOf<JSONObject>()
    }

    val tempat = mutableListOf<Tempat>()

    /** Nama terakhir tiap permintaan, misalnya "kejadian_kirim". */
    val panggilan = mutableListOf<String>()
    var putus = false

    /** Permintaannya diterima, tetapi jawabannya tidak pernah sampai. */
    var jawabanHilang = false
    var sesiMati = false

    /** Menahan semua jawaban sampai diselesaikan. */
    var tahan: CompletableDeferred<Unit>? = null
    var orang = "10000000-0000-0000-0000-000000000000"
    private var nomor = 0

    /** Email yang sedang dipakai, dan yang menunggu dicocokkan. */
    var email = "nama@contoh.id"
    var emailBaru: String? = null
    private val cocok = mutableSetOf<String>()

    override suspend fun minta(metode: String, jalur: String, isi: String?, token: String?): Jawaban {
        val nama = jalur.substringBefore('?').substringAfterLast('/')
        panggilan += nama
        tahan?.await()
        if (putus) return Jawaban(0, "")
        val tanya = jalur.substringAfter('?', "").split('&').associate { it.substringBefore('=') to it.substringAfter('=') }
        val j = if (jalur.startsWith("/rest/") && token != "akses-$nomor") galat(401, "PGRST301") else jawab(nama, JSONObject(isi ?: "{}"), tanya)
        return if (jawabanHilang) Jawaban(0, "") else j
    }

    private fun jawab(nama: String, o: JSONObject, tanya: Map<String, String>): Jawaban = when (nama) {
        "otp" -> Jawaban(200, "{}")
        "user" ->
            if (o.getString("email") == "dipakai@contoh.id") galat(422, "email_exists")
            else { emailBaru = o.getString("email"); cocok.clear(); Jawaban(200, "{}") }
        "verify" -> if (o.getString("type") == "email_change") {
            // Dua kode yang berbeda; tanda masuk baru diberikan setelah keduanya cocok.
            val alamat = o.getString("email")
            if (o.getString("token") != (if (alamat == emailBaru) "111111" else "222222")) galat(403, "otp_expired")
            else { cocok += alamat; if (cocok.size < 2) Jawaban(200, """{"msg":"Confirmation link accepted.","code":"200"}""") else sesi(emailBaru!!) }
        } else if (o.getString("token") == "123456") sesi(o.getString("email")) else galat(403, "otp_expired")
        "token" -> if (!sesiMati && o.getString("refresh_token") == "segar-$nomor") sesi(email) else galat(400, "refresh_token_not_found")
        "usaha_buat" ->
            if (tempat.any { it.id == o.getString("id") }) galat(409, "23505")
            else { tempat += Tempat(o.getString("id"), o.getString("nama"), o.getString("cabang_id")); KOSONG }
        "usaha_nama" -> { tempat(o.getString("usaha")).nama = o.getString("nama"); KOSONG }
        "kejadian_kirim" -> {
            val t = tempat(o.getString("usaha"))
            val daftar = o.getJSONArray("daftar")
            for (i in 0 until daftar.length()) {
                val k = daftar.getJSONObject(i)
                if (t.kejadian.any { it.getString("id") == k.getString("id") }) continue
                t.kejadian += JSONObject(k.toString()).put("urut", t.kejadian.size + 1).put("diterima", "2026-12-18T13:30:00.123456+00:00")
            }
            Jawaban(200, t.kejadian.size.toString())
        }
        "akun_hapus" -> { tempat.clear(); KOSONG }
        "logout" -> KOSONG
        "usaha" -> larik(tempat.filter { it.kejadian.isNotEmpty() }.map { JSONObject().put("id", it.id).put("nama", it.nama).put("urut", it.kejadian.size) })
        "cabang" -> larik(listOf(JSONObject().put("id", tempat(tanya.getValue("usaha_id").removePrefix("eq.")).cabang)))
        "kejadian" -> {
            val semua = tempat(tanya.getValue("usaha_id").removePrefix("eq.")).kejadian
            val setelah = tanya["urut"]?.removePrefix("gt.")?.toInt() ?: 0
            // Halaman kecil, supaya pengambilannya selalu diuji lebih dari satu kali.
            if (tanya["order"] == "urut.desc") larik(semua.takeLast(1)) else larik(semua.filter { it.getInt("urut") > setelah }.take(7))
        }
        else -> galat(404, "tidak ada")
    }

    private fun tempat(id: String) = tempat.first { it.id == id }

    private fun sesi(email: String): Jawaban {
        nomor++
        this.email = email
        return Jawaban(
            200,
            JSONObject().put("access_token", "akses-$nomor").put("refresh_token", "segar-$nomor").put("expires_in", 3600)
                .put("user", JSONObject().put("id", orang).put("email", email)).toString(),
        )
    }

    private fun galat(kode: Int, sebutan: String) = Jawaban(kode, JSONObject().put("error_code", sebutan).toString())

    private fun larik(isi: List<JSONObject>) = Jawaban(200, JSONArray(isi).toString())

    private companion object { val KOSONG = Jawaban(204, "") }
}
