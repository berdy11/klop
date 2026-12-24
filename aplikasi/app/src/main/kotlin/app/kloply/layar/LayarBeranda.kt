package app.kloply.layar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import app.kloply.BarisBahan
import app.kloply.Laporan
import app.kloply.R
import app.kloply.mesin.AturanStatus
import app.kloply.mesin.Status
import app.kloply.mesin.jumlah
import app.kloply.mesin.persen
import app.kloply.mesin.rupiah
import app.kloply.mesin.tanggal
import app.kloply.tema.GambarKosong
import app.kloply.tema.HurufKloply
import app.kloply.tema.Ilustrasi
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarBila
import app.kloply.tema.Panah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolTeks
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.sisi
import java.time.LocalTime

@Composable
fun LayarBeranda(
    /** Data pengguna, atau contoh bila [persiapan] null dan laporannya belum ada. */
    laporan: Laporan,
    /** Terisi selama laporan pertama belum ada. */
    persiapan: Persiapan?,
    /** Kosong bila namanya belum diisi. */
    namaUsaha: String,
    ruangAtas: Dp,
    ruangBawah: Dp,
    onProfil: () -> Unit,
    onHitung: () -> Unit,
    onCatat: () -> Unit,
    onJual: () -> Unit,
    onMenu: () -> Unit,
    /** Membuka rincian bahan dengan nama ini. */
    onBahan: (String) -> Unit,
    onLanjutkan: () -> Unit,
    /** Membuka atau menutup laporan contoh. */
    onContoh: (Boolean) -> Unit,
    jam: LocalTime = LocalTime.now(),
) {
    val w = Kloply.warna
    val tepi = Modifier.padding(horizontal = sisi())
    val daftar = rememberLazyListState()
    val kepala = remember(daftar) { KeadaanKepala(daftar) }
    // Laporan yang baru dibuka mulai dari atas. Daftarnya tidak dibuat ulang: tinggi kepala dan daftar diukur dalam urutan
    // yang tidak tentu, jadi daftar baru kadang menganggap kepalanya setinggi nol dan langsung menciutkannya.
    val lapor = persiapan == null
    val terakhir = remember { booleanArrayOf(lapor) }
    SideEffect {
        if (terakhir[0] != lapor) {
            terakhir[0] = lapor
            daftar.requestScrollToItem(0)
        }
    }
    var lonceng by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        // Diukur lebih dulu supaya daftar tahu tinggi kepalanya, tetapi digambar di atas daftar.
        KepalaBeranda(
            isiKepala(laporan, persiapan, namaUsaha.ifBlank { null }), jam, kepala, ruangAtas,
            onProfil = onProfil, onLonceng = { lonceng = true }, onHitung = onHitung, onCatat = onCatat,
            modifier = Modifier.zIndex(1f),
        )
        LazyColumn(Modifier.fillMaxSize(), daftar, contentPadding = PaddingValues(bottom = ruangBawah)) {
            item {
                Spacer(
                    Modifier.fillMaxWidth().layout { bisaDiukur, batas ->
                        val isi = bisaDiukur.measure(batas)
                        layout(isi.width, kepala.tinggiPenuh) { isi.place(0, 0) }
                    },
                )
            }
            if (persiapan != null) {
                if (persiapan.langkah != null) item { KartuLanjutkan(persiapan.langkah, tepi, onLanjutkan) }
                item { Column { DaftarPersiapan(persiapan, tepi, onJual, onMenu, onHitung) { onContoh(true) } } }
            } else {
                isiLaporan(laporan, tepi, onJual, onMenu, onBahan) { onContoh(false) }
            }
        }
    }
    LembarBila(lonceng) {
        Lembar(stringResource(R.string.kepala_lonceng), null, { lonceng = false }) {
            GambarKosong(Ilustrasi.PAS, Modifier.align(Alignment.CenterHorizontally).padding(top = 24.dp))
            Text(
                stringResource(R.string.lonceng_kosong), Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
                style = HurufKloply.kecil, color = w.teks2, textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun isiKepala(l: Laporan, persiapan: Persiapan?, usaha: String?): IsiKepala = when {
    persiapan?.adaStokAwal == false -> kepalaBaru(persiapan, usaha)
    persiapan != null -> IsiKepala(
        usaha, stringResource(R.string.siap_label), stringResource(R.string.siap_utama), angka = false,
        keterangan = stringResource(R.string.siap_ket),
    )
    l.sendiri == null -> IsiKepala(
        l.usaha, stringResource(R.string.beranda_hilang), rupiah(l.hilangRp),
        beda = l.mingguLalu.lastOrNull()?.let { l.hilangRp - it.second }, contoh = true,
    )
    l.bahan.isEmpty() -> IsiKepala(
        usaha, l.rentang, stringResource(R.string.lapor_belum_utama), angka = false, keterangan = stringResource(R.string.lapor_belum_ket),
    )
    else -> IsiKepala(
        usaha, stringResource(R.string.lapor_hilang, l.rentang), rupiah(l.hilangRp), beda = l.sendiri.sebelumnya?.let { l.hilangRp - it },
    )
}

/** Sebelum stok awal dihitung: satu hal berikutnya, bukan angka contoh (butir 56). */
@Composable
private fun kepalaBaru(p: Persiapan, usaha: String?): IsiKepala {
    val (utama, keterangan) = when {
        p.terisi > 0 -> stringResource(R.string.baru_terputus) to stringResource(R.string.isi_sudah, p.terisi, p.bahan)
        p.bahan == 0 -> stringResource(R.string.hitung_tanpa_bahan_judul) to stringResource(R.string.hitung_tanpa_bahan_ket)
        else -> (p.berikut ?: stringResource(R.string.baru_hitung)) to
            stringResource(R.string.hitung_perkiraan, p.bahan, menit(p.bahan)) + "\n" + stringResource(R.string.hitung_pertama_ket)
    }
    return IsiKepala(usaha, stringResource(R.string.hitung_pertama), utama, angka = false, keterangan = keterangan)
}

private fun LazyListScope.isiLaporan(
    laporan: Laporan,
    tepi: Modifier,
    onJual: () -> Unit,
    onMenu: () -> Unit,
    onBahan: (String) -> Unit,
    onTutupContoh: () -> Unit,
) {
    val sendiri = laporan.sendiri
    val adaHasil = laporan.bahan.isNotEmpty()
    item { JudulLaporan(laporan, tepi.padding(top = 24.dp), onTutupContoh) }
    if (sendiri != null) item { CatatanLaporan(sendiri, adaHasil, tepi.padding(top = 16.dp), onJual, onMenu) }
    if (adaHasil) item { Ringkasan(laporan, tepi.padding(top = 16.dp)) }
    if (laporan.terbesar.isNotEmpty()) {
        item { JudulBagian(stringResource(R.string.beranda_terbesar), tepi) }
        item { KartuGeser(laporan.terbesar, onBahan) }
    }
    if (laporan.lainnya.isNotEmpty()) {
        item { JudulBagian(stringResource(if (laporan.terbesar.isEmpty()) R.string.lapor_semua else R.string.beranda_lainnya), tepi) }
        item {
            Column(tepi.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                laporan.lainnya.forEach { b -> BarisLain(b) { onBahan(b.nama) } }
            }
        }
    }
    if (sendiri != null && sendiri.belumBisa.isNotEmpty()) {
        item { JudulBagian(stringResource(R.string.lapor_belum_bisa), tepi) }
        item { DaftarBelumBisa(sendiri.belumBisa, tepi, onBahan) }
    }
    if (adaHasil) {
        item {
            val catatan = listOfNotNull(
                stringResource(R.string.beranda_petunjuk),
                laporan.cakupan?.let { stringResource(if (sendiri == null) R.string.beranda_cakupan else R.string.lapor_cakupan, persen(it, 0)) },
                if (sendiri != null && sendiri.ke <= AturanStatus().periodeKalibrasi) stringResource(R.string.lapor_kalibrasi) else null,
            )
            Column(tepi.padding(top = 32.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                catatan.forEach { Text(it, style = HurufKloply.keterangan, color = Kloply.warna.teks3) }
            }
        }
    }
}

/** Rentangnya hanya teks sampai ada lebih dari satu laporan yang bisa dipilih (butir 81 dan 86). */
@Composable
private fun JudulLaporan(l: Laporan, modifier: Modifier, onTutupContoh: () -> Unit) {
    val w = Kloply.warna
    Column(modifier.fillMaxWidth()) {
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.beranda_laporan), Modifier.semantics { heading() }, style = HurufKloply.layar, color = w.teks)
            Text(l.rentang, style = HurufKloply.kecil, color = w.teks2)
        }
        if (l.sendiri == null) {
            Text(stringResource(R.string.lapor_contoh), style = HurufKloply.keterangan, color = w.teks3)
            TombolTeks(stringResource(R.string.baru_tutup_contoh), Modifier.offset(x = (-12).dp), onTutupContoh)
        }
    }
}

/** Langsung di atas latar, tanpa kartu. Angka utamanya ada di kepala dan tidak ditulis dua kali (butir 76). */
@Composable
private fun Ringkasan(l: Laporan, modifier: Modifier) {
    Column(modifier) {
        // Dua titik belum menjadi tren; grafiknya menyusul setelah tiga laporan.
        val tren = l.mingguLalu.size >= 2
        if (tren) Tren(l, Modifier)
        FlowRow(
            Modifier.padding(top = if (tren) 24.dp else 0.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            maxItemsInEachRow = if (hurufBesar()) 1 else 2,
        ) {
            AngkaPendukung(stringResource(R.string.beranda_belum), l.belumJelasRp, Modifier.weight(1f))
            AngkaPendukung(stringResource(R.string.beranda_jelas), l.sudahJelasRp, Modifier.weight(1f))
        }
    }
}

/** Tren mingguan: satu garis halus, bayangan lembut, dan titik di minggu ini (aturan butir 42 dan 47). */
@Composable
private fun Tren(l: Laporan, modifier: Modifier) {
    val w = Kloply.warna
    val ini = l.sendiri?.let { tanggal(it.rentang.sampai) } ?: stringResource(R.string.beranda_ini)
    val data = l.mingguLalu + (ini to l.hilangRp)
    val uraian = stringResource(if (l.sendiri == null) R.string.beranda_grafik else R.string.lapor_grafik, data.joinToString { "${it.first} ${rupiah(it.second)}" })
    // Tergambar dari kiri satu kali; setelah itu diam, juga saat kembali dari tab lain (butir 17).
    var sudah by rememberSaveable { mutableStateOf(false) }
    val terbuka = remember { Animatable(if (sudah) 1f else 0f) }
    LaunchedEffect(Unit) {
        terbuka.animateTo(1f, tween(500, 100, FastOutSlowInEasing))
        sudah = true
    }
    Column(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = uraian }) {
        Spacer(
            Modifier.fillMaxWidth().height(104.dp).drawWithCache {
                val titik = titikTren(data.map { it.second }, size, 6.dp.toPx())
                val garis = garisHalus(titik)
                val bidang = Path().apply {
                    addPath(garis)
                    lineTo(titik.last().x, size.height)
                    lineTo(titik.first().x, size.height)
                    close()
                }
                val bayangan = Brush.verticalGradient(listOf(w.aksen.copy(alpha = 0.2f), w.aksen.copy(alpha = 0f)))
                val tebal = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round)
                onDrawBehind {
                    val k = terbuka.value
                    clipRect(-tebal.width, -tebal.width, (size.width + 2 * tebal.width) * k, size.height + tebal.width) {
                        drawPath(bidang, bayangan)
                        drawPath(garis, w.aksen, style = tebal)
                    }
                    // Titik minggu ini muncul setelah garisnya sampai.
                    val muncul = ((k - 0.8f) / 0.2f).coerceIn(0f, 1f)
                    drawCircle(w.latar, 6.5.dp.toPx() * muncul, titik.last())
                    drawCircle(w.aksen, 4.dp.toPx() * muncul, titik.last())
                }
            },
        )
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(data.first().first, style = HurufKloply.keterangan, color = w.teks3)
            if (data.size > 1) Text(ini, style = HurufKloply.keterangan, color = w.teksAksen)
        }
    }
}

private fun titikTren(nilai: List<Long>, ukuran: Size, tepiDalam: Float): List<Offset> {
    val puncak = nilai.max().toFloat()
    val dasar = nilai.min() * 0.8f
    val rentang = (puncak - dasar).takeIf { it > 0 } ?: 1f
    val lebar = ukuran.width - 2 * tepiDalam
    return nilai.mapIndexed { i, n ->
        val x = if (nilai.size == 1) lebar else lebar * i / (nilai.size - 1)
        Offset(tepiDalam + x, tepiDalam + (puncak - n) / rentang * (ukuran.height - 2 * tepiDalam))
    }
}

/** Kubik monoton: garis melengkung halus tanpa melewati nilai data yang sebenarnya. */
private fun garisHalus(t: List<Offset>) = Path().apply {
    moveTo(t[0].x, t[0].y)
    if (t.size < 2) return@apply
    val miring = t.zipWithNext { a, b -> (b.y - a.y) / (b.x - a.x) }
    fun arah(i: Int): Float {
        val a = miring[(i - 1).coerceAtLeast(0)]
        val b = miring[i.coerceAtMost(miring.lastIndex)]
        return if (a * b <= 0) 0f else 2 * a * b / (a + b)
    }
    for (i in 0 until t.lastIndex) {
        val h = (t[i + 1].x - t[i].x) / 3
        cubicTo(t[i].x + h, t[i].y + arah(i) * h, t[i + 1].x - h, t[i + 1].y - arah(i + 1) * h, t[i + 1].x, t[i + 1].y)
    }
}

@Composable
private fun AngkaPendukung(label: String, rp: Long, modifier: Modifier) {
    val w = Kloply.warna
    Column(modifier) {
        Text(label, style = HurufKloply.keterangan, color = w.teks3)
        Text(rupiah(rp), Modifier.padding(top = 2.dp), style = HurufKloply.angka, color = w.teks2)
    }
}

@Composable
private fun KartuGeser(bahan: List<BarisBahan>, onBahan: (String) -> Unit) {
    val besarHuruf = LocalDensity.current.fontScale.coerceIn(1f, 1.3f)
    HorizontalPager(
        rememberPagerState { bahan.size },
        contentPadding = PaddingValues(horizontal = sisi()),
        pageSize = PageSize.Fixed(248.dp * besarHuruf),
        verticalAlignment = Alignment.Top,
        pageSpacing = 12.dp,
        beyondViewportPageCount = bahan.size,
    ) { i -> KartuBahan(bahan[i]) { onBahan(bahan[i].nama) } }
}

/** Empat unsur saja (aturan butir 48): nama, satu angka, bilah takar, lalu satu baris kaki. Sebabnya ada di rincian. */
@Composable
private fun KartuBahan(b: BarisBahan, onBuka: () -> Unit) {
    val w = Kloply.warna
    Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).clickable(role = Role.Button, onClick = onBuka).padding(20.dp)) {
        Text(b.nama, style = HurufKloply.kecil, color = w.teks2, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            b.hasil.hilangRp?.let(::rupiah).orEmpty(),
            Modifier.padding(top = 2.dp), style = HurufKloply.angkaBesar, color = w.teks,
        )
        BilahTakar(b.periode.seharusnya, b.hasil.hilang, Modifier.padding(top = 24.dp))
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.beranda_lebih, jumlah(b.hasil.hilang, b.satuan)),
                style = HurufKloply.keterangan, color = w.teks2,
            )
            Pil(b.status)
        }
    }
}

/** Abu: yang seharusnya terpakai. Jingga: lebihnya. Isinya sudah tertulis di bawah, jadi tidak dibacakan. */
@Composable
private fun BilahTakar(seharusnya: Double, lebih: Double, modifier: Modifier) {
    val w = Kloply.warna
    val bagian = if (seharusnya + lebih > 0) (lebih / (seharusnya + lebih)).toFloat() else 0f
    Row(modifier.fillMaxWidth().height(6.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(Modifier.weight(1f - bagian.coerceIn(0.03f, 0.97f)).fillMaxHeight().background(w.teks3.copy(alpha = 0.24f), CircleShape))
        Box(Modifier.weight(bagian.coerceIn(0.03f, 0.97f)).fillMaxHeight().background(w.aksen, CircleShape))
    }
}

/** Status hanya ditulis bila tidak aman, supaya yang perlu dilihat langsung menonjol. */
@Composable
private fun BarisLain(b: BarisBahan, onBuka: () -> Unit) {
    val w = Kloply.warna
    val rp = b.hasil.hilangRp ?: 0
    val tumpuk = hurufBesar()
    val kurang = b.hasil.belumJelas < 0
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onBuka).heightIn(min = 52.dp).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FlowRow(
            Modifier.weight(1f), itemVerticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp), maxItemsInEachRow = if (tumpuk) 1 else 2,
        ) {
            Column(Modifier.weight(1f)) {
                Text(b.nama, style = HurufKloply.isi, color = w.teks2)
                // Lebih sedikit dari resep juga selisih: biasanya ada catatan yang kurang (01_mekanisme.md §8).
                if (kurang) {
                    Text(
                        stringResource(R.string.lapor_kurang, jumlah(-b.hasil.belumJelas, b.satuan)),
                        Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3,
                    )
                }
            }
            Column(horizontalAlignment = if (tumpuk) Alignment.Start else Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (rp > 0 || !kurang) Text(
                    if (rp > 0) rupiah(rp) else stringResource(R.string.beranda_pas),
                    style = if (rp > 0) HurufKloply.angka else HurufKloply.kecil, color = if (rp > 0) w.teks else w.teks3,
                )
                if (b.status != Status.AMAN) Pil(b.status)
            }
        }
        Panah()
    }
}

/** Pil status hanya berisi kata, tanpa ikon (aturan pemilik butir 29). */
@Composable
internal fun Pil(status: Status) {
    val w = Kloply.warna
    val (teks, warna, latar) = when (status) {
        Status.AMAN -> Triple(R.string.status_aman, w.amanTeks, w.amanLatar)
        Status.SEDANG -> Triple(R.string.status_sedang, w.sedangTeks, w.sedangLatar)
        Status.BESAR -> Triple(R.string.status_besar, w.besarTeks, w.besarLatar)
    }
    Text(
        stringResource(teks),
        Modifier.background(latar, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
        style = HurufKloply.keterangan, color = warna, maxLines = 1,
    )
}
