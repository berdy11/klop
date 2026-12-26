package app.kloply.mesin

import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/** Isi tiap paket mengikuti dokumen harga pemilik. Nama kodenya sama dengan di server. */
enum class Paket(val kode: String) { GRATIS("gratis"), PRO("pro"), USAHA("usaha") }

/** Keadaan langganan berbayar. Kodenya sama dengan kolom `keadaan` di server. */
enum class StatusLangganan(val kode: String) {
    AKTIF("aktif"),

    /** Pembayaran perpanjangan gagal, tetapi Google Play masih memberi waktu. */
    TENGGANG("tenggang"),

    /** Tidak diperpanjang lagi; tetap berlaku sampai akhir masanya. */
    BERHENTI("berhenti"),

    /** Pembayaran gagal dan waktunya sudah lewat. */
    DITAHAN("ditahan"),
    JEDA("jeda"),

    /** Pembayaran pertama belum masuk. Belum membuka apa pun (kebijakan/google_play.md BYR-12). */
    TERTUNDA("tertunda"),
    HABIS("habis"),
}

const val BATAS_BAHAN = 15
const val BULAN_RIWAYAT = 3L
const val HARI_COBA = 14L
const val BATAS_CABANG_USAHA = 3

/** Pemberitahuan di dalam aplikasi sebelum masa coba habis. */
const val HARI_INGATKAN = 2L

/**
 * Langganan yang seharusnya sudah diperpanjang, tetapi HP-nya belum bisa memeriksa, tetap berlaku selama ini [D]
 * (desain/05_aturan_sementara.md P5).
 */
const val HARI_LURING = 7L

/** Satu langganan, menurut Google Play di HP ini atau menurut server. */
data class Berbayar(
    val paket: Paket,
    val status: StatusLangganan,
    /** Null bila sumbernya tidak menyebutkannya: Google Play di HP hanya mengatakan masih berlaku atau tidak. */
    val sampai: Instant?,
    val diperiksa: Instant,
) {
    fun berlaku(kini: Instant): Boolean = when (status) {
        StatusLangganan.AKTIF, StatusLangganan.TENGGANG -> kini < maxOf(sampai ?: diperiksa, diperiksa) + Duration.ofDays(HARI_LURING)
        StatusLangganan.BERHENTI -> kini < (sampai ?: (diperiksa + Duration.ofDays(HARI_LURING)))
        else -> false
    }
}

/** Yang boleh dipakai sekarang. */
data class Hak(
    /** Null: langganan belum dinyalakan di rakitan ini, jadi tidak ada batas apa pun. */
    val paket: Paket?,
    /** Terbuka karena masa coba, bukan karena langganan. */
    val coba: Boolean = false,
) {
    private val terbuka get() = paket != Paket.GRATIS

    /** Null: tanpa batas. */
    val batasBahan: Int? get() = if (terbuka) null else BATAS_BAHAN
    val bolehLink get() = terbuka
    val bolehRapor get() = terbuka
    val bolehFoto get() = terbuka
    val peringatanHarga get() = terbuka

    /** Null: tanpa batas. */
    val batasCabang: Int? get() = when (paket) {
        null -> null
        Paket.USAHA -> BATAS_CABANG_USAHA
        else -> 1
    }

    /** [jumlah]: cabang yang sudah ada dan belum ditutup. */
    fun bolehTambahCabang(jumlah: Int): Boolean = batasCabang.let { it == null || jumlah < it }

    /**
     * Cabang yang hanya bisa dilihat karena melebihi batas paket. [semua] dari yang tertua; [dipilih] dari yang paling baru
     * dipilih. Urutannya sama dengan `inti.cabang_aktif` di server.
     */
    fun cabangTerkunci(semua: List<String>, dipilih: List<String> = emptyList()): Set<String> {
        val batas = batasCabang ?: return emptySet()
        return semua.toSet() - (dipilih.filter { it in semua } + semua).distinct().take(batas).toSet()
    }

    /** Hari terlama yang ditampilkan. Null: semuanya. Catatan yang lebih lama tidak pernah dihapus. */
    fun riwayatSejak(hariIni: LocalDate): LocalDate? = if (terbuka) null else hariIni.minusMonths(BULAN_RIWAYAT)

    companion object { val TERBUKA = Hak(null) }
}

/** Yang perlu dikabarkan di Beranda, dari yang paling penting. */
enum class KabarPaket { BAYAR, AKAN_HABIS, HABIS }

/** Keadaan terakhir yang diketahui HP ini, supaya haknya bisa dihitung tanpa internet. */
data class CatatanPaket(
    /** Saat masa coba dimulai. Null: belum pernah. */
    val coba: Instant? = null,
    /** Jam paling akhir yang pernah dilihat aplikasi. Jam HP yang dimundurkan tidak memperpanjang masa coba. */
    val terlihat: Instant? = null,
    val play: Berbayar? = null,
    val server: Berbayar? = null,
) {
    fun waktu(jam: Instant): Instant = maxOf(jam, terlihat ?: jam)

    val cobaSampai: Instant? get() = coba?.plus(Duration.ofDays(HARI_COBA))

    /** Langganan yang membuka paket tertinggi, atau null. */
    fun berlaku(kini: Instant): Berbayar? = listOfNotNull(server, play).filter { it.berlaku(kini) }.maxByOrNull { it.paket }

    /** Untuk ditampilkan: yang berlaku, atau yang bermasalah. */
    fun langganan(kini: Instant): Berbayar? = berlaku(kini) ?: listOfNotNull(server, play).firstOrNull { it.status in BERMASALAH }

    fun sedangCoba(kini: Instant): Boolean = cobaSampai?.let { kini < it } == true

    /** Sekali saja, dan hanya untuk yang belum pernah berlangganan. */
    val bolehCoba: Boolean get() = coba == null && play == null && server == null

    fun hak(kini: Instant): Hak = berlaku(kini)?.let { Hak(it.paket) } ?: if (sedangCoba(kini)) Hak(Paket.PRO, coba = true) else Hak(Paket.GRATIS)

    fun kabar(kini: Instant): KabarPaket? {
        val l = langganan(kini)
        if (l?.status == StatusLangganan.TENGGANG || l?.status == StatusLangganan.DITAHAN) return KabarPaket.BAYAR
        val akhir = cobaSampai
        return when {
            akhir == null || l != null -> null
            kini >= akhir -> KabarPaket.HABIS
            kini >= akhir - Duration.ofDays(HARI_INGATKAN) -> KabarPaket.AKAN_HABIS
            else -> null
        }
    }

    /** Masa coba di akun bisa lebih awal daripada di HP ini, misalnya setelah ganti HP. Yang lebih awal yang dipakai. */
    fun cocokkanCoba(sampai: Instant): CatatanPaket {
        val mulai = sampai - Duration.ofDays(HARI_COBA)
        return copy(coba = if (coba == null) mulai else minOf(coba, mulai))
    }

    fun data(): Map<String, String> = buildMap {
        coba?.let { put("coba", it.toEpochMilli().toString()) }
        terlihat?.let { put("terlihat", it.toEpochMilli().toString()) }
        play?.let { put("play", it.tulis()) }
        server?.let { put("server", it.tulis()) }
    }

    companion object {
        private val BERMASALAH = setOf(StatusLangganan.DITAHAN, StatusLangganan.JEDA, StatusLangganan.TERTUNDA)

        fun dari(isi: Map<String, String>) = CatatanPaket(saat(isi["coba"]), saat(isi["terlihat"]), baca(isi["play"]), baca(isi["server"]))

        private fun saat(s: String?) = s?.toLongOrNull()?.let(Instant::ofEpochMilli)

        private fun Berbayar.tulis() = listOf(paket.kode, status.kode, sampai?.toEpochMilli() ?: "", diperiksa.toEpochMilli()).joinToString(",")

        private fun baca(s: String?): Berbayar? {
            val b = s?.split(',')?.takeIf { it.size == 4 } ?: return null
            return Berbayar(
                Paket.entries.find { it.kode == b[0] } ?: return null, StatusLangganan.entries.find { it.kode == b[1] } ?: return null,
                saat(b[2]), saat(b[3]) ?: return null,
            )
        }
    }
}

/** Berapa persen lebih murah membayar setahun sekaligus. Dibulatkan ke bawah; null bila tidak lebih murah. */
fun hematTahunan(bulanan: Long, tahunan: Long): Int? =
    if (bulanan <= 0) null else ((1 - tahunan / (bulanan * 12.0)) * 100 + 1e-9).toInt().takeIf { it > 0 }

/** [belanja] dan [harga] dalam rupiah, untuk mengurutkan bahan dari yang nilainya terbesar. */
data class NilaiBahan(val id: String, val belanja: Double, val harga: Double)

/**
 * Bahan bernilai terbesar lebih dulu (kelas A pada analisis ABC, ilmu/01_food_cost_control.md). Ukurannya belanja selama riwayat
 * yang tampil, lalu harga per kemasan bila belum pernah dibeli [D].
 */
fun urutNilai(bahan: List<NilaiBahan>): List<String> =
    bahan.sortedWith(compareByDescending<NilaiBahan> { it.belanja }.thenByDescending { it.harga }).map { it.id }

/**
 * Bahan yang dipantau bila jumlahnya melebihi [batas]. [urut] semua bahan yang dihitung, dari yang bernilai terbesar; [pilihan]
 * pilihan pengguna, null bila belum memilih. Null: semuanya dipantau.
 */
fun terpantau(urut: List<String>, batas: Int?, pilihan: Collection<String>?): Set<String>? {
    if (batas == null || urut.size <= batas) return null
    val ada = pilihan?.filter { it in urut }?.take(batas)
    return (if (ada.isNullOrEmpty()) urut.take(batas) else ada).toSet()
}

/** "9 Jan 2027", atau "Jan 9, 2027" */
fun tanggalTahun(t: LocalDate): String = if (bahasa == Bahasa.EN) "${tanggal(t)},\u00A0${t.year}" else "${tanggal(t)}\u00A0${t.year}"
