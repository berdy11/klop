package app.kloply

import kotlinx.coroutines.CompletableDeferred
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

/** Meniru bagian Supabase yang dipakai aplikasi. Aturan aslinya diuji di server/usaha/tes.sql dan [CadanganTest]. */
internal class ServerTiruan : Sambungan {
    class CabangTiruan(val id: String, var nama: String, var ditutup: String? = null)

    class Tempat(val id: String, var nama: String, val cabang: String, val pemilik: String) {
        val kejadian = mutableListOf<JSONObject>()
        val semuaCabang = mutableListOf(CabangTiruan(cabang, Cabang.NAMA_PERTAMA))

        /** Kepala cabang dan cabang yang dipegangnya. */
        val anggota = mutableMapOf<String, String>()

        /** Nama panggilan dan waktu bergabung tiap orang di [anggota]. */
        val sapaan = mutableMapOf<String, Pair<String, String>>()

        /** Per id cabang. */
        val undangan = mutableMapOf<String, UndanganTiruan>()
        var batas = 3

        /** Cabang di luar batas paket; hanya dengan SQL 003. */
        val terkunci = mutableSetOf<String>()

        fun buka(id: String) = semuaCabang.any { it.id == id && it.ditutup == null }
        fun dibaca(orang: String) = orang == pemilik || orang in anggota
    }

    class UndanganTiruan(val kode: String, val panggilan: String, val sampai: Instant)

    val tempat = mutableListOf<Tempat>()

    /** Jam server, untuk umur undangan. */
    var kini: Instant = Instant.parse("2026-12-18T13:30:00Z")

    /** Nama terakhir tiap permintaan, misalnya "kejadian_kirim". */
    val panggilan = mutableListOf<String>()
    var putus = false

    /** Banyaknya permintaan yang masih dijawab sebelum sambungannya putus sekali. */
    var putusSetelah: Int? = null

    /** Permintaannya diterima, tetapi jawabannya tidak pernah sampai. */
    var jawabanHilang = false
    var sesiMati = false

    /** SQL 003 sudah terpasang. */
    var tiga = false

    /** Dijalankan tepat sebelum permintaan dengan nama ini dijawab. */
    val sebelum = mutableMapOf<String, () -> Unit>()

    /** Jawaban server/baca. */
    var bacaPenjualan: (JSONObject) -> Jawaban = { Jawaban(503, """{"galat":"belum_siap"}""") }

    /** Menahan semua jawaban sampai diselesaikan. */
    var tahan: CompletableDeferred<Unit>? = null

    /** Akun yang dipakai untuk masuk berikutnya. */
    var orang = "10000000-0000-0000-0000-000000000000"
    private var nomor = 0
    private val sesi = HashMap<String, String>()

    /** Email yang sedang dipakai, dan yang menunggu dicocokkan. */
    var email = "nama@contoh.id"
    var emailBaru: String? = null
    private val cocok = mutableSetOf<String>()

    override suspend fun minta(metode: String, jalur: String, isi: String?, token: String?): Jawaban {
        val nama = jalur.substringBefore('?').substringAfterLast('/')
        panggilan += nama
        tahan?.await()
        putusSetelah?.let { if (it == 0) { putusSetelah = null; return Jawaban(0, "") } else putusSetelah = it - 1 }
        if (putus) return Jawaban(0, "")
        sebelum.remove(nama)?.invoke()
        val tanya = jalur.substringAfter('?', "").split('&').associate { it.substringBefore('=') to it.substringAfter('=') }
        val siapa = sesi[token?.removePrefix("akses-")]
        val j = if (jalur.startsWith("/rest/") && siapa == null) galat(401, "PGRST301") else jawab(nama, JSONObject(isi ?: "{}"), tanya, siapa.orEmpty())
        return if (jawabanHilang) Jawaban(0, "") else j
    }

    private fun jawab(nama: String, o: JSONObject, tanya: Map<String, String>, saya: String): Jawaban = when (nama) {
        "otp" -> Jawaban(200, "{}")
        "user" ->
            if (o.getString("email") == "dipakai@contoh.id") galat(422, "email_exists")
            else { emailBaru = o.getString("email"); cocok.clear(); Jawaban(200, "{}") }
        "verify" -> if (o.getString("type") == "email_change") {
            // Dua kode yang berbeda; tanda masuk baru diberikan setelah keduanya cocok.
            val alamat = o.getString("email")
            if (o.getString("token") != (if (alamat == emailBaru) "111111" else "222222")) galat(403, "otp_expired")
            else { cocok += alamat; if (cocok.size < 2) Jawaban(200, """{"msg":"Confirmation link accepted.","code":"200"}""") else masukkan(emailBaru!!, orang) }
        } else if (o.getString("token") == "123456") masukkan(o.getString("email"), orang) else galat(403, "otp_expired")
        "token" -> sesi.remove(o.getString("refresh_token").removePrefix("segar-")).let { if (sesiMati || it == null) galat(400, "refresh_token_not_found") else masukkan(email, it) }
        "usaha_buat" ->
            if (tempat.any { it.id == o.getString("id") }) galat(409, "23505")
            else { tempat += Tempat(o.getString("id"), o.getString("nama"), o.getString("cabang_id"), saya); KOSONG }
        "usaha_nama" -> milik(o, saya) { it.nama = o.getString("nama"); KOSONG }
        "cabang_tambah" -> milik(o, saya) { t ->
            val id = o.getString("id")
            when {
                tiga && t.semuaCabang.any { it.id == id } -> galat(409, "23505")
                t.semuaCabang.count { it.ditutup == null } >= t.batas -> tolak("batas cabang")
                t.semuaCabang.any { it.id == id } || t.bentrok(id, o.getString("nama")) -> galat(409, "23505")
                else -> { t.semuaCabang += CabangTiruan(id, o.getString("nama").trim()); KOSONG }
            }
        }
        "cabang_ubah" -> milik(o, saya) { t ->
            val c = t.semuaCabang.find { it.id == o.getString("cabang") }
            when {
                c == null -> tolak("cabang tidak ada")
                c.ditutup == null && t.bentrok(c.id, o.getString("nama")) -> galat(409, "23505")
                else -> {
                    c.nama = o.getString("nama").trim()
                    if (o.getBoolean("tutup") && c.ditutup == null) { c.ditutup = WAKTU; t.anggota.values.removeAll { it == c.id } }
                    KOSONG
                }
            }
        }
        "cabang_aktif" -> if (!tiga) galat(404, "PGRST202") else tempat(o.getString("usaha")).let { t ->
            Jawaban(200, JSONArray(t.semuaCabang.filter { it.ditutup == null && it.id !in t.terkunci }.map { it.id }).toString())
        }
        // Seperti paket satu cabang: yang dipilih terbuka, yang lain hanya bisa dibaca.
        "cabang_pilih" -> if (!tiga) galat(404, "PGRST202") else milik(o, saya) { t ->
            t.terkunci.clear()
            t.terkunci += t.semuaCabang.filter { it.ditutup == null && it.id != o.getString("cabang") }.map { it.id }
            KOSONG
        }
        "kejadian_kirim" -> kirim(tempat(o.getString("usaha")), o.getJSONArray("daftar"), saya)
        "baca-penjualan" -> bacaPenjualan(o)
        "akun_hapus" -> { tempat.removeAll { it.pemilik == saya }; tempat.forEach { it.anggota.remove(saya) }; KOSONG }
        "undangan_buat" -> milik(o, saya) { t ->
            if (!t.buka(o.getString("cabang"))) tolak("cabang tidak ada") else {
                val sampai = kini.plusSeconds(3 * 86_400)
                t.undangan[o.getString("cabang")] = UndanganTiruan(o.getString("kode"), o.getString("panggilan"), sampai)
                Jawaban(200, "\"${sampai.toString().removeSuffix("Z")}+00:00\"")
            }
        }
        "undangan_batal" -> milik(o, saya) { t -> Jawaban(200, "${t.undangan.remove(o.getString("cabang")) != null}") }
        "undangan_lihat" -> larik(
            listOfNotNull(undangan(o.getString("kode"))).map { (t, cabang, u) ->
                JSONObject().put("nama_usaha", t.nama).put("nama_cabang", t.semuaCabang.first { it.id == cabang }.nama).put("panggilan", u.panggilan)
            },
        )
        "undangan_terima" -> undangan(o.getString("kode")).let { ada ->
            if (ada == null) return tolak("undangan tidak berlaku")
            val (t, cabang, u) = ada
            if (t.pemilik == saya) return tolak("sudah pemilik")
            t.undangan.remove(cabang)
            t.anggota[saya] = cabang
            t.sapaan[saya] = u.panggilan to WAKTU
            Jawaban(200, "\"${t.id}\"")
        }
        "anggota_keluar" -> milik(o, saya) { t -> Jawaban(200, "${t.anggota.remove(o.getString("orang")) != null}") }
        "logout" -> KOSONG
        "usaha" -> larik(
            tempat.filter { t ->
                t.dibaca(saya) && tanya["pemilik"].let { it == null || it == "eq.${t.pemilik}" } && tanya["id"].let { it == null || it == "eq.${t.id}" } &&
                    (tanya["urut"] == null || t.kejadian.isNotEmpty())
            }.map { JSONObject().put("id", it.id).put("nama", it.nama).put("urut", it.kejadian.size) },
        )
        "anggota" -> larik(
            tempat.filter { t -> tanya["usaha_id"].let { u -> u == null || u == "eq.${t.id}" } }.flatMap { t ->
                t.anggota.filter { (siapa, cabang) ->
                    (siapa == saya || t.pemilik == saya) && tanya["orang"].let { it == null || it == "eq.$siapa" } && tanya["cabang_id"].let { it == null || it == "eq.$cabang" }
                }.map { (siapa, cabang) ->
                    val (panggilan, masuk) = t.sapaan[siapa] ?: ("Rina" to WAKTU)
                    JSONObject().put("usaha_id", t.id).put("cabang_id", cabang).put("orang", siapa).put("panggilan", panggilan).put("masuk", masuk)
                }
            },
        )
        "cabang" -> larik(
            terbaca(tanya, saya)?.semuaCabang.orEmpty().map { JSONObject().put("id", it.id).put("nama", it.nama).put("ditutup", it.ditutup ?: JSONObject.NULL) },
        )
        "kejadian" -> {
            val t = terbaca(tanya, saya)
            val cabang = t?.anggota?.get(saya)
            val semua = t?.kejadian.orEmpty().filter { k ->
                saya == t?.pemilik || k.getString("jenis") != "harga_jual" && (k.isNull("cabang_id") || k.getString("cabang_id") == cabang || k.optString("cabang_ke") == cabang)
            }
            val setelah = tanya["urut"]?.removePrefix("gt.")?.toInt() ?: 0
            // Halaman kecil, supaya pengambilannya selalu diuji lebih dari satu kali.
            larik((if (tanya["order"] == "urut.desc") semua.takeLast(1) else semua.filter { it.getInt("urut") > setelah }.take(7)).map { acak(it) as JSONObject })
        }
        else -> galat(404, "tidak ada")
    }

    /** Sama seperti di server/usaha: semuanya diterima, atau tidak sama sekali. */
    private fun kirim(t: Tempat, daftar: JSONArray, saya: String): Jawaban {
        if (!t.dibaca(saya)) return tolak("tidak punya akses")
        val cabangSaya = t.anggota[saya]
        val baru = mutableListOf<JSONObject>()
        for (i in 0 until daftar.length()) {
            val k = daftar.getJSONObject(i)
            val jenis = k.getString("jenis")
            val (c, ke) = listOf("cabang_id", "cabang_ke").map { if (k.isNull(it)) null else k.getString(it) }
            val penulis = if (jenis == "terima") ke else c
            if (saya != t.pemilik) {
                if (jenis in setOf("bahan", "menu", "resep", "harga_jual") || jenis == "setelan" && (!tiga || c == null)) return tolak("hanya pemilik yang mengubah menu")
                if (penulis != cabangSaya) return tolak("bukan cabangmu")
            }
            val ada = (t.kejadian + baru).find { it.getString("id") == k.getString("id") }
            if (ada != null) {
                if (ada.getString("oleh") != saya) return tolak("id sudah dipakai")
                continue
            }
            if (listOfNotNull(c, ke).any { id -> t.semuaCabang.none { it.id == id } }) return galat(409, "23503")
            if (listOfNotNull(c, ke).any { !t.buka(it) }) return tolak("cabang sudah ditutup")
            if (penulis in t.terkunci) return tolak("cabang dikunci")
            if (jenis !in IsiCadangan.BERSAMA && c == null || (jenis == "pindah" || jenis == "terima") != (ke != null)) return galat(400, "23514")
            baru += JSONObject(k.toString()).put("urut", t.kejadian.size + baru.size + 1).put("diterima", WAKTU).put("oleh", saya)
        }
        t.kejadian += baru
        return Jawaban(200, t.kejadian.size.toString())
    }

    private fun undangan(kode: String): Triple<Tempat, String, UndanganTiruan>? = tempat.firstNotNullOfOrNull { t ->
        t.undangan.entries.find { it.value.kode == kode && kini < it.value.sampai }?.let { Triple(t, it.key, it.value) }
    }

    private fun tempat(id: String) = tempat.first { it.id == id }

    private fun Tempat.bentrok(id: String, nama: String) = semuaCabang.any { it.id != id && it.ditutup == null && it.nama.lowercase() == nama.trim().lowercase() }

    private fun milik(o: JSONObject, saya: String, kerja: (Tempat) -> Jawaban) = tempat(o.getString("usaha")).let { if (it.pemilik == saya) kerja(it) else tolak("bukan pemilik") }

    private fun terbaca(tanya: Map<String, String>, saya: String) = tempat.find { it.id == tanya.getValue("usaha_id").removePrefix("eq.") && it.dibaca(saya) }

    private fun masukkan(email: String, orang: String): Jawaban {
        nomor++
        this.email = email
        sesi["$nomor"] = orang
        return Jawaban(
            200,
            JSONObject().put("access_token", "akses-$nomor").put("refresh_token", "segar-$nomor").put("expires_in", 3600)
                .put("user", JSONObject().put("id", orang).put("email", email)).toString(),
        )
    }

    private fun galat(kode: Int, sebutan: String) = Jawaban(kode, JSONObject().put("error_code", sebutan).toString())

    private fun tolak(pesan: String) = Jawaban(400, JSONObject().put("code", "P0001").put("message", pesan).toString())

    private fun larik(isi: List<JSONObject>) = Jawaban(200, JSONArray(isi).toString())

    /** jsonb menyimpan kunci menurut panjangnya, lalu abjadnya, bukan menurut urutan yang dikirim. */
    private fun acak(o: Any): Any = when (o) {
        is JSONObject -> JSONObject().also { b -> o.keys().asSequence().sortedWith(compareBy({ it.length }, { it })).forEach { b.put(it, acak(o.get(it))) } }
        is JSONArray -> JSONArray().also { b -> for (i in 0 until o.length()) b.put(acak(o.get(i))) }
        else -> o
    }

    private companion object {
        val KOSONG = Jawaban(204, "")
        const val WAKTU = "2026-12-18T13:30:00.123456+00:00"
    }
}
