package app.kloply.tema

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp

/** Penggeser yang mengikuti jari tanpa melompat per langkah; pembulatan nilainya diurus pemanggil. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Penggeser(nilai: Float, terbesar: Float, nama: String, bacaan: String, onUbah: (Float) -> Unit, modifier: Modifier = Modifier) {
    val w = Kloply.warna
    val sumber = remember { MutableInteractionSource() }
    val ditekan by sumber.collectIsPressedAsState()
    val ditarik by sumber.collectIsDraggedAsState()
    val besar by animateFloatAsState(if (ditekan || ditarik) 1.12f else 1f, tween(200), label = "penggeser")
    val isi = Brush.horizontalGradient(listOf(Color(0xFFF6913F), w.aksen))
    // Nilainya dipegang pemanggil, karena harga yang diketik juga menggerakkan tombol geser ini.
    val keadaan = remember(terbesar) { SliderState(nilai, 0, 0f..terbesar) }
    keadaan.value = nilai
    Slider(
        keadaan, onUbah, modifier.fillMaxWidth().semantics { contentDescription = nama; stateDescription = bacaan },
        interactionSource = sumber,
        thumb = {
            // Bidang sentuhnya setinggi 48 dp; yang terlihat tetap bulatan 28 dp.
            Box(Modifier.size(28.dp, 48.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .graphicsLayer { scaleX = besar; scaleY = besar }
                        .size(28.dp)
                        .shadow(4.dp, CircleShape, ambientColor = Color(0x525E3214), spotColor = Color(0x525E3214))
                        .background(Color.White, CircleShape)
                        .border(1.dp, Color(0x249A3D06), CircleShape),
                )
            }
        },
        track = {
            Box(
                Modifier.fillMaxWidth().height(8.dp).drawBehind {
                    // Jalurnya sampai ke tepi luar tombol geser, jadi sejajar dengan isi lembar.
                    val lebih = 14.dp.toPx()
                    val sudut = CornerRadius(size.height / 2)
                    drawRoundRect(w.garis, Offset(-lebih, 0f), Size(size.width + 2 * lebih, size.height), sudut)
                    val panjang = lebih + size.width * (nilai / terbesar).coerceIn(0f, 1f)
                    searahBaca { drawRoundRect(isi, Offset(-lebih, 0f), Size(panjang, size.height), sudut) }
                },
            )
        },
    )
}
