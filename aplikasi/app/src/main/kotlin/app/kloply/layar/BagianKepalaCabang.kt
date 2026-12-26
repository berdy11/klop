package app.kloply.layar

import android.content.ActivityNotFoundException
import android.content.res.Resources
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import app.kloply.ALAMAT_UNDANGAN
import app.kloply.Cadangan
import app.kloply.DrafHp
import app.kloply.Hasil
import app.kloply.KepalaCabang
import app.kloply.R
import app.kloply.Undangan
import app.kloply.UndanganKeluar
import app.kloply.bagikanTeks
import app.kloply.mesin.tanggal
import app.kloply.mesin.waktu
import app.kloply.salinRahasia
import app.kloply.tema.Bunyi
import app.kloply.tema.FokusSetelahTerbuka
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianTeks
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarBila
import app.kloply.tema.LembarUntuk
import app.kloply.tema.TombolBahaya
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import java.time.ZoneId
import kotlinx.coroutines.launch

/** Batas nama panggilan di server/usaha/001_usaha.sql. */
private const val PANJANG_NAMA = 40

@Composable
fun ingatUndangan(cadangan: Cadangan): Undangan {
    val konteks = LocalContext.current.applicationContext
    return remember(cadangan) { Undangan(cadangan, DrafHp(konteks, "undangan")) }
}

/**
 * Kepala cabang di layar pengaturan satu cabang: siapa yang memegangnya, undangan yang belum diterima, mengundang, dan mengeluarkan.
 * Berdiri sendiri, termasuk lembarnya. [cabang] adalah id cabang di HP ini.
 */
@Composable
fun BagianKepalaCabang(
    undangan: Undangan,
    cabang: String,
    namaCabang: String,
    namaUsaha: String,
    zona: ZoneId,
    pesan: SnackbarHostState,
    modifier: Modifier = Modifier,
    onMasuk: () -> Unit,
) {
    val w = Kloply.warna
    val teks = LocalResources.current
    val umpan = Kloply.umpan
    val lingkup = rememberCoroutineScope()
    var muat by remember { mutableIntStateOf(0) }
    var hasil by remember(cabang) { mutableStateOf<Hasil<List<KepalaCabang>>?>(null) }
    var mengundang by rememberSaveable(cabang) { mutableStateOf(false) }
    var keluarkan by remember(cabang) { mutableStateOf<KepalaCabang?>(null) }
    var membatalkan by remember { mutableStateOf(false) }
    val menunggu = undangan.menunggu(cabang)
    LaunchedEffect(cabang, undangan.masuk, muat) { if (undangan.masuk) hasil = undangan.kepala(cabang) }

    Column(modifier) {
        Text(stringResource(R.string.kepala_judul), Modifier.semantics { heading() }, style = HurufKloply.label, color = w.teks)
        val h = hasil
        when {
            !undangan.masuk -> {
                Keterangan(stringResource(R.string.kepala_belum_masuk))
                TombolKedua(stringResource(R.string.masuk_tombol), Modifier.padding(top = 12.dp).fillMaxWidth(), onClick = onMasuk)
            }
            h == null -> Keterangan(stringResource(R.string.kepala_memuat))
            h is Hasil.Gagal -> {
                Keterangan(stringResource(h.teks))
                TombolTeks(stringResource(R.string.umum_coba_lagi), Modifier.offset(x = (-12).dp)) { hasil = null; muat++ }
            }
            h is Hasil.Ada -> {
                if (h.isi.isEmpty() && menunggu == null) Keterangan(stringResource(R.string.kepala_kosong))
                h.isi.forEach { k ->
                    Orang(k.panggilan, stringResource(R.string.kepala_sejak, tanggal(k.masuk.atZone(zona).toLocalDate()))) {
                        TombolTeks(stringResource(R.string.kepala_keluarkan_nama, k.panggilan), Modifier.offset(x = (-12).dp)) { keluarkan = k }
                    }
                }
                if (menunggu != null) {
                    Orang(menunggu.panggilan, stringResource(R.string.kepala_menunggu, waktu(menunggu.sampai.atZone(zona)))) {
                        TombolTeks(stringResource(R.string.kepala_kirim_lagi), Modifier.offset(x = (-12).dp)) { mengundang = true }
                        TombolTeks(stringResource(if (membatalkan) R.string.kepala_membatalkan else R.string.kepala_batal), Modifier.offset(x = (-12).dp)) {
                            if (!membatalkan) {
                                membatalkan = true
                                lingkup.launch {
                                    val g = undangan.batalkan(cabang)
                                    membatalkan = false
                                    umpan(if (g == null) Bunyi.HAPUS else Bunyi.SALAH)
                                    pesan.showSnackbar(if (g == null) teks.getString(R.string.kepala_dibatalkan, menunggu.panggilan) else teks.getString(g))
                                }
                            }
                        }
                    }
                } else {
                    TombolKedua(stringResource(R.string.kepala_undang), Modifier.padding(top = 12.dp).fillMaxWidth()) { mengundang = true }
                }
            }
        }
    }

    LembarBila(mengundang) {
        LembarUndang(undangan, cabang, namaCabang, namaUsaha, zona, { mengundang = false }) { kabar ->
            mengundang = false
            if (kabar != null) lingkup.launch { pesan.showSnackbar(teks.getString(kabar)) }
        }
    }
    LembarUntuk(keluarkan) { k ->
        LembarKeluarkan(undangan, k, namaCabang, { keluarkan = null }) {
            keluarkan = null
            muat++
            lingkup.launch { pesan.showSnackbar(teks.getString(R.string.kepala_dikeluarkan, k.panggilan, namaCabang)) }
        }
    }
}

@Composable
private fun Keterangan(teks: String) = Text(teks, Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = Kloply.warna.teks2)

@Composable
private fun Orang(nama: String, isi: String, tombol: @Composable () -> Unit) = Column(Modifier.fillMaxWidth().padding(top = 12.dp)) {
    Text(nama, style = HurufKloply.isi, color = Kloply.warna.teks)
    Keterangan(isi)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { tombol() }
}

internal fun pesanUndangan(teks: Resources, u: UndanganKeluar, cabang: String, usaha: String, zona: ZoneId): String = teks.getString(
    R.string.kepala_pesan, u.panggilan, cabang, if (usaha.isBlank()) "" else teks.getString(R.string.kepala_pesan_usaha, usaha),
    "$ALAMAT_UNDANGAN#${u.kode}", waktu(u.sampai.atZone(zona)),
)

/**
 * Undangannya baru dibuat saat salah satu tombol diketuk. Pesan dan penerimanya terlihat di WhatsApp sebelum dikirim (kebijakan IZN-9).
 * Bila undangan untuk cabang ini masih berlaku, yang sama yang dikirim lagi.
 */
@Composable
internal fun LembarUndang(
    undangan: Undangan, cabang: String, namaCabang: String, namaUsaha: String, zona: ZoneId, onTutup: () -> Unit, onJadi: (Int?) -> Unit,
) {
    val w = Kloply.warna
    val konteks = LocalContext.current
    val teks = LocalResources.current
    val umpan = Kloply.umpan
    val lingkup = rememberCoroutineScope()
    val fokus = remember { FocusRequester() }
    // Diingat sejak dibuka, supaya isinya tidak berganti saat lembarnya turun.
    val lama = remember { undangan.menunggu(cabang) }
    var nama by rememberSaveable { mutableStateOf(lama?.panggilan.orEmpty()) }
    var tombol by remember { mutableStateOf<Int?>(null) }
    var gagal by remember { mutableStateOf<Int?>(null) }
    var diminta by remember { mutableStateOf(false) }
    val panggilan = nama.trim().replace(Regex("""\s+"""), " ")
    val siap = panggilan.isNotEmpty()

    fun jalankan(t: Int, kabar: Int?, aksi: (UndanganKeluar) -> Unit) {
        if (!siap) {
            diminta = true
            fokus.requestFocus()
            return
        }
        if (tombol != null) return
        tombol = t
        gagal = null
        lingkup.launch {
            // Gagal membuka WhatsApp tidak membuat undangan kedua.
            val g = if (undangan.menunggu(cabang)?.panggilan == panggilan) null else undangan.buat(cabang, panggilan)
            tombol = null
            val u = undangan.menunggu(cabang)
            if (g != null || u == null) {
                gagal = g ?: R.string.ganggu_server
                return@launch umpan(Bunyi.SALAH)
            }
            try {
                aksi(u)
                onJadi(kabar)
            } catch (_: ActivityNotFoundException) {
                gagal = R.string.link_tanpa_aplikasi
            }
        }
    }

    Lembar(
        stringResource(R.string.kepala_undang), stringResource(R.string.kepala_undang_isi, namaCabang), onTutup,
        kaki = {
            Kabar(gagal, Proses.UNDANG.takeIf { tombol != null })
            if (gagal == null) Kurangnya(if (siap) null else stringResource(R.string.kepala_nama_kurang), diminta)
            TombolUtama(
                stringResource(if (tombol == R.string.kartu_kirim) R.string.kepala_membuat else R.string.kartu_kirim), Modifier.fillMaxWidth(), siap,
                proses = tombol == R.string.kartu_kirim,
            ) {
                jalankan(R.string.kartu_kirim, null) { bagikanTeks(konteks, pesanUndangan(teks, it, namaCabang, namaUsaha, zona), teks.getString(R.string.kepala_undang)) }
            }
            TombolKedua(stringResource(if (tombol == R.string.link_salin) R.string.kepala_membuat else R.string.link_salin), Modifier.fillMaxWidth()) {
                // Android 13 ke atas sudah menampilkan tandanya sendiri.
                jalankan(R.string.link_salin, R.string.link_disalin.takeIf { Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU }) {
                    salinRahasia(konteks, teks.getString(R.string.kepala_link), "$ALAMAT_UNDANGAN#${it.kode}")
                }
            }
        },
    ) {
        if (lama != null) {
            Text(
                stringResource(R.string.kepala_masih, lama.panggilan, waktu(lama.sampai.atZone(zona))), Modifier.padding(top = 16.dp),
                style = HurufKloply.kecil, color = w.teks,
            )
        } else {
            IsianTeks(
                stringResource(R.string.kepala_nama), stringResource(R.string.kepala_nama_contoh), nama, { nama = it.take(PANJANG_NAMA); gagal = null },
                KeyboardOptions(capitalization = KeyboardCapitalization.Words, autoCorrectEnabled = false, imeAction = ImeAction.Done),
                Modifier.padding(top = 20.dp).focusRequester(fokus),
            )
            FokusSetelahTerbuka(fokus)
        }
        Text(stringResource(R.string.kepala_sekali), Modifier.padding(top = 12.dp), style = HurufKloply.kecil, color = w.teks2)
    }
}

@Composable
private fun LembarKeluarkan(undangan: Undangan, k: KepalaCabang, namaCabang: String, onTutup: () -> Unit, onKeluar: () -> Unit) {
    val umpan = Kloply.umpan
    val lingkup = rememberCoroutineScope()
    var proses by remember { mutableStateOf<Proses?>(null) }
    var gagal by remember { mutableStateOf<Int?>(null) }
    Lembar(
        stringResource(R.string.kepala_keluarkan_judul, k.panggilan, namaCabang), stringResource(R.string.kepala_keluarkan_isi, k.panggilan), onTutup,
        kaki = {
            Kabar(gagal, proses)
            TombolBahaya(stringResource(proses?.teks ?: R.string.kepala_keluarkan), Modifier.fillMaxWidth(), proses != null) {
                if (proses == null) {
                    proses = Proses.KELUARKAN
                    gagal = null
                    lingkup.launch {
                        gagal = undangan.keluarkan(k.orang)
                        proses = null
                        umpan(if (gagal == null) Bunyi.HAPUS else Bunyi.SALAH)
                        if (gagal == null) onKeluar()
                    }
                }
            }
            TombolKedua(stringResource(R.string.umum_batal), Modifier.fillMaxWidth(), aktif = proses == null, onClick = onTutup)
        },
    ) {}
}
