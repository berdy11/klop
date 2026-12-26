package app.kloply.layar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.kloply.BahanHitung
import app.kloply.HitunganStok
import app.kloply.R
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.jumlah
import app.kloply.mesin.pecahan
import app.kloply.mesin.perluDicek
import app.kloply.mesin.satuanTampil
import app.kloply.mesin.terlaluBanyak
import app.kloply.mesin.terlaluSedikit
import app.kloply.tema.BilahSub
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianTeks
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarBila
import app.kloply.tema.Panah
import app.kloply.tema.PesanBawah
import app.kloply.tema.TombolBulat
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolPilihan
import app.kloply.tema.TombolUtama
import app.kloply.tema.geserMaju
import app.kloply.tema.hurufBesar
import app.kloply.tema.lebarPecahan
import app.kloply.tema.searahBaca
import app.kloply.tema.sisi
import kotlin.math.sign
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal fun jumlahKemasan(x: Double, b: BahanHitung) = jumlah(x, b.kemasan)

/** Ketukan + sebelum diberi tahu bahwa tombolnya bisa ditahan [D]. */
private const val KETUKAN_BANYAK = 5

/** Dalam milidetik [D]. */
private const val JEDA_TANYA = 700L

/**
 * Satu bahan per layar. Nama di atas, alat hitungnya di bawah dekat tombol Lanjut supaya selesai dengan satu jempol
 * (butir 86). Setiap angka langsung tersimpan.
 */
@Composable
fun LayarIsiHitung(
    hitungan: HitunganStok,
    posisi: Int,
    /** Datang dari daftar kirim untuk membetulkan satu bahan. */
    membetulkan: Boolean,
    pesan: SnackbarHostState,
    onPindah: (Int) -> Unit,
    onSelesai: () -> Unit,
    onTutup: () -> Unit,
    /** Nama cabang yang sedang dihitung, supaya tidak salah tempat. Null bila usahanya hanya punya satu. */
    cabang: String? = null,
) {
    val w = Kloply.warna
    val b = hitungan.bahan[posisi]
    val nilai = hitungan[b]
    val samping = sisi()
    val lingkup = rememberCoroutineScope()
    val fokus = LocalFocusManager.current
    val terakhir = posisi == hitungan.bahan.lastIndex

    // Naik setiap kali angkanya diubah dari luar isian, supaya teks isian ikut diperbarui.
    var versi by remember { mutableIntStateOf(0) }
    var isian by remember(posisi, versi) { mutableStateOf(TextFieldValue(nilai?.let { angka(it) }.orEmpty())) }
    var salah by remember(posisi, versi) { mutableStateOf(false) }
    var catatan by remember(posisi) { mutableStateOf<String?>(null) }
    var daftar by rememberSaveable { mutableStateOf(false) }
    var tempatLain by rememberSaveable { mutableStateOf(false) }
    // Mengetuk + berkali-kali: diberi tahu sekali bahwa tombolnya bisa ditahan (desain/04_perilaku_pengguna.md).
    var ketukan by remember(posisi) { mutableIntStateOf(0) }
    var pernahDitahan by rememberSaveable { mutableStateOf(false) }

    fun ubah(bahan: BahanHitung, x: Double?) {
        hitungan[bahan] = x
        catatan = null
        versi++
    }

    fun lanjut() {
        if (isian.text.isNotBlank() && bacaAngka(isian.text) == null) {
            salah = true
            return
        }
        when {
            membetulkan || terakhir -> { fokus.clearFocus(); onSelesai() }
            else -> onPindah(posisi + 1)
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_tutup, stringResource(R.string.isi_tutup), onTutup) {
            val namaDaftar = stringResource(R.string.isi_pilih)
            Column(
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = !membetulkan, onClickLabel = namaDaftar, role = Role.Button) { fokus.clearFocus(); daftar = true }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.isi_dari, posisi + 1, hitungan.total), style = HurufKloply.label, color = w.teks)
                    if (!membetulkan) Panah(putar = 90f, warna = w.teks2)
                }
                val tempat = listOfNotNull(cabang?.let { stringResource(R.string.cabang_di, it) }, b.tempat).joinToString("\u00A0· ")
                // Salah cabang berarti salah semua angka, jadi namanya tidak memakai huruf terkecil.
                if (tempat.isNotEmpty()) Text(tempat, style = if (cabang != null) HurufKloply.kecil else HurufKloply.keterangan, color = if (cabang != null) w.teks2 else w.teks3)
            }
        }
        Kemajuan((posisi + 1f) / hitungan.total, Modifier.padding(horizontal = samping))
        Box(Modifier.weight(1f)) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(start = samping, end = samping, top = 24.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    NamaBahan(hitungan, posisi)
                    Column(Modifier.fillMaxWidth().padding(top = 24.dp)) {
                        val tahan = ketukan >= KETUKAN_BANYAK && !pernahDitahan && nilai != null && nilai % 1 == 0.0
                        Petunjuk(b, nilai, salah, catatan ?: if (tahan) stringResource(R.string.isi_tahan) else null)
                        Row(
                            Modifier.fillMaxWidth().padding(top = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TombolBulat(
                                R.drawable.ic_kurang, stringResource(R.string.isi_kurang), nilai != null && nilai > 0,
                                ulang = true, onDitahan = { pernahDitahan = true },
                            ) { ubah(b, (hitungan[b] ?: 0.0) - 1) }
                            IsianJumlah(
                                b, nilai, isian,
                                onUbah = {
                                    if (it.text != isian.text) {
                                        salah = false
                                        catatan = null
                                        // Bukan angka berarti belum dihitung, bukan angka yang lama (butir 72).
                                        hitungan[b] = bacaAngka(it.text)
                                    }
                                    isian = it
                                },
                                aksi = if (membetulkan || terakhir) ImeAction.Done else ImeAction.Next,
                                onAksi = ::lanjut,
                                Modifier.weight(1f),
                            )
                            TombolBulat(
                                R.drawable.ic_tambah, stringResource(R.string.isi_tambah), true, ulang = true, onDitahan = { pernahDitahan = true },
                            ) {
                                ubah(b, (hitungan[b] ?: 0.0) + 1)
                                ketukan++
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                Triple("¼", 0.25, R.string.isi_seperempat), Triple("½", 0.5, R.string.isi_setengah),
                                Triple("¾", 0.75, R.string.isi_tigaperempat), Triple(stringResource(R.string.isi_utuh), 1.0, R.string.isi_tambah),
                            ).forEach { (teks, tambah, bacaan) ->
                                val nama = stringResource(bacaan)
                                TombolPilihan(teks, Modifier.weight(lebarPecahan(teks)).semantics { contentDescription = nama }, HurufKloply.pecahan) {
                                    ubah(b, (hitungan[b] ?: 0.0) + tambah)
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val jadiNol = stringResource(R.string.isi_jadi_nol, b.nama)
                            val urungkan = stringResource(R.string.umum_urungkan)
                            TombolPilihan(stringResource(R.string.isi_habis), Modifier.weight(1f)) {
                                val lama = hitungan[b]
                                ubah(b, 0.0)
                                if (lama != null && lama > 0) {
                                    lingkup.launch {
                                        pesan.currentSnackbarData?.dismiss()
                                        val hasil = pesan.showSnackbar(jadiNol, urungkan)
                                        if (hasil == SnackbarResult.ActionPerformed) {
                                            hitungan[b] = lama
                                            versi++
                                        }
                                    }
                                }
                            }
                            TombolPilihan(stringResource(R.string.isi_tempat_lain), Modifier.weight(1f)) {
                                fokus.clearFocus()
                                tempatLain = true
                            }
                        }
                    }
                }
            }
            PesanBawah(pesan, Modifier.align(Alignment.BottomCenter).padding(horizontal = samping))
        }
        KakiLayar {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                // Huruf besar: "Sebelumnya" menjadi panah supaya katanya tidak terpotong.
                if (!membetulkan && hurufBesar()) {
                    TombolBulat(R.drawable.ic_kembali, stringResource(R.string.isi_sebelumnya), posisi > 0) { onPindah(posisi - 1) }
                } else if (!membetulkan) {
                    TombolKedua(stringResource(R.string.isi_sebelumnya), Modifier.weight(1f), aktif = posisi > 0) { onPindah(posisi - 1) }
                }
                // Melewati bahan tidak terlihat sama dengan melanjutkan (keputusan pemilik, 25 Des 2026).
                if (!membetulkan && !terakhir && nilai == null && isian.text.isBlank()) {
                    TombolKedua(stringResource(R.string.isi_lewati), Modifier.weight(1.2f), onClick = ::lanjut)
                } else {
                    TombolUtama(
                        stringResource(if (membetulkan) R.string.umum_simpan else if (terakhir) R.string.umum_selesai else R.string.umum_lanjut),
                        Modifier.weight(1.2f), onClick = ::lanjut,
                    )
                }
            }
        }
    }

    LembarBila(daftar) {
        PilihBahan(hitungan, onTutup = { daftar = false }) { daftar = false; onPindah(it) }
    }
    LembarBila(tempatLain) {
        val templat = stringResource(R.string.isi_gabungan)
        val bawaan = stringResource(R.string.isi_tempat_bawaan)
        val disini = remember { nilai ?: 0.0 }
        TempatLain(b, disini, onTutup = { tempatLain = false }) { tempat, disana ->
            if (!tempatLain) return@TempatLain
            tempatLain = false
            ubah(b, disini + disana)
            catatan = templat.format(angka(disini), angka(disana), tempat.ifBlank { bawaan }, jumlahKemasan(disini + disana, b))
        }
    }
}

@Composable
private fun Kemajuan(bagian: Float, modifier: Modifier) {
    val w = Kloply.warna
    val lebar by animateFloatAsState(bagian, tween(250), label = "kemajuan")
    Spacer(
        modifier.fillMaxWidth().height(6.dp).drawBehind {
            val sudut = CornerRadius(size.height / 2)
            drawRoundRect(w.cekung, cornerRadius = sudut)
            searahBaca { drawRoundRect(w.aksen, size = Size(size.width * lebar, size.height), cornerRadius = sudut) }
        },
    )
}

@Composable
private fun NamaBahan(hitungan: HitunganStok, posisi: Int) {
    val w = Kloply.warna
    val maju = geserMaju(1.dp).sign
    AnimatedContent(
        posisi,
        transitionSpec = {
            val arah = if (targetState > initialState) maju else -maju
            (slideInHorizontally(tween(150)) { arah * it / 12 } + fadeIn(tween(150))) togetherWith fadeOut(tween(100))
        },
        label = "bahan",
    ) { i ->
        val b = hitungan.bahan[i]
        Column(Modifier.fillMaxWidth()) {
            Text(
                b.nama, Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite },
                style = HurufKloply.namaHitung.copy(lineBreak = LineBreak.Heading), color = w.teks,
            )
            Text(
                stringResource(R.string.isi_dalam, b.kemasanLengkap),
                Modifier.padding(top = 4.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.teks2,
            )
        }
    }
}

@Composable
private fun teksHabis(b: BahanHitung): String =
    b.hitunganLalu?.let { stringResource(R.string.isi_habis_lalu, jumlahKemasan(it, b)) } ?: stringResource(R.string.isi_habis_yakin)

/** Di daftar sebelum dikirim dan sebelum disetujui: angka yang jauh dari hitungan lalu, atau nol. */
@Composable
internal fun CekLagi(b: BahanHitung, nilai: Double?) {
    if (nilai == null || !perluDicek(nilai, b.hitunganLalu)) return
    Text(
        if (nilai == 0.0) teksHabis(b) else stringResource(R.string.setuju_jauh, jumlahKemasan(b.hitunganLalu ?: 0.0, b)),
        Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = Kloply.warna.sedangTeks,
    )
}

/** Satu kalimat tentang satu hal, tepat di atas angkanya. */
@Composable
private fun Petunjuk(b: BahanHitung, nilai: Double?, salah: Boolean, catatan: String?) {
    val w = Kloply.warna
    // Menambah satu per satu selalu melewati angka kecil, jadi yang terlalu sedikit baru ditanya setelah ketukannya berhenti.
    var berhenti by remember(b, nilai) { mutableStateOf(false) }
    LaunchedEffect(b, nilai) { delay(JEDA_TANYA); berhenti = true }
    val banyak = nilai != null && terlaluBanyak(nilai, b.hitunganLalu)
    val janggal = banyak || nilai != null && berhenti && terlaluSedikit(nilai, b.hitunganLalu)
    val teks = when {
        salah -> stringResource(R.string.isi_salah, angka(1.5))
        janggal && nilai == 0.0 -> teksHabis(b)
        janggal -> stringResource(R.string.isi_yakin, jumlahKemasan(nilai, b), jumlahKemasan(b.hitunganLalu ?: 0.0, b))
        catatan != null -> catatan
        nilai == null -> stringResource(R.string.isi_ketuk)
        nilai == 0.0 -> stringResource(R.string.isi_nol, satuanTampil(b.kemasan, 0.0))
        nilai % 1 != 0.0 -> "= ${jumlahKemasan(nilai, b)}"
        else -> "\u00A0"
    }
    Text(
        teks,
        Modifier.fillMaxWidth().semantics { if (salah || janggal) liveRegion = LiveRegionMode.Polite },
        // Ajakan mengetik boleh kecil; yang menyebut angka tetap 14 sp.
        style = (if (nilai == null && !salah && catatan == null) HurufKloply.keterangan else HurufKloply.kecil).copy(lineBreak = LineBreak.Heading),
        color = if (salah || janggal) w.sedangTeks else w.teks3, textAlign = TextAlign.Center,
    )
}

/** Diam menampilkan "2 + ¼ kotak"; disentuh menampilkan angka yang bisa diketik dengan isi lama terpilih. */
@Composable
private fun IsianJumlah(
    b: BahanHitung,
    nilai: Double?,
    isian: TextFieldValue,
    onUbah: (TextFieldValue) -> Unit,
    aksi: ImeAction,
    onAksi: () -> Unit,
    modifier: Modifier,
) {
    val w = Kloply.warna
    val bentuk = RoundedCornerShape(16.dp)
    var fokus by remember { mutableStateOf(false) }
    val nama = stringResource(R.string.isi_jumlah, b.nama, satuanTampil(b.kemasan, 2.0))
    LaunchedEffect(fokus, b) {
        if (fokus) onUbah(isian.copy(selection = TextRange(0, isian.text.length)))
    }
    Box(
        modifier
            .heightIn(min = 64.dp)
            .clip(bentuk)
            .background(w.kartu)
            .border(if (fokus) 2.dp else 1.dp, if (fokus) w.aksen else w.garisIsian, bentuk),
        contentAlignment = Alignment.Center,
    ) {
        BasicTextField(
            isian, onUbah,
            Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .onFocusChanged { fokus = it.isFocused }
                .semantics { contentDescription = nama },
            // Hurufnya yang dibuat bening, bukan isiannya: isian dengan alpha 0 dianggap tidak ada oleh TalkBack.
            textStyle = HurufKloply.angkaIsian.copy(color = if (fokus) w.teks else Color.Transparent, textAlign = TextAlign.Center),
            singleLine = true,
            cursorBrush = SolidColor(w.aksen),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = aksi),
            keyboardActions = KeyboardActions(onNext = { onAksi() }, onDone = { onAksi() }),
            decorationBox = { isi -> Box(contentAlignment = Alignment.Center) { isi() } },
        )
        if (!fokus) {
            val (utuh, sisa) = if (nilai == null) "–" to null else pecahan(nilai)
            FlowRow(
                Modifier.clearAndSetSemantics {}.padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(utuh, style = HurufKloply.angkaIsian, color = w.teks, maxLines = 1)
                if (sisa != null) Text("+ $sisa", style = HurufKloply.isi, color = w.teks, maxLines = 1)
                Text(if (nilai == null) b.kemasanLengkap else satuanTampil(b.kemasan, nilai), style = HurufKloply.label, color = w.teks2, maxLines = 1)
            }
        }
    }
}

@Composable
private fun PilihBahan(hitungan: HitunganStok, onTutup: () -> Unit, onPilih: (Int) -> Unit) {
    val w = Kloply.warna
    var cari by rememberSaveable { mutableStateOf("") }
    val cocok = hitungan.bahan.withIndex().filter { (_, b) -> b.nama.contains(cari.trim(), ignoreCase = true) }
    Lembar(stringResource(R.string.isi_pilih), stringResource(R.string.isi_sudah, hitungan.terisi, hitungan.total), onTutup) {
        if (hitungan.total > BANYAK_CARI) CariBahan(cari, { cari = it }, Modifier.padding(top = 16.dp, bottom = 4.dp))
        if (cocok.isEmpty()) TidakKetemu(Modifier.padding(vertical = 24.dp))
        LazyColumn(Modifier.padding(top = 8.dp)) {
            items(cocok, { (_, b) -> b.id }) { (i, b) ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onPilih(i) }
                        .heightIn(min = 56.dp)
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(b.nama, style = HurufKloply.isi, color = w.teks)
                        if (b.tempat != null) Text(b.tempat, style = HurufKloply.keterangan, color = w.teks3)
                    }
                    NilaiBahan(b, hitungan[b])
                }
            }
        }
    }
}

@Composable
fun NilaiBahan(b: BahanHitung, nilai: Double?) {
    val w = Kloply.warna
    Text(
        if (nilai == null) stringResource(R.string.isi_belum) else jumlahKemasan(nilai, b),
        Modifier.widthIn(max = 160.dp),
        style = if (nilai == null) HurufKloply.kecil else HurufKloply.angka,
        color = if (nilai == null) w.sedangTeks else w.teks, textAlign = TextAlign.End, overflow = TextOverflow.Ellipsis,
    )
}

/** Menjumlahkan stok yang tersebar, supaya tidak perlu menghitung di kepala. */
@Composable
private fun TempatLain(b: BahanHitung, disini: Double, onTutup: () -> Unit, onTambah: (String, Double) -> Unit) {
    val w = Kloply.warna
    var tempat by rememberSaveable { mutableStateOf("") }
    var jumlah by rememberSaveable { mutableStateOf("") }
    var diminta by rememberSaveable { mutableStateOf(false) }
    val nilai = bacaAngka(jumlah)?.takeIf { it > 0 }
    Lembar(stringResource(R.string.lain_judul), stringResource(R.string.lain_isi, b.nama, jumlahKemasan(disini, b)), onTutup) {
        IsianTeks(
            stringResource(R.string.lain_tempat), stringResource(R.string.lain_tempat_contoh), tempat, { tempat = it },
            KeyboardOptions(imeAction = ImeAction.Next), Modifier.padding(top = 20.dp),
        )
        IsianTeks(
            stringResource(R.string.lain_jumlah, satuanTampil(b.kemasan, 2.0)), stringResource(R.string.lain_jumlah_contoh, angka(1.5)), jumlah, { jumlah = it },
            KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done), Modifier.padding(top = 16.dp),
        )
        if (nilai == null) {
            Text(
                stringResource(R.string.lain_kurang), Modifier.fillMaxWidth().padding(top = 20.dp),
                style = HurufKloply.kecil, color = if (diminta) w.sedangTeks else w.teks2, textAlign = TextAlign.Center,
            )
        }
        TombolUtama(
            stringResource(R.string.lain_tambahkan), Modifier.padding(top = if (nilai == null) 8.dp else 24.dp).fillMaxWidth(), siap = nilai != null,
        ) { if (nilai == null) diminta = true else onTambah(tempat.trim(), nilai) }
    }
}
