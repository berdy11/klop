package app.kloply.layar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.BelanjaRutin
import app.kloply.BukuCatatan
import app.kloply.BukuTambahan
import app.kloply.BukuPenjualan
import app.kloply.Catatan
import app.kloply.DaftarMenu
import app.kloply.DuaSisi
import app.kloply.JenisCatatan
import app.kloply.Penjualan
import app.kloply.R
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import app.kloply.tema.BarisLentur
import app.kloply.mesin.Rentang
import app.kloply.mesin.hurufKecil
import app.kloply.mesin.jam
import app.kloply.mesin.jumlah
import app.kloply.mesin.ribuan
import app.kloply.mesin.rupiah
import app.kloply.mesin.tanggalRentang
import app.kloply.mesin.waktu
import app.kloply.teksBanyak
import app.kloply.teksPorsi
import app.kloply.tema.BarisBergerak
import app.kloply.tema.Bunyi
import app.kloply.tema.GambarKosong
import app.kloply.tema.HurufKloply
import app.kloply.tema.Ilustrasi
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.LembarUntuk
import app.kloply.tema.Panah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolIkon
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolPilihan
import app.kloply.tema.garisWaktu
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.sisi
import app.kloply.tema.tanya
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private enum class Saring(val nama: Int) {
    HARI(R.string.catat_hari), BELANJA(R.string.catat_belanja), TERBUANG(R.string.catat_terbuang), TERJUAL(R.string.catat_terjual)
}

/** Satu baris di daftar: catatan bahan, atau penjualan. Semua tanggal dari satu laporan kasir menjadi satu baris. */
private class Entri(val id: String, val saat: Instant, val catatan: Catatan?, val penjualan: List<Penjualan>, val pindah: DuaSisi? = null)

/** Pindah bahan di tab Catat. [semua]: yang keluar dari cabang ini atau sudah diterimanya; [menunggu]: yang belum ditandai sampai.
 * [bolehHapus]: kepala cabang tidak bisa menghapus catatan cabang lain. */
class PindahDiCatat(
    val cabang: String, val namaCabang: (String) -> String, val semua: List<DuaSisi>, val menunggu: Int, val halaman: () -> Unit, val buka: (DuaSisi) -> Unit,
    val hapus: (DuaSisi) -> Unit, val bolehHapus: (DuaSisi) -> Boolean = { true },
)

private fun jumlahSatuan(c: Catatan) = jumlah(c.jumlah, c.satuan)

@Composable
fun LayarCatat(
    buku: BukuCatatan,
    daftar: DaftarMenu,
    jual: BukuPenjualan,
    pesan: SnackbarHostState,
    ruang: PaddingValues,
    /** Datang dari "Catat belanja" di Beranda: lembarnya langsung terbuka. */
    bukaBelanja: Boolean = false,
    onTerbuka: () -> Unit = {},
    /** Null berarti penjualan baru. */
    onJual: (Penjualan?) -> Unit = {},
    /** Setiap ada catatan baru, untuk gerakan terbang ke tab Catat. */
    onTercatat: () -> Unit = {},
    onCocok: () -> Unit = {},
    tambahan: BukuTambahan = remember { BukuTambahan() },
    cabang: CabangAktif? = null,
    /** Null bila usahanya hanya punya satu tempat. */
    pindah: PindahDiCatat? = null,
) {
    val w = Kloply.warna
    val tepi = Modifier.padding(horizontal = sisi())
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    val umpan = Kloply.umpan
    var borang by rememberSaveable(stateSaver = Borang.Penyimpan) { mutableStateOf<Borang?>(null) }
    var saring by rememberSaveable { mutableStateOf(Saring.HARI) }
    var banyak by rememberSaveable(saring) { mutableIntStateOf(20) }
    var dilihat by remember { mutableStateOf<List<Penjualan>?>(null) }
    var disorot by remember { mutableStateOf<String?>(null) }
    var isianRutin by rememberSaveable(stateSaver = IsianRutin.Penyimpan) { mutableStateOf<IsianRutin?>(null) }
    val zona = ZoneId.systemDefault()
    val hariIni = buku.sekarang().atZone(zona).toLocalDate()
    // Catatan dari "Simpan, lalu catat lagi" selama lembarnya masih terbuka.
    val beruntun = remember { mutableStateListOf<Catatan>() }

    LaunchedEffect(bukaBelanja) {
        if (bukaBelanja) {
            borang = Borang(JenisCatatan.BELANJA)
            onTerbuka()
        }
    }

    fun kabari(isi: String, tombol: Int, aksi: () -> Unit) {
        lingkup.launch { if (pesan.tanya(isi, teks.getString(tombol))) aksi() }
    }

    fun buka(b: Borang) {
        pesan.currentSnackbarData?.dismiss()
        beruntun.clear()
        borang = b
    }

    fun saat(tanggal: LocalDate?, lama: Instant? = null) = saatCatatan(tanggal, lama, buku.sekarang().atZone(zona))

    fun simpanBaru(b: Borang): Catatan =
        buku.tambah(b.jenis, b.namaAkhir, b.nilaiJumlah!!, b.satuan, b.nilaiAkhir(), saat(b.tanggal))

    fun kabariBaru(semua: List<Catatan>, batalkan: () -> Unit = {}) {
        val c = semua.last()
        // Yang tanggalnya bukan hari ini tidak ada di daftar "Hari ini".
        saring = when {
            c.saat.atZone(zona).toLocalDate() == hariIni -> Saring.HARI
            c.jenis.pemasok -> Saring.BELANJA
            else -> Saring.TERBUANG
        }
        disorot = c.id
        umpan(Bunyi.TAMBAH)
        onTercatat()
        val isi = when {
            semua.size > 1 -> teks.teksBanyak(R.plurals.catat_banyak_tersimpan, semua.size)
            c.jenis == JenisCatatan.BELANJA -> teks.getString(R.string.catat_belanja_tersimpan, c.nama, rupiah(c.nilaiRp ?: 0))
            else -> teks.getString(R.string.catat_tersimpan, c.nama, jumlahSatuan(c))
        }
        kabari(isi, R.string.umum_urungkan) { semua.forEach(buku::hapus); batalkan() }
    }

    fun simpan(b: Borang) {
        // Ketukan kedua saat lembarnya sedang menutup diabaikan (butir 86).
        if (borang !== b || b.kurang != null) return
        borang = null
        val lama = buku.isi.find { it.id == b.ubahId }
        if (lama != null) {
            val baru = lama.copy(jumlah = b.nilaiJumlah!!, nilaiRp = b.nilaiAkhir(), saat = saat(b.tanggal, lama.saat))
            buku.simpan(baru)
            val lepasJejak = tambahan.diubah(lama, baru, zona)
            disorot = lama.id
            umpan(Bunyi.SIMPAN)
            kabari(teks.getString(R.string.catat_diperbarui), R.string.umum_urungkan) { buku.simpan(lama); lepasJejak() }
        } else {
            val semua = beruntun.toList() + simpanBaru(b)
            beruntun.clear()
            val rutin = if (!b.rutin || !b.belanja || tambahan.rutin(b.namaAkhir, b.satuan) != null) null
            else BelanjaRutin(tambahan.idBaru(), tambahan.sekarang(), b.namaAkhir, b.nilaiJumlah!!, b.satuan, b.nilaiAkhir() ?: 0).also(tambahan::simpan)
            kabariBaru(semua) { rutin?.let(tambahan::hapus) }
        }
    }

    fun tutup(b: Borang) {
        if (borang !== b) return
        borang = null
        val semua = beruntun.toList()
        when {
            b.berubah -> kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { borang = b }
            semua.isNotEmpty() -> { beruntun.clear(); kabariBaru(semua) }
        }
    }

    val sejak = LokalPaket.current?.langganan?.sejak
    fun tampil(hari: LocalDate) = sejak == null || hari >= sejak
    val catatan = buku.isi.filter { tampil(it.saat.atZone(zona).toLocalDate()) }.map { Entri(it.id, it.saat, it, emptyList()) }
    val penjualan = jual.isi.filter { tampil(it.rentang.sampai) }.groupBy { it.saat }.map { (saat, l) -> l.sortedBy { it.rentang.dari }.let { Entri(it.first().id, saat, null, it) } }
    // Yang keluar dan yang diterima cabang ini. Yang masih menuju ke sini ada di halaman Pindah bahan.
    val dipindah = pindah?.semua.orEmpty().mapNotNull { d ->
        val saat = if (d.dari == pindah?.cabang) d.pindah?.saat else d.terima?.takeIf { it.jumlah > 0 }?.saat
        saat?.takeIf { tampil(it.atZone(zona).toLocalDate()) }?.let { Entri("pindah:${d.id}", it, null, emptyList(), d) }
    }
    fun saringan(s: Saring) = when (s) {
        Saring.HARI -> (catatan + penjualan + dipindah).filter { it.saat.atZone(zona).toLocalDate() == hariIni }.sortedByDescending { it.saat }
        Saring.BELANJA -> catatan.filter { it.catatan?.jenis?.pemasok == true }
        Saring.TERBUANG -> catatan.filter { it.catatan?.jenis?.pemasok != true }
        Saring.TERJUAL -> penjualan
    }

    LazyColumn(contentPadding = ruang) {
        item {
            Column(tepi) {
                Text(stringResource(R.string.tab_catat), Modifier.semantics { heading() }, style = HurufKloply.layar, color = w.teks)
                Text(stringResource(R.string.catat_ket), Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3)
                cabang?.let { BarisCabang(it) }
            }
        }
        item {
            val terisi = jual.terisiDraf { daftar.menu(it) != null }
            val belanja: @Composable (Modifier) -> Unit = { m ->
                Ubin(R.drawable.ic_nota, stringResource(R.string.belanja_judul), stringResource(R.string.belanja_ket), m) { buka(Borang(JenisCatatan.BELANJA)) }
            }
            val terjual: @Composable (Modifier) -> Unit = { m ->
                Ubin(
                    R.drawable.ic_laporan, stringResource(R.string.jual_judul),
                    if (terisi > 0) teksBanyak(R.plurals.jual_lanjutkan, terisi) else stringResource(R.string.jual_judul_ket), m,
                ) {
                    pesan.currentSnackbarData?.dismiss()
                    onJual(null)
                }
            }
            if (hurufBesar()) {
                Column(tepi.padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    belanja(Modifier.fillMaxWidth())
                    terjual(Modifier.fillMaxWidth())
                }
            } else {
                Row(tepi.padding(top = 24.dp).height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    belanja(Modifier.weight(1f).fillMaxHeight())
                    terjual(Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
        val rutin = tambahan.rutin
        if (rutin.isNotEmpty() || pindah != null) item {
            Column(tepi.padding(top = 12.dp).fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                if (rutin.isNotEmpty()) {
                    BarisAksi(stringResource(R.string.rutin_judul), teksBanyak(R.plurals.rutin_baris, rutin.size)) {
                        pesan.currentSnackbarData?.dismiss()
                        isianRutin = IsianRutin()
                    }
                }
                if (pindah != null) {
                    BarisAksi(
                        stringResource(R.string.pindah_judul),
                        if (pindah.menunggu > 0) stringResource(R.string.pindah_baris_menunggu, pindah.menunggu) else stringResource(R.string.pindah_baris),
                    ) {
                        pesan.currentSnackbarData?.dismiss()
                        pindah.halaman()
                    }
                }
            }
        }
        item { JudulBagian(stringResource(R.string.catat_terbuang_judul), tepi) }
        item {
            Column(tepi.fillMaxWidth().kaca(SudutKartu).padding(20.dp)) {
                Kelompok(stringResource(R.string.catat_terbuang_ket), JenisCatatan.entries.filter { it.terbuang }) { buka(Borang(it)) }
                Kelompok(
                    stringResource(R.string.catat_dipakai_ket),
                    listOf(JenisCatatan.MAKAN, JenisCatatan.PROMO, JenisCatatan.TESTER), Modifier.padding(top = 20.dp),
                ) { buka(Borang(it)) }
                Kelompok(stringResource(R.string.catat_retur_ket), listOf(JenisCatatan.RETUR), Modifier.padding(top = 20.dp)) { buka(Borang(it)) }
            }
        }
        val perlu = jual.perluCocok
        if (perlu.isNotEmpty()) item {
            Column(tepi.padding(top = 12.dp).fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                BarisAksi(
                    stringResource(R.string.impor_tertinggal), teksBanyak(R.plurals.impor_tertinggal_baris, perlu.size, ribuan(perlu.sumOf { it.jumlah })),
                    perlu.size.toString(), onCocok,
                )
            }
        }
        item { PilihSaring(saring, { saring = it }, tepi.padding(top = 32.dp)) }
        item {
            // Saringan lain adalah daftar lain: isinya berganti sekaligus, bukan satu per satu keluar.
            AnimatedContent(
                saring, tepi.padding(top = 12.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp),
                { fadeIn(tween(180, 60)) togetherWith fadeOut(tween(90)) using SizeTransform { _, _ -> tween(250) } }, label = "saringan",
            ) { s ->
                val tampil = saringan(s)
                val terlihat = tampil.take(banyak)
                Column {
                    AnimatedVisibility(tampil.isEmpty(), exit = fadeOut(tween(100)) + shrinkVertically(tween(180))) { Kosong(s) }
                    BarisBergerak(terlihat, { it.id }) { e, i ->
                        e.penjualan.takeIf { it.isNotEmpty() }?.let { p ->
                            BarisPenjualan(p, zona, s == Saring.HARI, i == 0, i == terlihat.lastIndex, onBuka = { dilihat = p }) {
                                val kembalikan = jual.simpan(emptyList(), p)
                                val lepasJejak = tambahan.diubah(p, emptyList())
                                umpan(Bunyi.HAPUS)
                                kabari(teks.getString(R.string.jual_dihapus, tanggalRentang(p.rentang)), R.string.umum_urungkan) { kembalikan(); lepasJejak() }
                            }
                        }
                        e.pindah?.let { d -> if (pindah != null) BarisPindah(d, e.saat, zona, pindah, i == 0, i == terlihat.lastIndex) }
                        e.catatan?.let { c ->
                            BarisCatatan(
                                c, zona, s == Saring.HARI, i == 0, i == terlihat.lastIndex, c.id == disorot, { disorot = null },
                                onUbah = { buka(Borang.dari(c)) },
                                onHapus = {
                                    buku.hapus(c)
                                    val lepasJejak = tambahan.diubah(c, null, zona)
                                    umpan(Bunyi.HAPUS)
                                    kabari(teks.getString(R.string.catat_dihapus, c.nama), R.string.umum_urungkan) {
                                        buku.simpan(c)
                                        lepasJejak()
                                        disorot = c.id
                                    }
                                },
                            )
                        }
                    }
                    if (tampil.size > banyak) {
                        TombolKedua(
                            stringResource(R.string.catat_lihat_lagi, minOf(20, tampil.size - banyak)),
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                        ) { banyak += 20 }
                    }
                }
            }
        }
        if (sejak != null) item { CatatanRiwayat(tepi.padding(top = 16.dp)) }
    }

    LembarUntuk(dilihat) { l ->
        if (l.size > 1) LembarRombongan(l, { dilihat = null }) { p -> dilihat = listOf(p) }
        else LembarPenjualan(l.single(), { dilihat = null }) { if (dilihat === l) { dilihat = null; onJual(l.single()) } }
    }
    LembarUntuk(isianRutin) { i ->
        // Daftarnya menyusut saat ada yang dikeluarkan, tetapi jumlahnya tidak berubah di tengah jalan.
        val semua = remember(i) { siapkanRutin(tambahan.rutin, buku) }
        val siap = semua.filter { r -> tambahan.rutin.any { it.id == r.rutin.id } }
        LembarRutin(
            i, siap, hariIni,
            onTutup = {
                if (isianRutin === i) {
                    isianRutin = null
                    if (i.berubah && siap.isNotEmpty()) kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { isianRutin = i }
                }
            },
            onKeluarkan = { r ->
                if (isianRutin === i) {
                    tambahan.hapus(r.rutin)
                    umpan(Bunyi.HAPUS)
                    if (siap.size == 1) isianRutin = null
                    kabari(teks.getString(R.string.rutin_dikeluarkan, r.rutin.nama), R.string.umum_urungkan) { tambahan.simpan(r.rutin) }
                }
            },
        ) {
            if (isianRutin === i) {
                isianRutin = null
                kabariBaru(siap.filter(i::dibeli).map { r -> buku.tambah(JenisCatatan.BELANJA, r.rutin.nama, i.nilai(r)!!, r.rutin.satuan, i.total(r), saat(i.tanggal)) })
            }
        }
    }
    LembarUntuk(borang) { b ->
        val lama = remember(b) { b.ubahId?.let { id -> buku.isi.find { it.id == id } } }
        LembarCatat(
            b, remember(b) { buku.pilihan(b.jenis.pemasok, daftar.pilihanCatat(b.jenis.pemasok)) },
            beruntun.map { "${it.nama} ${jumlahSatuan(it)}" },
            onTutup = { tutup(b) }, onSimpan = { simpan(b) },
            onLagi = {
                if (borang === b && b.kurang == null) {
                    beruntun.add(simpanBaru(b))
                    umpan(Bunyi.TAMBAH)
                    borang = Borang(b.jenis).apply { tanggal = b.tanggal }
                }
            },
            tanggal = (lama?.saat?.atZone(zona)?.toLocalDate() ?: hariIni) to hariIni,
            sudahRutin = { nama, satuan -> tambahan.rutin(nama, satuan) != null },
        )
    }
}

/** Dua hal yang paling sering dicatat, bersebelahan supaya langsung terjangkau. */
@Composable
private fun Ubin(ikon: Int, judul: String, keterangan: String, modifier: Modifier, onClick: () -> Unit) {
    val w = Kloply.warna
    Column(modifier.kaca(SudutKartu).clip(SudutKartu).clickable(role = Role.Button, onClick = onClick).padding(20.dp)) {
        Icon(painterResource(ikon), null, Modifier.size(24.dp), tint = w.teks2)
        Text(judul, Modifier.padding(top = 12.dp), style = HurufKloply.label, color = w.teks)
        Text(keterangan, style = HurufKloply.keterangan, color = w.teks3)
    }
}

@Composable
private fun BarisAksi(judul: String, keterangan: String, /** Angka kecil di kiri, misalnya banyaknya yang menunggu. */ tanda: String? = null, onClick: () -> Unit) {
    val w = Kloply.warna
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (tanda != null) {
            Box(Modifier.widthIn(min = 24.dp).background(w.sedangLatar, CircleShape).padding(horizontal = 7.dp, vertical = 3.dp), contentAlignment = Alignment.Center) {
                Text(tanda, style = HurufKloply.keterangan, color = w.sedangTeks, maxLines = 1)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(judul, style = HurufKloply.label, color = w.teks)
            Text(keterangan, style = HurufKloply.keterangan, color = w.teks3)
        }
        Panah()
    }
}

@Composable
private fun Kelompok(judul: String, jenis: List<JenisCatatan>, modifier: Modifier = Modifier, onPilih: (JenisCatatan) -> Unit) {
    Column(modifier) {
        Text(judul, style = HurufKloply.keterangan.copy(lineBreak = LineBreak.Heading), color = Kloply.warna.teks3)
        BarisLentur(Modifier.padding(top = 8.dp)) {
            jenis.forEach { j -> TombolPilihan(stringResource(j.nama), Modifier, HurufKloply.kecil, 14.dp) { onPilih(j) } }
        }
    }
}

/** Pilihan aktif berlatar jingga muda; lebar tiap pilihan sama, dan bertumpuk saat hurufnya besar. */
@Composable
private fun PilihSaring(terpilih: Saring, onPilih: (Saring) -> Unit, modifier: Modifier) {
    val w = Kloply.warna
    FlowRow(
        modifier.fillMaxWidth().background(w.cekung, RoundedCornerShape(16.dp)).padding(4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp),
        // Di HP sempit empat pilihan sebaris memotong tulisannya.
        maxItemsInEachRow = if (hurufBesar()) 1 else if (sisi() < 24.dp) 2 else 4,
    ) {
        Saring.entries.forEach { s ->
            val aktif = s == terpilih
            val latar by animateColorAsState(if (aktif) w.aksenPucat else w.aksenPucat.copy(alpha = 0f), tween(200), label = "saring")
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(latar)
                    .selectable(aktif, role = Role.Tab) { onPilih(s) }.heightIn(min = 48.dp).padding(horizontal = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(s.nama), style = HurufKloply.label, color = if (aktif) w.teksAksen else w.teks2,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun Kosong(saring: Saring) {
    val w = Kloply.warna
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        GambarKosong(Ilustrasi.CATATAN)
        Text(
            stringResource(if (saring == Saring.HARI) R.string.catat_kosong_hari else R.string.catat_kosong), Modifier.padding(top = 16.dp),
            style = HurufKloply.angka, color = w.teks, textAlign = TextAlign.Center,
        )
        Text(
            stringResource(
                when (saring) {
                    Saring.TERBUANG -> R.string.catat_kosong_terbuang
                    Saring.TERJUAL -> R.string.catat_kosong_terjual
                    else -> R.string.catat_kosong_ket
                },
            ),
            Modifier.padding(top = 4.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.teks2,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun BarisCatatan(
    c: Catatan,
    zona: ZoneId,
    hariIni: Boolean,
    pertama: Boolean,
    terakhir: Boolean,
    disorot: Boolean,
    onSudahDisorot: () -> Unit,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
) {
    val w = Kloply.warna
    val sorot by animateColorAsState(w.aksenPucat.copy(alpha = if (disorot) 0.6f else 0f), tween(400), label = "sorot")
    if (disorot) LaunchedEffect(Unit) { delay(1200); onSudahDisorot() }
    val jenis = stringResource(c.jenis.nama)
    val sebab = if (c.jenis.terbuang) stringResource(R.string.catat_terbuang_jenis, jenis.hurufKecil()) else jenis
    BarisLog(
        c.nama, c.nilaiRp?.let(::rupiah) ?: stringResource(R.string.catat_tanpa_harga), c.nilaiRp != null,
        // Titik pemisah menempel pada kata sebelumnya, supaya tidak jatuh di awal baris.
        "${waktuCatat(c.saat, zona, hariIni)}\u00A0· $sebab\u00A0· ${jumlahSatuan(c)}",
        pertama, terakhir, sorot, stringResource(R.string.catat_ubah), stringResource(R.string.catat_hapus, c.nama), onUbah, onHapus,
    )
}

private val List<Penjualan>.rentang get() = Rentang(first().rentang.dari, maxOf { it.rentang.sampai })

private fun waktuCatat(saat: Instant, zona: ZoneId, hariIni: Boolean) =
    saat.atZone(zona).let { if (hariIni) jam(it.toLocalTime(), zona) else waktu(it) }

@Composable
private fun BarisPenjualan(
    p: List<Penjualan>,
    zona: ZoneId,
    hariIni: Boolean,
    pertama: Boolean,
    terakhir: Boolean,
    onBuka: () -> Unit,
    onHapus: () -> Unit,
) {
    val tanggal = tanggalRentang(p.rentang)
    BarisLog(
        stringResource(R.string.jual_bilah), teksPorsi(p.sumOf { it.porsi }), true,
        "${waktuCatat(p.first().saat, zona, hariIni)}\u00A0· ${tanggal.replace(' ', '\u00A0')}\u00A0· " +
            if (p.size > 1) teksBanyak(R.plurals.impor_banyak_hari, p.size) else teksBanyak(R.plurals.jual_menu, p.single().isi.count { it.jumlah > 0 }),
        pertama, terakhir, Color.Transparent, stringResource(R.string.jual_lihat), stringResource(R.string.catat_hapus, stringResource(R.string.jual_ubah_judul, tanggal)),
        onBuka, onHapus,
    )
}

/** Hanya tampil di "Hari ini"; selebihnya di halaman Pindah bahan. */
@Composable
private fun BarisPindah(d: DuaSisi, saat: Instant, zona: ZoneId, p: PindahDiCatat, pertama: Boolean, terakhir: Boolean) {
    val masuk = d.dari != p.cabang
    val banyak = if (masuk) d.terima?.jumlah ?: d.jumlah else d.jumlah
    BarisLog(
        d.nama, jumlah(banyak, d.satuan), true,
        "${waktuCatat(saat, zona, true)}\u00A0· " + stringResource(if (masuk) R.string.pindah_dari else R.string.pindah_ke, p.namaCabang(if (masuk) d.dari else d.ke)),
        pertama, terakhir, Color.Transparent, stringResource(R.string.pindah_lihat), stringResource(R.string.catat_hapus, d.nama), { p.buka(d) }, { p.hapus(d) }.takeIf { p.bolehHapus(d) },
    )
}

@Composable
private fun BarisLog(
    nama: String,
    nilai: String,
    adaNilai: Boolean,
    keterangan: String,
    pertama: Boolean,
    terakhir: Boolean,
    latar: Color,
    namaBuka: String,
    namaHapus: String,
    onBuka: () -> Unit,
    /** Null: tidak bisa dihapus dari sini. */
    onHapus: (() -> Unit)?,
) {
    val w = Kloply.warna
    val tumpuk = hurufBesar()
    Row(Modifier.fillMaxWidth().background(latar).garisWaktu(pertama, terakhir).padding(start = 40.dp, end = 8.dp)) {
        Column(
            Modifier.weight(1f).clickable(onClickLabel = namaBuka, role = Role.Button, onClick = onBuka)
                .heightIn(min = 56.dp).padding(start = 8.dp, top = 12.dp, bottom = 12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(nama, Modifier.weight(1f), style = HurufKloply.isi, color = w.teks)
                if (!tumpuk) Harga(nilai, adaNilai)
            }
            Text(keterangan, Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3)
            if (tumpuk) Harga(nilai, adaNilai)
        }
        // Tetap diberi tempat, supaya angkanya sejajar dengan baris lain.
        if (onHapus != null) TombolIkon(R.drawable.ic_hapus, namaHapus, onClick = onHapus) else Spacer(Modifier.width(48.dp))
    }
}

@Composable
private fun Harga(teks: String, ada: Boolean) {
    val w = Kloply.warna
    Text(teks, style = if (ada) HurufKloply.angka else HurufKloply.kecil, color = if (ada) w.teks else w.teks3)
}
