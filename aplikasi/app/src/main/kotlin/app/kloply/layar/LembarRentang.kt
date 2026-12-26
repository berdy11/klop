package app.kloply.layar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.HARI_RAPOR
import app.kloply.R
import androidx.compose.foundation.layout.FlowRow
import app.kloply.mesin.HARI_PENDEK
import app.kloply.mesin.Rentang
import app.kloply.mesin.bulanTahun
import app.kloply.mesin.rentangHari
import app.kloply.mesin.tanggalPanjang
import app.kloply.mesin.tanggalRentang
import app.kloply.teksBanyak
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.Panah
import app.kloply.tema.TombolIkon
import app.kloply.tema.TombolUtama
import app.kloply.tema.searahBaca
import java.time.LocalDate
import java.time.YearMonth

internal val PenyimpanRentang = Saver<Rentang?, String>(
    save = { r -> r?.let { "${it.dari}/${it.sampai}" }.orEmpty() },
    restore = { s -> if (s.isEmpty()) null else s.split('/').let { Rentang(LocalDate.parse(it[0]), LocalDate.parse(it[1])) } },
)

/** Banyaknya hari penjualan di dalam rentang. */
fun List<LocalDate>.didalam(r: Rentang) = count { it in r.dari..r.sampai }

/** Mundur atau maju sepanjang rentangnya sendiri, supaya yang dibandingkan sama panjang (butir 70). Null bila datanya habis. */
fun geserRentang(r: Rentang, hari: List<LocalDate>, arah: Int): Rentang? {
    val awal = hari.firstOrNull() ?: return null
    val akhir = hari.last()
    return if (arah < 0) {
        val sampai = r.dari.minusDays(1)
        if (sampai < awal) null else Rentang(maxOf(awal, sampai.minusDays(r.lama - 1)), sampai)
    } else {
        if (r.sampai >= akhir) null else minOf(akhir, r.sampai.plusDays(r.lama)).let { Rentang(maxOf(awal, it.minusDays(r.lama - 1)), it) }
    }
}

/** Bidang rentang: panah mundur, tanggal dan lamanya, panah maju. */
@Composable
fun BilahRentang(r: Rentang, hari: List<LocalDate>, onUbah: (Rentang) -> Unit, onBuka: () -> Unit, modifier: Modifier = Modifier) {
    val w = Kloply.warna
    val nama = hari.didalam(r).let { pluralStringResource(R.plurals.rentang_nama, it, tanggalRentang(r), it) }
    val ubah = stringResource(R.string.rentang_ubah)
    Row(
        modifier.fillMaxWidth().background(w.cekung, RoundedCornerShape(16.dp)).padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PanahRentang(-1, geserRentang(r, hari, -1), onUbah)
        Row(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(w.kartu)
                .clickable(onClickLabel = ubah, role = Role.Button, onClick = onBuka)
                .semantics { contentDescription = nama }
                .heightIn(min = 48.dp)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            FlowRow(
                Modifier.weight(1f, fill = false).clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            ) {
                Text(tanggalRentang(r), style = HurufKloply.label, color = w.teks, textAlign = TextAlign.Center)
                Text(teksBanyak(R.plurals.rentang_hari, hari.didalam(r)), style = HurufKloply.kecil, color = w.teks2, textAlign = TextAlign.Center)
            }
            Panah(Modifier.size(14.dp), putar = 90f)
        }
        PanahRentang(1, geserRentang(r, hari, 1), onUbah)
    }
}

@Composable
private fun PanahRentang(arah: Int, tuju: Rentang?, onUbah: (Rentang) -> Unit) = TombolIkon(
    R.drawable.ic_kembali, stringResource(if (arah < 0) R.string.rentang_sebelumnya else R.string.rentang_berikutnya),
    Modifier.graphicsLayer { scaleX = -arah.toFloat(); alpha = if (tuju == null) 0.35f else 1f },
    aktif = tuju != null,
) { if (tuju != null) onUbah(tuju) }

/** Pilihan siap pakai yang ada datanya. Dua pilihan yang tanggalnya sama hanya tampil sekali. */
@Composable
private fun pilihanRentang(hari: List<LocalDate>, hariIni: LocalDate): List<Pair<String, Rentang>> {
    fun bulan(b: YearMonth): Rentang? = hari.filter { YearMonth.from(it) == b }.let { rentangHari(it, it.size) }
    val ini = YearMonth.from(hariIni)
    return listOf(
        stringResource(R.string.rentang_terakhir, 7) to rentangHari(hari, 7),
        stringResource(R.string.rentang_terakhir, HARI_RAPOR) to rentangHari(hari, HARI_RAPOR),
        stringResource(R.string.rentang_terakhir, 28) to rentangHari(hari, 28),
        stringResource(R.string.rentang_bulan_ini) to bulan(ini),
        stringResource(R.string.rentang_bulan_lalu) to bulan(ini.minusMonths(1)),
    ).mapNotNull { (nama, r) -> r?.let { nama to it } }.distinctBy { it.second }
}

@Composable
fun LembarRentang(kini: Rentang, hari: List<LocalDate>, hariIni: LocalDate, onTutup: () -> Unit, onPilih: (Rentang) -> Unit) {
    var kalender by rememberSaveable { mutableStateOf(false) }
    var awal by rememberSaveable { mutableStateOf(kini.dari.toString()) }
    var akhir by rememberSaveable { mutableStateOf(kini.sampai.toString()) }
    val dari = LocalDate.parse(awal)
    val sampai = akhir.takeIf { it.isNotEmpty() }?.let(LocalDate::parse)
    if (kalender) {
        Lembar(
            stringResource(R.string.rentang_kalender), stringResource(R.string.rentang_kalender_ket), onTutup,
            kaki = {
                TombolUtama(stringResource(R.string.rentang_tampilkan), Modifier.fillMaxWidth(), siap = sampai != null) {
                    if (sampai != null) onPilih(Rentang(dari, sampai))
                }
            },
        ) {
            Kalender(
                dari, sampai, hari.first()..hari.last(),
                onPilih = { t -> if (sampai != null || t < dari) { awal = t.toString(); akhir = "" } else akhir = t.toString() },
            ) {
                val n = sampai?.let { hari.didalam(Rentang(dari, it)) }
                KakiKalender(
                    if (n == null) stringResource(R.string.rentang_mulai, tanggalRentang(Rentang(dari)))
                    else pluralStringResource(R.plurals.rentang_ringkas, n, tanggalRentang(Rentang(dari, sampai)), n),
                    when {
                        n == null -> stringResource(R.string.rentang_ketuk_akhir)
                        n < HARI_RAPOR -> stringResource(R.string.rentang_pendek, HARI_RAPOR)
                        else -> null
                    },
                )
            }
        }
        return
    }
    val pilihan = pilihanRentang(hari, hariIni)
    Lembar(
        stringResource(R.string.rentang_judul),
        stringResource(R.string.rentang_data, tanggalRentang(Rentang(hari.first(), hari.last()))), onTutup, kaki = {},
    ) {
        Column(Modifier.padding(top = 12.dp).selectableGroup()) {
            pilihan.forEach { (nama, r) -> BarisRentang(nama, r, r == kini) { onPilih(r) } }
        }
        BarisTanggalSendiri(kini.takeIf { r -> pilihan.none { it.second == r } }) { kalender = true }
    }
}

/** Satu pilihan siap pakai: namanya, lalu tanggalnya. */
@Composable
internal fun BarisRentang(nama: String, r: Rentang, aktif: Boolean, onPilih: () -> Unit) {
    val w = Kloply.warna
    Row(
        Modifier.fillMaxWidth().selectable(aktif, role = Role.RadioButton, onClick = onPilih).heightIn(min = 60.dp).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(nama, style = HurufKloply.isi, color = w.teks)
            Text(tanggalRentang(r), Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3)
        }
        Bulatan(aktif)
    }
}

/** Membuka kalender. [terpilih] terisi bila rentang sekarang bukan salah satu pilihan siap pakai. */
@Composable
internal fun BarisTanggalSendiri(terpilih: Rentang?, onBuka: () -> Unit) {
    val w = Kloply.warna
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onBuka).heightIn(min = 60.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.rentang_sendiri), style = HurufKloply.isi, color = w.teks)
            if (terpilih != null) Text(tanggalRentang(terpilih), style = HurufKloply.keterangan, color = w.teks3)
        }
        Panah()
    }
}

/** Tanda pilihan tunggal di kanan baris. */
@Composable
internal fun Bulatan(aktif: Boolean) {
    val w = Kloply.warna
    Box(Modifier.size(20.dp).border(1.5.dp, if (aktif) w.aksen else w.teks3, CircleShape), contentAlignment = Alignment.Center) {
        if (aktif) Box(Modifier.size(10.dp).background(w.aksen, CircleShape))
    }
}

/** Kalender satu bulan (butir 82). Tanggal di luar [data] tidak bisa dipilih. [sampai] null: menunggu tanggal akhirnya. */
@Composable
internal fun ColumnScope.Kalender(
    dari: LocalDate,
    sampai: LocalDate?,
    data: ClosedRange<LocalDate>,
    onPilih: (LocalDate) -> Unit,
    kaki: @Composable ColumnScope.() -> Unit,
) {
    val w = Kloply.warna
    val terlama = data.start
    val terbaru = data.endInclusive
    var bulan by rememberSaveable { mutableStateOf(YearMonth.from(sampai ?: dari).toString()) }
    val b = YearMonth.parse(bulan)
    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        val bisaMundur = b > YearMonth.from(terlama)
        val bisaMaju = b < YearMonth.from(terbaru)
        TombolIkon(
            R.drawable.ic_kembali, stringResource(R.string.rentang_bulan_mundur),
            Modifier.offset(x = (-12).dp).graphicsLayer { alpha = if (bisaMundur) 1f else 0.35f }, bisaMundur,
        ) { bulan = b.minusMonths(1).toString() }
        Text(
            bulanTahun(b), Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            style = HurufKloply.angka, color = w.teks, textAlign = TextAlign.Center,
        )
        TombolIkon(
            R.drawable.ic_kembali, stringResource(R.string.rentang_bulan_maju),
            Modifier.offset(x = 12.dp).graphicsLayer { scaleX = -1f; alpha = if (bisaMaju) 1f else 0.35f }, bisaMaju,
        ) { bulan = b.plusMonths(1).toString() }
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp).clearAndSetSemantics {}) {
        HARI_PENDEK.forEach { Text(it, Modifier.weight(1f), style = HurufKloply.keterangan, color = w.teks3, textAlign = TextAlign.Center, maxLines = 1, softWrap = false) }
    }
    val kosong = b.atDay(1).dayOfWeek.value - 1
    val kotak = List(kosong) { null } + List(b.lengthOfMonth()) { b.atDay(it + 1) }
    kotak.chunked(7).forEach { minggu ->
        Row(Modifier.fillMaxWidth()) {
            minggu.forEach { t -> Box(Modifier.weight(1f)) { if (t != null) Tanggal(t, dari, sampai, t in data) { onPilih(t) } } }
            repeat(7 - minggu.size) { Box(Modifier.weight(1f)) }
        }
    }
    Column(
        Modifier.fillMaxWidth().padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally, content = kaki,
    )
}

/** Yang sedang terpilih, dan satu petunjuk bila perlu. */
@Composable
internal fun KakiKalender(terpilih: String, petunjuk: String?) {
    val w = Kloply.warna
    Text(terpilih, style = HurufKloply.angka, color = w.teks, textAlign = TextAlign.Center)
    if (petunjuk != null) Text(petunjuk, Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks2, textAlign = TextAlign.Center)
}

@Composable
private fun Tanggal(t: LocalDate, dari: LocalDate, sampai: LocalDate?, bisa: Boolean, onPilih: () -> Unit) {
    val w = Kloply.warna
    val ujung = t == dari || t == sampai
    val antara = sampai != null && t >= dari && t <= sampai
    val nama = tanggalPanjang(t)
    Box(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .drawBehind {
                // Pita penghubung dari tanggal awal ke tanggal akhir, berhenti di tengah lingkarannya.
                if (!antara || dari == sampai) return@drawBehind
                val kiri = if (t == dari) size.width / 2 else 0f
                val kanan = if (t == sampai) size.width / 2 else size.width
                val tinggi = 32.dp.toPx()
                searahBaca { drawRect(w.aksenPucat, Offset(kiri, (size.height - tinggi) / 2), Size(kanan - kiri, tinggi)) }
            }
            .clickable(enabled = bisa, role = Role.Button, onClick = onPilih)
            .semantics { contentDescription = nama; selected = antara || ujung },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(40.dp).then(if (ujung) Modifier.background(w.aksen, CircleShape) else Modifier), contentAlignment = Alignment.Center) {
            Text(
                "${t.dayOfMonth}", Modifier.clearAndSetSemantics {}, style = if (ujung) HurufKloply.angka else HurufKloply.isi,
                color = if (ujung) w.diAtasAksen else w.teks.copy(alpha = if (bisa) 1f else 0.45f), maxLines = 1, softWrap = false,
            )
        }
    }
}
