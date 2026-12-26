package app.kloply.layar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.kloply.Bahan
import app.kloply.Contoh
import app.kloply.DaftarMenu
import app.kloply.IsianJual
import app.kloply.JenisUsaha
import app.kloply.Kelompok
import app.kloply.Menu
import app.kloply.Penjualan
import app.kloply.R
import app.kloply.SetupAwal
import app.kloply.Usaha
import app.kloply.adaUang
import app.kloply.gantiNegara
import app.kloply.mesin.Modal
import app.kloply.mesin.Rentang
import app.kloply.mesin.bacaUang
import app.kloply.mesin.isiPasti
import app.kloply.mesin.jam
import app.kloply.mesin.jumlah
import app.kloply.mesin.namaZona
import app.kloply.mesin.satuanTampil
import app.kloply.mesin.tanggalRentang
import app.kloply.mesin.uang
import app.kloply.mesin.uangSatuan
import app.kloply.tema.Bunyi
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianPilih
import app.kloply.tema.IsianTeks
import app.kloply.tema.IsianUang
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarBila
import app.kloply.tema.LembarUntuk
import app.kloply.tema.PilihanCari
import app.kloply.tema.PilihanTunggal
import app.kloply.tema.RodaJam
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolTambah
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.kaca
import app.kloply.tema.tanya
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.roundToLong
import kotlinx.coroutines.launch

internal val papanNamaUsaha = KeyboardOptions(capitalization = KeyboardCapitalization.Words, autoCorrectEnabled = false, imeAction = ImeAction.Done)

// Satu-satunya data jam tutup yang ditemukan menyebut 22.00; rodanya mulai dari sana, tetapi tetap harus dipilih.
internal val AWAL_RODA = LocalTime.of(22, 0)

/**
 * Langkah 1: jenis usaha, nama, dan jam hitung. Tidak ada yang sudah ditandai (butir 62). Nama dan jam boleh kosong; ditanyakan
 * lagi di Beranda setelah laporan pertama (keputusan pemilik, 25 Des 2026).
 */
@Composable
internal fun LangkahUsaha(usaha: Usaha, zona: ZoneId, gulir: ScrollState, diminta: Int) {
    val setup = usaha.setup
    val w = Kloply.warna
    val fokusLain = remember { FocusRequester() }
    val fokus = LocalFocusManager.current
    var pilihJam by rememberSaveable { mutableStateOf(false) }
    var pilihNegara by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(diminta) {
        when {
            diminta == 0 -> Unit
            setup.jenis == null -> gulir.animateScrollTo(0)
            setup.jenis == JenisUsaha.LAIN && setup.jenisLain.isBlank() -> fokusLain.requestFocus()
        }
    }
    JudulLangkah(stringResource(R.string.setup_jenis), stringResource(R.string.setup_jenis_ket))
    Column(Modifier.padding(top = 20.dp).selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        JenisUsaha.entries.forEach { j -> KartuJenis(j, j == setup.jenis) { setup.jenis = j } }
    }
    AnimatedVisibility(setup.jenis == JenisUsaha.LAIN) {
        Column {
            IsianTeks(
                stringResource(R.string.setup_jenis_lain), stringResource(R.string.setup_jenis_lain_contoh), setup.jenisLain, { setup.jenisLain = it },
                papanNamaUsaha, Modifier.padding(top = 20.dp).focusRequester(fokusLain),
            )
            Text(stringResource(R.string.setup_jenis_lain_ket), Modifier.padding(top = 8.dp), style = HurufKloply.keterangan, color = w.teks3)
        }
    }
    // Sudah terisi menurut HP-nya; cukup dilihat, dan hanya diketuk bila salah.
    IsianPilih(stringResource(R.string.negara_judul), "", sebutNegara(setup.negara), { fokus.clearFocus(); pilihNegara = true }, Modifier.padding(top = 24.dp))
    LembarBila(pilihNegara) {
        LembarNegara(setup.negara, remember { usaha.untukCadangan().adaUang }, { pilihNegara = false }) { usaha.gantiNegara(it); pilihNegara = false }
    }
    Text(stringResource(R.string.setup_boleh_nanti), Modifier.padding(top = 28.dp), style = HurufKloply.kecil, color = w.teks2)
    IsianTeks(
        stringResource(R.string.setup_nama), stringResource(R.string.setup_nama_contoh), setup.nama, { setup.nama = it },
        papanNamaUsaha, Modifier.padding(top = 12.dp),
    )
    IsianPilih(
        stringResource(R.string.setup_jam), stringResource(R.string.setup_jam_pilih), setup.jam?.let { jam(it, zona) },
        { fokus.clearFocus(); pilihJam = true }, Modifier.padding(top = 20.dp),
    )
    Text(
        setup.jam?.takeIf { it.hour < 4 && it != LocalTime.MIDNIGHT }?.let { stringResource(R.string.setup_jam_dini, jam(it, zona)) }
            ?: stringResource(R.string.setup_jam_ket, namaZona(zona)),
        Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks3,
    )
    LembarBila(pilihJam) { LembarJam(setup.jam ?: AWAL_RODA, { pilihJam = false }) { setup.jam = it; pilihJam = false } }
}

@Composable
internal fun KartuJenis(j: JenisUsaha, aktif: Boolean, onPilih: () -> Unit) {
    val w = Kloply.warna
    Row(
        Modifier
            .fillMaxWidth()
            .kaca(SudutKartu)
            .clip(SudutKartu)
            .then(if (aktif) Modifier.border(2.dp, w.aksen, SudutKartu) else Modifier)
            .selectable(aktif, role = Role.RadioButton, onClick = onPilih)
            .heightIn(min = 64.dp)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(painterResource(j.ikon), null, Modifier.size(24.dp), tint = if (aktif) w.teksAksen else w.teks)
        Column(Modifier.weight(1f)) {
            Text(stringResource(j.nama), style = HurufKloply.label, color = w.teks)
            Text(stringResource(j.isi), style = HurufKloply.keterangan, color = w.teks3)
        }
    }
}

@Composable
internal fun LembarJam(awal: LocalTime, onTutup: () -> Unit, onSimpan: (LocalTime) -> Unit) {
    var pilihan by rememberSaveable { mutableStateOf(awal) }
    Lembar(
        stringResource(R.string.setup_jam_judul), stringResource(R.string.setup_jam_sheet), onTutup,
        kaki = { TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth()) { onSimpan(pilihan) } },
    ) { RodaJam(pilihan, { pilihan = it }, Modifier.padding(top = 12.dp)) }
}

/** Langkah 2: yang terjual, dari catatan apa pun. Isiannya sama dengan tab Catat, jadi bisa dilanjutkan dari sana. */
@Composable
internal fun LangkahJual(usaha: Usaha, isian: IsianJual, lama: Penjualan?, gulir: ScrollState, diminta: Int, onFile: () -> Unit, onFoto: () -> Unit, onTempel: () -> Unit) {
    val w = Kloply.warna
    val jual = usaha.jual
    val setup = usaha.setup
    var menuBaru by rememberSaveable(stateSaver = IsianMenu.Penyimpan) { mutableStateOf<IsianMenu?>(null) }
    LaunchedEffect(diminta) { if (diminta > 0) gulir.animateScrollTo(0) }

    fun ubah(aksi: () -> Unit) {
        aksi()
        jual.simpanDraf(isian)
    }

    JudulLangkah(stringResource(R.string.jual_tanya), stringResource(R.string.jual_ket))
    if (lama == null) CaraCepatJual(onFile, onFoto, onTempel, Modifier.padding(top = 20.dp))
    val hariIni = jual.hariIni()
    val akhir = jual.terakhir()
    val belum = stringResource(R.string.setup_belum_dicatat)
    val hari = listOf(
        stringResource(R.string.catat_hari) to Rentang(hariIni),
        stringResource(R.string.jual_kemarin) to Rentang(hariIni.minusDays(1)),
        stringResource(R.string.jual_seminggu) to Rentang(akhir.minusDays(6), akhir),
        // Isian yang dilanjutkan keesokan harinya tetap memakai tanggal aslinya.
    ).let { l -> if (setup.tanpaPenjualan != false || l.any { it.second == isian.rentang }) l else l + (tanggalRentang(isian.rentang) to isian.rentang) }
    val terpilih = when (setup.tanpaPenjualan) {
        null -> null
        true -> belum
        false -> hari.first { it.second == isian.rentang }.first
    }
    PilihanTunggal(
        hari.map { it.first } + belum, terpilih,
        { p ->
            setup.tanpaPenjualan = p == belum
            hari.find { it.first == p }?.let { ubah { isian.rentang = it.second } }
        },
        Modifier.padding(top = 20.dp),
    )
    if (setup.tanpaPenjualan == true) {
        Text(stringResource(R.string.setup_belum_dicatat_ket), Modifier.padding(top = 16.dp), style = HurufKloply.kecil, color = w.teks2)
        return
    }
    if (setup.tanpaPenjualan == false) {
        Text(
            stringResource(R.string.jual_untuk, tanggalRentang(isian.rentang)), Modifier.padding(top = 8.dp),
            style = HurufKloply.kecil, color = w.teks3,
        )
    }
    val baris = barisJual(usaha.daftar, lama)
    Column(Modifier.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
        if (baris.isEmpty()) KosongMenu(true)
        baris.forEachIndexed { i, b ->
            key(b.id) { BarisIsi(b, isian, i == baris.lastIndex, { t -> ubah { isian.tulis(b.id, t) } }) { ubah { isian.geser(b.id, it) } } }
        }
    }
    TombolTambah(stringResource(R.string.menu_tambah), Modifier.padding(top = 8.dp).fillMaxWidth()) {
        menuBaru = IsianMenu(null, true, "", kelompokAwal(usaha.daftar), "")
    }
    LembarUntuk(menuBaru) { i -> LembarMenuBaru(i, usaha.daftar, { menuBaru = null }) { menuBaru = null } }
}

private fun kelompokAwal(daftar: DaftarMenu) = daftar.menu.lastOrNull { !it.contoh }?.kelompok ?: daftar.menu.firstOrNull()?.kelompok ?: Kelompok.MAKANAN

@Composable
private fun LembarMenuBaru(i: IsianMenu, daftar: DaftarMenu, onTutup: () -> Unit, onJadi: (Menu) -> Unit) {
    val umpan = Kloply.umpan
    // Setelah disimpan namanya memang sudah ada; lembar yang sedang turun tidak ikut menegur.
    var jadi by remember(i) { mutableStateOf(false) }
    LembarNamaMenu(
        i, !jadi && daftar.cariMenu(i.nama) != null, onTutup,
        onSimpan = {
            if (!jadi && daftar.cariMenu(i.nama) == null) {
                jadi = true
                umpan(Bunyi.TAMBAH)
                onJadi(daftar.tambahMenu(i.nama.trim(), i.kelompok, i.hargaJual))
            }
        },
    )
}

/** Langkah 3: resep satu menu dulu, yang paling laris. */
@Composable
internal fun LangkahResep(usaha: Usaha, menu: Menu?, pesan: SnackbarHostState) {
    val daftar = usaha.daftar
    val setup = usaha.setup
    var memilih by rememberSaveable { mutableStateOf(false) }
    var menuBaru by rememberSaveable(stateSaver = IsianMenu.Penyimpan) { mutableStateOf<IsianMenu?>(null) }
    if (menu == null) {
        JudulLangkah(stringResource(R.string.setup_resep_pertama), stringResource(R.string.resep_ket))
        Column(Modifier.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) { KosongMenu(true) }
        TombolTambah(stringResource(R.string.menu_tambah), Modifier.padding(top = 8.dp).fillMaxWidth()) {
            menuBaru = IsianMenu(null, true, "", kelompokAwal(daftar), "")
        }
    } else {
        val perkiraan = menu.contoh && daftar.modal(menu) != Modal.BelumAda
        JudulLangkah(
            stringResource(R.string.setup_resep, menu.nama), stringResource(if (perkiraan) R.string.setup_resep_perkiraan else R.string.resep_ket),
        )
        if (daftar.menu.size > 1) {
            TombolTeks(stringResource(R.string.setup_ganti_menu), Modifier.offset(x = (-12).dp)) {
                pesan.currentSnackbarData?.dismiss()
                memilih = true
            }
        }
        IsiResepMenu(daftar, menu, pesan, denganHarga = false)
    }
    LembarBila(memilih) {
        val laku = setup.penjualan(usaha)?.isi.orEmpty().associate { it.menuId to it.jumlah }
        val urut = daftar.menu.sortedByDescending { laku[it.id] ?: 0 }
        Lembar(stringResource(R.string.setup_ganti_judul), stringResource(R.string.setup_ganti_ket), { memilih = false }) {
            Column(Modifier.padding(top = 20.dp)) {
                PilihanCari(urut.map { it.nama }, menu?.nama, { n -> memilih = false; setup.menuId = daftar.cariMenu(n)?.id })
            }
        }
    }
    LembarUntuk(menuBaru) { i -> LembarMenuBaru(i, daftar, { menuBaru = null }) { menuBaru = null; setup.menuId = it.id } }
}

/** Langkah 4: harga belanja bahan di resep tadi. Semuanya boleh kosong. */
@Composable
internal fun LangkahHarga(daftar: DaftarMenu, menu: Menu, pesan: SnackbarHostState) {
    JudulLangkah(stringResource(R.string.setup_harga), stringResource(R.string.setup_harga_ket))
    val bahan = menu.resep.filter { it.jumlah != null }.mapNotNull { daftar.bahan(it.bahanId) }
    Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        bahan.forEachIndexed { i, b -> key(b.id) { KartuHarga(b, daftar, i == bahan.lastIndex, pesan) } }
    }
}

@Composable
private fun KartuHarga(b: Bahan, daftar: DaftarMenu, terakhir: Boolean, pesan: SnackbarHostState) {
    val w = Kloply.warna
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    var tulisan by rememberSaveable { mutableStateOf(daftar.hargaKemasan(b)?.roundToLong()?.let(::uang).orEmpty()) }
    var kemasan by rememberSaveable(stateSaver = IsianHarga.Penyimpan) { mutableStateOf<IsianHarga?>(null) }
    val harga = bacaUang(tulisan)

    fun ubah(t: String) {
        tulisan = t
        daftar.ubahHarga(b, b.kemasan, b.isi, bacaUang(t))
    }
    Column(Modifier.fillMaxWidth().kaca(SudutKartu).padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)) {
        Text(b.nama, style = HurufKloply.kartu, color = w.teks)
        val label =
            if (isiPasti(b.kemasan, b.takar) != null) stringResource(R.string.setup_harga_satu, satuanTampil(b.kemasan))
            else stringResource(R.string.setup_harga_isi, satuanTampil(b.kemasan), jumlah(b.isi, b.takar))
        val contoh = Contoh.bahan.find { it.id == b.id }?.harga
        IsianUang(
            label, if (contoh != null) stringResource(R.string.setup_harga_contoh, uang(contoh)) else stringResource(R.string.setup_harga_kosong),
            tulisan, ::ubah, Modifier.padding(top = 8.dp), namaBaca = "${b.nama}, $label", terakhir = terakhir,
        )
        if (tulisan.isNotBlank() && harga == null) {
            Text(stringResource(R.string.kurang_harga_angka), Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.sedangTeks)
        }
        UsulHarga(harga, ::ubah)
        if (harga != null && b.isi != 1.0) {
            Text(
                stringResource(R.string.harga_per, uangSatuan(harga / b.isi), satuanTampil(b.takar)), Modifier.padding(top = 8.dp),
                style = HurufKloply.kecil, color = w.teks3,
            )
        }
        TombolTeks(stringResource(R.string.setup_kemasan_lain), Modifier.offset(x = (-12).dp)) {
            kemasan = IsianHarga.dari(b, harga?.toDouble())
        }
    }
    LembarUntuk(kemasan) { i ->
        LembarHarga(
            b.nama, i,
            onTutup = {
                if (kemasan === i) {
                    kemasan = null
                    if (!i.sama(IsianHarga.dari(b, harga?.toDouble()))) lingkup.launch {
                        if (pesan.tanya(teks.getString(R.string.catat_belum_disimpan), teks.getString(R.string.catat_buka_lagi))) kemasan = i
                    }
                }
            },
            onSimpan = {
                val rp = i.hargaRp
                val isi = i.isiKemasan
                if (kemasan === i && rp != null && isi != null) {
                    kemasan = null
                    daftar.ubahHarga(b, i.satuan, isi, rp, i.bersihAkhir)
                    tulisan = uang(rp)
                }
            },
            onHapus = null, kemasanLain = daftar.kemasanDipakai,
        )
    }
}
