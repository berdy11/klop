package app.kloply.tema

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.R
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.bacaRupiah
import app.kloply.mesin.rupiah
import app.kloply.mesin.satuanTampil
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

private val SudutIsian = RoundedCornerShape(16.dp)

/**
 * Tekan lama mengulang [aksi], makin lama makin cepat: jeda 400 sampai 80 ms (02_motion_interaksi.md) [D]. Hasilnya dipakai sebagai
 * onClick di tombol yang memakai [sumber] yang sama, supaya jari yang diangkat setelah menahan tidak menambah satu langkah lagi.
 */
@Composable
internal fun tekanLama(sumber: InteractionSource, aktif: Boolean, onDitahan: () -> Unit = {}, aksi: () -> Unit): () -> Unit {
    val kini by rememberUpdatedState(aksi)
    val bisa by rememberUpdatedState(aktif)
    val ditahan by rememberUpdatedState(onDitahan)
    val getar = LocalHapticFeedback.current
    // Mengikuti setelan "lama menyentuh" di HP, untuk yang tangannya kurang stabil.
    val tunggu = LocalViewConfiguration.current.longPressTimeoutMillis
    val mengulang = remember { booleanArrayOf(false) }
    LaunchedEffect(sumber, tunggu) {
        sumber.interactions.collectLatest { sentuh ->
            // Batal berarti jarinya keluar atau tombolnya mati, jadi tidak ada ketukan akhir yang perlu diabaikan.
            if (sentuh is PressInteraction.Cancel) mengulang[0] = false
            if (sentuh !is PressInteraction.Press) return@collectLatest
            mengulang[0] = false
            delay(tunggu)
            var jeda = JEDA_AWAL
            while (bisa) {
                if (!mengulang[0]) ditahan()
                mengulang[0] = true
                kini()
                getar.detik()
                delay(jeda.toLong())
                jeda = maxOf(JEDA_AKHIR, jeda * 0.75f)
            }
        }
    }
    return {
        if (!mengulang[0]) {
            getar.detik()
            kini()
        }
        mengulang[0] = false
    }
}

/** Satu langkah atau satu pilihan berganti. */
internal fun HapticFeedback.detik() = performHapticFeedback(HapticFeedbackType.SegmentTick)

private const val JEDA_AWAL = 400f
private const val JEDA_AKHIR = 80f

/** [ulang]: tekan lama mengulang, untuk + dan −. [onDitahan] dipanggil sekali saat pengulangannya mulai. */
@Composable
fun TombolBulat(ikon: Int, nama: String, aktif: Boolean, ulang: Boolean = false, onDitahan: () -> Unit = {}, onClick: () -> Unit) {
    val w = Kloply.warna
    val getar = LocalHapticFeedback.current
    val sumber = remember { MutableInteractionSource() }
    val aksi = if (ulang) tekanLama(sumber, aktif, onDitahan, onClick) else ({ getar.detik(); onClick() })
    Box(
        Modifier
            .size(56.dp)
            .alpha(if (aktif) 1f else 0.45f)
            .clip(CircleShape)
            .background(w.kartu)
            .border(1.dp, w.garisIsian, CircleShape)
            .clickable(sumber, LocalIndication.current, enabled = aktif, role = Role.Button, onClick = aksi),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(ikon), nama, Modifier.size(24.dp), tint = w.teks) }
}

/**
 * Jumlah di dalam lembar: selalu bisa diketik (butir 72), "+" dan "−" untuk koreksi kecil.
 * ¼ ½ ¾ dan "Utuh" menambah, sama dengan di Hitung stok (keputusan pemilik, 25 Des 2026).
 */
@Composable
fun PengaturJumlah(teks: String, satuan: String, onUbah: (String) -> Unit, modifier: Modifier = Modifier) {
    val w = Kloply.warna
    val nilai = bacaAngka(teks)?.takeIf { it > 0 }
    val nama = stringResource(R.string.catat_jumlah)
    var fokus by remember { mutableStateOf(false) }
    var isian by remember { mutableStateOf(TextFieldValue(teks)) }
    if (isian.text != teks) isian = TextFieldValue(teks, TextRange(teks.length))
    LaunchedEffect(fokus) { if (fokus) isian = isian.copy(selection = TextRange(0, isian.text.length)) }
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TombolBulat(R.drawable.ic_kurang, stringResource(R.string.isi_kurang), nilai != null && nilai > 1, ulang = true) {
                if (nilai != null) onUbah(angka(nilai - 1))
            }
            BasicTextField(
                isian, { isian = it; if (it.text != teks) onUbah(it.text) },
                Modifier.weight(1f).onFocusChanged { fokus = it.isFocused }.semantics { contentDescription = nama }
                    .background(w.kartu, SudutIsian)
                    .border(if (fokus) 2.dp else 1.dp, if (fokus) w.aksen else w.garisIsian, SudutIsian),
                textStyle = HurufKloply.angkaIsian.copy(color = w.teks, textAlign = TextAlign.Center),
                singleLine = true, cursorBrush = SolidColor(w.aksen),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                decorationBox = { isi ->
                    Column(
                        Modifier.heightIn(min = 60.dp).padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        isi()
                        if (satuan.isNotEmpty()) {
                            Text(satuanTampil(satuan, nilai ?: 0.0), Modifier.clearAndSetSemantics {}, style = HurufKloply.kecil, color = w.teks2, maxLines = 1)
                        }
                    }
                },
            )
            TombolBulat(R.drawable.ic_tambah, stringResource(R.string.isi_tambah), true, ulang = true) { onUbah(angka((nilai ?: 0.0) + 1)) }
        }
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                Triple("¼", 0.25, R.string.isi_seperempat), Triple("½", 0.5, R.string.isi_setengah),
                Triple("¾", 0.75, R.string.isi_tigaperempat), Triple(stringResource(R.string.isi_utuh), 1.0, R.string.isi_tambah),
            ).forEach { (tulisan, bagian, bacaan) ->
                val dibaca = stringResource(bacaan)
                TombolPilihan(tulisan, Modifier.weight(lebarPecahan(tulisan)).semantics { contentDescription = dibaca }, HurufKloply.pecahan) { onUbah(angka((nilai ?: 0.0) + bagian)) }
            }
        }
    }
}

/** "Utuh" mendapat tempat lebih lebar di huruf besar, supaya tidak pecah di tengah kata (butir 66). */
@Composable
internal fun lebarPecahan(tulisan: String): Float = if (tulisan.length > 1 && LocalDensity.current.fontScale > 1.3f) 2f else 1f

/** Pilihan yang turun utuh ke baris berikutnya, tidak pernah pecah di tengah kata (butir 66). */
@Composable
fun PilihanTunggal(pilihan: List<String>, terpilih: String?, onPilih: (String) -> Unit, modifier: Modifier = Modifier, tulisan: (String) -> String = { it }) {
    FlowRow(
        modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        pilihan.forEach { p -> ChipPilihan(tulisan(p), p == terpilih) { onPilih(p) } }
    }
}

/**
 * Pilihan satuan, dengan "Satuan lain" untuk menulis sendiri. [terpilih] "" berarti sedang menulis dan belum ada isinya.
 * Yang ditulis dibakukan pemakainya lewat satuanBaku.
 */
@Composable
fun PilihanSatuan(
    pilihan: List<String>,
    terpilih: String?,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    lain: String = stringResource(R.string.satuan_lain),
    namaLain: String = stringResource(R.string.satuan_nama),
    contohLain: String = stringResource(R.string.satuan_contoh),
) {
    var menulis by rememberSaveable { mutableStateOf(terpilih != null && terpilih !in pilihan) }
    val fokus = remember { FocusRequester() }
    var baruDibuka by remember { mutableStateOf(false) }
    Column(modifier) {
        PilihanTunggal(pilihan + lain, if (menulis) lain else terpilih, { p ->
            if (p == lain) { if (!menulis) { menulis = true; baruDibuka = true; onPilih("") } } else { menulis = false; onPilih(p) }
        }, tulisan = { satuanTampil(it) })
        if (menulis) {
            LaunchedEffect(Unit) { if (baruDibuka) fokus.requestFocus() }
            IsianTeks(
                namaLain, contohLain, terpilih.orEmpty(), { onPilih(it.take(PANJANG_SATUAN)) },
                KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false, imeAction = ImeAction.Done),
                Modifier.padding(top = 12.dp).focusRequester(fokus),
            )
        }
    }
}

private const val PANJANG_SATUAN = 16

@Composable
fun ChipPilihan(
    teks: String,
    aktif: Boolean,
    /** Untuk saringan sebaris: bentuknya 36 dp, bidang sentuhnya tetap 48 dp. */
    ringkas: Boolean = false,
    onPilih: () -> Unit,
) {
    val w = Kloply.warna
    val getar = LocalHapticFeedback.current
    val rupa = Modifier.clip(SudutPilihan).background(if (aktif) w.aksenPucat else w.kartu)
        .border(1.dp, if (aktif) w.aksen.copy(alpha = 0.22f) else w.garis, SudutPilihan)
    val sentuh = Modifier.selectable(aktif, role = Role.RadioButton) { getar.detik(); onPilih() }.heightIn(min = 48.dp)
    Box(
        if (ringkas) sentuh.padding(vertical = 6.dp).then(rupa).heightIn(min = 36.dp).padding(horizontal = 14.dp, vertical = 4.dp)
        else rupa.then(sentuh).padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Text(teks, style = if (aktif) HurufKloply.label else HurufKloply.kecil, color = if (aktif) w.teksAksen else w.teks2) }
}

/** Pilihan panjang: delapan dulu [D], sisanya lewat kolom cari (butir 87). [akhir] selalu terlihat, misalnya "Lainnya". */
@Composable
fun PilihanCari(
    pilihan: List<String>,
    terpilih: String?,
    onPilih: (String) -> Unit,
    akhir: String? = null,
    cari: Boolean = true,
) {
    var kunci by rememberSaveable { mutableStateOf("") }
    val cocok = pilihan.filter { it.contains(kunci.trim(), ignoreCase = true) }
    val tampil = (cocok.take(8) + listOfNotNull(terpilih?.takeIf { it in pilihan })).distinct() + listOfNotNull(akhir)
    if (cari && pilihan.size > 8) {
        IsianTeks(
            stringResource(R.string.umum_cari), stringResource(R.string.umum_cari_contoh), kunci, { kunci = it },
            KeyboardOptions(imeAction = ImeAction.Search), Modifier.padding(bottom = 12.dp),
        )
    }
    PilihanTunggal(tampil, terpilih, onPilih)
    if (cocok.size > 8) {
        Text(
            stringResource(R.string.umum_masih_ada, cocok.size - 8), Modifier.padding(top = 8.dp),
            style = HurufKloply.keterangan, color = Kloply.warna.teks3,
        )
    }
}

@Composable
fun IsianTeks(
    label: String,
    contoh: String,
    teks: String,
    onUbah: (String) -> Unit,
    papanKetik: KeyboardOptions,
    modifier: Modifier,
    /** Dibacakan pembaca layar bila [label] saja belum jelas. */
    namaBaca: String = label,
    /** Untuk isi otomatis dari HP, misalnya email. */
    jenisIsi: ContentType? = null,
) {
    val w = Kloply.warna
    var fokus by remember { mutableStateOf(false) }
    var isian by remember { mutableStateOf(TextFieldValue(teks)) }
    if (isian.text != teks) isian = isian.copy(text = teks)
    // Jumlah: isi lama terpilih saat disentuh, jadi angka baru langsung menggantikannya (butir 72). Tulisan biasa tidak.
    val jumlah = papanKetik.keyboardType == KeyboardType.Decimal || papanKetik.keyboardType == KeyboardType.Number
    LaunchedEffect(fokus) { if (fokus && jumlah) isian = isian.copy(selection = TextRange(0, isian.text.length)) }
    Column(modifier) {
        Text(label, Modifier.clearAndSetSemantics {}, style = HurufKloply.kecil, color = w.teks2)
        BasicTextField(
            isian,
            { baru ->
                val berubah = baru.text != isian.text
                isian = baru
                if (berubah) onUbah(baru.text)
            },
            Modifier.onFocusChanged { fokus = it.isFocused }.kotakIsian(fokus).semantics {
                contentDescription = namaBaca
                if (jenisIsi != null) contentType = jenisIsi
            },
            textStyle = HurufKloply.isi.copy(color = w.teks), singleLine = true, cursorBrush = SolidColor(w.aksen), keyboardOptions = papanKetik,
            decorationBox = { IsiKotak(contoh.takeIf { teks.isEmpty() }, it) },
        )
    }
}

/** Isian beberapa baris, misalnya rekap yang disalin dari WhatsApp. */
@Composable
fun IsianCatatan(label: String, contoh: String, teks: String, onUbah: (String) -> Unit, modifier: Modifier, baris: Int = 5) {
    val w = Kloply.warna
    var fokus by remember { mutableStateOf(false) }
    Column(modifier) {
        Text(label, Modifier.clearAndSetSemantics {}, style = HurufKloply.kecil, color = w.teks2)
        BasicTextField(
            teks, onUbah, Modifier.onFocusChanged { fokus = it.isFocused }.kotakIsian(fokus).semantics { contentDescription = label },
            textStyle = HurufKloply.isi.copy(color = w.teks), cursorBrush = SolidColor(w.aksen), minLines = baris,
            decorationBox = { isi ->
                Box(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    if (teks.isEmpty()) Text(contoh, Modifier.clearAndSetSemantics {}, style = HurufKloply.isi, color = w.teks3)
                    isi()
                }
            },
        )
    }
}

/**
 * Isian harga: mengetik 3000 langsung tertulis "Rp3.000" (keputusan pemilik, 24 Des 2026). Yang dikirim ke [onUbah] hanya
 * angkanya. "38rb" atau "Rp38.000" yang ditempel ikut dibaca.
 */
@Composable
fun IsianUang(
    label: String,
    contoh: String,
    teks: String,
    onUbah: (String) -> Unit,
    modifier: Modifier,
    namaBaca: String = label,
    terakhir: Boolean = true,
) {
    val w = Kloply.warna
    val angka = angkaUang(teks)
    var fokus by remember { mutableStateOf(false) }
    var isian by remember { mutableStateOf(TextFieldValue(angka, TextRange(angka.length))) }
    if (isian.text != angka) isian = TextFieldValue(angka, TextRange(angka.length))
    // Tanpa ini, mengetik 85000 di atas Rp60.000 menjadi Rp6.000.085.000 (butir 72).
    LaunchedEffect(fokus) { if (fokus) isian = isian.copy(selection = TextRange(0, isian.text.length)) }
    Column(modifier) {
        Text(label, Modifier.clearAndSetSemantics {}, style = HurufKloply.kecil, color = w.teks2)
        BasicTextField(
            isian,
            { baru ->
                val bersih = angkaUang(baru.text)
                // Kursornya tetap di depan angka yang sama.
                val sisa = baru.text.substring(baru.selection.end).count { it in '0'..'9' }
                isian = if (bersih == baru.text) baru else TextFieldValue(bersih, TextRange((bersih.length - sisa).coerceAtLeast(0)))
                if (bersih != angka) onUbah(bersih)
            },
            Modifier.onFocusChanged { fokus = it.isFocused }.kotakIsian(fokus).semantics { contentDescription = namaBaca },
            textStyle = HurufKloply.isi.copy(color = w.teks), singleLine = true, cursorBrush = SolidColor(w.aksen),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = if (terakhir) ImeAction.Done else ImeAction.Next),
            visualTransformation = BentukRupiah,
            decorationBox = { IsiKotak(contoh.takeIf { angka.isEmpty() }, it) },
        )
    }
}

/** Angkanya saja, paling banyak sebelas, tanpa nol di depan. */
internal fun angkaUang(teks: String): String {
    val angka = if (teks.all { it in '0'..'9' }) teks else bacaRupiah(teks)?.toString() ?: teks.filter { it in '0'..'9' }
    return angka.trimStart('0').ifEmpty { angka.take(1) }.take(11)
}

/** Menulis "Rp" dan titik ribuan di layar tanpa mengubah angka yang diketik. */
internal object BentukRupiah : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val nilai = text.text.toLongOrNull() ?: return TransformedText(text, OffsetMapping.Identity)
        val hasil = rupiah(nilai)
        val letak = hasil.indices.filter { hasil[it] in '0'..'9' }
        // Angka yang tertulis harus sebanyak yang diketik; kalau tidak, letak kursornya meleset.
        if (letak.size != text.length) return TransformedText(text, OffsetMapping.Identity)
        return TransformedText(
            AnnotatedString(hasil),
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int) = if (offset <= 0) letak.first() else letak[minOf(offset, letak.size) - 1] + 1
                override fun transformedToOriginal(offset: Int) = letak.count { it < offset }
            },
        )
    }
}

@Composable
private fun Modifier.kotakIsian(fokus: Boolean): Modifier {
    val w = Kloply.warna
    return padding(top = 8.dp).fillMaxWidth().background(w.kartu, SudutLangkah)
        .border(if (fokus) 2.dp else 1.dp, if (fokus) w.aksen else w.garisIsian, SudutLangkah)
}

@Composable
private fun IsiKotak(/** Null bila sudah ada isinya. */ contoh: String?, isi: @Composable () -> Unit) =
    Box(Modifier.heightIn(min = 52.dp).padding(horizontal = 16.dp, vertical = 10.dp), contentAlignment = Alignment.CenterStart) {
        if (contoh != null) Text(contoh, Modifier.clearAndSetSemantics {}, style = HurufKloply.isi, color = Kloply.warna.teks3)
        isi()
    }

/** Terlihat seperti isian, tetapi isinya dipilih di lembar yang dibuka [onBuka]. */
@Composable
fun IsianPilih(label: String, contoh: String, nilai: String?, onBuka: () -> Unit, modifier: Modifier) {
    val w = Kloply.warna
    val bentuk = RoundedCornerShape(12.dp)
    Column(modifier) {
        Text(label, Modifier.clearAndSetSemantics {}, style = HurufKloply.kecil, color = w.teks2)
        Row(
            Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .clip(bentuk)
                .background(w.kartu)
                .border(1.dp, w.garisIsian, bentuk)
                .clickable(role = Role.Button, onClick = onBuka)
                .semantics { contentDescription = label; stateDescription = nilai ?: contoh }
                .heightIn(min = 52.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(nilai ?: contoh, Modifier.weight(1f), style = HurufKloply.isi, color = if (nilai == null) w.teks3 else w.teks)
            Panah()
        }
    }
}

/** Kolom angka yang bisa diketik, dengan − dan + untuk koreksi kecil. Tanpa [satuan] ukurannya dipadatkan. */
@Composable
fun IsianLangkah(
    teks: String,
    onUbah: (String) -> Unit,
    nama: String,
    satuan: String?,
    kurangi: String,
    tambahkan: String,
    onGeser: (Int) -> Unit,
    modifier: Modifier = Modifier,
    bisaKurang: Boolean = true,
    papan: KeyboardType = KeyboardType.Decimal,
    terakhir: Boolean = false,
) {
    val w = Kloply.warna
    var isian by remember { mutableStateOf(TextFieldValue(teks)) }
    if (isian.text != teks) isian = TextFieldValue(teks, TextRange(teks.length))
    var fokus by remember { mutableStateOf(false) }
    // Huruf besar: satuannya di bawah angka, supaya "1.000" tidak terpotong menjadi "1.00".
    val tumpuk = satuan != null && hurufBesar()
    val tulisanSatuan = satuan?.let { satuanTampil(it, bacaAngka(teks) ?: 0.0) }.orEmpty()
    val tengah = satuan == null || tumpuk
    LaunchedEffect(fokus) { if (fokus) isian = isian.copy(selection = TextRange(0, isian.text.length)) }
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (satuan == null) 0.dp else 4.dp)) {
        TombolIkon(R.drawable.ic_kurang, kurangi, aktif = bisaKurang, ulang = true) { onGeser(-1) }
        BasicTextField(
            isian,
            {
                val berubah = it.text != isian.text
                isian = it
                if (berubah) onUbah(it.text)
            },
            Modifier.weight(1f).onFocusChanged { fokus = it.isFocused }.semantics { contentDescription = nama }
                .background(w.kartu, SudutLangkah)
                .border(if (fokus) 2.dp else 1.dp, if (fokus) w.aksen else w.garisIsian, SudutLangkah),
            textStyle = HurufKloply.angka.copy(color = w.teks, textAlign = if (tengah) TextAlign.Center else TextAlign.End),
            singleLine = true, cursorBrush = SolidColor(w.aksen),
            keyboardOptions = KeyboardOptions(keyboardType = papan, imeAction = if (terakhir) ImeAction.Done else ImeAction.Next),
            decorationBox = { kotak ->
                if (tumpuk) Column(
                    Modifier.heightIn(min = 48.dp).padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isian.text.isEmpty()) Text("–", Modifier.clearAndSetSemantics {}, style = HurufKloply.angka, color = w.teks3)
                        kotak()
                    }
                    Text(tulisanSatuan, Modifier.clearAndSetSemantics {}, style = HurufKloply.kecil, color = w.teks2, maxLines = 1)
                } else Row(
                    Modifier.heightIn(min = 48.dp).padding(horizontal = if (satuan == null) 6.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(Modifier.weight(1f), contentAlignment = if (satuan == null) Alignment.Center else Alignment.CenterEnd) {
                        if (isian.text.isEmpty()) Text("–", Modifier.clearAndSetSemantics {}, style = HurufKloply.angka, color = w.teks3)
                        kotak()
                    }
                    if (satuan != null) {
                        Text(tulisanSatuan, Modifier.weight(1f).clearAndSetSemantics {}, style = HurufKloply.kecil, color = w.teks2, maxLines = 1)
                    }
                }
            },
        )
        TombolIkon(R.drawable.ic_tambah, tambahkan, ulang = true) { onGeser(1) }
    }
}

private val SudutLangkah = RoundedCornerShape(12.dp)
