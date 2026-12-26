package app.kloply

import app.kloply.mesin.kunciKasir
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.DateTimeException
import java.time.Instant
import java.time.ZoneId
import java.util.TreeMap

/** Keadaan terakhir satu kunci di server. [data] null: dihapus. [berisi]: isi terakhirnya sebelum dihapus. */
internal class Masuk(val data: JSONObject?, val berisi: JSONObject?)

/** Kejadian di atas nomor [dari] sampai [urut], dirangkum per kunci. [id]: id semua kejadiannya. */
internal class Tarikan(val dari: Long, val urut: Long, val isi: Map<String, Masuk>, val id: Set<String>)

internal class Gabungan(
    val isi: IsiCadangan,
    /** Tanda setiap kunci yang ditarik: selalu yang terakhir di server, jadi yang berbeda dari itu masih harus dikirim. */
    val tanda: Map<String, Tanda>,
    /** Setelan usaha yang terakhir di server; null bila tidak ikut ditarik. */
    val dasar: JSONObject?,
    val pindah: Map<String, String>,
    /** Ada resep yang bahannya tidak ditemukan di sini maupun di tarikan ini. */
    val kurang: Boolean,
    /** Ada yang belum dikenal versi ini. Dibiarkan di server, dan ditarik ulang setelah aplikasinya diperbarui. */
    val asing: Boolean,
    /** Banyaknya catatan di HP ini yang uangnya dikosongkan, karena usahanya sudah memakai mata uang lain. */
    val tanpaUang: Int = 0,
)

internal const val KUNCI_USAHA = "setelan:usaha"
internal const val KUNCI_PADANAN = "setelan:padanan"

/** Bukan sidik apa pun: kunci lama di server yang isinya sudah pindah ke kunci lain, jadi perlu dihapus. */
private const val PINDAH_KUNCI = "pindah"

/** Kunci yang tidak ada artinya tanpa kunci ini. */
private fun induk(k: String): String? = when {
    k.startsWith("resep:") -> "menu:" + k.removePrefix("resep:")
    k.startsWith("harga_jual:menu:") || k.startsWith("harga_jual:penjualan:") -> k.removePrefix("harga_jual:")
    else -> null
}

private fun anak(k: String): List<String> = when {
    k.startsWith("menu:") -> listOf("resep:" + k.removePrefix("menu:"), "harga_jual:$k")
    k.startsWith("penjualan:") -> listOf("harga_jual:$k")
    else -> emptyList()
}

/**
 * Menggabungkan isi HP ini dengan [t]. Per kunci: perubahan di sini yang belum sampai di server menang, juga penghapusan; selain itu
 * yang terakhir di server. Mengulang tarikan yang sama tidak mengubah apa pun.
 * [kepala]: cabang yang dipegang kepala cabang; di luar catatan cabangnya, server selalu menang.
 * [dasar]: setelan usaha yang terakhir sama dengan server, supaya nama yang diganti di sana dan jam yang diganti di sini sama-sama tetap.
 */
internal fun gabung(
    lokal: IsiCadangan, tanda: Map<String, Tanda>, t: Tarikan, hp: String, kini: Instant, kepala: String? = null, dasar: JSONObject? = null,
    zona: ZoneId = ZoneId.systemDefault(),
): Gabungan {
    val semua = lokal.butir()
    val butir = semua.associateBy { it.kunci }
    // Kiriman yang jawabannya hilang dikenali dari id-nya, jadi tidak dianggap perubahan baru.
    val menunggu = susun(semua, tanda, hp, kini).filter { it.id !in t.id && (kepala == null || it.milik(kepala)) }.mapTo(HashSet()) { it.kunci }
    val data = LinkedHashMap<String, JSONObject>()
    semua.forEach { data[it.kunci] = it.data }
    val berubah = HashSet<String>()
    /** Isi di server yang tidak dipakai apa adanya, untuk dihitung sidiknya. */
    val lain = LinkedHashMap<String, JSONObject>()
    fun pakai(k: String, d: JSONObject?) {
        if (d == null) data.remove(k) else data[k] = d
        berubah += k
    }

    t.isi.forEach { (k, m) ->
        val sini = butir[k]?.data
        val sana = m.data
        when {
            k == KUNCI_USAHA && sini != null && sana != null && (kepala != null || k in menunggu) -> {
                lain[k] = sana
                pakai(k, satukanSetelan(if (kepala == null) dasar else null, sini, sana, kepala != null))
            }
            k !in menunggu -> pakai(k, sana)
            sana == null -> Unit
            else -> {
                lain[k] = sana
                if (k == KUNCI_PADANAN && sini != null) pakai(k, satukanPadanan(sini, sana))
            }
        }
    }
    // Dua mata uang tidak pernah dicampur. Yang uangnya sudah tersimpan di usaha menang; uang yang baru ditulis di sini dengan mata uang
    // lain dikosongkan, bukan dihitung dengan kurs tebakan [D].
    var tanpaUang = 0
    val usahaSana = t.isi[KUNCI_USAHA]?.data ?: dasar
    val usahaSini = butir[KUNCI_USAHA]?.data
    if (usahaSana != null && usahaSini != null && usahaSana.mataUang() != usahaSini.mataUang()) {
        val sudahAda = kepala != null || t.isi.values.any { m -> m.data?.let(::adaUang) == true } || semua.any { it.kunci !in menunggu && adaUang(it.data) }
        val baru = semua.filter { it.kunci in menunggu && adaUang(it.data) }
        if (sudahAda || baru.isNotEmpty()) {
            t.isi[KUNCI_USAHA]?.data?.let { lain[KUNCI_USAHA] = it }
            pakai(KUNCI_USAHA, data.getValue(KUNCI_USAHA).berNegara(if (sudahAda) usahaSana else usahaSini))
        }
        if (sudahAda) baru.forEach { b ->
            val sana = t.isi[b.kunci]?.data
            if (sana != null) lain.remove(b.kunci)
            pakai(b.kunci, sana ?: tanpaUang(b.kunci, b.data))
            tanpaUang++
        }
    }
    if (kepala != null && t.dari == 0L) {
        // Yang bukan haknya dan tidak ada di server hanya ada di HP ini.
        semua.filter { it.jenis in IsiCadangan.BERSAMA && it.cabang == null && it.kunci !in t.isi && it.kunci != KUNCI_USAHA && it.kunci != KUNCI_PADANAN }
            .forEach { pakai(it.kunci, null) }
    }
    // Menu atau penjualan yang dihapus di HP lain, tetapi salah satu bagiannya baru diubah di sini, kembali utuh.
    t.isi.forEach { (k, m) ->
        if (m.data != null || k !in butir) return@forEach
        val bagian = listOf(k) + anak(k)
        if (bagian.any { it in menunggu }) bagian.forEach { x -> butir[x]?.let { pakai(x, it.data) } }
    }
    // Bahan yang dihapus di satu HP tetapi baru dipakai resep di HP lain ikut kembali, supaya resepnya tidak berkurang diam-diam.
    val kembali = HashSet<String>()
    var kurang = false
    do {
        val cari = LinkedHashSet<String>()
        data.forEach { (k, o) ->
            val isi = when {
                k.startsWith("resep:") -> o.takeIf { induk(k) in data }
                k.startsWith("bahan:") -> o.optJSONObject("buatan")
                else -> null
            }?.optJSONArray("isi") ?: return@forEach
            for (i in 0 until isi.length()) {
                val b = "bahan:" + (isi.optJSONObject(i)?.optString("bahan_id") ?: continue)
                if (b !in data && (k in berubah || b in t.isi)) cari += b
            }
        }
        kurang = false
        val ada = cari.filter { b ->
            val d = butir[b]?.data ?: t.isi[b]?.berisi
            if (d == null) kurang = true else pakai(b, d)
            d != null
        }
        kembali += ada
    } while (ada.isNotEmpty())

    var hasil = IsiCadangan.dari(data, utuh = true)
    var kunciHasil = hasil.butir().associateBy { it.kunci }
    // Bentuk barunya belum dikenal versi ini. Yang lama tetap dipakai, supaya resep yang memuatnya tidak kehilangan satu bahan.
    val takDikenal = t.isi.filter { (k, m) -> m.data != null && induk(k) == null && k !in lain && k in butir && k !in kunciHasil && !pindahKunci(k, m.data) }.keys
    if (takDikenal.isNotEmpty()) {
        takDikenal.forEach { data[it] = butir.getValue(it).data }
        hasil = IsiCadangan.dari(data, utuh = true)
        kunciHasil = hasil.butir().associateBy { it.kunci }
    }
    val kunciLain = if (lain.isEmpty()) emptyMap() else {
        val perlu = lain.keys.mapNotNullTo(HashSet(), ::induk)
        IsiCadangan.dari(data.filterKeys { it.startsWith("bahan:") || it in perlu } + lain, utuh = true).butir().associateBy { it.kunci }
    }

    var asing = takDikenal.isNotEmpty()
    val tandaBaru = HashMap<String, Tanda>()
    t.isi.forEach { (k, m) ->
        val lama = tanda[k]
        val versi = (lama?.versi ?: 0) + 1
        val b = if (k in lain) kunciLain[k] else kunciHasil[k]
        val sana = m.data
        when {
            // Bahan yang dikembalikan masih harus dikirim lagi oleh pemilik.
            sana == null && k in kembali && kepala != null && b != null -> tandaBaru[k] = Tanda(b.sidik, versi)
            sana == null -> if (lama != null || k in butir || k in kembali) tandaBaru[k] = Tanda("", versi, lama?.cabang ?: butir[k]?.cabang, lama?.ke ?: butir[k]?.ke)
            b != null -> tandaBaru[k] = Tanda(b.sidik, versi, b.cabang, b.ke)
            pindahKunci(k, sana) -> tandaBaru[k] = Tanda(PINDAH_KUNCI, versi)
            k.startsWith("resep:") && induk(k) in data -> tandaBaru[k] = Tanda("", versi)
            else -> {
                if (induk(k).let { it == null || it in data }) asing = true
                if (lama != null) tandaBaru[k] = lama.copy(versi = versi)
            }
        }
    }

    fun <T> pilih(sini: List<T>, baru: List<T>, kunci: (T) -> List<String>, bawa: (T, T) -> T = { _, b -> b }): List<T> {
        val sisa = baru.associateByTo(LinkedHashMap()) { kunci(it).first() }
        val dipakai = sini.mapNotNull { l ->
            val k = kunci(l)
            val b = sisa.remove(k.first())
            when {
                k.none { it in berubah } -> l
                b != null -> bawa(l, b)
                // Bentuk barunya belum dikenal versi ini: yang lama tetap ada.
                k.first() in data -> l
                else -> null
            }
        }
        return dipakai + sisa.values
    }
    val terpilih = IsiCadangan(
        pilih(lokal.bahan, hasil.bahan, { listOf("bahan:${it.id}") }), pilih(lokal.menu, hasil.menu, { m -> "menu:${m.id}".let { listOf(it) + anak(it) } }),
        pilih(lokal.catatan, hasil.catatan, { listOf("${it.jenis.butir}:${it.id}") }), pilih(lokal.penjualan, hasil.penjualan, { p -> "penjualan:${p.id}".let { listOf(it) + anak(it) } }),
        // Nama yang menghitung hanya ada di HP ini.
        pilih(lokal.hitungan, hasil.hitungan, { listOf("hitung:${it.id}") }) { l, b -> b.copy(oleh = l.oleh) },
        if (KUNCI_USAHA in berubah) hasil.setup else lokal.setup, if (KUNCI_USAHA in berubah) hasil.batasRp else lokal.batasRp,
        if (KUNCI_PADANAN in berubah) hasil.padanan.distinctBy { it.kunci } else lokal.padanan,
        pilih(lokal.tambahan, hasil.tambahan, { listOf(it.kunciButir) }).distinctBy { it.kunci },
    )
    val rapi = rapikan(terpilih, zona, kini, kepala, lokal.bahan)
    return Gabungan(
        rapi.isi, tandaBaru, if (t.isi[KUNCI_USAHA]?.data == null) null else (if (KUNCI_USAHA in lain) kunciLain else kunciHasil)[KUNCI_USAHA]?.data, rapi.pindah, kurang, asing, tanpaUang,
    )
}

/** Ditulis dengan kunci lama, misalnya promo yang dulu dikirim sebagai setelan. */
private fun pindahKunci(k: String, o: JSONObject): Boolean = try {
    val asli = k.removePrefix("setelan:").removePrefix("harga_jual:")
    asli != k && Tambahan.dari(asli, o)?.let { it.kunciButir != k } == true
} catch (_: JSONException) {
    false
} catch (_: DateTimeException) {
    false
} catch (_: IllegalArgumentException) {
    false
}

private fun JSONObject.isian(): Map<String, String> = optJSONObject("setup")?.let { s -> s.keys().asSequence().associateWith { s.optString(it) } }.orEmpty()

private fun JSONObject.mataUang(): String = negaraDari(isian()).mataUang.kode

/** Negara dan batasnya diambil dari [x], yang lain tetap. */
private fun JSONObject.berNegara(x: JSONObject): JSONObject {
    val hasil = JSONObject(toString())
    val setup = hasil.optJSONObject("setup") ?: JSONObject().also { hasil.put("setup", it) }
    val kode = x.isian()[KUNCI_NEGARA]
    if (kode == null) setup.remove(KUNCI_NEGARA) else setup.put(KUNCI_NEGARA, kode)
    return hasil.put("batas_rp", x.optLong("batas_rp", Setelan.batasAwal(x.isian())))
}

/** Isian yang berbeda digabung satu per satu. [ikutServer]: yang di server dipakai, dan yang hanya ada di sini tetap. */
private fun satukanSetelan(dasar: JSONObject?, sini: JSONObject, sana: JSONObject, ikutServer: Boolean): JSONObject {
    if (dasar == null && !ikutServer) return sini
    val (d, l, s) = listOf(dasar?.isian().orEmpty(), sini.isian(), sana.isian())
    val setup = JSONObject()
    (l.keys + s.keys).sorted().forEach { k ->
        val nilai = if (ikutServer) s[k] ?: l[k] else if (l[k] != d[k]) l[k] else s[k]
        if (nilai != null) setup.put(k, nilai)
    }
    // Batasnya selalu dalam mata uang yang dipakai.
    val mata = negaraDari(mapOf(KUNCI_NEGARA to setup.optString(KUNCI_NEGARA))).mataUang.kode
    val batas = when {
        sini.mataUang() != sana.mataUang() -> if (sini.mataUang() == mata) sini else sana
        !ikutServer && sini.optLong("batas_rp") != dasar?.optLong("batas_rp") -> sini
        else -> sana
    }
    return JSONObject().put("setup", setup).put("batas_rp", batas.optLong("batas_rp", Setelan.batasAwal(batas.isian())))
}

/** Jawaban untuk nama di laporan kasir dari kedua HP; bila berbeda, jawaban di sini yang dipakai. */
private fun satukanPadanan(sini: JSONObject, sana: JSONObject): JSONObject {
    val jawaban = TreeMap<String, JSONObject>()
    listOf(sana, sini).forEach { o ->
        val isi = o.optJSONArray("isi") ?: return@forEach
        for (i in 0 until isi.length()) isi.optJSONObject(i)?.let { jawaban[kunciKasir(it.optString("nama"))] = it }
    }
    return JSONObject().put("isi", JSONArray(jawaban.values))
}
