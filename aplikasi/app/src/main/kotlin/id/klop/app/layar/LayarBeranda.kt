package id.klop.app.layar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.klop.app.BarisBahan
import id.klop.app.Laporan
import id.klop.app.R
import id.klop.app.tema.HurufKlop
import id.klop.app.tema.Klop
import id.klop.mesin.Status
import id.klop.mesin.jumlah
import id.klop.mesin.persen
import id.klop.mesin.ribuan
import id.klop.mesin.rupiah
import kotlin.math.abs

/** Jarak tepi layar per bagian, bukan pada daftar, supaya kartu geser bisa sampai ke tepi layar. */
private val tepi = Modifier.padding(horizontal = 16.dp)

@Composable
fun LayarBeranda(laporan: Laporan, ruang: PaddingValues) {
    val w = Klop.warna
    LazyColumn(contentPadding = ruang) {
        item {
            Text(stringResource(R.string.beranda_contoh, laporan.usaha), tepi, style = HurufKlop.keterangan, color = w.teks2)
            Text(
                stringResource(R.string.beranda_laporan, laporan.rentang),
                tepi.semantics { heading() }, style = HurufKlop.layar, color = w.teks,
            )
        }
        item { KartuUtama(laporan, tepi.padding(top = 12.dp)) }
        if (laporan.terbesar.isNotEmpty()) {
            item { JudulBagian(stringResource(R.string.beranda_terbesar)) }
            item { KartuGeser(laporan.terbesar) }
        }
        if (laporan.lainnya.isNotEmpty()) {
            item { JudulBagian(stringResource(R.string.beranda_lainnya, laporan.lainnya.size)) }
            item {
                Kartu(tepi, jarak = 0.dp) {
                    laporan.lainnya.forEachIndexed { i, b ->
                        if (i > 0) HorizontalDivider(Modifier.padding(start = 64.dp), color = w.garis)
                        BarisLain(b)
                    }
                }
            }
        }
        item {
            Text(
                stringResource(R.string.beranda_petunjuk),
                tepi.fillMaxWidth().padding(top = 16.dp), style = HurufKlop.keterangan, color = w.teks2,
            )
        }
    }
}

@Composable
private fun KartuUtama(l: Laporan, modifier: Modifier) {
    val w = Klop.warna
    Kartu(modifier) {
        Text(stringResource(R.string.beranda_hilang), style = HurufKlop.keterangan, color = w.teks2)
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontSize = 22.sp, color = w.teks2)) { append("Rp") }
                append(ribuan(l.hilangRp))
            },
            Modifier.padding(top = 4.dp), style = HurufKlop.angkaUtama, color = w.teks,
        )
        l.mingguLalu.lastOrNull()?.let { (_, lalu) ->
            val beda = l.hilangRp - lalu
            val teks = when {
                beda < 0 -> stringResource(R.string.beranda_turun, rupiah(abs(beda)))
                beda > 0 -> stringResource(R.string.beranda_naik, rupiah(beda))
                else -> stringResource(R.string.beranda_tetap)
            }
            Text(teks, style = HurufKlop.kecil, color = w.teks2)
        }
        Tren(l, Modifier.padding(top = 12.dp))
        Row(
            Modifier.padding(top = 8.dp).height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Ubin(stringResource(R.string.beranda_jelas), l.sudahJelasRp, Modifier.weight(1f))
            Ubin(stringResource(R.string.beranda_belum), l.belumJelasRp, Modifier.weight(1f))
        }
        Text(
            stringResource(R.string.beranda_cakupan, persen(l.cakupan)),
            Modifier.padding(top = 12.dp), style = HurufKlop.keterangan, color = w.teks2,
        )
    }
}

/** Tren mingguan: hanya minggu ini yang jingga (aturan butir 42). */
@Composable
private fun Tren(l: Laporan, modifier: Modifier) {
    val w = Klop.warna
    val ini = stringResource(R.string.beranda_ini)
    val data = l.mingguLalu + (ini to l.hilangRp)
    val puncak = data.maxOf { it.second }.coerceAtLeast(1)
    val uraian = stringResource(R.string.beranda_grafik, data.joinToString { "${it.first} ${rupiah(it.second)}" })
    Row(
        modifier
            .fillMaxWidth()
            .background(w.cekung, RoundedCornerShape(16.dp))
            .padding(horizontal = 8.dp, vertical = 12.dp)
            .clearAndSetSemantics { contentDescription = uraian },
    ) {
        data.forEachIndexed { i, (label, nilai) ->
            val aktif = i == data.lastIndex
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.height(72.dp), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier
                            .width(16.dp)
                            .fillMaxHeight((nilai.toFloat() / puncak).coerceIn(0.04f, 1f))
                            .background(if (aktif) w.aksen else w.batangNetral, RoundedCornerShape(8.dp)),
                    )
                }
                Text(
                    label.replace(' ', '\n'),
                    Modifier.padding(top = 6.dp),
                    style = HurufKlop.keterangan,
                    color = if (aktif) w.teks else w.teks2,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun Ubin(label: String, rp: Long, modifier: Modifier) {
    val w = Klop.warna
    Column(
        modifier.fillMaxHeight().background(w.cekung, RoundedCornerShape(16.dp)).padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = HurufKlop.keterangan, color = w.teks2)
        Text(rupiah(rp), Modifier.padding(top = 4.dp), style = HurufKlop.angka, color = w.teks)
    }
}

@Composable
private fun KartuGeser(bahan: List<BarisBahan>) {
    val status = rememberPagerState { bahan.size }
    HorizontalPager(
        status,
        contentPadding = PaddingValues(start = 16.dp, end = if (bahan.size > 1) 48.dp else 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.Top,
        pageSpacing = 12.dp,
        beyondViewportPageCount = bahan.size,
    ) { i -> KartuBahan(bahan[i]) }
}

@Composable
private fun KartuBahan(b: BarisBahan) {
    val w = Klop.warna
    Kartu(Modifier.heightIn(min = 188.dp)) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(b.nama, Modifier.weight(1f), style = HurufKlop.kartu, color = w.teks)
            Pil(b.status)
        }
        Text(
            b.hasil.hilangRp?.let(::rupiah).orEmpty(),
            Modifier.padding(top = 4.dp), style = HurufKlop.angkaBesar, color = w.teks,
        )
        Text(
            stringResource(
                R.string.beranda_rincian,
                jumlah(b.hasil.hilang, b.satuan),
                jumlah(b.periode.seharusnya, b.satuan),
                jumlah(b.hasil.sebenarnya, b.satuan),
            ),
            Modifier.padding(top = 2.dp), style = HurufKlop.kecil, color = w.teks2,
        )
        b.petunjuk?.let { Text(it, Modifier.padding(top = 8.dp), style = HurufKlop.kecil, color = w.teks) }
    }
}

@Composable
private fun BarisLain(b: BarisBahan) {
    val w = Klop.warna
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(36.dp).background(w.cekung, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Icon(painterResource(b.ikon), contentDescription = null, Modifier.size(20.dp), tint = w.teks2)
        }
        Text(b.nama, Modifier.weight(1f), style = HurufKlop.isi, color = w.teks)
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val rp = b.hasil.hilangRp ?: 0
            Text(
                if (rp > 0) rupiah(rp) else stringResource(R.string.beranda_pas),
                style = if (rp > 0) HurufKlop.angka else HurufKlop.kecil, color = if (rp > 0) w.teks else w.teks2,
            )
            Pil(b.status)
        }
    }
}

/** Pil status hanya berisi kata, tanpa ikon (aturan pemilik butir 29). */
@Composable
private fun Pil(status: Status) {
    val w = Klop.warna
    val (teks, warna, latar) = when (status) {
        Status.AMAN -> Triple(R.string.status_aman, w.amanTeks, w.amanLatar)
        Status.SEDANG -> Triple(R.string.status_sedang, w.sedangTeks, w.sedangLatar)
        Status.BESAR -> Triple(R.string.status_besar, w.besarTeks, w.besarLatar)
    }
    Text(
        stringResource(teks),
        Modifier.background(latar, CircleShape).padding(horizontal = 8.dp, vertical = 4.dp),
        style = HurufKlop.keterangan, color = warna, maxLines = 1,
    )
}

@Composable
private fun JudulBagian(teks: String) {
    Text(
        teks,
        Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp).semantics { heading() },
        style = HurufKlop.label, color = Klop.warna.teks2,
    )
}

@Composable
private fun Kartu(modifier: Modifier = Modifier, jarak: Dp = 16.dp, isi: @Composable ColumnScope.() -> Unit) {
    val w = Klop.warna
    val bentuk = RoundedCornerShape(24.dp)
    Column(
        modifier
            .fillMaxWidth()
            .shadow(if (w.gelap) 0.dp else 3.dp, bentuk, ambientColor = w.teks2, spotColor = w.teks2)
            .background(w.kartu, bentuk)
            .padding(jarak),
        content = isi,
    )
}
