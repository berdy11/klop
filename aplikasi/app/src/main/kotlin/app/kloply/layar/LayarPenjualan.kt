package app.kloply.layar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.BelumCocok
import app.kloply.BukuPenjualan
import app.kloply.BukuTambahan
import app.kloply.DaftarMenu
import app.kloply.IsianJual
import app.kloply.Kelompok
import app.kloply.Penjualan
import app.kloply.R
import app.kloply.Terjual
import app.kloply.gabungkan
import app.kloply.mesin.Rentang
import app.kloply.mesin.ribuan
import app.kloply.mesin.rupiah
import app.kloply.mesin.tanggalRentang
import app.kloply.nilaiJual
import app.kloply.tema.BilahSub
import app.kloply.tema.Bunyi
import app.kloply.tema.ChipPilihan
import app.kloply.tema.GambarKosong
import app.kloply.tema.HurufKloply
import app.kloply.tema.Ilustrasi
import app.kloply.tema.IsianLangkah
import app.kloply.tema.IsianTeks
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarUntuk
import app.kloply.tema.Panah
import app.kloply.tema.PesanBawah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.goyang
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi
import app.kloply.tema.tanya
import kotlinx.coroutines.launch

private const val SEHALAMAN = 20

/** Satu baris yang bisa diisi: menu sekarang, atau menu yang sudah dihapus tetapi ada di catatan lama. */
internal data class BarisJual(val id: String, val nama: String, val harga: Long?)

internal fun barisJual(daftar: DaftarMenu, lama: Penjualan?): List<BarisJual> {
    val dulu = lama?.isi?.associateBy { it.menuId }.orEmpty()
    return daftar.menu.map { BarisJual(it.id, it.nama, dulu[it.id]?.harga ?: it.hargaJual) } +
        dulu.values.filter { daftar.menu(it.menuId) == null }.map { BarisJual(it.menuId, it.nama, it.harga) }
}

internal fun terjual(baris: List<BarisJual>, isian: IsianJual): List<Terjual> =
    baris.mapNotNull { b -> isian.jumlah(b.id)?.let { Terjual(b.id, b.nama, it, b.harga) } }

/** Rekap penjualan per menu. Setiap angka langsung tersimpan sebagai isian yang bisa dilanjutkan. */
@Composable
fun LayarPenjualan(
    buku: BukuPenjualan,
    daftar: DaftarMenu,
    isian: IsianJual,
    pesan: SnackbarHostState,
    onKembali: () -> Unit,
    onFile: () -> Unit = {},
    onFoto: () -> Unit = {},
    onTempel: () -> Unit = {},
    tambahan: BukuTambahan = remember { BukuTambahan() },
    /** Yang disimpan, dan cara mengurungkannya. */
    onTersimpan: (Penjualan, () -> Unit) -> Unit,
) {
    val w = Kloply.warna
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    val umpan = Kloply.umpan
    var cari by rememberSaveable { mutableStateOf("") }
    var banyak by rememberSaveable { mutableIntStateOf(SEHALAMAN) }
    var diminta by remember { mutableStateOf(false) }
    var bentrok by remember { mutableStateOf<List<Penjualan>>(emptyList()) }
    var menuBaru by rememberSaveable(stateSaver = IsianMenu.Penyimpan) { mutableStateOf<IsianMenu?>(null) }
    val lama = buku.isi.find { it.id == isian.ubahId }

    val baris = barisJual(daftar, lama)
    val terjual = terjual(baris, isian)
    val porsi = terjual.sumOf { it.jumlah }
    val salah = baris.firstOrNull { isian.salah(it.id) }
    val kurang = when {
        salah != null -> stringResource(R.string.jual_kurang_angka, salah.nama)
        porsi == 0L -> stringResource(R.string.jual_kurang_isi)
        else -> null
    }

    fun ubah(aksi: () -> Unit) {
        aksi()
        buku.simpanDraf(isian)
    }

    fun simpan(isi: List<Terjual>, buang: List<Penjualan>, belum: List<BelumCocok> = lama?.belum.orEmpty()) {
        val baru = buku.baru(isian.rentang, isi, belum).let { if (lama == null) it else it.copy(id = lama.id, saat = lama.saat) }
        val diganti = buang + listOfNotNull(lama)
        val urungkan = buku.simpan(baru, diganti)
        val lepasJejak = tambahan.diubah(diganti, listOf(baru))
        if (lama == null) buku.hapusDraf()
        onTersimpan(baru) {
            urungkan()
            lepasJejak()
            // Angka yang sudah diketik dikembalikan sebagai isian, bukan ikut hilang.
            buku.simpanDraf(isian)
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onKembali) {
            Text(stringResource(R.string.jual_bilah), style = HurufKloply.kartu, color = w.teks)
        }
        Column(Modifier.weight(1f).pudarBawah().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            val tepi = Modifier.padding(horizontal = sisi())
            Text(
                if (lama == null) stringResource(R.string.jual_tanya) else stringResource(R.string.jual_ubah_judul, tanggalRentang(isian.rentang)),
                tepi.padding(top = 12.dp).semantics { heading() }, style = HurufKloply.layar, color = w.teks,
            )
            Text(stringResource(R.string.jual_ket), tepi.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2)
            if (lama == null) {
                CaraCepatJual(onFile, onFoto, onTempel, tepi.padding(top = 20.dp))
                PilihTanggal(buku, isian.rentang) { r -> ubah { isian.rentang = r } }
                val ada = buku.bentrok(isian.rentang, null)
                Text(
                    when {
                        ada.isEmpty() -> stringResource(R.string.jual_untuk, tanggalRentang(isian.rentang))
                        ada.singleOrNull()?.rentang == isian.rentang ->
                            stringResource(R.string.jual_sudah_ada, tanggalRentang(isian.rentang), ribuan(ada.single().porsi))
                        else -> stringResource(R.string.jual_sebagian_ada, ada.joinToString(", ") { tanggalRentang(it.rentang) })
                    },
                    tepi.padding(top = 8.dp), style = HurufKloply.kecil, color = if (ada.isEmpty()) w.teks3 else w.sedangTeks,
                )
            }
            if (baris.size > SEHALAMAN) {
                IsianTeks(
                    stringResource(R.string.menu_cari), stringResource(R.string.menu_nama_contoh), cari, { cari = it },
                    KeyboardOptions(imeAction = ImeAction.Search), tepi.padding(top = 20.dp),
                )
            }
            val cocok = baris.filter { it.nama.contains(cari.trim(), ignoreCase = true) }
            val tampil = cocok.take(banyak)
            Column(tepi.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
                if (tampil.isEmpty()) KosongMenu(baris.isEmpty())
                tampil.forEachIndexed { i, b ->
                    key(b.id) { BarisIsi(b, isian, i == tampil.lastIndex, { t -> ubah { isian.tulis(b.id, t) } }) { ubah { isian.geser(b.id, it) } } }
                }
                if (cocok.size > banyak) {
                    TombolKedua(
                        stringResource(R.string.catat_lihat_lagi, minOf(SEHALAMAN, cocok.size - banyak)),
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    ) { banyak += SEHALAMAN }
                }
            }
            if (!LokalKepala.current) TombolKedua(stringResource(R.string.menu_tambah), tepi.padding(top = 12.dp).fillMaxWidth()) {
                pesan.currentSnackbarData?.dismiss()
                menuBaru = IsianMenu(null, true, "", Kelompok.KOPI, "")
            }
            if (lama == null && isian.teks.isNotEmpty()) {
                TombolTeks(stringResource(R.string.jual_kosongkan), tepi.padding(top = 8.dp).offset(x = (-12).dp)) {
                    val semula = isian.teks.toMap()
                    umpan(Bunyi.HAPUS)
                    ubah { isian.ganti(emptyMap()) }
                    lingkup.launch {
                        if (pesan.tanya(teks.getString(R.string.jual_dikosongkan), teks.getString(R.string.umum_urungkan))) ubah { isian.ganti(semula) }
                    }
                }
            }
        }
        PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).padding(horizontal = sisi()))
        KakiLayar {
            Text(
                kurang ?: ringkasan(porsi, nilaiJual(terjual)), Modifier.fillMaxWidth().goyang(kurang != null && diminta), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading),
                color = if (kurang != null && (diminta || salah != null)) w.sedangTeks else w.teks2, textAlign = TextAlign.Center,
            )
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = kurang == null) {
                val ada = buku.bentrok(isian.rentang, isian.ubahId)
                when {
                    kurang != null -> diminta = true
                    ada.isEmpty() -> simpan(terjual, emptyList())
                    else -> bentrok = ada
                }
            }
        }
    }

    LembarUntuk(bentrok.takeIf { it.isNotEmpty() }) { ada ->
        LembarBentrok(
            ada, isian.rentang, porsi, onTutup = { bentrok = emptyList() },
            onGanti = { if (bentrok.isNotEmpty()) { val b = bentrok; bentrok = emptyList(); simpan(terjual, b) } },
            onTambah = {
                bentrok.singleOrNull()?.let { b -> bentrok = emptyList(); simpan(gabungkan(b.isi, terjual), listOf(b), b.belum + lama?.belum.orEmpty()) }
            },
        )
    }
    LembarUntuk(menuBaru) { i ->
        LembarNamaMenu(
            i, menuBaru === i && daftar.cariMenu(i.nama) != null, onTutup = { menuBaru = null },
            onSimpan = {
                if (menuBaru === i) {
                    menuBaru = null
                    daftar.tambahMenu(i.nama.trim(), i.kelompok, i.hargaJual)
                    umpan(Bunyi.TAMBAH)
                    // Menu baru ada di akhir daftar, tepat di atas tombol yang tadi diketuk.
                    cari = ""
                    banyak = maxOf(banyak, daftar.menu.size)
                }
            },
        )
    }
}

@Composable
private fun ringkasan(porsi: Long, nilai: Long?) =
    if (nilai == null || LokalKepala.current) stringResource(R.string.jual_porsi, ribuan(porsi))
    else stringResource(R.string.jual_porsi_nilai, ribuan(porsi), rupiah(nilai))

/** Hari ini, kemarin, total seminggu, lalu hari lain dalam seminggu terakhir, untuk rekap yang tertinggal. */
@Composable
private fun PilihTanggal(buku: BukuPenjualan, terpilih: Rentang, onPilih: (Rentang) -> Unit) {
    val hariIni = buku.hariIni()
    val akhir = buku.terakhir()
    val kemarin = stringResource(R.string.jual_kemarin)
    val pilihan = buildList {
        add(Rentang(hariIni) to stringResource(R.string.catat_hari))
        add(Rentang(hariIni.minusDays(1)) to kemarin)
        add(Rentang(akhir.minusDays(6), akhir) to stringResource(R.string.jual_seminggu))
        for (n in 2L..6L) Rentang(hariIni.minusDays(n)).let { add(it to tanggalRentang(it)) }
        // Isian yang ditunda lama tetap memakai tanggal aslinya.
        if (none { it.first == terpilih }) add(0, terpilih to tanggalRentang(terpilih))
    }
    Row(
        Modifier.padding(top = 20.dp).horizontalScroll(rememberScrollState()).padding(horizontal = sisi()).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) { pilihan.forEach { (r, nama) -> ChipPilihan(nama, r == terpilih) { onPilih(r) } } }
}

@Composable
internal fun KosongMenu(belumAda: Boolean) {
    val w = Kloply.warna
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (belumAda) GambarKosong(Ilustrasi.MENU, Modifier.padding(bottom = 16.dp))
        Text(
            stringResource(if (belumAda) R.string.jual_tanpa_menu else R.string.menu_tidak_ketemu),
            style = HurufKloply.angka, color = w.teks, textAlign = TextAlign.Center,
        )
        if (belumAda) {
            Text(
                stringResource(R.string.jual_tanpa_menu_ket), Modifier.padding(top = 4.dp),
                style = HurufKloply.kecil, color = w.teks2, textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun BarisIsi(b: BarisJual, isian: IsianJual, terakhir: Boolean, onTulis: (String) -> Unit, onGeser: (Int) -> Unit) {
    val w = Kloply.warna
    val tumpuk = hurufBesar()
    val pengatur: @Composable (Modifier) -> Unit = { m ->
        IsianLangkah(
            isian.teks(b.id), onTulis, stringResource(R.string.jual_terjual, b.nama), null,
            stringResource(R.string.resep_kurangi, b.nama), stringResource(R.string.resep_tambahkan, b.nama), onGeser, m,
            bisaKurang = isian.teks(b.id).isNotEmpty(), papan = KeyboardType.Number, terakhir = terakhir,
        )
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 20.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(b.nama, Modifier.weight(1f), style = HurufKloply.isi, color = w.teks)
            if (!tumpuk) pengatur(Modifier.width(164.dp))
        }
        if (tumpuk) pengatur(Modifier.fillMaxWidth().padding(horizontal = 12.dp))
        val jumlah = isian.jumlah(b.id)
        val catatan = when {
            isian.salah(b.id) -> stringResource(R.string.jual_isi_bulat)
            // Hampir pasti kelebihan nol [D]; tetap boleh disimpan.
            jumlah != null && jumlah > 9_999 -> stringResource(R.string.jual_banyak_sekali, ribuan(jumlah))
            else -> null
        }
        if (catatan != null) {
            Text(catatan, Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp), style = HurufKloply.kecil, color = w.sedangTeks)
        }
    }
}

/** Tanggal yang sama tidak pernah dihitung dua kali: diganti, atau ditambahkan bila tanggalnya persis sama. */
@Composable
internal fun LembarBentrok(
    ada: List<Penjualan>,
    rentang: Rentang,
    porsi: Long,
    onTutup: () -> Unit,
    onGanti: () -> Unit,
    onTambah: () -> Unit,
) {
    val sama = ada.singleOrNull()?.takeIf { it.rentang == rentang }
    Lembar(
        if (sama != null) stringResource(R.string.jual_bentrok_judul, tanggalRentang(rentang)) else stringResource(R.string.jual_bentrok_judul_sebagian),
        if (sama != null) stringResource(R.string.jual_bentrok_sama, ribuan(sama.porsi), ribuan(porsi))
        else stringResource(R.string.jual_bentrok_sebagian),
        onTutup,
        kaki = {
            TombolUtama(stringResource(R.string.jual_ganti), Modifier.fillMaxWidth(), onClick = onGanti)
            if (sama != null) TombolKedua(stringResource(R.string.jual_tambahkan), Modifier.fillMaxWidth(), onClick = onTambah)
            else TombolKedua(stringResource(R.string.umum_kembali), Modifier.fillMaxWidth(), onClick = onTutup)
        },
    ) {
        if (sama == null) {
            Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ada.forEach { BarisPorsi(tanggalRentang(it.rentang), it.porsi) }
            }
        }
    }
}

/** Isi satu catatan penjualan, sebelum diputuskan mau diubah. */
@Composable
fun LembarPenjualan(p: Penjualan, onTutup: () -> Unit, onUbah: () -> Unit) {
    Lembar(
        stringResource(R.string.jual_ubah_judul, tanggalRentang(p.rentang)), ringkasan(p.porsi, p.rupiah), onTutup,
        kaki = { TombolKedua(stringResource(R.string.jual_ubah), Modifier.fillMaxWidth(), onClick = onUbah) },
    ) {
        Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            p.isi.forEach { BarisPorsi(it.nama, it.jumlah) }
        }
        if (p.belum.isNotEmpty()) {
            Text(stringResource(R.string.impor_sisa), Modifier.padding(top = 24.dp), style = HurufKloply.kecil, color = Kloply.warna.teks2)
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { p.belum.forEach { BarisPorsi(it.nama, it.jumlah) } }
        }
    }
}

/** Semua tanggal dari satu laporan kasir. */
@Composable
fun LembarRombongan(isi: List<Penjualan>, onTutup: () -> Unit, onLihat: (Penjualan) -> Unit) {
    val w = Kloply.warna
    Lembar(
        stringResource(R.string.jual_ubah_judul, tanggalRentang(Rentang(isi.first().rentang.dari, isi.maxOf { it.rentang.sampai }))), stringResource(R.string.impor_lihat_hari), onTutup, kaki = {},
    ) {
        Column(Modifier.padding(top = 12.dp)) {
            isi.forEach { p ->
                Row(
                    Modifier.fillMaxWidth().clickable(role = Role.Button) { onLihat(p) }.heightIn(min = 56.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(tanggalRentang(p.rentang), Modifier.weight(1f), style = HurufKloply.isi, color = w.teks)
                    Text(stringResource(R.string.jual_porsi, ribuan(p.porsi)), style = HurufKloply.angka, color = w.teks)
                    Panah()
                }
            }
        }
    }
}

@Composable
internal fun BarisPorsi(nama: String, porsi: Long) {
    val w = Kloply.warna
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(nama, Modifier.weight(1f), style = HurufKloply.isi, color = w.teks)
        Text(stringResource(R.string.jual_porsi, ribuan(porsi)), style = HurufKloply.angka, color = w.teks)
    }
}
