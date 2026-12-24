package app.kloply

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.Instant

/**
 * SQLite bawaan Android, tanpa pustaka tambahan. Waktu disimpan sebagai UTC (butir 63).
 * Versi 1: catatan. Versi 2: bahan, menu, dan resep. Perubahan berikutnya selalu lewat [onUpgrade], tanpa menghapus isi.
 */
class BasisData(konteks: Context) : SQLiteOpenHelper(konteks, "kloply.db", null, 2), SimpananCatatan, SimpananMenu {
    override fun onConfigure(db: SQLiteDatabase) = db.setForeignKeyConstraintsEnabled(true)

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE catatan(
                id TEXT PRIMARY KEY, saat INTEGER NOT NULL, jenis TEXT NOT NULL, nama TEXT NOT NULL,
                jumlah REAL NOT NULL CHECK(jumlah > 0), satuan TEXT NOT NULL, nilai_rp INTEGER)""",
        )
        buatMenu(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, lama: Int, baru: Int) {
        if (lama < 2) buatMenu(db)
    }

    private fun buatMenu(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE bahan(
                id TEXT PRIMARY KEY, nama TEXT NOT NULL, takar TEXT NOT NULL, kemasan TEXT NOT NULL,
                isi REAL NOT NULL CHECK(isi > 0), harga INTEGER, harga_saat INTEGER NOT NULL, contoh INTEGER NOT NULL)""",
        )
        db.execSQL(
            """CREATE TABLE menu(
                id TEXT PRIMARY KEY, nama TEXT NOT NULL, kelompok TEXT NOT NULL, harga_jual INTEGER,
                urutan INTEGER NOT NULL, contoh INTEGER NOT NULL)""",
        )
        db.execSQL(
            """CREATE TABLE resep(
                menu_id TEXT NOT NULL REFERENCES menu(id) ON DELETE CASCADE, bahan_id TEXT NOT NULL REFERENCES bahan(id),
                jumlah REAL CHECK(jumlah > 0), urutan INTEGER NOT NULL, PRIMARY KEY(menu_id, bahan_id))""",
        )
        Contoh.bahan.forEach { tulis(db, "bahan", isi(it)) }
        Contoh.menu.forEach { tulis(db, it) }
    }

    private fun <T> baca(sql: String, vararg nilai: String, ubah: (Cursor) -> T?): List<T> =
        readableDatabase.rawQuery(sql, nilai).use { k -> buildList { while (k.moveToNext()) ubah(k)?.let(::add) } }

    private fun Cursor.longAtauNull(i: Int) = if (isNull(i)) null else getLong(i)

    /** UPDATE dulu, baru INSERT: REPLACE akan menghapus barisnya dan ikut menghapus resepnya. */
    private fun tulis(db: SQLiteDatabase, tabel: String, nilai: ContentValues) {
        if (db.update(tabel, nilai, "id = ?", arrayOf(nilai.getAsString("id"))) == 0) db.insertOrThrow(tabel, null, nilai)
    }

    override fun baca(): List<Catatan> =
        baca("SELECT id, saat, jenis, nama, jumlah, satuan, nilai_rp FROM catatan") { k ->
            JenisCatatan.entries.find { it.kode == k.getString(2) }?.let { jenis ->
                Catatan(
                    k.getString(0), Instant.ofEpochMilli(k.getLong(1)), jenis, k.getString(3),
                    k.getDouble(4), k.getString(5), k.longAtauNull(6),
                )
            }
        }

    override fun simpan(c: Catatan) = tulis(
        writableDatabase, "catatan",
        ContentValues().apply {
            put("id", c.id)
            put("saat", c.saat.toEpochMilli())
            put("jenis", c.jenis.kode)
            put("nama", c.nama)
            put("jumlah", c.jumlah)
            put("satuan", c.satuan)
            put("nilai_rp", c.nilaiRp)
        },
    )

    override fun hapus(id: String) {
        writableDatabase.delete("catatan", "id = ?", arrayOf(id))
    }

    override fun bacaBahan(): List<Bahan> =
        baca("SELECT id, nama, takar, kemasan, isi, harga, harga_saat, contoh FROM bahan ORDER BY rowid") { k ->
            Bahan(
                k.getString(0), k.getString(1), k.getString(2), k.getString(3), k.getDouble(4), k.longAtauNull(5),
                Instant.ofEpochMilli(k.getLong(6)), k.getInt(7) == 1,
            )
        }

    override fun simpanBahan(b: Bahan) = tulis(writableDatabase, "bahan", isi(b))

    private fun isi(b: Bahan) = ContentValues().apply {
        put("id", b.id)
        put("nama", b.nama)
        put("takar", b.takar)
        put("kemasan", b.kemasan)
        put("isi", b.isi)
        put("harga", b.harga)
        put("harga_saat", b.hargaSaat.toEpochMilli())
        put("contoh", b.contoh)
    }

    override fun hapusBahan(id: String) {
        writableDatabase.delete("bahan", "id = ?", arrayOf(id))
    }

    override fun bacaMenu(): List<Menu> {
        val resep = baca("SELECT menu_id, bahan_id, jumlah FROM resep ORDER BY urutan") { k ->
            k.getString(0) to IsiResep(k.getString(1), if (k.isNull(2)) null else k.getDouble(2))
        }.groupBy({ it.first }, { it.second })
        return baca("SELECT id, nama, kelompok, harga_jual, urutan, contoh FROM menu") { k ->
            Menu(
                k.getString(0), k.getString(1), Kelompok.entries.find { it.kode == k.getString(2) } ?: Kelompok.entries.first(),
                k.longAtauNull(3), resep[k.getString(0)].orEmpty(), k.getInt(4), k.getInt(5) == 1,
            )
        }
    }

    override fun simpanMenu(m: Menu) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            tulis(db, m)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun tulis(db: SQLiteDatabase, m: Menu) {
        tulis(
            db, "menu",
            ContentValues().apply {
                put("id", m.id)
                put("nama", m.nama)
                put("kelompok", m.kelompok.kode)
                put("harga_jual", m.hargaJual)
                put("urutan", m.urutan)
                put("contoh", m.contoh)
            },
        )
        db.delete("resep", "menu_id = ?", arrayOf(m.id))
        m.resep.forEachIndexed { i, r ->
            db.insertOrThrow(
                "resep", null,
                ContentValues().apply {
                    put("menu_id", m.id)
                    put("bahan_id", r.bahanId)
                    put("jumlah", r.jumlah)
                    put("urutan", i)
                },
            )
        }
    }

    override fun hapusMenu(id: String) {
        writableDatabase.delete("menu", "id = ?", arrayOf(id))
    }
}
