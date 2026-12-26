package app.kloply.layar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.BukuPenjualan
import app.kloply.BukuTambahan
import app.kloply.DaftarMenu
import app.kloply.Kelompok
import app.kloply.Menu
import app.kloply.R
import app.kloply.tema.TombolTambah
import app.kloply.mesin.Modal
import app.kloply.mesin.hitungUntung
import app.kloply.mesin.rupiah
import app.kloply.tema.Bunyi
import app.kloply.tema.ChipPilihan
import app.kloply.tema.GambarKosong
import app.kloply.tema.HurufKloply
import app.kloply.tema.Ilustrasi
import app.kloply.tema.IsianTeks
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.LembarUntuk
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolTeks
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.sisi
import app.kloply.tema.tanya
import kotlinx.coroutines.launch

@Composable
fun LayarMenu(
    daftar: DaftarMenu,
    jual: BukuPenjualan,
    pesan: SnackbarHostState,
    ruang: PaddingValues,
    kelompok: Kelompok,
    onKelompok: (Kelompok) -> Unit,
    /** Id menu yang lembarnya langsung dibuka, misalnya dari Rapor Menu. */
    bukaId: String?,
    onTerbuka: () -> Unit,
    onRapor: () -> Unit,
    onResep: (String) -> Unit,
    tambahan: BukuTambahan = remember { BukuTambahan() },
) {
    val w = Kloply.warna
    val s = sisi()
    val tepi = Modifier.padding(horizontal = s)
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    val umpan = Kloply.umpan
    var cari by rememberSaveable(kelompok) { mutableStateOf("") }
    var isian by rememberSaveable(stateSaver = IsianMenu.Penyimpan) { mutableStateOf<IsianMenu?>(null) }

    fun kabari(isi: String, tombol: Int, aksi: () -> Unit) {
        lingkup.launch { if (pesan.tanya(isi, teks.getString(tombol))) aksi() }
    }

    fun buka(i: IsianMenu) {
        pesan.currentSnackbarData?.dismiss()
        isian = i
    }

    LaunchedEffect(bukaId) {
        if (bukaId == null) return@LaunchedEffect
        daftar.menu(bukaId)?.let { onKelompok(it.kelompok); buka(IsianMenu.dari(it, ubahNama = false)) }
        onTerbuka()
    }

    fun tutup(i: IsianMenu) {
        if (isian !== i) return
        isian = null
        if (i.berubah(i.id?.let(daftar::menu))) {
            kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { isian = i }
        }
    }

    /** Harga jual yang sudah diketik ikut tersimpan sebelum pindah ke resep atau ubah nama. */
    fun simpanHarga(i: IsianMenu, m: Menu) = if (i.hargaJual != m.hargaJual) daftar.ubahMenu(m.copy(hargaJual = i.hargaJual)) else Unit

    fun simpan(i: IsianMenu) {
        // Ketukan kedua saat lembarnya sedang menutup diabaikan (butir 86).
        if (isian !== i) return
        isian = null
        val lama = i.id?.let(daftar::menu)
        onKelompok(i.kelompok)
        when {
            lama == null -> {
                umpan(Bunyi.TAMBAH)
                onResep(daftar.tambahMenu(i.nama.trim(), i.kelompok, i.hargaJual).id)
            }
            !i.berubah(lama) -> Unit
            else -> {
                val baru = lama.copy(nama = i.nama.trim(), kelompok = i.kelompok, hargaJual = i.hargaJual)
                daftar.ubahMenu(baru)
                umpan(Bunyi.SIMPAN)
                val harga = baru.hargaJual
                val isi = when {
                    i.ubahNama -> teks.getString(R.string.menu_diperbarui, baru.nama)
                    harga == null -> teks.getString(R.string.menu_harga_kosong)
                    else -> teks.getString(R.string.menu_harga_jadi, baru.nama, rupiah(harga))
                }
                kabari(isi, R.string.umum_urungkan) { daftar.taruh(lama) }
            }
        }
    }

    val semua = daftar.menu.filter { it.kelompok == kelompok }
    val tampil = semua.filter { it.nama.contains(cari.trim(), ignoreCase = true) }

    LazyColumn(contentPadding = ruang) {
        item {
            Column(tepi) {
                Text(stringResource(R.string.tab_menu), Modifier.semantics { heading() }, style = HurufKloply.layar, color = w.teks)
                Text(stringResource(R.string.menu_ket), Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3)
            }
        }
        item {
            Row(
                Modifier.padding(top = 20.dp).horizontalScroll(rememberScrollState()).padding(horizontal = s).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) { Kelompok.entries.forEach { k -> ChipPilihan(stringResource(k.nama), k == kelompok, ringkas = true) { onKelompok(k) } } }
        }
        if (daftar.menuContoh.isNotEmpty()) {
            item {
                Column(tepi.padding(top = 20.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(painterResource(R.drawable.ic_info), null, Modifier.padding(top = 1.dp).size(18.dp), tint = w.teks2)
                        Text(stringResource(R.string.menu_contoh), style = HurufKloply.kecil, color = w.teks2)
                    }
                    TombolTeks(stringResource(R.string.menu_hapus_contoh), Modifier.offset(x = 14.dp)) {
                        val kembalikan = daftar.hapusContoh()
                        umpan(Bunyi.HAPUS)
                        kabari(teks.getString(R.string.menu_contoh_dihapus), R.string.umum_urungkan, kembalikan)
                    }
                }
            }
        }
        item { KartuRapor(daftar, jual, tambahan, kelompok, tepi.padding(top = 20.dp), onRapor) }
        item { JudulBagian(stringResource(R.string.menu_judul, stringResource(kelompok.nama)), tepi) }
        if (semua.size > 20) {
            item {
                IsianTeks(
                    stringResource(R.string.menu_cari), stringResource(R.string.menu_nama_contoh), cari, { cari = it },
                    KeyboardOptions(imeAction = ImeAction.Search), tepi.padding(bottom = 12.dp),
                )
            }
        }
        item {
            Column(tepi.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                if (tampil.isEmpty()) {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (semua.isEmpty()) GambarKosong(Ilustrasi.MENU, Modifier.padding(bottom = 16.dp))
                        Text(
                            stringResource(if (semua.isEmpty()) R.string.menu_kosong else R.string.menu_tidak_ketemu),
                            style = HurufKloply.angka, color = w.teks, textAlign = TextAlign.Center,
                        )
                        if (semua.isEmpty()) {
                            Text(
                                stringResource(R.string.menu_kosong_ket), Modifier.padding(top = 4.dp),
                                style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.teks2, textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                tampil.forEach { m -> BarisMenu(m, daftar.modal(m)) { buka(IsianMenu.dari(m, ubahNama = false)) } }
            }
        }
        item {
            TombolTambah(stringResource(R.string.menu_tambah), tepi.padding(top = 8.dp).fillMaxWidth()) {
                buka(IsianMenu(null, true, "", kelompok, ""))
            }
        }
    }

    LembarUntuk(isian) { i ->
        val m = remember(i) { i.id?.let(daftar::menu) }
        if (i.ubahNama) {
            // Setelah disimpan namanya memang sudah ada; lembar yang sedang turun tidak ikut menegur.
            val dipakai = isian === i && daftar.cariMenu(i.nama).let { it != null && it.id != i.id }
            LembarNamaMenu(i, dipakai, { tutup(i) }, { simpan(i) }, m?.takeIf { jual.pernah(it.id) }?.kelompok)
        } else if (m != null) {
            LembarMenu(
                i, daftar.modal(m), onTutup = { tutup(i) }, onSimpan = { simpan(i) },
                onResep = { if (isian === i) { isian = null; simpanHarga(i, m); onResep(m.id) } },
                onNama = { if (isian === i) { simpanHarga(i, m); isian = IsianMenu.dari(daftar.menu(m.id) ?: m, ubahNama = true) } },
                onHapus = {
                    if (isian === i) {
                        isian = null
                        daftar.hapusMenu(m)
                        umpan(Bunyi.HAPUS)
                        kabari(teks.getString(R.string.menu_dihapus, m.nama), R.string.umum_urungkan) { daftar.taruh(m) }
                    }
                },
            )
        }
    }
}

@Composable
private fun BarisMenu(m: Menu, modal: Modal, onBuka: () -> Unit) {
    val w = Kloply.warna
    val harga = m.hargaJual
    val tumpuk = hurufBesar()
    val nilai: @Composable () -> Unit = {
        Text(
            if (harga != null) rupiah(harga) else stringResource(R.string.menu_tanpa_harga),
            style = if (harga != null) HurufKloply.angka else HurufKloply.kecil, color = if (harga != null) w.teks else w.teks3,
        )
    }
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onBuka).heightIn(min = 60.dp).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(m.nama, style = HurufKloply.isi, color = w.teks)
            Text(
                when (modal) {
                    is Modal.Ada ->
                        if (harga == null) stringResource(R.string.menu_baris_modal, rupiah(modal.rp))
                        else stringResource(R.string.menu_baris_persen, rupiah(modal.rp), hitungUntung(harga, modal.rp).persenModal)
                    is Modal.HargaKurang -> stringResource(R.string.menu_harga_kurang)
                    Modal.BelumAda -> stringResource(R.string.menu_tanpa_resep)
                },
                style = HurufKloply.kecil, color = w.teks3,
            )
            if (tumpuk) nilai()
        }
        if (!tumpuk) nilai()
    }
}
