package app.kloply.layar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.Bahan
import app.kloply.Buatan
import app.kloply.DaftarMenu
import app.kloply.R
import app.kloply.mesin.Modal
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.jumlah
import app.kloply.mesin.koma
import app.kloply.mesin.satuanTampil
import app.kloply.mesin.uang
import app.kloply.teksBanyak
import app.kloply.tema.BilahSub
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianTeks
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.PesanBawah
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi
import kotlin.math.roundToLong

/** "Buatan sendiri, Rp35.000 per liter", atau apa yang masih kurang. */
@Composable
internal fun ketBuatan(b: Bahan, harga: Double?): String = when {
    b.buatan?.lengkap != true -> stringResource(R.string.buatan_lengkapi)
    harga == null -> stringResource(R.string.buatan_tanpa_harga)
    else -> stringResource(R.string.buatan_harga, stringResource(R.string.harga_per, uang(harga.roundToLong()), satuanTampil(b.kemasan)))
}

/**
 * Resep sekali masak untuk bahan setengah jadi (01_mekanisme.md §4). Setiap perubahan langsung tersimpan; [onSelesai] hanya menutup
 * layarnya. Harganya mengikuti bahan mentahnya, jadi tidak ditanyakan lagi.
 */
@Composable
fun LayarBuatan(daftar: DaftarMenu, bahanId: String, pesan: SnackbarHostState, onBuatan: (String) -> Unit, onSelesai: () -> Unit) {
    val w = Kloply.warna
    val b = daftar.bahan(bahanId) ?: return
    val buatan = b.buatan ?: Buatan()
    var isian by rememberSaveable(bahanId) { mutableStateOf(buatan.hasil?.let(::angka).orEmpty()) }
    val salah = isian.isNotBlank() && (bacaAngka(isian) ?: 0.0) <= 0

    fun ubah(baru: (Buatan) -> Buatan) {
        daftar.bahan(bahanId)?.let { daftar.ubahBuatan(it, baru(it.buatan ?: Buatan())) }
    }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onSelesai) {
            Text(stringResource(R.string.buatan_judul), style = HurufKloply.kartu, color = w.teks)
        }
        Column(Modifier.weight(1f).pudarBawah().verticalScroll(rememberScrollState()).padding(horizontal = sisi()).padding(bottom = 32.dp)) {
            Text(b.nama, Modifier.padding(top = 12.dp).semantics { heading() }, style = HurufKloply.layar, color = w.teks)
            Text(stringResource(R.string.buatan_ket), Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2)
            IsianTeks(
                stringResource(R.string.buatan_hasil, satuanTampil(b.takar, 2.0)), stringResource(R.string.buatan_hasil_contoh), isian,
                { t -> isian = t; ubah { it.copy(hasil = bacaAngka(t)?.takeIf { n -> n > 0 }) } },
                KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done), Modifier.padding(top = 20.dp),
            )
            Text(
                stringResource(if (salah) R.string.isi_salah else R.string.buatan_hasil_ket, angka(1.5)), Modifier.padding(top = 8.dp),
                style = HurufKloply.kecil, color = if (salah) w.sedangTeks else w.teks3,
            )
            DaftarTakaran(
                daftar, bahanId, buatan.resep, pesan, { daftar.bahan(bahanId)?.let { it.buatan?.resep.orEmpty() } }, { baru -> ubah { it.copy(resep = baru) } },
                sekaliBuat = true, boleh = { daftar.bahan(bahanId)?.let(daftar::bolehUntuk).orEmpty() }, onBuatan = onBuatan,
            )
        }
        PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).padding(horizontal = sisi()))
        KakiLayar {
            val modal = daftar.modal(buatan)
            val harga = daftar.hargaKemasan(b)
            Text(
                when {
                    modal is Modal.HargaKurang -> teksBanyak(R.plurals.resep_harga_kurang, modal.bahan.size)
                    modal == Modal.BelumAda -> stringResource(R.string.resep_belum_diisi)
                    !buatan.lengkap || harga == null -> stringResource(R.string.buatan_hasil_kurang, satuanTampil(b.takar, 2.0))
                    else -> stringResource(R.string.buatan_modal, stringResource(R.string.harga_per, uang(harga.roundToLong()), satuanTampil(b.kemasan)))
                },
                Modifier.fillMaxWidth(), style = HurufKloply.kecil, color = w.teks2, textAlign = TextAlign.Center,
            )
            TombolUtama(stringResource(if (buatan.lengkap) R.string.resep_simpan else R.string.resep_nanti), Modifier.fillMaxWidth(), onClick = onSelesai)
        }
    }
}

/** Isi sekali masak dan harganya, dibuka dari resep yang memakainya. */
@Composable
internal fun LembarBuatan(b: Bahan, daftar: DaftarMenu, onTutup: () -> Unit, onUbah: () -> Unit, onDibeli: () -> Unit, onHapus: () -> Unit) {
    val buatan = b.buatan ?: Buatan()
    val modal = daftar.modal(buatan)
    Lembar(
        b.nama, buatan.hasil?.let { stringResource(R.string.buatan_jadi, jumlah(it, b.takar)) } ?: stringResource(R.string.buatan_lengkapi), onTutup,
        kaki = { TombolUtama(stringResource(R.string.buatan_ubah), Modifier.fillMaxWidth(), onClick = onUbah) },
    ) {
        if (modal is Modal.Ada) {
            Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                modal.rincian.forEach { r -> BarisModal(r.nama, jumlah(r.jumlah, r.satuan), uang(r.nilaiRp)) }
                BarisModal(stringResource(R.string.buatan_sekali), null, uang(modal.rp))
                daftar.hargaKemasan(b)?.takeIf { buatan.lengkap }?.let { BarisModal(stringResource(R.string.buatan_per, satuanTampil(b.kemasan)), null, uang(it.roundToLong())) }
            }
        } else if (modal is Modal.HargaKurang) {
            Text(
                stringResource(R.string.menu_harga_kurang_isi, modal.bahan.joinToString(koma)), Modifier.padding(top = 20.dp),
                style = HurufKloply.kecil, color = Kloply.warna.teks2,
            )
        }
        FlowRow(Modifier.padding(top = 12.dp).offset(x = (-12).dp)) {
            TombolTeks(stringResource(R.string.buatan_dibeli), onClick = onDibeli)
            TombolTeks(stringResource(R.string.resep_hapus), onClick = onHapus)
        }
    }
}
