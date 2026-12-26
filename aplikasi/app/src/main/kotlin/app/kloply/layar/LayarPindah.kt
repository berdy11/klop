package app.kloply.layar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.DuaSisi
import app.kloply.R
import app.kloply.Usaha
import app.kloply.mesin.angka
import app.kloply.mesin.hariTanggalPendek
import app.kloply.mesin.jumlah
import app.kloply.menujuSini
import app.kloply.pindahTampil
import app.kloply.tema.BilahSub
import app.kloply.tema.ButirWaktu
import app.kloply.tema.GambarKosong
import app.kloply.tema.HurufKloply
import app.kloply.tema.Ilustrasi
import app.kloply.tema.JudulBagian
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.PesanBawah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.kaca
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi

private const val SEKALI_LIHAT = 20

@Composable
private fun keadaan(d: DuaSisi): String = when {
    d.terima == null -> stringResource(R.string.pindah_di_jalan)
    d.terima.jumlah == 0.0 -> stringResource(R.string.pindah_tidak_sampai)
    d.kurang > 0 -> stringResource(R.string.pindah_sebagian, angka(d.terima.jumlah), angka(d.jumlah))
    else -> stringResource(R.string.pindah_tiba)
}

/** Yang terbaru di atas. Yang kurang di jalan tertulis di sini, bukan di laporan cabang mana pun. */
@Composable
internal fun DaftarPindah(usaha: Usaha, isi: List<DuaSisi>, onBuka: (DuaSisi) -> Unit) {
    val zona = usaha.riwayat.zona
    isi.forEachIndexed { i, d ->
        ButirWaktu(
            "${jumlah(d.jumlah, d.satuan)} ${d.nama}",
            stringResource(R.string.pindah_antara, usaha.namaCabang(d.dari), usaha.namaCabang(d.ke)) + "\u00A0· " +
                hariTanggalPendek(d.saat.atZone(zona).toLocalDate()).replace(' ', '\u00A0'),
            keadaan(d), pertama = i == 0, terakhir = i == isi.lastIndex, namaBuka = stringResource(R.string.pindah_lihat), onBuka = { onBuka(d) },
        )
    }
}

/** Semua bahan yang dipindah antar cabang. Di HP kepala cabang hanya yang keluar dari cabangnya atau menuju ke sana, dan yang ditunggu di atas. */
@Composable
fun LayarPindah(usaha: Usaha, pesan: SnackbarHostState, onKembali: () -> Unit, onBuka: (DuaSisi) -> Unit, onBaru: () -> Unit) {
    val w = Kloply.warna
    val samping = sisi()
    val ditunggu = if (usaha.kepalaCabang) usaha.menujuSini else emptyList()
    val semua = usaha.pindahTampil - ditunggu.toSet()
    var banyak by rememberSaveable { mutableIntStateOf(SEKALI_LIHAT) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onKembali) {
            Text(stringResource(R.string.pindah_judul), Modifier.weight(1f).semantics { heading() }, style = HurufKloply.layar, color = w.teks)
        }
        Column(
            Modifier.weight(1f).pudarBawah().verticalScroll(rememberScrollState()).padding(start = samping, end = samping, top = 8.dp, bottom = 32.dp),
        ) {
            if (ditunggu.isNotEmpty()) {
                Text(stringResource(R.string.pindah_menuju), Modifier.padding(bottom = 14.dp).semantics { heading() }, style = HurufKloply.kartu, color = w.teks)
                Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) { DaftarPindah(usaha, ditunggu, onBuka) }
                if (semua.isNotEmpty()) JudulBagian(stringResource(R.string.pindah_lainnya))
            }
            if (semua.isNotEmpty() || ditunggu.isEmpty()) Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                if (semua.isEmpty()) KosongPindah(usaha.kepalaCabang) else DaftarPindah(usaha, semua.take(banyak), onBuka)
                if (semua.size > banyak) {
                    TombolTeks(stringResource(R.string.catat_lihat_lagi, minOf(SEKALI_LIHAT, semua.size - banyak)), Modifier.padding(horizontal = 8.dp)) { banyak += SEKALI_LIHAT }
                }
            }
        }
        PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).padding(horizontal = samping))
        KakiLayar {
            if (usaha.cabangBuka.size > 1) TombolUtama(stringResource(R.string.pindah_catat), Modifier.fillMaxWidth(), onClick = onBaru)
            else Text(stringResource(R.string.pindah_satu_cabang), Modifier.fillMaxWidth(), style = HurufKloply.kecil, color = w.teks2)
        }
    }
}

@Composable
private fun KosongPindah(kepala: Boolean) {
    val w = Kloply.warna
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        GambarKosong(Ilustrasi.CATATAN)
        Text(stringResource(R.string.pindah_kosong), Modifier.padding(top = 16.dp), style = HurufKloply.angka, color = w.teks, textAlign = TextAlign.Center)
        Text(stringResource(if (kepala) R.string.pindah_kosong_ket_kepala else R.string.pindah_kosong_ket), Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2, textAlign = TextAlign.Center)
    }
}
