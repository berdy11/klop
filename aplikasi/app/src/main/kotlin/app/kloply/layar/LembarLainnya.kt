package app.kloply.layar

import android.content.ActivityNotFoundException
import android.content.Context
import android.database.SQLException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.kloply.Ekspor
import app.kloply.HasilBuka
import app.kloply.IsiCadangan
import app.kloply.JENIS_EXCEL
import app.kloply.JenisUsaha
import app.kloply.R
import app.kloply.Setelan
import app.kloply.SetupAwal
import app.kloply.Usaha
import app.kloply.bagikan
import app.kloply.mesin.bacaUang
import app.kloply.mesin.negara
import app.kloply.mesin.ribuan
import app.kloply.mesin.tulisExcel
import app.kloply.mesin.uang
import app.kloply.mesin.waktu
import app.kloply.salin
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianTeks
import app.kloply.tema.IsianUang
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.Panah
import app.kloply.tema.PilihanTunggal
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tulisSementara
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun LembarNamaUsaha(nama: String, onUbah: (String) -> Unit, onTutup: () -> Unit, onSimpan: () -> Unit) {
    var diminta by remember { mutableStateOf(false) }
    val siap = nama.isNotBlank()
    Lembar(
        stringResource(R.string.setup_nama), stringResource(R.string.lain_nama_ket), onTutup,
        kaki = {
            Kurangnya(if (siap) null else stringResource(R.string.setup_kurang_nama), diminta)
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap) { if (siap) onSimpan() else diminta = true }
        },
    ) {
        IsianTeks(stringResource(R.string.setup_nama), stringResource(R.string.setup_nama_contoh), nama, onUbah, papanNamaUsaha, Modifier.padding(top = 20.dp))
    }
}

/** [adaContoh]: masih ada menu contoh yang belum disentuh, jadi akibatnya ditulis sebelum disimpan. */
@Composable
internal fun LembarJenis(setup: SetupAwal, adaContoh: Boolean, onTutup: () -> Unit, onSimpan: (JenisUsaha, String) -> Unit) {
    val w = Kloply.warna
    var pilihan by rememberSaveable { mutableStateOf(setup.jenis) }
    var tulisan by rememberSaveable { mutableStateOf(setup.jenisLain) }
    var diminta by remember { mutableStateOf(false) }
    val kurang = when {
        pilihan == null -> R.string.setup_kurang_jenis
        pilihan == JenisUsaha.LAIN && tulisan.isBlank() -> R.string.setup_kurang_jenis_lain
        else -> null
    }
    Lembar(
        stringResource(R.string.lain_jenis), stringResource(R.string.lain_jenis_ket), onTutup,
        kaki = {
            Kurangnya(kurang?.let { stringResource(it) }, diminta)
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), kurang == null) {
                val j = pilihan
                if (kurang == null && j != null) onSimpan(j, tulisan) else diminta = true
            }
        },
    ) {
        Column(Modifier.padding(top = 20.dp).selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            JenisUsaha.entries.forEach { j -> KartuJenis(j, j == pilihan) { pilihan = j } }
        }
        if (pilihan == JenisUsaha.LAIN) {
            IsianTeks(
                stringResource(R.string.setup_jenis_lain), stringResource(R.string.setup_jenis_lain_contoh), tulisan, { tulisan = it },
                papanNamaUsaha, Modifier.padding(top = 20.dp),
            )
        }
        if (adaContoh && pilihan != null && pilihan?.kode != setup.terpasang) {
            Text(
                stringResource(if (pilihan == JenisUsaha.LAIN) R.string.lain_jenis_hapus else R.string.lain_jenis_contoh),
                Modifier.padding(top = 16.dp), style = HurufKloply.kecil, color = w.teks2,
            )
        }
    }
}

@Composable
internal fun LembarBatas(batas: String, onUbah: (String) -> Unit, onTutup: () -> Unit, onSimpan: () -> Unit) {
    var diminta by remember { mutableStateOf(false) }
    val nilai = bacaUang(batas)
    val kurang = when {
        batas.isBlank() -> R.string.lain_batas_kurang
        nilai == null -> R.string.lain_batas_angka
        else -> null
    }
    Lembar(
        stringResource(R.string.lain_batas), stringResource(R.string.lain_batas_ket), onTutup,
        kaki = {
            Kurangnya(kurang?.let { stringResource(it) }, diminta)
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), kurang == null) { if (kurang == null) onSimpan() else diminta = true }
        },
    ) {
        IsianUang(stringResource(R.string.lain_batas_label), stringResource(R.string.lain_batas_contoh, uang(Setelan.BATAS_AWAL)), batas, onUbah, Modifier.padding(top = 20.dp))
        UsulHarga(nilai, onUbah)
        if (nilai != null && nilai > negara.mataUang.batas * KALI_BESAR) {
            Text(stringResource(R.string.lain_batas_besar), Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = Kloply.warna.teks2)
        }
        if (nilai != Setelan.BATAS_AWAL) {
            TombolTeks(stringResource(R.string.lain_batas_kembali, uang(Setelan.BATAS_AWAL)), Modifier.padding(top = 4.dp).offset(x = (-12).dp)) {
                onUbah(uang(Setelan.BATAS_AWAL))
            }
        }
    }
}

/** Di atas 40 kali batas bawaannya (Rp1.000.000) hampir tidak ada bahan yang sampai ditandai [D]; angkanya sama dengan prototipe. */
private const val KALI_BESAR = 40

private enum class Cara { BAGIKAN, SIMPAN }

/** Isi filenya disebut beserta banyaknya, supaya bisa dicocokkan. Lembarnya tertutup setelah filenya jadi. */
@Composable
internal fun LembarEkspor(usaha: Usaha, onTutup: () -> Unit, onTersimpan: (String) -> Unit) {
    val konteks = LocalContext.current
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    val ekspor = remember { Ekspor(usaha) }
    var proses by remember { mutableStateOf<Cara?>(null) }
    var gagal by remember { mutableStateOf<Int?>(null) }

    /** Gagal menulis tidak menutup lembarnya, jadi bisa langsung diulang (butir 61). */
    fun jalankan(cara: Cara, kerja: suspend () -> Unit) {
        if (proses != null) return
        proses = cara
        gagal = null
        lingkup.launch {
            try {
                kerja()
            } catch (_: IOException) {
                gagal = R.string.ekspor_gagal
            } catch (_: ActivityNotFoundException) {
                gagal = R.string.ekspor_tanpa_aplikasi
            } finally {
                proses = null
            }
        }
    }

    val pilihTempat = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(JENIS_EXCEL)) { alamat ->
        if (alamat != null) {
            jalankan(Cara.SIMPAN) {
                withContext(Dispatchers.IO) { ekspor.tulisKe(konteks, alamat) }
                onTersimpan(teks.getString(R.string.ekspor_tersimpan))
            }
        }
    }

    Lembar(
        stringResource(R.string.lain_ekspor), stringResource(R.string.ekspor_ket), onTutup,
        kaki = {
            Kurangnya(gagal?.let { stringResource(it) }, true)
            TombolUtama(
                stringResource(if (proses == Cara.BAGIKAN) R.string.ekspor_proses else R.string.ekspor_bagikan), Modifier.fillMaxWidth(),
                proses = proses == Cara.BAGIKAN,
            ) {
                jalankan(Cara.BAGIKAN) {
                    val berkas = withContext(Dispatchers.IO) { ekspor.tulisSementara(konteks) }
                    bagikan(konteks, berkas, JENIS_EXCEL, teks.getString(R.string.ekspor_judul))
                    onTutup()
                }
            }
            TombolKedua(stringResource(if (proses == Cara.SIMPAN) R.string.ekspor_proses else R.string.ekspor_simpan), Modifier.fillMaxWidth()) {
                if (proses == null) {
                    try {
                        pilihTempat.launch(ekspor.namaBerkas)
                    } catch (_: ActivityNotFoundException) {
                        gagal = R.string.ekspor_tanpa_aplikasi
                    }
                }
            }
        },
    ) {
        Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BarisIsiFile(R.string.ekspor_hitungan, ekspor.banyakHitungan)
            BarisIsiFile(R.string.ekspor_catatan, ekspor.banyakCatatan)
            BarisIsiFile(R.string.ekspor_penjualan, ekspor.banyakPenjualan)
            BarisIsiFile(R.string.ekspor_menu, ekspor.banyakMenu)
            BarisIsiFile(R.string.ekspor_harga, ekspor.banyakHarga)
        }
        Text(stringResource(R.string.ekspor_catatan_file), Modifier.padding(top = 20.dp), style = HurufKloply.kecil, color = Kloply.warna.teks2)
    }
}

/** Isi file di samping isi HP ini, supaya jelas apa yang akan diganti. [hasil] null selama filenya dibaca. */
@Composable
internal fun LembarMasukkan(usaha: Usaha, hasil: HasilBuka?, onTutup: () -> Unit, onPilih: () -> Unit) {
    val w = Kloply.warna
    val lingkup = rememberCoroutineScope()
    var proses by remember { mutableStateOf(false) }
    var gagal by remember { mutableStateOf(false) }
    val file = (hasil as? HasilBuka.Siap)?.file
    val kini = remember { usaha.untukCadangan() }
    Lembar(
        stringResource(R.string.lain_masukkan),
        when {
            file == null -> if (hasil == null) stringResource(R.string.masukkan_membaca) else ""
            file.isi.namaUsaha.isEmpty() -> stringResource(R.string.masukkan_dibuat, waktu(file.dibuat.atZone(usaha.riwayat.zona)))
            else -> "${file.isi.namaUsaha}, ${stringResource(R.string.masukkan_dibuat, waktu(file.dibuat.atZone(usaha.riwayat.zona)))}"
        },
        onTutup,
        kaki = {
            Kurangnya(if (gagal) stringResource(R.string.masukkan_penuh) else null, true)
            if (file != null) {
                TombolUtama(stringResource(if (kini.milikSendiri) R.string.masukkan_ganti else R.string.masukkan_pakai), Modifier.fillMaxWidth(), proses = proses) {
                    if (!proses) {
                        proses = true
                        gagal = false
                        lingkup.launch {
                            try {
                                usaha.isiHp?.ganti(file.isi, kini)
                            } catch (_: SQLException) {
                                gagal = true
                            }
                            proses = false
                        }
                    }
                }
            } else if (hasil != null) {
                TombolUtama(stringResource(R.string.impor_file_lain), Modifier.fillMaxWidth(), onClick = onPilih)
            }
            TombolKedua(stringResource(R.string.umum_batal), Modifier.fillMaxWidth(), onClick = onTutup)
        },
    ) {
        if (hasil is HasilBuka.Gagal) Text(stringResource(hasil.sebab), Modifier.padding(top = 20.dp), style = HurufKloply.isi, color = w.teks)
        if (file != null) {
            Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                fun IsiCadangan.banyak() = listOf(hitungan.size, catatan.size, penjualan.size, menu.count { !it.arsip }, bahan.size)
                val hp = kini.banyak()
                listOf(R.string.ekspor_hitungan, R.string.ekspor_catatan, R.string.ekspor_penjualan, R.string.ekspor_menu, R.string.masukkan_bahan)
                    .zip(file.isi.banyak()).forEachIndexed { i, (nama, n) -> BarisIsiFile(nama, n, if (kini.milikSendiri) hp[i] else null) }
            }
            Text(
                stringResource(if (kini.milikSendiri) R.string.masukkan_akibat else R.string.masukkan_foto), Modifier.padding(top = 20.dp),
                style = HurufKloply.kecil, color = w.teks2,
            )
        }
    }
}

private fun Ekspor.tulisKe(konteks: Context, alamat: Uri) {
    val keluar = konteks.contentResolver.openOutputStream(alamat, "wt") ?: throw IOException("Tempatnya tidak bisa dibuka")
    keluar.buffered().use { tulisExcel(tabel(konteks.resources), it) }
}

@Composable
private fun BarisIsiFile(nama: Int, banyak: Int, diHp: Int? = null) {
    val w = Kloply.warna
    // Dengan huruf besar angkanya turun ke bawah namanya, supaya namanya tidak terpotong di tengah kata.
    FlowRow(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(stringResource(nama), Modifier.padding(end = 12.dp), style = HurufKloply.kecil, color = w.teks)
        Text(
            if (diHp == null) ribuan(banyak.toLong()) else stringResource(R.string.masukkan_banding, ribuan(banyak.toLong()), ribuan(diHp.toLong())),
            style = HurufKloply.kecil, color = w.teks2,
        )
    }
}

/** Nama paket tidak diterjemahkan. Teks lisensinya ikut di aplikasi, seperti yang diminta MIT, OFL, dan Apache. */
private enum class Lisensi(val nama: String, val jenis: String, val berkas: String) {
    COMPOSE("Jetpack Compose, AndroidX", "Apache License 2.0", "Apache-2.0.txt"),
    KOTLIN("Kotlin", "Apache License 2.0", "Apache-2.0.txt"),
    INTER("Inter", "SIL Open Font License 1.1", "Inter-OFL.txt"),
    PHOSPHOR("Phosphor Icons", "MIT License", "Phosphor-MIT.txt"),
    TESSERACT("Tesseract OCR, Tesseract4Android", "Apache License 2.0", "Apache-2.0.txt"),
    LEPTONICA("Leptonica", "BSD 2-Clause License", "Leptonica-BSD.txt"),
    LIBPNG("libpng", "PNG Reference Library License 2", "libpng.txt"),
    LIBJPEG("libjpeg", "Independent JPEG Group License", "libjpeg.txt"),
}

/** Teks lisensi dipotong per 70-an huruf; barisnya disambung supaya mengikuti lebar layar. Kata-katanya tidak berubah. */
internal fun sambungBaris(baris: Sequence<String>): String = buildString {
    baris.map { it.trim() }.forEach { b ->
        when {
            b.all { it == '-' } -> append("\n\n")
            // Baris pendek adalah judul atau akhir paragraf.
            b.length < 50 -> append(b).append('\n')
            else -> append(b).append(' ')
        }
    }
}.replace(Regex(" ?\n{2,}"), "\n\n").trim()

@Composable
internal fun LembarTentang(onTutup: () -> Unit) {
    val w = Kloply.warna
    val konteks = LocalContext.current
    var dibuka by rememberSaveable { mutableStateOf<Lisensi?>(null) }
    val l = dibuka
    if (l != null) {
        val isi = remember(l) { konteks.assets.open("lisensi/${l.berkas}").bufferedReader().useLines(::sambungBaris) }
        Lembar(
            l.nama, l.jenis, onTutup,
            kaki = { TombolKedua(stringResource(R.string.umum_kembali), Modifier.fillMaxWidth()) { dibuka = null } },
        ) { Text(isi, Modifier.padding(top = 20.dp), style = HurufKloply.keterangan, color = w.teks2) }
        return
    }
    Lembar(
        stringResource(R.string.tentang_judul), stringResource(R.string.tentang_versi, versiAplikasi()), onTutup,
        kaki = { TombolKedua(stringResource(R.string.umum_tutup), Modifier.fillMaxWidth(), onClick = onTutup) },
    ) {
        Text(stringResource(R.string.tentang_isi), Modifier.padding(top = 16.dp), style = HurufKloply.kecil, color = w.teks2)
        Text(
            stringResource(R.string.tentang_lisensi), Modifier.padding(top = 24.dp, bottom = 4.dp).semantics { heading() },
            style = HurufKloply.kartu, color = w.teks,
        )
        Lisensi.entries.forEach { x ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = stringResource(R.string.tentang_buka), role = Role.Button) { dibuka = x }
                    .heightIn(min = 56.dp)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(x.nama, style = HurufKloply.isi, color = w.teks)
                    Text(x.jenis, style = HurufKloply.keterangan, color = w.teks3)
                }
                Panah()
            }
        }
        InfoHp()
    }
}

@Composable
private fun InfoHp() {
    val w = Kloply.warna
    val konteks = LocalContext.current
    val versi = versiAplikasi()
    val info = remember { infoHp(konteks, versi) }
    val nama = stringResource(R.string.info_hp)
    var disalin by remember { mutableStateOf(false) }
    Text(nama, Modifier.padding(top = 24.dp).semantics { heading() }, style = HurufKloply.kartu, color = w.teks)
    Text(stringResource(R.string.info_hp_ket), Modifier.padding(top = 4.dp), style = HurufKloply.keterangan, color = w.teks2)
    // Isinya kode dan nama bahasa Inggris, jadi arahnya selalu dari kiri.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(info, Modifier.fillMaxWidth().padding(top = 8.dp), style = HurufKloply.keterangan, color = w.teks3)
    }
    TombolTeks(stringResource(if (disalin) R.string.info_hp_disalin else R.string.info_hp_salin), Modifier.offset(x = (-12).dp)) {
        salin(konteks, nama, info)
        disalin = true
    }
}

@Composable
internal fun versiAplikasi(): String {
    val konteks = LocalContext.current
    return remember { konteks.packageManager.getPackageInfo(konteks.packageName, 0).versionName.orEmpty() }
}
