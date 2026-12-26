package app.kloply.tema

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import app.kloply.R
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.horizontalScroll
import app.kloply.mesin.Bahasa
import app.kloply.mesin.bahasa
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first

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
internal fun Modifier.tekan(sumber: MutableInteractionSource): Modifier {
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
    val umpan = Kloply.umpan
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
            .clickable(sumber, null, role = Role.Button) {
                if (!siap) umpan(Bunyi.SALAH)
                if (!proses) onClick()
            }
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

/** Untuk keluar dan menghapus akun: merah penuh (permintaan pemilik, 24 Des 2026). Hanya satu di setiap layar. */
@Composable
fun TombolBahaya(teks: String, modifier: Modifier = Modifier, proses: Boolean = false, onClick: () -> Unit) {
    val w = Kloply.warna
    val sumber = remember { MutableInteractionSource() }
    Box(
        modifier
            .tekan(sumber)
            .clip(SudutTombol)
            .background(w.bahaya)
            .clickable(sumber, null, role = Role.Button) { if (!proses) onClick() }
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (proses) CircularProgressIndicator(Modifier.size(18.dp), Color.White, 2.dp)
            TeksTombol(teks, Color.White)
        }
    }
}

/** Pilihan kecil di dalam layar, misalnya pecahan kemasan. */
@Composable
fun TombolPilihan(teks: String, modifier: Modifier = Modifier, gaya: TextStyle = HurufKloply.isi, tepi: Dp = 4.dp, onClick: () -> Unit) {
    val w = Kloply.warna
    val getar = LocalHapticFeedback.current
    val sumber = remember { MutableInteractionSource() }
    Box(
        modifier
            .tekan(sumber)
            .clip(SudutPilihan)
            .background(w.kartu)
            .border(1.dp, w.garis, SudutPilihan)
            .clickable(sumber, null, role = Role.Button) { getar.detik(); onClick() }
            .heightIn(min = 48.dp)
            .padding(horizontal = tepi, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Text(teks, style = gaya, color = w.teks2, textAlign = TextAlign.Center) }
}

/**
 * Pilihan yang selebar tulisannya lalu mengisi barisnya, bukan kolom sama lebar (butir 66): sisa tempat dibagi rata, dan yang
 * tidak muat turun utuh ke baris berikutnya.
 */
@Composable
fun BarisLentur(modifier: Modifier = Modifier, isi: @Composable () -> Unit) = Layout(isi, modifier) { anak, batas ->
    val jarak = 8.dp.roundToPx()
    val penuh = batas.maxWidth
    val baris = ArrayList<ArrayList<Pair<Measurable, Int>>>()
    anak.forEach { a ->
        val lebar = minOf(a.maxIntrinsicWidth(Constraints.Infinity), penuh)
        val kini = baris.lastOrNull()
        if (kini == null || kini.sumOf { it.second + jarak } + lebar > penuh) baris.add(arrayListOf(a to lebar)) else kini.add(a to lebar)
    }
    val susunan = baris.map { b ->
        val sisa = penuh - b.sumOf { it.second } - jarak * (b.size - 1)
        val lebar = b.mapIndexed { i, (_, l) -> l + sisa / b.size + if (i < sisa % b.size) 1 else 0 }
        val tinggi = b.indices.maxOf { b[it].first.minIntrinsicHeight(lebar[it]) }
        b.indices.map { b[it].first.measure(Constraints.fixed(lebar[it], tinggi)) }
    }
    layout(penuh, susunan.sumOf { it.first().height } + jarak * maxOf(susunan.size - 1, 0)) {
        var y = 0
        susunan.forEach { b ->
            var x = 0
            b.forEach { it.placeRelative(x, y); x += it.width + jarak }
            y += b.first().height + jarak
        }
    }
}

/** Aksi kecil di dalam isi, misalnya "Ubah nama". Bidang sentuhnya tetap 48 dp. */
@Composable
fun TombolTeks(teks: String, modifier: Modifier = Modifier, gaya: TextStyle = HurufKloply.angka, onClick: () -> Unit) {
    Box(
        modifier.clip(SudutPilihan).clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) { Text(teks, style = gaya, color = Kloply.warna.teksAksen) }
}

/** Menambah satu butir ke daftar di atasnya: tulisan jingga dengan tanda tambah, bukan tombol berkotak. */
@Composable
fun TombolTambah(teks: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val warna = Kloply.warna.teksAksen
    val sumber = remember { MutableInteractionSource() }
    Row(
        modifier.tekan(sumber).clip(SudutTombol).clickable(sumber, LocalIndication.current, role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        Icon(painterResource(R.drawable.ic_tambah), null, Modifier.size(20.dp), tint = warna)
        Text(teks, style = HurufKloply.angka, color = warna)
    }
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
    /** Tekan lama mengulang, untuk + dan −. */
    ulang: Boolean = false,
    onClick: () -> Unit,
) {
    val sumber = remember { MutableInteractionSource() }
    val aksi = if (ulang) tekanLama(sumber, aktif, aksi = onClick) else onClick
    Box(
        modifier
            .tekan(sumber)
            .size(48.dp)
            .clip(CircleShape)
            .clickable(sumber, null, enabled = aktif, role = Role.Button, onClick = aksi),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(ikon), nama, Modifier.size(24.dp), tint = Kloply.warna.teks) }
}

@Composable
fun Panah(modifier: Modifier = Modifier, putar: Float = 0f, warna: Color = Kloply.warna.teks3) {
    // Di bahasa Arab gambarnya sudah dicerminkan, jadi putarannya berlawanan supaya tetap menunjuk ke bawah.
    val arah = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -putar else putar
    Icon(painterResource(R.drawable.ic_panah), null, modifier.size(16.dp).graphicsLayer { rotationZ = arah }, tint = warna)
}

@Composable
fun JudulBagian(teks: String, modifier: Modifier = Modifier) = JudulBagian(AnnotatedString(teks), modifier)

/**
 * "Modal per porsi" dengan "HPP" kecil di sebelahnya: kata itu dicari pemilik kafe Indonesia dan dipakai di listing Play Store
 * (`bahasa/01_glosarium_ui.md` no. 127). Bahasa lain tidak punya singkatan yang sama.
 */
@Composable
fun denganHpp(teks: String): AnnotatedString = buildAnnotatedString {
    append(teks)
    if (bahasa == Bahasa.ID) {
        append("\u00A0 ")
        withStyle(HurufKloply.kecil.toSpanStyle().copy(color = Kloply.warna.teks2)) { append(HPP) }
    }
}

private const val HPP = "HPP"

@Composable
fun JudulBagian(teks: AnnotatedString, modifier: Modifier = Modifier) {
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
            Text(judul, style = HurufKloply.label, color = w.teks)
            Text(keterangan, Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3)
            // Huruf besar: turun ke bawah, supaya tidak menghimpit judulnya.
            if (besar && kanan.isNotEmpty()) Text(kanan, style = HurufKloply.keterangan, color = w.teks2)
        }
        if (!besar && kanan.isNotEmpty()) Text(kanan, style = HurufKloply.keterangan, color = w.teks3)
        if (onBuka != null) Panah()
    }
}

/**
 * Jarak bawah yang naik mengikuti papan ketik: [diam] dari tepi layar (paling sedikit [atasNavigasi] di atas navigasi),
 * lalu 12 dp di atas papan ketik. Harus dipakai lewat windowInsetsPadding: nilainya dibaca saat menata, bukan saat menyusun,
 * jadi bergerak bersama papan ketik tanpa menyusun ulang layar di setiap bingkai
 * (https://developer.android.com/develop/ui/compose/system/insets-ui).
 */
@Composable
fun jarakBawah(diam: Dp, atasNavigasi: Dp): WindowInsets =
    papanKetik().add(WindowInsets(bottom = 12.dp))
        .union(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom).add(WindowInsets(bottom = atasNavigasi)))
        .union(WindowInsets(bottom = diam))

/**
 * Tinggi papan ketik untuk layar yang sedang dipakai. Layar di belakang lembar tidak ikut bergeser, jadi tidak digambar ulang
 * di setiap bingkai saat papan ketiknya naik di atas lembar.
 */
@Composable
fun papanKetik(): WindowInsets {
    val ime = WindowInsets.ime
    val layar = LocalWindowInfo.current
    return remember(ime, layar) { PapanKetik(ime, layar) }
}

/**
 * Tinggi bilah sistem dan lubang kamera sebagai angka, untuk layar yang membutuhkannya saat menyusun. Di bingkai pertama
 * Compose belum menerimanya, jadi dibaca langsung dari jendela: kepala Beranda tidak melompat turun setelah tampil.
 */
@Composable
fun bilahSistem(): PaddingValues {
    val bilah = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    val tampilan = LocalView.current
    val kerapatan = LocalDensity.current
    val awal = remember(tampilan) {
        ViewCompat.getRootWindowInsets(tampilan)
            ?.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
    }
    val tiba = remember(tampilan) { booleanArrayOf(false) }
    var atas = bilah.getTop(kerapatan)
    var bawah = bilah.getBottom(kerapatan)
    if (atas > 0 || bawah > 0) {
        tiba[0] = true
    } else if (!tiba[0] && awal != null) {
        atas = awal.top
        bawah = awal.bottom
    }
    return with(kerapatan) { PaddingValues(top = atas.toDp(), bottom = bawah.toDp()) }
}

private class PapanKetik(private val ime: WindowInsets, private val layar: WindowInfo) : WindowInsets {
    override fun getLeft(density: Density, layoutDirection: LayoutDirection) = 0
    override fun getTop(density: Density) = 0
    override fun getRight(density: Density, layoutDirection: LayoutDirection) = 0
    override fun getBottom(density: Density) = if (layar.isWindowFocused) ime.getBottom(density) else 0
}

/** Tempat tombol keputusan di bawah layar: 40 dp dari tepi (butir 84), dan naik mengikuti papan ketik. */
@Composable
fun KakiLayar(modifier: Modifier = Modifier, isi: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .windowInsetsPadding(jarakBawah(40.dp, 16.dp))
            .padding(start = sisi(), end = sisi(), top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = isi,
    )
}

/**
 * Isi yang tergulir memudar di atas tombol bawah. Isinya yang ditipiskan, jadi cahaya latar tidak tertutup.
 * Lapisan sementaranya hanya setinggi bagian yang memudar, bukan seluruh layar, supaya ringan saat digulir.
 */
fun Modifier.pudarBawah(): Modifier = drawWithCache {
    val batas = (size.height - 24.dp.toPx()).coerceAtLeast(0f)
    val pudar = Brush.verticalGradient(listOf(Color.Black, Color.Transparent), batas, size.height)
    val pita = Rect(0f, batas, size.width, size.height)
    val kuas = Paint()
    onDrawWithContent {
        clipRect(bottom = batas) { this@onDrawWithContent.drawContent() }
        drawIntoCanvas { it.saveLayer(pita, kuas) }
        clipRect(top = batas) { this@onDrawWithContent.drawContent() }
        drawRect(pudar, pita.topLeft, pita.size, blendMode = BlendMode.DstIn)
        drawIntoCanvas { it.restore() }
    }
}

/** Saringan sebaris yang bisa digeser. Tepi akhirnya memudar selama masih ada pilihan di luar layar. */
@Composable
fun BarisSaring(modifier: Modifier = Modifier, isi: @Composable RowScope.() -> Unit) {
    val gulir = rememberScrollState()
    Row(
        modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
            drawContent()
            if (gulir.canScrollForward) {
                searahBaca {
                    val lebar = 40.dp.toPx()
                    drawRect(
                        Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), size.width - lebar, size.width),
                        Offset(size.width - lebar, 0f), Size(lebar, size.height), blendMode = BlendMode.DstIn,
                    )
                }
            }
        }.horizontalScroll(gulir).padding(horizontal = sisi()).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp), content = isi,
    )
}

/** Pesan singkat dengan satu tombol, misalnya "Urungkan". Diletakkan di atas tombol, tidak pernah menutupinya. */
@Composable
fun PesanBawah(keadaan: SnackbarHostState, modifier: Modifier = Modifier) {
    val w = Kloply.warna
    val umpan = Kloply.umpan
    val urungkan = stringResource(R.string.umum_urungkan)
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
                        .clickable(role = Role.Button) {
                            if (it == urungkan) umpan(Bunyi.URUNGKAN)
                            data.performAction()
                        }
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    style = HurufKloply.kecil.copy(fontWeight = FontWeight.Medium),
                    color = if (w.gelap) Color(0xFF9A3D06) else Color(0xFFFF8A3D),
                )
            }
        }
    }
}

/** Ilustrasi layar kosong (butir 57). Angkanya batas isi gambar di dalam bidang 1152 × 864 yang tepinya transparan. */
enum class Ilustrasi(@param:DrawableRes val gambar: Int, val x: Int, val y: Int, val lebar: Int, val tinggi: Int) {
    AWAL(R.drawable.kosong_awal, 352, 129, 694, 651),
    BAHAN(R.drawable.kosong_bahan, 99, 218, 953, 475),
    CATATAN(R.drawable.kosong_catatan, 343, 100, 531, 689),
    MENU(R.drawable.kosong_menu, 212, 165, 738, 615),
    PAS(R.drawable.kosong_pas, 143, 135, 866, 621),
    RAPOR(R.drawable.kosong_rapor, 99, 348, 953, 345),
}

@Composable
fun GambarKosong(i: Ilustrasi, modifier: Modifier = Modifier) {
    val sumber = LocalResources.current
    val gambar = remember(i) {
        // Separuh ukuran sudah cukup untuk 112 dp dan empat kali lebih ringan di memori.
        val isi = BitmapFactory.decodeResource(sumber, i.gambar, BitmapFactory.Options().apply { inSampleSize = 2; inScaled = false })
        BitmapPainter(isi.asImageBitmap(), IntOffset(i.x / 2, i.y / 2), IntSize(i.lebar / 2, i.tinggi / 2))
    }
    Image(gambar, null, modifier.height(112.dp).widthIn(max = 200.dp), contentScale = ContentScale.Fit)
}

/** Kapan lembarnya harus turun, dan siapa yang dikabari setelah selesai turun. */
private class Penutup(val menutup: Boolean, val selesai: () -> Unit)

private val LokalPenutup = compositionLocalOf { Penutup(false) {} }

/**
 * Menampilkan lembar selama [nilai] ada. Saat [nilai] menjadi null, isinya ditahan dengan nilai terakhir sampai lembarnya selesai
 * turun, jadi "Simpan" dan tombol tutup tidak membuatnya lenyap tiba-tiba. Datanya sudah berubah lebih dulu.
 */
@Composable
fun <T : Any> LembarUntuk(nilai: T?, isi: @Composable (T) -> Unit) {
    var tampil by remember { mutableStateOf(nilai) }
    if (nilai != null) tampil = nilai
    val kini = nilai ?: tampil ?: return
    val penutup = remember(nilai == null) { Penutup(nilai == null) { tampil = null } }
    CompositionLocalProvider(LokalPenutup provides penutup) { isi(kini) }
}

@Composable
fun LembarBila(tampil: Boolean, isi: @Composable () -> Unit) = LembarUntuk(Unit.takeIf { tampil }) { isi() }

/** True setelah lembar yang memuatnya selesai naik. Papan ketik yang dibuka lebih awal membuat lembarnya naik dua kali. */
private val LokalLembarTerbuka = staticCompositionLocalOf<() -> Boolean> { { true } }

/** Menyentuh isian di dalam lembar begitu lembarnya selesai naik. */
@Composable
fun FokusSetelahTerbuka(fokus: FocusRequester) {
    val terbuka = LokalLembarTerbuka.current
    LaunchedEffect(Unit) {
        snapshotFlow { terbuka() }.first { it }
        fokus.requestFocus()
    }
}

/**
 * True selama papan ketik terbuka di layar pendek. Keterangan di bawah judul [Lembar] dan tombol keduanya menyingkir, supaya
 * isian yang sedang diketik tetap terlihat di atas tombol utamanya (butir 72).
 */
val LokalSempit = compositionLocalOf { false }

/** Di layar 640 dp, kepala dan dua tombol menghabiskan semua tempat di atas papan ketik [D]. */
private val LayarPendek = 720.dp

private val LembarGelap = Color(0xFF26221E)

/** Lembar bawah: judul jelas, bisa ditarik, ditutup gestur kembali, dan mengikuti papan ketik. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    val keadaan = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val penutup = LokalPenutup.current
    val pendek = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() } < LayarPendek
    var turun by remember { mutableStateOf(false) }
    LaunchedEffect(penutup) {
        if (penutup.menutup) {
            turun = true
            try {
                keadaan.hide()
            } catch (_: CancellationException) {
                // Jari menahan lembar yang sedang turun: tetap ditutup, kecuali lembarnya dibuka lagi.
                currentCoroutineContext().ensureActive()
            }
            penutup.selesai()
        } else if (turun) {
            turun = false
            keadaan.show()
        }
    }
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = keadaan,
        sheetMaxWidth = 640.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (w.gelap) LembarGelap else w.kartu,
        contentColor = w.teks,
        // Gagangnya digambar sendiri: bawaannya memakan 48 dp di atas judul. Menutupnya tetap bisa lewat tombol Tutup.
        dragHandle = null,
        contentWindowInsets = { jarakBawah(28.dp, 28.dp).union(WindowInsets.statusBars.only(WindowInsetsSides.Top)) },
    ) {
        val jendela = LocalView.current
        DisposableEffect(jendela) {
            jendela.tahanFokusAwal()
            onDispose {}
        }
        // Jarak tepinya di dalam bagian yang tergulir, supaya bayangan kartu tidak terpotong.
        val tepi = Modifier.padding(horizontal = 24.dp)
        CompositionLocalProvider(LokalLembarTerbuka provides { keadaan.currentValue == SheetValue.Expanded && !keadaan.isAnimationRunning }) { Column {
            Box(
                Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp, bottom = 4.dp).size(32.dp, 4.dp)
                    .background(w.teks3.copy(alpha = 0.4f), CircleShape),
            )
            if (kaki == null) {
                Column(tepi) {
                    KepalaLembar(judul, keterangan, onTutup)
                    isi()
                }
            } else {
                // Huruf besar: kepalanya ikut tergulir, supaya isinya tetap kebagian tempat.
                val besar = hurufBesar()
                // Judulnya tidak ikut pindah ke dalam guliran: isiannya terdorong keluar layar dan tidak digulir kembali.
                val sempit = pendek && WindowInsets.isImeVisible
                if (!besar) Column(tepi) { KepalaLembar(judul, keterangan.takeUnless { sempit }, onTutup) }
                Column(Modifier.weight(1f, fill = false).pudarBawah().verticalScroll(rememberScrollState()).then(tepi).padding(bottom = 24.dp)) {
                    if (besar) KepalaLembar(judul, keterangan, onTutup)
                    isi()
                }
                CompositionLocalProvider(LokalSempit provides sempit) {
                    Column(tepi, verticalArrangement = Arrangement.spacedBy(8.dp), content = kaki)
                }
            }
        } }
    }
}

@Composable
private fun KepalaLembar(judul: String, keterangan: String?, onTutup: () -> Unit) {
    val w = Kloply.warna
    // Tombolnya sejajar dengan baris pertama judul, juga saat judulnya dua baris.
    Row(Modifier.padding(bottom = if (keterangan == null) 4.dp else 16.dp)) {
        Column(Modifier.weight(1f).padding(top = 12.dp)) {
            Text(judul, Modifier.semantics { heading() }, style = HurufKloply.judul, color = w.teks)
            if (keterangan != null) Text(keterangan, Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2)
        }
        TombolIkon(R.drawable.ic_tutup, stringResource(R.string.umum_tutup), Modifier.offset(x = 12.dp), onClick = onTutup)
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
        searahBaca {
            val x = 28.dp.toPx()
            val y = 22.dp.toPx()
            if (!(pertama && terakhir)) {
                drawLine(w.garisTombol, Offset(x, if (pertama) y else 0f), Offset(x, if (terakhir) y else size.height), 1.dp.toPx())
            }
            if (pertama) drawCircle(w.aksenPucat, 9.dp.toPx(), Offset(x, y))
            drawCircle(if (pertama) w.aksen else w.teks3, 5.dp.toPx(), Offset(x, y))
        }
    }
}
