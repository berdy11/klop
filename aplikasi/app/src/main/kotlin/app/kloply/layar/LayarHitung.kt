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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import app.kloply.BahanHitung
import app.kloply.BukuHitungan
import app.kloply.HitunganStok
import app.kloply.R
import app.kloply.mesin.hariTanggal
import app.kloply.mesin.jam
import app.kloply.mesin.tanggal
import app.kloply.mesin.waktu
import app.kloply.tema.Bunyi
import app.kloply.tema.ButirWaktu
import app.kloply.tema.GambarKosong
import app.kloply.tema.HurufKloply
import app.kloply.tema.Ilustrasi
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.LembarUntuk
import app.kloply.tema.Panah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolUtama
import app.kloply.tema.kaca
import app.kloply.tema.sisi
import app.kloply.tema.tanya
import kotlinx.coroutines.launch
import kotlin.math.ceil

/** Sekitar 7 menit untuk 15 bahan (perkiraan) [D]; diganti catatan waktu usaha sendiri setelah data tersimpan. */
internal fun menit(jumlahBahan: Int) = ceil(jumlahBahan * 7 / 15.0).toInt().coerceAtLeast(1)

@Composable
fun LayarHitung(
    hitungan: HitunganStok,
    riwayat: BukuHitungan,
    /** Bahannya masih dari menu contoh. */
    contoh: Boolean,
    pesan: SnackbarHostState,
    ruang: PaddingValues,
    onMulai: () -> Unit,
    onUlang: () -> Unit,
    onMenu: () -> Unit,
) {
    val w = Kloply.warna
    val tepi = Modifier.padding(horizontal = sisi())
    val zona = riwayat.zona
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    val umpan = Kloply.umpan
    var banyak by rememberSaveable { mutableIntStateOf(20) }
    var dibuka by rememberSaveable(stateSaver = IsianHitungan.Penyimpan) { mutableStateOf<IsianHitungan?>(null) }
    val berikut = riwayat.berikut
    val terlewat = berikut != null && berikut < riwayat.sekarang()

    fun kabari(isi: String, tombol: Int, aksi: () -> Unit) {
        lingkup.launch { if (pesan.tanya(isi, teks.getString(tombol))) aksi() }
    }

    LazyColumn(contentPadding = ruang) {
        item {
            Column(tepi) {
                Text(stringResource(R.string.hitung_judul), Modifier.semantics { heading() }, style = HurufKloply.layar, color = w.teks)
                if (hitungan.total > 0) Text(
                    stringResource(R.string.hitung_opname, hitungan.total),
                    Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3,
                )
            }
        }
        item {
            Column(tepi.padding(top = 24.dp).fillMaxWidth().kaca(SudutKartu).padding(24.dp)) {
                Text(
                    stringResource(
                        when {
                            hitungan.total == 0 -> R.string.hitung_tanpa_bahan
                            berikut == null -> R.string.hitung_pertama_label
                            terlewat -> R.string.hitung_waktunya
                            else -> R.string.hitung_berikut
                        },
                    ),
                    style = HurufKloply.keterangan, color = w.teks3,
                )
                Text(
                    when {
                        hitungan.total == 0 -> stringResource(R.string.hitung_tanpa_bahan_judul)
                        berikut == null -> stringResource(R.string.hitung_pertama)
                        else -> "${hariTanggal(berikut.toLocalDate())} · ${jam(berikut.toLocalTime(), zona)}"
                    },
                    Modifier.padding(top = 4.dp), style = HurufKloply.kartu, color = w.teks,
                )
                Text(
                    when {
                        hitungan.total == 0 -> stringResource(R.string.hitung_tanpa_bahan_ket)
                        hitungan.terisi > 0 -> stringResource(R.string.hitung_tersimpan, hitungan.terisi, hitungan.total)
                        else -> listOfNotNull(
                            stringResource(R.string.hitung_perkiraan, hitungan.total, menit(hitungan.total)),
                            hitungan.bahan.mapNotNull { it.tempat }.distinct().joinToString(", ").ifEmpty { null },
                            if (berikut == null) stringResource(R.string.hitung_pertama_ket) else null,
                        ).joinToString("\n")
                    },
                    Modifier.padding(top = 4.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.teks2,
                )
                if (hitungan.total == 0) {
                    GambarKosong(Ilustrasi.BAHAN, Modifier.align(Alignment.CenterHorizontally).padding(top = 20.dp, bottom = 4.dp))
                    TombolUtama(stringResource(R.string.lapor_buka_menu), Modifier.padding(top = 16.dp).fillMaxWidth(), onClick = onMenu)
                    return@Column
                }
                TombolUtama(
                    stringResource(if (hitungan.terisi > 0) R.string.hitung_lanjutkan else R.string.hitung_mulai),
                    Modifier.padding(top = 16.dp).fillMaxWidth(), onClick = onMulai,
                )
                if (hitungan.terisi > 0) {
                    TombolKedua(stringResource(R.string.hitung_ulang), Modifier.padding(top = 8.dp).fillMaxWidth(), onClick = onUlang)
                }
            }
        }
        if (hitungan.total > 0) {
            item { JudulBagian(stringResource(R.string.hitung_wajib), tepi) }
            item {
                Column(tepi.fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
                    hitungan.bahan.groupBy { it.tempat }.forEach { (tempat, isi) ->
                        if (tempat != null) Kelompok(tempat, isi) else isi.forEach { BarisBahanHitung(it) }
                    }
                }
            }
            if (contoh) {
                item {
                    Text(
                        stringResource(R.string.hitung_contoh), tepi.padding(top = 12.dp),
                        style = HurufKloply.keterangan, color = w.teks3,
                    )
                }
            }
        }
        if (riwayat.isi.isNotEmpty()) {
            item { JudulBagian(stringResource(R.string.hitung_riwayat), tepi) }
            item {
                Column(tepi.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                    val urut = riwayat.isi.asReversed()
                    val tampil = urut.take(banyak)
                    tampil.forEachIndexed { i, h ->
                        ButirWaktu(
                            waktu(h.saat.atZone(zona)),
                            stringResource(R.string.hitung_riwayat_isi, h.isi.size, tanggal(h.sampai)),
                            if (i == urut.lastIndex) stringResource(R.string.hitung_stok_awal) else "",
                            pertama = i == 0, terakhir = i == tampil.lastIndex, namaBuka = stringResource(R.string.hitung_lihat),
                        ) {
                            pesan.currentSnackbarData?.dismiss()
                            dibuka = IsianHitungan.dari(h)
                        }
                    }
                    if (urut.size > banyak) {
                        TombolKedua(
                            stringResource(R.string.hitung_lihat_lagi, minOf(20, urut.size - banyak)),
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                        ) { banyak += 20 }
                    }
                }
            }
        }
    }

    LembarUntuk(dibuka) { i ->
        val h = remember(i) { riwayat.isi.find { it.id == i.id } } ?: return@LembarUntuk
        LembarHitungan(
            h, i, waktu(h.saat.atZone(zona)),
            onTutup = {
                if (dibuka === i) {
                    dibuka = null
                    if (i.berubah(h)) kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { dibuka = i }
                }
            },
            onSimpan = {
                if (dibuka === i) {
                    dibuka = null
                    if (i.berubah(h)) {
                        riwayat.taruh(h.copy(isi = i.hasil(h)))
                        umpan(Bunyi.SIMPAN)
                        kabari(teks.getString(R.string.hitung_diperbarui), R.string.umum_urungkan) { riwayat.taruh(h) }
                    }
                }
            },
            onHapus = {
                if (dibuka === i) {
                    dibuka = null
                    riwayat.hapus(h)
                    umpan(Bunyi.HAPUS)
                    kabari(teks.getString(R.string.hitung_dihapus, tanggal(h.sampai)), R.string.umum_urungkan) { riwayat.taruh(h) }
                }
            },
        )
    }
}

@Composable
private fun BarisBahanHitung(b: BahanHitung) {
    val w = Kloply.warna
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
        Text(b.nama, style = HurufKloply.isi, color = w.teks)
        Text(stringResource(R.string.hitung_per, b.kemasanLengkap), style = HurufKloply.keterangan, color = w.teks3)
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
