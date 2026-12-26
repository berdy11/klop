package app.kloply

import java.time.Instant
import kotlin.math.roundToLong

// Mencatat, membetulkan, dan menghapus pemindahan bahan. Setiap perubahan meninggalkan jejak, dan hasilnya untuk mengurungkan.

/** [sampai]: barangnya sudah diterima, jadi kedua sisinya langsung tercatat. */
fun Usaha.catatPindah(dari: String, ke: String, nama: String, jumlah: Double, satuan: String, saat: Instant, sampai: Boolean): DuaSisi {
    val p = Pindah(tambahan.idBaru(), saat, dari, ke, nama, jumlah, satuan, hargaDi(dari, nama, satuan)?.let { (it * jumlah).roundToLong() })
    val t = if (sampai) Terima(p.id, saat, dari, ke, nama, jumlah, satuan) else null
    tambahan.simpan(p)
    t?.let(tambahan::simpan)
    return DuaSisi(p, t)
}

/** Mengurungkan [catatPindah]; tidak perlu jejak. */
fun Usaha.batalkanPindah(d: DuaSisi) {
    d.pindah?.let(tambahan::hapus)
    d.terima?.let(tambahan::hapus)
}

/** Yang diterima ikut berubah selama angkanya memang sama dengan yang dikirim: yang dibetulkan satu salah ketik, bukan dua. */
fun Usaha.ubahPindah(d: DuaSisi, jumlah: Double, saat: Instant): () -> Unit {
    val lama = d.pindah ?: return {}
    val baru = lama.copy(jumlah = jumlah, saat = saat, nilaiRp = lama.nilaiRp?.let { (it / lama.jumlah * jumlah).roundToLong() })
    val terima = d.terima?.let { t ->
        t.copy(jumlah = if (t.jumlah == lama.jumlah) jumlah else t.jumlah, saat = if (t.saat == lama.saat) saat else maxOf(t.saat, saat))
    }
    return ganti(d, DuaSisi(baru, terima))
}

/** [jumlah] 0: tidak sampai. Null: masih di jalan. */
fun Usaha.terimaPindah(d: DuaSisi, jumlah: Double?, saat: Instant): () -> Unit =
    ganti(d, d.copy(terima = jumlah?.let { Terima(d.id, maxOf(saat, d.pindah?.saat ?: saat), d.dari, d.ke, d.nama, it, d.satuan) }))

fun Usaha.hapusPindah(d: DuaSisi): () -> Unit = ganti(d, DuaSisi(null, null))

private fun Usaha.ganti(lama: DuaSisi, baru: DuaSisi): () -> Unit {
    val zona = riwayat.zona
    val lepas = listOfNotNull(
        lama.pindah?.let { tambahan.diubah(it, baru.pindah, zona) },
        // Penerimaan pertama bukan perubahan.
        lama.terima?.let { tambahan.diubah(it, baru.terima, zona) },
    )
    fun pasang(ada: DuaSisi, jadi: DuaSisi) {
        if (jadi.pindah != null) tambahan.simpan(jadi.pindah) else ada.pindah?.let(tambahan::hapus)
        if (jadi.terima != null) tambahan.simpan(jadi.terima) else ada.terima?.let(tambahan::hapus)
    }
    pasang(lama, baru)
    return { pasang(baru, lama); lepas.forEach { it() } }
}

/** Sisa di hitungan stok terakhir cabang [id], supaya jumlah yang salah ketik terlihat. Null bila kemasannya berbeda atau belum dihitung. */
fun Usaha.stokTerakhir(id: String, nama: String, satuan: String): Double? =
    riwayat.semua.lastOrNull { it.cabang == id }?.isi?.find { samaNama(it.nama, nama) && it.kemasan == satuan }?.jumlah

/** Menamai tempat pertama bila belum pernah, lalu menambah cabang baru. */
fun Usaha.tambahCabang(namaPertama: String, nama: String): Cabang {
    val kini = tambahan.sekarang()
    if (semuaCabang.none { it.id == Cabang.PERTAMA }) tambahan.simpan(Cabang(Cabang.PERTAMA, kini, namaPertama.trim()))
    return Cabang(tambahan.idBaru(), kini, nama.trim()).also(tambahan::simpan)
}

/** Yang masih di jalan dari atau ke cabang [id]. */
/** Cabang asal atau tujuannya yang sudah ditutup. Null: catatannya masih bisa diubah. */
fun Usaha.sudahDitutup(d: DuaSisi): Cabang? = semuaCabang.find { it.ditutup != null && (it.id == d.dari || it.id == d.ke) }

fun Usaha.diJalan(id: String): Int = tambahan.semuaPindah.count { it.diJalan && (it.dari == id || it.ke == id) }

/** Jadwal hitung stok terdekat, dan cabang yang jadwalnya saat itu. [cabang] kosong bila usahanya hanya punya satu tempat. */
data class JadwalIngat(val saat: Instant, val cabang: List<Cabang>)

/** Yang sudah lewat lebih dari sehari tidak diingatkan lagi, supaya cabang lain tetap kebagian [D]. */
fun Usaha.jadwalIngat(): JadwalIngat? {
    if (!bercabang) return (riwayat.berikut ?: riwayat.pertama)?.let { JadwalIngat(it.toInstant(), emptyList()) }
    val semua = cabangBuka.mapNotNull { c -> (riwayat.berikut(c.id) ?: riwayat.pertama)?.toInstant()?.let { c to it } }
    val saat = semua.map { it.second }.let { l -> l.filter { it.plusSeconds(86_400) > riwayat.sekarang().toInstant() }.minOrNull() ?: l.minOrNull() } ?: return null
    return JadwalIngat(saat, semua.filter { it.second == saat }.map { it.first })
}
