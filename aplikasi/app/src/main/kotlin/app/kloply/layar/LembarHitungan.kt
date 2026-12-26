package app.kloply.layar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.Hitungan
import app.kloply.IsiHitungan
import app.kloply.R
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.hariTanggalPendek
import app.kloply.mesin.satuanTampil
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianLangkah
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama

/** Angka hitungan lama yang sedang dibetulkan. Kosong berarti bahan itu tidak dihitung, bukan 0. */
class IsianHitungan(val id: String, awal: Map<String, String>) {
    private val isi = mutableStateMapOf<String, String>().apply { putAll(awal) }

    fun teks(b: IsiHitungan) = isi[b.bahanId].orEmpty()

    fun tulis(b: IsiHitungan, t: String) { isi[b.bahanId] = t }

    fun geser(b: IsiHitungan, arah: Int) = tulis(b, angka(maxOf(0.0, (bacaAngka(teks(b)) ?: 0.0) + arah)))

    fun salah(b: IsiHitungan) = teks(b).isNotBlank() && bacaAngka(teks(b)) == null

    fun hasil(h: Hitungan) = h.isi.mapNotNull { b -> bacaAngka(teks(b))?.let { if (teks(b) == angka(b.jumlah)) b else b.copy(jumlah = it) } }

    fun berubah(h: Hitungan) = h.isi.any { teks(it) != angka(it.jumlah) }

    companion object {
        fun dari(h: Hitungan) = IsianHitungan(h.id, h.isi.associate { it.bahanId to angka(it.jumlah) })

        val Penyimpan = listSaver<IsianHitungan?, String>(
            save = { i -> if (i == null) emptyList() else listOf(i.id) + i.isi.flatMap { listOf(it.key, it.value) } },
            restore = { l -> if (l.isEmpty()) null else IsianHitungan(l[0], l.drop(1).chunked(2).associate { it[0] to it[1] }) },
        )
    }
}

/** Satu hitungan yang sudah dikirim, untuk dilihat, dibetulkan, atau dihapus. */
@Composable
fun LembarHitungan(h: Hitungan, isian: IsianHitungan, waktu: String, onTutup: () -> Unit, onSimpan: () -> Unit, onHapus: () -> Unit) {
    val w = Kloply.warna
    val salah = h.isi.any(isian::salah)
    val kurang = when {
        salah -> R.string.isi_salah
        isian.hasil(h).isEmpty() -> R.string.hitung_isi_satu
        else -> null
    }
    Lembar(
        stringResource(R.string.hitung_sampai, hariTanggalPendek(h.sampai).replace(' ', '\u00A0')), stringResource(R.string.hitung_betulkan, waktu), onTutup,
        kaki = {
            if (kurang != null) {
                Text(stringResource(kurang, angka(1.5)), Modifier.fillMaxWidth(), style = HurufKloply.kecil, color = w.sedangTeks, textAlign = TextAlign.Center)
            }
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = kurang == null) { if (kurang == null) onSimpan() }
        },
    ) {
        Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            h.isi.forEachIndexed { i, b ->
                Column {
                    Text(b.nama, Modifier.padding(bottom = 4.dp), style = HurufKloply.isi, color = w.teks)
                    IsianLangkah(
                        isian.teks(b), { isian.tulis(b, it) }, stringResource(R.string.isi_jumlah, b.nama, satuanTampil(b.kemasan, 2.0)), b.kemasan,
                        stringResource(R.string.resep_kurangi, b.nama), stringResource(R.string.resep_tambahkan, b.nama), { isian.geser(b, it) },
                        Modifier.fillMaxWidth(), bisaKurang = (bacaAngka(isian.teks(b)) ?: 0.0) > 0, terakhir = i == h.isi.lastIndex,
                    )
                }
            }
        }
        TombolTeks(stringResource(R.string.hitung_hapus), Modifier.padding(top = 12.dp).offset(x = (-12).dp), onClick = onHapus)
    }
}
