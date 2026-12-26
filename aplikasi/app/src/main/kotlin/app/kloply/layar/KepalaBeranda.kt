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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kloply.R
import app.kloply.mesin.BagianHari
import app.kloply.mesin.Bahasa
import app.kloply.mesin.bagianHari
import app.kloply.mesin.bahasa
import app.kloply.mesin.uangRingkas
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.hurufBesar
import app.kloply.tema.sisi
import java.time.LocalTime
import java.util.Locale
import kotlin.math.abs

/** Tinggi penuh dan pergeseran kepala, dibaca saat menata letak supaya menggulir tidak menyusun ulang layar. */
@Stable
class KeadaanKepala(val daftar: LazyListState, tinggiIsi: MutableIntState) {
    var tinggiBaris by mutableIntStateOf(0)

    /** Diingat bersama posisi guliran: isinya baru diukur lagi setelah daftarnya digulir ke atas. */
    var tinggiIsi by tinggiIsi

    private val lewat get() = daftar.firstVisibleItemIndex > 0
    val tinggiPenuh get() = tinggiBaris + tinggiIsi
    val tinggi get() = tinggiPenuh - if (lewat) tinggiIsi else daftar.firstVisibleItemScrollOffset.coerceAtMost(tinggiIsi)

    /** 0 terbuka penuh, 1 tinggal baris atas. */
    val susut: Float get() = if (lewat) 1f else if (tinggiIsi > 0) 1f - (tinggi - tinggiBaris) / tinggiIsi.toFloat() else 0f
}

@StringRes
fun sapaan(jam: LocalTime): Int = when (bagianHari(jam)) {
    BagianHari.PAGI -> R.string.sapa_pagi
    BagianHari.SIANG -> R.string.sapa_siang
    BagianHari.SORE -> R.string.sapa_sore
    BagianHari.MALAM -> R.string.sapa_malam
}

private fun inisial(nama: String) =
    nama.trim().split(Regex("\\s+")).take(2).joinToString("") { it.take(1) }.uppercase(Locale.forLanguageTag(bahasa.tag))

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
 * Kepala Beranda (butir 76 dan 85): satu bidang jingga penuh. Saat digulir, baris atas ini tetap di tempatnya
 * dan sapaannya berganti menjadi angka. Bidangnya digambar di belakang daftar, dan [BadanKepala] menjadi isi pertama
 * daftar, supaya TalkBack membacakannya dari atas ke bawah.
 */
@Composable
fun BarisKepala(
    isi: IsiKepala,
    jam: LocalTime,
    keadaan: KeadaanKepala,
    tepiAtas: Dp,
    onProfil: () -> Unit,
    onLonceng: () -> Unit,
    modifier: Modifier = Modifier,
    /** Ada yang menunggu di pemberitahuan. */
    adaKabar: Boolean = false,
) {
    val w = Kloply.warna
    Row(
        modifier
            .fillMaxWidth()
            .onSizeChanged { keadaan.tinggiBaris = it.height }
            // Daftar tetap bisa digulir walau jarinya mulai dari baris ini.
            .scrollable(keadaan.daftar, Orientation.Vertical, reverseDirection = true)
            .padding(start = sisi(), end = sisi(), top = tepiAtas + 12.dp, bottom = 12.dp),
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
            if (adaKabar) Box(Modifier.offset(7.dp, (-7).dp).size(13.dp).background(w.kabarTepi, CircleShape).padding(2.dp).background(w.kabar, CircleShape))
        }
    }
}

/** Isi pertama daftar Beranda: angka besarnya dan dua tombolnya. Larut saat digulir ke bawah baris atas. */
@Composable
fun BadanKepala(isi: IsiKepala, keadaan: KeadaanKepala, onHitung: () -> Unit, onCatat: () -> Unit, cabang: CabangAktif? = null) {
    val w = Kloply.warna
    Column(
        Modifier
            .fillMaxWidth()
            .onSizeChanged { keadaan.tinggiIsi = it.height }
            .graphicsLayer { alpha = (1f - keadaan.susut * 1.25f).coerceIn(0f, 1f) }
            .padding(start = sisi(), end = sisi(), top = 12.dp, bottom = 24.dp),
    ) {
        Text(isi.label, style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.kepalaTeks2)
        Text(
            isi.utama, Modifier.padding(top = 2.dp),
            style = if (isi.angka) HurufKloply.angkaKepala else HurufKloply.namaHitung, color = w.kepalaTeks,
        )
        isi.keterangan?.let { Text(it, Modifier.padding(top = 4.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.kepalaTeks2) }
        isi.beda?.let { Banding(it, isi.contoh) }
        cabang?.let { BarisCabang(it, Modifier.padding(top = 4.dp), w.kepalaTeks, HurufKloply.kartu.copy(fontWeight = FontWeight.SemiBold)) }
        Row(Modifier.padding(top = if (cabang == null) 12.dp else 4.dp).height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Aksi(R.drawable.ic_daftar_centang, stringResource(R.string.kepala_hitung), Modifier.weight(1f).fillMaxHeight(), onHitung)
            Aksi(R.drawable.ic_nota, stringResource(R.string.kepala_catat), Modifier.weight(1f).fillMaxHeight(), onCatat)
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
                beda < 0 -> stringResource(if (contoh) R.string.beranda_turun else R.string.lapor_turun, uangRingkas(abs(beda)))
                beda > 0 -> stringResource(if (contoh) R.string.beranda_naik else R.string.lapor_naik, uangRingkas(beda))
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
        // Kata Inggrisnya lebih panjang; di huruf besar ikonnya mengalah supaya "purchase" tidak terpotong di tengah kata.
        if (bahasa == Bahasa.ID || !hurufBesar()) Icon(painterResource(ikon), null, Modifier.size(20.dp), tint = w.kepalaTeks)
        Text(teks, style = HurufKloply.angka, color = w.kepalaTeks, textAlign = TextAlign.Center)
    }
}
