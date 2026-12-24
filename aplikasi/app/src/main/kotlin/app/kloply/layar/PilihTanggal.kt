package app.kloply.layar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.kloply.R
import app.kloply.mesin.hariTanggalPendek
import app.kloply.tema.Lembar
import app.kloply.tema.LembarUntuk
import app.kloply.tema.PilihanTunggal
import app.kloply.tema.TombolUtama
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

/** Belanja yang menyusul dicatat ditulis tengah hari: sesudah buka dan sebelum hitung stok malam di hari yang sama [D]. */
private val JAM_MENYUSUL = LocalTime.NOON

/** Waktu catatan untuk [tanggal]. Jam aslinya tetap bila hanya tanggalnya yang diganti; tidak pernah di masa depan. */
fun saatCatatan(tanggal: LocalDate?, lama: Instant?, kini: ZonedDateTime): Instant {
    val asal = lama?.atZone(kini.zone)
    if (tanggal == null || tanggal == (asal ?: kini).toLocalDate()) return lama ?: kini.toInstant()
    return minOf(tanggal.atTime(asal?.toLocalTime() ?: JAM_MENYUSUL).atZone(kini.zone), kini).toInstant()
}

/** Hari ini, kemarin, atau tanggal lain dari kalender. */
@Composable
internal fun PilihTanggal(tanggal: LocalDate, hariIni: LocalDate, onPilih: (LocalDate) -> Unit) {
    var kalender by remember { mutableStateOf(false) }
    val dekat = listOf(stringResource(R.string.catat_hari) to hariIni, stringResource(R.string.jual_kemarin) to hariIni.minusDays(1))
    val lain = dekat.none { it.second == tanggal }
    val namaLain = if (lain) hariTanggalPendek(tanggal) else stringResource(R.string.tanggal_lain)
    Column {
        JudulIsian(stringResource(R.string.tanggal_judul))
        PilihanTunggal(dekat.map { it.first } + namaLain, if (lain) namaLain else dekat.first { it.second == tanggal }.first, { p ->
            dekat.find { it.first == p }?.let { onPilih(it.second) } ?: run { kalender = true }
        })
    }
    LembarUntuk(Unit.takeIf { kalender }) {
        var dipilih by remember { mutableStateOf(tanggal) }
        Lembar(
            stringResource(R.string.tanggal_judul), null, { kalender = false },
            kaki = { TombolUtama(stringResource(R.string.impor_pakai_tanggal), Modifier.fillMaxWidth()) { onPilih(dipilih); kalender = false } },
        ) {
            Kalender(dipilih, dipilih, hariIni.minusYears(2)..hariIni, onPilih = { dipilih = it }) { KakiKalender(hariTanggalPendek(dipilih), null) }
        }
    }
}
