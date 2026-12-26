package app.kloply.layar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.Bahan
import app.kloply.DaftarMenu
import app.kloply.IsiResep
import app.kloply.Kelompok
import app.kloply.Menu
import app.kloply.R
import app.kloply.mesin.Modal
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.jumlah
import app.kloply.mesin.satuanBaku
import app.kloply.mesin.satuanTampil
import app.kloply.mesin.uang
import app.kloply.samaNama
import app.kloply.teksBanyak
import app.kloply.tema.BarisBergerak
import app.kloply.tema.BilahSub
import app.kloply.tema.Bunyi
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianLangkah
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.LembarBila
import app.kloply.tema.LembarUntuk
import app.kloply.tema.Panah
import app.kloply.tema.PesanBawah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolIkon
import app.kloply.tema.TombolTambah
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.kaca
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi
import app.kloply.tema.tanya
import kotlin.math.roundToLong
import kotlinx.coroutines.launch

/** Takaran satu porsi. Setiap perubahan langsung tersimpan; [onSelesai] hanya menutup layarnya. */
@Composable
fun LayarResep(daftar: DaftarMenu, menuId: String, pesan: SnackbarHostState, onBuatan: ((String) -> Unit)? = null, onSelesai: () -> Unit) {
    val w = Kloply.warna
    val menu = daftar.menu(menuId) ?: return
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onSelesai) {
            Text(stringResource(if (menu.hasil == null) R.string.resep_judul else R.string.resep_judul_banyak), style = HurufKloply.kartu, color = w.teks)
        }
        Column(Modifier.weight(1f).pudarBawah().verticalScroll(rememberScrollState()).padding(horizontal = sisi()).padding(bottom = 32.dp)) {
            Text(
                menu.nama, Modifier.padding(top = 12.dp).semantics { heading() }, style = HurufKloply.layar, color = w.teks,
            )
            Text(stringResource(R.string.resep_ket), Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2)
            IsiResepMenu(daftar, menu, pesan, onBuatan = onBuatan)
        }
        PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).padding(horizontal = sisi()))
        KakiLayar {
            val modal = daftar.modal(menu)
            Text(
                when (modal) {
                    is Modal.Ada -> stringResource(R.string.menu_modal_porsi, uang(modal.rp))
                    is Modal.HargaKurang -> teksBanyak(R.plurals.resep_harga_kurang, modal.bahan.size)
                    Modal.BelumAda -> stringResource(if (menu.hasilKosong) R.string.resep_hasil_kurang else R.string.resep_belum_diisi)
                },
                Modifier.fillMaxWidth(), style = HurufKloply.kecil, color = w.teks2, textAlign = TextAlign.Center,
            )
            TombolUtama(
                stringResource(if (modal == Modal.BelumAda) R.string.resep_nanti else R.string.resep_simpan), Modifier.fillMaxWidth(), onClick = onSelesai,
            )
        }
    }
}

/** Resep satu menu. [denganHarga] false: harganya ditanyakan di langkah lain. */
@Composable
internal fun IsiResepMenu(daftar: DaftarMenu, menu: Menu, pesan: SnackbarHostState, denganHarga: Boolean = true, onBuatan: ((String) -> Unit)? = null) {
    val masakan = menu.kelompok == Kelompok.MAKANAN || menu.kelompok == Kelompok.CAMILAN
    TakaranUntuk(menu, masakan) { hasil -> daftar.menu(menu.id)?.let { daftar.ubahMenu(it.copy(hasil = hasil)) } }
    DaftarTakaran(
        daftar, menu.id, menu.resep, pesan, { daftar.menu(menu.id)?.resep }, { baru -> daftar.menu(menu.id)?.let { daftar.ubahMenu(it.copy(resep = baru)) } },
        sekaliBuat = menu.hasil != null, perPorsi = { i -> if (menu.hasil == null) null else menu.perPorsi(i) }, denganHarga = denganHarga, onBuatan = onBuatan,
    ) {
        // Minuman hampir selalu ditakar per gelas, jadi pilihannya tidak ditaruh di depan.
        if (!masakan && menu.hasil == null && menu.resep.isNotEmpty()) TombolTeks(stringResource(R.string.resep_banyak_buka)) {
            daftar.menu(menu.id)?.let { daftar.ubahMenu(it.copy(hasil = 0.0)) }
        }
    }
    if (menu.kelompok == Kelompok.KOPI || menu.kelompok == Kelompok.NON_KOPI) {
        Text(stringResource(R.string.resep_es), Modifier.padding(top = 16.dp), style = HurufKloply.kecil, color = Kloply.warna.teks3)
    }
}

/** Baris takaran, "Tambah bahan", dan lembarnya; untuk resep menu dan resep masak bahan buatan sendiri. */
@Composable
internal fun DaftarTakaran(
    daftar: DaftarMenu,
    kunci: String,
    resep: List<IsiResep>,
    pesan: SnackbarHostState,
    /** Isi terbaru, karena aksi "Urungkan" bisa ditekan setelah resepnya berubah lagi. */
    kini: () -> List<IsiResep>?,
    onUbah: (List<IsiResep>) -> Unit,
    sekaliBuat: Boolean,
    perPorsi: (IsiResep) -> Double? = { null },
    denganHarga: Boolean = true,
    boleh: () -> List<Bahan> = { daftar.bahan },
    /** Membuka resep masak satu bahan. Null: semua bahan dianggap dibeli. */
    onBuatan: ((String) -> Unit)? = null,
    tombolLain: @Composable () -> Unit = {},
) {
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    val umpan = Kloply.umpan
    var menambah by rememberSaveable { mutableStateOf(false) }
    var namaBaru by rememberSaveable { mutableStateOf("") }
    var takarBaru by rememberSaveable { mutableStateOf<String?>(null) }
    // Ketikannya baru dikosongkan saat lembarnya dibuka lagi, bukan saat sedang turun.
    var terpakai by rememberSaveable { mutableStateOf(false) }
    var sendok by rememberSaveable(stateSaver = IsianSendok.Penyimpan) { mutableStateOf<IsianSendok?>(null) }
    var isianHarga by rememberSaveable(stateSaver = IsianHarga.Penyimpan) { mutableStateOf<IsianHarga?>(null) }
    var lihatBuatan by rememberSaveable { mutableStateOf<String?>(null) }

    fun kabari(isi: String, tombol: Int, aksi: () -> Unit) {
        lingkup.launch { if (pesan.tanya(isi, teks.getString(tombol))) aksi() }
    }

    fun ubahResep(ubah: (List<IsiResep>) -> List<IsiResep>) {
        kini()?.let { onUbah(ubah(it)) }
    }

    fun tambah(b: Bahan) {
        menambah = false
        terpakai = true
        umpan(Bunyi.TAMBAH)
        ubahResep { r -> if (r.any { it.bahanId == b.id }) r else r + IsiResep(b.id, null) }
    }

    fun hapus(b: Bahan) {
        val lama = resep
        ubahResep { r -> r.filter { it.bahanId != b.id } }
        umpan(Bunyi.HAPUS)
        kabari(teks.getString(R.string.resep_dihapus, b.nama), R.string.umum_urungkan) { ubahResep { lama } }
    }

    fun bukaHarga(b: Bahan) {
        pesan.currentSnackbarData?.dismiss()
        if (b.buatan != null && onBuatan != null) lihatBuatan = b.id else isianHarga = IsianHarga.dari(b, daftar.hargaKemasan(b))
    }

    val w = Kloply.warna
    val isi = resep.mapNotNull { r -> daftar.bahan(r.bahanId)?.let { it to r.jumlah } }
    Column(Modifier.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 12.dp)) {
        AnimatedVisibility(isi.isEmpty(), exit = fadeOut(tween(100)) + shrinkVertically(tween(180))) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.resep_kosong), style = HurufKloply.angka, color = w.teks, textAlign = TextAlign.Center)
                Text(
                    stringResource(R.string.resep_kosong_ket), Modifier.padding(top = 4.dp),
                    style = HurufKloply.kecil, color = w.teks2, textAlign = TextAlign.Center,
                )
            }
        }
        key(kunci) {
            BarisBergerak(isi, { it.first.id }) { (b, jumlah), i ->
                BarisTakaran(
                    b, jumlah, i == isi.lastIndex, jumlah?.let { perPorsi(IsiResep(b.id, it)) },
                    onUbah = { v -> ubahResep { r -> r.map { if (it.bahanId == b.id) it.copy(jumlah = v) else it } } },
                ) {
                    if (denganHarga) KepalaHarga(b, daftar.hargaKemasan(b)) { bukaHarga(b) } else KepalaHapus(b) { hapus(b) }
                }
            }
        }
    }
    TombolTambah(stringResource(R.string.resep_tambah), Modifier.padding(top = 8.dp).fillMaxWidth()) {
        pesan.currentSnackbarData?.dismiss()
        if (terpakai) {
            namaBaru = ""
            takarBaru = null
            terpakai = false
        }
        menambah = true
    }
    // Takaran sendok hanya berguna untuk yang ditimbang atau diukur.
    val ditimbang = isi.map { it.first }.filter { it.takar == "gram" || it.takar == "ml" }
    FlowRow(Modifier.padding(top = 4.dp).offset(x = (-12).dp)) {
        if (ditimbang.isNotEmpty()) TombolTeks(stringResource(R.string.sendok_buka)) {
            pesan.currentSnackbarData?.dismiss()
            sendok = IsianSendok(ditimbang.singleOrNull()?.id)
        }
        tombolLain()
    }

    LembarBila(menambah) {
        // Isi resepnya diingat sejak lembarnya dibuka, supaya pilihannya tidak berubah saat lembarnya turun.
        val dipakai = remember { isi.map { (b, _) -> b } }
        val pilihan = remember { boleh() }
        val tersedia = remember { pilihan.filter { b -> dipakai.none { it.id == b.id } }.map { it.nama } }
        LembarTambahBahan(
            namaBaru, takarBaru, tersedia,
            // Nama yang tidak boleh masuk, misalnya sirup di dalam resep sirup itu sendiri, juga dianggap sudah dipakai.
            sudahAda = dipakai.any { samaNama(it.nama, namaBaru) } || daftar.cariBahan(namaBaru)?.let { b -> pilihan.none { it.id == b.id } } == true,
            onNama = { namaBaru = it }, onTakar = { takarBaru = it }, onTutup = { menambah = false },
            onPakai = { nama -> if (menambah) daftar.cariBahan(nama)?.let(::tambah) },
            onBaru = { if (menambah) takarBaru?.let { tambah(daftar.cariBahan(namaBaru) ?: daftar.tambahBahan(namaBaru.trim(), satuanBaku(it))) } },
            takarLain = daftar.takarDipakai,
        )
    }
    LembarUntuk(sendok) { i ->
        LembarSendok(i, remember(i) { ditimbang }, sekaliBuat, { if (sendok === i) sendok = null }) { b, ukuran, jumlah ->
            if (sendok === i) {
                sendok = null
                val lama = kini()
                daftar.taruh(b.copy(ukuran = b.ukuran + ukuran, contoh = false))
                ubahResep { r -> r.map { if (it.bahanId == b.id) it.copy(jumlah = jumlah) else it } }
                umpan(Bunyi.SIMPAN)
                kabari(teks.getString(R.string.sendok_jadi, b.nama, jumlah(jumlah, b.takar)), R.string.umum_urungkan) {
                    daftar.taruh(b)
                    if (lama != null) ubahResep { lama }
                }
            }
        }
    }
    LembarUntuk(isianHarga) { i ->
        val b = remember(i) { daftar.bahan(i.bahanId) } ?: return@LembarUntuk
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
                        daftar.ubahHarga(b, i.satuan, isiBaru, harga, i.bersihAkhir)
                        umpan(Bunyi.SIMPAN)
                        kabari(teks.getString(R.string.bahan_harga_jadi, b.nama, uang(harga), satuanTampil(i.satuan)), R.string.umum_urungkan) { daftar.taruh(b) }
                    }
                }
            },
            onHapus = {
                if (isianHarga === i) {
                    isianHarga = null
                    hapus(b)
                }
            },
            kemasanLain = daftar.kemasanDipakai,
            onBuatan = onBuatan?.let { buka ->
                {
                    if (isianHarga === i) {
                        isianHarga = null
                        buka(b.id)
                    }
                }
            },
        )
    }
    LembarUntuk(lihatBuatan?.let(daftar::bahan)) { b ->
        LembarBuatan(
            b, daftar, onTutup = { lihatBuatan = null }, onUbah = { lihatBuatan = null; onBuatan?.invoke(b.id) },
            onDibeli = {
                if (lihatBuatan == b.id) {
                    lihatBuatan = null
                    daftar.ubahBuatan(b, null)
                    umpan(Bunyi.SIMPAN)
                    kabari(teks.getString(R.string.buatan_jadi_dibeli, b.nama), R.string.umum_urungkan) { daftar.taruh(b) }
                }
            },
            onHapus = {
                if (lihatBuatan == b.id) {
                    lihatBuatan = null
                    hapus(b)
                }
            },
        )
    }
}

/** Nama bahan dan harga belanjanya; ketuk untuk mengubah harga atau menghapusnya dari resep. */
@Composable
private fun KepalaHarga(b: Bahan, harga: Double?, onHarga: () -> Unit) {
    val w = Kloply.warna
    Row(
        Modifier.fillMaxWidth().clickable(onClickLabel = stringResource(R.string.resep_ubah_harga), role = Role.Button, onClick = onHarga)
            .heightIn(min = 48.dp).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(b.nama, style = HurufKloply.isi, color = w.teks)
            Text(
                if (b.buatan != null) ketBuatan(b, harga)
                else if (harga == null) stringResource(R.string.resep_isi_harga)
                else stringResource(R.string.harga_per, uang(harga.roundToLong()), satuanTampil(b.kemasan)) +
                    b.bersih?.let { " · " + stringResource(R.string.bersih_pendek, bulatPersen(it)) }.orEmpty(),
                style = HurufKloply.kecil, color = if (harga == null) w.teksAksen else w.teks3,
            )
        }
        Panah()
    }
}

@Composable
private fun KepalaHapus(b: Bahan, onHapus: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(b.nama, Modifier.weight(1f), style = HurufKloply.isi, color = Kloply.warna.teks)
        TombolIkon(R.drawable.ic_hapus, stringResource(R.string.resep_hapus_bahan, b.nama), onClick = onHapus)
    }
}

@Composable
private fun BarisTakaran(
    b: Bahan,
    jumlah: Double?,
    terakhir: Boolean,
    /** Null bila resepnya memang untuk satu porsi. */
    perPorsi: Double?,
    onUbah: (Double?) -> Unit,
    kepala: @Composable () -> Unit,
) {
    val w = Kloply.warna
    var isian by rememberSaveable { mutableStateOf(jumlah?.let { angka(it) }.orEmpty()) }
    val salah = isian.isNotBlank() && bacaAngka(isian) == null
    // Diubah dari luar kolom ini, misalnya lewat takaran sendok atau Urungkan.
    val tulisan = jumlah?.let { angka(it) }.orEmpty()
    if (!salah && bacaAngka(isian)?.takeIf { it > 0 } != bacaAngka(tulisan)) isian = tulisan
    // Langkah kecil untuk takaran kecil, supaya + dan − cukup untuk koreksi [D].
    val langkah = if ((b.takar == "gram" || b.takar == "ml") && (jumlah ?: 0.0) > 20) 5.0 else 1.0

    fun geser(arah: Int) {
        val v = maxOf(0.0, (jumlah ?: 0.0) + langkah * arah)
        isian = if (v > 0) angka(v) else ""
        onUbah(v.takeIf { it > 0 })
    }
    Column(Modifier.padding(vertical = 8.dp)) {
        kepala()
        IsianLangkah(
            isian, { isian = it; onUbah(bacaAngka(it)?.takeIf { v -> v > 0 }) }, stringResource(R.string.resep_takaran, b.nama, satuanTampil(b.takar, 2.0)), b.takar,
            stringResource(R.string.resep_kurangi, b.nama), stringResource(R.string.resep_tambahkan, b.nama), ::geser,
            Modifier.fillMaxWidth().padding(horizontal = 12.dp), bisaKurang = jumlah != null, terakhir = terakhir,
        )
        if (salah) {
            Text(
                stringResource(R.string.isi_salah, angka(1.5)), Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp),
                style = HurufKloply.kecil, color = w.sedangTeks,
            )
        }
        if (perPorsi != null) {
            Text(
                stringResource(R.string.resep_per_porsi, jumlah(perPorsi, b.takar)), Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp),
                style = HurufKloply.kecil, color = w.teks3,
            )
        }
    }
}
