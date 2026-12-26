package app.kloply.layar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kloply.BarisBahan
import app.kloply.Contoh
import app.kloply.KirimanLink
import app.kloply.Laporan
import app.kloply.LaporanSendiri
import app.kloply.R
import app.kloply.SetupAwal
import app.kloply.WaktuLaporan
import app.kloply.mesin.AturanStatus
import app.kloply.mesin.Rentang
import app.kloply.mesin.Status
import app.kloply.mesin.jumlah
import app.kloply.mesin.persen
import app.kloply.mesin.tanggal
import app.kloply.mesin.uang
import app.kloply.mesin.uangRingkas
import app.kloply.teksBanding
import app.kloply.teksBanyak
import app.kloply.tema.GambarKosong
import app.kloply.tema.HurufKloply
import app.kloply.tema.Ilustrasi
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarBila
import app.kloply.tema.LembarUntuk
import app.kloply.tema.Panah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.latarMadu
import app.kloply.tema.searahBaca
import app.kloply.tema.sisi
import app.kloply.tema.tekan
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
    /** Membuka rincian bahan dengan nama ini, di laporan terbaru (null) atau di periode yang sedang dilihat. */
    onBahan: (String, Rentang?) -> Unit,
    onLanjutkan: () -> Unit,
    /** Membuka atau menutup laporan contoh. */
    onContoh: (Boolean) -> Unit,
    jam: LocalTime = LocalTime.now(),
    /** Periode yang ada laporannya, dari yang terlama. */
    periode: List<Rentang> = emptyList(),
    laporanUntuk: (Rentang) -> Laporan? = { null },
    /** Hitungan karyawan yang menunggu disetujui. */
    kiriman: List<KirimanLink> = emptyList(),
    onSetuju: () -> Unit = {},
    /** Mencocokkan nama di laporan kasir yang tertinggal. */
    onCocok: () -> Unit = {},
    /** Nama dan jam yang dilewati saat persiapan ditanyakan di bawah laporan pertama. */
    setup: SetupAwal? = null,
    /** Null bila sudah masuk, atau aplikasinya dirakit tanpa server. */
    onMasuk: (() -> Unit)? = null,
    cabang: CabangAktif? = null,
) {
    val w = Kloply.warna
    val tepi = Modifier.padding(horizontal = sisi())
    val daftar = rememberLazyListState()
    val tinggiIsi = rememberSaveable { mutableIntStateOf(0) }
    val kepala = remember(daftar, tinggiIsi) { KeadaanKepala(daftar, tinggiIsi) }
    // Laporan yang baru dibuka mulai dari atas.
    val lapor = persiapan == null
    val terakhir = remember { booleanArrayOf(lapor) }
    SideEffect {
        if (terakhir[0] != lapor) {
            terakhir[0] = lapor
            daftar.requestScrollToItem(0)
        }
    }
    var lonceng by rememberSaveable { mutableStateOf(false) }
    // Null berarti laporan terbaru. Kepalanya selalu laporan terbaru; hanya bagian laporan yang berganti (butir 81).
    var dipilih by rememberSaveable(stateSaver = PenyimpanRentang) { mutableStateOf<Rentang?>(null) }
    var pilihPeriode by rememberSaveable { mutableStateOf(false) }
    var kartu by rememberSaveable { mutableStateOf(false) }
    var cara by rememberSaveable { mutableStateOf(false) }
    var melengkapi by rememberSaveable { mutableStateOf<Lengkapi?>(null) }
    val contoh = laporan.sendiri == null
    val pilihan = if (contoh) Contoh.periode else periode
    val lama = remember(dipilih, laporanUntuk, contoh) { derivedStateOf { dipilih?.let(if (contoh) Contoh::laporanUntuk else laporanUntuk) } }.value.takeIf { lapor }
    val dilihat = lama ?: laporan
    val paket = LokalPaket.current
    val kabarPaket = paket?.langganan?.kabar
    val kepalaCabang = LokalKepala.current
    val puncak = isiKepala(laporan, persiapan, namaUsaha.ifBlank { null })
    Column(Modifier.fillMaxSize().latarMadu(28.dp, { kepala.tinggiPenuh }) { kepala.tinggi }) {
        BarisKepala(puncak, jam, kepala, ruangAtas, onProfil = onProfil, onLonceng = { lonceng = true }, adaKabar = kiriman.isNotEmpty())
        LazyColumn(Modifier.fillMaxWidth().weight(1f), daftar, contentPadding = PaddingValues(bottom = ruangBawah)) {
            item { BadanKepala(puncak, kepala, onHitung, onCatat, cabang) }
            val menunggu: (@Composable () -> Unit)? = if (kiriman.isEmpty()) null else ({ KartuMenunggu(kiriman, tepi.padding(top = 24.dp), onSetuju) })
            if (persiapan != null) menunggu?.let { item { it() } }
            if (paket != null && kabarPaket != null) item { KartuPaket(paket, kabarPaket, tepi.padding(top = 24.dp)) }
            if (persiapan != null) {
                if (persiapan.langkah != null && !kepalaCabang) item { KartuLanjutkan(persiapan.langkah, tepi, onLanjutkan) }
                item { Column { DaftarPersiapan(persiapan, tepi, onJual, onMenu, onHitung) { onContoh(true) } } }
            } else {
                isiLaporan(
                    dilihat, tepi, onJual, onMenu, onBahan = { onBahan(it, dipilih.takeIf { lama != null }) }, onTutupContoh = { onContoh(false) },
                    onPeriode = if (pilihan.size > 1) ({ pilihPeriode = true }) else null,
                    onKirim = { kartu = true }, onCara = { cara = true }, onCocok = onCocok, lengkapi = setup?.takeIf { !kepalaCabang && belumLengkap(it) && kabarPaket == null }, onLengkapi = { melengkapi = it },
                    onMasuk = onMasuk.takeIf { !kepalaCabang && setup?.tanpaAkun == false && kabarPaket == null }, onTanpaAkun = { setup?.tanpaAkun = true }, menunggu = menunggu,
                )
                if (dilihat.sendiri != null) item { CatatanPantau(tepi.padding(top = 24.dp)) }
            }
        }
    }
    LembarUntuk(dilihat.waktu?.rentang.takeIf { pilihPeriode && lapor }) { r ->
        LembarPeriode(r, pilihan, onTutup = { pilihPeriode = false }) {
            dipilih = it.takeIf { p -> p != pilihan.last() }
            pilihPeriode = false
        }
    }
    LembarUntuk(dilihat.takeIf { kartu && lapor }) { l ->
        l.sendiri?.let { LembarKartu(namaUsaha, l, it) { kartu = false } }
    }
    LembarUntuk(dilihat.takeIf { cara && lapor }) { LembarCaraSemua(it) { cara = false } }
    if (setup != null) LembarLengkapi(melengkapi, setup) { melengkapi = null }
    LembarBila(lonceng) {
        Lembar(stringResource(R.string.kepala_lonceng), null, { lonceng = false }) {
            if (kiriman.isNotEmpty()) {
                KartuMenunggu(kiriman, Modifier.padding(top = 20.dp, bottom = 8.dp)) { lonceng = false; onSetuju() }
                return@Lembar
            }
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
        l.usaha, stringResource(R.string.beranda_hilang), uangRingkas(l.hilangRp),
        beda = l.contoh?.sebelumnya?.let { l.hilangRp - it }, contoh = true,
    )
    l.bahan.isEmpty() -> IsiKepala(
        usaha, l.rentang, stringResource(R.string.lapor_belum_utama), angka = false, keterangan = stringResource(R.string.lapor_belum_ket),
    )
    else -> IsiKepala(
        usaha, stringResource(R.string.lapor_hilang, l.rentang), uangRingkas(l.hilangRp), beda = l.sendiri.sebelumnya?.let { l.hilangRp - it },
    )
}

/** Sebelum stok awal dihitung: satu hal berikutnya, bukan angka contoh (butir 56). */
@Composable
private fun kepalaBaru(p: Persiapan, usaha: String?): IsiKepala {
    val (utama, keterangan) = when {
        p.terisi > 0 -> stringResource(R.string.baru_terputus) to stringResource(R.string.isi_sudah, p.terisi, p.bahan)
        p.bahan == 0 -> stringResource(R.string.hitung_tanpa_bahan_judul) to stringResource(R.string.hitung_tanpa_bahan_ket)
        else -> (p.berikut ?: stringResource(R.string.baru_hitung)) to
            teksBanyak(R.plurals.hitung_perkiraan, p.bahan, menit(p.bahan)) + "\n" + stringResource(R.string.hitung_pertama_ket)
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
    /** Null bila hanya ada satu laporan, jadi tidak ada yang bisa dipilih. */
    onPeriode: (() -> Unit)?,
    onKirim: () -> Unit,
    onCara: () -> Unit,
    onCocok: () -> Unit,
    lengkapi: SetupAwal?,
    onLengkapi: (Lengkapi) -> Unit,
    /** Null bila tidak perlu ditawari akun. */
    onMasuk: (() -> Unit)?,
    onTanpaAkun: () -> Unit,
    /** Hitungan karyawan yang menunggu disetujui. */
    menunggu: (@Composable () -> Unit)?,
) {
    val sendiri = laporan.sendiri
    val waktu = laporan.waktu
    val adaHasil = laporan.bahan.isNotEmpty()
    item { JudulLaporan(laporan, tepi.padding(top = 24.dp), onPeriode, onTutupContoh) }
    if (waktu?.terbaru == false) item { TotalPeriode(laporan, waktu, tepi.padding(top = 4.dp)) }
    if (sendiri != null) item { CatatanLaporan(sendiri, adaHasil, tepi.padding(top = 16.dp), onJual, onMenu, onCocok) }
    if (adaHasil) item { Ringkasan(laporan, tepi.padding(top = 12.dp), onCara) }
    menunggu?.let { item { it() } }
    if (laporan.terbesar.isNotEmpty()) {
        item { JudulBagian(stringResource(R.string.beranda_terbesar), tepi) }
        // Periode lain mulai lagi dari kartu pertamanya.
        item { key(laporan.rentang) { KartuGeser(laporan.terbesar, onBahan) } }
    }
    // Satu ajakan saja pada satu waktu.
    if (sendiri != null && lengkapi != null) item { KartuLengkapi(lengkapi, tepi.padding(top = 32.dp), onLengkapi) }
    else if (sendiri != null && onMasuk != null) item { KartuAkun(tepi.padding(top = 32.dp), onMasuk, onTanpaAkun) }
    if (laporan.lainnya.isNotEmpty()) {
        item { JudulBagian(stringResource(if (laporan.terbesar.isEmpty()) R.string.lapor_semua else R.string.beranda_lainnya), tepi) }
        item { DaftarRingkas(laporan.lainnya, tepi) { b -> BarisLain(b) { onBahan(b.nama) } } }
    }
    if (sendiri != null && sendiri.belumBisa.isNotEmpty()) {
        item { JudulBagian(stringResource(R.string.lapor_belum_bisa), tepi) }
        item { DaftarRingkas(sendiri.belumBisa, tepi) { b -> BarisBelumBisa(b) { onBahan(b.nama) } } }
    }
    // Laporan contoh tidak bisa dikirim, supaya angkanya tidak dikira milik usaha ini.
    if (sendiri != null && adaHasil) {
        item { TombolUtama(stringResource(R.string.kartu_kirim), tepi.padding(top = 32.dp).fillMaxWidth(), onClick = onKirim) }
    }
    if (adaHasil) {
        item {
            val catatan = listOfNotNull(
                stringResource(R.string.beranda_petunjuk),
                laporan.cakupan?.let { stringResource(if (sendiri == null) R.string.beranda_cakupan else R.string.lapor_cakupan, persen(it, 0)) },
                if (sendiri != null && sendiri.ke <= AturanStatus().periodeKalibrasi) stringResource(R.string.lapor_kalibrasi) else null,
                if (sendiri != null && sendiri.banyak > 1) stringResource(R.string.periode_gabungan) else null,
            )
            Column(tepi.padding(top = if (sendiri == null) 32.dp else 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                catatan.forEach { Text(it, Modifier.fillMaxWidth(), style = HurufKloply.kecil, color = Kloply.warna.teks3, textAlign = TextAlign.Center) }
            }
        }
    }
}

/** Rentangnya hanya teks sampai ada lebih dari satu laporan yang bisa dipilih (butir 81 dan 86). */
@Composable
private fun JudulLaporan(l: Laporan, modifier: Modifier, onPeriode: (() -> Unit)?, onTutupContoh: () -> Unit) {
    val w = Kloply.warna
    Column(modifier.fillMaxWidth()) {
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.beranda_laporan), Modifier.semantics { heading() }, style = HurufKloply.layar, color = w.teks)
            if (onPeriode == null) {
                Text(l.rentang, style = HurufKloply.kecil, color = w.teks2)
            } else {
                val nama = stringResource(R.string.periode_nama, l.rentang)
                val ubah = stringResource(R.string.periode_ubah)
                Row(
                    // Tanpa jarak samping: sejajar dengan isi, di kanan judul maupun saat turun ke baris berikutnya.
                    Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClickLabel = ubah, role = Role.Button, onClick = onPeriode)
                        .semantics { contentDescription = nama }.heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(l.rentang, Modifier.clearAndSetSemantics {}, style = HurufKloply.kecil, color = w.teks2)
                    Panah(putar = 90f, warna = w.teks2)
                }
            }
        }
        if (l.sendiri == null) {
            Text(stringResource(R.string.lapor_contoh), style = HurufKloply.keterangan, color = w.teks3)
            TombolTeks(stringResource(R.string.baru_tutup_contoh), Modifier.offset(x = (-12).dp), onClick = onTutupContoh)
        }
    }
}

/** Total periode lama. Kepala Beranda tetap menampilkan laporan terbaru, jadi angkanya ditulis di sini (butir 81). */
@Composable
private fun TotalPeriode(l: Laporan, s: WaktuLaporan, modifier: Modifier) {
    val w = Kloply.warna
    if (l.bahan.isEmpty()) {
        Text(stringResource(R.string.lapor_belum_utama), modifier, style = HurufKloply.isi, color = w.teks)
        return
    }
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Text(stringResource(R.string.lapor_hilang, l.rentang), style = HurufKloply.kecil, color = w.teks2)
        Text(uangRingkas(l.hilangRp), Modifier.padding(top = 2.dp), style = HurufKloply.angkaBesar, color = w.teks)
        s.sebelumnya?.let { lalu ->
            val beda = l.hilangRp - lalu
            Text(
                teksBanding(LocalResources.current, beda, s.banyak), Modifier.padding(top = 2.dp), style = HurufKloply.kecil,
                // Bahan hilang: turun hijau, naik merah (pilihan pemilik, 24 Des 2026).
                color = if (beda < 0) w.amanTeks else if (beda > 0) w.besarTeks else w.teks2,
            )
        }
    }
}

/** Beranda hanya menampilkan lima baris; sisanya lewat "Lihat semua" (butir 34). */
@Composable
private fun <T> DaftarRingkas(isi: List<T>, modifier: Modifier, baris: @Composable (T) -> Unit) {
    var semua by rememberSaveable { mutableStateOf(false) }
    val ringkas = !semua && isi.size > BARIS_RINGKAS
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
            isi.take(BARIS_RINGKAS).forEach { baris(it) }
            AnimatedVisibility(semua && isi.size > BARIS_RINGKAS) { Column { isi.drop(BARIS_RINGKAS).forEach { baris(it) } } }
        }
        if (ringkas) TombolTeks(stringResource(R.string.lapor_lihat_semua, isi.size), Modifier.padding(top = 4.dp)) { semua = true }
    }
}

private const val BARIS_RINGKAS = 5

/** Langsung di atas latar, tanpa kartu. Angka utamanya ada di kepala dan tidak ditulis dua kali (butir 76). */
@Composable
private fun Ringkasan(l: Laporan, modifier: Modifier, onCara: () -> Unit) {
    // Mengetuk grafik atau angkanya menjelaskan asalnya. Tanpa clip: titik ujung grafiknya sedikit keluar dari lebarnya.
    val sumber = remember { MutableInteractionSource() }
    Column(modifier.tekan(sumber).clickable(sumber, null, onClickLabel = stringResource(R.string.cara_buka), role = Role.Button, onClick = onCara)) {
        // Dua titik belum menjadi tren; grafiknya menyusul setelah tiga laporan.
        val tren = (l.waktu?.tren?.size ?: 0) >= 3
        if (tren) if (hurufBesar()) TrenBaris(l, Modifier) else Tren(l, Modifier)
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

/**
 * Tren mingguan: satu garis halus, bayangan lembut, dan titik di minggu ini (aturan butir 42 dan 47). Periode lama ditandai
 * pita di belakang garisnya, dan titiknya pindah ke laporan terakhir di periode itu (butir 81).
 */
@Composable
private fun Tren(l: Laporan, modifier: Modifier) {
    val w = Kloply.warna
    val waktu = l.waktu ?: return
    val data = tren(l, waktu)
    val terpilih = waktu.let { s -> s.tren.indices.filter { i -> s.tren[i].rentang.let { it.dari >= s.rentang.dari && it.sampai <= s.rentang.sampai } } }
    val pita = if (terpilih.isEmpty() || waktu.terbaru || terpilih.size == data.size) null else terpilih.first()..terpilih.last()
    val titikPilih = terpilih.lastOrNull() ?: data.lastIndex
    val uraian = stringResource(if (l.sendiri == null) R.string.beranda_grafik else R.string.lapor_grafik, data.joinToString { "${it.first} ${uangRingkas(it.second)}" })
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
                val tuju = titik[titikPilih]
                val separuh = (titik.last().x - titik.first().x) / (titik.size - 1).coerceAtLeast(1) / 2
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
                    searahBaca {
                        val k = terbuka.value
                        if (pita != null) {
                            val kiri = (titik[pita.first].x - separuh).coerceAtLeast(0f)
                            val kanan = (titik[pita.last].x + separuh).coerceAtMost(size.width)
                            drawRoundRect(w.aksenPucat, Offset(kiri, 0f), Size(kanan - kiri, size.height), CornerRadius(10.dp.toPx()), alpha = 0.5f * k)
                        }
                        clipRect(-tebal.width, -tebal.width, (size.width + 2 * tebal.width) * k, size.height + tebal.width) {
                            drawPath(bidang, bayangan)
                            drawPath(garis, w.aksen, style = tebal)
                        }
                        // Titik minggu ini muncul setelah garisnya sampai.
                        val muncul = ((k - 0.8f) / 0.2f).coerceIn(0f, 1f)
                        drawCircle(w.latar, 6.5.dp.toPx() * muncul, tuju)
                        drawCircle(w.aksen, 4.dp.toPx() * muncul, tuju)
                    }
                }
            },
        )
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(data.first().first, style = HurufKloply.keterangan, color = w.teks3)
            if (data.size > 1) {
                Text(data.last().first, style = HurufKloply.keterangan, color = if (titikPilih == data.lastIndex) w.teksAksen else w.teks3)
            }
        }
    }
}

/** Huruf HP sangat besar: tanggal di bawah garis tidak muat, jadi tiap laporan mendapat barisnya sendiri, yang terbaru di atas. */
@Composable
private fun TrenBaris(l: Laporan, modifier: Modifier) {
    val w = Kloply.warna
    val waktu = l.waktu ?: return
    val data = tren(l, waktu).zip(waktu.tren) { (nama, rp), t -> Triple(nama, rp, t.rentang.dari >= waktu.rentang.dari && t.rentang.sampai <= waktu.rentang.sampai) }
    val puncak = data.maxOf { it.second }.coerceAtLeast(1)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        data.takeLast(BARIS_TREN).asReversed().forEach { (nama, rp, dilihat) ->
            Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(nama, Modifier.padding(end = 12.dp), style = HurufKloply.kecil, color = if (dilihat) w.teksAksen else w.teks2)
                    Text(uangRingkas(rp), style = HurufKloply.kecil, color = w.teks)
                }
                Box(Modifier.padding(top = 6.dp).fillMaxWidth().height(8.dp).background(w.teks3.copy(alpha = 0.16f), CircleShape)) {
                    Box(
                        Modifier.fillMaxWidth((rp.toFloat() / puncak).coerceIn(0.02f, 1f)).fillMaxHeight()
                            .background(if (dilihat) w.aksen else w.aksen.copy(alpha = 0.5f), CircleShape),
                    )
                }
            }
        }
    }
}

private const val BARIS_TREN = 6

/** Laporan contoh selalu mingguan, jadi memakai kata "Minggu ini". Laporan sendiri jaraknya bisa berapa hari saja. */
@Composable
private fun tren(l: Laporan, s: WaktuLaporan): List<Pair<String, Long>> {
    val ini = stringResource(R.string.beranda_ini)
    return s.tren.mapIndexed { i, t ->
        (if (l.sendiri != null) tanggal(t.rentang.sampai) else if (i == s.tren.lastIndex) ini else tanggal(t.rentang.dari)) to t.rp
    }
}

private fun titikTren(nilai: List<Long>, ukuran: Size, tepiDalam: Float): List<Offset> {
    val puncak = nilai.max().toFloat()
    val dasar = nilai.min() * 0.8f
    val rentang = (puncak - dasar).takeIf { it > 0 } ?: 1f
    val lebar = ukuran.width
    return nilai.mapIndexed { i, n ->
        val x = if (nilai.size == 1) lebar else lebar * i / (nilai.size - 1)
        Offset(x, tepiDalam + (puncak - n) / rentang * (ukuran.height - 2 * tepiDalam))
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
        Text(uangRingkas(rp), Modifier.padding(top = 2.dp), style = HurufKloply.angka, color = w.teks2)
    }
}

@Composable
private fun KartuGeser(bahan: List<BarisBahan>, onBahan: (String) -> Unit) {
    val besarHuruf = LocalDensity.current.fontScale.coerceIn(1f, 1.3f)
    HorizontalPager(
        rememberPagerState { bahan.size },
        contentPadding = PaddingValues(horizontal = sisi()),
        pageSize = remember(besarHuruf) { LebarKartu(besarHuruf) },
        verticalAlignment = Alignment.Top,
        pageSpacing = 12.dp,
        beyondViewportPageCount = bahan.size,
    ) { i -> KartuBahan(bahan[i]) { onBahan(bahan[i].nama) } }
}

/** Tiga perempat lebar isi, supaya kartu berikutnya selalu mengintip (butir 33 dan 80). */
private class LebarKartu(private val kali: Float) : PageSize {
    override fun Density.calculateMainAxisPageSize(availableSpace: Int, pageSpacing: Int) =
        ((availableSpace * 0.74f).coerceIn(240.dp.toPx(), 340.dp.toPx()) * kali).toInt().coerceAtMost(availableSpace)
}

/** Empat unsur saja (aturan butir 48): nama, satu angka, bilah takar, lalu satu baris kaki. Sebabnya ada di rincian. */
@Composable
private fun KartuBahan(b: BarisBahan, onBuka: () -> Unit) {
    val w = Kloply.warna
    Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).clickable(role = Role.Button, onClick = onBuka).padding(20.dp)) {
        Text(b.nama, style = HurufKloply.kecil, color = w.teks2, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            b.hasil.hilangRp?.let(::uang).orEmpty(),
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
                // 12 sp seperti di prototipe, supaya jumlah dan statusnya sebaris (butir 48).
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
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onBuka).heightIn(min = 60.dp).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FlowRow(
            Modifier.weight(1f), itemVerticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp), maxItemsInEachRow = if (tumpuk) 1 else 2,
        ) {
            Column(Modifier.weight(1f)) {
                Text(b.nama, style = HurufKloply.isi, color = w.teks)
                // Lebih sedikit dari resep juga selisih: biasanya ada catatan yang kurang (01_mekanisme.md §8).
                if (kurang) {
                    Text(
                        stringResource(R.string.lapor_kurang, jumlah(-b.hasil.belumJelas, b.satuan)),
                        Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3,
                    )
                }
            }
            Column(horizontalAlignment = if (tumpuk) Alignment.Start else Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (rp > 0 || !kurang) Text(
                    if (rp > 0) uangRingkas(rp) else stringResource(R.string.beranda_pas),
                    style = if (rp > 0) HurufKloply.angka else HurufKloply.kecil.copy(fontWeight = FontWeight.Medium), color = if (rp > 0) w.teks else w.teks3,
                )
                if (b.status != Status.AMAN) Pil(b.status)
            }
        }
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
