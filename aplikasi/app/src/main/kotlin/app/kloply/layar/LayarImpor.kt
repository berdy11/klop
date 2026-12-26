package app.kloply.layar

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.kloply.AsalImpor
import app.kloply.BantuanBaca
import app.kloply.BarisImpor
import app.kloply.CekImpor
import app.kloply.DaftarMenu
import app.kloply.DrafHp
import app.kloply.Foto
import app.kloply.FotoBaca
import app.kloply.GagalImpor
import app.kloply.HasilBantuan
import app.kloply.HasilImpor
import app.kloply.IsianImpor
import app.kloply.KolomKasir
import app.kloply.Menu
import app.kloply.PdfHp
import app.kloply.PembacaFoto
import app.kloply.PembacaPdf
import app.kloply.Penjualan
import app.kloply.PetaKasir
import app.kloply.Putusan
import app.kloply.R
import app.kloply.TahapImpor
import app.kloply.TesseractFoto
import app.kloply.Usaha
import app.kloply.bacaImpor
import app.kloply.cekLaporan
import app.kloply.mesin.LaporanKasir
import app.kloply.mesin.Ragu
import app.kloply.mesin.Rentang
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.koma
import app.kloply.mesin.ribuan
import app.kloply.mesin.tanggalRentang
import app.kloply.mesin.tanggalTahun
import app.kloply.susunCek
import app.kloply.tanyaTanggal
import app.kloply.teksBanyak
import app.kloply.teksPorsi
import app.kloply.tema.BilahSub
import app.kloply.tema.Bunyi
import app.kloply.tema.ChipPilihan
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianCatatan
import app.kloply.tema.IsianLangkah
import app.kloply.tema.JudulBagian
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarUntuk
import app.kloply.tema.Panah
import app.kloply.tema.PesanBawah
import app.kloply.tema.PilihanCari
import app.kloply.tema.Segmen
import app.kloply.tema.SudutKartu
import app.kloply.tema.SudutPilihan
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolPilihan
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.goyang
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi
import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SEKALI_TAMPIL = 20

/** Pemilih file milik Android, tanpa izin penyimpanan (kebijakan/google_play.md IZN-4). Semua jenis file terlihat, supaya tidak ada yang tampak hilang. */
@Composable
fun pemilihBerkas(onDipilih: (IsianImpor) -> Unit): () -> Unit {
    val buka = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { alamat ->
        // Batal memilih tidak mengubah apa pun.
        if (alamat != null) onDipilih(IsianImpor(AsalImpor.FILE, alamat))
    }
    return { buka.launch(arrayOf("*/*")) }
}

/**
 * Foto laporan dari galeri atau kamera, keduanya lewat aplikasi milik Android dan tanpa izin (kebijakan IZN-5, IZN-6).
 * Tangkapan layar didahulukan, karena angkanya jauh lebih mudah terbaca daripada foto layar atau struk.
 */
@Composable
fun pemilihFoto(pesan: SnackbarHostState, onDipilih: (IsianImpor) -> Unit): () -> Unit {
    val konteks = LocalContext.current
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    val foto = remember(konteks) { Foto(konteks) }
    var terbuka by rememberSaveable { mutableStateOf(false) }
    val galeri = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { dari -> if (dari != null) onDipilih(IsianImpor(AsalImpor.FOTO, dari)) }
    val kamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { jadi -> if (jadi) onDipilih(IsianImpor(AsalImpor.FOTO, foto.hasilKamera())) }
    LembarUntuk(Unit.takeIf { terbuka }) {
        Lembar(
            stringResource(R.string.impor_foto_judul), stringResource(R.string.impor_foto_ket), { terbuka = false },
            kaki = {
                TombolUtama(stringResource(R.string.tim_foto_pilih), Modifier.fillMaxWidth()) {
                    terbuka = false
                    galeri.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                TombolKedua(stringResource(R.string.tim_foto_ambil), Modifier.fillMaxWidth()) {
                    terbuka = false
                    try {
                        kamera.launch(foto.untukKamera())
                    } catch (_: ActivityNotFoundException) {
                        lingkup.launch { pesan.showSnackbar(teks.getString(R.string.tim_tanpa_kamera)) }
                    }
                }
            },
        ) {
            Text(stringResource(R.string.impor_foto_saran), Modifier.padding(top = 16.dp), style = HurufKloply.kecil, color = Kloply.warna.teks2)
        }
    }
    return { terbuka = true }
}

/** Tiga jalan yang lebih cepat daripada mengetik per menu. */
@Composable
fun CaraCepatJual(onFile: () -> Unit, onFoto: () -> Unit, onTempel: () -> Unit, modifier: Modifier = Modifier) {
    val file = stringResource(R.string.impor_dari_file)
    val foto = stringResource(R.string.impor_dari_foto)
    var panduan by rememberSaveable { mutableStateOf(false) }
    LembarUntuk(Unit.takeIf { panduan }) {
        LembarPanduanKasir({ panduan = false }) {
            panduan = false
            onFile()
        }
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (hurufBesar()) {
            TombolPilihan(file, Modifier.fillMaxWidth(), HurufKloply.kecil, onClick = onFile)
            TombolPilihan(foto, Modifier.fillMaxWidth(), HurufKloply.kecil, onClick = onFoto)
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TombolPilihan(file, Modifier.weight(1f), HurufKloply.kecil, onClick = onFile)
                TombolPilihan(foto, Modifier.weight(1f), HurufKloply.kecil, onClick = onFoto)
            }
        }
        TombolPilihan(stringResource(R.string.impor_dari_catatan), Modifier.fillMaxWidth(), HurufKloply.kecil, onClick = onTempel)
        TombolTeks(stringResource(R.string.panduan_judul), Modifier.offset(x = (-12).dp)) { panduan = true }
    }
}

/** Memasukkan penjualan dari file kasir, foto, atau catatan yang ditempel. Tidak ada yang tersimpan sebelum dicek. */
@Composable
fun LayarImpor(
    isian: IsianImpor,
    pilihFile: () -> Unit,
    pilihFoto: () -> Unit,
    usaha: Usaha,
    pesan: SnackbarHostState,
    onKembali: () -> Unit,
    onKetik: () -> Unit,
    pembaca: PembacaFoto? = null,
    pdf: PembacaPdf? = null,
    /** Membuka layar masuk, lalu kembali ke sini. Null: baca lewat internet tidak ditawarkan ke yang belum masuk. */
    onMasuk: (() -> Unit)? = null,
    onTersimpan: (HasilImpor) -> Unit,
) {
    val konteks = LocalContext.current
    val lingkup = rememberCoroutineScope()
    val kolom = remember { KolomKasir(konteks) }
    val daftar = usaha.daftar
    val jual = usaha.jual
    val teks = LocalResources.current
    val peta = remember { PetaKasir(DrafHp(konteks, "peta_kasir")) }
    val bantuan = remember(usaha) { usaha.cadangan?.let { BantuanBaca(it.akun, peta) } }
    val disetujui = bantuan?.siap == true && usaha.setelan.bacaInternet
    var menyetujui by rememberSaveable { mutableStateOf(false) }

    fun baca() {
        isian.tahap = TahapImpor.Membaca
    }

    val tahap = isian.tahap
    LaunchedEffect(isian, tahap == TahapImpor.Membaca) {
        if (isian.tahap == TahapImpor.Membaca) {
            val hasil = bacaImpor(isian, konteks.contentResolver, daftar, jual, pembaca ?: TesseractFoto(konteks.applicationContext), pdf ?: PdfHp(konteks.applicationContext), peta) { kolom[it] }
            isian.tahap = if (isian.perluBantuan && isian.bahan != null && disetujui) TahapImpor.Bantuan(hasil) else hasil
        }
    }
    LaunchedEffect(isian, tahap) {
        val bahan = isian.bahan
        if (tahap !is TahapImpor.Bantuan || bantuan == null || bahan == null) return@LaunchedEffect
        when (val h = bantuan.baca(bahan, jual.hariIni())) {
            is HasilBantuan.Jadi -> {
                isian.dibantu = true
                isian.tahap = tanyaTanggal(h.isi.raguTanggal, h.isi) { b ->
                    TahapImpor.Cek(susunCek(isian.asal, b.baris, b.sisa, b.rentang, daftar, jual, b.bedaTotal, foto = h.foto, ingat = h.ingat))
                }
            }
            is HasilBantuan.Gagal -> if (tahap.semula is TahapImpor.Gagal) isian.tahap = TahapImpor.Gagal(h.sebab) else {
                isian.tahap = tahap.semula
                lingkup.launch { pesan.showSnackbar(teks.getString(h.sebab.judul)) }
            }
        }
    }

    // Bacaan HP ini tetap dipakai sampai pengguna memintanya, atau sudah pernah menyetujuinya.
    val bacaInternet: (() -> Unit)? = if (bantuan == null || !bantuan.siap && onMasuk == null || isian.bahan == null || isian.dibantu) null else ({
        pesan.currentSnackbarData?.dismiss()
        if (disetujui) isian.tahap = TahapImpor.Bantuan(tahap) else menyetujui = true
    })

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onKembali) {
            Text(stringResource(R.string.jual_bilah), style = HurufKloply.kartu, color = Kloply.warna.teks)
        }
        key(tahap) {
            when (tahap) {
                TahapImpor.Tempel -> TahapTempel(isian, pesan, ::baca)
                TahapImpor.Membaca -> Isi(
                    stringResource(
                        when (isian.asal) {
                            AsalImpor.FILE -> R.string.impor_membaca
                            AsalImpor.CATATAN -> R.string.impor_membaca_catatan
                            AsalImpor.FOTO -> R.string.impor_membaca_foto
                        },
                    ),
                    if (isian.asal == AsalImpor.FOTO) stringResource(if (disetujui) R.string.bantu_foto_dulu else R.string.impor_membaca_foto_ket) else null,
                ) {
                    Row(Modifier.fillMaxWidth().padding(top = 32.dp), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(Modifier.size(32.dp), color = Kloply.warna.aksen, trackColor = Kloply.warna.cekung)
                    }
                }
                is TahapImpor.Bantuan -> TahapBantuan { isian.tahap = tahap.semula }
                is TahapImpor.Gagal -> {
                    val ulang = tahap.sebab == GagalImpor.BANTUAN_SAMBUNGAN || tahap.sebab == GagalImpor.BANTUAN_TUTUP
                    val internet = bacaInternet.takeIf { tahap.sebab != GagalImpor.BANTUAN_KOSONG && tahap.sebab != GagalImpor.BANTUAN_JATAH }
                    val (lain, pilihLain) = when (isian.asal) {
                        AsalImpor.FILE -> R.string.impor_file_lain to pilihFile
                        AsalImpor.FOTO -> R.string.impor_foto_lain to pilihFoto
                        AsalImpor.CATATAN -> R.string.impor_betulkan to { isian.tahap = TahapImpor.Tempel }
                    }
                    Isi(stringResource(tahap.sebab.judul), stringResource(tahap.sebab.keterangan)) {
                        if (isian.nama.isNotEmpty()) Text(isian.nama, Modifier.padding(top = 12.dp), style = HurufKloply.keterangan, color = Kloply.warna.teks3)
                        if (internet != null) TombolTeks(stringResource(lain), Modifier.padding(top = 8.dp).offset(x = (-12).dp), onClick = pilihLain)
                    }
                    KakiLayar {
                        if (internet != null) TombolUtama(stringResource(if (ulang) R.string.umum_coba_lagi else R.string.bantu_baca), Modifier.fillMaxWidth(), onClick = internet)
                        else TombolUtama(stringResource(lain), Modifier.fillMaxWidth(), onClick = pilihLain)
                        TombolKedua(stringResource(R.string.impor_ketik), Modifier.fillMaxWidth(), onClick = onKetik)
                    }
                }
                is TahapImpor.FileKloply -> {
                    var melihat by remember { mutableStateOf(false) }
                    Isi(stringResource(R.string.impor_kloply), stringResource(R.string.impor_kloply_ket)) {
                        if (isian.nama.isNotEmpty()) Text(isian.nama, Modifier.padding(top = 12.dp), style = HurufKloply.keterangan, color = Kloply.warna.teks3)
                    }
                    KakiLayar {
                        if (usaha.isiHp != null && !usaha.kepalaCabang) TombolUtama(stringResource(R.string.impor_kloply_lihat), Modifier.fillMaxWidth()) { melihat = true }
                        TombolKedua(stringResource(R.string.impor_file_lain), Modifier.fillMaxWidth(), onClick = pilihFile)
                    }
                    if (melihat) LembarMasukkan(usaha, tahap.hasil, { melihat = false }, pilihFile)
                }
                is TahapImpor.PilihKolom -> TahapKolom(tahap.laporan, pesan, bacaInternet) { k ->
                    kolom[tahap.laporan.sidik] = k
                    lingkup.launch { isian.tahap = cekLaporan(tahap.laporan, k, daftar, jual) }
                }
                is TahapImpor.PilihTanggal -> TahapTanggal(tahap, pesan) { benar -> lingkup.launch { isian.tahap = tahap.lanjut(benar) } }
                is TahapImpor.Cek -> TahapCek(tahap.isi, usaha, pesan, bacaInternet, isian.perluBantuan, isian.dibantu, { isian.tahap = TahapImpor.PilihKolom(it) }, onTersimpan)
            }
        }
    }
    LembarUntuk(isian.bahan.takeIf { menyetujui }) { b ->
        LembarBacaInternet(
            remember(b) { b.contoh }, if (bantuan?.siap == true) R.string.bantu_setuju_baca else R.string.masuk_tombol, bantuan?.siap != true, { menyetujui = false },
        ) {
            menyetujui = false
            if (bantuan?.siap == true) {
                usaha.setelan.bacaInternet = true
                isian.tahap = TahapImpor.Bantuan(isian.tahap)
            } else {
                onMasuk?.invoke()
            }
        }
    }
}

/** Menunggu jawaban server. Bacaan HP ini, kalau ada, masih bisa dipakai kapan saja. */
@Composable
private fun ColumnScope.TahapBantuan(onBatal: () -> Unit) {
    var lambat by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(10_000)
        lambat = true
    }
    Isi(stringResource(R.string.bantu_membaca), stringResource(if (lambat) R.string.bantu_lambat else R.string.bantu_membaca_ket)) {
        Row(Modifier.fillMaxWidth().padding(top = 32.dp), horizontalArrangement = Arrangement.Center) {
            CircularProgressIndicator(Modifier.size(32.dp), color = Kloply.warna.aksen, trackColor = Kloply.warna.cekung)
        }
    }
    KakiLayar { TombolKedua(stringResource(R.string.umum_batal), Modifier.fillMaxWidth(), onClick = onBatal) }
}

/**
 * Persetujuan sekali sebelum isi laporan dikirim ke server dan OpenAI (kebijakan PRV-8). [contoh]: beberapa baris yang akan dikirim.
 * Dipakai juga dari tab Lainnya, tanpa contoh.
 */
@Composable
internal fun LembarBacaInternet(contoh: List<String>, tombol: Int, masukDulu: Boolean, onTutup: () -> Unit, onSetuju: () -> Unit) {
    val w = Kloply.warna
    Lembar(
        stringResource(R.string.bantu_judul), stringResource(R.string.bantu_ket), onTutup,
        kaki = {
            if (masukDulu) Text(stringResource(R.string.bantu_masuk), Modifier.fillMaxWidth(), style = HurufKloply.kecil, color = w.teks2, textAlign = TextAlign.Center)
            TombolUtama(stringResource(tombol), Modifier.fillMaxWidth(), onClick = onSetuju)
            TombolKedua(stringResource(R.string.undang_nanti), Modifier.fillMaxWidth(), onClick = onTutup)
        },
    ) {
        Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(R.string.bantu_isi_file, R.string.bantu_isi_foto, R.string.bantu_isi_simpan, R.string.bantu_isi_berikutnya).forEach {
                Text(stringResource(it), style = HurufKloply.kecil, color = w.teks)
            }
            if (contoh.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.bantu_contoh), style = HurufKloply.kecil, color = w.teks2)
                    contoh.forEach { Text(it, style = HurufKloply.keterangan, color = w.teks3, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.Isi(judul: String, keterangan: String?, isi: @Composable ColumnScope.() -> Unit) {
    val w = Kloply.warna
    Column(Modifier.weight(1f).pudarBawah().verticalScroll(rememberScrollState()).padding(horizontal = sisi()).padding(top = 12.dp, bottom = 32.dp)) {
        Text(judul, Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite }, style = HurufKloply.layar, color = w.teks)
        if (keterangan != null) Text(keterangan, Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2)
        isi()
    }
}

/** Kolom yang masih kosong cukup satu ketukan: menempel sekaligus membaca. */
@Composable
private fun ColumnScope.TahapTempel(isian: IsianImpor, pesan: SnackbarHostState, onBaca: () -> Unit) {
    val konteks = LocalContext.current
    val papan = LocalClipboard.current
    val lingkup = rememberCoroutineScope()
    val kosong = isian.teks.isBlank()
    val takAda = stringResource(R.string.impor_papan_kosong)
    Isi(stringResource(R.string.impor_tempel_judul), stringResource(R.string.impor_tempel_ket)) {
        IsianCatatan(
            stringResource(R.string.impor_tempel_label), stringResource(R.string.impor_tempel_contoh), isian.teks, { isian.teks = it },
            Modifier.padding(top = 20.dp),
        )
    }
    PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).padding(horizontal = sisi()))
    KakiLayar {
        TombolUtama(stringResource(if (kosong) R.string.impor_tempel_baca else R.string.impor_baca), Modifier.fillMaxWidth()) {
            pesan.currentSnackbarData?.dismiss()
            if (!kosong) onBaca()
            else lingkup.launch {
                val isi = papan.getClipEntry()?.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(konteks)?.toString().orEmpty()
                if (isi.isBlank()) pesan.showSnackbar(takAda) else { isian.teks = isi.take(BATAS_TEMPEL); onBaca() }
            }
        }
    }
}

/** Rekap sebulan satu kafe jauh di bawah ini [D]. */
private const val BATAS_TEMPEL = 100_000

/** Laporannya punya beberapa kolom angka. Ditanya sekali, lalu diingat untuk laporan yang sama. */
@Composable
private fun ColumnScope.TahapKolom(laporan: LaporanKasir, pesan: SnackbarHostState, onInternet: (() -> Unit)?, onPilih: (Int) -> Unit) {
    val w = Kloply.warna
    val contoh = remember(laporan) { laporan.contoh() }
    Isi(stringResource(R.string.impor_kolom_judul), stringResource(R.string.impor_kolom_ket)) {
        Column(Modifier.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
            laporan.ragu.forEachIndexed { i, k ->
                Row(
                    Modifier.fillMaxWidth().clickable(role = Role.Button) { onPilih(k) }.heightIn(min = 60.dp).padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(laporan.namaKolom(k) ?: stringResource(R.string.impor_kolom_ke, k + 1), style = HurufKloply.isi, color = w.teks)
                        Text(
                            contoh.joinToString(koma) { (menu, isi) -> "$menu\u00A0${isi[i].ifEmpty { "–" }}" }, Modifier.padding(top = 2.dp),
                            style = HurufKloply.kecil, color = w.teks3,
                        )
                    }
                    Panah()
                }
            }
        }
        if (onInternet != null) TombolTeks(stringResource(R.string.bantu_baca), Modifier.padding(top = 12.dp).offset(x = (-12).dp), onClick = onInternet)
    }
    PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).padding(horizontal = sisi()))
}

/** "03/12/2026" bisa 3 Desember atau 12 Maret. Yang lebih mungkin di atas. */
@Composable
private fun ColumnScope.TahapTanggal(t: TahapImpor.PilihTanggal, pesan: SnackbarHostState, onPilih: (Boolean) -> Unit) {
    val w = Kloply.warna
    Isi(stringResource(R.string.impor_urutan_judul, t.tulisan), stringResource(R.string.impor_urutan_ket)) {
        Column(Modifier.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
            listOf(t.dipakai to true, t.lain to false).forEach { (hari, benar) ->
                Row(
                    Modifier.fillMaxWidth().clickable(role = Role.Button) { onPilih(benar) }.heightIn(min = 60.dp).padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(tanggalTahun(hari), Modifier.weight(1f), style = HurufKloply.isi, color = w.teks)
                    Panah()
                }
            }
        }
    }
    PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).padding(horizontal = sisi()))
}

@Composable
private fun ColumnScope.TahapCek(
    cek: CekImpor, usaha: Usaha, pesan: SnackbarHostState, onInternet: (() -> Unit)?, meragukan: Boolean, dibantu: Boolean, onGantiKolom: (LaporanKasir) -> Unit, onTersimpan: (HasilImpor) -> Unit,
) {
    val w = Kloply.warna
    val umpan = Kloply.umpan
    val daftar = usaha.daftar
    val jual = usaha.jual
    var banyak by rememberSaveable { mutableIntStateOf(SEKALI_TAMPIL) }
    var diminta by remember { mutableStateOf(false) }
    var dibuka by remember { mutableStateOf<BarisImpor?>(null) }
    var disimpan by remember { mutableStateOf(false) }
    var bentrok by remember { mutableStateOf<List<Penjualan>>(emptyList()) }
    // Bagian atas tetap berisi nama yang tadinya belum cocok, supaya barisnya tidak melompat saat dijawab.
    val perlu = remember(cek) { cek.baris.filter { it.putusan == Putusan.BELUM }.sortedByDescending { it.angkaRagu } }
    val samar = remember(cek) { cek.baris.filter { it !in perlu && it.angkaRagu } }
    val sudah = remember(cek, cek.baris.size) { cek.baris.filter { it !in perlu && it !in samar } }
    val tanpaAngka = cek.baris.count { it.tanpaAngka && it.putusan != Putusan.ABAIKAN }
    val menunggu = perlu.count { it.putusan == Putusan.BELUM }
    val porsi = cek.porsi(Putusan.COCOK, Putusan.BARU)
    val ditahan = cek.porsi(Putusan.BELUM)
    val kurang = when {
        porsi + ditahan == 0L -> stringResource(R.string.impor_kurang_isi)
        cek.tanpaTanggal && cek.rentang == null -> stringResource(R.string.impor_kurang_tanggal)
        else -> null
    }

    fun simpan(ganti: List<Penjualan> = emptyList(), lewati: List<Penjualan> = emptyList(), tambahkan: Penjualan? = null) {
        // Ketukan kedua saat layarnya sedang berganti diabaikan (butir 86).
        if (disimpan) return
        disimpan = true
        val h = cek.simpan(daftar, jual, ganti, lewati, tambahkan)
        val lepasJejak = usaha.tambahan.diubah(ganti + listOfNotNull(tambahkan), h.penjualan)
        onTersimpan(HasilImpor(h.penjualan, h.menunggu) { h.urungkan(); lepasJejak() })
    }

    var melihatFoto by rememberSaveable { mutableStateOf(false) }
    Isi(stringResource(R.string.impor_cek_judul), ringkasBaca(cek)) {
        val pdf = cek.asal != AsalImpor.FOTO
        if (cek.foto != null) {
            Text(stringResource(if (pdf) R.string.impor_pdf_banding else R.string.impor_foto_banding), Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks2)
            TombolTeks(stringResource(if (pdf) R.string.impor_pdf_lihat else R.string.impor_foto_lihat), Modifier.offset(x = (-12).dp)) { melihatFoto = true }
        }
        cek.laporan?.let { l -> TombolTeks(stringResource(R.string.impor_ganti_kolom), Modifier.offset(x = (-12).dp)) { onGantiKolom(l) } }
        if (dibantu && cek.foto == null) Text(stringResource(R.string.bantu_banding), Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks2)
        if (onInternet != null && meragukan) TombolTeks(stringResource(R.string.bantu_baca), Modifier.offset(x = (-12).dp), onClick = onInternet)
        cek.bedaTotal?.let { (total, terbaca) ->
            Text(stringResource(R.string.impor_beda_total, ribuan(total), ribuan(terbaca)), Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.sedangTeks)
        }
        if (cek.ekstra.isNotEmpty()) {
            Text(
                stringResource(R.string.impor_ekstra, sebut(cek.ekstra.map { "${it.nama} (${ribuan(it.jumlah)})" })), Modifier.padding(top = 8.dp),
                style = HurufKloply.kecil, color = w.sedangTeks,
            )
        }
        if (cek.tanpaTanggal) TanggalImpor(cek, jual.hariIni(), jual.terakhir(), diminta && cek.rentang == null)
        if (cek.kembali > 0) {
            Column(Modifier.padding(top = 24.dp)) {
                Text(stringResource(R.string.impor_kembali, ribuan(cek.kembali)), style = HurufKloply.kecil, color = w.teks)
                Segmen(
                    listOf(stringResource(R.string.impor_belum_dibuat), stringResource(R.string.impor_sudah_dibuat)), if (cek.kembaliDibuat) 1 else 0,
                    { cek.kembaliDibuat = it == 1 }, Modifier.padding(top = 8.dp),
                )
                Text(stringResource(if (cek.kembaliDibuat) R.string.impor_sudah_dibuat_ket else R.string.impor_belum_dibuat_ket), Modifier.padding(top = 8.dp), style = HurufKloply.keterangan, color = w.teks3)
            }
        }
        // Angka yang meragukan paling atas, karena pengguna jarang menggulir sampai habis (keputusan pemilik, 26 Des 2026).
        if (samar.isNotEmpty()) {
            JudulBagian(stringResource(R.string.impor_samar))
            Text(
                stringResource(
                    when {
                        samar.none { it.angkaRagu } -> R.string.impor_samar_beres
                        cek.foto == null -> R.string.bantu_beda_ket
                        cek.asal != AsalImpor.FOTO -> R.string.impor_samar_ket_pdf
                        else -> R.string.impor_samar_ket
                    },
                ), Modifier.padding(bottom = 12.dp),
                style = HurufKloply.kecil, color = w.teks2,
            )
            Column(Modifier.fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
                samar.take(banyak).forEach { b -> key(b.kunci) { BarisCek(b, cek, daftar) { dibuka = b } } }
                LihatLagi(samar.size, banyak) { banyak += SEKALI_TAMPIL }
            }
        }
        if (perlu.isNotEmpty()) {
            JudulBagian(stringResource(R.string.impor_perlu))
            Text(
                if (menunggu == 0) stringResource(R.string.impor_perlu_beres) else teksBanyak(R.plurals.impor_perlu_ket, menunggu), Modifier.padding(bottom = 12.dp),
                style = HurufKloply.kecil, color = w.teks2,
            )
            val asing = perlu.filter { it.putusan == Putusan.BELUM && it.tebakan == null }
            // Pengguna baru: semua menunya belum ada di daftar. Di atas barisnya, supaya tidak perlu digulir melewati puluhan nama dulu.
            if (asing.size > 1) {
                TombolKedua(teksBanyak(R.plurals.impor_semua_baru, asing.size), Modifier.padding(bottom = 12.dp).fillMaxWidth()) { umpan(Bunyi.TAMBAH); asing.forEach { it.baru() } }
            }
            Column(Modifier.fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
                perlu.take(banyak).forEach { b -> key(b.kunci) { BarisCek(b, cek, daftar) { dibuka = b } } }
                LihatLagi(perlu.size, banyak) { banyak += SEKALI_TAMPIL }
            }
        }
        if (sudah.isNotEmpty()) {
            JudulBagian(stringResource(R.string.impor_cocok))
            Column(Modifier.fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
                sudah.take(banyak).forEach { b -> key(b.kunci) { BarisCek(b, cek, daftar) { dibuka = b } } }
                LihatLagi(sudah.size, banyak) { banyak += SEKALI_TAMPIL }
            }
        }
        if (cek.sisa.isNotEmpty()) {
            JudulBagian(stringResource(R.string.impor_sisa))
            Column(Modifier.fillMaxWidth().kaca(SudutKartu).padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                cek.sisa.take(banyak).forEach { Text(it, style = HurufKloply.kecil, color = w.teks2) }
                if (cek.sisa.size > banyak) Text(teksBanyak(R.plurals.impor_sisa_lagi, cek.sisa.size - banyak), style = HurufKloply.keterangan, color = w.teks3)
            }
        }
        // HP sudah yakin, jadi jalan ini cukup tersedia di bawah untuk yang ternyata salah baca.
        if (onInternet != null && !meragukan) TombolTeks(stringResource(R.string.bantu_baca), Modifier.padding(top = 16.dp).offset(x = (-12).dp), onClick = onInternet)
    }
    PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).padding(horizontal = sisi()))
    KakiLayar {
        Text(
            kurang ?: when {
                ditahan > 0 -> stringResource(R.string.impor_ringkas_tahan, ribuan(porsi), ribuan(ditahan))
                tanpaAngka > 0 -> stringResource(R.string.impor_ringkas_kosong, ribuan(porsi), tanpaAngka)
                else -> stringResource(R.string.impor_ringkas, ribuan(porsi))
            },
            Modifier.fillMaxWidth().goyang(kurang != null && diminta), style = HurufKloply.kecil,
            color = if (kurang != null && diminta) w.sedangTeks else w.teks2, textAlign = TextAlign.Center,
        )
        TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = kurang == null) {
            val ada = cek.semuaRentang().flatMap { jual.bentrok(it, null) }.distinctBy { it.id }
            when {
                kurang != null -> diminta = true
                ada.isEmpty() -> simpan()
                else -> bentrok = ada
            }
        }
    }

    LembarUntuk(cek.foto.takeIf { melihatFoto }) { f ->
        val judul = stringResource(if (cek.asal == AsalImpor.FOTO) R.string.impor_foto_laporan else R.string.impor_pdf_laporan)
        Lembar(judul, null, { melihatFoto = false }) {
            Image(
                remember(f) { f.gambar.asImageBitmap() }, judul, Modifier.padding(top = 16.dp).fillMaxWidth().clip(SudutPilihan),
                contentScale = ContentScale.FillWidth,
            )
        }
    }
    LembarUntuk(dibuka) { b ->
        LembarBarisImpor(b, cek, daftar, onTutup = { dibuka = null })
    }
    LembarUntuk(bentrok.takeIf { it.isNotEmpty() }) { ada ->
        val satu = cek.semuaRentang().singleOrNull()
        if (satu != null) {
            LembarBentrok(
                ada, satu, porsi, onTutup = { bentrok = emptyList() },
                onGanti = { if (bentrok.isNotEmpty()) { bentrok = emptyList(); simpan(ganti = ada) } },
                onTambah = { if (bentrok.isNotEmpty()) { bentrok = emptyList(); simpan(tambahkan = ada.single()) } },
            )
        } else {
            val tersisa = cek.semuaRentang().any { r -> ada.none { it.rentang.bentrok(r) } }
            Lembar(
                stringResource(R.string.jual_bentrok_judul_sebagian), stringResource(R.string.impor_bentrok_ket), { bentrok = emptyList() },
                kaki = {
                    TombolUtama(stringResource(R.string.jual_ganti), Modifier.fillMaxWidth()) { if (bentrok.isNotEmpty()) { bentrok = emptyList(); simpan(ganti = ada) } }
                    if (tersisa) {
                        TombolKedua(stringResource(R.string.impor_lewati), Modifier.fillMaxWidth()) { if (bentrok.isNotEmpty()) { bentrok = emptyList(); simpan(lewati = ada) } }
                    } else {
                        TombolKedua(stringResource(R.string.umum_kembali), Modifier.fillMaxWidth()) { bentrok = emptyList() }
                    }
                },
            ) {
                Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ada.sortedBy { it.rentang.dari }.forEach { BarisPorsi(tanggalRentang(it.rentang), it.porsi) }
                }
            }
        }
    }
}

@Composable
private fun LihatLagi(semua: Int, banyak: Int, onLagi: () -> Unit) {
    if (semua > banyak) {
        TombolKedua(
            stringResource(R.string.catat_lihat_lagi, minOf(SEKALI_TAMPIL, semua - banyak)), Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), onClick = onLagi,
        )
    }
}

/** "41 menu, 12–18 Des. Ketuk baris untuk membetulkan." */
@Composable
private fun ringkasBaca(cek: CekImpor): String {
    val menu = cek.baris.size
    val r = cek.semuaRentang()
    return if (r.isEmpty()) teksBanyak(R.plurals.impor_terbaca, menu)
    else teksBanyak(R.plurals.impor_terbaca_tanggal, menu, tanggalRentang(Rentang(r.minOf { it.dari }, r.maxOf { it.sampai })))
}

/** Tanggal untuk catatan yang tidak menulis tanggalnya. Tidak ditebak, karena salah tanggal membuat selisihnya meleset. */
@Composable
private fun TanggalImpor(cek: CekImpor, hariIni: LocalDate, akhir: LocalDate, diminta: Boolean) {
    val w = Kloply.warna
    var kalender by rememberSaveable { mutableStateOf(false) }
    val pilihan = buildList {
        add(Rentang(hariIni) to stringResource(R.string.catat_hari))
        add(Rentang(hariIni.minusDays(1)) to stringResource(R.string.jual_kemarin))
        // Sebagian barisnya sudah bertanggal: sisanya hanya bisa untuk satu tanggal.
        if (!cek.bertanggal) add(Rentang(akhir.minusDays(6), akhir) to stringResource(R.string.jual_seminggu))
        cek.rentang?.let { r -> if (none { it.first == r }) add(0, r to tanggalRentang(r)) }
    }
    Column(Modifier.padding(top = 20.dp)) {
        Text(
            stringResource(if (cek.bertanggal) R.string.impor_tanggal_sisa else R.string.impor_tanggal), Modifier.goyang(diminta), style = HurufKloply.kecil,
            color = if (diminta) w.sedangTeks else w.teks,
        )
        FlowRow(
            Modifier.padding(top = 4.dp).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            pilihan.forEach { (r, nama) -> ChipPilihan(nama, r == cek.rentang, ringkas = true) { cek.rentang = r } }
            ChipPilihan(stringResource(R.string.rentang_sendiri), false, ringkas = true) { kalender = true }
        }
    }
    LembarUntuk(Unit.takeIf { kalender }) {
        LembarTanggalImpor(cek.rentang ?: Rentang(hariIni), hariIni, !cek.bertanggal, { kalender = false }) { r -> cek.rentang = r; kalender = false }
    }
}

@Composable
private fun LembarTanggalImpor(kini: Rentang, hariIni: LocalDate, bisaRentang: Boolean, onTutup: () -> Unit, onPilih: (Rentang) -> Unit) {
    var dari by remember { mutableStateOf(kini.dari) }
    var sampai by remember { mutableStateOf<LocalDate?>(kini.sampai) }
    val r = Rentang(dari, sampai ?: dari)
    Lembar(
        stringResource(R.string.impor_tanggal), stringResource(if (bisaRentang) R.string.impor_tanggal_ket else R.string.impor_tanggal_satu), onTutup,
        kaki = { TombolUtama(stringResource(R.string.impor_pakai_tanggal), Modifier.fillMaxWidth()) { onPilih(r) } },
    ) {
        Kalender(dari, sampai, hariIni.minusYears(2)..hariIni, onPilih = { t ->
            // Ketukan kedua setelahnya menjadi tanggal akhir; ketukan berikutnya mulai lagi.
            if (bisaRentang && sampai == null && t > dari) sampai = t else { dari = t; sampai = if (bisaRentang) null else t }
        }) { KakiKalender(tanggalRentang(r), if (bisaRentang && sampai == null) stringResource(R.string.impor_tanggal_akhir) else null) }
    }
}

/** Nama di laporan, porsinya, dan masuk ke menu mana. Yang belum cocok langsung bisa dijawab di barisnya. */
@Composable
private fun BarisCek(b: BarisImpor, cek: CekImpor, daftar: DaftarMenu, onBuka: () -> Unit) {
    val w = Kloply.warna
    val umpan = Kloply.umpan
    val menu = b.menuId?.let(daftar::menu)
    val belum = b.putusan == Putusan.BELUM
    // Dengan huruf besar, porsinya pindah ke bawah supaya nama menunya tidak terputus di tengah kata.
    val bertumpuk = hurufBesar()
    val porsi: @Composable () -> Unit = {
        Text(
            if (b.tanpaAngka) "–" else teksPorsi(b.porsi(cek.kembaliDibuat)), style = HurufKloply.angka,
            color = if (belum || b.putusan == Putusan.ABAIKAN) w.teks3 else w.teks,
        )
    }
    Column(Modifier.fillMaxWidth().animateContentSize()) {
        Row(
            Modifier.fillMaxWidth().clickable(onClickLabel = stringResource(R.string.impor_betulkan), role = Role.Button, onClick = onBuka)
                .heightIn(min = 56.dp).padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(b.nama, style = HurufKloply.isi, color = if (b.putusan == Putusan.ABAIKAN) w.teks3 else w.teks)
                val tuju = when (b.putusan) {
                    Putusan.COCOK -> menu?.nama?.takeIf { it != b.nama }?.let { stringResource(R.string.impor_masuk, it) }
                    Putusan.BARU -> stringResource(R.string.impor_jadi_baru)
                    Putusan.ABAIKAN -> stringResource(R.string.impor_diabaikan)
                    Putusan.BELUM -> b.tebakan?.let { stringResource(R.string.impor_mungkin, it.nama) } ?: stringResource(R.string.impor_asing)
                }
                if (tuju != null) Text(tuju, Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = if (belum) w.sedangTeks else w.teks3)
                b.ragu?.takeIf { b.betul == null }?.let { Text(alasanRagu(it, b.isi.first().jumlah), Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.sedangTeks) }
                b.isi.firstOrNull { it.catatan.isNotEmpty() }?.takeIf { b.betul == null }?.let {
                    Text(stringResource(R.string.impor_kurung, it.catatan), Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.sedangTeks)
                }
                if (b.angkaRagu && b.asal.isNotEmpty() && cek.foto == null) Text(stringResource(R.string.bantu_tertulis, b.asal), Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks2)
                if (bertumpuk) porsi()
            }
            if (!bertumpuk) porsi()
        }
        if (b.angkaRagu && b.putusan != Putusan.ABAIKAN) PotonganFoto(cek.foto, b, Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp))
        if (belum) {
            // Mengubah di kiri, mengiyakan di kanan (butir 86).
            val kiri = stringResource(if (b.tebakan == null) R.string.impor_pilih_menu else R.string.impor_pilih_lain)
            val hanyaPilih = b.tebakan == null && LokalKepala.current
            val kanan = stringResource(if (b.tebakan == null) R.string.impor_menu_baru else R.string.impor_ya_cocok)
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TombolPilihan(kiri, Modifier.weight(1f), HurufKloply.kecil, onClick = onBuka)
                if (!hanyaPilih) TombolPilihan(kanan, Modifier.weight(1f), HurufKloply.kecil) {
                    umpan(Bunyi.SIMPAN)
                    b.tebakan?.let(b::cocok) ?: b.baru()
                }
            }
        } else if (b.angkaRagu && b.putusan != Putusan.ABAIKAN) {
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TombolPilihan(stringResource(if (b.tanpaAngka) R.string.impor_isi_angka else R.string.impor_betulkan), Modifier.weight(1f), HurufKloply.kecil, onClick = onBuka)
                if (!b.tanpaAngka) TombolPilihan(stringResource(R.string.impor_sudah_benar), Modifier.weight(1f), HurufKloply.kecil) {
                    umpan(Bunyi.SIMPAN)
                    b.betul = b.porsi(cek.kembaliDibuat)
                }
            }
        }
    }
}

/** Potongan foto dari baris ini, supaya angkanya bisa dibandingkan tanpa membuka fotonya. */
@Composable
private fun PotonganFoto(foto: FotoBaca?, b: BarisImpor, modifier: Modifier = Modifier) {
    val letak = b.letak
    if (foto == null || letak == null) return
    Image(
        remember(foto, letak) { foto.potongan(letak).asImageBitmap() }, stringResource(R.string.impor_foto_potongan, b.nama), modifier.fillMaxWidth().clip(SudutPilihan),
        contentScale = ContentScale.FillWidth,
    )
}

@Composable
internal fun alasanRagu(r: Ragu, dipakai: Long): String = when (r) {
    is Ragu.Rupiah -> stringResource(R.string.impor_ragu_rupiah, angka(r.angka))
    Ragu.Besar -> stringResource(R.string.impor_ragu_besar)
    is Ragu.DuaAngka -> stringResource(R.string.impor_ragu_dua, ribuan(r.dipakai))
    is Ragu.Dibulatkan -> stringResource(R.string.impor_ragu_bulat, angka(r.tertulis), ribuan(dipakai))
    Ragu.Dijumlahkan -> stringResource(R.string.impor_ragu_jumlah, ribuan(dipakai))
    Ragu.KurangJelas -> stringResource(R.string.impor_ragu_samar)
    Ragu.TakTerbaca -> stringResource(R.string.impor_ragu_kosong)
    Ragu.TakCocok -> stringResource(R.string.bantu_beda)
}

/** Semua pilihan untuk satu nama: menu yang mana, menu baru, atau bukan menu; dan jumlahnya bila bisa dibetulkan. */
@Composable
private fun LembarBarisImpor(b: BarisImpor, cek: CekImpor, daftar: DaftarMenu, onTutup: () -> Unit) {
    val porsi = b.porsi(cek.kembaliDibuat)
    var teks by remember(b) { mutableStateOf(if (b.tanpaAngka) "" else ribuan(porsi)) }
    val jumlah = bacaAngka(teks)?.takeIf { it >= 0 && it % 1 == 0.0 && it < 1e9 }?.toLong()
    LembarPilihMenu(
        b.nama, if (b.tanpaAngka) stringResource(R.string.impor_ragu_kosong) else stringResource(R.string.impor_di_laporan, ribuan(porsi)), b.menuId?.let(daftar::menu) ?: b.tebakan.takeIf { b.putusan == Putusan.BELUM },
        b.putusan, daftar, onTutup,
        kurang = if (jumlah == null) stringResource(R.string.jual_isi_bulat) else null,
        atas = {
            PotonganFoto(cek.foto, b, Modifier.padding(top = 16.dp))
            if (b.bisaDibetulkan) {
                Text(stringResource(R.string.impor_jumlah), Modifier.padding(top = 20.dp), style = HurufKloply.kecil, color = Kloply.warna.teks)
                IsianLangkah(
                    teks, { teks = it }, stringResource(R.string.jual_terjual, b.nama), "porsi",
                    stringResource(R.string.resep_kurangi, b.nama), stringResource(R.string.resep_tambahkan, b.nama),
                    { arah -> teks = ribuan(((jumlah ?: 0) + arah).coerceAtLeast(0)) }, Modifier.padding(top = 8.dp), bisaKurang = (jumlah ?: 0) > 0,
                    papan = KeyboardType.Number, terakhir = true,
                )
            }
        },
    ) { putusan, menu ->
        if (b.bisaDibetulkan && jumlah != null && (jumlah != porsi || b.angkaRagu)) b.betul = jumlah
        when (putusan) {
            Putusan.COCOK -> menu?.let(b::cocok)
            Putusan.BARU -> b.baru()
            Putusan.ABAIKAN -> b.abaikan()
            Putusan.BELUM -> Unit
        }
        onTutup()
    }
}

/** Dipakai saat memasukkan penjualan dan saat mencocokkan nama yang tertinggal. */
@Composable
internal fun LembarPilihMenu(
    nama: String,
    keterangan: String,
    awal: Menu?,
    putusanAwal: Putusan,
    daftar: DaftarMenu,
    onTutup: () -> Unit,
    kurang: String? = null,
    atas: @Composable ColumnScope.() -> Unit = {},
    onPilih: (Putusan, Menu?) -> Unit,
) {
    val umpan = Kloply.umpan
    var putusan by remember(nama) { mutableStateOf(if (putusanAwal == Putusan.BELUM && awal != null) Putusan.COCOK else putusanAwal) }
    var menu by remember(nama) { mutableStateOf(awal?.id) }
    var diminta by remember(nama) { mutableStateOf(false) }
    val terpilih = menu?.let(daftar::menu)
    val belum = kurang ?: if (putusan == Putusan.BELUM || putusan == Putusan.COCOK && terpilih == null) stringResource(R.string.impor_kurang_menu) else null
    Lembar(
        nama, keterangan, onTutup,
        kaki = {
            Kurangnya(belum, diminta)
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = belum == null) {
                if (belum != null) diminta = true
                else { umpan(Bunyi.SIMPAN); onPilih(putusan, terpilih.takeIf { putusan == Putusan.COCOK }) }
            }
        },
    ) {
        atas()
        // Menu baru dan nama yang diabaikan berlaku untuk semua cabang, jadi diputuskan pemilik.
        if (!LokalKepala.current) Column(Modifier.padding(top = 20.dp).fillMaxWidth().selectableGroup()) {
            BarisPutusan(stringResource(R.string.impor_menu_baru), stringResource(R.string.impor_menu_baru_ket), putusan == Putusan.BARU) { putusan = Putusan.BARU }
            BarisPutusan(stringResource(R.string.impor_bukan_menu), stringResource(R.string.impor_bukan_menu_ket), putusan == Putusan.ABAIKAN) { putusan = Putusan.ABAIKAN }
        }
        if (daftar.menu.isNotEmpty()) {
            JudulIsian(stringResource(if (LokalKepala.current) R.string.kepala_pilih_menu else R.string.impor_atau_menu))
            PilihanCari(daftar.menu.map { it.nama }, terpilih?.nama?.takeIf { putusan == Putusan.COCOK }, { n ->
                menu = daftar.menu.first { it.nama == n }.id
                putusan = Putusan.COCOK
            })
        }
    }
}

@Composable
private fun BarisPutusan(nama: String, keterangan: String, aktif: Boolean, onPilih: () -> Unit) {
    val w = Kloply.warna
    Row(
        Modifier.fillMaxWidth().selectable(aktif, role = Role.RadioButton, onClick = onPilih).heightIn(min = 60.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(nama, style = HurufKloply.isi, color = w.teks)
            Text(keterangan, style = HurufKloply.keterangan, color = w.teks3)
        }
        Bulatan(aktif)
    }
}

/** Nama di laporan kasir yang tersimpan tetapi belum masuk ke menu mana pun, dari yang paling laris. */
@Composable
fun LembarPerluCocok(
    usaha: Usaha,
    /** Cara mengembalikan setiap nama yang dijawab, dari yang pertama. */
    onTutup: (List<() -> Unit>) -> Unit,
) {
    val w = Kloply.warna
    val daftar = usaha.daftar
    val perlu = usaha.jual.perluCocok
    var dibuka by remember { mutableStateOf<String?>(null) }
    // Setelah nama terakhir dijawab, lembarnya menutup sendiri.
    val dijawab = remember { ArrayList<() -> Unit>() }
    LaunchedEffect(perlu.isEmpty()) { if (perlu.isEmpty()) onTutup(dijawab) }
    Lembar(stringResource(R.string.impor_perlu), stringResource(R.string.impor_tertinggal_ket), { onTutup(dijawab) }, kaki = {}) {
        Column(Modifier.padding(top = 12.dp)) {
            perlu.forEach { p ->
                key(p.nama) {
                    Row(
                        Modifier.fillMaxWidth().clickable(role = Role.Button) { dibuka = p.nama }.heightIn(min = 56.dp).padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(p.nama, style = HurufKloply.isi, color = w.teks)
                            Text(teksPorsi(p.jumlah), Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3)
                        }
                        Panah()
                    }
                }
            }
        }
    }
    LembarUntuk(dibuka) { nama ->
        val p = remember(nama) { perlu.find { it.nama == nama } }
        LembarPilihMenu(
            nama, stringResource(R.string.impor_di_laporan, ribuan(p?.jumlah ?: 0)), remember(nama) { usaha.tebakan(nama) }, Putusan.BELUM, daftar, { dibuka = null },
        ) { putusan, menu ->
            if (dibuka == nama) {
                dibuka = null
                dijawab += usaha.cocokkan(nama, putusan, menu)
            }
        }
    }
}
