package app.kloply.tema

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/**
 * "Kurangi animasi" di Lainnya. Semua animasi Compose membaca skala ini, jadi yang bergerak langsung sampai di akhirnya,
 * sama seperti saat animasi dimatikan dari pengaturan HP.
 */
class SkalaGerak(private val kurangi: () -> Boolean, private val hp: () -> Float) : MotionDurationScale {
    override val scaleFactor: Float get() = if (kurangi()) 0f else hp()
}

/** 0 bila animasi dimatikan di pengaturan HP. */
fun skalaGerakHp(konteks: Context): Float =
    Settings.Global.getFloat(konteks.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)

/** False bila animasi dikurangi, dari HP maupun dari Lainnya. Untuk gerakan yang berjalan sendiri (butir 67). */
@Composable
fun bolehBergerak(): Boolean = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor != 0f

private val Standar = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val Masuk = CubicBezierEasing(0f, 0f, 0f, 1f)
private val Keluar = CubicBezierEasing(0.3f, 0f, 1f, 1f)

/** Maju atau mundur satu tingkat: isi lama memudar, isi baru masuk dengan geser pendek (02_motion_interaksi.md §2). */
fun gantiHalaman(maju: Boolean, geser: Int): ContentTransform {
    val arah = if (maju) geser else -geser
    return ContentTransform(
        fadeIn(tween(200, 40, Masuk)) + slideInHorizontally(tween(260, 0, Standar)) { arah },
        fadeOut(tween(110, 0, Keluar)) + slideOutHorizontally(tween(160, 0, Keluar)) { -arah },
        targetContentZIndex = if (maju) 1f else 0f, sizeTransform = null,
    )
}

/** Tab adalah tujuan setara, jadi isinya hanya memudar, tidak bergeser (02_motion_interaksi.md §3.1). */
fun gantiTab() = ContentTransform(
    fadeIn(tween(200, 50, Masuk)) + scaleIn(tween(240, 50, Masuk), 0.985f), fadeOut(tween(90, 0, Keluar)), sizeTransform = null,
)

/** Isi yang sedang keluar tidak menerima ketukan, supaya ketukan kedua tidak menekan layar yang sudah ditinggalkan (butir 87). */
fun Modifier.diamSaatKeluar(keluar: Boolean): Modifier = if (!keluar) this else pointerInput(Unit) {
    awaitPointerEventScope { while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() } }
}

/** Bergoyang 4 dp satu kali saat [mulai] menjadi true: ada yang belum diisi (butir 62). Diam bila animasi dikurangi. */
@Composable
fun Modifier.goyang(mulai: Boolean): Modifier {
    val geser = remember { Animatable(0f) }
    val boleh = bolehBergerak()
    LaunchedEffect(mulai) {
        if (mulai && boleh) geser.animateTo(0f, keyframes { durationMillis = 260; 4f at 50; -4f at 115; 3f at 175; -1f at 225 })
    }
    return graphicsLayer { translationX = geser.value.dp.toPx() }
}

private class Baris<T>(val kunci: Any, var data: T, var urutan: Int, tampak: Boolean) {
    val tampak = MutableTransitionState(tampak).apply { targetState = true }
}

private class AntreanBaris<T> {
    var isi = emptyList<Baris<T>>()
    private var mulai = false

    /** Yang dihapus tetap di tempatnya sampai gerakannya selesai; yang baru masuk dengan gerakan. */
    fun samakan(baru: List<T>, kunci: (T) -> Any) {
        val lama = isi.associateBy { it.kunci }
        val hasil = baru.mapIndexedTo(ArrayList()) { i, d ->
            val k = kunci(d)
            lama[k]?.apply { data = d; urutan = i; tampak.targetState = true } ?: Baris(k, d, i, tampak = !mulai)
        }
        val ada = hasil.mapTo(HashSet()) { it.kunci }
        isi.forEachIndexed { i, b ->
            if (b.kunci in ada || (b.tampak.isIdle && !b.tampak.currentState)) return@forEachIndexed
            b.tampak.targetState = false
            val sebelum = isi.subList(0, i).asReversed().firstOrNull { s -> hasil.any { it.kunci == s.kunci } }?.kunci
            hasil.add(hasil.indexOfFirst { it.kunci == sebelum } + 1, b)
        }
        isi = hasil
        mulai = true
    }
}

/**
 * Daftar yang barisnya masuk dan keluar dengan gerakan (butir 55 dan 69). Baris yang dihapus tersedot ke tombol di ujung kanannya,
 * lalu daftarnya merapat. Datanya sudah berubah lebih dulu dan tidak menunggu gerakan.
 * [baris] mendapat urutannya; urutan baris yang sedang keluar tetap yang terakhir.
 */
@Composable
fun <T> BarisBergerak(isi: List<T>, kunci: (T) -> Any, baris: @Composable (T, Int) -> Unit) {
    val antrean = remember { AntreanBaris<T>() }
    antrean.samakan(isi, kunci)
    antrean.isi.forEach { b ->
        key(b.kunci) {
            AnimatedVisibility(
                b.tampak,
                enter = expandVertically(tween(180, 0, Standar), Alignment.Top) + fadeIn(tween(200, 60, Masuk)) + scaleIn(tween(200, 60, Masuk), 0.96f),
                exit = scaleOut(tween(200, 0, Keluar), 0.3f, TransformOrigin(0.93f, 0.5f)) + fadeOut(tween(200, 0, Keluar)) +
                    shrinkVertically(tween(180, 150, Standar), Alignment.Top),
            ) { Box(Modifier.diamSaatKeluar(!b.tampak.targetState)) { baris(b.data, b.urutan) } }
        }
    }
}
