package app.kloply.layar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.Bahan
import app.kloply.DaftarMenu
import app.kloply.IsiResep
import app.kloply.Kelompok
import app.kloply.R
import app.kloply.mesin.Modal
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.rupiah
import app.kloply.samaNama
import app.kloply.tema.BilahSub
import app.kloply.tema.HurufKloply
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.Panah
import app.kloply.tema.PesanBawah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolIkon
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolUtama
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi
import app.kloply.tema.tanya
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

/** Takaran satu porsi. Setiap perubahan langsung tersimpan; [onSelesai] hanya menutup layarnya. */
@Composable
fun LayarResep(daftar: DaftarMenu, menuId: String, pesan: SnackbarHostState, onSelesai: () -> Unit) {
    val w = Kloply.warna
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    val menu = daftar.menu(menuId) ?: return
    var menambah by rememberSaveable { mutableStateOf(false) }
    var namaBaru by rememberSaveable { mutableStateOf("") }
    var takarBaru by rememberSaveable { mutableStateOf<String?>(null) }
    var isianHarga by rememberSaveable(stateSaver = IsianHarga.Penyimpan) { mutableStateOf<IsianHarga?>(null) }

    fun kabari(isi: String, tombol: Int, aksi: () -> Unit) {
        lingkup.launch { if (pesan.tanya(isi, teks.getString(tombol))) aksi() }
    }

    fun ubahResep(ubah: (List<IsiResep>) -> List<IsiResep>) {
        daftar.menu(menuId)?.let { daftar.ubahMenu(it.copy(resep = ubah(it.resep))) }
    }

    fun tambah(b: Bahan) {
        menambah = false
        namaBaru = ""
        takarBaru = null
        ubahResep { r -> if (r.any { it.bahanId == b.id }) r else r + IsiResep(b.id, null) }
    }

    fun bukaHarga(b: Bahan) {
        pesan.currentSnackbarData?.dismiss()
        isianHarga = IsianHarga.dari(b, daftar.hargaKemasan(b))
    }

    val isi = menu.resep.mapNotNull { r -> daftar.bahan(r.bahanId)?.let { it to r.jumlah } }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onSelesai) {
            Text(stringResource(R.string.resep_judul), style = HurufKloply.kartu, color = w.teks)
        }
        Column(Modifier.weight(1f).pudarBawah().verticalScroll(rememberScrollState()).padding(horizontal = sisi()).padding(bottom = 32.dp)) {
            Text(
                menu.nama, Modifier.padding(top = 12.dp).semantics { heading() }, style = HurufKloply.layar, color = w.teks,
            )
            Text(stringResource(R.string.resep_ket), Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2)
            Column(Modifier.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 12.dp)) {
                if (isi.isEmpty()) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.resep_kosong), style = HurufKloply.angka, color = w.teks, textAlign = TextAlign.Center)
                        Text(
                            stringResource(R.string.resep_kosong_ket), Modifier.padding(top = 4.dp),
                            style = HurufKloply.kecil, color = w.teks2, textAlign = TextAlign.Center,
                        )
                    }
                }
                isi.forEachIndexed { i, (b, jumlah) ->
                    key(b.id) {
                        BarisTakaran(
                            b, jumlah, daftar.hargaKemasan(b), i == isi.lastIndex, onHarga = { bukaHarga(b) },
                            onUbah = { v -> ubahResep { r -> r.map { if (it.bahanId == b.id) it.copy(jumlah = v) else it } } },
                        )
                    }
                }
            }
            TombolKedua(stringResource(R.string.resep_tambah), Modifier.padding(top = 12.dp).fillMaxWidth()) {
                pesan.currentSnackbarData?.dismiss()
                menambah = true
            }
            if (menu.kelompok == Kelompok.KOPI || menu.kelompok == Kelompok.NON_KOPI) {
                Text(stringResource(R.string.resep_es), Modifier.padding(top = 16.dp), style = HurufKloply.keterangan, color = w.teks3)
            }
        }
        PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).padding(horizontal = sisi()))
        KakiLayar {
            val modal = daftar.modal(menu)
            Text(
                when (modal) {
                    is Modal.Ada -> stringResource(R.string.menu_modal_porsi, rupiah(modal.rp))
                    is Modal.HargaKurang -> stringResource(R.string.resep_harga_kurang, modal.bahan.size)
                    Modal.BelumAda -> stringResource(R.string.resep_belum_diisi)
                },
                Modifier.fillMaxWidth(), style = HurufKloply.kecil, color = w.teks2, textAlign = TextAlign.Center,
            )
            TombolUtama(
                stringResource(if (modal == Modal.BelumAda) R.string.resep_nanti else R.string.resep_simpan), Modifier.fillMaxWidth(), onClick = onSelesai,
            )
        }
    }

    if (menambah) {
        val dipakai = menu.resep.map { it.bahanId }.toSet()
        LembarTambahBahan(
            namaBaru, takarBaru, daftar.bahan.filter { it.id !in dipakai }.map { it.nama },
            sudahAda = isi.any { (b, _) -> samaNama(b.nama, namaBaru) },
            onNama = { namaBaru = it }, onTakar = { takarBaru = it }, onTutup = { menambah = false },
            onPakai = { nama -> daftar.cariBahan(nama)?.let(::tambah) },
            onBaru = { if (menambah) takarBaru?.let { tambah(daftar.cariBahan(namaBaru) ?: daftar.tambahBahan(namaBaru.trim(), it)) } },
        )
    }
    isianHarga?.let { i ->
        val b = daftar.bahan(i.bahanId) ?: return@let
        LembarHarga(
            b.nama, i,
            onTutup = {
                if (isianHarga === i) {
                    isianHarga = null
                    if (!i.sama(IsianHarga.dari(b, daftar.hargaKemasan(b)))) {
                        kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { isianHarga = i }
                    }
                }
            },
            onSimpan = {
                val harga = i.hargaRp
                val isiBaru = i.isiKemasan
                if (isianHarga === i && harga != null && isiBaru != null) {
                    isianHarga = null
                    if (!i.sama(IsianHarga.dari(b, daftar.hargaKemasan(b)))) {
                        daftar.ubahHarga(b, i.kemasan, isiBaru, harga)
                        kabari(teks.getString(R.string.bahan_harga_jadi, b.nama, rupiah(harga), i.kemasan), R.string.umum_urungkan) { daftar.taruh(b) }
                    }
                }
            },
            onHapus = {
                if (isianHarga === i) {
                    isianHarga = null
                    val lama = menu.resep
                    ubahResep { r -> r.filter { it.bahanId != b.id } }
                    kabari(teks.getString(R.string.resep_dihapus, b.nama), R.string.umum_urungkan) { ubahResep { lama } }
                }
            },
        )
    }
}

@Composable
private fun BarisTakaran(
    b: Bahan,
    jumlah: Double?,
    harga: Double?,
    terakhir: Boolean,
    onHarga: () -> Unit,
    onUbah: (Double?) -> Unit,
) {
    val w = Kloply.warna
    var isian by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(jumlah?.let { angka(it) }.orEmpty())) }
    var fokus by remember { mutableStateOf(false) }
    val tumpuk = hurufBesar()
    LaunchedEffect(fokus) { if (fokus) isian = isian.copy(selection = TextRange(0, isian.text.length)) }
    val salah = isian.text.isNotBlank() && bacaAngka(isian.text) == null
    val nama = stringResource(R.string.resep_takaran, b.nama, b.takar)
    // Langkah kecil untuk takaran kecil, supaya + dan − cukup untuk koreksi [D].
    val langkah = if ((b.takar == "gram" || b.takar == "ml") && (jumlah ?: 0.0) > 20) 5.0 else 1.0

    fun geser(arah: Int) {
        val v = maxOf(0.0, (jumlah ?: 0.0) + langkah * arah)
        val t = if (v > 0) angka(v) else ""
        isian = TextFieldValue(t, TextRange(t.length))
        onUbah(v.takeIf { it > 0 })
    }
    Column(Modifier.padding(vertical = 8.dp)) {
        Row(
            Modifier.fillMaxWidth().clickable(onClickLabel = stringResource(R.string.resep_ubah_harga), role = Role.Button, onClick = onHarga)
                .heightIn(min = 48.dp).padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(b.nama, style = HurufKloply.isi, color = w.teks)
                Text(
                    if (harga == null) stringResource(R.string.resep_isi_harga)
                    else stringResource(R.string.harga_per, rupiah(harga.roundToLong()), b.kemasan),
                    style = HurufKloply.keterangan, color = if (harga == null) w.teksAksen else w.teks3,
                )
            }
            Panah()
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TombolIkon(R.drawable.ic_kurang, stringResource(R.string.resep_kurangi, b.nama), aktif = jumlah != null) { geser(-1) }
            BasicTextField(
                isian,
                {
                    val berubah = it.text != isian.text
                    isian = it
                    if (berubah) onUbah(bacaAngka(it.text)?.takeIf { v -> v > 0 })
                },
                Modifier.weight(1f).onFocusChanged { fokus = it.isFocused }.semantics { contentDescription = nama }
                    .background(w.kartu, SudutTakaran)
                    .border(if (fokus) 2.dp else 1.dp, if (fokus) w.aksen else w.garisIsian, SudutTakaran),
                textStyle = HurufKloply.angka.copy(color = w.teks, textAlign = TextAlign.End),
                singleLine = true, cursorBrush = SolidColor(w.aksen),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = if (terakhir) ImeAction.Done else ImeAction.Next),
                decorationBox = { kotak ->
                    Row(
                        Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                            if (isian.text.isEmpty()) Text("–", Modifier.clearAndSetSemantics {}, style = HurufKloply.angka, color = w.teks3)
                            kotak()
                        }
                        Text(b.takar, (if (tumpuk) Modifier else Modifier.weight(1f)).clearAndSetSemantics {}, style = HurufKloply.kecil, color = w.teks2, maxLines = 1)
                    }
                },
            )
            TombolIkon(R.drawable.ic_tambah, stringResource(R.string.resep_tambahkan, b.nama)) { geser(1) }
        }
        if (salah) {
            Text(
                stringResource(R.string.isi_salah), Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp),
                style = HurufKloply.keterangan, color = w.sedangTeks,
            )
        }
    }
}

private val SudutTakaran = RoundedCornerShape(12.dp)
