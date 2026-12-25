package app.kloply

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import app.kloply.mesin.Rentang
import java.time.Instant
import java.time.LocalDate
import org.json.JSONObject

/**
 * SQLite bawaan Android, tanpa pustaka tambahan. Waktu disimpan sebagai UTC (butir 63).
 * Versi 1: catatan. Versi 2: bahan, menu, dan resep. Versi 3: penjualan. Versi 4: hitungan stok dan arsip menu. Versi 5: tanda cadangan. Versi 6: bahan yang dipilih sendiri untuk dihitung. Versi 7: nama yang menghitung lewat link.
 * Versi 8: nama di laporan kasir yang belum dicocokkan beserta jawabannya, hasil resep sekali buat, hasil bersih, satuan sendiri, tempat simpan, dan keterangan tambahan. Versi 9: resep masak bahan buatan sendiri. Perubahan berikutnya selalu lewat [onUpgrade], tanpa menghapus isi.
 */
class BasisData(konteks: Context) : SQLiteOpenHelper(konteks, "kloply.db", null, 9),
    SimpananCatatan, SimpananMenu, SimpananPenjualan, SimpananRiwayat, SimpananTambahan {
    override fun onConfigure(db: SQLiteDatabase) = db.setForeignKeyConstraintsEnabled(true)

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE catatan(
                id TEXT PRIMARY KEY, saat INTEGER NOT NULL, jenis TEXT NOT NULL, nama TEXT NOT NULL,
                jumlah REAL NOT NULL CHECK(jumlah > 0), satuan TEXT NOT NULL, nilai_rp INTEGER)""",
        )
        buatMenu(db)
        buatPenjualan(db)
        buatHitungan(db)
        buatCadangan(db)
        buatPadanan(db)
        buatTambahan(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, lama: Int, baru: Int) {
        if (lama < 2) {
            buatMenu(db)
            Contoh.bahan.forEach { tulis(db, "bahan", isi(it)) }
            Contoh.menu.forEach { tulis(db, it) }
        }
        if (lama < 3) buatPenjualan(db)
        if (lama in 2..3) db.execSQL("ALTER TABLE menu ADD COLUMN arsip INTEGER NOT NULL DEFAULT 0")
        if (lama < 4) buatHitungan(db)
        if (lama < 5) buatCadangan(db)
        if (lama in 2..5) db.execSQL("ALTER TABLE bahan ADD COLUMN dihitung INTEGER")
        if (lama in 4..6) db.execSQL("ALTER TABLE hitungan ADD COLUMN oleh TEXT")
        if (lama < 8) {
            buatPadanan(db)
            buatTambahan(db)
        }
        if (lama in 2..7) {
            db.execSQL("ALTER TABLE menu ADD COLUMN hasil REAL")
            // ukuran: {"sendok": 12.5}, isinya dalam satuan takar bahan itu.
            listOf("bersih REAL", "ukuran TEXT", "tempat TEXT").forEach { db.execSQL("ALTER TABLE bahan ADD COLUMN $it") }
        }
        if (lama in 2..8) db.execSQL("ALTER TABLE bahan ADD COLUMN buatan TEXT")
    }

    private fun buatMenu(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE bahan(
                id TEXT PRIMARY KEY, nama TEXT NOT NULL, takar TEXT NOT NULL, kemasan TEXT NOT NULL,
                isi REAL NOT NULL CHECK(isi > 0), harga INTEGER, harga_saat INTEGER NOT NULL, contoh INTEGER NOT NULL, dihitung INTEGER,
                bersih REAL, ukuran TEXT, tempat TEXT, buatan TEXT)""",
        )
        db.execSQL(
            """CREATE TABLE menu(
                id TEXT PRIMARY KEY, nama TEXT NOT NULL, kelompok TEXT NOT NULL, harga_jual INTEGER,
                urutan INTEGER NOT NULL, contoh INTEGER NOT NULL, arsip INTEGER NOT NULL DEFAULT 0, hasil REAL)""",
        )
        db.execSQL(
            """CREATE TABLE resep(
                menu_id TEXT NOT NULL REFERENCES menu(id) ON DELETE CASCADE, bahan_id TEXT NOT NULL REFERENCES bahan(id),
                jumlah REAL CHECK(jumlah > 0), urutan INTEGER NOT NULL, PRIMARY KEY(menu_id, bahan_id))""",
        )
    }

    /** menu_id tanpa REFERENCES: penjualan lama tetap ada walau menunya dihapus. Tanggal ditulis "2026-12-24". */
    private fun buatPenjualan(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE penjualan(
                id TEXT PRIMARY KEY, dari TEXT NOT NULL, sampai TEXT NOT NULL, saat INTEGER NOT NULL, CHECK(dari <= sampai))""",
        )
        db.execSQL(
            """CREATE TABLE terjual(
                penjualan_id TEXT NOT NULL REFERENCES penjualan(id) ON DELETE CASCADE, menu_id TEXT NOT NULL, nama TEXT NOT NULL,
                jumlah INTEGER NOT NULL CHECK(jumlah >= 0), harga INTEGER, urutan INTEGER NOT NULL, PRIMARY KEY(penjualan_id, menu_id))""",
        )
    }

    /** padanan.menu_id null: nama itu diabaikan. Tanpa REFERENCES, supaya jawabannya tetap ada walau menunya dihapus. */
    private fun buatPadanan(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE belum_cocok(
                penjualan_id TEXT NOT NULL REFERENCES penjualan(id) ON DELETE CASCADE, nama TEXT NOT NULL,
                jumlah INTEGER NOT NULL CHECK(jumlah >= 0), harga INTEGER, urutan INTEGER NOT NULL)""",
        )
        db.execSQL("CREATE TABLE padanan(kunci TEXT PRIMARY KEY, nama TEXT NOT NULL, menu_id TEXT)")
    }

    /** isi: JSON menurut jenisnya; lihat Tambahan.kt. */
    private fun buatTambahan(db: SQLiteDatabase) = db.execSQL("CREATE TABLE tambahan(kunci TEXT PRIMARY KEY, isi TEXT NOT NULL)")

    /** Isi kemasan dan harganya ikut disimpan, supaya hitungan lama tidak berubah saat kemasannya diganti. */
    private fun buatHitungan(db: SQLiteDatabase) {
        // oleh: satu nama per baris, atau null.
        db.execSQL("CREATE TABLE hitungan(id TEXT PRIMARY KEY, sampai TEXT NOT NULL UNIQUE, saat INTEGER NOT NULL, oleh TEXT)")
        db.execSQL(
            """CREATE TABLE hitungan_isi(
                hitungan_id TEXT NOT NULL REFERENCES hitungan(id) ON DELETE CASCADE, bahan_id TEXT NOT NULL, nama TEXT NOT NULL,
                jumlah REAL NOT NULL CHECK(jumlah >= 0), kemasan TEXT NOT NULL, isi REAL NOT NULL CHECK(isi > 0), takar TEXT NOT NULL,
                harga REAL, saat INTEGER NOT NULL, urutan INTEGER NOT NULL, PRIMARY KEY(hitungan_id, bahan_id))""",
        )
    }

    /** Yang sudah diterima server: sidik kosong berarti kabar penghapusannya sudah terkirim. */
    private fun buatCadangan(db: SQLiteDatabase) =
        db.execSQL("CREATE TABLE cadangan(kunci TEXT PRIMARY KEY, sidik TEXT NOT NULL, versi INTEGER NOT NULL)")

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
        baca("SELECT id, nama, takar, kemasan, isi, harga, harga_saat, contoh, dihitung, bersih, ukuran, tempat, buatan FROM bahan ORDER BY rowid") { k ->
            Bahan(
                k.getString(0), k.getString(1), k.getString(2), k.getString(3), k.getDouble(4), k.longAtauNull(5),
                Instant.ofEpochMilli(k.getLong(6)), k.getInt(7) == 1, if (k.isNull(8)) null else k.getInt(8) == 1,
                if (k.isNull(9)) null else k.getDouble(9), if (k.isNull(10)) emptyMap() else JSONObject(k.getString(10)).ukuran(),
                if (k.isNull(11)) null else k.getString(11), if (k.isNull(12)) null else Buatan.dari(JSONObject(k.getString(12))),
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
        put("dihitung", b.dihitung)
        put("bersih", b.bersih)
        put("ukuran", b.ukuran.takeIf { it.isNotEmpty() }?.let { JSONObject(it).toString() })
        put("tempat", b.tempat)
        put("buatan", b.buatan?.data()?.toString())
    }

    override fun hapusBahan(id: String) {
        writableDatabase.delete("bahan", "id = ?", arrayOf(id))
    }

    override fun bacaMenu(): List<Menu> {
        val resep = baca("SELECT menu_id, bahan_id, jumlah FROM resep ORDER BY urutan") { k ->
            k.getString(0) to IsiResep(k.getString(1), if (k.isNull(2)) null else k.getDouble(2))
        }.groupBy({ it.first }, { it.second })
        return baca("SELECT id, nama, kelompok, harga_jual, urutan, contoh, arsip, hasil FROM menu") { k ->
            Menu(
                k.getString(0), k.getString(1), Kelompok.entries.find { it.kode == k.getString(2) } ?: Kelompok.entries.first(),
                k.longAtauNull(3), resep[k.getString(0)].orEmpty(), k.getInt(4), k.getInt(5) == 1, k.getInt(6) == 1,
                if (k.isNull(7)) null else k.getDouble(7),
            )
        }
    }

    override fun simpanMenu(m: Menu) = sekaligus { db -> tulis(db, m) }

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
                put("arsip", m.arsip)
                put("hasil", m.hasil)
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

    override fun bacaPenjualan(): List<Penjualan> {
        val isi = baca("SELECT penjualan_id, menu_id, nama, jumlah, harga FROM terjual ORDER BY urutan") { k ->
            k.getString(0) to Terjual(k.getString(1), k.getString(2), k.getLong(3), k.longAtauNull(4))
        }.groupBy({ it.first }, { it.second })
        val belum = baca("SELECT penjualan_id, nama, jumlah, harga FROM belum_cocok ORDER BY urutan") { k ->
            k.getString(0) to BelumCocok(k.getString(1), k.getLong(2), k.longAtauNull(3))
        }.groupBy({ it.first }, { it.second })
        return baca("SELECT id, dari, sampai, saat FROM penjualan") { k ->
            Penjualan(
                k.getString(0), Rentang(LocalDate.parse(k.getString(1)), LocalDate.parse(k.getString(2))),
                Instant.ofEpochMilli(k.getLong(3)), isi[k.getString(0)].orEmpty(), belum[k.getString(0)].orEmpty(),
            )
        }
    }

    override fun bacaPadanan(): List<Padanan> =
        baca("SELECT nama, menu_id FROM padanan") { k -> Padanan(k.getString(0), if (k.isNull(1)) null else k.getString(1)) }

    override fun simpanPadanan(p: Padanan) {
        writableDatabase.replaceOrThrow(
            "padanan", null,
            ContentValues().apply {
                put("kunci", p.kunci)
                put("nama", p.nama)
                put("menu_id", p.menuId)
            },
        )
    }

    override fun hapusPadanan(kunci: String) {
        writableDatabase.delete("padanan", "kunci = ?", arrayOf(kunci))
    }

    override fun gantiPenjualan(buang: List<Penjualan>, baru: List<Penjualan>) = sekaligus { db ->
        buang.forEach { db.delete("penjualan", "id = ?", arrayOf(it.id)) }
        baru.forEach { p ->
            db.insertOrThrow(
                "penjualan", null,
                ContentValues().apply {
                    put("id", p.id)
                    put("dari", p.rentang.dari.toString())
                    put("sampai", p.rentang.sampai.toString())
                    put("saat", p.saat.toEpochMilli())
                },
            )
            p.isi.forEachIndexed { i, t ->
                db.insertOrThrow(
                    "terjual", null,
                    ContentValues().apply {
                        put("penjualan_id", p.id)
                        put("menu_id", t.menuId)
                        put("nama", t.nama)
                        put("jumlah", t.jumlah)
                        put("harga", t.harga)
                        put("urutan", i)
                    },
                )
            }
            p.belum.forEachIndexed { i, b ->
                db.insertOrThrow(
                    "belum_cocok", null,
                    ContentValues().apply {
                        put("penjualan_id", p.id)
                        put("nama", b.nama)
                        put("jumlah", b.jumlah)
                        put("harga", b.harga)
                        put("urutan", i)
                    },
                )
            }
        }
    }

    override fun bacaHitungan(): List<Hitungan> {
        val isi = baca("SELECT hitungan_id, bahan_id, nama, jumlah, kemasan, isi, takar, harga, saat FROM hitungan_isi ORDER BY urutan") { k ->
            k.getString(0) to IsiHitungan(
                k.getString(1), k.getString(2), k.getDouble(3), k.getString(4), k.getDouble(5), k.getString(6),
                if (k.isNull(7)) null else k.getDouble(7), Instant.ofEpochMilli(k.getLong(8)),
            )
        }.groupBy({ it.first }, { it.second })
        return baca("SELECT id, sampai, saat, oleh FROM hitungan") { k ->
            Hitungan(
                k.getString(0), LocalDate.parse(k.getString(1)), Instant.ofEpochMilli(k.getLong(2)), isi[k.getString(0)].orEmpty(),
                if (k.isNull(3)) emptyList() else k.getString(3).lines(),
            )
        }
    }

    override fun simpanHitungan(h: Hitungan) = sekaligus { db ->
        db.delete("hitungan", "id = ?", arrayOf(h.id))
        db.insertOrThrow(
            "hitungan", null,
            ContentValues().apply {
                put("id", h.id)
                put("sampai", h.sampai.toString())
                put("saat", h.saat.toEpochMilli())
                put("oleh", h.oleh.joinToString("\n").ifEmpty { null })
            },
        )
        h.isi.forEachIndexed { i, b ->
            db.insertOrThrow(
                "hitungan_isi", null,
                ContentValues().apply {
                    put("hitungan_id", h.id)
                    put("bahan_id", b.bahanId)
                    put("nama", b.nama)
                    put("jumlah", b.jumlah)
                    put("kemasan", b.kemasan)
                    put("isi", b.isi)
                    put("takar", b.takar)
                    put("harga", b.harga)
                    put("saat", b.saat.toEpochMilli())
                    put("urutan", i)
                },
            )
        }
    }

    override fun hapusHitungan(id: String) {
        writableDatabase.delete("hitungan", "id = ?", arrayOf(id))
    }

    override fun bacaTambahan(): List<Tambahan> = baca("SELECT kunci, isi FROM tambahan") { k -> Tambahan.dari(k.getString(0), JSONObject(k.getString(1))) }

    override fun simpanTambahan(t: Tambahan) {
        writableDatabase.replaceOrThrow("tambahan", null, ContentValues().apply { put("kunci", t.kunci); put("isi", t.data().toString()) })
    }

    override fun hapusTambahan(kunci: String) {
        writableDatabase.delete("tambahan", "kunci = ?", arrayOf(kunci))
    }

    fun bacaTanda(): Map<String, Tanda> =
        baca("SELECT kunci, sidik, versi FROM cadangan") { k -> k.getString(0) to Tanda(k.getString(1), k.getInt(2)) }.toMap()

    fun simpanTanda(isi: Map<String, Tanda>) = sekaligus { db -> tulisTanda(db, isi) }

    private fun tulisTanda(db: SQLiteDatabase, isi: Map<String, Tanda>) = isi.forEach { (kunci, t) ->
        db.replaceOrThrow(
            "cadangan", null,
            ContentValues().apply {
                put("kunci", kunci)
                put("sidik", t.sidik)
                put("versi", t.versi)
            },
        )
    }

    fun kosongkanTanda() {
        writableDatabase.delete("cadangan", null, null)
    }

    /** Mengganti seluruh isi HP dengan isi cadangan: semuanya berganti, atau tidak sama sekali. */
    fun gantiSemua(isi: IsiCadangan, tanda: Map<String, Tanda>) = sekaligus { db ->
        listOf("catatan", "penjualan", "hitungan", "menu", "bahan", "cadangan", "padanan", "tambahan").forEach { db.delete(it, null, null) }
        isi.bahan.forEach(::simpanBahan)
        isi.menu.forEach { tulis(db, it) }
        isi.catatan.forEach(::simpan)
        gantiPenjualan(emptyList(), isi.penjualan)
        isi.padanan.forEach(::simpanPadanan)
        isi.hitungan.forEach(::simpanHitungan)
        isi.tambahan.forEach(::simpanTambahan)
        tulisTanda(db, tanda)
    }

    private fun sekaligus(kerja: (SQLiteDatabase) -> Unit) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            kerja(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
