package app.kloply.tema

import android.graphics.BlurMaskFilter
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativePaint
import androidx.compose.ui.unit.dp

/** Satu cahaya lembut di latar. Posisi dan jari-jari dalam pecahan lebar dan tinggi layar. */
private class Cahaya(val x: Float, val y: Float, val rx: Float, val ry: Float, val warna: Color)

private val cahayaTerang = listOf(
    Cahaya(1.03f, 0.71f, 0.34f, 0.12f, Color(0xD0F5A46C)),
    Cahaya(1.03f, 0.63f, 0.34f, 0.12f, Color(0xB0FBC478)),
    Cahaya(-0.05f, 0.50f, 0.30f, 0.11f, Color(0xC4F5A874)),
    Cahaya(1.00f, 0.05f, 0.60f, 0.17f, Color(0xD0FCDDB4)),
)
private val cahayaGelap = listOf(
    Cahaya(1.03f, 0.71f, 0.34f, 0.12f, Color(0x73C4581C)),
    Cahaya(1.03f, 0.63f, 0.34f, 0.12f, Color(0x50B0621E)),
    Cahaya(-0.05f, 0.50f, 0.30f, 0.11f, Color(0x63B8501C)),
    Cahaya(1.00f, 0.05f, 0.60f, 0.17f, Color(0x3D6E3C1C)),
)

/** Kaca hanya terlihat bila ada warna di baliknya (aturan pemilik butir 48), jadi latar punya cahaya lembut di tepi. */
@Composable
fun Modifier.latarCahaya(): Modifier {
    val w = Kloply.warna
    val sumber = if (w.gelap) cahayaGelap else cahayaTerang
    return background(w.latar).drawBehind {
        sumber.forEach { c ->
            val jari = c.rx * size.width
            val pusat = Offset(c.x * size.width, c.y * size.height)
            scale(1f, c.ry * size.height / jari, pusat) {
                drawCircle(
                    Brush.radialGradient(
                        0f to c.warna, 0.4f to c.warna.copy(alpha = c.warna.alpha * 0.5f), 1f to c.warna.copy(alpha = 0f),
                        center = pusat, radius = jari,
                    ),
                    jari, pusat,
                )
            }
        }
    }
}

/**
 * Permukaan kaca: isi tembus pandang, garis sorot tipis, bayangan lembut.
 * Tanpa blur langsung: latar di baliknya sudah lembut, jadi hasilnya sama dan ringan di HP lama.
 */
@Composable
fun Modifier.kaca(bentuk: Shape): Modifier {
    val w = Kloply.warna
    val sorot = Brush.linearGradient(
        if (w.gelap) {
            listOf(Color(0x42FFFFFF), Color(0x12FFFFFF), Color(0x08FFFFFF), Color(0x24FFFFFF))
        } else {
            listOf(Color.White, Color(0x73FFFFFF), Color(0x40FFFFFF), Color(0xE6FFFFFF))
        },
    )
    return bayanganLuar(bentuk, if (w.gelap) Color(0x80000000) else Color(0x245E3E22))
        .background(w.kaca, bentuk)
        .border(1.dp, sorot, bentuk)
}

/** Bayangan digambar di luar bentuk saja, supaya tidak menggelapkan kaca dari dalam. */
private fun Modifier.bayanganLuar(bentuk: Shape, warna: Color) =
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) this else drawWithCache {
        val garis = Path().apply { addOutline(bentuk.createOutline(size, layoutDirection, this@drawWithCache)) }
        val kuas = Paint().apply {
            color = warna
            nativePaint.maskFilter = BlurMaskFilter(14.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
        }
        onDrawBehind {
            clipPath(garis, ClipOp.Difference) {
                translate(top = 8.dp.toPx()) { drawIntoCanvas { it.drawPath(garis, kuas) } }
            }
        }
    }
