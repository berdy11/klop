package app.kloply.mesin

import kotlin.math.abs
import kotlin.math.ceil

/** Empat golongan menu engineering (01_mekanisme.md §10): Star, Plowhorse, Puzzle, dan Dog. */
enum class Golongan(val laku: Boolean, val untungBesar: Boolean) {
    ANDALAN(true, true), LARIS_TIPIS(true, false), UNTUNG_KURANG_LAKU(false, true), KURANG_SEMUA(false, false),
}

/** Angkanya tipis dengan batas golongan: sedikit lagi naik, atau sedikit lagi turun. */
enum class Dekat { NYARIS_ANDALAN, NYARIS_LARIS, NYARIS_UNTUNG, RAWAN_TURUN }

/** [harga] tanpa pajak; [modal] menurut resep, bukan modal aktual, supaya Rapor tidak ikut naik turun karena selisih stok. */
data class MenuJual(val id: String, val nama: String, val terjual: Double, val harga: Long, val modal: Long) {
    val untung get() = harga - modal
    val untungTotal get() = untung * terjual
}

data class NilaiMenu(
    val menu: MenuJual,
    /** Bagian dari semua porsi yang terjual di kelompoknya. */
    val bagian: Double,
    val golongan: Golongan,
    val dekat: Dekat?,
    /** Untung per porsi dibagi rata-rata kelompok (profit factor). Null bila rata-ratanya tidak untung. */
    val rasio: Double?,
)

data class HasilRapor(
    val menu: List<NilaiMenu>,
    /** Bagian terkecil yang masih disebut laku. */
    val batasLaku: Double,
    /** Rata-rata tertimbang untung per porsi. */
    val rataUntung: Double,
) {
    val terjual get() = menu.sumOf { it.menu.terjual }

    /** Semua menu sama larisnya dan sama untungnya, jadi tidak ada yang bisa dibandingkan. */
    val samaSemua = menu.filter { it.menu.terjual > 0 }.let { l -> l.all { it.menu.terjual == l[0].menu.terjual && it.menu.untung == l[0].menu.untung } }
}

/** Sedekat ini dengan batas laku dan rata-rata untung diberi tanda [D]. */
private const val DEKAT_LAKU = 0.25
private const val DEKAT_UNTUNG = 0.05

/**
 * Menu engineering Kasavana & Smith untuk satu kelompok menu [S]: laku bila bagiannya ≥ (1/n) × 70%,
 * untung besar bila untung per porsinya ≥ rata-rata tertimbang (ilmu/02_menu_engineering.md §2).
 * Yang dibandingkan adalah persen dengan persen, bukan jumlah porsi.
 */
fun hitungRapor(menu: List<MenuJual>): HasilRapor {
    val total = menu.sumOf { it.terjual }
    if (total <= 0) return HasilRapor(menu.map { NilaiMenu(it, 0.0, Golongan.KURANG_SEMUA, null, null) }, 0.0, 0.0)
    val batas = 0.7 / menu.size
    val rata = menu.sumOf { it.untungTotal } / total
    // Selisih pembulatan tidak boleh memindahkan menu yang tepat di batas.
    val sela = 1e-9
    return HasilRapor(
        menu.map { m ->
            val bagian = m.terjual / total
            val laku = bagian >= batas * (1 - sela)
            val untung = m.untung >= rata - abs(rata) * sela
            val dekatLaku = abs(bagian / batas - 1) < DEKAT_LAKU
            val dekatUntung = rata > 0 && abs(m.untung / rata - 1) < DEKAT_UNTUNG
            NilaiMenu(
                m, bagian,
                Golongan.entries.first { it.laku == laku && it.untungBesar == untung },
                when {
                    m.untung <= 0 -> null
                    dekatLaku && !laku -> if (untung) Dekat.NYARIS_ANDALAN else Dekat.NYARIS_LARIS
                    dekatUntung && !untung -> if (laku) Dekat.NYARIS_ANDALAN else Dekat.NYARIS_UNTUNG
                    dekatLaku || dekatUntung -> Dekat.RAWAN_TURUN
                    else -> null
                },
                if (rata > 0) m.untung / rata else null,
            )
        },
        batas, rata,
    )
}

/**
 * Porsi paling sedikit supaya total untung satu menu tidak turun setelah harganya diganti [S]:
 * terjual × untung lama ÷ untung baru. Hitungan, bukan tebakan berapa pembeli yang bertahan.
 * Null bila salah satu harganya tidak menghasilkan untung.
 */
fun batasAman(terjual: Double, untungLama: Long, untungBaru: Long): Long? =
    if (untungLama <= 0 || untungBaru <= 0) null else ceil(terjual * untungLama / untungBaru - 1e-9).toLong()

/**
 * Jualan lewat aplikasi pesan antar, semuanya diisi pengguna. [bagian]: porsi pesanan yang datang dari sana, [potongan]: yang diambil
 * aplikasinya dari harga di sana, [naik]: seberapa lebih mahal harganya di sana. Semua dari 0 sampai 1.
 */
data class PesanAntar(val bagian: Double, val potongan: Double, val naik: Double = 0.0) {
    /** Uang yang diterima dari tiap rupiah harga jual, dirata-rata dengan pembeli di tempat. */
    val sisa: Double get() = (1 - bagian) + bagian * (1 + naik) * (1 - potongan)
}

/** Harga rata-rata bila [promo] porsi di antaranya terjual dengan [hargaPromo]. */
fun hargaDenganPromo(harga: Double, porsi: Double, promo: Double, hargaPromo: Long): Double {
    if (porsi <= 0) return harga
    val kena = promo.coerceIn(0.0, porsi)
    return (harga * (porsi - kena) + hargaPromo * kena) / porsi
}
