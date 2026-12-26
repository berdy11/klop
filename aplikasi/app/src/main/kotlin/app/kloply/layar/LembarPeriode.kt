package app.kloply.layar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kloply.R
import app.kloply.mesin.Rentang
import app.kloply.mesin.tanggalRentang
import app.kloply.tema.Lembar
import app.kloply.tema.TombolUtama

/** Banyaknya laporan di dalam rentang. */
private fun List<Rentang>.laporan(r: Rentang) = count { it.dari >= r.dari && it.sampai <= r.sampai }

/** Pilihan siap pakai. Yang tanggalnya sama hanya tampil sekali, dan yang datanya belum cukup tidak ditawarkan. */
@Composable
private fun pilihanPeriode(periode: List<Rentang>): List<Pair<String, Rentang>> {
    val n = periode.size
    fun terakhir(banyak: Int) = if (banyak > n) null else Rentang(periode[n - banyak].dari, periode.last().sampai)
    return listOf(
        stringResource(R.string.periode_terbaru) to periode.last(),
        stringResource(R.string.periode_sebelumnya) to periode.getOrNull(n - 2),
        stringResource(R.string.periode_terakhir, 2) to terakhir(2),
        stringResource(R.string.periode_terakhir, 4) to terakhir(4),
        stringResource(R.string.periode_semua, n) to terakhir(n),
    ).mapNotNull { (nama, r) -> r?.let { nama to it } }.distinctBy { it.second }
}

/**
 * Periode laporan bahan hilang (butir 81). Selalu dari hitung stok ke hitung stok, jadi di kalender satu ketukan memilih seluruh
 * periodenya dan ketukan berikutnya memperpanjang.
 */
@Composable
fun LembarPeriode(kini: Rentang, /** Dari yang terlama, tidak pernah kosong. */ periode: List<Rentang>, onTutup: () -> Unit, onPilih: (Rentang) -> Unit) {
    var kalender by rememberSaveable { mutableStateOf(false) }
    var dipilih by rememberSaveable(stateSaver = PenyimpanRentang) { mutableStateOf<Rentang?>(kini) }
    // Baru satu periode yang diketuk; ketukan berikutnya memperpanjangnya.
    var memperpanjang by rememberSaveable { mutableStateOf(false) }
    if (kalender) {
        val r = dipilih ?: kini
        Lembar(
            stringResource(R.string.rentang_kalender), stringResource(R.string.periode_kalender_ket), onTutup,
            kaki = { TombolUtama(stringResource(R.string.rentang_tampilkan), Modifier.fillMaxWidth()) { onPilih(r) } },
        ) {
            Kalender(
                r.dari, r.sampai, periode.first().dari..periode.last().sampai,
                onPilih = { t ->
                    periode.find { t in it.dari..it.sampai }?.let { p ->
                        dipilih = if (memperpanjang) Rentang(minOf(r.dari, p.dari), maxOf(r.sampai, p.sampai)) else p
                        // Mengetuk periode yang sama tidak memperpanjang apa pun, jadi masih menunggu yang lain.
                        memperpanjang = !memperpanjang || dipilih == p
                    }
                },
            ) {
                KakiKalender(
                    periode.laporan(r).let { pluralStringResource(R.plurals.periode_ringkas, it, tanggalRentang(r), it) },
                    if (memperpanjang && periode.size > 1) stringResource(R.string.periode_perpanjang) else null,
                )
            }
        }
        return
    }
    val pilihan = pilihanPeriode(periode)
    Lembar(stringResource(R.string.periode_judul), stringResource(R.string.periode_ket), onTutup, kaki = {}) {
        Column(Modifier.padding(top = 12.dp).selectableGroup()) {
            pilihan.forEach { (nama, r) -> BarisRentang(nama, r, r == kini) { onPilih(r) } }
        }
        BarisTanggalSendiri(kini.takeIf { r -> pilihan.none { it.second == r } }) { kalender = true }
        CatatanRiwayat(Modifier.padding(top = 16.dp), tombol = false)
    }
}
