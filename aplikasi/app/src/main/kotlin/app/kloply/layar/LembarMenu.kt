package app.kloply.layar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.Kelompok
import app.kloply.R
import app.kloply.mesin.Modal
import app.kloply.mesin.angka
import app.kloply.mesin.hitungUntung
import app.kloply.mesin.isiPasti
import app.kloply.mesin.jumlah
import app.kloply.mesin.koma
import app.kloply.mesin.negara
import app.kloply.mesin.ribuan
import app.kloply.mesin.satuanSah
import app.kloply.mesin.satuanTampil
import app.kloply.mesin.setara
import app.kloply.mesin.uang
import app.kloply.mesin.uangSatuan
import app.kloply.mesin.usulIsiKemasan
import app.kloply.samaNama
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianTeks
import app.kloply.tema.IsianUang
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.PilihanCari
import app.kloply.tema.PilihanSatuan
import app.kloply.tema.PilihanTunggal
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.denganHpp
import app.kloply.tema.goyang
import app.kloply.tema.hurufBesar

/** Koreksi otomatis dimatikan: "Kedai" pernah berubah sendiri menjadi "Jessi". */
internal val papanNama = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, autoCorrectEnabled = false, imeAction = ImeAction.Done)

/** Satu hal yang kurang, di atas tombol utamanya (butir 62). */
@Composable
internal fun Kurangnya(teks: String?, diminta: Boolean) {
    val w = Kloply.warna
    if (teks != null) {
        Text(
            teks, Modifier.fillMaxWidth().goyang(diminta), style = HurufKloply.kecil,
            color = if (diminta) w.sedangTeks else w.teks2, textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun JudulIsian(teks: String) =
    Text(teks, Modifier.padding(top = 20.dp, bottom = 8.dp), style = HurufKloply.kecil, color = Kloply.warna.teks)

/**
 * Harga di bawah Rp500 hampir pasti kurang tiga nol (butir 87) [D]; tetap boleh disimpan. Hanya untuk mata uang yang harganya memang
 * ribuan: 4 dolar atau 300 yen harga yang wajar.
 */
@Composable
internal fun UsulHarga(harga: Long?, onPakai: (String) -> Unit) {
    if (harga != null && harga < negara.mataUang.kurangNol) {
        TombolKedua(stringResource(R.string.harga_usul, uang(harga * 1000)), Modifier.padding(top = 8.dp)) { onPakai(uang(harga * 1000)) }
    }
}

/** Rincian satu menu: harga jual, untung, dan dari mana modalnya. */
@Composable
fun LembarMenu(
    isian: IsianMenu,
    modal: Modal,
    onTutup: () -> Unit,
    onSimpan: () -> Unit,
    onResep: () -> Unit,
    onNama: () -> Unit,
    onHapus: () -> Unit,
) {
    val w = Kloply.warna
    var diminta by remember(isian) { mutableStateOf(false) }
    val salah = isian.hargaSalah
    fun lanjut(aksi: () -> Unit) = if (salah) diminta = true else aksi()
    Lembar(
        isian.nama,
        when (modal) {
            is Modal.Ada -> stringResource(R.string.menu_modal_porsi, uang(modal.rp))
            is Modal.HargaKurang -> stringResource(R.string.menu_harga_kurang)
            Modal.BelumAda -> stringResource(R.string.menu_tanpa_resep)
        },
        onTutup,
        kaki = {
            Kurangnya(if (salah) stringResource(R.string.kurang_harga_angka) else null, diminta)
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = !salah) { lanjut(onSimpan) }
            TombolKedua(
                stringResource(if (modal == Modal.BelumAda) R.string.menu_isi_resep else R.string.menu_ubah_resep), Modifier.fillMaxWidth(),
            ) { lanjut(onResep) }
        },
    ) {
        IsianUang(
            stringResource(R.string.menu_harga_jual), stringResource(R.string.menu_harga_contoh, uang(setara(20_000))), isian.harga, { isian.harga = it },
            Modifier.padding(top = 20.dp),
        )
        UsulHarga(isian.hargaJual) { isian.harga = it }
        val harga = isian.hargaJual
        if (harga != null && modal is Modal.Ada) {
            val u = hitungUntung(harga, modal.rp)
            Text(
                stringResource(if (u.rugi) R.string.menu_rugi else R.string.menu_untung, uang(u.besarnya), u.persenModal),
                Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = if (u.rugi) w.sedangTeks else w.teks2,
            )
        }
        if (modal is Modal.HargaKurang) {
            Text(
                stringResource(R.string.menu_harga_kurang_isi, modal.bahan.joinToString(koma)),
                Modifier.padding(top = 16.dp), style = HurufKloply.kecil, color = w.teks2,
            )
        }
        if (modal is Modal.Ada) {
            Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                modal.rincian.forEach { r -> BarisModal(r.nama, jumlah(r.jumlah, r.satuan), uang(r.nilaiRp)) }
                BarisModal(denganHpp(stringResource(R.string.menu_modal)), null, uang(modal.rp))
            }
        }
        FlowRow(Modifier.padding(top = 12.dp).offset(x = (-12).dp)) {
            TombolTeks(stringResource(R.string.menu_ubah_nama)) { lanjut(onNama) }
            TombolTeks(stringResource(R.string.menu_hapus), onClick = onHapus)
        }
    }
}

/** Baris jumlah ([takaran] null) ditulis lebih tebal. */
@Composable
internal fun BarisModal(nama: String, takaran: String?, nilai: String) = BarisModal(AnnotatedString(nama), takaran, nilai)

@Composable
private fun BarisModal(nama: AnnotatedString, takaran: String?, nilai: String) {
    val w = Kloply.warna
    val gaya = if (takaran == null) HurufKloply.angka else HurufKloply.kecil
    val tumpuk = hurufBesar()
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(nama, style = gaya, color = w.teks)
            if (takaran != null) Text(takaran, style = HurufKloply.kecil, color = w.teks3)
            if (tumpuk) Text(nilai, style = gaya, color = w.teks)
        }
        if (!tumpuk) Text(nilai, style = gaya, color = w.teks)
    }
}

/** Menu baru, atau mengubah nama dan kelompok menu yang sudah ada. */
@Composable
fun LembarNamaMenu(
    isian: IsianMenu,
    namaDipakai: Boolean,
    onTutup: () -> Unit,
    onSimpan: () -> Unit,
    /** Kelompok sebelum diubah, bila menunya sudah pernah terjual. */
    kelompokLama: Kelompok? = null,
) {
    var diminta by remember(isian) { mutableStateOf(false) }
    val baru = isian.id == null
    val kurang = when {
        isian.nama.isBlank() -> R.string.kurang_nama
        namaDipakai -> R.string.menu_nama_dipakai
        baru && isian.hargaSalah -> R.string.kurang_harga_angka
        else -> null
    }
    Lembar(
        stringResource(if (baru) R.string.menu_tambah else R.string.menu_ubah_nama), null, onTutup,
        kaki = {
            Kurangnya(kurang?.let { stringResource(it) }, diminta || kurang == R.string.menu_nama_dipakai)
            TombolUtama(
                stringResource(if (baru) R.string.umum_tambah else R.string.umum_simpan), Modifier.fillMaxWidth(), siap = kurang == null,
            ) { if (kurang == null) onSimpan() else diminta = true }
        },
    ) {
        IsianTeks(
            stringResource(R.string.menu_nama), stringResource(R.string.menu_nama_contoh), isian.nama, { isian.nama = it },
            papanNama, Modifier.padding(top = 20.dp),
        )
        JudulIsian(stringResource(R.string.menu_kelompok))
        val nama = Kelompok.entries.associateWith { stringResource(it.nama) }
        PilihanTunggal(nama.values.toList(), nama[isian.kelompok], { p -> isian.kelompok = nama.entries.first { it.value == p }.key })
        // Hasil menu engineering sangat bergantung pada kelompoknya (01_mekanisme.md §10).
        if (kelompokLama != null && kelompokLama != isian.kelompok) {
            Text(
                stringResource(R.string.menu_pindah, nama.getValue(kelompokLama), nama.getValue(isian.kelompok)),
                Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite }, style = HurufKloply.kecil, color = Kloply.warna.sedangTeks,
            )
        }
        if (baru) {
            IsianUang(
                stringResource(R.string.menu_harga_jual), stringResource(R.string.menu_menyusul), isian.harga, { isian.harga = it },
                Modifier.padding(top = 20.dp),
            )
            UsulHarga(isian.hargaJual) { isian.harga = it }
        }
    }
}

internal val satuanTakar = listOf("gram", "ml", "butir", "potong", "lembar", "ikat", "set")

/** Mengetik nama sekaligus mencari: bahan yang sudah ada cukup diketuk sekali. */
@Composable
fun LembarTambahBahan(
    nama: String,
    takar: String?,
    /** Bahan yang sudah pernah dipakai dan belum ada di resep ini. */
    tersedia: List<String>,
    sudahAda: Boolean,
    onNama: (String) -> Unit,
    onTakar: (String) -> Unit,
    onTutup: () -> Unit,
    onPakai: (String) -> Unit,
    onBaru: () -> Unit,
    takarLain: List<String> = emptyList(),
) {
    var diminta by remember { mutableStateOf(false) }
    val cocok = tersedia.filter { it.contains(nama.trim(), ignoreCase = true) }
    val sama = tersedia.find { samaNama(it, nama) }
    val kurang = when {
        nama.isBlank() -> if (tersedia.isEmpty()) R.string.kurang_nama else R.string.bahan_pilih
        sudahAda -> R.string.bahan_sudah_ada
        sama == null && takar == null -> R.string.kurang_satuan
        sama == null && !satuanSah(takar.orEmpty()) -> R.string.kurang_satuan_nama
        else -> null
    }
    Lembar(
        stringResource(R.string.resep_tambah), null, onTutup,
        kaki = {
            Kurangnya(kurang?.let { stringResource(it) }, diminta || kurang == R.string.bahan_sudah_ada)
            TombolUtama(stringResource(R.string.umum_tambah), Modifier.fillMaxWidth(), siap = kurang == null) {
                if (kurang != null) diminta = true else if (sama != null) onPakai(sama) else onBaru()
            }
        },
    ) {
        IsianTeks(
            stringResource(R.string.bahan_nama), stringResource(R.string.bahan_nama_contoh), nama, onNama,
            papanNama, Modifier.padding(top = 20.dp),
        )
        if (cocok.isNotEmpty()) {
            JudulIsian(stringResource(R.string.bahan_tersedia))
            PilihanCari(cocok, null, onPakai, cari = false)
        }
        if (nama.isNotBlank() && sama == null && !sudahAda) {
            JudulIsian(stringResource(R.string.bahan_takar))
            PilihanSatuan((satuanTakar + takarLain).distinct(), takar, onTakar)
        }
    }
}

/** Harga belanja satu bahan, dipakai di semua resep yang memakainya. */
@Composable
fun LembarHarga(
    nama: String,
    isian: IsianHarga,
    onTutup: () -> Unit,
    onSimpan: () -> Unit,
    /** Null bila lembarnya dibuka dari luar resep. */
    onHapus: (() -> Unit)?,
    /** Kemasan yang pernah dipakai di bahan lain. */
    kemasanLain: List<String> = emptyList(),
    /** Membuka resep masaknya, untuk bahan yang ternyata dibuat sendiri. */
    onBuatan: (() -> Unit)? = null,
) {
    val w = Kloply.warna
    var diminta by remember(isian) { mutableStateOf(false) }
    val pasti = isiPasti(isian.satuan, isian.takar) != null
    val pilihan = remember(isian) { (listOf(isian.kemasan).filter(::satuanSah) + satuanUmum + kemasanLain).distinct().sorted() }
    val kurang = when {
        isian.harga.isBlank() -> R.string.kurang_harga
        isian.hargaRp == null -> R.string.kurang_harga_angka
        !satuanSah(isian.satuan) -> R.string.kurang_satuan_nama
        isian.isiKemasan == null -> R.string.kurang_isi
        isian.ditimbang && isian.hasilTimbang == null -> R.string.kurang_timbang
        else -> null
    }
    Lembar(
        nama, stringResource(R.string.bahan_harga_ket), onTutup,
        kaki = {
            Kurangnya(kurang?.let { stringResource(it) }, diminta)
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = kurang == null) {
                if (kurang == null) onSimpan() else diminta = true
            }
        },
    ) {
        IsianUang(
            stringResource(R.string.bahan_harga), stringResource(R.string.bahan_harga_contoh, uang(setara(58_000))), isian.harga, { isian.harga = it },
            Modifier.padding(top = 20.dp),
        )
        UsulHarga(isian.hargaRp) { isian.harga = it }
        if (onBuatan != null) TombolTeks(stringResource(R.string.buatan_buka), Modifier.padding(top = 4.dp).offset(x = (-12).dp), onClick = onBuatan)
        JudulIsian(stringResource(R.string.bahan_kemasan))
        PilihanSatuan(pilihan, isian.kemasan, { isian.kemasan = it })
        if (!pasti && satuanSah(isian.satuan)) {
            IsianTeks(
                stringResource(R.string.bahan_isi, satuanTampil(isian.satuan), satuanTampil(isian.takar, 2.0)), stringResource(R.string.bahan_isi_contoh, ribuan(1_000)), isian.isi,
                { isian.isi = it }, KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done), Modifier.padding(top = 20.dp),
            )
            isian.isiKemasan?.let { usulIsiKemasan(it, isian.takar) }?.let { usul ->
                TombolKedua(stringResource(R.string.harga_usul, jumlah(usul, isian.takar)), Modifier.padding(top = 8.dp)) { isian.isi = angka(usul) }
            }
        }
        isian.perSatuan?.let {
            Text(
                stringResource(R.string.harga_per, uangSatuan(it), satuanTampil(isian.takar)), Modifier.padding(top = 12.dp),
                style = HurufKloply.kecil, color = w.teks3,
            )
        }
        // Hanya bahan yang ditimbang yang punya sisa potongan; ayam dihitung per potong (01_mekanisme.md §4).
        if (isian.takar == "gram") HasilBersih(isian)
        if (onHapus != null) TombolTeks(stringResource(R.string.resep_hapus), Modifier.padding(top = 12.dp).offset(x = (-12).dp), onClick = onHapus)
    }
}
