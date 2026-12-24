package app.kloply.layar

import android.content.ActivityNotFoundException
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kloply.CatatanTim
import app.kloply.Foto
import app.kloply.R
import app.kloply.mesin.waktu
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianCatatan
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.SudutKartu
import app.kloply.tema.SudutPilihan
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.kaca
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Isian catatan tim. [lama] null berarti catatan baru. */
class IsianTim(val lama: String?, isi: String = "", foto: String? = null) {
    var isi by mutableStateOf(isi)
    var foto by mutableStateOf(foto)
    val siap get() = isi.isNotBlank() || foto != null

    companion object {
        fun dari(c: CatatanTim) = IsianTim(c.id, c.isi, c.foto)

        val Penyimpan = listSaver<IsianTim?, String?>(
            save = { i -> if (i == null) emptyList() else listOf(i.lama, i.isi, i.foto) },
            restore = { l -> if (l.isEmpty()) null else IsianTim(l[0], l[1].orEmpty(), l[2]) },
        )
    }
}

/** Null selama dibaca, atau bila fotonya ada di HP lain. */
@Composable
private fun gambar(nama: String?, sisi: Int): ImageBitmap? {
    val konteks = LocalContext.current
    return produceState<ImageBitmap?>(null, nama, sisi) {
        value = nama?.let { n ->
            withContext(Dispatchers.IO) {
                Foto(konteks).berkas(n)?.path?.let { p ->
                    val batas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(p, batas)
                    BitmapFactory.decodeFile(p, BitmapFactory.Options().apply { inSampleSize = maxOf(1, maxOf(batas.outWidth, batas.outHeight) / sisi) })?.asImageBitmap()
                }
            }
        }
    }.value
}

/** Pesan untuk tim tentang bahan ini, yang terbaru di atas. Ditulis per bahan, bukan per orang. */
@Composable
fun BagianTim(catatan: List<CatatanTim>, zona: ZoneId, onTambah: () -> Unit, onBuka: (CatatanTim) -> Unit) {
    val w = Kloply.warna
    JudulBagian(stringResource(R.string.tim_judul))
    Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
        if (catatan.isEmpty()) {
            Text(stringResource(R.string.tim_ajak), Modifier.padding(horizontal = 20.dp, vertical = 10.dp), style = HurufKloply.kecil, color = w.teks2)
        }
        catatan.forEach { c ->
            Row(
                Modifier.fillMaxWidth().clickable(onClickLabel = stringResource(R.string.tim_ubah), role = Role.Button) { onBuka(c) }.heightIn(min = 56.dp)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    if (c.isi.isNotEmpty()) Text(c.isi, style = HurufKloply.isi, color = w.teks)
                    Text(waktu(c.saat.atZone(zona)), Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3)
                }
                if (c.foto != null) {
                    gambar(c.foto, 256)?.let { Image(it, stringResource(R.string.tim_foto), Modifier.size(56.dp).clip(SudutPilihan), contentScale = ContentScale.Crop) }
                }
            }
        }
        KananBawah { TombolTeks(stringResource(R.string.tim_tambah), onClick = onTambah) }
    }
}

@Composable
fun LembarTim(i: IsianTim, bahan: String, onGagal: (Int) -> Unit, onTutup: () -> Unit, onHapus: (() -> Unit)?, onSimpan: () -> Unit) {
    val w = Kloply.warna
    val konteks = LocalContext.current
    val lingkup = rememberCoroutineScope()
    val foto = remember(konteks) { Foto(konteks) }
    var diminta by remember(i) { mutableStateOf(false) }
    fun pakai(ambil: () -> String?) {
        lingkup.launch { withContext(Dispatchers.IO) { ambil() }.let { if (it == null) onGagal(R.string.tim_foto_gagal) else i.foto = it } }
    }
    val pilih = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { dari -> if (dari != null) pakai { foto.simpan(dari) } }
    val jepret = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { jadi -> if (jadi) pakai { foto.dariKamera() } }
    Lembar(
        stringResource(R.string.tim_judul), bahan, onTutup,
        kaki = {
            Kurangnya(if (i.siap) null else stringResource(R.string.tim_kurang), diminta)
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = i.siap) { if (i.siap) onSimpan() else diminta = true }
        },
    ) {
        IsianCatatan(stringResource(R.string.tim_isi), stringResource(R.string.tim_contoh), i.isi, { i.isi = it.take(PANJANG_CATATAN) }, Modifier.padding(top = 20.dp), baris = 3)
        JudulIsian(stringResource(R.string.tim_foto_judul))
        val g = gambar(i.foto, 1024)
        if (i.foto == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                TombolKedua(stringResource(R.string.tim_foto_pilih), Modifier.weight(1f)) {
                    pilih.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                TombolKedua(stringResource(R.string.tim_foto_ambil), Modifier.weight(1f)) {
                    try { jepret.launch(foto.untukKamera()) } catch (_: ActivityNotFoundException) { onGagal(R.string.tim_tanpa_kamera) }
                }
            }
        } else {
            if (g != null) Image(g, stringResource(R.string.tim_foto), Modifier.fillMaxWidth().heightIn(max = 320.dp).clip(SudutPilihan), contentScale = ContentScale.Fit)
            else Text(stringResource(R.string.tim_foto_lain), style = HurufKloply.kecil, color = w.teks2)
            TombolTeks(stringResource(R.string.tim_foto_lepas), Modifier.offset(x = (-12).dp)) { i.foto = null }
        }
        Text(stringResource(R.string.tim_foto_ket), Modifier.padding(top = 8.dp), style = HurufKloply.keterangan, color = w.teks3)
        if (onHapus != null) TombolTeks(stringResource(R.string.tim_hapus), Modifier.padding(top = 8.dp).offset(x = (-12).dp), onClick = onHapus)
    }
}

private const val PANJANG_CATATAN = 500
