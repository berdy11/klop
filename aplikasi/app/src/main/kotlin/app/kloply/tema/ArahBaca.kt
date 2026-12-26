package app.kloply.tema

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

/**
 * Bahasa Arab dibaca dari kanan. Compose membalik susunannya sendiri, tetapi tidak yang digambar tangan. Kemajuan, sakelar, dan grafik
 * menurut waktu ikut dibalik; logo, foto, angka, dan jam tidak (Apple HIG, "Right to left").
 */
fun DrawScope.searahBaca(gambar: DrawScope.() -> Unit) =
    if (layoutDirection == LayoutDirection.Rtl) scale(-1f, 1f, block = gambar) else gambar()

/** Geseran ke arah "berikutnya", dalam piksel: ke kiri dalam bahasa yang dibaca dari kanan. */
@Composable
fun geserMaju(jarak: Dp): Int =
    with(LocalDensity.current) { jarak.roundToPx() } * if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
