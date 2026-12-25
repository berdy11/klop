package app.kloply.layar

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.kloply.Cadangan
import app.kloply.Gangguan
import app.kloply.R
import app.kloply.emailLengkap
import app.kloply.tema.Bunyi
import app.kloply.tema.FokusSetelahTerbuka
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianTeks
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.TombolUtama
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Langkah ganti email. Tetap ada setelah lembarnya tertutup, supaya kode yang sudah dikirim masih bisa dimasukkan. */
class IsianGantiEmail(email: String = "", tujuan: String = "", kodeLama: Boolean = false, bolehUlang: Long = 0) {
    var email by mutableStateOf(email)

    /** Alamat baru yang sudah dikirimi kode. Kosong bila belum. */
    var tujuan by mutableStateOf(tujuan)

    /** Kode dari email baru sudah cocok; tinggal kode dari email lama. */
    var kodeLama by mutableStateOf(kodeLama)
    var bolehUlang by mutableLongStateOf(bolehUlang)

    companion object {
        val Penyimpan = listSaver<IsianGantiEmail?, Any>(
            save = { i -> if (i == null) emptyList() else listOf(i.email, i.tujuan, i.kodeLama, i.bolehUlang) },
            restore = { l -> if (l.isEmpty()) null else IsianGantiEmail(l[0] as String, l[1] as String, l[2] as Boolean, l[3] as Long) },
        )
    }
}

/**
 * Kodenya dikirim ke email baru dan email lama, supaya akunnya tidak bisa dipindahkan orang yang hanya memegang HP ini
 * (pengaman "Secure email change" di Supabase). Bila pengaman itu dimatikan, langkah kedua tidak pernah muncul.
 */
@Composable
internal fun LembarGantiEmail(cadangan: Cadangan, i: IsianGantiEmail, onTutup: () -> Unit, onJadi: (String) -> Unit) {
    val akun = cadangan.akun
    val lingkup = rememberCoroutineScope()
    val umpan = Kloply.umpan
    val fokus = remember { FocusRequester() }
    // Diingat sejak dibuka, supaya kalimatnya tidak berganti saat lembarnya turun.
    val lama = remember { akun.email.orEmpty() }
    var kode by remember { mutableStateOf("") }
    var proses by remember { mutableStateOf<Proses?>(null) }
    var gangguan by remember { mutableStateOf<Int?>(null) }
    var diminta by remember { mutableStateOf(false) }

    fun kerjakan(p: Proses, kerja: suspend () -> Gangguan?) {
        if (proses != null) return
        proses = p
        gangguan = null
        lingkup.launch {
            gangguan = kerja()?.teks
            proses = null
            if (gangguan != null) umpan(Bunyi.SALAH)
        }
    }

    fun kirim(p: Proses, ke: String) = kerjakan(p) {
        akun.mintaGantiEmail(ke).also { g ->
            if (g == null) {
                i.tujuan = ke
                // Kode lama di kedua alamat tidak berlaku lagi, jadi mulai lagi dari email baru.
                i.kodeLama = false
                i.bolehUlang = cadangan.jam().toEpochMilli() + JEDA_KODE
                kode = ""
                umpan(Bunyi.KIRIM)
            }
        }
    }

    if (i.tujuan.isNotEmpty()) {
        LembarKode(
            if (i.kodeLama) lama else i.tujuan, kode, { kode = it; gangguan = null }, i.bolehUlang, { cadangan.jam().toEpochMilli() }, proses, gangguan,
            cocok = false, onTutup = onTutup, onUlang = { kirim(Proses.ULANG, i.tujuan) },
            judul = if (i.kodeLama) R.string.ganti_email_kode_lama else R.string.ganti_email_kode_baru, tombol = R.string.ganti_email_lanjut,
            onMasuk = {
                kerjakan(Proses.PERIKSA) {
                    // Kode hanya sekali pakai, jadi hasilnya tetap disimpan walau lembarnya ditutup.
                    val g = withContext(NonCancellable) { akun.periksaGantiEmail(if (i.kodeLama) lama else i.tujuan, kode) }
                    when {
                        g != null -> g
                        akun.email.equals(i.tujuan, ignoreCase = true) -> { onJadi(akun.email.orEmpty()); null }
                        i.kodeLama -> Gangguan.SERVER
                        else -> { i.kodeLama = true; kode = ""; umpan(Bunyi.SIMPAN); null }
                    }
                }
            },
        )
        return
    }

    val ke = i.email.trim()
    val kurang = when {
        ke.isEmpty() -> R.string.ganti_email_kurang
        !emailLengkap(ke) -> R.string.masuk_kurang_lengkap
        ke.equals(lama, ignoreCase = true) -> R.string.ganti_email_sama
        else -> null
    }
    Lembar(
        stringResource(R.string.ganti_email_judul), stringResource(R.string.ganti_email_kini, lama), onTutup,
        kaki = {
            Kabar(gangguan, proses)
            if (gangguan == null) Kurangnya(kurang?.let { stringResource(it) }, diminta)
            TombolUtama(stringResource(proses?.teks ?: R.string.ganti_email_kirim), Modifier.fillMaxWidth(), siap = kurang == null, proses = proses != null) {
                if (kurang != null) {
                    diminta = true
                    fokus.requestFocus()
                } else {
                    kirim(Proses.KIRIM, ke)
                }
            }
        },
    ) {
        IsianTeks(
            stringResource(R.string.ganti_email_baru), stringResource(R.string.masuk_email_contoh), i.email, { i.email = it; gangguan = null },
            KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
            Modifier.padding(top = 20.dp).focusRequester(fokus), jenisIsi = ContentType.EmailAddress,
        )
        Text(stringResource(R.string.ganti_email_ket), Modifier.padding(top = 12.dp), style = HurufKloply.kecil, color = Kloply.warna.teks2)
        FokusSetelahTerbuka(fokus)
    }
}
