package app.kloply

import kotlinx.coroutines.CompletableDeferred
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

/** Meniru bagian Supabase yang dipakai aplikasi. Aturan aslinya diuji di server/usaha/tes.sql dan [CadanganTest]. */
internal class ServerTiruan : Sambungan {
    class Tempat(val id: String, var nama: String, val cabang: String, val pemilik: String) {
        val kejadian = mutableListOf<JSONObject>()

        /** Nama per id cabang, dari yang tertua. */
        val semuaCabang = linkedMapOf(cabang to "Pusat")

        /** orang, cabang_id, panggilan, dan masuk, dari yang pertama bergabung. */
        val anggota = mutableListOf<JSONObject>()

        /** Per id cabang. */
        val undangan = mutableMapOf<String, Undangan>()
    }

    class Undangan(val kode: String, val panggilan: String, val sampai: Instant)

    /** Jam server, untuk umur undangan. */
    var kini: Instant = Instant.parse("2026-12-18T13:30:00Z")

    val tempat = mutableListOf<Tempat>()

    /** Nama terakhir tiap permintaan, misalnya "kejadian_kirim". */
    val panggilan = mutableListOf<String>()
    var putus = false

    /** Hanya permintaan dengan nama ini yang putus. */
    var tolak: String? = null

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
        if (putus || nama == tolak) return Jawaban(0, "")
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
            else { tempat += Tempat(o.getString("id"), o.getString("nama"), o.getString("cabang_id"), orang); KOSONG }
        "usaha_nama" -> { tempat(o.getString("usaha")).nama = o.getString("nama"); KOSONG }
        "kejadian_kirim" -> {
            val t = tempat(o.getString("usaha"))
            val daftar = o.getJSONArray("daftar")
            val milik = t.pemilik == orang
            val cabangku = t.anggota.find { it.getString("orang") == orang }?.getString("cabang_id")
            if (!milik && cabangku == null) return tolak("tidak punya akses")
            // Seperti 003: satu catatan yang tidak boleh membatalkan seluruh kiriman.
            if (!milik) for (i in 0 until daftar.length()) daftar.getJSONObject(i).let { k ->
                val jenis = k.getString("jenis")
                if (jenis in setOf("bahan", "menu", "resep", "harga_jual") || jenis == "setelan" && k.isNull("cabang_id")) return tolak("hanya pemilik yang mengubah menu")
                if (k.optString(if (jenis == "terima") "cabang_ke" else "cabang_id") != cabangku) return tolak("bukan cabangmu")
            }
            for (i in 0 until daftar.length()) {
                val k = daftar.getJSONObject(i)
                if (t.kejadian.any { it.getString("id") == k.getString("id") }) continue
                t.kejadian += JSONObject(k.toString()).put("urut", t.kejadian.size + 1).put("diterima", "2026-12-18T13:30:00.123456+00:00")
            }
            Jawaban(200, t.kejadian.size.toString())
        }
        "akun_hapus" -> {
            tempat.removeAll { it.pemilik == orang }
            tempat.forEach { t -> t.anggota.removeAll { it.getString("orang") == orang } }
            KOSONG
        }
        "undangan_buat" -> {
            val t = tempat(o.getString("usaha"))
            when {
                t.pemilik != orang -> tolak("bukan pemilik")
                o.getString("cabang") !in t.semuaCabang -> tolak("cabang tidak ada")
                else -> {
                    val sampai = kini.plusSeconds(3 * 86_400)
                    t.undangan[o.getString("cabang")] = Undangan(o.getString("kode"), o.getString("panggilan"), sampai)
                    Jawaban(200, "\"${sampai.toString().removeSuffix("Z")}+00:00\"")
                }
            }
        }
        "undangan_batal" -> Jawaban(200, "${tempat(o.getString("usaha")).undangan.remove(o.getString("cabang")) != null}")
        "undangan_lihat" -> larik(
            listOfNotNull(undangan(o.getString("kode"))).map { (t, cabang, u) ->
                JSONObject().put("nama_usaha", t.nama).put("nama_cabang", t.semuaCabang[cabang]).put("panggilan", u.panggilan)
            },
        )
        "undangan_terima" -> undangan(o.getString("kode"))?.let { (t, cabang, u) ->
            if (t.pemilik == orang) return tolak("sudah pemilik")
            t.undangan.remove(cabang)
            t.anggota.removeAll { it.getString("orang") == orang }
            t.anggota += JSONObject().put("usaha_id", t.id).put("cabang_id", cabang).put("orang", orang).put("panggilan", u.panggilan)
                .put("masuk", kini.toString().removeSuffix("Z") + "+00:00")
            Jawaban(200, "\"${t.id}\"")
        } ?: tolak("undangan tidak berlaku")
        "anggota_keluar" -> Jawaban(200, "${tempat(o.getString("usaha")).anggota.removeAll { it.getString("orang") == o.getString("orang") }}")
        "anggota" -> larik(
            tempat.flatMap { t -> t.anggota.filter { t.pemilik == orang || it.getString("orang") == orang } }
                .filter { a -> listOf("usaha_id", "cabang_id", "orang").all { k -> tanya[k]?.let { it == "eq.${a.getString(k)}" } ?: true } }
                .let { if (tanya["order"] == "masuk.desc") it.reversed() else it },
        )
        "logout" -> KOSONG
        "usaha" -> larik(tempat.filter { t ->
            tanya["id"]?.let { t.id in it && (t.pemilik == orang || t.anggota.any { a -> a.getString("orang") == orang }) } ?: (t.kejadian.isNotEmpty() && t.pemilik == orang)
        }.map { JSONObject().put("id", it.id).put("nama", it.nama).put("urut", it.kejadian.size) })
        "cabang" -> larik(
            tempat.filter { t -> tanya["usaha_id"]?.let { it == "eq.${t.id}" } ?: true }.flatMap { it.semuaCabang.entries }
                .filter { (id, _) -> tanya["id"]?.let { id in it } ?: true }.map { (id, nama) -> JSONObject().put("id", id).put("nama", nama) }
                .take(tanya["limit"]?.toInt() ?: Int.MAX_VALUE),
        )
        "kejadian" -> {
            val t = tempat(tanya.getValue("usaha_id").removePrefix("eq."))
            val cabangku = t.anggota.find { it.getString("orang") == orang }?.getString("cabang_id")
            val semua = if (t.pemilik == orang) t.kejadian else t.kejadian.filter {
                cabangku != null && it.getString("jenis") != "harga_jual" && (it.isNull("cabang_id") || cabangku in setOf(it.getString("cabang_id"), it.optString("cabang_ke")))
            }
            val setelah = tanya["urut"]?.removePrefix("gt.")?.toInt() ?: 0
            // Halaman kecil, supaya pengambilannya selalu diuji lebih dari satu kali.
            if (tanya["order"] == "urut.desc") larik(semua.takeLast(1)) else larik(semua.filter { it.getInt("urut") > setelah }.take(7))
        }
        else -> galat(404, "tidak ada")
    }

    private fun undangan(kode: String): Triple<Tempat, String, Undangan>? = tempat.firstNotNullOfOrNull { t ->
        t.undangan.entries.find { it.value.kode == kode && kini < it.value.sampai }?.let { Triple(t, it.key, it.value) }
    }

    /** Galat yang ditulis fungsi SQL-nya sendiri. */
    private fun tolak(pesan: String) = Jawaban(400, JSONObject().put("code", "P0001").put("message", pesan).toString())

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
