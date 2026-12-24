package app.kloply.layar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import app.kloply.Bahan
import app.kloply.Kelompok
import app.kloply.Menu
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.bacaRupiah
import app.kloply.mesin.hasilBersih
import app.kloply.mesin.isiPasti
import app.kloply.mesin.rupiah
import app.kloply.mesin.satuanBaku
import app.kloply.mesin.satuanSah
import kotlin.math.roundToLong

/** Isian lembar menu. [id] null berarti menu baru; [ubahNama] false berarti lembar rincian dengan harga jual saja. */
class IsianMenu(val id: String?, val ubahNama: Boolean, nama: String, kelompok: Kelompok, harga: String) {
    var nama by mutableStateOf(nama)
    var kelompok by mutableStateOf(kelompok)
    var harga by mutableStateOf(harga)

    val hargaJual get() = bacaRupiah(harga)

    /** Kosong boleh, tetapi tulisan yang bukan angka tidak dibuang diam-diam. */
    val hargaSalah get() = harga.isNotBlank() && hargaJual == null

    fun berubah(lama: Menu?) =
        if (lama == null) nama.isNotBlank() || harga.isNotBlank()
        else nama.trim() != lama.nama || kelompok != lama.kelompok || hargaJual != lama.hargaJual || hargaSalah

    companion object {
        fun dari(m: Menu, ubahNama: Boolean) = IsianMenu(m.id, ubahNama, m.nama, m.kelompok, m.hargaJual?.let(::rupiah).orEmpty())

        val Penyimpan = listSaver<IsianMenu?, String?>(
            save = { i -> if (i == null) emptyList() else listOf(i.id, i.ubahNama.toString(), i.nama, i.kelompok.name, i.harga) },
            restore = { l ->
                if (l.isEmpty()) null else IsianMenu(l[0], l[1].toBoolean(), l[2].orEmpty(), Kelompok.valueOf(l[3]!!), l[4].orEmpty())
            },
        )
    }
}

/** Isian harga satu bahan: harga di nota, kemasannya, dan isi satu kemasan dalam satuan takar. */
class IsianHarga(
    val bahanId: String,
    val takar: String,
    harga: String,
    kemasan: String,
    isi: String,
    /** Hasil bersih yang sudah tersimpan. */
    bersih: Double? = null,
    menimbang: Boolean = false,
    sebelum: String = "",
    sesudah: String = "",
) {
    var harga by mutableStateOf(harga)
    var kemasan by mutableStateOf(kemasan)
    var isi by mutableStateOf(isi)

    var bersih by mutableStateOf(bersih)
    var menimbang by mutableStateOf(menimbang)
    var sebelum by mutableStateOf(sebelum)
    var sesudah by mutableStateOf(sesudah)

    val hargaRp get() = bacaRupiah(harga)
    val satuan get() = satuanBaku(kemasan)
    val isiKemasan get() = if (satuanSah(satuan)) isiPasti(satuan, takar) ?: bacaAngka(isi)?.takeIf { it > 0 } else null

    /** Kolom timbang yang dibuka tetapi dibiarkan kosong tidak mengubah apa-apa. */
    val ditimbang get() = menimbang && (sebelum.isNotBlank() || sesudah.isNotBlank())
    val hasilTimbang get() = hasilBersih(bacaAngka(sebelum), bacaAngka(sesudah))
    val bersihAkhir get() = if (ditimbang) hasilTimbang?.takeIf { it < 1 } else bersih
    val perSatuan get() = isiKemasan?.let { i -> hargaRp?.let { it / i } }

    fun sama(lain: IsianHarga) = harga == lain.harga && satuan == lain.satuan && isi == lain.isi && bersih == lain.bersih && !ditimbang

    companion object {
        fun dari(b: Bahan, hargaKemasan: Double?) = IsianHarga(
            b.id, b.takar, hargaKemasan?.let { rupiah(it.roundToLong()) }.orEmpty(), b.kemasan,
            if (isiPasti(b.kemasan, b.takar) == null) angka(b.isi) else "", b.bersih,
        )

        val Penyimpan = listSaver<IsianHarga?, String>(
            save = { i ->
                if (i == null) emptyList()
                else listOf(i.bahanId, i.takar, i.harga, i.kemasan, i.isi, i.bersih?.toString().orEmpty(), i.menimbang.toString(), i.sebelum, i.sesudah)
            },
            restore = { l -> if (l.isEmpty()) null else IsianHarga(l[0], l[1], l[2], l[3], l[4], l[5].toDoubleOrNull(), l[6].toBoolean(), l[7], l[8]) },
        )
    }
}
