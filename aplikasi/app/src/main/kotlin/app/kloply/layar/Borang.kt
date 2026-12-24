package app.kloply.layar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import app.kloply.Catatan
import app.kloply.JenisCatatan
import app.kloply.PilihanCepat
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.bacaRupiah
import app.kloply.mesin.rupiah
import app.kloply.mesin.satuanBaku
import app.kloply.mesin.satuanSah
import app.kloply.nilai
import java.time.LocalDate

/** Satu hal yang masih kurang, untuk kalimat di atas tombol simpan (butir 62). */
enum class Kurang { BAHAN, NAMA, SATUAN, JUMLAH, TOTAL }

/**
 * Isian belanja atau terbuang. Terpisah dari layarnya supaya isinya tetap ada
 * saat lembarnya tertutup sebelum disimpan (butir 86) atau HP diputar.
 */
class Borang(val jenis: JenisCatatan, val ubahId: String? = null) {
    /** Bahan dari pilihan cepat; null bila belum memilih atau memilih "Lainnya". */
    var pilihan by mutableStateOf<PilihanCepat?>(null)
        private set
    var lainnya by mutableStateOf(false)
        private set
    var nama by mutableStateOf("")
    var satuanLain by mutableStateOf<String?>(null)
    var jumlah by mutableStateOf("1")
        private set
    var jumlahBaru by mutableStateOf(true)
        private set
    var total by mutableStateOf("")
        private set
    var totalDiketik by mutableStateOf(false)
        private set
    /** Null: hari ini, atau tanggal aslinya bila membetulkan catatan lama. */
    var tanggal by mutableStateOf<LocalDate?>(null)
    /** Simpan juga ke belanja rutin. */
    var rutin by mutableStateOf(false)

    val belanja get() = jenis == JenisCatatan.BELANJA
    val namaAkhir get() = if (lainnya) nama.trim() else pilihan?.nama.orEmpty()
    val satuan get() = if (lainnya) satuanLain?.let(::satuanBaku)?.takeIf(::satuanSah).orEmpty() else pilihan?.satuan.orEmpty()
    val nilaiJumlah get() = bacaAngka(jumlah)?.takeIf { it > 0 }
    val nilaiTotal get() = bacaRupiah(total)

    /** Ada isian yang akan hilang bila lembarnya ditutup. */
    val berubah get() = !jumlahBaru || totalDiketik || tanggal != null || ubahId == null && (pilihan != null || lainnya)

    val kurang: Kurang?
        get() = when {
            pilihan == null && !lainnya -> Kurang.BAHAN
            namaAkhir.isEmpty() -> Kurang.NAMA
            satuan.isEmpty() -> Kurang.SATUAN
            nilaiJumlah == null -> Kurang.JUMLAH
            belanja && nilaiTotal == null -> Kurang.TOTAL
            else -> null
        }

    fun pilih(p: PilihanCepat?) {
        pilihan = p
        lainnya = p == null
        totalDiketik = false
        isiTotal()
    }

    fun ubahJumlah(teks: String) {
        jumlah = teks
        jumlahBaru = false
        isiTotal()
    }

    fun ubahTotal(teks: String) {
        total = teks
        totalDiketik = teks.isNotBlank()
    }

    /** Total mengikuti harga terakhir sampai pengguna mengetik totalnya sendiri. */
    private fun isiTotal() {
        if (!belanja || totalDiketik) return
        total = nilaiJumlah?.let { nilai(pilihan?.harga, it) }?.let(::rupiah).orEmpty()
    }

    /** Terbuang dinilai dengan harga terakhir; null bila harganya belum diketahui. */
    fun nilaiAkhir(): Long? = if (belanja) nilaiTotal else nilaiJumlah?.let { nilai(pilihan?.harga, it) }

    companion object {
        fun dari(c: Catatan) = Borang(c.jenis, c.id).apply {
            pilihan = PilihanCepat(c.nama, c.satuan, c.nilaiRp?.let { it / c.jumlah })
            jumlah = angka(c.jumlah)
            total = c.nilaiRp?.let(::rupiah).orEmpty()
        }

        val Penyimpan = listSaver<Borang?, String?>(
            save = { b ->
                if (b == null) emptyList() else listOf(
                    b.jenis.kode, b.ubahId, b.pilihan?.nama, b.pilihan?.satuan, b.pilihan?.harga?.toString(),
                    b.lainnya.toString(), b.nama, b.satuanLain, b.jumlah, b.jumlahBaru.toString(), b.total, b.totalDiketik.toString(),
                    b.tanggal?.toString(), b.rutin.toString(),
                )
            },
            restore = { l ->
                if (l.isEmpty()) null else Borang(JenisCatatan.entries.first { it.kode == l[0] }, l[1]).apply {
                    pilihan = l[2]?.let { PilihanCepat(it, l[3].orEmpty(), l[4]?.toDouble()) }
                    lainnya = l[5].toBoolean()
                    nama = l[6].orEmpty()
                    satuanLain = l[7]
                    jumlah = l[8].orEmpty()
                    jumlahBaru = l[9].toBoolean()
                    total = l[10].orEmpty()
                    totalDiketik = l[11].toBoolean()
                    tanggal = l[12]?.let(LocalDate::parse)
                    rutin = l[13].toBoolean()
                }
            },
        )
    }
}
