package app.kloply.layar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.Bahan
import app.kloply.BahanHitung
import app.kloply.BukuHitungan
import app.kloply.BukuTambahan
import app.kloply.DaftarMenu
import app.kloply.HitunganStok
import app.kloply.LinkHitung
import app.kloply.R
import app.kloply.Setelan
import app.kloply.mesin.hariTanggal
import app.kloply.mesin.jam
import app.kloply.mesin.koma
import app.kloply.mesin.tanggal
import app.kloply.mesin.waktu
import app.kloply.samaNama
import app.kloply.teksBanyak
import app.kloply.tema.BarisBergerak
import app.kloply.tema.Bunyi
import app.kloply.tema.ButirWaktu
import app.kloply.tema.GambarKosong
import app.kloply.tema.HurufKloply
import app.kloply.tema.Ilustrasi
import app.kloply.tema.IsianTeks
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.LembarBila
import app.kloply.tema.LembarUntuk
import app.kloply.tema.Panah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolIkon
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTambah
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.kaca
import app.kloply.tema.sisi
import app.kloply.tema.tanya
import kotlin.math.ceil
import kotlinx.coroutines.launch

/** Sekitar 7 menit untuk 15 bahan (perkiraan) [D]; diganti catatan waktu usaha sendiri setelah data tersimpan. */
internal fun menit(jumlahBahan: Int) = ceil(jumlahBahan * 7 / 15.0).toInt().coerceAtLeast(1)

@Composable
fun LayarHitung(
    hitungan: HitunganStok,
    riwayat: BukuHitungan,
    daftar: DaftarMenu,
    pesan: SnackbarHostState,
    ruang: PaddingValues,
    onMulai: () -> Unit,
    onUlang: () -> Unit,
    onMenu: () -> Unit,
    /** Null bila halaman hitungnya belum terpasang. */
    link: LinkHitung? = null,
    onBagikan: () -> Unit = {},
    onSetuju: () -> Unit = {},
    tambahan: BukuTambahan = remember { BukuTambahan() },
    setelan: Setelan? = null,
    cabang: CabangAktif? = null,
) {
    val w = Kloply.warna
    // Daftar bahan dan tempatnya sama untuk semua cabang, jadi hanya diatur pemilik.
    val kepala = LokalKepala.current
    val tepi = Modifier.padding(horizontal = sisi())
    val zona = riwayat.zona
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    val umpan = Kloply.umpan
    var banyak by rememberSaveable { mutableIntStateOf(20) }
    var dibuka by rememberSaveable(stateSaver = IsianHitungan.Penyimpan) { mutableStateOf<IsianHitungan?>(null) }
    var cari by rememberSaveable { mutableStateOf("") }
    var banyakBahan by rememberSaveable { mutableIntStateOf(BANYAK_CARI) }
    var menambah by rememberSaveable(stateSaver = IsianBahanHitung.Penyimpan) { mutableStateOf<IsianBahanHitung?>(null) }
    var menempatkan by rememberSaveable(stateSaver = IsianTempat.Penyimpan) { mutableStateOf<IsianTempat?>(null) }
    var membatalkan by rememberSaveable { mutableStateOf(false) }
    val kiriman = link?.kiriman.orEmpty()
    val linkBerlaku = link?.berlaku == true
    val berikut = riwayat.berikut
    val paket = LokalPaket.current
    val terlewat = berikut != null && berikut < riwayat.sekarang()

    fun kabari(isi: String, tombol: Int, aksi: () -> Unit) {
        lingkup.launch { if (pesan.tanya(isi, teks.getString(tombol))) aksi() }
    }

    fun bukaTambah(i: IsianBahanHitung) {
        pesan.currentSnackbarData?.dismiss()
        paket.jaga(Pemicu.BAHAN) { menambah = i }
    }

    /** Mengurungkan mengembalikan pilihan lamanya, bukan perubahan lain pada bahannya. */
    fun urungkan(b: Bahan) {
        daftar.bahan(b.id)?.let { daftar.taruh(it.copy(dihitung = b.dihitung)) }
    }

    fun hapusBahan(b: BahanHitung) {
        val lama = daftar.bahan(b.id) ?: return
        daftar.hitungBahan(lama, false)
        umpan(Bunyi.HAPUS)
        kabari(teks.getString(R.string.hitung_tidak_lagi, b.nama), R.string.umum_urungkan) { urungkan(lama) }
    }

    LazyColumn(contentPadding = ruang) {
        item {
            Column(tepi) {
                Text(stringResource(R.string.hitung_judul), Modifier.semantics { heading() }, style = HurufKloply.layar, color = w.teks)
                cabang?.let { BarisCabang(it) }
                if (hitungan.total > 0) Text(
                    teksBanyak(R.plurals.hitung_opname, hitungan.total),
                    Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3,
                )
            }
        }
        item {
            Column(tepi.padding(top = 24.dp).fillMaxWidth().kaca(SudutKartu).padding(24.dp)) {
                Text(
                    stringResource(
                        when {
                            hitungan.total == 0 -> R.string.hitung_tanpa_bahan
                            berikut == null -> R.string.hitung_pertama_label
                            terlewat -> R.string.hitung_waktunya
                            else -> R.string.hitung_berikut
                        },
                    ),
                    style = HurufKloply.keterangan, color = w.teks3,
                )
                Text(
                    when {
                        hitungan.total == 0 -> stringResource(R.string.hitung_tanpa_bahan_judul)
                        berikut == null -> stringResource(R.string.hitung_pertama)
                        else -> "${hariTanggal(berikut.toLocalDate())} · ${jam(berikut.toLocalTime(), zona)}"
                    },
                    Modifier.padding(top = 4.dp), style = HurufKloply.judul, color = w.teks,
                )
                Text(
                    when {
                        hitungan.total == 0 -> stringResource(if (kepala) R.string.kepala_tanpa_bahan else R.string.hitung_tanpa_bahan_ket)
                        hitungan.terisi > 0 -> stringResource(R.string.hitung_tersimpan, hitungan.terisi, hitungan.total)
                        else -> teksBanyak(R.plurals.hitung_perkiraan, hitungan.total, menit(hitungan.total))
                    },
                    Modifier.padding(top = 4.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.teks2,
                )
                if (hitungan.total > 0 && hitungan.terisi == 0) {
                    UrutanTempat(hitungan.bahan.mapNotNull { it.tempat }.distinct())
                    if (setelan != null && riwayat.awalCepat() != null) {
                        Text(stringResource(R.string.cepat_hitung_ket), Modifier.padding(top = 4.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.teks2)
                        TombolTeks(stringResource(R.string.cepat_semua), Modifier.offset(x = (-12).dp)) { setelan.hitungCepat = null }
                    }
                    if (berikut == null) {
                        Text(stringResource(R.string.hitung_pertama_ket), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.teks2)
                    }
                }
                if (hitungan.total == 0) {
                    GambarKosong(Ilustrasi.BAHAN, Modifier.align(Alignment.CenterHorizontally).padding(top = 20.dp, bottom = 4.dp))
                    if (kepala) return@Column
                    TombolUtama(stringResource(R.string.lapor_buka_menu), Modifier.padding(top = 16.dp).fillMaxWidth(), onClick = onMenu)
                    TombolKedua(stringResource(R.string.resep_tambah), Modifier.padding(top = 8.dp).fillMaxWidth()) { bukaTambah(IsianBahanHitung()) }
                    return@Column
                }
                TombolUtama(
                    stringResource(if (hitungan.terisi > 0) R.string.hitung_lanjutkan else R.string.hitung_mulai),
                    Modifier.padding(top = 16.dp).fillMaxWidth(), onClick = onMulai,
                )
                if (hitungan.terisi > 0) {
                    TombolKedua(stringResource(R.string.hitung_ulang), Modifier.padding(top = 8.dp).fillMaxWidth(), onClick = onUlang)
                } else if (link != null && (linkBerlaku || kiriman.isEmpty())) {
                    // Link baru menggantikan yang lama, jadi hitungan yang masih menunggu harus diputuskan dulu.
                    TombolKedua(
                        stringResource(if (linkBerlaku) R.string.link_bagikan_lagi else R.string.link_bagikan),
                        Modifier.padding(top = 8.dp).fillMaxWidth(), onClick = onBagikan,
                    )
                }
            }
        }
        if (kiriman.isNotEmpty()) item { KartuMenunggu(kiriman, tepi.padding(top = 12.dp), onSetuju) }
        if (link != null && linkBerlaku) {
            item { KartuLinkAktif(link, zona, tepi.padding(top = 12.dp), setelan) { membatalkan = true } }
        }
        if (hitungan.total > 0) {
            item { JudulBagian(stringResource(R.string.hitung_wajib), tepi) }
            if (hitungan.total > BANYAK_CARI) item { CariBahan(cari, { cari = it }, tepi.padding(bottom = 12.dp)) }
            item {
                val kunci = if (hitungan.total > BANYAK_CARI) cari.trim() else ""
                val cocok = hitungan.bahan.filter { it.nama.contains(kunci, ignoreCase = true) }
                Column(tepi.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                    if (cocok.isEmpty()) TidakKetemu(Modifier.padding(horizontal = 24.dp, vertical = 20.dp))
                    val (tersebar, berkelompok) = cocok.partition { it.tempat == null }
                    berkelompok.groupBy { it.tempat }.forEach { (tempat, isi) -> 
                        if (tempat != null) {
                            val terakhir = riwayat.isi.lastOrNull { h -> h.isi.any { x -> isi.any { it.id == x.bahanId } } }
                            Kelompok(tempat, isi, kunci.isNotEmpty(), terakhir?.let { tanggal(it.saat.atZone(zona).toLocalDate()) }, if (kepala) null else ::hapusBahan)
                        }
                    }
                    // Hasil cari langsung berganti; gerakan masuk dan keluar hanya untuk bahan yang ditambah atau dihapus.
                    key(kunci) {
                        BarisBergerak(tersebar.take(banyakBahan), { it.id }) { b, _ ->
                            BarisBahanHitung(b, if (kepala) null else ({ hapusBahan(b) }))
                        }
                    }
                    if (tersebar.size > banyakBahan) {
                        TombolTeks(
                            stringResource(R.string.hitung_lihat_lagi, minOf(BANYAK_CARI, tersebar.size - banyakBahan)), Modifier.padding(horizontal = 8.dp),
                        ) { banyakBahan += BANYAK_CARI }
                    }
                }
            }
            if (!kepala) item {
                TombolTambah(stringResource(R.string.resep_tambah), tepi.padding(top = 8.dp).fillMaxWidth()) {
                    // Yang dicari tetapi tidak ada tidak perlu diketik lagi.
                    val dicari = cari.trim().takeIf { c -> hitungan.total > BANYAK_CARI && hitungan.bahan.none { it.nama.contains(c, ignoreCase = true) } }
                    bukaTambah(IsianBahanHitung(dicari.orEmpty()))
                }
                if (hitungan.total > 1) Column(tepi.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    TombolTeks(stringResource(R.string.tempat_atur)) {
                        pesan.currentSnackbarData?.dismiss()
                        menempatkan = IsianTempat.dari(daftar.bahanDihitung)
                    }
                }
            }
            if (paket != null && paket.pantauan.terkunci > 0) item { CatatanPantau(tepi.padding(top = 16.dp)) }
            if (!kepala && daftar.bahanDihitung.any { it.contoh }) {
                item {
                    Text(
                        stringResource(R.string.hitung_contoh), tepi.padding(top = 12.dp),
                        style = HurufKloply.kecil, color = w.teks3,
                    )
                }
            }
        }
        if (riwayat.isi.isNotEmpty()) {
            item { JudulBagian(stringResource(R.string.hitung_riwayat), tepi) }
            item {
                Column(tepi.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                    val urut = paket?.langganan?.sejak?.let { s -> riwayat.isi.filter { it.sampai >= s || it === riwayat.terakhir }.asReversed() } ?: riwayat.isi.asReversed()
                    val tampil = urut.take(banyak)
                    tampil.forEachIndexed { i, h ->
                        ButirWaktu(
                            waktu(h.saat.atZone(zona)),
                            teksBanyak(R.plurals.hitung_riwayat_isi, h.isi.size, tanggal(h.sampai)) +
                                if (h.oleh.isEmpty()) "" else "\n" + stringResource(R.string.hitung_riwayat_oleh, sebutNama(teks, h.oleh)),
                            if (i == urut.lastIndex) stringResource(R.string.hitung_stok_awal) else "",
                            pertama = i == 0, terakhir = i == tampil.lastIndex, namaBuka = stringResource(R.string.hitung_lihat),
                        ) {
                            pesan.currentSnackbarData?.dismiss()
                            dibuka = IsianHitungan.dari(h)
                        }
                    }
                    if (urut.size > banyak) {
                        TombolKedua(
                            stringResource(R.string.hitung_lihat_lagi, minOf(20, urut.size - banyak)),
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                        ) { banyak += 20 }
                    }
                }
            }
            if (paket?.adaLama == true) item { CatatanRiwayat(tepi.padding(top = 16.dp)) }
        }
    }

    LembarBila(membatalkan) {
        LembarBatalLink({ membatalkan = false }) {
            membatalkan = false
            umpan(Bunyi.HAPUS)
            lingkup.launch {
                val sampai = link?.batalkan() == true
                pesan.showSnackbar(teks.getString(if (sampai) R.string.link_dibatalkan else R.string.link_dibatalkan_nanti))
            }
        }
    }

    LembarUntuk(menambah) { i ->
        // Diingat sejak lembarnya dibuka, supaya pilihannya tidak berubah saat lembarnya turun.
        val sudah = remember(i) { hitungan.bahan.map { it.nama } }
        val tersedia = remember(i) { daftar.bahan.map { it.nama }.filter { n -> sudah.none { samaNama(it, n) } } }

        fun jadi(b: Bahan, batalkan: () -> Unit) {
            menambah = null
            umpan(Bunyi.TAMBAH)
            paket?.pantauan?.tambah(b.id)
            kabari(teks.getString(R.string.hitung_ikut, b.nama), R.string.umum_urungkan, batalkan)
        }
        LembarBahanHitung(
            i, tersedia, sudahAda = sudah.any { samaNama(it, i.nama) },
            onTutup = {
                if (menambah === i) {
                    menambah = null
                    if (i.terisi) kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { menambah = i }
                }
            },
            onPakai = { nama ->
                if (menambah === i) daftar.cariBahan(nama)?.let { b ->
                    daftar.hitungBahan(b, true)
                    jadi(b) { urungkan(b) }
                }
            },
            onBaru = {
                val kemasan = i.satuan
                val takar = i.takarAkhir
                val isi = i.isiAkhir
                if (menambah === i && kemasan != null && takar != null && isi != null) {
                    daftar.tambahBahanHitung(i.nama.trim(), takar, kemasan, isi).let { b -> jadi(b) { daftar.batalTambah(b) } }
                }
            },
            kemasanLain = daftar.kemasanDipakai, takarLain = daftar.takarDipakai,
        )
    }

    LembarUntuk(menempatkan) { i ->
        val bahan = remember(i) { daftar.bahanDihitung }
        val dipakai = remember(i) { daftar.tempatDipakai }
        val berubah = { bahan.filter { it.tempat != i.isi[it.id] } }
        LembarTempat(
            i, bahan, dipakai,
            onTutup = {
                if (menempatkan === i) {
                    menempatkan = null
                    if (berubah().isNotEmpty()) kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { menempatkan = i }
                }
            },
        ) {
            if (menempatkan === i) {
                menempatkan = null
                val lama = berubah()
                if (lama.isNotEmpty()) {
                    lama.forEach { daftar.taruh(it.copy(tempat = i.isi[it.id])) }
                    umpan(Bunyi.SIMPAN)
                    kabari(teks.getString(R.string.tempat_tersimpan), R.string.umum_urungkan) {
                        lama.forEach { b -> daftar.bahan(b.id)?.let { daftar.taruh(it.copy(tempat = b.tempat)) } }
                    }
                }
            }
        }
    }

    LembarUntuk(dibuka) { i ->
        val h = remember(i) { riwayat.isi.find { it.id == i.id } } ?: return@LembarUntuk
        LembarHitungan(
            h, i, waktu(h.saat.atZone(zona)),
            onTutup = {
                if (dibuka === i) {
                    dibuka = null
                    if (i.berubah(h)) kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { dibuka = i }
                }
            },
            onSimpan = {
                if (dibuka === i) {
                    dibuka = null
                    if (i.berubah(h)) {
                        val baru = h.copy(isi = i.hasil(h))
                        riwayat.taruh(baru)
                        val lepasJejak = tambahan.diubah(h, baru)
                        umpan(Bunyi.SIMPAN)
                        kabari(teks.getString(R.string.hitung_diperbarui), R.string.umum_urungkan) { riwayat.taruh(h); lepasJejak() }
                    }
                }
            },
            onHapus = {
                if (dibuka === i) {
                    dibuka = null
                    riwayat.hapus(h)
                    val lepasJejak = tambahan.diubah(h, null)
                    umpan(Bunyi.HAPUS)
                    kabari(teks.getString(R.string.hitung_dihapus, tanggal(h.sampai)), R.string.umum_urungkan) { riwayat.taruh(h); lepasJejak() }
                }
            },
        )
    }
}

/** Kolom cari muncul bila daftarnya lebih dari ini, dan sebanyak ini juga yang tampil sekaligus (butir 34). */
internal const val BANYAK_CARI = 20

@Composable
internal fun CariBahan(cari: String, onCari: (String) -> Unit, modifier: Modifier) = IsianTeks(
    stringResource(R.string.bahan_cari), stringResource(R.string.umum_cari_contoh), cari, onCari, KeyboardOptions(imeAction = ImeAction.Search), modifier,
)

@Composable
internal fun TidakKetemu(modifier: Modifier) = Text(
    stringResource(R.string.menu_tidak_ketemu), modifier.fillMaxWidth(), style = HurufKloply.kecil, color = Kloply.warna.teks2, textAlign = TextAlign.Center,
)

/** Urutan tempat yang dilewati saat menghitung. */
@Composable
private fun UrutanTempat(tempat: List<String>) {
    val w = Kloply.warna
    if (tempat.isNotEmpty()) FlowRow(
        Modifier.clearAndSetSemantics { contentDescription = tempat.joinToString(koma) }, horizontalArrangement = Arrangement.spacedBy(6.dp), itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        tempat.forEachIndexed { i, t ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(t, Modifier.weight(1f, fill = false), style = HurufKloply.kecil, color = w.teks2)
                if (i < tempat.lastIndex) Panah(Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun BarisBahanHitung(b: BahanHitung, onHapus: (() -> Unit)?) {
    val w = Kloply.warna
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
            Text(b.nama, style = HurufKloply.isi, color = w.teks)
            Text(stringResource(R.string.hitung_per, b.kemasanLengkap), style = HurufKloply.kecil, color = w.teks3)
        }
        if (onHapus != null) TombolIkon(R.drawable.ic_hapus, stringResource(R.string.hitung_hapus_bahan, b.nama), onClick = onHapus)
    }
}

@Composable
private fun Kelompok(tempat: String, bahan: List<BahanHitung>, mencari: Boolean, /** Null bila belum pernah dihitung. */ terakhir: String?, onHapus: ((BahanHitung) -> Unit)?) {
    val w = Kloply.warna
    var dibuka by rememberSaveable(tempat) { mutableStateOf(false) }
    // Yang dicari selalu terlihat, juga bila kelompoknya sedang tertutup.
    val buka = dibuka || mencari
    val putar by animateFloatAsState(if (buka) 90f else 0f, label = "panah")
    val keadaan = stringResource(if (buka) R.string.umum_terbuka else R.string.umum_tertutup)
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { dibuka = !dibuka }
                .semantics { stateDescription = keadaan }
                .heightIn(min = 56.dp)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(tempat, style = HurufKloply.label, color = w.teks)
                val banyak = teksBanyak(R.plurals.umum_bahan, bahan.size)
                Text(
                    if (terakhir == null) banyak else "$banyak\u00A0· ${stringResource(R.string.hitung_terakhir, terakhir)}", Modifier.padding(top = 2.dp),
                    style = HurufKloply.keterangan, color = w.teks3,
                )
            }
            Panah(putar = putar)
        }
        AnimatedVisibility(buka) {
            Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) { bahan.forEach { b -> BarisBahanHitung(b, onHapus?.let { hapus -> { hapus(b) } }) } }
        }
    }
}
