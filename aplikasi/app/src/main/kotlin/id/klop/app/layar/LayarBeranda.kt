package id.klop.app.layar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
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
private val tepi = Modifier.padding(horizontal = 24.dp)

/** Ruang antar kelompok (aturan pemilik butir 46). */
private val antarKelompok = 40.dp

@Composable
fun LayarBeranda(laporan: Laporan, ruang: PaddingValues) {
    val w = Klop.warna
    LazyColumn(contentPadding = ruang) {
        item {
            Column(tepi) {
                Text(
                    stringResource(R.string.beranda_laporan, laporan.rentang),
                    Modifier.semantics { heading() }, style = HurufKlop.layar, color = w.teks,
                )
                Text(stringResource(R.string.beranda_contoh, laporan.usaha), style = HurufKlop.keterangan, color = w.teks3)
            }
        }
        item { Ringkasan(laporan, tepi.padding(top = 32.dp)) }
        if (laporan.terbesar.isNotEmpty()) {
            item { JudulBagian(stringResource(R.string.beranda_terbesar)) }
            item { KartuGeser(laporan.terbesar) }
        }
        if (laporan.lainnya.isNotEmpty()) {
            item { JudulBagian(stringResource(R.string.beranda_lainnya)) }
            item {
                Column(
                    tepi.fillMaxWidth().background(w.kartu, RoundedCornerShape(24.dp)).padding(vertical = 12.dp),
                ) { laporan.lainnya.forEach { BarisLain(it) } }
            }
        }
        item {
            Column(tepi.padding(top = 32.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.beranda_petunjuk),
                    style = HurufKlop.keterangan, color = w.teks3,
                )
                Text(
                    stringResource(R.string.beranda_cakupan, persen(laporan.cakupan)),
                    style = HurufKlop.keterangan, color = w.teks3,
                )
            }
        }
    }
}

/** Langsung di atas latar, tanpa kartu: satu angka utama, tren, lalu dua angka pendukung. */
@Composable
private fun Ringkasan(l: Laporan, modifier: Modifier) {
    val w = Klop.warna
    Column(modifier) {
        Text(stringResource(R.string.beranda_hilang), style = HurufKlop.kecil, color = w.teks2)
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontSize = 18.sp, color = w.teks3)) { append("Rp\u2009") }
                append(ribuan(l.hilangRp))
            },
            Modifier.padding(top = 4.dp).clearAndSetSemantics { contentDescription = rupiah(l.hilangRp) },
            style = HurufKlop.angkaUtama, color = w.teks,
        )
        l.mingguLalu.lastOrNull()?.let { (_, lalu) ->
            val beda = l.hilangRp - lalu
            val teks = when {
                beda < 0 -> stringResource(R.string.beranda_turun, rupiah(abs(beda)))
                beda > 0 -> stringResource(R.string.beranda_naik, rupiah(beda))
                else -> stringResource(R.string.beranda_tetap)
            }
            Text(
                teks, Modifier.padding(top = 4.dp),
                style = HurufKlop.kecil, color = if (beda < 0) w.amanTeks else w.teks2,
            )
        }
        Tren(l, Modifier.padding(top = 32.dp))
        Row(Modifier.padding(top = 28.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            AngkaPendukung(stringResource(R.string.beranda_belum), l.belumJelasRp, Modifier.weight(1f))
            AngkaPendukung(stringResource(R.string.beranda_jelas), l.sudahJelasRp, Modifier.weight(1f))
        }
    }
}

/** Tren mingguan: hanya minggu ini yang jingga (aturan butir 42). Label cukup di awal dan akhir. */
@Composable
private fun Tren(l: Laporan, modifier: Modifier) {
    val w = Klop.warna
    val ini = stringResource(R.string.beranda_ini)
    val data = l.mingguLalu + (ini to l.hilangRp)
    val puncak = data.maxOf { it.second }.coerceAtLeast(1)
    val uraian = stringResource(R.string.beranda_grafik, data.joinToString { "${it.first} ${rupiah(it.second)}" })
    Column(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = uraian }) {
        Row(
            Modifier.fillMaxWidth().height(80.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            data.forEachIndexed { i, (_, nilai) ->
                Box(
                    Modifier
                        .width(28.dp)
                        .fillMaxHeight((nilai.toFloat() / puncak).coerceIn(0.06f, 1f))
                        .background(if (i == data.lastIndex) w.aksen else w.batangLembut, RoundedCornerShape(8.dp)),
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(data.first().first, style = HurufKlop.keterangan, color = w.teks3)
            if (data.size > 1) Text(ini, style = HurufKlop.keterangan, color = w.teksAksen)
        }
    }
}

@Composable
private fun AngkaPendukung(label: String, rp: Long, modifier: Modifier) {
    val w = Klop.warna
    Column(modifier) {
        Text(label, style = HurufKlop.keterangan, color = w.teks3)
        Text(rupiah(rp), Modifier.padding(top = 2.dp), style = HurufKlop.angka, color = w.teks2)
    }
}

@Composable
private fun KartuGeser(bahan: List<BarisBahan>) {
    val besarHuruf = LocalDensity.current.fontScale.coerceIn(1f, 1.3f)
    HorizontalPager(
        rememberPagerState { bahan.size },
        contentPadding = PaddingValues(horizontal = 24.dp),
        pageSize = PageSize.Fixed(208.dp * besarHuruf),
        verticalAlignment = Alignment.Top,
        pageSpacing = 12.dp,
        beyondViewportPageCount = bahan.size,
    ) { i -> KartuBahan(bahan[i]) }
}

/** Hanya nama, rupiah, jumlah, dan status. Kemungkinan sebab ada di rincian bahan. */
@Composable
private fun KartuBahan(b: BarisBahan) {
    val w = Klop.warna
    Column(Modifier.fillMaxWidth().background(w.kartu, RoundedCornerShape(24.dp)).padding(20.dp)) {
        Text(b.nama, style = HurufKlop.kecil, color = w.teks2)
        Text(
            b.hasil.hilangRp?.let(::rupiah).orEmpty(),
            Modifier.padding(top = 4.dp), style = HurufKlop.angkaBesar, color = w.teks,
        )
        Text(
            stringResource(R.string.beranda_lebih, jumlah(b.hasil.hilang, b.satuan)),
            Modifier.padding(top = 2.dp), style = HurufKlop.keterangan, color = w.teks3,
        )
        Spacer(Modifier.height(20.dp))
        Pil(b.status)
    }
}

/** Status hanya ditulis bila tidak aman, supaya yang perlu dilihat langsung menonjol. */
@Composable
private fun BarisLain(b: BarisBahan) {
    val w = Klop.warna
    val rp = b.hasil.hilangRp ?: 0
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(b.nama, Modifier.weight(1f), style = HurufKlop.isi, color = w.teks2)
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                if (rp > 0) rupiah(rp) else stringResource(R.string.beranda_pas),
                style = if (rp > 0) HurufKlop.angka else HurufKlop.kecil, color = if (rp > 0) w.teks else w.teks3,
            )
            if (b.status != Status.AMAN) Pil(b.status)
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
        Modifier.background(latar, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
        style = HurufKlop.keterangan, color = warna, maxLines = 1,
    )
}

@Composable
private fun JudulBagian(teks: String) {
    Text(
        teks,
        tepi.padding(top = antarKelompok, bottom = 16.dp).semantics { heading() },
        style = HurufKlop.kartu, color = Klop.warna.teks,
    )
}
