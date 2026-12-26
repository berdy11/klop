package app.kloply

import android.content.Context
import android.icu.util.TimeZone
import android.telephony.TelephonyManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.kloply.mesin.Negara
import app.kloply.mesin.TempatNegara
import app.kloply.mesin.negara
import app.kloply.mesin.tempatNegara
import org.json.JSONArray
import org.json.JSONObject
import java.time.ZoneId
import java.util.Locale

/** Kuncinya di isian persiapan, jadi ikut cadangan, file ekspor, HP kedua, dan HP kepala cabang. */
internal const val KUNCI_NEGARA = "negara"

/** Usaha yang dibuat sebelum negaranya disimpan berarti Indonesia, jadi angkanya tidak berubah. */
fun negaraDari(setup: Map<String, String>): Negara = Negara.dari(setup[KUNCI_NEGARA]) ?: Negara.INDONESIA

/** Diingat Compose: layar yang menulis uang ikut berganti begitu negaranya diganti. */
internal class NegaraLayar(awal: Negara) : TempatNegara {
    override var isi by mutableStateOf(awal)
}

/** Dipanggil sebelum layar pertama, dan sebelum notifikasi ditulis karena prosesnya bisa baru saja lahir. */
fun pasangNegara(konteks: Context) {
    if (tempatNegara !is NegaraLayar) tempatNegara = NegaraLayar(negara)
    negara = negaraDari(DrafHp(konteks, "setup").baca())
}

/**
 * Kode negara tempat HP ini dipakai, untuk isian awal negara usaha dan untuk bahasa yang belum dipunyai: kartu SIM, jaringan, wilayah HP, lalu zona waktu. Tanpa izin dan tanpa internet;
 * simCountryIso dan networkCountryIso boleh dibaca semua aplikasi. Null bila tidak ada petunjuk.
 */
fun negaraHp(konteks: Context, wilayah: List<Locale> = bahasaHp(konteks), zona: String = ZoneId.systemDefault().id): String? {
    val telepon = konteks.getSystemService(TelephonyManager::class.java)
    fun coba(baca: () -> String?) = runCatching(baca).getOrNull()?.let(Negara::dari)?.kode
    return coba { telepon?.simCountryIso } ?: coba { telepon?.networkCountryIso } ?: wilayah.firstNotNullOfOrNull { l -> coba { l.country } } ?: coba { TimeZone.getRegion(zona) }
}

/** Nama negara dalam bahasa [l], langsung dari Android. */
fun namaNegara(g: Negara, l: Locale): String = Locale.Builder().setRegion(g.kode).build().getDisplayCountry(l).ifEmpty { g.kode }

/** "Indonesia, Rp"; dolar selain Amerika disertai kodenya. */
fun sebutNegara(g: Negara, l: Locale): String = "${namaNegara(g, l)}, ${g.simbolJelas}"

// ---------- Uang di dalam catatan ----------

private val KUNCI_UANG = setOf("harga", "nilai_rp", "harga_jual", "harga_mentah")

private fun berisi(v: Any?): Boolean = when (v) {
    null, JSONObject.NULL -> false
    is JSONObject -> v.length() > 0
    is JSONArray -> v.length() > 0
    else -> true
}

/** Ada uang di isi satu butir cadangan. Persen pesan antar bukan uang. */
internal fun adaUang(o: JSONObject): Boolean = o.keys().asSequence().any { k -> k in KUNCI_UANG && berisi(o.opt(k)) || adaUangDalam(o.opt(k)) }

private fun adaUangDalam(v: Any?): Boolean = when (v) {
    is JSONObject -> adaUang(v)
    is JSONArray -> (0 until v.length()).any { adaUangDalam(v.opt(it)) }
    else -> false
}

/** Mata uangnya tidak bisa diganti lagi: angka lama akan terbaca sebagai uang yang lain. */
val IsiCadangan.adaUang: Boolean
    get() = bahan.any { it.harga != null } || menu.any { it.hargaJual != null } || catatan.any { it.nilaiRp != null } ||
        penjualan.any { p -> p.isi.any { it.harga != null } || p.belum.any { it.harga != null } } || hitungan.any { h -> h.isi.any { it.harga != null } } || tambahan.any { adaUang(it.data()) }

/** Isi butir [k] tanpa uangnya; jumlahnya tetap. Null bila butir itu tidak berarti tanpa uang, misalnya harga jual atau promo. */
internal fun tanpaUang(k: String, o: JSONObject): JSONObject? {
    if (!adaUang(o)) return o
    if (k.startsWith("setelan:rutin:") || k.startsWith("harga_jual:") && !k.startsWith("harga_jual:ubah:")) return null
    return buang(JSONObject(o.toString()))
}

private fun buang(o: JSONObject): JSONObject {
    o.keys().asSequence().toList().forEach { k ->
        when (val v = o.opt(k)) {
            is JSONObject -> if (k in KUNCI_UANG) o.put(k, JSONObject()) else buang(v)
            is JSONArray -> for (i in 0 until v.length()) v.optJSONObject(i)?.let(::buang)
            else -> if (k in KUNCI_UANG) o.put(k, JSONObject.NULL)
        }
    }
    return o
}

/**
 * Mengganti negara usaha. Yang mata uangnya berbeda hanya bisa sebelum ada uang yang tersimpan; batasnya kembali ke angka awal mata uang
 * yang baru. False bila ditolak.
 */
fun Usaha.gantiNegara(baru: Negara): Boolean {
    val beda = baru.mataUang.kode != negara.mataUang.kode
    if (beda && untukCadangan().adaUang) return false
    setup.negara = baru
    if (beda) setelan.batasRp = Setelan.BATAS_AWAL
    jual.tulisUlangDraf()
    return true
}
