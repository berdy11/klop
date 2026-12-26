package app.kloply.layar

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.BuildConfig
import app.kloply.Cadangan
import app.kloply.HasilSambung
import app.kloply.IsiCadangan
import app.kloply.KeadaanCadangan
import app.kloply.R
import app.kloply.ambilKode
import app.kloply.emailLengkap
import app.kloply.teksBanyak
import app.kloply.tema.BilahSub
import app.kloply.tema.Bunyi
import app.kloply.tema.FokusSetelahTerbuka
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianKode
import app.kloply.tema.IsianTeks
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LokalSempit
import app.kloply.tema.LembarBila
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal enum class Proses(val teks: Int) {
    KIRIM(R.string.masuk_mengirim),
    PERIKSA(R.string.masuk_memeriksa),
    ULANG(R.string.masuk_mengirim_ulang),
    SAMBUNG(R.string.masuk_menyambung),
    LIHAT(R.string.undang_membuka),
    TERIMA(R.string.undang_menerima),
    UNDANG(R.string.kepala_membuat),
    KELUARKAN(R.string.kepala_mengeluarkan),
}

internal const val JEDA_KODE = 60_000L // batas Supabase per email; juga aturan butir 61

/**
 * Masuk dengan kode dari email. Daftar memakai langkah yang sama. Tombol Google menyusul setelah penyedianya diatur;
 * tombol yang belum berfungsi tidak ditampilkan (butir 86).
 */
@Composable
fun LayarMasuk(
    cadangan: Cadangan, isi: () -> IsiCadangan, onTutup: () -> Unit, kebijakan: Boolean = BuildConfig.KEBIJAKAN,
    /** Masuk untuk menerima undangan cabang: cadangan lama di akunnya tidak ditawarkan, karena yang dibuka cabangnya. */
    undangan: Boolean = false,
    onSelesai: () -> Unit,
) {
    val w = Kloply.warna
    val konteks = LocalContext.current
    val akun = cadangan.akun
    val lingkup = rememberCoroutineScope()
    val umpan = Kloply.umpan
    var email by rememberSaveable { mutableStateOf("") }
    var kode by rememberSaveable { mutableStateOf("") }
    // Alamat yang terakhir dikirimi kode, dan kapan boleh dikirimi lagi.
    var tujuan by rememberSaveable { mutableStateOf("") }
    var bolehUlang by rememberSaveable { mutableLongStateOf(0L) }
    var lembarKode by rememberSaveable { mutableStateOf(false) }
    var proses by remember { mutableStateOf<Proses?>(null) }
    var gangguan by remember { mutableStateOf<Int?>(null) }
    var diminta by remember { mutableStateOf(false) }
    val fokusEmail = remember { FocusRequester() }
    val kurang = when {
        email.isBlank() -> R.string.masuk_kurang_email
        !emailLengkap(email) -> R.string.masuk_kurang_lengkap
        else -> null
    }

    fun kerjakan(p: Proses, kerja: suspend () -> Unit) {
        if (proses != null) return
        proses = p
        gangguan = null
        lingkup.launch {
            try {
                kerja()
            } finally {
                proses = null
            }
        }
    }

    fun kirimKode(p: Proses, ke: String) = kerjakan(p) {
        val g = akun.kirimKode(ke)
        if (g == null) {
            tujuan = ke
            bolehUlang = cadangan.jam().toEpochMilli() + JEDA_KODE
            kode = ""
            lembarKode = true
            umpan(Bunyi.KIRIM)
        } else {
            gangguan = g.teks
            umpan(Bunyi.SALAH)
        }
    }

    fun lanjut() {
        val ke = email.trim()
        if (kurang != null) {
            diminta = true
            fokusEmail.requestFocus()
        } else if (ke == tujuan && cadangan.jam().toEpochMilli() < bolehUlang) {
            // Kodenya baru saja dikirim; cukup dibuka lagi.
            gangguan = null
            lembarKode = true
        } else {
            kirimKode(Proses.KIRIM, ke)
        }
    }

    fun masuk() = kerjakan(if (akun.masuk) Proses.SAMBUNG else Proses.PERIKSA) {
        if (!akun.masuk) {
            // Kode hanya sekali pakai, jadi hasilnya tetap disimpan walau layarnya ditutup.
            val g = withContext(NonCancellable) { akun.periksaKode(tujuan, kode) }
            if (g != null) {
                gangguan = g.teks
                umpan(Bunyi.SALAH)
                return@kerjakan
            }
            umpan(Bunyi.SETUJUI)
        }
        if (undangan) return@kerjakan onSelesai()
        proses = Proses.SAMBUNG
        when (cadangan.setelahMasuk(isi())) {
            HasilSambung.DICADANGKAN -> onSelesai()
            HasilSambung.TERTUNDA -> gangguan = R.string.masuk_tertunda
            // Yang satu membangun ulang semua layar, yang satu membuka lembar pilihan.
            HasilSambung.DIKEMBALIKAN, HasilSambung.MEMILIH -> Unit
        }
    }

    BackHandler(onBack = onTutup)
    Box(Modifier.fillMaxSize().cahayaTepi()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onTutup) {}
            Column(
                Modifier.weight(1f).fillMaxWidth().pudarBawah().verticalScroll(rememberScrollState())
                    .padding(horizontal = sisi()).padding(top = 8.dp, bottom = 32.dp),
            ) {
                Image(
                    painterResource(if (w.gelap) R.drawable.logo_lengkap_gelap else R.drawable.logo_lengkap),
                    stringResource(R.string.app_name), Modifier.width(112.dp),
                )
                Text(
                    stringResource(if (undangan) R.string.undang_masuk_judul else R.string.masuk_judul), Modifier.padding(top = 20.dp).semantics { heading() },
                    style = HurufKloply.layar, color = w.teks,
                )
                Text(stringResource(if (undangan) R.string.undang_masuk_isi else R.string.masuk_isi), Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks2)
                IsianTeks(
                    stringResource(R.string.masuk_email), stringResource(R.string.masuk_email_contoh), email, { email = it; gangguan = null },
                    KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                    Modifier.padding(top = 24.dp).focusRequester(fokusEmail), jenisIsi = ContentType.EmailAddress,
                )
                Text(stringResource(R.string.masuk_daftar), Modifier.padding(top = 8.dp), style = HurufKloply.keterangan, color = w.teks3)
                Column(Modifier.padding(top = 28.dp)) { CatatanInfo(stringResource(if (undangan) R.string.undang_masuk_data else R.string.masuk_data), null) {} }
                if (kebijakan) TombolTeks(stringResource(R.string.privasi_judul), Modifier.offset(x = (-12).dp)) {
                    if (!konteks.bukaAlamat(ALAMAT_PRIVASI)) gangguan = R.string.alamat_gagal
                }
            }
            KakiLayar {
                Kabar(gangguan.takeIf { !lembarKode }, proses)
                if (gangguan == null || lembarKode) Kurangnya(kurang?.let { stringResource(it) }, diminta)
                TombolUtama(
                    stringResource((proses.takeIf { !lembarKode })?.teks ?: R.string.masuk_kirim), Modifier.fillMaxWidth(),
                    siap = kurang == null, proses = proses != null, onClick = ::lanjut,
                )
            }
        }
    }

    val memilih = !undangan && cadangan.keadaan == KeadaanCadangan.MEMILIH && akun.masuk
    if (memilih) {
        LembarPilih(cadangan, isi, onTutup = onSelesai, onSelesai = onSelesai)
    }
    LembarBila(lembarKode && !memilih) {
        LembarKode(
            tujuan, kode, { kode = it; gangguan = null }, bolehUlang, { cadangan.jam().toEpochMilli() }, proses, gangguan, akun.masuk,
            onTutup = {
                lembarKode = false
                gangguan = null
                // Sudah masuk, hanya cadangannya yang belum terbaca.
                if (akun.masuk) onSelesai()
            },
            onUlang = { kirimKode(Proses.ULANG, tujuan) },
            onMasuk = ::masuk,
        )
    }
}

@Composable
internal fun LembarKode(
    tujuan: String,
    kode: String,
    onKode: (String) -> Unit,
    bolehUlang: Long,
    kini: () -> Long,
    proses: Proses?,
    gangguan: Int?,
    /** Kodenya sudah cocok; tinggal menyambungkan cadangan. */
    cocok: Boolean,
    onTutup: () -> Unit,
    onUlang: () -> Unit,
    @StringRes judul: Int = R.string.kode_judul,
    @StringRes tombol: Int = R.string.masuk_tombol,
    onMasuk: () -> Unit,
) {
    val w = Kloply.warna
    val klip = LocalClipboard.current
    val lingkup = rememberCoroutineScope()
    val fokus = remember { FocusRequester() }
    var tanpaKode by remember { mutableStateOf(false) }
    var diminta by remember { mutableStateOf(false) }
    var sekarang by remember { mutableLongStateOf(kini()) }
    val sisa = ((bolehUlang - sekarang + 999) / 1000).coerceAtLeast(0)
    val siap = kode.length == 6 || cocok
    LaunchedEffect(bolehUlang) {
        sekarang = kini()
        while (sekarang < bolehUlang) {
            delay(1000)
            sekarang = kini()
        }
    }
    Lembar(
        stringResource(judul), stringResource(R.string.kode_ket, tujuan), onTutup,
        kaki = {
            val kabar = gangguan ?: R.string.kode_tidak_ada.takeIf { tanpaKode }
            Kabar(kabar, proses)
            if (kabar == null) Kurangnya(if (siap) null else stringResource(R.string.kode_kurang), diminta)
            TombolUtama(
                stringResource(proses?.takeIf { it != Proses.ULANG }?.teks ?: if (cocok) R.string.umum_coba_lagi else tombol),
                Modifier.fillMaxWidth(), siap, proses != null && proses != Proses.ULANG,
            ) {
                if (siap) {
                    onMasuk()
                } else {
                    diminta = true
                    fokus.requestFocus()
                }
            }
            // Di layar pendek tempatnya untuk "Tempel kode"; tombol ini kembali saat papan ketiknya ditutup (butir 72).
            if (!cocok && !LokalSempit.current) {
                TombolKedua(
                    when {
                        proses == Proses.ULANG -> stringResource(Proses.ULANG.teks)
                        sisa > 0 -> teksBanyak(R.plurals.kode_tunggu, sisa.toInt())
                        else -> stringResource(R.string.kode_ulang)
                    },
                    Modifier.fillMaxWidth(), aktif = sisa == 0L && proses == null, onClick = onUlang,
                )
            }
        },
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.kode_nama), Modifier.weight(1f).clearAndSetSemantics {}, style = HurufKloply.kecil, color = w.teks)
            TombolTeks(stringResource(R.string.kode_tempel), Modifier.offset(x = 12.dp)) {
                // Papan klip hanya dibaca saat tombol ini ditekan (butir 60).
                lingkup.launch {
                    val klipnya = klip.getClipEntry()?.clipData
                    val tempelan = if (klipnya == null || klipnya.itemCount == 0) "" else ambilKode(klipnya.getItemAt(0).text?.toString().orEmpty())
                    tanpaKode = tempelan.length != 6
                    if (!tanpaKode) onKode(tempelan)
                }
            }
        }
        IsianKode(
            kode, { tanpaKode = false; onKode(ambilKode(it, kode)) }, stringResource(R.string.kode_baca), { if (siap) onMasuk() },
            Modifier.focusRequester(fokus),
        )
        FokusSetelahTerbuka(fokus)
    }
}

/** Yang gagal dan apa yang bisa dilakukan, atau kabar bahwa sinyalnya lambat setelah 10 detik (butir 61). */
@Composable
internal fun Kabar(gangguan: Int?, proses: Proses?) {
    val w = Kloply.warna
    var lambat by remember(proses) { mutableStateOf(false) }
    LaunchedEffect(proses) {
        if (proses != null) {
            delay(10_000)
            lambat = true
        }
    }
    val teks = gangguan ?: R.string.masuk_lambat.takeIf { lambat } ?: return
    Text(
        stringResource(teks), Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }, style = HurufKloply.kecil,
        color = if (gangguan != null) w.sedangTeks else w.teks2, textAlign = TextAlign.Center,
    )
}
