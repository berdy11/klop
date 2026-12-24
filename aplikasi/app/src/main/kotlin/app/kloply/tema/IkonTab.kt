package app.kloply.tema

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser

/**
 * Ikon menu bar pilihan pemilik (butir 71): garis tipis dengan satu bagian jingga, kotak 24.
 * Digambar di sini, bukan berkas vektor, karena dua warnanya mengikuti tema dan keadaan tab.
 */
enum class IkonTab(val garis: String, val aksen: String) {
    BERANDA(
        "M4 10.7a2 2 0 0 1 .75-1.56l6-4.8a2 2 0 0 1 2.5 0l6 4.8A2 2 0 0 1 20 10.7V17.5a2.5 2.5 0 0 1-2.5 2.5h-11A2.5 2.5 0 0 1 4 17.5Z",
        "M9 15.5h6",
    ),
    HITUNG(
        "M7.5 4h9M7 7.5h10a2.5 2.5 0 0 1 2.5 2.5v7.5A2.5 2.5 0 0 1 17 20H7a2.5 2.5 0 0 1-2.5-2.5V10A2.5 2.5 0 0 1 7 7.5Z",
        "M8 14.3c1.3-1.1 2.7-1.1 4 0s2.7 1.1 4 0",
    ),
    CATAT("M12.5 4.5H7.5A3.5 3.5 0 0 0 4 8v8.5A3.5 3.5 0 0 0 7.5 20H16a3.5 3.5 0 0 0 3.5-3.5v-5", "M19.5 4.5L11 13"),
    MENU(
        "M4.5 9.5h12v5a5 5 0 0 1-5 5h-2a5 5 0 0 1-5-5ZM16.5 11h1a2.5 2.5 0 0 1 0 5h-1.3",
        "M8.5 3.5v2.6M12.5 3.5v2.6",
    ),
    LAINNYA(
        "M4 8h7M17 8h3M4 16h3M13 16h7",
        "M12 8a2 2 0 1 0 4 0a2 2 0 1 0-4 0M8 16a2 2 0 1 0 4 0a2 2 0 1 0-4 0",
    ),
}

@Composable
fun GambarTab(ikon: IkonTab, warna: Color, aksen: Color, modifier: Modifier) {
    val (garis, bagian) = remember(ikon) { jalur(ikon.garis) to jalur(ikon.aksen) }
    Canvas(modifier) {
        scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
            drawPath(garis, warna, style = Stroke(1.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(bagian, aksen, style = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

private fun jalur(data: String): Path = PathParser().parsePathString(data).toPath()
