package app.kloply

import android.graphics.Bitmap
import android.util.Base64
import app.kloply.mesin.BarisTerbaca
import app.kloply.mesin.HasilBaca
import app.kloply.mesin.JawabanBantuan
import app.kloply.mesin.KataFoto
import app.kloply.mesin.Kolom
import app.kloply.mesin.Kotak
import app.kloply.mesin.Lembaran
import app.kloply.mesin.LetakDaftar
import app.kloply.mesin.LetakSilang
import app.kloply.mesin.Sumbu
import app.kloply.mesin.Tertulis
import app.kloply.mesin.bacaMenurut
import app.kloply.mesin.bernomor
import app.kloply.mesin.kirimanTabel
import app.kloply.mesin.negara
import app.kloply.mesin.periksaFoto
import app.kloply.mesin.periksaTulisan
import app.kloply.mesin.sidikBaris
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeParseException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Yang bisa dikirim untuk dibaca AI bila HP ini tidak mengenali bentuknya. */
sealed interface BahanBantuan {
    /** Beberapa baris pertama yang akan dikirim, supaya pengguna tahu isinya sebelum setuju. Kosong untuk foto. */
    val contoh: List<String>

    class Tabel(val lembar: List<Lembaran>) : BahanBantuan {
        val kiriman by lazy { kirimanTabel(lembar) }
        override val contoh get() = kiriman.isi.lineSequence().filter { "=" in it }.map { b -> b.substringAfter(": ").split(" | ").joinToString(" | ") { it.substringAfter('=') } }.take(CONTOH).toList()
    }

    /** [halaman] dan [foto] terisi bila barisnya berasal dari PDF. */
    class Catatan(val baris: List<String>, val halaman: List<BarisTerbaca> = emptyList(), val foto: FotoBaca? = null) : BahanBantuan {
        override val contoh get() = baris.take(CONTOH)
    }

    class Gambar(val abu: GambarAbu, val kata: List<KataFoto>, val foto: FotoBaca) : BahanBantuan {
        override val contoh get() = emptyList<String>()
    }

    private companion object { const val CONTOH = 3 }
}

sealed interface HasilBantuan {
    /** [ingat]: menyimpan letak kolomnya, supaya laporan berikutnya dari kasir yang sama dibaca di HP saja. */
    class Jadi(val isi: HasilBaca, val foto: FotoBaca?, val ingat: () -> Unit = {}) : HasilBantuan
    class Gagal(val sebab: GagalImpor) : HasilBantuan
}

/**
 * Membaca laporan yang bentuknya belum dikenal lewat server/baca (OpenAI), hanya untuk yang masuk akun dan sudah menyetujuinya.
 * Hasilnya selalu diperiksa pengguna di "Sudah benar?" sebelum disimpan.
 */
class BantuanBaca(private val akun: Akun, private val peta: PetaKasir, private val latar: CoroutineDispatcher = Dispatchers.Default) {
    val siap: Boolean get() = akun.masuk

    suspend fun baca(bahan: BahanBantuan, hariIni: LocalDate): HasilBantuan {
        val kiriman = withContext(latar) {
            val g = negara
            // Versi lama di server mengabaikan tiga yang terakhir.
            JSONObject().put("hari", hariIni.toString()).put("negara", g.kode).put("mata_uang", g.mataUang.kode).put("bulan_dulu", g.bulanDulu ?: JSONObject.NULL).apply {
                when (bahan) {
                    is BahanBantuan.Tabel -> put("jenis", "tabel").put("isi", bahan.kiriman.isi)
                    is BahanBantuan.Catatan -> put("jenis", "catatan").put("isi", bernomor(bahan.baris))
                    is BahanBantuan.Gambar -> put("jenis", "foto").put("gambar", jadiJpeg(bahan.abu))
                }
            }.toString()
        }
        val j = akun.panggil("POST", JALUR, kiriman)
        if (!j.beres) {
            return HasilBantuan.Gagal(
                when (j.kode) {
                    0, 408 -> GagalImpor.BANTUAN_SAMBUNGAN
                    429 -> GagalImpor.BANTUAN_JATAH
                    422 -> GagalImpor.BANTUAN_KOSONG
                    else -> GagalImpor.BANTUAN_TUTUP
                },
            )
        }
        return withContext(latar) {
            val o = j.objek() ?: return@withContext HasilBantuan.Gagal(GagalImpor.BANTUAN_TUTUP)
            try {
                val jawaban = bacaJawaban(o)
                val hasil = when (bahan) {
                    is BahanBantuan.Tabel -> bacaMenurut(bahan.lembar, jawaban, hariIni)
                    is BahanBantuan.Catatan -> periksaTulisan(
                        bahan.baris.mapIndexed { i, b -> i + 1 to b }, jawaban.tulis, hariIni,
                        samar = bahan.halaman.withIndex().associate { (i, b) -> i + 1 to b.samar }, letak = bahan.halaman.withIndex().associate { (i, b) -> i + 1 to b.letak },
                    )
                    is BahanBantuan.Gambar -> periksaFoto(bahan.kata, jawaban.tulis, hariIni)
                }
                if (hasil == null || hasil.baris.isEmpty()) return@withContext HasilBantuan.Gagal(GagalImpor.BANTUAN_KOSONG)
                val foto = (bahan as? BahanBantuan.Gambar)?.foto ?: (bahan as? BahanBantuan.Catatan)?.foto
                HasilBantuan.Jadi(hasil, foto) { if (bahan is BahanBantuan.Tabel) peta.ingat(bahan.lembar, jawaban, o) }
            } catch (_: JSONException) {
                HasilBantuan.Gagal(GagalImpor.BANTUAN_TUTUP)
            }
        }
    }

    internal companion object { const val JALUR = "/functions/v1/baca-penjualan" }
}

/** Server menerima paling banyak 4 juta huruf; foto yang panjang dikecilkan dulu mutunya, lalu ukurannya. */
private const val BATAS_GAMBAR = 3_900_000

private fun jadiJpeg(g: GambarAbu): String {
    val b = Bitmap.createBitmap(g.lebar, g.tinggi, Bitmap.Config.ARGB_8888)
    val baris = IntArray(g.lebar)
    for (y in 0 until g.tinggi) {
        for (x in baris.indices) baris[x] = (g.titik[y * g.lebar + x].toInt() and 255) * 0x010101 or (0xFF shl 24)
        b.setPixels(baris, 0, g.lebar, 0, y, g.lebar, 1)
    }
    fun tulis(b: Bitmap, mutu: Int) = Base64.encodeToString(ByteArrayOutputStream().also { b.compress(Bitmap.CompressFormat.JPEG, mutu, it) }.toByteArray(), Base64.NO_WRAP)
    return listOf(85, 60).firstNotNullOfOrNull { m -> tulis(b, m).takeIf { it.length <= BATAS_GAMBAR } }
        ?: tulis(Bitmap.createScaledBitmap(b, maxOf(1, b.width / 2), maxOf(1, b.height / 2), true), 60)
}

private fun JSONObject.tulisan(k: String): String? = if (isNull(k)) null else getString(k).trim().ifEmpty { null }
private fun JSONObject.nomor(k: String): Int? = if (isNull(k)) null else getInt(k)
private fun JSONObject.tanggal(k: String): LocalDate? = tulisan(k)?.let { try { LocalDate.parse(it) } catch (_: DateTimeParseException) { null } }
private fun JSONObject.bulan(k: String): YearMonth? = tulisan(k)?.let { try { YearMonth.parse(it) } catch (_: DateTimeParseException) { null } }
private fun <T : Any> JSONObject.semua(k: String, baca: (JSONObject) -> T?): List<T> = getJSONArray(k).let { a -> (0 until a.length()).mapNotNull { baca(a.getJSONObject(it)) } }

/** Bentuk jawabannya: server/baca/supabase/functions/_shared/petunjuk.ts. Letak yang tidak bisa dibaca dilewati. */
internal fun bacaJawaban(o: JSONObject) = JawabanBantuan(
    o.semua("daftar", ::letakDaftar),
    o.semua("silang") { s ->
        LetakSilang(
            s.getInt("lembar"), s.getInt("baris_awal"), s.nomor("baris_akhir"), Sumbu.dari(s.getString("kolom_awal"))?.kolom ?: return@semua null,
            Sumbu.dari(s.tulisan("kolom_akhir"))?.kolom, Sumbu.dari(s.getString("menu")) ?: return@semua null, Sumbu.dari(s.tulisan("tanggal")), s.bulan("bulan"), s.tanggal("tanggal_semua"),
        )
    },
    o.semua("tulis") { t -> Tertulis(t.getInt("baris"), t.getString("nama"), t.getLong("jumlah"), t.tanggal("tanggal"), if (t.isNull("harga")) null else t.getDouble("harga")) },
)

private val KOLOM_JAWABAN = mapOf(
    "varian" to Kolom.VARIAN, "kembali" to Kolom.KEMBALI, "harga" to Kolom.HARGA, "nilai" to Kolom.NILAI, "tanggal" to Kolom.TANGGAL, "jam" to Kolom.JAM,
    "status" to Kolom.KEJADIAN, "kelompok" to Kolom.KELOMPOK,
)

private fun letakDaftar(d: JSONObject): LetakDaftar? {
    val jumlah = d.getJSONArray("jumlah").let { a -> (0 until a.length()).mapNotNull { Sumbu.dari(a.getString(it))?.kolom } }
    return LetakDaftar(
        d.getInt("lembar"), d.getInt("baris_awal"), d.nomor("baris_akhir"), Sumbu.dari(d.getString("menu"))?.kolom ?: return null, d.getBoolean("menu_sekali"), jumlah,
        KOLOM_JAWABAN.mapNotNull { (k, jenis) -> Sumbu.dari(d.tulisan(k))?.kolom?.let { jenis to it } }.toMap(), d.tanggal("tanggal_semua"),
    )
}

/** Letak kolom yang pernah ditunjuk AI dan hasilnya sudah disimpan pengguna, menurut nama-nama kolomnya. */
class PetaKasir(private val simpanan: SimpananDraf) {
    private var isi = simpanan.baca()

    /** Hanya tabel tunggal yang berjalan sampai akhir file; bentuk lain bergantung pada isi harinya. */
    fun ingat(lembar: List<Lembaran>, j: JawabanBantuan, o: JSONObject) {
        val d = j.daftar.singleOrNull()?.takeIf { lembar.size == 1 && j.silang.isEmpty() && j.tulis.isEmpty() && it.awal >= 2 } ?: return
        val baris = lembar[0].baris
        val judul = baris.getOrNull(d.awal - 2)?.takeIf(::sepertiJudul) ?: return
        if ((d.akhir ?: baris.size) < baris.size - 5) return
        isi = isi + (sidikBaris(judul) to o.getJSONArray("daftar").getJSONObject(0).put("tanggal_semua", JSONObject.NULL).put("baris_akhir", JSONObject.NULL).toString())
        simpanan.tulis(isi)
    }

    fun cari(lembar: List<Lembaran>): JawabanBantuan? {
        val baris = lembar.singleOrNull()?.baris ?: return null
        for (i in 0 until minOf(40, baris.size)) {
            val o = if (sepertiJudul(baris[i])) isi[sidikBaris(baris[i])] else null
            if (o != null) {
                return try {
                    bacaJawaban(JSONObject().put("daftar", JSONArray().put(JSONObject(o).put("baris_awal", i + 2))).put("silang", JSONArray()).put("tulis", JSONArray()))
                } catch (_: JSONException) {
                    null
                }
            }
        }
        return null
    }

    private fun sepertiJudul(b: List<Kotak?>) = b.count { s -> s is Kotak.Teks && s.isi.any { it.isLetter() } } >= 2
}
