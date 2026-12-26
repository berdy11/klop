package app.kloply

import android.database.sqlite.SQLiteDatabase

/** Meniru basis data di HP yang aplikasinya belum diperbarui: kebalikan dari onUpgrade di BasisData.kt. */
internal fun SQLiteDatabase.turunkan(ke: Int) {
    fun buang(vararg tabel: String) = tabel.forEach { execSQL("DROP TABLE $it") }
    fun buangKolom(tabel: String, vararg kolom: String) = kolom.forEach { execSQL("ALTER TABLE $tabel DROP COLUMN $it") }
    if (ke in 3..10) buangKolom("penjualan", "ekstra")
    if (ke < 10) {
        execSQL("ALTER TABLE hitungan RENAME TO hitungan_baru")
        execSQL("CREATE TABLE hitungan(id TEXT PRIMARY KEY, sampai TEXT NOT NULL UNIQUE, saat INTEGER NOT NULL, oleh TEXT)")
        execSQL("INSERT INTO hitungan SELECT id, sampai, saat, oleh FROM hitungan_baru")
        execSQL("CREATE TABLE isi_lama AS SELECT * FROM hitungan_isi")
        execSQL("DROP TABLE hitungan_isi")
        execSQL(
            "CREATE TABLE hitungan_isi(hitungan_id TEXT NOT NULL REFERENCES hitungan(id) ON DELETE CASCADE, bahan_id TEXT NOT NULL, nama TEXT NOT NULL, jumlah REAL NOT NULL, " +
                "kemasan TEXT NOT NULL, isi REAL NOT NULL, takar TEXT NOT NULL, harga REAL, saat INTEGER NOT NULL, urutan INTEGER NOT NULL)",
        )
        execSQL("INSERT INTO hitungan_isi SELECT * FROM isi_lama")
        buang("isi_lama", "hitungan_baru")
        buangKolom("cadangan", "cabang", "ke")
        buangKolom("catatan", "cabang")
        buangKolom("penjualan", "cabang")
    }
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
