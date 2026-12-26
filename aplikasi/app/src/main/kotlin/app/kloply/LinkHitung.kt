package app.kloply

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import app.kloply.mesin.angka
import app.kloply.mesin.bahasa
import app.kloply.mesin.batasSedikit
import app.kloply.mesin.duaDesimal
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.time.DateTimeException
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener

/** Satu orang yang sudah mengirim lewat link. [jumlah] urut seperti daftar bahan di linknya; null berarti belum dihitung, bukan 0. */
data class KirimanLink(
    val pengirim: String,
    /** Kosong bila tidak diisi. */
    val nama: String,
    val jumlah: List<Double?>,
    /** Saat angka terakhirnya diisi, menurut jam server. */
    val saat: Instant,
)

/** [bahan] disimpan seperti saat linknya dibuat, jadi hitungannya tidak bergeser kalau kemasan atau harganya diganti setelah itu. */
data class LinkAktif(
    val token: String,
    /** Hanya ada di HP ini: untuk mengambil hasil dan membatalkan link. */
    val pemilik: String,
    /** Ada di linknya, dan tidak pernah dikirim ke server. */
    val kunci: String,
    val dibuat: Instant,
    val sampai: Instant,
    val bahan: List<BahanHitung>,
    /** Tidak menerima kiriman lagi. */
    val tutup: Boolean = false,
)

/** Yang dipakai dari satu link, untuk disimpan sebagai hitungan. [dibetulkan]: angka karyawan yang diganti pemilik, per id bahan. */
data class HasilLink(val isi: List<Terhitung>, val oleh: List<String>, val dibetulkan: Map<String, Double> = emptyMap())

/** Satu bahan yang sudah dihitung, dan kapan menghitungnya. */
data class Terhitung(val bahan: BahanHitung, val jumlah: Double, val saat: Instant)

/**
 * AES-GCM 128 bit bawaan Android. Bentuknya sama dengan web/hitung/relay.js: base64 dari 12 byte acak diikuti isi tersandi.
 * Jenisnya ikut dikunci, supaya daftar bahan tidak bisa ditukar menjadi hasil hitungan.
 */
internal object SandiLink {
    private val acak = SecureRandom()

    /** 128 bit dalam 32 huruf heksadesimal. */
    fun baru(): String = ByteArray(16).also(acak::nextBytes).joinToString("") { "%02x".format(it) }

    fun rapat(kunci: String, jenis: String, isi: String): String {
        val awal = ByteArray(12).also(acak::nextBytes)
        return Base64.getEncoder().encodeToString(awal + mesin(Cipher.ENCRYPT_MODE, kunci, jenis, awal).doFinal(isi.toByteArray()))
    }

    /** Null bila isinya rusak atau kuncinya bukan ini. */
    fun buka(kunci: String, jenis: String, rapat: String): String? = try {
        val b = Base64.getDecoder().decode(rapat)
        if (b.size < 28) null else String(mesin(Cipher.DECRYPT_MODE, kunci, jenis, b.copyOf(12)).doFinal(b, 12, b.size - 12))
    } catch (_: GeneralSecurityException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun mesin(cara: Int, kunci: String, jenis: String, awal: ByteArray) = Cipher.getInstance("AES/GCM/NoPadding").apply {
        init(cara, SecretKeySpec(kunci.chunked(2).map { it.toInt(16).toByte() }.toByteArray(), "AES"), GCMParameterSpec(128, awal))
        updateAAD(jenis.toByteArray())
    }
}

/**
 * Link hitung: daftar bahan dititipkan ke relay dalam keadaan tersandi, karyawan mengisinya dari HP sendiri, lalu hasilnya
 * menunggu di sini sampai disetujui (server/relay/README.md). Satu link pada satu waktu [D].
 */
class LinkHitung(
    private val server: Sambungan,
    /** Alamat halaman hitungnya, tanpa garis miring di akhir. */
    private val alamat: String,
    private val simpanan: SimpananDraf,
    private val jam: () -> Instant = Instant::now,
) {
    var aktif by mutableStateOf<LinkAktif?>(null)
        private set

    /** Yang menunggu disetujui, dari yang lebih dulu dihitung. */
    var kiriman by mutableStateOf<List<KirimanLink>>(emptyList())
        private set

    /** Link yang sudah selesai dipakai, tetapi servernya belum sempat diberi tahu. */
    private var buang: Set<String> = emptySet()

    /** Kartu yang terakhir dibagikan, 1 sampai [KARTU]. Nol berarti belum pernah. */
    private var kartu = 0
    private val antre = Mutex()

    init {
        val isi = simpanan.baca()
        buang = isi["buang"]?.split(',')?.filter { it.isNotEmpty() }?.toSet().orEmpty()
        kartu = isi["kartu"]?.toIntOrNull()?.takeIf { it in 1..KARTU } ?: 0
        aktif = isi["link"]?.let { baca { bacaLink(JSONObject(it)) } }
        aktif?.let { l -> kiriman = isi["kiriman"]?.let { baca { JSONArray(it).semua { o -> bacaKiriman(o, l) } } }.orEmpty() }
    }

    /** Masih bisa dibagikan. Setelah 12 jam, hitungan yang terlambat dikirim masih diterima sampai linknya berumur sehari. */
    val berlaku: Boolean get() = aktif?.let { !it.tutup && jam() < it.sampai } == true

    /** Alamat yang terakhir dibagikan. */
    fun tautan(l: LinkAktif): String = "$alamat/${if (kartu == 0) "" else kartu + KARTU * bahasa.ordinal}#${l.token}${l.kunci}"

    /** Alamat untuk dibagikan sekarang. Setiap kali dibagikan, gambar kartunya di WhatsApp berganti; hitungan yang dibuka tetap sama. */
    fun bagikan(l: LinkAktif): String {
        kartu = kartu % KARTU + 1
        tulis()
        return tautan(l)
    }

    /** Link baru. Yang lama, beserta kirimannya, baru dilepas setelah yang baru jadi. Null berarti berhasil. */
    suspend fun buat(usaha: String, bahan: List<BahanHitung>): Gangguan? {
        antre.withLock { return gantiLink(usaha, bahan) }
    }

    private suspend fun gantiLink(usaha: String, bahan: List<BahanHitung>): Gangguan? {
        val token = SandiLink.baru()
        val pemilik = SandiLink.baru()
        val kunci = SandiLink.baru()
        val j = minta("relay_buat", "token" to token, "token_pemilik" to pemilik, "tugas" to SandiLink.rapat(kunci, "tugas", tugas(usaha, bahan)))
        j.gangguan()?.let { return it }
        val sampai = baca { OffsetDateTime.parse(JSONTokener(j.isi).nextValue().toString()).toInstant() } ?: return Gangguan.SERVER
        aktif?.let { if (!it.tutup) buang += it.pemilik }
        aktif = LinkAktif(token, pemilik, kunci, sampai - UMUR, sampai, bahan)
        kiriman = emptyList()
        tulis()
        return null
    }

    /** Tidak menerima kiriman lagi. Yang sudah masuk tetap menunggu disetujui. False bila servernya baru diberi tahu nanti. */
    suspend fun batalkan(): Boolean {
        val l = aktif ?: return true
        if (!l.tutup) buang += l.pemilik
        aktif = if (kiriman.isEmpty()) null else l.copy(tutup = true)
        tulis()
        bersihkan()
        return l.pemilik !in buang
    }

    /** Selesai dipakai. Hasilnya untuk [kembalikan]. */
    fun lepas(): Pair<LinkAktif, List<KirimanLink>>? {
        val l = aktif ?: return null
        val lama = l to kiriman
        if (!l.tutup) buang += l.pemilik
        aktif = null
        kiriman = emptyList()
        tulis()
        return lama
    }

    /** Mengurungkan [lepas]. Bila servernya sudah menghapusnya, linknya kembali dalam keadaan tertutup. */
    fun kembalikan(lama: Pair<LinkAktif, List<KirimanLink>>) {
        aktif?.let { if (!it.tutup) buang += it.pemilik }
        val masih = lama.first.pemilik in buang
        buang -= lama.first.pemilik
        aktif = lama.first.copy(tutup = !masih)
        kiriman = lama.second
        tulis()
    }

    /** Mengambil yang sudah dikirim. Tidak menghapus apa pun di server, supaya karyawan masih bisa membetulkan angkanya. */
    suspend fun ambil() {
        antre.withLock { perbarui() }
    }

    private suspend fun perbarui() {
        val l = aktif?.takeIf { !it.tutup } ?: return
        val j = minta("relay_ambil", "token_pemilik" to l.pemilik)
        // Dilepas, dibatalkan, atau diganti selagi menunggu jawaban.
        if (aktif !== l || !j.beres) return
        val baru = baca { JSONArray(j.isi).semua { terima(it, l) } }?.sortedBy { it.saat } ?: return
        if (baru.isNotEmpty()) {
            if (baru != kiriman) {
                kiriman = baru
                tulis()
            }
        } else if (kiriman.isEmpty() && jam() > l.dibuat + UMUR + UMUR) {
            // Sudah lewat sehari dan tidak ada yang mengisi: servernya juga sudah menghapusnya.
            aktif = null
            tulis()
        }
    }

    /** Memberi tahu server link mana yang boleh dihapus. Yang gagal dicoba lagi nanti. */
    suspend fun bersihkan() {
        for (p in buang) {
            // Diurungkan selagi menunggu giliran.
            if (p !in buang || !minta("relay_hapus", "token_pemilik" to p).beres) continue
            // Diurungkan selagi menunggu jawaban: servernya sudah telanjur menghapus, jadi linknya kembali tertutup.
            if (p !in buang) aktif = aktif?.let { if (it.pemilik == p) it.copy(tutup = true) else it }
            buang -= p
            tulis()
        }
    }

    /** Selama aplikasinya terlihat di layar. */
    suspend fun ikuti() {
        while (true) {
            bersihkan()
            ambil()
            delay(JEDA_AMBIL)
        }
    }

    private suspend fun minta(nama: String, vararg isi: Pair<String, String>) =
        server.minta("POST", "/rest/v1/rpc/$nama", JSONObject(isi.toMap()).toString())

    private fun terima(o: JSONObject, l: LinkAktif): KirimanLink? {
        val isi = SandiLink.buka(l.kunci, "hasil", o.getString("hasil")) ?: return null
        return baca {
            val h = JSONObject(isi)
            val dikirim = OffsetDateTime.parse(o.getString("dikirim")).toInstant()
            bacaKiriman(
                h.put("pengirim", o.getString("pengirim"))
                    .put("saat", (dikirim - Duration.ofMillis(h.optLong("jeda").coerceIn(0, UMUR.toMillis() * 2))).coerceIn(l.dibuat, dikirim).toEpochMilli()),
                l,
            )
        }
    }

    private fun tulis() = simpanan.tulis(
        buildMap {
            aktif?.let { put("link", it.json().toString()) }
            if (kiriman.isNotEmpty()) put("kiriman", JSONArray(kiriman.map { it.json() }).toString())
            if (buang.isNotEmpty()) put("buang", buang.joinToString(","))
            if (kartu > 0) put("kartu", kartu.toString())
        },
    )

    companion object {
        /** Sama dengan relay_buka di server/relay/001_relay.sql. */
        private val UMUR: Duration = Duration.ofHours(12)
        private const val JEDA_AMBIL = 60_000L // [D]
        private const val PANJANG_NAMA = 30

        /** Banyaknya gambar kartu yang dibuat web/rakit.sh. Tiap bahasa punya tiga alamat dengan gambar yang sama, menurut urutan [Bahasa]. */
        private const val KARTU = 3

        /** Isi HP diganti cadangan: linknya milik catatan yang lama, jadi hanya tersisa untuk dihapus di server. */
        fun lupakan(simpanan: SimpananDraf) {
            val isi = simpanan.baca()
            val buang = listOfNotNull(isi["buang"], isi["link"]?.let { baca { JSONObject(it).getString("pemilik") } })
            simpanan.tulis(if (buang.isEmpty()) emptyMap() else mapOf("buang" to buang.joinToString(",")))
        }

        /** Batas wajarnya hanya untuk menanyakan "Yakin?". Angka hitungan lalu sendiri tidak dikirim sebagai angka lalu (hitung buta). */
        private fun tugas(usaha: String, bahan: List<BahanHitung>) = JSONObject()
            // Halaman karyawan memakai bahasa aplikasi pemilik; tanpa isian ini, halamannya berbahasa Indonesia.
            .put("versi", 1).put("bahasa", bahasa.kode).put("desimal", angka(1.5)[1].toString()).put("usaha", usaha)
            .put(
                "bahan",
                JSONArray(
                    bahan.map { b ->
                        JSONObject().put("nama", b.nama).put("kemasan", b.kemasan).put("isi", b.isi ?: JSONObject.NULL)
                            .put("tempat", b.tempat ?: JSONObject.NULL)
                            .put("wajar", b.hitunganLalu?.takeIf { it > 0 }?.let { duaDesimal(it * 3) } ?: JSONObject.NULL)
                            .put("sedikit", batasSedikit(b.hitunganLalu)?.let(::duaDesimal) ?: JSONObject.NULL)
                    },
                ),
            ).toString()

        /** Nama dari luar: tanpa baris baru dan huruf tak terlihat, dan tidak lebih panjang dari kolomnya. */
        internal fun rapikanNama(nama: String): String =
            nama.replace(Regex("[\\p{C}\\s]+"), " ").trim().take(PANJANG_NAMA).trim()

        /** Null bila jumlah bahannya tidak cocok atau ada yang bukan angka. */
        private fun bacaKiriman(o: JSONObject, l: LinkAktif): KirimanLink? {
            val isi = o.getJSONArray("jumlah")
            if (isi.length() != l.bahan.size) return null
            val jumlah = (0 until isi.length()).map { i ->
                if (isi.isNull(i)) null else isi.getDouble(i).also { if (it.isNaN() || it < 0 || it > 1e9) return null }.let(::duaDesimal)
            }
            return KirimanLink(o.getString("pengirim"), rapikanNama(o.optString("nama")), jumlah, Instant.ofEpochMilli(o.getLong("saat")))
        }

        private fun KirimanLink.json() = JSONObject().put("pengirim", pengirim).put("nama", nama).put("saat", saat.toEpochMilli())
            .put("jumlah", JSONArray(jumlah.map { it ?: JSONObject.NULL }))

        private fun LinkAktif.json() = JSONObject().put("token", token).put("pemilik", pemilik).put("kunci", kunci)
            .put("dibuat", dibuat.toEpochMilli()).put("sampai", sampai.toEpochMilli()).put("tutup", tutup)
            .put(
                "bahan",
                JSONArray(
                    bahan.map { b ->
                        JSONObject().put("id", b.id).put("nama", b.nama).put("kemasan", b.kemasan).put("isi", b.isi).put("tempat", b.tempat)
                            .put("lalu", b.hitunganLalu).put("isi_takar", b.isiTakar).put("takar", b.takar).put("harga", b.harga)
                    },
                ),
            )

        private fun bacaLink(o: JSONObject) = LinkAktif(
            o.getString("token"), o.getString("pemilik"), o.getString("kunci"),
            Instant.ofEpochMilli(o.getLong("dibuat")), Instant.ofEpochMilli(o.getLong("sampai")),
            o.getJSONArray("bahan").semua { b ->
                BahanHitung(
                    b.getString("nama"), b.getString("kemasan"), b.kata("isi"), b.kata("tempat"), b.pecahan("lalu"), b.getString("id"),
                    b.getDouble("isi_takar"), b.getString("takar"), b.pecahan("harga"),
                )
            },
            o.optBoolean("tutup"),
        )

        private fun JSONObject.kata(kunci: String): String? = if (isNull(kunci)) null else getString(kunci)

        private fun <T> baca(kerja: () -> T): T? = try {
            kerja()
        } catch (_: JSONException) {
            null
        } catch (_: DateTimeException) {
            null
        }
    }
}

/** Null bila aplikasinya dirakit tanpa server, atau halaman hitungnya belum terpasang. */
fun linkHitung(server: Sambungan?, simpanan: SimpananDraf, alamat: String = BuildConfig.HITUNG_ALAMAT): LinkHitung? =
    if (server == null || alamat.isEmpty()) null else LinkHitung(server, alamat, simpanan)

/** Angka satu bahan yang ditentukan pemilik. */
sealed interface PilihAngka {
    data class Dari(val kiriman: Int) : PilihAngka

    /** Masing-masing menghitung sebagian, misalnya satu orang di kulkas dan satu lagi di gudang. */
    data object Dijumlah : PilihAngka

    data class Ditulis(val jumlah: Double) : PilihAngka

    companion object {
        val Penyimpan = listSaver<Map<Int, PilihAngka>, String>(
            save = { m -> m.map { (i, p) -> "$i:" + when (p) { is Dari -> "d${p.kiriman}"; Dijumlah -> "j"; is Ditulis -> "t${p.jumlah}" } } },
            restore = { l ->
                l.associate { s ->
                    val isi = s.substringAfter(':')
                    s.substringBefore(':').toInt() to when (isi[0]) { 'd' -> Dari(isi.drop(1).toInt()); 't' -> Ditulis(isi.drop(1).toDouble()); else -> Dijumlah }
                }
            },
        )
    }
}

/**
 * Angka yang dipakai kalau linknya diisi lebih dari satu orang. Yang hanya dihitung satu orang, atau angkanya sama, langsung
 * dipakai; selebihnya pemilik yang memilih, tanpa pilihan awal (desain/03_audit_bagaimana_jika.md). Semua angka bisa dibetulkan
 * pemilik sebelum disetujui.
 */
class PilihanLink(val link: LinkAktif, val kiriman: List<KirimanLink>) {
    /** Nomor bahan yang angkanya berbeda antar pengirim. */
    val beda: List<Int> = link.bahan.indices.filter { i -> kiriman.mapNotNull { it.jumlah[i] }.distinct().size > 1 }

    private fun penghitung(bahan: Int) = kiriman.filter { it.jumlah[bahan] != null }

    /** Banyaknya bahan yang sudah ada angkanya, termasuk yang masih harus dipilih. */
    fun terisi(pilih: Map<Int, PilihAngka>): Int = link.bahan.indices.count { it in beda || nilai(it, pilih) != null }

    /** Angka karyawan yang langsung dipakai. Null berarti belum dihitung, atau angkanya berbeda-beda. */
    fun asli(bahan: Int): Double? = if (bahan in beda) null else penghitung(bahan).lastOrNull()?.jumlah?.get(bahan)

    fun dijumlah(bahan: Int): Double = duaDesimal(penghitung(bahan).sumOf { it.jumlah[bahan]!! })

    /** Null berarti belum dihitung, atau belum dipilih. */
    fun nilai(bahan: Int, pilih: Map<Int, PilihAngka>): Double? = when (val p = pilih[bahan]) {
        is PilihAngka.Dari -> kiriman.getOrNull(p.kiriman)?.jumlah?.get(bahan)
        PilihAngka.Dijumlah -> dijumlah(bahan)
        is PilihAngka.Ditulis -> p.jumlah
        null -> asli(bahan)
    }

    fun belumDipilih(pilih: Map<Int, PilihAngka>): Int = beda.count { nilai(it, pilih) == null }

    fun hasil(pilih: Map<Int, PilihAngka>): HasilLink {
        val dipakai = link.bahan.indices.mapNotNull { i ->
            val nilai = nilai(i, pilih) ?: return@mapNotNull null
            // Yang ditulis pemilik tetap menyebut siapa yang menghitungnya, dan saatnya tetap saat stoknya dihitung.
            val dari = when (val p = pilih[i]) {
                is PilihAngka.Dari -> listOf(kiriman[p.kiriman])
                null -> listOf(penghitung(i).last())
                else -> penghitung(i)
            }
            Terhitung(link.bahan[i], nilai, dari.ifEmpty { kiriman }.maxOf { it.saat }) to dari.map { it.nama }
        }
        return HasilLink(
            dipakai.map { it.first }, dipakai.flatMap { it.second }.filter { it.isNotEmpty() }.distinct(),
            link.bahan.indices.mapNotNull { i -> asli(i)?.takeIf { it != nilai(i, pilih) }?.let { link.bahan[i].id to it } }.toMap(),
        )
    }
}
