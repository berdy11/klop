package app.kloply.layar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kloply.BATAS_CABANG
import app.kloply.Cabang
import app.kloply.R
import app.kloply.Usaha
import app.kloply.diJalan
import app.kloply.mesin.hariTanggalPendek
import app.kloply.samaNama
import app.kloply.tambahCabang
import app.kloply.tema.BilahSub
import app.kloply.tema.Bunyi
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianTeks
import app.kloply.tema.JudulBagian
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarUntuk
import app.kloply.tema.PesanBawah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolBahaya
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.kaca
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi

private enum class LembarCabang { TAMBAH, UBAH, TUTUP }

/**
 * Menambah, menamai, dan menutup cabang. Tidak ada tombol hapus: laporan cabang yang ditutup tetap bisa dibuka. Cabang yang ditutup tidak bisa
 * dibuka lagi, karena server tidak menerimanya; yang salah tekan memakai "Urungkan" sebelum penutupannya dikirim.
 * [kepala]: kepala cabang di halaman cabangnya; null di rakitan tanpa server, jadi tidak ada tombol mati.
 */
@Composable
fun LayarCabang(
    usaha: Usaha,
    onKembali: () -> Unit,
    /** Membuka cabang ini di Beranda. */
    onBuka: (String) -> Unit,
    /** Cabang yang sedang dibuka baru saja ditutup. Isinya kabar untuk layar cabang yang berikutnya. */
    onDitutup: (String, (Usaha) -> Unit) -> Unit,
    kabari: (String, Int, () -> Unit) -> Unit,
    pesan: SnackbarHostState,
    kepala: (@Composable (Cabang) -> Unit)? = null,
) {
    val w = Kloply.warna
    val samping = sisi()
    val teks = LocalResources.current
    val umpan = Kloply.umpan
    var terbuka by rememberSaveable { mutableStateOf<LembarCabang?>(null) }
    var dipilih by rememberSaveable { mutableStateOf("") }
    // Halaman satu cabang. Kosong: daftarnya.
    var rinci by rememberSaveable { mutableStateOf("") }
    // Ketikan tetap ada setelah lembarnya tertutup, supaya bisa dibuka lagi (butir 86).
    var namaKini by rememberSaveable { mutableStateOf("") }
    var namaBaru by rememberSaveable { mutableStateOf("") }
    val buka = usaha.cabangBuka
    val tutup = usaha.semuaCabang.filter { it.ditutup != null }
    val boleh = usaha.bolehTambahCabang(maxOf(buka.size, 1))
    val paket = LokalPaket.current

    fun simpan(l: LembarCabang, aksi: () -> Unit) {
        if (terbuka != l) return
        terbuka = null
        aksi()
    }

    fun tutupIsian(l: LembarCabang, berubah: Boolean) {
        if (terbuka != l) return
        terbuka = null
        if (berubah) kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { terbuka = l }
    }

    val satu = buka.find { it.id == rinci }
    BackHandler(satu != null) { rinci = "" }
    if (satu != null) SatuCabang(satu, { rinci = "" }, pesan, kepala, if (buka.size > 1) ({ dipilih = satu.id; terbuka = LembarCabang.TUTUP }) else null) {
        dipilih = satu.id
        namaKini = satu.nama
        terbuka = LembarCabang.UBAH
    } else Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onKembali) {
            Text(stringResource(R.string.cabang_judul), Modifier.weight(1f).semantics { heading() }, style = HurufKloply.layar, color = w.teks)
        }
        Column(
            Modifier.weight(1f).pudarBawah().verticalScroll(rememberScrollState()).padding(start = samping, end = samping, top = 8.dp, bottom = 32.dp),
        ) {
            if (usaha.semuaCabang.isEmpty()) {
                Column(Modifier.fillMaxWidth().kaca(SudutKartu).padding(24.dp)) {
                    Text(stringResource(R.string.cabang_kosong), style = HurufKloply.kartu, color = w.teks)
                    Text(stringResource(R.string.cabang_kosong_ket), Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2)
                }
            } else {
                Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                    buka.forEach { c ->
                        BarisBuka(c.nama, stringResource(if (c.id == usaha.cabang) R.string.cabang_dibuka else R.string.cabang_ketuk)) { rinci = c.id }
                    }
                }
            }
            if (tutup.isNotEmpty()) {
                JudulBagian(stringResource(R.string.cabang_bagian_tutup))
                Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                    tutup.forEach { c ->
                        BarisBuka(c.nama, stringResource(R.string.cabang_ditutup_sejak, hariTanggalPendek(c.ditutup!!.atZone(usaha.riwayat.zona).toLocalDate())), null)
                    }
                }
            }
        }
        PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).padding(horizontal = samping))
        KakiLayar {
            if (boleh) TombolUtama(stringResource(R.string.cabang_tambah), Modifier.fillMaxWidth()) {
                if (usaha.semuaCabang.isNotEmpty()) namaKini = ""
                terbuka = LembarCabang.TAMBAH
            } else if (paket != null && buka.size < BATAS_CABANG) {
                Text(stringResource(R.string.cabang_batas_paket), Modifier.fillMaxWidth().padding(bottom = 16.dp), style = HurufKloply.kecil, color = w.teks2)
                TombolUtama(stringResource(R.string.cabang_lihat_paket), Modifier.fillMaxWidth()) { paket.keHalaman() }
            } else Text(stringResource(R.string.cabang_penuh, buka.size), Modifier.fillMaxWidth(), style = HurufKloply.kecil, color = w.teks2)
        }
    }

    LembarUntuk(terbuka) { l ->
        val c = usaha.semuaCabang.find { it.id == dipilih }
        when (l) {
            LembarCabang.TAMBAH -> LembarTambah(
                usaha, namaKini, { namaKini = it }, namaBaru, { namaBaru = it },
                onTutup = { tutupIsian(l, namaKini.isNotBlank() || namaBaru.isNotBlank()) },
            ) {
                simpan(l) {
                    val baru = usaha.tambahCabang(namaKini, namaBaru)
                    namaKini = ""
                    namaBaru = ""
                    umpan(Bunyi.TAMBAH)
                    kabari(teks.getString(R.string.cabang_ditambah, baru.nama), R.string.cabang_buka) { onBuka(baru.id) }
                }
            }
            LembarCabang.UBAH -> if (c != null) LembarNamaCabang(
                usaha, c, namaKini, { namaKini = it }, onTutup = { tutupIsian(l, namaKini.trim() != c.nama) },
            ) {
                simpan(l) {
                    if (namaKini.trim() != c.nama) {
                        usaha.tambahan.simpan(c.copy(nama = namaKini.trim()))
                        umpan(Bunyi.SIMPAN)
                        kabari(teks.getString(R.string.cabang_nama_jadi, namaKini.trim()), R.string.umum_urungkan) { usaha.tambahan.simpan(c) }
                    }
                }
            }
            LembarCabang.TUTUP -> if (c != null) {
                val jalan = usaha.diJalan(c.id)
                Lembar(
                    stringResource(R.string.cabang_tutup_judul, c.nama), stringResource(R.string.cabang_tutup_ket), { terbuka = null },
                    kaki = {
                        TombolBahaya(stringResource(R.string.cabang_tutup_tombol), Modifier.fillMaxWidth()) {
                            simpan(l) {
                                rinci = ""
                                usaha.tambahan.simpan(c.copy(ditutup = usaha.tambahan.sekarang()))
                                umpan(Bunyi.SIMPAN)
                                val kabar = teks.getString(R.string.cabang_ditutup, c.nama)
                                if (c.id == usaha.cabang) onDitutup(kabar) { it.tambahan.simpan(c) }
                                else kabari(kabar, R.string.umum_urungkan) { usaha.tambahan.simpan(c) }
                            }
                        }
                    },
                ) {
                    if (jalan > 0) Text(stringResource(R.string.cabang_tutup_jalan, jalan), Modifier.padding(top = 16.dp), style = HurufKloply.kecil, color = w.sedangTeks)
                }
            }
        }
    }
}

/** Nama, kepala cabang, dan menutupnya. */
@Composable
private fun SatuCabang(c: Cabang, onKembali: () -> Unit, pesan: SnackbarHostState, kepala: (@Composable (Cabang) -> Unit)?, onTutup: (() -> Unit)?, onNama: () -> Unit) {
    val samping = sisi()
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onKembali) {
            Text(stringResource(R.string.cabang_di, c.nama), Modifier.weight(1f).semantics { heading() }, style = HurufKloply.layar, color = Kloply.warna.teks)
        }
        Column(
            Modifier.weight(1f).pudarBawah().verticalScroll(rememberScrollState()).padding(start = samping, end = samping, top = 8.dp, bottom = 32.dp),
        ) {
            Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                BarisBuka(stringResource(R.string.cabang_ganti_nama), c.nama, onNama)
            }
            if (kepala != null) Column(Modifier.padding(top = 16.dp).fillMaxWidth().kaca(SudutKartu).padding(20.dp)) { kepala(c) }
            if (onTutup != null) TombolTeks(stringResource(R.string.cabang_tutup), Modifier.padding(top = 16.dp).offset(x = (-12).dp), onClick = onTutup)
        }
        PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).navigationBarsPadding().padding(horizontal = samping, vertical = 12.dp))
    }
}

private fun Usaha.dipakai(nama: String, selain: String? = null) = semuaCabang.any { it.id != selain && samaNama(it.nama, nama.trim()) }

/** Tempat yang sudah ada dinamai bersamaan dengan cabang keduanya, karena baru sejak itu namanya berguna. */
@Composable
private fun LembarTambah(usaha: Usaha, kini: String, onKini: (String) -> Unit, baru: String, onBaru: (String) -> Unit, onTutup: () -> Unit, onSimpan: () -> Unit) {
    // Ditentukan saat dibuka, supaya kolomnya tidak hilang selagi lembarnya turun setelah disimpan.
    val pertama = remember { usaha.semuaCabang.isEmpty() }
    var diminta by remember { mutableStateOf(false) }
    val kurang = when {
        pertama && kini.isBlank() -> R.string.cabang_kurang_kini
        baru.isBlank() -> R.string.cabang_kurang_baru
        pertama && samaNama(kini.trim(), baru.trim()) || usaha.dipakai(baru) -> R.string.cabang_sama
        else -> null
    }
    Lembar(
        stringResource(R.string.cabang_tambah), if (pertama) stringResource(R.string.cabang_nama_ket) else null, onTutup,
        kaki = {
            Kurangnya(kurang?.let { stringResource(it) }, diminta)
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = kurang == null) { if (kurang == null) onSimpan() else diminta = true }
        },
    ) {
        if (pertama) IsianTeks(stringResource(R.string.cabang_nama_kini), stringResource(R.string.cabang_nama_kini_contoh), kini, onKini, papanNamaUsaha, Modifier.padding(top = 20.dp))
        IsianTeks(stringResource(R.string.cabang_nama_baru), stringResource(R.string.cabang_nama_baru_contoh), baru, onBaru, papanNamaUsaha, Modifier.padding(top = 20.dp))
    }
}

@Composable
private fun LembarNamaCabang(usaha: Usaha, c: Cabang, nama: String, onUbah: (String) -> Unit, onTutup: () -> Unit, onSimpan: () -> Unit) {
    var diminta by remember { mutableStateOf(false) }
    val kurang = when {
        nama.isBlank() -> R.string.cabang_kurang_nama
        usaha.dipakai(nama, c.id) -> R.string.cabang_sama
        else -> null
    }
    Lembar(
        stringResource(R.string.cabang_ganti_nama), null, onTutup,
        kaki = {
            Kurangnya(kurang?.let { stringResource(it) }, diminta)
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = kurang == null) { if (kurang == null) onSimpan() else diminta = true }
        },
    ) {
        IsianTeks(stringResource(R.string.cabang_nama), stringResource(R.string.cabang_nama_baru_contoh), nama, onUbah, papanNamaUsaha, Modifier.padding(top = 20.dp))
    }
}
