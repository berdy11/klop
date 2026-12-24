package app.kloply.tema

import android.graphics.BlurMaskFilter
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativePaint
import androidx.compose.ui.unit.Dp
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
    return background(w.latar).drawWithCache {
        val kuas = sumber.map { c ->
            c.kuas(size, 0f to c.warna, 0.4f to c.warna.copy(alpha = c.warna.alpha * 0.5f), 1f to c.warna.copy(alpha = 0f))
        }
        onDrawBehind { sumber.forEachIndexed { i, c -> gambar(c, kuas[i], size) } }
    }
}

private fun Cahaya.kuas(bidang: Size, vararg henti: Pair<Float, Color>) =
    Brush.radialGradient(*henti, center = Offset(x * bidang.width, y * bidang.height), radius = rx * bidang.width)

private fun DrawScope.gambar(c: Cahaya, kuas: Brush, bidang: Size) {
    val jari = c.rx * bidang.width
    val pusat = Offset(c.x * bidang.width, c.y * bidang.height)
    scale(1f, c.ry * bidang.height / jari, pusat) { drawCircle(kuas, jari, pusat) }
}

/**
 * Permukaan kaca: isi tembus pandang, garis sorot tipis, bayangan lembut.
 * Tanpa blur langsung: latar di baliknya sudah lembut, jadi hasilnya sama dan ringan di HP lama.
 * "Efek kaca" dimatikan: kartu polos bergaris tipis, tanpa bayangan.
 */
@Composable
fun Modifier.kaca(bentuk: Shape): Modifier {
    val w = Kloply.warna
    if (!Kloply.kaca) return background(w.kartu, bentuk).border(1.dp, w.garis, bentuk)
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

/** Turunnya cahaya mengikuti kurva lonceng supaya tidak ada tepi yang terlihat (aturan pemilik butir 85). */
private val lonceng = floatArrayOf(1f, 0.94f, 0.78f, 0.57f, 0.36f, 0.19f, 0.08f, 0.02f, 0f)

private class Madu(val atas: Color, val bawah: Color, val cahaya: List<Cahaya>)

/** Urutan dari yang paling belakang. Nilainya sama dengan #kep di prototipe. */
private val maduTerang = Madu(
    Color(0xFFFFDDB4), Color(0xFFFFCF9F),
    listOf(
        Cahaya(0.50f, 1.04f, 0.60f, 0.45f, Color(0xD9FFD696)),
        Cahaya(1.04f, 0.88f, 0.75f, 0.60f, Color(0xB8FF9254)),
        Cahaya(0.08f, -0.04f, 0.70f, 0.60f, Color(0xF2FFF1D6)),
        Cahaya(-0.04f, 0.62f, 0.80f, 0.75f, Color(0xCCFF9E68)),
        Cahaya(1.02f, 0.08f, 0.75f, 0.70f, Color(0xD9FFB05C)),
    ),
)
private val maduGelap = Madu(
    Color(0xFF4A2712), Color(0xFF3E200F),
    listOf(
        Cahaya(0.50f, 1.04f, 0.60f, 0.45f, Color(0xB36E3E18)),
        Cahaya(1.04f, 0.88f, 0.75f, 0.60f, Color(0x99B04E1A)),
        Cahaya(0.08f, -0.04f, 0.70f, 0.60f, Color(0xCC7A4A26)),
        Cahaya(-0.04f, 0.62f, 0.80f, 0.75f, Color(0xB3963E18)),
        Cahaya(1.02f, 0.08f, 0.75f, 0.70f, Color(0xB3A4581E)),
    ),
)

/**
 * Latar kepala Beranda "Madu", pilihan pemilik, digambar di belakang isinya dari tepi atas. [penuh] adalah tinggi kepala saat
 * terbuka penuh dan [tampak] tingginya sekarang: bidang yang mengecil memakai gradasi yang sama, bukan gradasi baru (butir 76).
 */
@Composable
fun Modifier.latarMadu(sudut: Dp, penuh: () -> Int, tampak: () -> Int): Modifier {
    val m = if (Kloply.warna.gelap) maduGelap else maduTerang
    // Kepalanya mengecil di setiap bingkai guliran; kuasnya hanya dibuat ulang bila ukuran penuhnya berubah.
    val simpanan = remember(m) { KuasMadu(m) }
    val bentuk = remember { Path() }
    return drawBehind {
        val tinggi = tampak().toFloat()
        val lengkung = CornerRadius(sudut.toPx())
        simpanan.siapkan(Size(size.width, penuh().coerceAtLeast(1).toFloat()))
        bentuk.rewind()
        bentuk.addRoundRect(RoundRect(0f, 0f, size.width, tinggi, bottomLeftCornerRadius = lengkung, bottomRightCornerRadius = lengkung))
        clipPath(bentuk) {
            drawRect(simpanan.dasar, size = simpanan.bidang)
            m.cahaya.forEachIndexed { i, c -> gambar(c, simpanan.cahaya[i], simpanan.bidang) }
        }
    }
}

/** Latar yang sama untuk kartu WA, yang selalu terang. Cahayanya bisa melewati [bidang]; yang menggambar menutupnya sendiri. */
internal fun DrawScope.gambarMaduTerang(bidang: Size) {
    val kuas = KuasMadu(maduTerang).apply { siapkan(bidang) }
    drawRect(kuas.dasar, size = bidang)
    maduTerang.cahaya.forEachIndexed { i, c -> gambar(c, kuas.cahaya[i], bidang) }
}

private class KuasMadu(private val m: Madu) {
    var bidang = Size.Unspecified
        private set
    lateinit var dasar: Brush
        private set
    var cahaya = emptyList<Brush>()
        private set

    fun siapkan(baru: Size) {
        if (baru == bidang) return
        bidang = baru
        dasar = Brush.verticalGradient(listOf(m.atas, m.bawah), endY = baru.height)
        cahaya = m.cahaya.map { c ->
            c.kuas(baru, *Array(lonceng.size) { i -> i / (lonceng.size - 1f) to c.warna.copy(alpha = c.warna.alpha * lonceng[i]) })
        }
    }
}
