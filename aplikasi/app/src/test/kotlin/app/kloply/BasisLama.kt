package app.kloply

import android.database.sqlite.SQLiteDatabase

/** Meniru basis data di HP yang aplikasinya belum diperbarui: kebalikan dari onUpgrade di BasisData.kt. */
internal fun SQLiteDatabase.turunkan(ke: Int) {
    fun buang(vararg tabel: String) = tabel.forEach { execSQL("DROP TABLE $it") }
    fun buangKolom(tabel: String, vararg kolom: String) = kolom.forEach { execSQL("ALTER TABLE $tabel DROP COLUMN $it") }
    if (ke < 9) buangKolom("bahan", "buatan")
    if (ke < 8) {
        buang("belum_cocok", "padanan", "tambahan")
        buangKolom("menu", "hasil")
        buangKolom("bahan", "bersih", "ukuran", "tempat")
    }
    if (ke in 4..6) buangKolom("hitungan", "oleh")
    if (ke < 6) buangKolom("bahan", "dihitung")
    if (ke < 5) buang("cadangan")
    if (ke < 4) {
        buang("hitungan_isi", "hitungan")
        buangKolom("menu", "arsip")
    }
    if (ke < 3) buang("terjual", "penjualan")
    version = ke
}
