package app.kloply

import android.app.Activity
import app.kloply.mesin.Paket
import app.kloply.mesin.StatusLangganan
import java.time.Instant

/** ID produk di Play Console [D]. Tidak bisa diganti setelah dibuat, dan harus sama dengan yang dikenali server. */
val PRODUK = mapOf("kloply_pro" to Paket.PRO, "kloply_business" to Paket.USAHA)

/** Satu harga di Google Play. [harga] sudah ditulis Google Play menurut negara pembeli, jadi tidak pernah disusun sendiri (BYR-8). */
data class Penawaran(
    val paket: Paket,
    val tahunan: Boolean,
    val harga: String,
    /** Harga dikali satu juta, hanya untuk menghitung persen hemat. */
    val mikro: Long,
)

/** Langganan milik akun Google Play di HP ini. */
data class Pembelian(val token: String, val paket: Paket, val status: StatusLangganan, val diakui: Boolean, val saat: Instant)

/** Tanda yang disamarkan, supaya server tahu langganan ini milik akun dan usaha yang mana. */
class Identitas(val akun: String, val usaha: String)

enum class HasilBeli { BERHASIL, MENUNGGU, BATAL, SUDAH_PUNYA, SAMBUNGAN, TIDAK_ADA, GAGAL }

/** Google Play, atau tiruannya di pengujian. */
interface Toko {
    /** Null bila Google Play tidak bisa ditanya. Kosong bila produknya belum dijual. */
    suspend fun penawaran(): List<Penawaran>?

    /** Null bila Google Play tidak bisa ditanya. Kosong bila memang tidak berlangganan. */
    suspend fun pembelian(): List<Pembelian>?

    /** [lama]: langganan yang digantikan, saat berganti paket. */
    suspend fun beli(layar: Activity, p: Penawaran, untuk: Identitas?, lama: Pembelian?): HasilBeli

    /** Memberi tahu Google Play bahwa isinya sudah dibuka. Tanpa ini uangnya dikembalikan setelah tiga hari (BYR-12). */
    suspend fun akui(p: Pembelian): Boolean
}
