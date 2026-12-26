package app.kloply.layar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kloply.CabangDipegang
import app.kloply.Cadangan
import app.kloply.Hasil
import app.kloply.IsiUndangan
import app.kloply.Peran
import app.kloply.R
import app.kloply.Undangan
import app.kloply.Usaha
import app.kloply.ambilUndangan
import app.kloply.tema.BilahSub
import app.kloply.tema.Bunyi
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianCatatan
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarBila
import app.kloply.tema.TombolBahaya
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi
import kotlinx.coroutines.launch

/**
 * Menerima undangan cabang: masuk bila belum, lihat siapa yang mengajak dan cabang mana, lalu terima. Tidak ada yang berubah di HP ini
 * sebelum "Terima undangan" diketuk.
 */
@Composable
fun LayarUndangan(
    usaha: Usaha,
    cadangan: Cadangan,
    undangan: Undangan,
    /** Dari link. Kosong bila dibuka sendiri, atau linknya terpotong. */
    kodeAwal: String,
    onTutup: () -> Unit,
) {
    var kode by rememberSaveable { mutableStateOf(kodeAwal) }
    // Undangan kedua yang dibuka selagi layar ini tampil menggantikan yang pertama.
    var dariLink by rememberSaveable { mutableStateOf(kodeAwal) }
    if (dariLink != kodeAwal) {
        dariLink = kodeAwal
        kode = kodeAwal
    }
    when {
        kode.isEmpty() -> TempelUndangan({ kode = it }, onTutup)
        !undangan.masuk -> LayarMasuk(cadangan, usaha::untukCadangan, onTutup, undangan = true) {}
        else -> TerimaUndangan(usaha, cadangan, undangan, kode, onLain = { kode = "" }, onTutup)
    }
}

@Composable
private fun Kerangka(onTutup: () -> Unit, kaki: @Composable ColumnScope.() -> Unit, isi: @Composable ColumnScope.() -> Unit) {
    BackHandler(onBack = onTutup)
    Box(Modifier.fillMaxSize().cahayaTepi()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onTutup) {}
            Column(
                Modifier.weight(1f).fillMaxWidth().pudarBawah().verticalScroll(rememberScrollState())
                    .padding(horizontal = sisi()).padding(top = 8.dp, bottom = 32.dp),
                content = isi,
            )
            KakiLayar(isi = kaki)
        }
    }
}

@Composable
private fun JudulLayar(teks: String, modifier: Modifier = Modifier) =
    Text(teks, modifier.semantics { heading() }, style = HurufKloply.layar, color = Kloply.warna.teks)

@Composable
private fun TempelUndangan(onKode: (String) -> Unit, onTutup: () -> Unit) {
    val klip = LocalClipboard.current
    val lingkup = rememberCoroutineScope()
    val fokus = remember { FocusRequester() }
    var teks by rememberSaveable { mutableStateOf("") }
    var diminta by remember { mutableStateOf(false) }
    val kode = ambilUndangan(teks)
    Kerangka(
        onTutup,
        kaki = {
            Kurangnya(
                when {
                    kode != null -> null
                    teks.isBlank() -> stringResource(R.string.undang_tempel_kurang)
                    else -> stringResource(R.string.undang_tempel_salah)
                },
                diminta,
            )
            TombolUtama(stringResource(R.string.umum_lanjut), Modifier.fillMaxWidth(), siap = kode != null) {
                if (kode != null) onKode(kode) else {
                    diminta = true
                    fokus.requestFocus()
                }
            }
        },
    ) {
        JudulLayar(stringResource(R.string.undang_tempel_judul))
        Text(stringResource(R.string.undang_tempel_isi), Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = Kloply.warna.teks2)
        IsianCatatan(
            stringResource(R.string.undang_tempel_label), stringResource(R.string.undang_tempel_contoh), teks, { teks = it; diminta = false },
            Modifier.padding(top = 24.dp).focusRequester(fokus), baris = 3,
        )
        TombolTeks(stringResource(R.string.undang_tempel), Modifier.offset(x = (-12).dp)) {
            // Papan klip hanya dibaca saat tombol ini ditekan (butir 60).
            lingkup.launch {
                val isi = klip.getClipEntry()?.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString().orEmpty()
                val ada = ambilUndangan(isi)
                if (ada != null) onKode(ada) else { teks = isi; diminta = true }
            }
        }
    }
}

@Composable
private fun TerimaUndangan(usaha: Usaha, cadangan: Cadangan, undangan: Undangan, kode: String, onLain: () -> Unit, onTutup: () -> Unit) {
    val w = Kloply.warna
    val umpan = Kloply.umpan
    val lingkup = rememberCoroutineScope()
    var isi by remember(kode) { mutableStateOf<IsiUndangan?>(null) }
    var proses by remember { mutableStateOf<Proses?>(null) }
    var gagal by remember { mutableStateOf<Int?>(null) }
    // Sudah diterima server, tetapi catatannya belum terambil.
    var diterima by remember(kode) { mutableStateOf<CabangDipegang?>(null) }
    var mengganti by rememberSaveable { mutableStateOf(false) }
    var mengekspor by rememberSaveable { mutableStateOf(false) }
    val berisi = remember { usaha.untukCadangan().milikSendiri }

    suspend fun lihat() {
        proses = Proses.LIHAT
        gagal = null
        when (val h = undangan.lihat(kode)) {
            is Hasil.Ada -> isi = h.isi
            is Hasil.Gagal -> gagal = h.teks
        }
        proses = null
    }
    LaunchedEffect(kode) { lihat() }

    /** Cabangnya memang sudah terbuka di HP ini. */
    fun sudahTerbuka(u: IsiUndangan) = u.sudah != null && u.sudah.id == cadangan.usahaId && cadangan.cabangKu?.let(cadangan::idServer) == u.sudah.cabang

    fun terima(u: IsiUndangan) {
        if (proses != null) return
        if (sudahTerbuka(u)) return onTutup()
        proses = Proses.TERIMA
        gagal = null
        lingkup.launch {
            when (val h = diterima?.let { Hasil.Ada(it) } ?: undangan.terima(kode, u)) {
                is Hasil.Gagal -> gagal = h.teks
                is Hasil.Ada -> {
                    diterima = h.isi
                    // Bila berhasil, semua layar dibangun ulang dan layar ini ikut hilang.
                    if (cadangan.sambungAnggota(h.isi.id) != null) gagal = R.string.undang_ambil_gagal else umpan(Bunyi.SETUJUI)
                }
            }
            if (gagal != null) umpan(Bunyi.SALAH)
            proses = null
        }
    }

    val u = isi
    if (u == null) {
        Kerangka(
            onTutup,
            kaki = {
                Kabar(null, proses)
                // Undangan yang tidak berlaku tidak berubah bila dicoba lagi.
                val percuma = gagal == R.string.undang_lewat && proses == null
                if (percuma) TombolUtama(stringResource(R.string.undang_tempel_lain), Modifier.fillMaxWidth(), onClick = onLain)
                else TombolUtama(stringResource(proses?.teks ?: R.string.umum_coba_lagi), Modifier.fillMaxWidth(), proses = proses != null) { lingkup.launch { lihat() } }
                if (proses == null && !percuma) TombolKedua(stringResource(R.string.undang_tempel_lain), Modifier.fillMaxWidth(), onClick = onLain)
            },
        ) {
            JudulLayar(stringResource(R.string.undang_judul))
            gagal?.let { Text(stringResource(it), Modifier.padding(top = 8.dp), style = HurufKloply.isi, color = w.teks) }
        }
        return
    }

    Kerangka(
        onTutup,
        kaki = {
            Kabar(gagal, proses)
            TombolUtama(
                when {
                    proses != null -> stringResource(proses!!.teks)
                    diterima != null -> stringResource(R.string.umum_coba_lagi)
                    u.sudah != null -> stringResource(R.string.undang_sudah_buka, u.cabang)
                    else -> stringResource(R.string.undang_terima)
                },
                Modifier.fillMaxWidth(), proses = proses != null,
            ) {
                if (berisi && diterima == null && !sudahTerbuka(u)) mengganti = true else terima(u)
            }
            TombolKedua(stringResource(R.string.undang_nanti), Modifier.fillMaxWidth(), aktif = proses == null, onClick = onTutup)
        },
    ) {
        if (u.sudah != null) {
            JudulLayar(stringResource(R.string.undang_sudah))
            Text(stringResource(R.string.undang_sudah_isi, u.cabang, u.usaha), Modifier.padding(top = 8.dp), style = HurufKloply.isi, color = w.teks)
        } else {
            Text(stringResource(R.string.undang_dari, u.usaha), style = HurufKloply.isi, color = w.teks2)
            JudulLayar(stringResource(R.string.undang_jadi, u.cabang), Modifier.padding(top = 4.dp))
            Text(stringResource(R.string.undang_panggilan, u.panggilan), Modifier.padding(top = 8.dp), style = HurufKloply.isi, color = w.teks2)
            Wadah(Modifier.padding(top = 20.dp)) {
                BarisBuka(stringResource(R.string.undang_kerja), stringResource(R.string.undang_kerja_isi), null)
                BarisBuka(stringResource(R.string.undang_lihat), stringResource(R.string.undang_lihat_isi), null)
                BarisBuka(stringResource(R.string.undang_pemilik), stringResource(R.string.undang_pemilik_isi), null)
            }
            Column(Modifier.padding(top = 20.dp)) { CatatanInfo(stringResource(R.string.undang_terlihat), null) {} }
        }
        if (berisi) {
            Text(stringResource(R.string.undang_ada_catatan, u.cabang), Modifier.padding(top = 20.dp), style = HurufKloply.kecil, color = w.teks)
        }
    }

    LembarBila(mengganti && !mengekspor) {
        Lembar(
            stringResource(R.string.undang_ganti_judul), stringResource(R.string.undang_ganti_isi, u.cabang), { mengganti = false },
            kaki = {
                TombolBahaya(stringResource(R.string.undang_ganti_tombol), Modifier.fillMaxWidth()) {
                    if (mengganti) {
                        mengganti = false
                        terima(u)
                    }
                }
                TombolKedua(stringResource(R.string.umum_batal), Modifier.fillMaxWidth()) { mengganti = false }
            },
        ) {
            val aman = cadangan.peran == Peran.PEMILIK && cadangan.terakhir != null && cadangan.tertunda == 0
            Text(
                stringResource(if (aman) R.string.undang_ganti_aman else R.string.undang_ganti_belum), Modifier.padding(top = 16.dp),
                style = HurufKloply.kecil, color = w.teks,
            )
            TombolTeks(stringResource(R.string.undang_ganti_simpan), Modifier.offset(x = (-12).dp).padding(top = 4.dp)) { mengekspor = true }
        }
    }
    LembarBila(mengekspor) { LembarEkspor(usaha, { mengekspor = false }) { mengekspor = false } }
}

/** Salinan catatan cabang di usaha [nama] sudah dihapus dari HP ini. */
@Composable
internal fun LembarDilepas(nama: String, onTutup: () -> Unit) = Lembar(
    stringResource(R.string.undang_dilepas_judul), stringResource(R.string.undang_dilepas_isi, nama), onTutup,
    kaki = { TombolUtama(stringResource(R.string.umum_tutup), Modifier.fillMaxWidth(), onClick = onTutup) },
) {
    Text(stringResource(R.string.undang_dilepas_salah), Modifier.padding(top = 12.dp), style = HurufKloply.kecil, color = Kloply.warna.teks2)
}
