package app.kloply.layar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import app.kloply.R
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.TombolTeks
import app.kloply.tema.sisi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Tampil sampai selesai sendiri, sama dengan prototipe [D]. */
internal const val LAMA_PEMBUKA = 2_200L

/** Lebar bentuk logo di layar pembuka sistem (drawable/ic_pembuka). */
private val LEBAR_AWAL = 96.dp

// Ukuran di drawable/logo_lengkap: bentuknya 210 dari lebar 704, tulisannya baru mulai di 255.
private const val RASIO = 211f / 704f
private const val BENTUK = 210f / 704f
private const val BATAS_BENTUK = 230f / 704f

/**
 * Pembuka untuk pengguna baru, sebelum perkenalan. Meneruskan layar pembuka dari sistem: bentuk logonya mulai di tempat dan
 * ukuran yang sama, lalu mengecil ke samping dan tulisannya terbuka. Yang sudah memakai Kloply tidak menunggu di sini.
 */
@Composable
fun LayarPembuka(onSelesai: () -> Unit) {
    val w = Kloply.warna
    val selesai by rememberUpdatedState(onSelesai)
    val gerak = remember { Animatable(0f) }
    val kalimat = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        // Dihitung sejak benar-benar terlihat, bukan sejak aplikasinya mulai disiapkan.
        withFrameNanos {}
        withFrameNanos {}
        launch { gerak.animateTo(1f, tween(600, 150, CubicBezierEasing(0.2f, 0f, 0f, 1f))) }
        launch { kalimat.animateTo(1f, tween(300, 600)) }
        delay(LAMA_PEMBUKA)
        selesai()
    }
    val nama = stringResource(R.string.app_name)
    val lanjut = stringResource(R.string.pembuka_lanjut)
    BoxWithConstraints(
        Modifier.fillMaxSize().cahayaTepi().clickable(remember { MutableInteractionSource() }, null, onClickLabel = lanjut) { selesai() },
    ) {
        val lebar = (maxWidth * 0.62f).coerceIn(200.dp, 300.dp)
        val logo = painterResource(if (w.gelap) R.drawable.logo_lengkap_gelap else R.drawable.logo_lengkap)
        // Logonya tepat di tengah layar penuh, sama dengan layar pembuka sistem; kalimatnya mengisi sisa di bawahnya.
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(1f))
            Spacer(
                Modifier.size(lebar, lebar * RASIO).semantics { contentDescription = nama; role = Role.Image }.drawBehind {
                    val p = gerak.value
                    val tengahBentuk = Offset(size.width * BENTUK / 2, size.height / 2)
                    val besar = lerp(LEBAR_AWAL.toPx() / (size.width * BENTUK), 1f, p)
                    withTransform({
                        translate(left = lerp(size.width / 2 - tengahBentuk.x, 0f, p))
                        scale(besar, besar, tengahBentuk)
                    }) {
                        clipRect(right = size.width * lerp(BATAS_BENTUK, 1f, p)) { with(logo) { draw(size) } }
                    }
                },
            )
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = sisi()), contentAlignment = Alignment.TopCenter) {
                Text(
                    stringResource(R.string.pembuka_kalimat),
                    Modifier.padding(top = 24.dp).widthIn(max = 300.dp).graphicsLayer { alpha = kalimat.value },
                    style = HurufKloply.isi.copy(lineBreak = LineBreak.Heading), color = w.teks2, textAlign = TextAlign.Center,
                )
            }
        }
        TombolTeks(lanjut, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 24.dp)) { selesai() }
    }
}
