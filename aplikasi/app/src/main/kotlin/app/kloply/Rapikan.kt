package app.kloply

import app.kloply.mesin.isiPasti
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.UUID

/** [pindah]: bahan yang digabung, dari id lamanya ke id yang dipakai. */
internal class Rapi(val isi: IsiCadangan, val pindah: Map<String, String>)

private fun jejak(jenis: String, asal: String): String = UUID.nameUUIDFromBytes("gabung|$jenis|$asal".toByteArray()).toString()

/**
 * Menyatukan yang dicatat dua kali karena dua HP mencatatnya sebelum saling tersambung. Hanya bergantung pada isinya, jadi kedua HP
 * sampai pada hasil yang sama tanpa saling membalas. Angka yang tidak dipakai selalu ditulis di riwayat perubahan [D].
 * [semula]: bahan di HP ini sebelumnya; yang sudah digabung HP lain dikenali dari namanya, supaya hitungan yang sedang berjalan ikut pindah.
 * [kepala]: cabang yang dipegang kepala cabang. Bahan dan nama cabang hanya digabung di HP pemilik, karena hanya ia yang boleh mengubahnya.
 */
internal fun rapikan(isi: IsiCadangan, zona: ZoneId, kini: Instant, kepala: String? = null, semula: List<Bahan> = emptyList()): Rapi {
    val ubah = ArrayList<Perubahan>()
    val pindah = HashMap<String, String>()
    val bahan = if (kepala == null) satukanBahan(isi.bahan, kini, pindah, ubah) else isi.bahan
    val menu = if (pindah.isEmpty()) isi.menu else isi.menu.map { m -> satukanResep(m.resep, pindah).let { if (it === m.resep) m else m.copy(resep = it) } }
    val ada = bahan.mapTo(HashSet()) { it.id }
    // Hitungan lama bisa menunjuk bahan yang sudah digabung di HP lain; namanya masih sama.
    val menurutNama = bahan.sortedWith(compareBy({ it.contoh }, { it.id })).asReversed().associate { (kunciNama(it.nama) to it.takar) to it.id }
    semula.filter { it.id !in ada && it.id !in pindah }.forEach { b -> menurutNama[kunciNama(b.nama) to b.takar]?.let { pindah[b.id] = it } }
    fun bahanDari(id: String, nama: String, takar: String): String = (pindah[id] ?: id).let { if (it in ada) it else menurutNama[kunciNama(nama) to takar] ?: it }

    val hitungan = isi.hitungan.map { h ->
        if (h.isi.all { bahanDari(it.bahanId, it.nama, it.takar) == it.bahanId }) h
        else h.copy(isi = h.isi.map { it.copy(bahanId = bahanDari(it.bahanId, it.nama, it.takar)) })
    }.groupBy { it.cabang to it.sampai }.values.map { satukanHitungan(it, ubah) }
    val penjualan = isi.penjualan.groupBy { it.cabang }.values.flatMap { satukanPenjualan(it, ubah) }
    val catatan = isi.catatan.groupBy { it.id }.values.map { l ->
        // Jenisnya diganti di satu HP selagi angkanya dibetulkan di HP lain.
        val dipakai = l.minBy { it.jenis.ordinal }
        fun Catatan.keadaan() = Keadaan(jumlah, satuan, nilaiRp, saat.atZone(zona).toLocalDate())
        l.filter { it !== dipakai }.forEach { x ->
            ubah += Perubahan(jejak("catatan", "${x.id}|${x.jenis.kode}|${x.jumlah}"), maxOf(x.saat, dipakai.saat), x.jenis.kode, x.nama, x.keadaan(), dipakai.keadaan(), x.cabang)
        }
        dipakai
    }
    val lain = namaiCabang(isi.tambahan, kepala).map { t ->
        when (t) {
            is UjiTakar -> bahanDari(t.bahanId, t.bahan, t.satuan).let { if (it == t.bahanId) t else t.copy(bahanId = it) }
            is CatatanTim -> pindah[t.bahanId]?.let { t.copy(bahanId = it) } ?: t
            is Dipantau -> if (t.isi.none { it in pindah }) t else t.copy(isi = t.isi.map { pindah[it] ?: it }.distinct())
            else -> t
        }
    }
    val baru = ubah.mapTo(HashSet()) { it.id }
    return Rapi(
        isi.copy(
            bahan = bahan, menu = menu, catatan = catatan, penjualan = penjualan, hitungan = hitungan,
            tambahan = if (ubah.isEmpty()) lain else lain.filterNot { it is Perubahan && it.id in baru } + ubah.distinctBy { it.id },
        ),
        pindah,
    )
}

/** Bahan dengan nama dan satuan takar yang sama. Yang takarannya berbeda dibiarkan: resepnya tidak bisa dipindahkan tanpa menebak. */
private fun satukanBahan(semua: List<Bahan>, kini: Instant, pindah: MutableMap<String, String>, ubah: MutableList<Perubahan>): List<Bahan> {
    val kembar = semua.groupBy { kunciNama(it.nama) to it.takar }.values.filter { it.size > 1 }
    if (kembar.isEmpty()) return semua
    val jadi = kembar.associate { l ->
        val urut = l.sortedWith(compareBy({ it.contoh }, { it.id }))
        val satu = urut.drop(1).fold(urut.first(), ::satukan)
        urut.drop(1).forEach { pindah[it.id] = satu.id }
        // Yang harganya belum pernah diisi tidak punya waktu.
        val saat = l.maxOf { it.hargaSaat }.let { if (it == Instant.EPOCH) kini else it }
        val hari = saat.atZone(ZoneOffset.UTC).toLocalDate()
        fun Bahan.keadaan() = Keadaan(isi, takar, harga, hari)
        urut.filter { it.keadaan() != satu.keadaan() }.forEach { x ->
            ubah += Perubahan(jejak("bahan", "${x.id}|${x.isi}|${x.harga}"), saat, "bahan", x.nama, x.keadaan(), satu.keadaan())
        }
        satu.id to satu
    }
    return semua.filter { it.id !in pindah }.map { b ->
        val x = jadi[b.id] ?: b
        val buatan = x.buatan ?: return@map x
        val resep = satukanResep(buatan.resep, pindah).let { r -> if (r.any { it.bahanId == x.id }) r.filter { it.bahanId != x.id } else r }
        if (resep === buatan.resep) x else x.copy(buatan = buatan.copy(resep = resep))
    }
}

/** Harga terbaru untuk kemasan yang sama, dan yang masih kosong diisi dari kembarannya. */
private fun satukan(a: Bahan, b: Bahan): Bahan {
    val harga = b.harga != null && b.kemasan == a.kemasan && b.isi == a.isi && (a.harga == null || b.hargaSaat > a.hargaSaat)
    val kemasan = if (b.kemasan == a.kemasan || isiPasti(b.kemasan, b.takar) != null) emptyMap() else mapOf(b.kemasan to b.isi)
    return a.copy(
        harga = if (harga) b.harga else a.harga, hargaSaat = if (harga) b.hargaSaat else a.hargaSaat, contoh = a.contoh && b.contoh,
        dihitung = a.dihitung ?: b.dihitung, bersih = a.bersih ?: b.bersih, ukuran = b.ukuran - a.kemasan + kemasan + a.ukuran,
        tempat = a.tempat ?: b.tempat, buatan = a.buatan ?: b.buatan,
    )
}

private fun satukanResep(resep: List<IsiResep>, pindah: Map<String, String>): List<IsiResep> =
    if (resep.none { it.bahanId in pindah }) resep
    else resep.groupBy { pindah[it.bahanId] ?: it.bahanId }.map { (id, l) -> IsiResep(id, l.mapNotNull { it.jumlah }.ifEmpty { null }?.sum()) }

/** Bahan yang dihitung di keduanya memakai yang lebih baru; bila saatnya sama, yang id hitungannya lebih besar. */
private fun satukanHitungan(semua: List<Hitungan>, ubah: MutableList<Perubahan>): Hitungan {
    val urut = semua.sortedBy { it.id }
    val awal = urut.first()
    if (urut.size == 1 && awal.isi.distinctBy { it.bahanId }.size == awal.isi.size) return awal
    val saat = urut.maxOf { it.saat }
    val isi = LinkedHashMap<String, Pair<Hitungan, IsiHitungan>>()
    urut.forEach { h ->
        h.isi.forEach { x ->
            val ada = isi[x.bahanId]
            val baru = h to x
            if (ada == null || x.saat >= ada.second.saat) isi[x.bahanId] = baru
            if (ada == null) return@forEach
            val (dipakai, lepas) = if (x.saat >= ada.second.saat) baru to ada else ada to baru
            fun IsiHitungan.keadaan() = Keadaan(jumlah, kemasan, null, awal.sampai)
            val (l, b) = lepas.second to dipakai.second
            if (l.jumlah != b.jumlah || l.kemasan != b.kemasan || l.isi != b.isi) {
                ubah += Perubahan(jejak("hitung", "${lepas.first.id}|${x.bahanId}|${l.jumlah}"), saat, Perubahan.HITUNG, l.nama, l.keadaan(), b.keadaan(), awal.cabang)
            }
        }
    }
    return awal.copy(saat = saat, isi = isi.values.map { it.second }, oleh = urut.flatMap { it.oleh }.distinct())
}

/** Tanggal yang tercatat dua kali memakai catatan yang lebih baru. */
private fun satukanPenjualan(semua: List<Penjualan>, ubah: MutableList<Perubahan>): List<Penjualan> {
    val tanggal = semua.sortedBy { it.rentang.dari }
    if (tanggal.zipWithNext().none { (a, b) -> a.rentang.bentrok(b.rentang) }) return semua
    val dipakai = ArrayList<Penjualan>()
    val lepas = HashSet<String>()
    semua.sortedWith(compareByDescending<Penjualan> { it.saat }.thenByDescending { it.id }).forEach { p ->
        val ganti = dipakai.find { it.rentang.bentrok(p.rentang) }
        if (ganti == null) {
            dipakai += p
            return@forEach
        }
        lepas += p.id
        fun Penjualan.keadaan() = Keadaan(porsi.toDouble(), "porsi", rupiah, rentang.dari)
        if (p.keadaan() != ganti.keadaan()) {
            ubah += Perubahan(jejak("jual", "${p.id}|${p.porsi}|${p.rupiah}"), maxOf(p.saat, ganti.saat), Perubahan.JUAL, "", p.keadaan(), ganti.keadaan(), p.cabang)
        }
    }
    return semua.filter { it.id !in lepas }
}

/** Dua cabang yang dibuat dengan nama sama di dua HP tetap bisa dibedakan. */
private fun namaiCabang(semua: List<Tambahan>, kepala: String?): List<Tambahan> {
    val buka = semua.filterIsInstance<Cabang>().filter { it.ditutup == null }.sortedWith(compareBy({ it.id != Cabang.PERTAMA }, { it.saat }, { it.id }))
    if (kepala != null || buka.distinctBy { kunciNama(it.nama) }.size == buka.size) return semua
    val dipakai = buka.mapTo(HashSet()) { kunciNama(it.nama) }
    val lewat = HashSet<String>()
    val nama = HashMap<String, String>()
    buka.filter { !lewat.add(kunciNama(it.nama)) }.forEach { c ->
        val baru = generateSequence(2) { it + 1 }.map { "${c.nama.trim().take(56)} $it" }.first { kunciNama(it) !in dipakai }
        dipakai += kunciNama(baru)
        nama[c.id] = baru
    }
    return semua.map { t -> if (t is Cabang) nama[t.id]?.let { t.copy(nama = it) } ?: t else t }
}
