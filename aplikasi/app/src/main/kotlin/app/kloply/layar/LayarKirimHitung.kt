package app.kloply.layar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.HitunganStok
import app.kloply.R
import app.kloply.tema.BilahSub
import app.kloply.tema.HurufKloply
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.Panah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolUtama
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi

/** Periksa sebelum dikirim: yang belum dihitung di atas, dan tidak pernah dianggap 0. */
@Composable
fun LayarKirimHitung(hitungan: HitunganStok, onKembali: () -> Unit, onBetulkan: (Int) -> Unit, onKirim: () -> Unit) {
    val w = Kloply.warna
    val samping = sisi()
    val kosong = hitungan.total - hitungan.terisi
    val siap = hitungan.terisi > 0
    val tumpuk = hurufBesar()
    var diminta by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onKembali) {
            Text(
                stringResource(R.string.kirim_judul), Modifier.weight(1f).semantics { heading() },
                style = HurufKloply.layar, color = w.teks, maxLines = 2,
            )
        }
        Column(
            Modifier
                .weight(1f)
                .pudarBawah()
                .verticalScroll(rememberScrollState())
                .padding(start = samping, end = samping, top = 8.dp, bottom = 32.dp),
        ) {
            Text(stringResource(R.string.isi_sudah, hitungan.terisi, hitungan.total), style = HurufKloply.angka, color = w.teks)
            Text(
                if (kosong > 0) stringResource(R.string.kirim_kosong, kosong) else stringResource(R.string.kirim_lengkap),
                Modifier.padding(top = 4.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.teks2,
            )
            Column(Modifier.padding(top = 24.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
                hitungan.bahan.withIndex().sortedBy { (_, b) -> hitungan[b] != null }.forEach { (i, b) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { onBetulkan(i) }
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(b.nama, style = HurufKloply.isi, color = w.teks)
                            if (tumpuk) NilaiBahan(b, hitungan[b])
                        }
                        if (!tumpuk) NilaiBahan(b, hitungan[b])
                        Panah()
                    }
                }
            }
        }
        KakiLayar {
            if (!siap) {
                Text(
                    stringResource(R.string.kirim_kurang), Modifier.fillMaxWidth(),
                    style = HurufKloply.kecil, color = if (diminta) w.sedangTeks else w.teks2, textAlign = TextAlign.Center,
                )
            }
            TombolUtama(stringResource(R.string.kirim_kirim), Modifier.fillMaxWidth(), siap = siap) {
                if (siap) onKirim() else diminta = true
            }
        }
    }
}

@Composable
fun LayarTerkirim(kosong: Int, onSelesai: () -> Unit) {
    val w = Kloply.warna
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = sisi(), vertical = 48.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(72.dp).background(w.amanLatar, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_centang), null, Modifier.size(32.dp), tint = w.amanTeks)
            }
            Text(
                stringResource(R.string.terkirim_judul), Modifier.padding(top = 24.dp).semantics { heading() },
                style = HurufKloply.layar, color = w.teks, textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.terkirim_isi) + if (kosong > 0) " " + stringResource(R.string.terkirim_sisa, kosong) else "",
                Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks2, textAlign = TextAlign.Center,
            )
        }
        KakiLayar { TombolUtama(stringResource(R.string.umum_selesai), Modifier.fillMaxWidth(), onClick = onSelesai) }
    }
}
