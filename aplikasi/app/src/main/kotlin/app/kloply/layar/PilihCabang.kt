package app.kloply.layar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.kloply.R
import app.kloply.RingkasCabang
import app.kloply.Usaha
import app.kloply.mesin.persen
import app.kloply.mesin.tanggalRentang
import app.kloply.mesin.uangRingkas
import app.kloply.persenHilang
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.Panah
import app.kloply.tema.SudutPilihan
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolUtama

/** Cabang yang sedang dibuka, untuk ditulis di bawah judul layar. Null di layar bila usahanya hanya punya satu tempat. */
class CabangAktif(val nama: String, val ganti: () -> Unit)

/** Nama cabang di bawah judul Beranda, Hitung, dan Catat; ketuk untuk memilih cabang lain. */
@Composable
internal fun BarisCabang(
    c: CabangAktif, modifier: Modifier = Modifier, warna: Color = Kloply.warna.teks2,
    huruf: TextStyle = HurufKloply.kecil.copy(fontWeight = FontWeight.Medium),
) {
    val nama = stringResource(R.string.cabang_ganti, c.nama)
    Row(
        // Bantalan bidang sentuhnya digeser, supaya tulisannya sejajar dengan judul di atasnya.
        modifier.offset(x = (-8).dp).clip(SudutPilihan).clickable(role = Role.Button, onClick = c.ganti).semantics { contentDescription = nama }
            .heightIn(min = 48.dp).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            stringResource(R.string.cabang_di, c.nama), Modifier.weight(1f, fill = false),
            style = huruf, color = warna,
        )
        Panah(putar = 90f, warna = warna)
    }
}

/** Keadaan laporan satu cabang dalam satu baris. Yang belum dihitung tidak pernah ditulis Rp0. */
@Composable
internal fun sebutKeadaan(r: RingkasCabang): String {
    val l = r.laporan
    return when {
        l == null -> stringResource(if (r.pernahDihitung) R.string.cabang_sekali else R.string.cabang_belum)
        !r.ikut -> stringResource(R.string.cabang_lama, tanggalRentang(l.sendiri!!.rentang))
        else -> l.persenHilang?.let { stringResource(R.string.cabang_hilang, uangRingkas(l.hilangRp), persen(it)) } ?: stringResource(R.string.cabang_hilang_rp, uangRingkas(l.hilangRp))
    }
}

/** Paketnya hanya untuk satu cabang: berpindah berarti memakai [tujuan] dan membiarkan [kini] hanya bisa dilihat. */
@Composable
internal fun LembarPakaiCabang(tujuan: String, kini: String, onTutup: () -> Unit, onPaket: () -> Unit, onPakai: () -> Unit) = Lembar(
    stringResource(R.string.cabang_pakai_judul, tujuan), stringResource(R.string.cabang_pakai_ket, kini), onTutup,
    kaki = {
        TombolUtama(stringResource(R.string.cabang_pakai, tujuan), Modifier.fillMaxWidth(), onClick = onPakai)
        TombolKedua(stringResource(R.string.cabang_lihat_paket), Modifier.fillMaxWidth().padding(top = 12.dp), onClick = onPaket)
    },
) {
    Text(stringResource(R.string.cabang_pakai_isi), Modifier.padding(top = 12.dp), style = HurufKloply.kecil, color = Kloply.warna.teks2)
}

@Composable
internal fun LembarPilihCabang(usaha: Usaha, onTutup: () -> Unit, onSemua: () -> Unit, onPilih: (String) -> Unit) {
    val w = Kloply.warna
    Lembar(
        stringResource(R.string.cabang_pilih), null, onTutup,
        kaki = { TombolKedua(stringResource(R.string.cabang_lihat_semua), Modifier.fillMaxWidth(), onClick = onSemua) },
    ) {
        Column(Modifier.padding(top = 12.dp).selectableGroup()) {
            usaha.ringkasan.cabang.filter { it.cabang.ditutup == null }.forEach { r ->
                val aktif = r.cabang.id == usaha.cabang
                Row(
                    Modifier.fillMaxWidth().clip(SudutPilihan).selectable(aktif, role = Role.RadioButton) { onPilih(r.cabang.id) }.heightIn(min = 60.dp).padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(r.cabang.nama, style = HurufKloply.isi, color = w.teks)
                        Text(
                            if (usaha.kirimanMenunggu(r.cabang.id)) stringResource(R.string.cabang_kiriman) else sebutKeadaan(r),
                            Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3,
                        )
                    }
                    Bulatan(aktif)
                }
            }
        }
    }
}
