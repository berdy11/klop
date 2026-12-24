package app.kloply

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.kloply.mesin.AturanStatus

/** [kode] disimpan di HP. */
enum class ModeTampilan(val kode: String, @param:StringRes val nama: Int) {
    TERANG("terang", R.string.mode_terang),
    GELAP("gelap", R.string.mode_gelap),
    IKUT("ikut", R.string.mode_ikut),
}

/** Pilihan pengguna di Lainnya. Setiap perubahan langsung berlaku dan tersimpan di HP. */
class Setelan(private val simpanan: SimpananDraf) {
    private var isi by mutableStateOf(simpanan.baca())

    /** Pilihan bawaan tidak ditulis, jadi bawaan yang baru ikut berlaku untuk yang belum pernah menggantinya. */
    private fun tulis(kunci: String, nilai: String?) {
        isi = if (nilai == null) isi - kunci else isi + (kunci to nilai)
        simpanan.tulis(isi)
    }

    /** Bawaannya mengikuti HP (desain/01_visual_warna.md §2.3). */
    var mode: ModeTampilan
        get() = ModeTampilan.entries.find { it.kode == isi["mode"] } ?: ModeTampilan.IKUT
        set(v) = tulis("mode", v.kode.takeIf { v != ModeTampilan.IKUT })

    /** Menambah pengaturan HP, tidak pernah menghidupkan gerakan yang dimatikan di sana. */
    var kurangiGerak: Boolean
        get() = isi["kurangi_gerak"] != null
        set(v) = tulis("kurangi_gerak", if (v) "1" else null)

    var getar: Boolean
        get() = isi["tanpa_getar"] == null
        set(v) = tulis("tanpa_getar", if (v) null else "1")

    var kaca: Boolean
        get() = isi["tanpa_kaca"] == null
        set(v) = tulis("tanpa_kaca", if (v) null else "1")

    /** Nilai minimal supaya sebuah bahan bisa ditandai Selisih besar (01_mekanisme.md §3) [D]. */
    var batasRp: Long
        get() = isi["batas_rp"]?.toLongOrNull() ?: BATAS_AWAL
        set(v) = tulis("batas_rp", v.toString().takeIf { v != BATAS_AWAL })

    val aturan: AturanStatus get() = AturanStatus(batasRp = batasRp)

    companion object { val BATAS_AWAL = AturanStatus().batasRp }
}
