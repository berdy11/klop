package app.kloply

import app.kloply.mesin.Rentang
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.security.MessageDigest
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate

/**
 * Satu hal yang dicadangkan. [kunci] tetap selama datanya ada; [data] berganti bila datanya diubah. [cabang] null: berlaku untuk semua
 * cabang. [ke]: cabang tujuan, hanya untuk pindah bahan.
 */
class Butir(val jenis: String, id: String, val saat: Instant?, val data: JSONObject, val cabang: String? = null, val ke: String? = null) {
    val kunci = "$jenis:$id"
    val sidik: String by lazy { sidikTeks(data.toString()) }
}

internal fun sidikTeks(teks: String): String = MessageDigest.getInstance("SHA-256").digest(teks.toByteArray()).joinToString("") { "%02x".format(it) }

/**
 * Isi usaha di HP ini. Berubah menjadi [Butir] untuk dikirim, dan sebaliknya saat dikembalikan di HP baru.
 * Harga jual selalu di butirnya sendiri, karena nanti tidak boleh terbaca kepala cabang (server/usaha/README.md).
 */
data class IsiCadangan(
    val bahan: List<Bahan>,
    val menu: List<Menu>,
    val catatan: List<Catatan>,
    val penjualan: List<Penjualan>,
    val hitungan: List<Hitungan>,
    /** Isian persiapan: nama dan jenis usaha, jam hitung, dan langkah terakhirnya. */
    val setup: Map<String, String>,
    val batasRp: Long,
    /** Jawaban untuk nama di laporan kasir, supaya tidak ditanya ulang di HP baru. */
    val padanan: List<Padanan> = emptyList(),
    val tambahan: List<Tambahan> = emptyList(),
) {
    /** Sudah ada yang ditulis pengguna sendiri, bukan hanya contoh dari Kloply. */
    val milikSendiri: Boolean
        get() = catatan.isNotEmpty() || penjualan.isNotEmpty() || hitungan.isNotEmpty() || menu.any { !it.contoh } || bahan.any { !it.contoh }

    val namaUsaha: String get() = setup["nama"].orEmpty().trim()

    fun butir(): List<Butir> = buildList {
        bahan.forEach { b ->
            add(
                Butir(
                    "bahan", b.id, null,
                    json(
                        "id" to b.id, "nama" to b.nama, "takar" to b.takar, "kemasan" to b.kemasan, "isi" to b.isi, "harga" to b.harga,
                        "harga_saat" to b.hargaSaat.toEpochMilli(), "contoh" to b.contoh,
                        // Hanya ditulis bila dipilih, supaya cadangan bahan lain tidak ikut berubah.
                        *listOfNotNull(
                            b.dihitung?.let { "dihitung" to it }, b.bersih?.let { "bersih" to it }, b.ukuran.takeIf { it.isNotEmpty() }?.let { "ukuran" to json(*it.toSortedMap().toList().toTypedArray()) },
                            b.tempat?.let { "tempat" to it }, b.buatan?.let { "buatan" to it.data() },
                        ).toTypedArray(),
                    ),
                ),
            )
        }
        menu.forEach { m ->
            add(
                Butir(
                    "menu", m.id, null,
                    json(
                        "id" to m.id, "nama" to m.nama, "kelompok" to m.kelompok.kode, "urutan" to m.urutan, "contoh" to m.contoh, "arsip" to m.arsip,
                        *listOfNotNull(m.hasil?.let { "hasil" to it }).toTypedArray(),
                    ),
                ),
            )
            if (m.resep.isNotEmpty()) {
                add(Butir("resep", m.id, null, json("menu_id" to m.id, "isi" to larik(m.resep) { json("bahan_id" to it.bahanId, "jumlah" to it.jumlah) })))
            }
            if (m.hargaJual != null) add(Butir("harga_jual", "menu:${m.id}", null, json("menu_id" to m.id, "harga" to m.hargaJual)))
        }
        add(Butir("setelan", "usaha", null, json("setup" to json(*(setup - "kenal").toSortedMap().toList().toTypedArray()), "batas_rp" to batasRp)))
        if (padanan.isNotEmpty()) add(Butir("setelan", "padanan", null, json("isi" to larik(padanan) { json("nama" to it.nama, "menu_id" to it.menuId) })))
        tambahan.forEach { t ->
            add(
                when (t) {
                    // Keduanya ditulis dari cabang asal ke cabang tujuan, siapa pun yang mencatatnya.
                    is Pindah -> Butir("pindah", t.id, t.saat, t.data(), t.dari, t.ke)
                    is Terima -> Butir("terima", t.id, t.saat, t.data(), t.dari, t.ke)
                    else -> t.jenisButir.let { j -> Butir(j, t.kunci, null, t.isi(), t.cabang.takeIf { j == "setelan" }) }
                },
            )
        }
        catatan.forEach { c ->
            add(
                Butir(
                    c.jenis.butir, c.id, c.saat,
                    json(
                        "id" to c.id, "saat" to c.saat.toEpochMilli(), "jenis" to c.jenis.kode, "nama" to c.nama, "jumlah" to c.jumlah,
                        "satuan" to c.satuan, "nilai_rp" to c.nilaiRp, *milik(c.cabang),
                    ),
                    c.cabang,
                ),
            )
        }
        penjualan.forEach { p ->
            add(
                Butir(
                    "penjualan", p.id, p.saat,
                    json(
                        "id" to p.id, "dari" to p.rentang.dari.toString(), "sampai" to p.rentang.sampai.toString(), "saat" to p.saat.toEpochMilli(),
                        "isi" to larik(p.isi) { json("menu_id" to it.menuId, "nama" to it.nama, "jumlah" to it.jumlah) },
                        *listOfNotNull(
                            ("belum" to larik(p.belum) { json("nama" to it.nama, "jumlah" to it.jumlah) }).takeIf { p.belum.isNotEmpty() },
                            ("ekstra" to JSONArray(p.ekstra)).takeIf { p.ekstra.isNotEmpty() },
                        ).toTypedArray(),
                        *milik(p.cabang),
                    ),
                    p.cabang,
                ),
            )
            val harga = p.isi.filter { it.harga != null }
            val hargaBelum = p.belum.filter { it.harga != null }
            if (harga.isNotEmpty() || hargaBelum.isNotEmpty()) {
                add(
                    Butir(
                        "harga_jual", "penjualan:${p.id}", p.saat,
                        json(
                            "penjualan_id" to p.id, "isi" to larik(harga) { json("menu_id" to it.menuId, "harga" to it.harga) },
                            *listOfNotNull(
                                ("belum" to larik(hargaBelum) { json("nama" to it.nama, "harga" to it.harga) }).takeIf { hargaBelum.isNotEmpty() },
                            ).toTypedArray(),
                        ),
                    ),
                )
            }
        }
        hitungan.forEach { h ->
            add(
                Butir(
                    "hitung", h.id, h.saat,
                    json(
                        "id" to h.id, "sampai" to h.sampai.toString(), "saat" to h.saat.toEpochMilli(),
                        "isi" to larik(h.isi) {
                            json(
                                "bahan_id" to it.bahanId, "nama" to it.nama, "jumlah" to it.jumlah, "kemasan" to it.kemasan, "isi" to it.isi,
                                "takar" to it.takar, "harga" to it.harga, "saat" to it.saat.toEpochMilli(),
                            )
                        },
                        *milik(h.cabang),
                    ),
                    h.cabang,
                ),
            )
        }
    }

    companion object {
        /** Jenis yang berlaku untuk semua cabang; selebihnya milik satu cabang. */
        val BERSAMA = setOf("bahan", "menu", "resep", "harga_jual", "setelan")

        /**
         * Dari data terakhir tiap kunci. Yang tidak lengkap dilewati, supaya sisanya tetap kembali. [utuh]: hitungan yang batasnya sama
         * tidak dibuang salah satunya, karena digabung oleh [rapikan].
         */
        fun dari(data: Map<String, JSONObject>, utuh: Boolean = false): IsiCadangan {
            fun <T> semua(vararg jenis: String, ubah: (JSONObject) -> T?): List<T> =
                data.filterKeys { it.substringBefore(':') in jenis }.values.mapNotNull { o ->
                    try {
                        ubah(o)
                    } catch (_: JSONException) {
                        null
                    } catch (_: DateTimeException) {
                        null
                    } catch (_: IllegalArgumentException) {
                        null
                    }
                }

            val bahan = semua("bahan") { o ->
                Bahan(
                    o.getString("id"), o.getString("nama"), o.getString("takar"), o.getString("kemasan"), o.getDouble("isi"), o.bulat("harga"),
                    Instant.ofEpochMilli(o.getLong("harga_saat")), o.getBoolean("contoh"),
                    if (o.isNull("dihitung")) null else o.getBoolean("dihitung"),
                    o.pecahan("bersih")?.takeIf { it > 0 && it <= 1 }, o.optJSONObject("ukuran")?.ukuran().orEmpty(),
                    if (o.isNull("tempat")) null else o.getString("tempat"), o.optJSONObject("buatan")?.let(Buatan::dari),
                ).takeIf { it.isi > 0 }
            }.let { l ->
                // Isi resep masak yang bahannya tidak ikut kembali dilepas, supaya sisanya tetap bisa dihitung.
                val ada = l.mapTo(HashSet()) { it.id }
                l.map { b -> if (b.buatan == null) b else b.copy(buatan = b.buatan.copy(resep = b.buatan.resep.filter { it.bahanId in ada })) }
            }
            val adaBahan = bahan.map { it.id }.toSet()
            val menu = semua("menu") { o ->
                val id = o.getString("id")
                Menu(
                    id, o.getString("nama"), Kelompok.entries.find { it.kode == o.getString("kelompok") } ?: Kelompok.entries.first(),
                    data["harga_jual:menu:$id"]?.bulat("harga"),
                    data["resep:$id"]?.optJSONArray("isi").semua { r ->
                        IsiResep(r.getString("bahan_id"), r.pecahan("jumlah")).takeIf { it.bahanId in adaBahan }
                    },
                    o.getInt("urutan"), o.getBoolean("contoh"), o.getBoolean("arsip"), o.pecahan("hasil")?.takeIf { it >= 0 },
                )
            }
            val catatan = semua("belanja", "terbuang", "dikeluarkan", "retur") { o ->
                val jenis = JenisCatatan.entries.find { it.kode == o.getString("jenis") }
                val jumlah = o.getDouble("jumlah")
                if (jenis == null || jumlah <= 0) null
                else Catatan(o.getString("id"), Instant.ofEpochMilli(o.getLong("saat")), jenis, o.getString("nama"), jumlah, o.getString("satuan"), o.bulat("nilai_rp"), o.cabang())
            }
            val penjualan = semua("penjualan") { o ->
                val id = o.getString("id")
                val harga = data["harga_jual:penjualan:$id"]?.optJSONArray("isi").semua { it.getString("menu_id") to it.getLong("harga") }.toMap()
                val hargaBelum = data["harga_jual:penjualan:$id"]?.optJSONArray("belum").semua { it.getString("nama") to it.getLong("harga") }.toMap()
                Penjualan(
                    id, Rentang(LocalDate.parse(o.getString("dari")), LocalDate.parse(o.getString("sampai"))), Instant.ofEpochMilli(o.getLong("saat")),
                    o.getJSONArray("isi").semua { t ->
                        val menuId = t.getString("menu_id")
                        Terjual(menuId, t.getString("nama"), t.getLong("jumlah"), harga[menuId])
                    },
                    o.optJSONArray("belum").semua { b -> b.getString("nama").let { n -> BelumCocok(n, b.getLong("jumlah"), hargaBelum[n]) } }, o.cabang(),
                    o.optJSONArray("ekstra")?.let { l -> List(l.length()) { l.getString(it) } }.orEmpty(),
                )
            }
            val hitungan = semua("hitung") { o ->
                Hitungan(
                    o.getString("id"), LocalDate.parse(o.getString("sampai")), Instant.ofEpochMilli(o.getLong("saat")),
                    o.getJSONArray("isi").semua { b ->
                        IsiHitungan(
                            b.getString("bahan_id"), b.getString("nama"), b.getDouble("jumlah"), b.getString("kemasan"), b.getDouble("isi"),
                            b.getString("takar"), b.pecahan("harga"), Instant.ofEpochMilli(b.getLong("saat")),
                        )
                    },
                    cabang = o.cabang(),
                )
                // Di satu cabang, satu batas penjualan hanya punya satu hitungan; yang terakhir dikirim yang dipakai.
            }.let { l -> if (utuh) l else l.sortedByDescending { it.saat }.distinctBy { it.cabang to it.sampai } }
            val setelan = data["setelan:usaha"]
            val setup = setelan?.optJSONObject("setup")?.let { s -> s.keys().asSequence().associateWith { s.getString(it) } }.orEmpty()
            return IsiCadangan(
                bahan, menu, catatan, penjualan, hitungan, setup,
                setelan?.bulat("batas_rp") ?: Setelan.batasAwal(setup),
                data["setelan:padanan"]?.optJSONArray("isi").semua { p -> Padanan(p.getString("nama"), if (p.isNull("menu_id")) null else p.getString("menu_id")) },
                data.mapNotNull { (k, o) ->
                    try {
                        // Sebelum ada cabang, promo dan pesan antar dikirim sebagai setelan.
                        Tambahan.dari(k.removePrefix("setelan:").removePrefix("harga_jual:"), o)
                    } catch (_: JSONException) {
                        null
                    } catch (_: DateTimeException) {
                        null
                    } catch (_: IllegalArgumentException) {
                        null
                    }
                }.distinctBy { it.kunci },
            )
        }
    }
}

/** Jenisnya di cadangan. */
internal val JenisCatatan.butir: String
    get() = when {
        this == JenisCatatan.BELANJA -> "belanja"
        terbuang -> "terbuang"
        this == JenisCatatan.RETUR -> "retur"
        else -> "dikeluarkan"
    }

/** Cabang pertama tidak ditulis, supaya cadangan yang sudah ada tidak perlu dikirim ulang. */
private fun milik(cabang: String): Array<Pair<String, Any?>> = if (cabang == Cabang.PERTAMA) emptyArray() else arrayOf("cabang" to cabang)

private fun json(vararg isi: Pair<String, Any?>) = JSONObject().apply { isi.forEach { (k, v) -> put(k, v ?: JSONObject.NULL) } }

private fun <T> larik(isi: List<T>, ubah: (T) -> JSONObject) = JSONArray().apply { isi.forEach { put(ubah(it)) } }

internal fun <T> JSONArray?.semua(ubah: (JSONObject) -> T?): List<T> =
    if (this == null) emptyList() else (0 until length()).mapNotNull { ubah(getJSONObject(it)) }

private fun JSONObject.bulat(kunci: String): Long? = if (isNull(kunci)) null else getLong(kunci)

internal fun JSONObject.ukuran(): Map<String, Double> = keys().asSequence().associateWith { getDouble(it) }.filterValues { it > 0 }

internal fun JSONObject.kata(kunci: String): String? = if (isNull(kunci)) null else getString(kunci)

internal fun JSONObject.pecahan(kunci: String): Double? = if (isNull(kunci)) null else getDouble(kunci)
