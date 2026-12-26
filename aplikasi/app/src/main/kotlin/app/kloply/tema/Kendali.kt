package app.kloply.tema

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.kloply.R

private val SudutSegmen = RoundedCornerShape(16.dp)
private val TINGGI_SEGMEN = 48.dp

/**
 * Dua sampai tiga pilihan yang langsung berlaku (butir 50): yang terpilih jingga muda, penandanya bergeser.
 * Huruf besar: pilihannya bertumpuk, supaya tulisannya tidak terpotong.
 */
@Composable
fun Segmen(pilihan: List<String>, terpilih: Int, onPilih: (Int) -> Unit, modifier: Modifier = Modifier) {
    val w = Kloply.warna
    val penanda = Modifier.background(w.aksenPucat, SudutPilihan).border(1.dp, w.aksen.copy(alpha = 0.22f), SudutPilihan)
    val alas = modifier.fillMaxWidth().background(w.cekung, SudutSegmen).padding(4.dp)

    @Composable
    fun Satu(i: Int, isi: Modifier) = Box(
        isi.clip(SudutPilihan).selectable(i == terpilih, role = Role.RadioButton) { onPilih(i) }.heightIn(min = TINGGI_SEGMEN),
        contentAlignment = Alignment.Center,
    ) { Text(pilihan[i], style = HurufKloply.label, color = if (i == terpilih) w.teksAksen else w.teks2) }

    if (hurufBesar()) {
        Column(alas.selectableGroup()) { pilihan.indices.forEach { i -> Satu(i, Modifier.fillMaxWidth().then(if (i == terpilih) penanda else Modifier)) } }
        return
    }
    BoxWithConstraints(alas) {
        val lebar = maxWidth / pilihan.size
        val geser by animateDpAsState(lebar * terpilih, spring(dampingRatio = 0.9f, stiffness = 500f), label = "segmen")
        Box(Modifier.offset { IntOffset(geser.roundToPx(), 0) }.size(lebar, TINGGI_SEGMEN).then(penanda))
        Row(Modifier.selectableGroup()) { pilihan.indices.forEach { i -> Satu(i, Modifier.weight(1f)) } }
    }
}

/**
 * Sakelar di kanan, seluruh baris bisa diketuk, langsung berlaku (butir 50 dan 73). Keadaannya selalu tertulis.
 * [bisaDiubah] false bila yang menentukan pengaturan HP.
 */
@Composable
fun BarisSakelar(
    nama: String,
    keterangan: String,
    aktif: Boolean,
    onUbah: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    bisaDiubah: Boolean = true,
) {
    val w = Kloply.warna
    val umpan = Kloply.umpan
    val sumber = remember { MutableInteractionSource() }
    val ditekan by sumber.collectIsPressedAsState()
    val nyala by animateFloatAsState(if (aktif) 1f else 0f, spring(dampingRatio = 0.9f, stiffness = 500f), label = "sakelar")
    val lebar by animateFloatAsState(if (ditekan) 5f else 0f, label = "tekan sakelar")
    Row(
        modifier
            .fillMaxWidth()
            .toggleable(aktif, sumber, LocalIndication.current, bisaDiubah, Role.Switch) {
                // Urutannya dibedakan supaya sakelar Suara sendiri tetap terdengar saat dinyalakan maupun dimatikan.
                if (!it) umpan(Bunyi.MATI)
                onUbah(it)
                if (it) umpan(Bunyi.NYALA)
            }
            .heightIn(min = 60.dp)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(nama, style = HurufKloply.label, color = w.teks)
            val keadaan = stringResource(if (aktif) R.string.umum_aktif else R.string.umum_nonaktif)
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(if (aktif) w.teksAksen else w.teks2, fontWeight = FontWeight.Medium)) { append(keadaan) }
                    append(" · ")
                    append(keterangan)
                },
                Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3,
            )
        }
        val mati = if (w.gelap) Color(0xFF948B80) else Color(0xFF8C847A)
        Box(
            Modifier.size(52.dp, 32.dp).drawBehind {
                val t = nyala.coerceIn(0f, 1f)
                val sudut = CornerRadius(size.height / 2)
                drawRoundRect(lerp(w.cekung, w.aksen, t), cornerRadius = sudut)
                val garis = 1.5.dp.toPx()
                drawRoundRect(
                    mati.copy(alpha = 1 - t), Offset(garis / 2, garis / 2), Size(size.width - garis, size.height - garis), sudut, Stroke(garis),
                )
                // Bulatannya membesar saat nyala dan melebar ke arah tengah saat ditekan.
                val tinggi = (20 + 4 * t).dp.toPx()
                val panjang = tinggi + lebar.dp.toPx()
                val tepi = (6 - 2 * t).dp.toPx()
                val x = tepi + (size.width - panjang - 2 * tepi) * t
                searahBaca {
                    drawRoundRect(lerp(mati, Color.White, t), Offset(x, (size.height - tinggi) / 2), Size(panjang, tinggi), CornerRadius(tinggi / 2))
                }
            },
        )
    }
}
