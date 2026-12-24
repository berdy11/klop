package app.kloply.layar

import android.content.ActivityNotFoundException
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kloply.JENIS_KARTU
import app.kloply.Laporan
import app.kloply.LaporanSendiri
import app.kloply.R
import app.kloply.VersiKartu
import app.kloply.bagikan
import app.kloply.gambarKartu
import app.kloply.isiKartu
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.Segmen
import app.kloply.tema.TombolUtama
import app.kloply.tulisKartu
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val SudutKartuWa = RoundedCornerShape(20.dp)

/**
 * Kartu WA. Gambar yang terlihat di sini adalah gambar yang dikirim, dan penerimanya dipilih di lembar Bagikan milik Android
 * (kebijakan IZN-9). Lembarnya tetap terbuka setelah itu, supaya versi satunya bisa langsung dikirim juga.
 */
@Composable
internal fun LembarKartu(usaha: String, laporan: Laporan, sendiri: LaporanSendiri, onTutup: () -> Unit) {
    val w = Kloply.warna
    val konteks = LocalContext.current
    val teks = LocalResources.current
    val huruf = LocalFontFamilyResolver.current
    val lingkup = rememberCoroutineScope()
    var versi by rememberSaveable { mutableIntStateOf(0) }
    var proses by remember { mutableStateOf(false) }
    var gagal by remember { mutableStateOf<Int?>(null) }
    val isi = remember(usaha, laporan, sendiri, teks) { VersiKartu.entries.map { isiKartu(teks, usaha, laporan, sendiri, it) } }
    // Keduanya digambar sekaligus: berganti versi langsung tampil, dan yang terkirim tidak mungkin versi yang lain.
    val gambar by produceState<List<ImageBitmap>?>(null, isi, huruf) {
        value = withContext(Dispatchers.Default) { isi.map { gambarKartu(it, huruf) } }
    }

    fun kirim(g: ImageBitmap) {
        proses = true
        gagal = null
        lingkup.launch {
            try {
                val berkas = withContext(Dispatchers.IO) { tulisKartu(konteks, g, usaha, sendiri.rentang.sampai) }
                bagikan(konteks, berkas, JENIS_KARTU, teks.getString(R.string.kartu_kirim))
            } catch (_: IOException) {
                gagal = R.string.kartu_gagal
            } catch (_: ActivityNotFoundException) {
                gagal = R.string.kartu_gagal
            } finally {
                proses = false
            }
        }
    }

    Lembar(
        stringResource(R.string.kartu_judul), stringResource(R.string.kartu_ket, laporan.rentang), onTutup,
        kaki = {
            Kurangnya(gagal?.let { stringResource(it) }, true)
            TombolUtama(
                stringResource(if (proses) R.string.kartu_proses else R.string.kartu_kirim), Modifier.fillMaxWidth(), proses = proses,
            ) { gambar?.let { kirim(it[versi]) } }
        },
    ) {
        Segmen(
            listOf(stringResource(R.string.kartu_pemilik), stringResource(R.string.kartu_tim)), versi, { versi = it }, Modifier.padding(top = 16.dp),
        )
        Text(
            stringResource(if (versi == 0) R.string.kartu_pemilik_ket else R.string.kartu_tim_ket),
            Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks2,
        )
        Crossfade(versi, Modifier.align(Alignment.CenterHorizontally).padding(top = 16.dp), tween(150), label = "kartu") { v ->
            val g = gambar?.get(v)
            val bentuk = Modifier.widthIn(max = 360.dp).fillMaxWidth().aspectRatio(g?.let { it.width.toFloat() / it.height } ?: 0.8f)
                .clip(SudutKartuWa)
            if (g == null) Box(bentuk.background(w.cekung))
            else Image(g, stringResource(R.string.kartu_isi, isi[v].dibacakan), bentuk.border(1.dp, w.garis, SudutKartuWa))
        }
    }
}
