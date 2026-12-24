package app.kloply.tema

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kloply.R

val SudutKartu = RoundedCornerShape(24.dp)
private val SudutTombol = RoundedCornerShape(16.dp)
internal val SudutPilihan = RoundedCornerShape(12.dp)

/** Satu sumber jarak tepi (butir 66 dan 80): 24 dp, 16 dp di HP sempit, kolom 600 dp di layar lebar. */
@Composable
fun sisi(): Dp {
    val lebar = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    return when {
        lebar <= 350.dp -> 16.dp
        lebar > 648.dp -> (lebar - 600.dp) / 2
        else -> 24.dp
    }
}

/** Huruf diperbesar sampai dua kolom tidak muat lagi: susunannya pindah menjadi bertumpuk (butir 66 dan 80). Batas 1,5 dan 270 dp [D]. */
@Composable
fun hurufBesar(): Boolean {
    val skala = LocalDensity.current.fontScale
    val lebar = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    return skala >= 1.5f || lebar / skala < 270.dp
}

/** Tombol mengecil sedikit saat ditekan. Kurangi animasi di pengaturan HP membuatnya diam dengan sendirinya. */
@Composable
private fun Modifier.tekan(sumber: MutableInteractionSource): Modifier {
    val ditekan by sumber.collectIsPressedAsState()
    val skala by animateFloatAsState(if (ditekan) 0.97f else 1f, tween(if (ditekan) 100 else 250), label = "tekan")
    return graphicsLayer { scaleX = skala; scaleY = skala }
}

/**
 * [siap] false: abu, tetap terbaca, dan tetap bisa ditekan supaya layarnya bisa menunjukkan yang kurang (butir 62).
 * [proses] true: hasilnya sedang ditunggu, jadi tekanan berikutnya diabaikan (butir 61).
 */
@Composable
fun TombolUtama(teks: String, modifier: Modifier = Modifier, siap: Boolean = true, proses: Boolean = false, onClick: () -> Unit) {
    val w = Kloply.warna
    val sumber = remember { MutableInteractionSource() }
    Box(
        modifier
            .tekan(sumber)
            .then(
                if (siap && !w.gelap) Modifier.shadow(6.dp, SudutTombol, ambientColor = Color.Transparent, spotColor = w.aksen)
                else Modifier,
            )
            .clip(SudutTombol)
            .background(if (siap) Brush.verticalGradient(listOf(w.aksenAtas, w.aksen)) else Brush.verticalGradient(listOf(w.cekung, w.cekung)))
            .clickable(sumber, null, role = Role.Button) { if (!proses) onClick() }
            .semantics { if (!siap) disabled() }
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        val warna = if (siap) w.diAtasAksen else w.teks2
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (proses) CircularProgressIndicator(Modifier.size(18.dp), warna, 2.dp)
            TeksTombol(teks, warna)
        }
    }
}

@Composable
fun TombolKedua(teks: String, modifier: Modifier = Modifier, aktif: Boolean = true, onClick: () -> Unit) {
    val w = Kloply.warna
    val sumber = remember { MutableInteractionSource() }
    Box(
        modifier
            .tekan(sumber)
            .graphicsLayer { alpha = if (aktif) 1f else 0.5f }
            .clip(SudutTombol)
            .background(w.kartu)
            .border(1.dp, w.garisTombol, SudutTombol)
            .clickable(sumber, null, enabled = aktif, role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) { TeksTombol(teks, w.teks) }
}

/** Untuk yang menghentikan atau menghapus. Garis merah tanpa isi, supaya tidak menonjol melebihi tombol lain. */
@Composable
fun TombolBahaya(teks: String, modifier: Modifier = Modifier, proses: Boolean = false, onClick: () -> Unit) {
    val w = Kloply.warna
    val sumber = remember { MutableInteractionSource() }
    Box(
        modifier
            .tekan(sumber)
            .clip(SudutTombol)
            .border(1.dp, w.besarTeks, SudutTombol)
            .clickable(sumber, null, role = Role.Button) { if (!proses) onClick() }
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (proses) CircularProgressIndicator(Modifier.size(18.dp), w.besarTeks, 2.dp)
            TeksTombol(teks, w.besarTeks)
        }
    }
}

/** Pilihan kecil di dalam layar, misalnya pecahan kemasan. */
@Composable
fun TombolPilihan(teks: String, modifier: Modifier = Modifier, gaya: TextStyle = HurufKloply.isi, onClick: () -> Unit) {
    val w = Kloply.warna
    val sumber = remember { MutableInteractionSource() }
    Box(
        modifier
            .tekan(sumber)
            .clip(SudutPilihan)
            .background(w.kartu)
            .border(1.dp, w.garis, SudutPilihan)
            .clickable(sumber, null, role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Text(teks, style = gaya, color = w.teks, textAlign = TextAlign.Center) }
}

/** Aksi kecil di dalam isi, misalnya "Ubah nama". Bidang sentuhnya tetap 48 dp. */
@Composable
fun TombolTeks(teks: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(SudutPilihan).clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) { Text(teks, style = HurufKloply.angka, color = Kloply.warna.teksAksen) }
}

/** Menampilkan pesan sekitar 10 detik; true bila tombolnya ditekan. */
suspend fun SnackbarHostState.tanya(teks: String, tombol: String): Boolean {
    currentSnackbarData?.dismiss()
    return showSnackbar(teks, tombol, duration = SnackbarDuration.Long) == SnackbarResult.ActionPerformed
}

@Composable
private fun TeksTombol(teks: String, warna: Color) =
    Text(teks, style = HurufKloply.angka.copy(lineBreak = LineBreak.Heading), color = warna, textAlign = TextAlign.Center)

@Composable
fun TombolIkon(
    @DrawableRes ikon: Int,
    nama: String,
    modifier: Modifier = Modifier,
    aktif: Boolean = true,
    onClick: () -> Unit,
) {
    val sumber = remember { MutableInteractionSource() }
    Box(
        modifier
            .tekan(sumber)
            .size(48.dp)
            .clip(CircleShape)
            .clickable(sumber, null, enabled = aktif, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(ikon), nama, Modifier.size(24.dp), tint = Kloply.warna.teks) }
}

@Composable
fun Panah(modifier: Modifier = Modifier, putar: Float = 0f, warna: Color = Kloply.warna.teks3) =
    Icon(painterResource(R.drawable.ic_panah), null, modifier.size(16.dp).graphicsLayer { rotationZ = putar }, tint = warna)

@Composable
fun JudulBagian(teks: String, modifier: Modifier = Modifier) {
    Text(
        teks,
        modifier.padding(top = 40.dp, bottom = 14.dp).semantics { heading() },
        style = HurufKloply.kartu, color = Kloply.warna.teks,
    )
}

/** Satu butir urutan waktu dengan garis tegak (butir 78): terbaru di atas dengan titik jingga. */
@Composable
fun ButirWaktu(
    judul: String,
    keterangan: String,
    kanan: String,
    pertama: Boolean,
    terakhir: Boolean,
    namaBuka: String,
    /** Null bila butirnya hanya untuk dibaca. */
    onBuka: (() -> Unit)?,
) {
    val w = Kloply.warna
    val besar = hurufBesar()
    Row(
        Modifier
            .fillMaxWidth()
            .then(
                if (onBuka != null) Modifier.clickable(onClickLabel = namaBuka, role = Role.Button, onClick = onBuka)
                else Modifier.semantics(mergeDescendants = true) {},
            )
            .garisWaktu(pertama, terakhir)
            .padding(start = 48.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(judul, style = HurufKloply.kecil, color = w.teks)
            Text(keterangan, style = HurufKloply.keterangan, color = w.teks3)
            // Huruf besar: turun ke bawah, supaya tidak menghimpit judulnya.
            if (besar && kanan.isNotEmpty()) Text(kanan, style = HurufKloply.keterangan, color = w.teks2)
        }
        if (!besar && kanan.isNotEmpty()) Text(kanan, style = HurufKloply.keterangan, color = w.teks3)
        if (onBuka != null) Panah()
    }
}

/** Tempat tombol keputusan di bawah layar: 40 dp dari tepi (butir 84), dan naik mengikuti papan ketik. */
@Composable
fun KakiLayar(modifier: Modifier = Modifier, isi: @Composable ColumnScope.() -> Unit) {
    val navigasi = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val papanKetik = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    Column(
        modifier
            .fillMaxWidth()
            .padding(
                start = sisi(), end = sisi(), top = 8.dp,
                bottom = if (papanKetik > navigasi) papanKetik + 12.dp else maxOf(40.dp, navigasi + 16.dp),
            ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = isi,
    )
}

/** Isi yang tergulir memudar di atas tombol bawah. Isinya yang ditipiskan, jadi cahaya latar tidak tertutup. */
fun Modifier.pudarBawah(): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
        drawContent()
        val t = 24.dp.toPx()
        drawRect(
            Brush.verticalGradient(listOf(Color.Black, Color.Transparent), size.height - t, size.height),
            Offset(0f, size.height - t), Size(size.width, t), blendMode = BlendMode.DstIn,
        )
    }

/** Pesan singkat dengan satu tombol, misalnya "Urungkan". Diletakkan di atas tombol, tidak pernah menutupinya. */
@Composable
fun PesanBawah(keadaan: SnackbarHostState, modifier: Modifier = Modifier) {
    val w = Kloply.warna
    SnackbarHost(keadaan, modifier.widthIn(max = 600.dp)) { data ->
        Row(
            Modifier
                .fillMaxWidth()
                .background(w.teks, SudutTombol)
                .padding(start = 16.dp, end = 4.dp)
                .heightIn(min = 52.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(data.visuals.message, Modifier.weight(1f).padding(vertical = 12.dp), style = HurufKloply.kecil, color = w.latar)
            data.visuals.actionLabel?.let {
                Text(
                    it,
                    Modifier
                        .clip(SudutPilihan)
                        .clickable(role = Role.Button) { data.performAction() }
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    style = HurufKloply.kecil.copy(fontWeight = FontWeight.Medium),
                    color = if (w.gelap) Color(0xFF9A3D06) else Color(0xFFFF8A3D),
                )
            }
        }
    }
}

/** Lembar bawah: judul jelas, bisa ditarik, ditutup gestur kembali, dan mengikuti papan ketik. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Lembar(
    judul: String,
    keterangan: String?,
    onTutup: () -> Unit,
    /** Tombol keputusan yang tetap terlihat; hanya isinya yang tergulir. */
    kaki: (@Composable ColumnScope.() -> Unit)? = null,
    isi: @Composable ColumnScope.() -> Unit,
) {
    val w = Kloply.warna
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetMaxWidth = 640.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (w.gelap) w.kartu else w.latar,
        contentColor = w.teks,
    ) {
        // Jarak tepinya di dalam bagian yang tergulir, supaya bayangan kartu tidak terpotong.
        val tepi = Modifier.padding(horizontal = 24.dp)
        Column(Modifier.imePadding().padding(bottom = 28.dp)) {
            if (kaki == null) {
                Column(tepi) {
                    KepalaLembar(judul, keterangan, onTutup)
                    isi()
                }
            } else {
                // Huruf besar: kepalanya ikut tergulir, supaya isinya tetap kebagian tempat.
                val besar = hurufBesar()
                if (!besar) Column(tepi) { KepalaLembar(judul, keterangan, onTutup) }
                Column(Modifier.weight(1f, fill = false).pudarBawah().verticalScroll(rememberScrollState()).then(tepi).padding(bottom = 24.dp)) {
                    if (besar) KepalaLembar(judul, keterangan, onTutup)
                    isi()
                }
                Column(tepi, verticalArrangement = Arrangement.spacedBy(8.dp), content = kaki)
            }
        }
    }
}

@Composable
private fun KepalaLembar(judul: String, keterangan: String?, onTutup: () -> Unit) {
    val w = Kloply.warna
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(judul, Modifier.weight(1f).semantics { heading() }, style = HurufKloply.layar, color = w.teks)
        TombolIkon(R.drawable.ic_tutup, stringResource(R.string.umum_tutup), Modifier.offset(x = 12.dp), onClick = onTutup)
    }
    if (keterangan != null) {
        Text(keterangan, Modifier.padding(end = 40.dp), style = HurufKloply.kecil, color = w.teks2)
    }
}

/** Bilah atas sub halaman (butir 64): menempel, judul sejajar tengah dengan tombolnya. */
@Composable
fun BilahSub(@DrawableRes ikon: Int, namaTombol: String, onTombol: () -> Unit, isi: @Composable RowScope.() -> Unit) {
    val s = sisi()
    Row(
        // Bidang sentuh 48 dp digeser supaya gambarnya, bukan bidangnya, sejajar dengan tepi isi.
        Modifier.fillMaxWidth().padding(start = s - 12.dp, end = s, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TombolIkon(ikon, namaTombol, onClick = onTombol)
        isi()
    }
}

@Composable
fun Modifier.garisWaktu(pertama: Boolean, terakhir: Boolean): Modifier {
    val w = Kloply.warna
    return drawBehind {
        val x = 28.dp.toPx()
        val y = 22.dp.toPx()
        if (!(pertama && terakhir)) {
            drawLine(w.garisTombol, Offset(x, if (pertama) y else 0f), Offset(x, if (terakhir) y else size.height), 1.dp.toPx())
        }
        if (pertama) drawCircle(w.aksenPucat, 9.dp.toPx(), Offset(x, y))
        drawCircle(if (pertama) w.aksen else w.teks3, 5.dp.toPx(), Offset(x, y))
    }
}
