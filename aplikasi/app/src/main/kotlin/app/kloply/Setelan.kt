package app.kloply

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.kloply.mesin.negara
import app.kloply.mesin.AturanStatus
import app.kloply.mesin.Bahasa

/** [kode] disimpan di HP. */
enum class ModeTampilan(val kode: String) { TERANG("terang"), GELAP("gelap") }

/** [IKUT_HP] sampai sakelarnya disentuh. [NYALA] adalah pilihan pengguna sendiri, jadi berlaku walau getar sentuhan HP-nya mati. */
enum class PilihanGetar { IKUT_HP, NYALA, MATI }

/** Pilihan pengguna di Lainnya. Setiap perubahan langsung berlaku dan tersimpan di HP. */
class Setelan(private val simpanan: SimpananDraf) {
    private var isi by mutableStateOf(simpanan.baca())

    /** Pilihan bawaan tidak ditulis, jadi bawaan yang baru ikut berlaku untuk yang belum pernah menggantinya. */
    private fun tulis(kunci: String, nilai: String?) {
        isi = if (nilai == null) isi - kunci else isi + (kunci to nilai)
        simpanan.tulis(isi)
    }

    /** Terang sampai pengguna memilih gelap (keputusan pemilik, 24 Des 2026). Pilihan lama "ikuti HP" dibaca sebagai terang. */
    var mode: ModeTampilan
        get() = ModeTampilan.entries.find { it.kode == isi["mode"] } ?: ModeTampilan.TERANG
        set(v) = tulis("mode", v.kode.takeIf { v != ModeTampilan.TERANG })

    /** Bunyi singkat saat ada aksi. HP dalam mode senyap tetap diam. */
    var suara: Boolean
        get() = isi["tanpa_suara"] == null
        set(v) = tulis("tanpa_suara", if (v) null else "1")

    /** Menambah pengaturan HP, tidak pernah menghidupkan gerakan yang dimatikan di sana. */
    var kurangiGerak: Boolean
        get() = isi["kurangi_gerak"] != null
        set(v) = tulis("kurangi_gerak", if (v) "1" else null)

    var getar: PilihanGetar
        get() = when {
            isi["tanpa_getar"] != null -> PilihanGetar.MATI
            isi["getar_nyala"] != null -> PilihanGetar.NYALA
            else -> PilihanGetar.IKUT_HP
        }
        set(v) {
            tulis("tanpa_getar", "1".takeIf { v == PilihanGetar.MATI })
            tulis("getar_nyala", "1".takeIf { v == PilihanGetar.NYALA })
        }

    /** Pengingat hitung stok lewat notifikasi HP. Mati sampai pengguna menyalakannya (kebijakan IZN-7). */
    var ingatkan: Boolean
        get() = isi["ingatkan"] != null
        set(v) = tulis("ingatkan", if (v) "1" else null)

    /** Notifikasi saat hitungan karyawan masuk. Mati sampai pengguna menyalakannya (kebijakan IZN-7). */
    var kabari: Boolean
        get() = isi["kabari"] != null
        set(v) = tulis("kabari", if (v) "1" else null)

    /** Stok awal yang hasilnya ingin dilihat lebih cepat ([Hitungan.id]), lihat [BukuHitungan.awalCepat]. */
    var hitungCepat: String?
        get() = isi["hitung_cepat"]
        set(v) = tulis("hitung_cepat", v)

    /** Cabang yang terakhir dibuka di HP ini. */
    var cabang: String
        get() = isi["cabang"] ?: Cabang.PERTAMA
        set(v) = tulis("cabang", v.takeIf { it != Cabang.PERTAMA })

    /** Dugaan pindah bahan yang sudah dijawab "Bukan pindah bahan" ([DugaPindah.kunci]); yang lama tersisih. */
    var bukanPindah: Set<String>
        get() = isi["bukan_pindah"]?.split('\n')?.toSet().orEmpty()
        set(v) = tulis("bukan_pindah", v.toList().takeLast(BANYAK_DUGAAN).joinToString("\n").ifEmpty { null })

    var pernahMintaNotifikasi: Boolean
        get() = isi["minta_notifikasi"] != null
        set(v) = tulis("minta_notifikasi", if (v) "1" else null)

    /** Laporan yang belum dikenal boleh dikirim ke server dan dibaca AI. Mati sampai pengguna menyetujuinya (kebijakan PRV-8). */
    var bacaInternet: Boolean
        get() = isi["baca_internet"] != null
        set(v) = tulis("baca_internet", if (v) "1" else null)

    var kaca: Boolean
        get() = isi["tanpa_kaca"] == null
        set(v) = tulis("tanpa_kaca", if (v) null else "1")

    /** Nilai minimal supaya sebuah bahan bisa ditandai Selisih besar (01_mekanisme.md §3) [D]. */
    var batasRp: Long
        get() = isi["batas_rp"]?.toLongOrNull() ?: BATAS_AWAL
        set(v) = tulis("batas_rp", v.toString().takeIf { v != BATAS_AWAL })

    /** Hanya terisi di Android 12 ke bawah; sejak Android 13 pilihannya disimpan sistem (BahasaHp.kt). */
    var bahasa: Bahasa?
        get() = Bahasa.entries.find { it.kode == isi["bahasa"] }
        set(v) = tulis("bahasa", v?.kode)

    val aturan: AturanStatus get() = AturanStatus(batasRp = batasRp)

    companion object {
        /** Menurut mata uang usahanya. */
        val BATAS_AWAL: Long get() = negara.mataUang.batas

        /** Untuk isi cadangan, yang negaranya bisa berbeda dari yang sedang dipakai di HP ini. */
        fun batasAwal(setup: Map<String, String>): Long = negaraDari(setup).mataUang.batas
        private const val BANYAK_DUGAAN = 40
    }
}
