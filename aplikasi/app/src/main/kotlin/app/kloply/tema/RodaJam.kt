package app.kloply.tema

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.kloply.R
import app.kloply.mesin.pemisahJam
import kotlinx.coroutines.flow.collectIndexed
import kotlinx.coroutines.launch
import java.time.LocalTime
import kotlin.math.roundToInt

private const val LANGKAH_MENIT = 5

/** Pemilih jam sendiri (butir 82): dua roda yang digulir atau diketuk, dan yang di tengah terpilih. Menitnya per 5. */
@Composable
fun RodaJam(jam: LocalTime, onUbah: (LocalTime) -> Unit, modifier: Modifier = Modifier) {
    val w = Kloply.warna
    // Tinggi baris mengikuti ukuran huruf, supaya angkanya tidak terpotong.
    val baris = 48.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.4f)
    Box(modifier.fillMaxWidth().height(baris * 5), contentAlignment = Alignment.Center) {
        Box(Modifier.width(208.dp).height(baris).background(w.aksenPucat, SudutPilihan))
        // Jam selalu dibaca dari kiri, juga di bahasa Arab.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Roda(jam.hour, 24, stringResource(R.string.roda_jam), baris) { onUbah(jam.withHour(it)) }
                // Rodanya tetap 24 jam di semua bahasa [D] (perlu disetujui pemilik).
                Text(pemisahJam, Modifier.clearAndSetSemantics {}, style = HurufKloply.angkaBesar, color = w.teks)
                Roda((jam.minute / LANGKAH_MENIT), 60 / LANGKAH_MENIT, stringResource(R.string.roda_menit), baris, LANGKAH_MENIT) {
                    onUbah(jam.withMinute(it * LANGKAH_MENIT))
                }
            }
        }
    }
}

/** Sisa guliran ditelan roda, supaya lembarnya tidak ikut tertarik turun. */
private object TahanSisa : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) = available
    override suspend fun onPostFling(consumed: Velocity, available: Velocity) = available
}

@Composable
private fun Roda(nilai: Int, banyak: Int, nama: String, baris: Dp, kali: Int = 1, onUbah: (Int) -> Unit) {
    val w = Kloply.warna
    val umpan = Kloply.umpan
    val lingkup = rememberCoroutineScope()
    val keadaan = rememberLazyListState(nilai)
    val setengah = with(LocalDensity.current) { baris.toPx() / 2 }
    val tengah by remember(keadaan, setengah) {
        derivedStateOf { (keadaan.firstVisibleItemIndex + if (keadaan.firstVisibleItemScrollOffset > setengah) 1 else 0).coerceAtMost(banyak - 1) }
    }
    val kabari by rememberUpdatedState(onUbah)
    LaunchedEffect(keadaan) {
        // Yang pertama adalah letak awalnya, bukan gerakan jari.
        snapshotFlow { tengah }.collectIndexed { i, t ->
            if (i > 0) umpan(Bunyi.RODA)
            kabari(t)
        }
    }
    LazyColumn(
        Modifier
            .width(96.dp)
            .height(baris * 5)
            .nestedScroll(TahanSisa)
            .pudarAtasBawah()
            .clearAndSetSemantics {
                contentDescription = nama
                stateDescription = duaAngka(tengah * kali)
                progressBarRangeInfo = ProgressBarRangeInfo(tengah.toFloat(), 0f..(banyak - 1).toFloat(), banyak - 2)
                setProgress { t -> lingkup.launch { keadaan.scrollToItem(t.roundToInt().coerceIn(0, banyak - 1)) }; true }
            },
        keadaan,
        contentPadding = PaddingValues(vertical = baris * 2),
        flingBehavior = rememberSnapFlingBehavior(keadaan, SnapPosition.Start),
    ) {
        items(banyak) { i ->
            Box(
                Modifier.fillMaxWidth().height(baris).clickable(null, null) { lingkup.launch { keadaan.animateScrollToItem(i) } },
                contentAlignment = Alignment.Center,
            ) {
                val pas by remember { derivedStateOf { i == tengah } }
                Text(duaAngka(i * kali), style = if (pas) HurufKloply.namaHitung else HurufKloply.layar, color = if (pas) w.teks else w.teks2)
            }
        }
    }
}

private fun duaAngka(n: Int) = n.toString().padStart(2, '0')

private fun Modifier.pudarAtasBawah(): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithCache {
        val pudar = Brush.verticalGradient(0f to Color.Transparent, 0.4f to Color.Black, 0.6f to Color.Black, 1f to Color.Transparent)
        onDrawWithContent {
            drawContent()
            drawRect(pudar, blendMode = BlendMode.DstIn)
        }
    }
