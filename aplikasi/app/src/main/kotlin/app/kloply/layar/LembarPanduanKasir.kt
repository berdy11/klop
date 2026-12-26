package app.kloply.layar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kloply.DrafHp
import app.kloply.PanduanKasir
import app.kloply.R
import app.kloply.mesin.negara
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.PilihanTunggal
import app.kloply.tema.TombolUtama

/** Kode untuk kasir yang tidak ada di [PanduanKasir]. */
private const val KASIR_LAIN = "LAIN"

/** Langkah mengambil laporan dari kasir yang dipilih. Pilihannya diingat, jadi minggu depan langsung terbuka. */
@Composable
internal fun LembarPanduanKasir(onTutup: () -> Unit, onFile: () -> Unit) {
    val konteks = LocalContext.current
    val simpanan = remember { DrafHp(konteks, "panduan_kasir") }
    val daftar = remember(negara) { PanduanKasir.untuk(negara.kode) }
    var kode by rememberSaveable { mutableStateOf(simpanan.baca()["kasir"]) }
    val w = Kloply.warna
    val lain = stringResource(R.string.panduan_lain)
    val kasir = daftar.find { it.name == kode }
    Lembar(
        stringResource(R.string.panduan_judul), stringResource(R.string.panduan_ket), onTutup,
        kaki = if (kode == null) null else ({ TombolUtama(stringResource(R.string.panduan_pilih_file), Modifier.fillMaxWidth(), onClick = onFile) }),
    ) {
        PilihanTunggal(daftar.map { it.nama } + lain, if (kode == KASIR_LAIN) lain else kasir?.nama, { t ->
            kode = daftar.find { it.nama == t }?.name ?: KASIR_LAIN
            simpanan.tulis(mapOf("kasir" to kode!!))
        }, Modifier.padding(top = 20.dp))
        if (kode == null) return@Lembar
        val langkah = if (kasir == null) listOf(stringResource(R.string.panduan_lain_cari), stringResource(R.string.panduan_lain_ekspor), stringResource(R.string.panduan_simpan)) else listOf(
            if (kasir.web == null) stringResource(R.string.panduan_buka_aplikasi, kasir.nama) else stringResource(R.string.panduan_buka_web, kasir.web),
            stringResource(R.string.panduan_menu, kasir.menu),
            stringResource(R.string.panduan_ekspor, kasir.tombol),
            stringResource(if (kasir.menyusul) R.string.panduan_menyusul else R.string.panduan_simpan),
        )
        Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            langkah.forEachIndexed { i, isi ->
                Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${i + 1}.", Modifier.widthIn(min = 20.dp), style = HurufKloply.isi, color = w.teks3)
                    Text(isi, Modifier.weight(1f), style = HurufKloply.isi, color = w.teks)
                }
            }
        }
        val catatan = if (kasir == null) listOf(stringResource(R.string.panduan_lain_gagal)) else listOfNotNull(
            kasir.paket?.let { stringResource(R.string.panduan_paket, it) },
            kasir.tambahan?.let { stringResource(R.string.panduan_tambahan, it) },
            stringResource(R.string.panduan_beda),
        )
        catatan.forEachIndexed { i, isi -> Text(isi, Modifier.padding(top = if (i == 0) 20.dp else 8.dp), style = HurufKloply.kecil, color = w.teks2) }
    }
}
