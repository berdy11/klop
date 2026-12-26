package app.kloply.layar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.mesin.Golongan
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import kotlin.math.PI
import kotlin.math.min

/** Satu gelembung di peta. [golongan] null untuk "+3 lagi". */
data class IsiBalon(val kunci: String, val nama: String, val sebutan: String, val golongan: Golongan?, val untungTotal: Double)

/**
 * Warna gelembung kaca (butir 68): badan, tepi, kepekatan di tengah dan dekat tepi, cahaya yang menembus, dan tulisannya.
 * Tulisannya minimal 4,5:1 di titik terburuk; angkanya sama dengan prototipe.
 */
internal class WarnaBalon(val badan: Color, val tepi: Color, val tengah: Float, val pinggir: Float, val tembus: Float, val teks: Color)

internal fun warnaBalon(golongan: Golongan?, gelap: Boolean): WarnaBalon = when (golongan) {
    Golongan.ANDALAN ->
        if (gelap) WarnaBalon(Color(0xFFFF9147), Color(0xFFFF9D5B), 0.80f, 0.92f, 0.30f, Color(0xFF2A1405))
        else WarnaBalon(Color(0xFFF58433), Color(0xFFE56A15), 0.64f, 0.90f, 0.42f, Color(0xFF2A1405))
    Golongan.LARIS_TIPIS ->
        if (gelap) WarnaBalon(Color(0xFFC06A35), Color(0xFFDD8A55), 0.42f, 0.74f, 0.12f, Color(0xFFFFF1E7))
        else WarnaBalon(Color(0xFFF7B180), Color(0xFFEF9558), 0.34f, 0.78f, 0.60f, Color(0xFF5E2303))
    Golongan.UNTUNG_KURANG_LAKU ->
        if (gelap) WarnaBalon(Color(0xFFD6CEC4), Color(0xFFEFE9E1), 0.78f, 0.90f, 0.30f, Color(0xFF1F1A16))
        else WarnaBalon(Color(0xFF5F544B), Color(0xFF574C43), 0.90f, 0.86f, 0.12f, Color(0xFFFFFFFF))
    Golongan.KURANG_SEMUA ->
        if (gelap) WarnaBalon(Color(0xFF8C8275), Color(0xFFA99F92), 0.34f, 0.62f, 0.10f, Color(0xFFFFFFFF))
        else WarnaBalon(Color(0xFFC9C0B5), Color(0xFFAFA498), 0.26f, 0.70f, 0.70f, Color(0xFF3A332D))
    null ->
        if (gelap) WarnaBalon(Color(0xFF6B6259), Color(0xFF8F857A), 0.30f, 0.56f, 0.10f, Color(0xFFF1ECE5))
        else WarnaBalon(Color(0xFFE6DFD6), Color(0xFFC5BBAF), 0.20f, 0.60f, 0.70f, Color(0xFF3A332D))
}

/** Cahaya lonjong: letak dan jari-jarinya dalam pecahan garis tengah gelembung. */
private fun DrawScope.cahaya(x: Float, y: Float, rx: Float, ry: Float, vararg henti: Pair<Float, Float>) {
    val pusat = Offset(size.width * x, size.height * y)
    val jari = size.width * rx
    scale(1f, ry / rx, pusat) {
        drawCircle(
            Brush.radialGradient(*henti.map { (di, alfa) -> di to Color.White.copy(alpha = alfa) }.toTypedArray(), center = pusat, radius = jari),
            jari, pusat,
        )
    }
}

/** Kaca bulat: tembus pandang di tengah, memadat ke tepi, tanpa bayangan jatuh. Tanpa [kaca], warnanya rata (butir 68). */
internal fun Modifier.kacaBulat(c: WarnaBalon, kaca: Boolean, b: Gelembung? = null): Modifier = drawWithCache {
    val jari = size.minDimension / 2
    val badan = if (!kaca) SolidColor(c.badan.copy(alpha = c.tengah)) else Brush.radialGradient(
        0f to c.badan.copy(alpha = c.tengah), 0.56f to c.badan.copy(alpha = c.tengah),
        0.9f to c.badan.copy(alpha = c.pinggir), 1f to c.tepi.copy(alpha = c.pinggir),
        center = size.center, radius = jari,
    )
    val garis = 1.dp.toPx()
    // Warna tepinya sendiri dicampur putih, jadi garisnya halus dan tidak pernah gelap.
    val warnaGaris = Color(c.tepi.red * 0.69f + 0.31f, c.tepi.green * 0.69f + 0.31f, c.tepi.blue * 0.69f + 0.31f, 0.8f)
    val bulat = Path().apply { addOval(Rect(size.center, jari)) }
    onDrawBehind {
        val penyok = b?.penyok ?: 0f
        withTransform({
            if (penyok != 0f) {
                val sudut = (b!!.arah * 180 / PI).toFloat()
                rotate(sudut, center)
                scale(1 - penyok, 1 + penyok * 0.3f, center)
                rotate(-sudut, center)
            }
        }) {
            drawCircle(badan, jari)
            if (kaca) clipPath(bulat) {
                cahaya(0.64f, 0.84f, 0.40f, 0.26f, 0f to c.tembus, 1f to 0f)
                cahaya(0.38f, 0.17f, 0.46f, 0.26f, 0f to 0.5f, 0.62f to 0.12f, 1f to 0f)
                cahaya(0.31f, 0.14f, 0.13f, 0.08f, 0f to 0.95f, 0.45f to 0.7f, 1f to 0f)
            }
            drawCircle(warnaGaris, jari - garis / 2, style = Stroke(garis))
        }
    }
}

/**
 * Peta gelembung satu area (butir 54). Letaknya tidak punya arti. Ketukan membuka menunya; digeser mendatar,
 * gelembungnya ikut dan bisa dilempar, sedangkan geser tegak tetap menggulir layar.
 */
@Composable
fun BalonRapor(isi: List<IsiBalon>, bergerak: Boolean, onPilih: (IsiBalon) -> Unit, modifier: Modifier = Modifier) {
    val gelap = Kloply.warna.gelap
    val arena = remember { ArenaBalon() }
    val masuk = remember { Animatable(0f) }
    LaunchedEffect(Unit) { masuk.animateTo(1f, tween(400, easing = LinearOutSlowInEasing)) }
    var ditarik by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier.fillMaxWidth().height(TINGGI_ARENA.dp)) {
        val lebar = maxWidth.value
        remember(isi, lebar) {
            val ukuran = jariBalon(isi.map { it.untungTotal }, lebar, TINGGI_ARENA)
            arena.apply { pasang(isi.map { it.kunci }.zip(ukuran), lebar, TINGGI_ARENA, bergerak) }
        }
        LaunchedEffect(bergerak || ditarik) {
            if (!bergerak && !ditarik) return@LaunchedEffect
            var lalu = 0L
            while (true) {
                withInfiniteAnimationFrameNanos { kini ->
                    if (lalu != 0L) {
                        arena.langkah(min(0.032f, (kini - lalu) / 1e9f))
                        arena.terbitkan()
                    }
                    lalu = kini
                }
            }
        }
        Box(
            Modifier.matchParentSize().pointerInput(arena) {
                awaitEachGesture {
                    val jari = awaitFirstDown(requireUnconsumed = false)
                    val b = arena.di(jari.position / density) ?: return@awaitEachGesture
                    val mulai = awaitHorizontalTouchSlopOrCancellation(jari.id) { ubah, _ -> ubah.consume() } ?: return@awaitEachGesture
                    var lalu = mulai.uptimeMillis
                    ditarik = true
                    try {
                        drag(mulai.id) { ubah ->
                            arena.tarik(b, ubah.positionChange() / density, (ubah.uptimeMillis - lalu) / 1000f)
                            lalu = ubah.uptimeMillis
                            ubah.consume()
                        }
                    } finally {
                        arena.lepas(b)
                        ditarik = false
                    }
                }
            },
            // Letak gelembung dihitung dari kiri, juga di bahasa Arab.
            contentAlignment = AbsoluteAlignment.TopLeft,
        ) {
            arena.isi.zip(isi).forEachIndexed { i, (b, x) ->
                key(b.kunci) { Satu(b, b.tuju, x, warnaBalon(x.golongan, gelap), { ((masuk.value * 1.6f) - i * 0.06f).coerceIn(0f, 1f) }) { onPilih(x) } }
            }
        }
    }
}

@Composable
private fun Satu(b: Gelembung, jari: Float, isi: IsiBalon, warna: WarnaBalon, muncul: () -> Float, onKetuk: () -> Unit) {
    val kepadatan = LocalDensity.current
    val kaca = Kloply.kaca
    val ukur = rememberTextMeasurer()
    val gaya = HurufKloply.keterangan.copy(fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
    // Huruf di dalam gelembung ikut membesar sampai 1,3 kali; nama lengkapnya ada di daftar.
    val skala = min(1.3f, kepadatan.fontScale)
    val nama = remember(isi.nama, jari, skala) {
        with(kepadatan) {
            susunNama(isi.nama, jari, skala) { t, ukuran -> ukur.measure(t, gaya.copy(fontSize = ukuran.dp.toSp())).size.width.toDp().value }
        }
    }
    Box(
        Modifier
            // Kotaknya sebesar ukuran tujuan; saat membesar atau mengecil, gambarnya yang diskalakan.
            .size((jari * 2).dp)
            .graphicsLayer {
                translationX = (b.pusat.x - jari).dp.toPx()
                translationY = (b.pusat.y - jari).dp.toPx()
                val m = muncul()
                alpha = m
                val s = b.jari / jari * (0.6f + 0.4f * m)
                scaleX = s
                scaleY = s
            }
            .kacaBulat(warna, kaca, b)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onKetuk)
            .semantics { contentDescription = isi.sebutan },
        contentAlignment = Alignment.Center,
    ) {
        val ukuran = with(kepadatan) { nama.ukuran.dp.toSp() }
        Text(
            nama.baris.joinToString("\n"), Modifier.clearAndSetSemantics {},
            style = gaya.copy(fontSize = ukuran, lineHeight = ukuran * TINGGI_BARIS, lineHeightStyle = LineHeightStyle.Default), color = warna.teks,
            softWrap = false, maxLines = nama.baris.size,
        )
    }
}

private const val TINGGI_ARENA = 328f
