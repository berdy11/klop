package app.kloply.layar

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kloply.R
import app.kloply.mesin.BagianHari
import app.kloply.mesin.bagianHari
import app.kloply.mesin.rupiah
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.hurufBesar
import app.kloply.tema.latarMadu
import app.kloply.tema.sisi
import java.time.LocalTime
import kotlin.math.abs

/** Tinggi penuh dan pergeseran kepala, dibaca saat menata letak supaya menggulir tidak menyusun ulang layar. */
@Stable
class KeadaanKepala(val daftar: LazyListState) {
    var tinggiPenuh by mutableIntStateOf(0)
    var tinggiIsi by mutableIntStateOf(0)

    val geser: Int
        get() = if (daftar.firstVisibleItemIndex > 0) tinggiIsi else daftar.firstVisibleItemScrollOffset.coerceAtMost(tinggiIsi)

    /** 0 terbuka penuh, 1 tinggal baris atas. */
    val susut: Float get() = if (tinggiIsi > 0) geser / tinggiIsi.toFloat() else 0f
}

@StringRes
fun sapaan(jam: LocalTime): Int = when (bagianHari(jam)) {
    BagianHari.PAGI -> R.string.sapa_pagi
    BagianHari.SIANG -> R.string.sapa_siang
    BagianHari.SORE -> R.string.sapa_sore
    BagianHari.MALAM -> R.string.sapa_malam
}

private fun inisial(nama: String) =
    nama.trim().split(Regex("\\s+")).take(2).joinToString("") { it.take(1) }.uppercase()

/** Yang ditulis besar di kepala. [angka] false berarti kalimat pendek, jadi hurufnya lebih kecil. */
data class IsiKepala(
    /** Null bila nama usahanya belum diketahui. */
    val usaha: String?,
    val label: String,
    val utama: String,
    val angka: Boolean = true,
    val keterangan: String? = null,
    /** Selisih rupiah dengan laporan sebelumnya. */
    val beda: Long? = null,
    val contoh: Boolean = false,
)

/**
 * Kepala Beranda (butir 76 dan 85): satu bidang jingga penuh. Saat digulir, baris atas tetap di tempatnya
 * dan sapaannya berganti menjadi angka; isi di bawahnya larut dan tidak pernah menimpa.
 */
@Composable
fun KepalaBeranda(
    isi: IsiKepala,
    jam: LocalTime,
    keadaan: KeadaanKepala,
    tepiAtas: Dp,
    onProfil: () -> Unit,
    onLonceng: () -> Unit,
    onHitung: () -> Unit,
    onCatat: () -> Unit,
    modifier: Modifier = Modifier,
    /** Ada yang menunggu di pemberitahuan. */
    adaKabar: Boolean = false,
) {
    val w = Kloply.warna
    val samping = sisi()
    Column(
        modifier
            .fillMaxWidth()
            // Daftarnya mulai dari tepi atas di belakang kepala, jadi tanpa ini TalkBack membacakan daftarnya lebih dulu.
            .semantics { isTraversalGroup = true; traversalIndex = -1f }
            .latarMadu(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)) { keadaan.tinggiPenuh }
            // Daftar tetap bisa digulir walau jarinya mulai dari kepala.
            .scrollable(keadaan.daftar, Orientation.Vertical, reverseDirection = true)
            .layout { bisaDiukur, batas ->
                val isi = bisaDiukur.measure(batas)
                keadaan.tinggiPenuh = isi.height + keadaan.geser
                layout(isi.width, isi.height) { isi.place(0, 0) }
            },
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = samping, end = samping, top = tepiAtas + 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val usaha = isi.usaha ?: stringResource(R.string.kepala_usaha)
            val namaProfil = stringResource(R.string.kepala_profil)
            Bulatan(namaProfil, onProfil) {
                // Hiasan di lingkaran yang ukurannya tetap, jadi tidak ikut membesar bersama huruf HP. Namanya tertulis di sebelahnya.
                Text(
                    inisial(usaha), Modifier.clearAndSetSemantics {}, color = w.kepalaTeks, maxLines = 1,
                    style = with(LocalDensity.current) { HurufKloply.namaKepala.copy(fontSize = 17.dp.toSp(), lineHeight = 22.dp.toSp()) },
                )
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                DuaBaris(stringResource(sapaan(jam)), usaha, Modifier.graphicsLayer {
                    alpha = (1f - keadaan.susut * 2.6f).coerceIn(0f, 1f)
                    translationY = -10.dp.toPx() * keadaan.susut
                })
                // Angkanya sudah dibacakan di bawah, jadi salinan ringkas ini tidak dibacakan lagi.
                DuaBaris(
                    if (isi.angka) stringResource(R.string.kepala_ringkas) else isi.label, isi.utama,
                    Modifier.clearAndSetSemantics {}.graphicsLayer {
                        alpha = ((keadaan.susut - 0.55f) * 3f).coerceIn(0f, 1f)
                        translationY = 10.dp.toPx() * (1f - keadaan.susut)
                    },
                )
            }
            Bulatan(stringResource(if (adaKabar) R.string.kepala_lonceng_ada else R.string.kepala_lonceng), onLonceng) {
                Icon(painterResource(R.drawable.ic_lonceng), null, Modifier.size(24.dp), tint = w.kepalaTeks)
                if (adaKabar) Box(Modifier.offset(9.dp, (-9).dp).size(8.dp).background(w.kepalaTeks, CircleShape))
            }
        }
        Column(
            Modifier
                .clipToBounds()
                .layout { bisaDiukur, batas ->
                    val isi = bisaDiukur.measure(batas)
                    keadaan.tinggiIsi = isi.height
                    val geser = keadaan.geser
                    layout(isi.width, isi.height - geser) {
                        isi.placeWithLayer(0, -geser) { alpha = (1f - keadaan.susut * 1.25f).coerceIn(0f, 1f) }
                    }
                }
                .fillMaxWidth()
                .padding(start = samping, end = samping, top = 12.dp, bottom = 24.dp),
        ) {
            Text(isi.label, style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.kepalaTeks2)
            Text(
                isi.utama, Modifier.padding(top = 2.dp),
                style = if (isi.angka) HurufKloply.angkaKepala else HurufKloply.namaHitung, color = w.kepalaTeks,
            )
            isi.keterangan?.let { Text(it, Modifier.padding(top = 4.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.kepalaTeks2) }
            isi.beda?.let { Banding(it, isi.contoh) }
            Row(Modifier.padding(top = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Aksi(R.drawable.ic_daftar_centang, stringResource(R.string.kepala_hitung), Modifier.weight(1f), onHitung)
                Aksi(R.drawable.ic_nota, stringResource(R.string.kepala_catat), Modifier.weight(1f), onCatat)
            }
        }
    }
}

@Composable
private fun Banding(beda: Long, contoh: Boolean) {
    val w = Kloply.warna
    Row(
        Modifier.padding(top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (beda != 0L) {
            Icon(painterResource(if (beda < 0) R.drawable.ic_turun else R.drawable.ic_naik), null, Modifier.size(16.dp), tint = w.kepalaTeks2)
        }
        Text(
            when {
                beda < 0 -> stringResource(if (contoh) R.string.beranda_turun else R.string.lapor_turun, rupiah(abs(beda)))
                beda > 0 -> stringResource(if (contoh) R.string.beranda_naik else R.string.lapor_naik, rupiah(beda))
                else -> stringResource(if (contoh) R.string.beranda_tetap else R.string.lapor_tetap)
            },
            style = HurufKloply.kecil, color = w.kepalaTeks2,
        )
    }
}

@Composable
private fun DuaBaris(atas: String, bawah: String, modifier: Modifier) {
    val w = Kloply.warna
    val besar = hurufBesar()
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        // Huruf besar di layar sempit: yang penting saja, supaya nama usaha tidak terpotong.
        if (!besar) Text(atas, style = HurufKloply.kecil, color = w.kepalaTeks2, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            bawah, style = HurufKloply.namaKepala, color = w.kepalaTeks, textAlign = TextAlign.Center,
            maxLines = if (besar) 2 else 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Terlihat 44 dp, bidang sentuhnya 48 dp. */
@Composable
private fun Bulatan(nama: String, onClick: () -> Unit, isi: @Composable () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = nama }
            .padding(2.dp)
            .background(Kloply.warna.kepalaKaca, CircleShape),
        contentAlignment = Alignment.Center,
    ) { isi() }
}

@Composable
private fun Aksi(@DrawableRes ikon: Int, teks: String, modifier: Modifier, onClick: () -> Unit) {
    val w = Kloply.warna
    val bentuk = RoundedCornerShape(16.dp)
    Row(
        modifier
            .clip(bentuk)
            .background(w.kepalaKaca)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        Icon(painterResource(ikon), null, Modifier.size(20.dp), tint = w.kepalaTeks)
        Text(teks, style = HurufKloply.angka, color = w.kepalaTeks, textAlign = TextAlign.Center)
    }
}
