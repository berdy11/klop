package app.kloply.layar

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.kloply.Promo
import app.kloply.R
import app.kloply.mesin.PesanAntar
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.bacaUang
import app.kloply.mesin.hargaDenganPromo
import app.kloply.mesin.negara
import app.kloply.mesin.ribuan
import app.kloply.mesin.setara
import app.kloply.mesin.uang
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianTeks
import app.kloply.tema.IsianUang
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import kotlin.math.floor
import kotlin.math.roundToLong

/** Persen yang diketik pengguna, sebagai bagian dari 1. */
private fun bacaPersen(teks: String): Double? = bacaAngka(teks.removeSuffix("%").trim())?.takeIf { it >= 0 }?.div(100)
private fun tulisPersen(x: Double) = angka(x * 100)

/** Isian pesan antar. Tidak ada angka bawaan: potongan tiap aplikasi dan tiap perjanjian berbeda. */
class IsianAntar(bagian: String = "", potongan: String = "", naik: String = "") {
    var bagian by mutableStateOf(bagian)
    var potongan by mutableStateOf(potongan)
    var naik by mutableStateOf(naik)

    val kurang: Int?
        get() = when {
            bagian.isBlank() -> R.string.antar_kurang_bagian
            bacaPersen(bagian).let { it == null || it <= 0 || it > 1 } -> R.string.antar_salah_bagian
            potongan.isBlank() -> R.string.antar_kurang_potongan
            bacaPersen(potongan).let { it == null || it >= 1 } -> R.string.antar_salah_potongan
            naik.isNotBlank() && bacaPersen(naik).let { it == null || it > 2 } -> R.string.antar_salah_naik
            else -> null
        }

    val hasil: PesanAntar? get() = if (kurang != null) null else PesanAntar(bacaPersen(bagian)!!, bacaPersen(potongan)!!, bacaPersen(naik) ?: 0.0)

    companion object {
        fun dari(p: PesanAntar?) = if (p == null) IsianAntar() else IsianAntar(tulisPersen(p.bagian), tulisPersen(p.potongan), if (p.naik > 0) tulisPersen(p.naik) else "")

        val Penyimpan = listSaver<IsianAntar?, String>(
            save = { i -> if (i == null) emptyList() else listOf(i.bagian, i.potongan, i.naik) },
            restore = { l -> if (l.isEmpty()) null else IsianAntar(l[0], l[1], l[2]) },
        )
    }
}

@Composable
fun LembarAntar(i: IsianAntar, onTutup: () -> Unit, onHapus: (() -> Unit)?, onSimpan: (PesanAntar) -> Unit) {
    val w = Kloply.warna
    var diminta by remember(i) { mutableStateOf(false) }
    val hasil = i.hasil
    Lembar(
        stringResource(R.string.antar_judul), stringResource(R.string.antar_ket), onTutup,
        kaki = {
            if (hasil != null) {
                Text(
                    negara.mataUang.let { it.batas * 2 / 5 }.let { misal -> stringResource(R.string.antar_hasil, uang(misal), uang((misal * hasil.sisa).roundToLong())) },
                    Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }, style = HurufKloply.kecil, color = w.teks,
                )
            } else {
                Kurangnya(i.kurang?.let { stringResource(it) }, diminta)
            }
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = hasil != null) { if (hasil != null) onSimpan(hasil) else diminta = true }
        },
    ) {
        IsianTeks(stringResource(R.string.antar_bagian), stringResource(R.string.antar_bagian_contoh), i.bagian, { i.bagian = it }, papanAngka(ImeAction.Next), Modifier.padding(top = 20.dp))
        IsianTeks(stringResource(R.string.antar_potongan), stringResource(R.string.antar_potongan_contoh), i.potongan, { i.potongan = it }, papanAngka(ImeAction.Next), Modifier.padding(top = 16.dp))
        IsianTeks(stringResource(R.string.antar_naik), stringResource(R.string.antar_naik_contoh), i.naik, { i.naik = it }, papanAngka(ImeAction.Done), Modifier.padding(top = 16.dp))
        Text(stringResource(R.string.antar_rata), Modifier.padding(top = 12.dp), style = HurufKloply.kecil, color = w.teks3)
        if (onHapus != null) TombolTeks(stringResource(R.string.antar_hapus), Modifier.padding(top = 8.dp).offset(x = (-12).dp), onClick = onHapus)
    }
}


private fun papanAngka(aksi: ImeAction) = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = aksi)

/** Isian promo satu menu di satu rentang. [lama]: promo yang sedang dibetulkan. */
class IsianPromo(val menuId: String, val lama: String?, porsi: String = "", harga: String = "") {
    var porsi by mutableStateOf(porsi)
    var harga by mutableStateOf(harga)

    val porsiAngka get() = bacaAngka(porsi)?.takeIf { it > 0 }
    val hargaRp get() = bacaUang(harga)

    companion object {
        fun dari(menuId: String, p: Promo?) = if (p == null) IsianPromo(menuId, null) else IsianPromo(menuId, p.id, angka(p.porsi), uang(p.harga))

        val Penyimpan = listSaver<IsianPromo?, String?>(
            save = { i -> if (i == null) emptyList() else listOf(i.menuId, i.lama, i.porsi, i.harga) },
            restore = { l -> if (l.isEmpty()) null else IsianPromo(l[0]!!, l[1], l[2].orEmpty(), l[3].orEmpty()) },
        )
    }
}

/** [terjual]: porsi menu ini di rentangnya; [harga]: harga rata-ratanya tanpa promo. */
@Composable
fun LembarPromo(i: IsianPromo, nama: String, rentang: String, terjual: Double, harga: Long, onTutup: () -> Unit, onHapus: (() -> Unit)?, onSimpan: (Double, Long) -> Unit) {
    val w = Kloply.warna
    var diminta by remember(i) { mutableStateOf(false) }
    val porsi = i.porsiAngka
    val promo = i.hargaRp
    val kurang = when {
        porsi == null -> stringResource(R.string.promo_kurang_porsi)
        porsi > terjual -> stringResource(R.string.promo_lebih, ribuan(floor(terjual).toLong()))
        promo == null -> stringResource(R.string.promo_kurang_harga)
        else -> null
    }
    Lembar(
        stringResource(R.string.promo_judul), "$nama, $rentang", onTutup,
        kaki = {
            if (kurang == null && porsi != null && promo != null) {
                Text(
                    stringResource(R.string.promo_hasil, uang(hargaDenganPromo(harga.toDouble(), terjual, porsi, promo).roundToLong())),
                    Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }, style = HurufKloply.kecil, color = w.teks,
                )
            } else {
                Kurangnya(kurang, diminta)
            }
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = kurang == null) {
                if (kurang == null && porsi != null && promo != null) onSimpan(porsi, promo) else diminta = true
            }
        },
    ) {
        IsianTeks(stringResource(R.string.promo_porsi), stringResource(R.string.promo_porsi_contoh, ribuan(floor(terjual).toLong())), i.porsi, { i.porsi = it }, papanAngka(ImeAction.Next), Modifier.padding(top = 20.dp))
        IsianUang(stringResource(R.string.promo_harga), stringResource(R.string.menu_harga_contoh, uang(setara(20_000))), i.harga, { i.harga = it }, Modifier.padding(top = 16.dp))
        Text(stringResource(R.string.promo_ket), Modifier.padding(top = 12.dp), style = HurufKloply.kecil, color = w.teks3)
        if (onHapus != null) TombolTeks(stringResource(R.string.promo_hapus), Modifier.padding(top = 8.dp).offset(x = (-12).dp), onClick = onHapus)
    }
}
