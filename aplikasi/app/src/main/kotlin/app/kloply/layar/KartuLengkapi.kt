package app.kloply.layar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kloply.R
import app.kloply.SetupAwal
import app.kloply.tema.Bunyi
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.LembarUntuk
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.kaca

internal enum class Lengkapi { NAMA, JAM }

/** Nama atau jam dilewati saat persiapan, dan belum ditolak untuk diisi. */
internal fun belumLengkap(s: SetupAwal) = !s.tanpaLengkap && (s.nama.isBlank() || s.jam == null)

/** Ditanyakan setelah laporan pertama, saat manfaatnya sudah terlihat (keputusan pemilik, 25 Des 2026). */
@Composable
internal fun KartuLengkapi(setup: SetupAwal, modifier: Modifier, onIsi: (Lengkapi) -> Unit) {
    val w = Kloply.warna
    val nama = setup.nama.isBlank()
    val jam = setup.jam == null
    Column(modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(top = 20.dp, bottom = 8.dp)) {
        Text(stringResource(R.string.lengkapi_judul), Modifier.padding(horizontal = 20.dp).semantics { heading() }, style = HurufKloply.kartu, color = w.teks)
        Text(
            stringResource(if (nama && jam) R.string.lengkapi_ket else if (nama) R.string.lengkapi_ket_nama else R.string.lengkapi_ket_jam),
            Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 4.dp), style = HurufKloply.kecil, color = w.teks2,
        )
        if (nama) BarisBuka(stringResource(R.string.setup_nama), stringResource(R.string.lain_belum)) { onIsi(Lengkapi.NAMA) }
        if (jam) BarisBuka(stringResource(R.string.lain_jam), stringResource(R.string.lain_jam_belum)) { onIsi(Lengkapi.JAM) }
        TombolTeks(stringResource(R.string.lengkapi_nanti), Modifier.padding(horizontal = 8.dp)) { setup.tanpaLengkap = true }
    }
}

/** Ditawarkan satu kali setelah laporan pertama jadi: saat itu baru ada catatan yang sayang bila hilang. */
@Composable
internal fun KartuAkun(modifier: Modifier, onMasuk: () -> Unit, onNanti: () -> Unit) {
    val w = Kloply.warna
    Column(modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(top = 20.dp, bottom = 8.dp)) {
        Text(stringResource(R.string.ajak_judul), Modifier.padding(horizontal = 20.dp).semantics { heading() }, style = HurufKloply.kartu, color = w.teks)
        Text(stringResource(R.string.ajak_isi), Modifier.padding(horizontal = 20.dp, vertical = 4.dp), style = HurufKloply.kecil, color = w.teks2)
        TombolKedua(stringResource(R.string.ajak_masuk), Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp).fillMaxWidth(), onClick = onMasuk)
        TombolTeks(stringResource(R.string.lengkapi_nanti), Modifier.padding(horizontal = 8.dp), onClick = onNanti)
    }
}

/** Lembarnya sama dengan di Lainnya. Dipisah dari kartunya, yang langsung hilang begitu isiannya lengkap. */
@Composable
internal fun LembarLengkapi(buka: Lengkapi?, setup: SetupAwal, onTutup: () -> Unit) {
    val umpan = Kloply.umpan
    var nama by rememberSaveable { mutableStateOf("") }
    LembarUntuk(buka) { l ->
        when (l) {
            Lengkapi.NAMA -> LembarNamaUsaha(nama, { nama = it }, onTutup) {
                setup.nama = nama.trim()
                umpan(Bunyi.SIMPAN)
                onTutup()
            }
            Lengkapi.JAM -> LembarJam(AWAL_RODA, onTutup) {
                setup.jam = it
                umpan(Bunyi.SIMPAN)
                onTutup()
            }
        }
    }
}
