package app.kloply.layar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import app.kloply.BahanHitung
import app.kloply.HitunganStok
import app.kloply.R
import app.kloply.RiwayatHitung
import app.kloply.mesin.hariTanggal
import app.kloply.mesin.jam
import app.kloply.mesin.waktu
import app.kloply.tema.ButirWaktu
import app.kloply.tema.HurufKloply
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.Panah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolUtama
import app.kloply.tema.kaca
import app.kloply.tema.sisi
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.ceil

/** Sekitar 7 menit untuk 15 bahan (perkiraan) [D]; diganti catatan waktu usaha sendiri setelah data tersimpan. */
private fun menit(jumlahBahan: Int) = ceil(jumlahBahan * 7 / 15.0).toInt().coerceAtLeast(1)

@Composable
fun LayarHitung(
    hitungan: HitunganStok,
    berikut: LocalDateTime,
    riwayat: List<RiwayatHitung>,
    ruang: PaddingValues,
    onMulai: () -> Unit,
    onUlang: () -> Unit,
) {
    val w = Kloply.warna
    val tepi = Modifier.padding(horizontal = sisi())
    val zona = ZoneId.systemDefault()
    LazyColumn(contentPadding = ruang) {
        item {
            Column(tepi) {
                Text(stringResource(R.string.hitung_judul), Modifier.semantics { heading() }, style = HurufKloply.layar, color = w.teks)
                Text(
                    stringResource(R.string.hitung_opname, hitungan.total),
                    Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3,
                )
            }
        }
        item {
            Column(tepi.padding(top = 24.dp).fillMaxWidth().kaca(SudutKartu).padding(24.dp)) {
                Text(stringResource(R.string.hitung_berikut), style = HurufKloply.keterangan, color = w.teks3)
                Text(
                    "${hariTanggal(berikut.toLocalDate())} · ${jam(berikut.toLocalTime(), zona)}",
                    Modifier.padding(top = 4.dp), style = HurufKloply.kartu, color = w.teks,
                )
                Text(
                    if (hitungan.terisi > 0) {
                        stringResource(R.string.hitung_tersimpan, hitungan.terisi, hitungan.total)
                    } else {
                        stringResource(
                            R.string.hitung_perkiraan, hitungan.total, menit(hitungan.total),
                            hitungan.bahan.map { it.tempat }.distinct().joinToString(", "),
                        )
                    },
                    Modifier.padding(top = 4.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.teks2,
                )
                TombolUtama(
                    stringResource(if (hitungan.terisi > 0) R.string.hitung_lanjutkan else R.string.hitung_mulai),
                    Modifier.padding(top = 16.dp).fillMaxWidth(), onClick = onMulai,
                )
                if (hitungan.terisi > 0) {
                    TombolKedua(stringResource(R.string.hitung_ulang), Modifier.padding(top = 8.dp).fillMaxWidth(), onClick = onUlang)
                }
            }
        }
        item { JudulBagian(stringResource(R.string.hitung_wajib), tepi) }
        item {
            Column(tepi.fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
                hitungan.bahan.groupBy { it.tempat }.forEach { (tempat, isi) -> Kelompok(tempat, isi) }
            }
        }
        item { JudulBagian(stringResource(R.string.hitung_riwayat), tepi) }
        item {
            Column(tepi.fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
                riwayat.forEachIndexed { i, r ->
                    ButirWaktu(
                        waktu(r.saat.atZone(zona)),
                        stringResource(R.string.hitung_riwayat_isi, r.jumlahBahan, r.oleh),
                        stringResource(R.string.hitung_disetujui),
                        pertama = i == 0, terakhir = i == riwayat.lastIndex,
                    )
                }
            }
        }
        item {
            Text(
                stringResource(R.string.beranda_contoh),
                tepi.padding(top = 16.dp), style = HurufKloply.keterangan, color = w.teks3,
            )
        }
    }
}

@Composable
private fun Kelompok(tempat: String, bahan: List<BahanHitung>) {
    val w = Kloply.warna
    var buka by rememberSaveable(tempat) { mutableStateOf(false) }
    val putar by animateFloatAsState(if (buka) 90f else 0f, label = "panah")
    val keadaan = stringResource(if (buka) R.string.umum_terbuka else R.string.umum_tertutup)
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { buka = !buka }
                .semantics { stateDescription = keadaan }
                .heightIn(min = 56.dp)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(tempat, style = HurufKloply.kecil, color = w.teks)
                Text(stringResource(R.string.umum_bahan, bahan.size), style = HurufKloply.keterangan, color = w.teks3)
            }
            Panah(putar = putar)
        }
        AnimatedVisibility(buka) {
            Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 8.dp)) {
                bahan.forEach { Text(it.nama, Modifier.padding(vertical = 10.dp), style = HurufKloply.isi, color = w.teks2) }
            }
        }
    }
}
