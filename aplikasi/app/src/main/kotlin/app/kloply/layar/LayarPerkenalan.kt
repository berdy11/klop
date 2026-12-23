package app.kloply.layar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import app.kloply.R
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply

@Composable
fun LayarPerkenalan(onMulai: () -> Unit) {
    val w = Kloply.warna
    Box(Modifier.fillMaxSize().background(w.latar).drawBehind { cahayaTepi(w.gelap) }) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp)) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val gambar = ImageBitmap.imageResource(R.drawable.hero_dua_wadah)
                Image(
                    // Tepi transparan gambar 1024 px dipotong, supaya jaraknya diatur oleh layar.
                    remember(gambar) { BitmapPainter(gambar, IntOffset(138, 205), IntSize(748, 639)) },
                    contentDescription = null,
                    modifier = Modifier.widthIn(max = 240.dp).fillMaxWidth(),
                    contentScale = ContentScale.FillWidth,
                )
                Spacer(Modifier.height(40.dp))
                Text(
                    stringResource(R.string.kenal_judul),
                    style = HurufKloply.pembuka, color = w.teks, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.kenal_isi),
                    modifier = Modifier.widthIn(max = 320.dp),
                    style = HurufKloply.isi.copy(lineBreak = LineBreak.Heading), color = w.teks2, textAlign = TextAlign.Center,
                )
            }
            Button(
                onClick = onMulai,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = w.aksen, contentColor = w.diAtasAksen),
            ) { Text(stringResource(R.string.kenal_mulai), style = HurufKloply.angka) }
        }
    }
}

/** Cahaya jingga kecil di tepi, hanya untuk layar pembuka (aturan pemilik butir 35). Diam, tanpa blur. */
private fun DrawScope.cahayaTepi(gelap: Boolean) {
    fun titik(x: Float, y: Float, jari: Float, warna: Color) {
        val pusat = Offset(size.width * x, size.height * y)
        val r = size.width * jari
        drawCircle(Brush.radialGradient(listOf(warna, warna.copy(alpha = 0f)), pusat, r), r, pusat)
    }
    val kuat = if (gelap) 0.45f else 0.8f
    val koral = if (gelap) Color(0xFFC4581C) else Color(0xFFF5A46C)
    val madu = if (gelap) Color(0xFFB0621E) else Color(0xFFFBC478)
    titik(1.05f, 0.63f, 0.34f, madu.copy(alpha = kuat * 0.8f))
    titik(1.05f, 0.71f, 0.34f, koral.copy(alpha = kuat))
    titik(-0.06f, 0.42f, 0.30f, madu.copy(alpha = kuat * 0.8f))
    titik(-0.06f, 0.50f, 0.30f, koral.copy(alpha = kuat))
}
